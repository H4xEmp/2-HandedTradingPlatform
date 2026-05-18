<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="待审核" name="pending">
        <el-table :data="pendingUsers" v-loading="loading">
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="approve(row)">通过</el-button>
              <el-button type="danger" size="small" @click="reject(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="全部用户" name="all">
        <div style="margin-bottom:12px;display:flex;gap:8px">
          <el-input v-model="keyword" placeholder="搜索用户名/昵称" style="width:220px" clearable @keyup.enter="fetchAll" />
          <el-button @click="fetchAll">搜索</el-button>
        </div>
        <el-table :data="users" v-loading="loadingAll">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="role" label="角色" width="80">
            <template #default="{ row }">
              <el-tag :type="row.role===1?'warning':'info'" size="small">{{ ['普通用户','商家','管理员'][row.role] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status===1?'success':row.status===2?'warning':'danger'" size="small">
                {{ row.status===1?'正常':row.status===2?'待审核':'禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button text type="warning" size="small" @click="toggleStatus(row)">{{ row.status===1?'禁用':'启用' }}</el-button>
              <el-button text type="danger" size="small" @click="deleteUser(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination style="margin-top:12px" :total="total" :page-size="10"
          v-model:current-page="page" @current-change="fetchAll" layout="prev,pager,next" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'

const tab = ref('pending')
const pendingUsers = ref([])
const loading = ref(false)
const users = ref([])
const loadingAll = ref(false)
const keyword = ref('')
const page = ref(1)
const total = ref(0)

async function fetchPending() {
  loading.value = true
  try { pendingUsers.value = (await adminApi.pendingUsers()).data || [] } finally { loading.value = false }
}
async function fetchAll() {
  loadingAll.value = true
  try {
    const res = await adminApi.listUsers({ page: page.value, size: 10, keyword: keyword.value })
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loadingAll.value = false }
}
async function approve(row) {
  await adminApi.approveUser(row.id)
  pendingUsers.value = pendingUsers.value.filter(u => u.id !== row.id)
  ElMessage.success('已通过')
}
async function reject(row) {
  await adminApi.rejectUser(row.id)
  pendingUsers.value = pendingUsers.value.filter(u => u.id !== row.id)
  ElMessage.success('已拒绝')
}
async function toggleStatus(row) {
  const s = row.status === 1 ? 0 : 1
  await adminApi.updateUser(row.id, { status: s })
  row.status = s
}
async function deleteUser(id) {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  await adminApi.deleteUser(id)
  users.value = users.value.filter(u => u.id !== id)
}

watch(tab, t => { if (t === 'pending') fetchPending(); else fetchAll() })
onMounted(fetchPending)
</script>
