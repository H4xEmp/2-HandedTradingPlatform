<template>
  <div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="bankAccount" label="银行账号" />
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'

const list = ref([])
const loading = ref(false)

async function fetch() {
  loading.value = true
  try { list.value = (await adminApi.pendingMerchants()).data || [] } finally { loading.value = false }
}
async function approve(row) {
  await adminApi.approveMerchant(row.id)
  list.value = list.value.filter(m => m.id !== row.id)
  ElMessage.success('已通过')
}
async function reject(row) {
  await adminApi.rejectMerchant(row.id)
  list.value = list.value.filter(m => m.id !== row.id)
  ElMessage.success('已拒绝')
}
onMounted(fetch)
</script>
