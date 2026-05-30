<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="待审核" name="pending" />
      <el-tab-pane label="所有商家" name="all" />
    </el-tabs>

    <!-- 待审核 -->
    <el-table v-if="tab === 'pending'" :data="pendingList" v-loading="loading">
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column label="营业执照" width="100">
        <template #default="{ row }">
          <el-image v-if="row.businessLicense" :src="row.businessLicense"
            style="width:60px;height:40px;object-fit:cover" :preview-src-list="[row.businessLicense]" />
        </template>
      </el-table-column>
      <el-table-column label="身份证" width="100">
        <template #default="{ row }">
          <el-image v-if="row.idCardImage" :src="row.idCardImage"
            style="width:60px;height:40px;object-fit:cover" :preview-src-list="[row.idCardImage]" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="success" size="small" @click="approve(row)">通过</el-button>
          <el-button type="danger" size="small" @click="reject(row)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 所有商家 -->
    <el-table v-if="tab === 'all'" :data="allList" v-loading="loading">
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="totalSales" label="销量" width="80" />
      <el-table-column prop="rating" label="评分" width="80" />
      <el-table-column label="当前等级" width="120">
        <template #default="{ row }">
          <el-tag>{{ levelName(row.levelId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="手续费" width="90">
        <template #default="{ row }">{{ levelFee(row.levelId) }}</template>
      </el-table-column>
      <el-table-column label="修改等级" width="160">
        <template #default="{ row }">
          <el-select :model-value="row.levelId" size="small" style="width:120px"
            @change="val => changeLevel(row, val)">
            <el-option v-for="l in levels" :key="l.id" :label="l.levelName" :value="l.id" />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'
import api from '../../api/index.js'

const tab = ref('pending')
const pendingList = ref([])
const allList = ref([])
const levels = ref([])
const loading = ref(false)

async function fetchLevels() {
  const res = await api.get('/admin/merchant-level/list')
  levels.value = res.data || []
}

function levelName(id) {
  return levels.value.find(l => l.id === id)?.levelName || '-'
}
function levelFee(id) {
  const l = levels.value.find(l => l.id === id)
  return l ? (l.feeRate * 100).toFixed(2) + '%' : '-'
}

async function fetchPending() {
  loading.value = true
  try { pendingList.value = (await adminApi.pendingMerchants()).data || [] } finally { loading.value = false }
}

async function fetchAll() {
  loading.value = true
  try { allList.value = (await adminApi.allMerchants()).data || [] } finally { loading.value = false }
}

async function approve(row) {
  await adminApi.approveMerchant(row.id)
  pendingList.value = pendingList.value.filter(m => m.id !== row.id)
  ElMessage.success('已通过')
}
async function reject(row) {
  await adminApi.rejectMerchant(row.id)
  pendingList.value = pendingList.value.filter(m => m.id !== row.id)
  ElMessage.success('已拒绝')
}

async function changeLevel(row, levelId) {
  await adminApi.setMerchantLevel(row.id, levelId)
  row.levelId = levelId
  ElMessage.success('等级已更新')
}

watch(tab, t => { t === 'all' ? fetchAll() : fetchPending() })
onMounted(() => { fetchLevels(); fetchPending() })
</script>
