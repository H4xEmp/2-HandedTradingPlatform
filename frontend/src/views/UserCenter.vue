<template>
  <div>
    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <div class="user-header">
        <el-avatar :size="64">{{ username?.[0] }}</el-avatar>
        <div>
          <h2>{{ username }}</h2>
          <p class="user-email">{{ email }}</p>
        </div>
      </div>
    </el-card>

    <!-- 我的商品 -->
    <el-card style="margin-top:20px">
      <template #header>
        <div class="card-header">
          <span>我的商品</span>
          <el-button type="primary" size="small" @click="$router.push('/publish')">+ 发布新商品</el-button>
        </div>
      </template>
      <div v-loading="loading">
        <el-table :data="myProducts" style="width:100%">
          <el-table-column prop="title" label="商品名称" />
          <el-table-column prop="category" label="分类" width="100" />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'AVAILABLE' ? 'success' : 'info'" size="small">
                {{ row.status === 'AVAILABLE' ? '在售' : '已售' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button text type="primary" size="small" @click="$router.push(`/product/${row.id}`)">查看</el-button>
              <el-button text type="warning" size="small" @click="markSold(row)" v-if="row.status === 'AVAILABLE'">标记已售</el-button>
              <el-button text type="danger" size="small" @click="deleteProduct(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="myProducts.length === 0" description="还没有发布商品" />
      </div>
    </el-card>

    <!-- 我的消息 -->
    <el-card style="margin-top:20px">
      <template #header><span>我的消息</span></template>
      <div v-loading="msgLoading">
        <el-timeline>
          <el-timeline-item v-for="msg in messages" :key="msg.id"
            :timestamp="formatDate(msg.createdAt)" placement="top">
            <el-card>
              <p><strong>{{ msg.senderName }}</strong> 关于 <em>{{ msg.productTitle }}</em></p>
              <p style="margin-top:8px;color:#606266">{{ msg.content }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-if="messages.length === 0" description="暂无消息" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productApi, messageApi } from '../api'

const username = ref(localStorage.getItem('username') || '')
const email = ref(localStorage.getItem('email') || '')
const myProducts = ref([])
const messages = ref([])
const loading = ref(false)
const msgLoading = ref(false)

async function fetchMyProducts() {
  loading.value = true
  try {
    const res = await productApi.myList()
    myProducts.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function fetchMessages() {
  msgLoading.value = true
  try {
    const res = await messageApi.list()
    messages.value = res.data || []
  } finally {
    msgLoading.value = false
  }
}

async function markSold(row) {
  await productApi.update(row.id, { status: 'SOLD' })
  row.status = 'SOLD'
  ElMessage.success('已标记为已售')
}

async function deleteProduct(id) {
  await ElMessageBox.confirm('确定删除该商品？', '提示', { type: 'warning' })
  await productApi.delete(id)
  myProducts.value = myProducts.value.filter(p => p.id !== id)
  ElMessage.success('删除成功')
}

function formatDate(str) {
  return str ? new Date(str).toLocaleString('zh-CN') : ''
}

onMounted(() => { fetchMyProducts(); fetchMessages() })
</script>

<style scoped>
.user-card { }
.user-header { display: flex; align-items: center; gap: 16px; }
.user-email { color: #909399; font-size: 14px; margin-top: 4px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
