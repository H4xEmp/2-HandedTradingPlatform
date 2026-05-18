<template>
  <div>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="商品名称" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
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
  try { list.value = (await adminApi.pendingProducts()).data?.records || [] } finally { loading.value = false }
}
async function approve(row) {
  await adminApi.approveProduct(row.id)
  list.value = list.value.filter(p => p.id !== row.id)
  ElMessage.success('已通过')
}
async function reject(row) {
  await adminApi.rejectProduct(row.id)
  list.value = list.value.filter(p => p.id !== row.id)
  ElMessage.success('已拒绝')
}
onMounted(fetch)
</script>
