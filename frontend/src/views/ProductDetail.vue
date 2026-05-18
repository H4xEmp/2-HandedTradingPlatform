<template>
  <div v-loading="loading">
    <el-row :gutter="32" v-if="product">
      <!-- 左：图片 -->
      <el-col :span="10">
        <el-image :src="product.imageUrl || '/placeholder.png'" fit="contain"
          style="width:100%;height:400px;border-radius:12px;background:#f5f7fa" />
      </el-col>

      <!-- 右：详情 -->
      <el-col :span="14">
        <div class="detail-info">
          <el-tag>{{ product.category }}</el-tag>
          <el-tag :type="product.status === 'AVAILABLE' ? 'success' : 'info'" style="margin-left:8px">
            {{ product.status === 'AVAILABLE' ? '在售' : '已售出' }}
          </el-tag>
          <h1 class="title">{{ product.title }}</h1>
          <div class="price">¥ {{ product.price }}</div>
          <el-divider />
          <div class="desc">{{ product.description }}</div>
          <el-divider />
          <div class="seller-info">
            <el-avatar :size="40">{{ product.sellerName?.[0] }}</el-avatar>
            <div>
              <div class="seller-name">{{ product.sellerName }}</div>
              <div class="post-time">发布于 {{ formatDate(product.createdAt) }}</div>
            </div>
          </div>
          <div class="actions" v-if="product.status === 1">
            <el-button type="primary" size="large" @click="addToCart">加入购物车</el-button>
            <el-button size="large" :icon="ChatDotRound" @click="showContact = true">联系卖家</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 联系卖家弹窗 -->
    <el-dialog v-model="showContact" title="联系卖家" width="400px">
      <el-form @submit.prevent="sendMessage">
        <el-form-item label="留言内容">
          <el-input v-model="message" type="textarea" :rows="4" placeholder="请输入您想说的话..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showContact = false">取消</el-button>
        <el-button type="primary" @click="sendMessage">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound } from '@element-plus/icons-vue'
import { productApi, messageApi, cartApi } from '../api'

const route = useRoute()
const product = ref(null)
const loading = ref(false)
const showContact = ref(false)
const message = ref('')

async function fetchDetail() {
  loading.value = true
  try {
    const res = await productApi.detail(route.params.id)
    product.value = res.data
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  try {
    await cartApi.add(product.value.id)
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '请先登录')
  }
}

async function sendMessage() {
  if (!message.value.trim()) return ElMessage.warning('请输入留言内容')
  try {
    await messageApi.send({ receiverId: product.value.sellerId, productId: product.value.id, content: message.value })
    ElMessage.success('留言已发送')
    showContact.value = false
    message.value = ''
  } catch {
    ElMessage.error('发送失败，请先登录')
  }
}

function formatDate(str) {
  return str ? new Date(str).toLocaleDateString('zh-CN') : ''
}

onMounted(fetchDetail)
</script>

<style scoped>
.detail-info { padding: 8px 0; }
.title { font-size: 22px; font-weight: 600; margin: 12px 0; color: #303133; }
.price { font-size: 32px; font-weight: bold; color: #f56c6c; }
.desc { color: #606266; line-height: 1.8; white-space: pre-wrap; }
.seller-info { display: flex; align-items: center; gap: 12px; margin-bottom: 24px; }
.seller-name { font-weight: 500; }
.post-time { font-size: 12px; color: #909399; }
.actions { display: flex; gap: 12px; }
</style>
