<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="6" v-for="s in stats" :key="s.label">
        <el-card>
          <div style="font-size:28px;font-weight:bold;color:#409eff">{{ s.value }}</div>
          <div style="color:#909399;margin-top:4px">{{ s.label }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const stats = ref([
  { label: '待审核用户', value: '-' },
  { label: '待审核商品', value: '-' },
  { label: '待审核商家', value: '-' },
])

onMounted(async () => {
  const [users, products, merchants] = await Promise.all([
    adminApi.pendingUsers(),
    adminApi.pendingProducts(),
    adminApi.pendingMerchants(),
  ])
  stats.value[0].value = (users.data || []).length
  stats.value[1].value = (products.data?.records || []).length
  stats.value[2].value = (merchants.data || []).length
})
</script>
