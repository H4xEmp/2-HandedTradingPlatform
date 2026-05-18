<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="待审核用户" name="users">
        <el-table :data="pendingUsers" v-loading="loadingUsers">
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="approveUser(row)">通过</el-button>
              <el-button type="danger" size="small" @click="rejectUser(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="用户管理" name="userList">
        <div style="margin-bottom:12px;display:flex;gap:8px">
          <el-input v-model="keyword" placeholder="搜索用户名/昵称" style="width:220px" clearable @keyup.enter="fetchUsers" />
          <el-button @click="fetchUsers">搜索</el-button>
        </div>
        <el-table :data="users" v-loading="loadingUserList">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="role" label="角色" width="80">
            <template #default="{ row }">
              <el-tag :type="row.role === 1 ? 'warning' : 'info'" size="small">
                {{ ['普通用户','商家','管理员'][row.role] }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : row.status === 2 ? '待审核' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button text type="warning" size="small" @click="toggleStatus(row)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button text type="danger" size="small" @click="deleteUser(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination style="margin-top:12px" :total="userTotal" :page-size="10"
          v-model:current-page="userPage" @current-change="fetchUsers" layout="prev,pager,next" />
      </el-tab-pane>

      <el-tab-pane label="待审核商品" name="products">
        <el-table :data="pendingProducts" v-loading="loadingProducts">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="商品名称" />
          <el-table-column prop="category" label="分类" width="100" />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="approveProduct(row)">通过</el-button>
              <el-button type="danger" size="small" @click="rejectProduct(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="待审核商家" name="merchants">
        <el-table :data="pendingMerchants" v-loading="loadingMerchants">
          <el-table-column prop="realName" label="姓名" />
          <el-table-column prop="phone" label="手机号" />
          <el-table-column prop="bankAccount" label="银行账号" />
          <el-table-column label="营业执照" width="100">
            <template #default="{ row }">
              <el-image v-if="row.businessLicense" :src="row.businessLicense" style="width:60px;height:40px" fit="cover" :preview-src-list="[row.businessLicense]" />
            </template>
          </el-table-column>
          <el-table-column label="身份证" width="100">
            <template #default="{ row }">
              <el-image v-if="row.idCardImage" :src="row.idCardImage" style="width:60px;height:40px" fit="cover" :preview-src-list="[row.idCardImage]" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button type="success" size="small" @click="approveMerchant(row)">通过</el-button>
              <el-button type="danger" size="small" @click="rejectMerchant(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../api'

const tab = ref('users')

// 待审核用户
const pendingUsers = ref([])
const loadingUsers = ref(false)
async function fetchPendingUsers() {
  loadingUsers.value = true
  try { pendingUsers.value = (await adminApi.pendingUsers()).data || [] } finally { loadingUsers.value = false }
}
async function approveUser(row) {
  await adminApi.approveUser(row.id)
  pendingUsers.value = pendingUsers.value.filter(u => u.id !== row.id)
  ElMessage.success('已通过')
}
async function rejectUser(row) {
  await adminApi.rejectUser(row.id)
  pendingUsers.value = pendingUsers.value.filter(u => u.id !== row.id)
  ElMessage.success('已拒绝')
}

// 用户管理
const users = ref([])
const userTotal = ref(0)
const userPage = ref(1)
const keyword = ref('')
const loadingUserList = ref(false)
async function fetchUsers() {
  loadingUserList.value = true
  try {
    const res = await adminApi.listUsers({ page: userPage.value, size: 10, keyword: keyword.value })
    users.value = res.data.records || []
    userTotal.value = res.data.total || 0
  } finally { loadingUserList.value = false }
}
async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  await adminApi.updateUser(row.id, { status: newStatus })
  row.status = newStatus
}
async function deleteUser(id) {
  await ElMessageBox.confirm('确定删除该用户？', '提示', { type: 'warning' })
  await adminApi.deleteUser(id)
  users.value = users.value.filter(u => u.id !== id)
  ElMessage.success('已删除')
}

// 待审核商品
const pendingProducts = ref([])
const loadingProducts = ref(false)
async function fetchPendingProducts() {
  loadingProducts.value = true
  try { pendingProducts.value = (await adminApi.pendingProducts()).data?.records || [] } finally { loadingProducts.value = false }
}
async function approveProduct(row) {
  await adminApi.approveProduct(row.id)
  pendingProducts.value = pendingProducts.value.filter(p => p.id !== row.id)
  ElMessage.success('已通过')
}
async function rejectProduct(row) {
  await adminApi.rejectProduct(row.id)
  pendingProducts.value = pendingProducts.value.filter(p => p.id !== row.id)
  ElMessage.success('已拒绝')
}

// 待审核商家
const pendingMerchants = ref([])
const loadingMerchants = ref(false)
async function fetchPendingMerchants() {
  loadingMerchants.value = true
  try { pendingMerchants.value = (await adminApi.pendingMerchants()).data || [] } finally { loadingMerchants.value = false }
}
async function approveMerchant(row) {
  await adminApi.approveMerchant(row.id)
  pendingMerchants.value = pendingMerchants.value.filter(m => m.id !== row.id)
  ElMessage.success('已通过')
}
async function rejectMerchant(row) {
  await adminApi.rejectMerchant(row.id)
  pendingMerchants.value = pendingMerchants.value.filter(m => m.id !== row.id)
  ElMessage.success('已拒绝')
}

watch(tab, t => {
  if (t === 'users') fetchPendingUsers()
  else if (t === 'userList') fetchUsers()
  else if (t === 'products') fetchPendingProducts()
  else if (t === 'merchants') fetchPendingMerchants()
})

onMounted(fetchPendingUsers)
</script>
