<template>
  <div v-loading="loading">
    <el-row :gutter="32" v-if="product">
      <el-col :span="10">
        <div class="img-section">
          <el-image :src="product.images?.split(',')[0] || '/placeholder.jpg'" fit="contain" class="main-img">
            <template #error><div class="img-fallback"><el-icon :size="48"><Picture /></el-icon></div></template>
          </el-image>
          <div class="thumb-list" v-if="product.images">
            <el-image v-for="(img, i) in product.images.split(',')" :key="i"
              :src="img" fit="cover" class="thumb" :class="{ active: i === 0 }" />
          </div>
        </div>
      </el-col>
      <el-col :span="14">
        <div class="detail-info">
          <div class="tags">
            <el-tag>{{ product.category }}</el-tag>
            <el-tag :type="product.status === 1 ? 'success' : 'info'" style="margin-left:8px">
              {{ statusText(product.status) }}
            </el-tag>
            <el-tag v-if="product.negotiable === 1" type="warning" effect="plain" style="margin-left:8px">可议价</el-tag>
          </div>
          <h1 class="title">{{ product.title }}</h1>
          <div class="price-row">
            <span class="price">¥{{ product.price?.toFixed(2) }}</span>
            <span class="original" v-if="product.originalPrice && product.originalPrice > product.price">
              原价 ¥{{ product.originalPrice?.toFixed(2) }}
            </span>
          </div>
          <el-divider />
          <div class="attr-grid">
            <div class="attr-item"><span class="attr-label">成色</span><span>{{ product.conditionLevel || '九成新' }}</span></div>
            <div class="attr-item"><span class="attr-label">尺寸</span><span>{{ product.size || '未填写' }}</span></div>
            <div class="attr-item"><span class="attr-label">库存</span><span>{{ product.stock || 1 }} 件</span></div>
            <div class="attr-item"><span class="attr-label">销量</span><span>{{ product.totalSales || 0 }} 件</span></div>
            <div class="attr-item"><span class="attr-label">浏览量</span><span>{{ product.viewCount || 0 }}</span></div>
          </div>
          <el-divider />
          <div class="desc-title">使用说明</div>
          <div class="desc">{{ product.usageInstructions || '暂无' }}</div>
          <el-divider />
          <div class="desc-title">商品描述</div>
          <div class="desc">{{ product.description || '暂无' }}</div>
          <el-divider />
          <div class="seller-info">
            <el-avatar :size="40">{{ (product.sellerName || '?')[0] }}</el-avatar>
            <div>
              <div class="seller-name">{{ product.sellerName }}</div>
              <div class="post-time">发布于 {{ formatDate(product.createTime) }}</div>
            </div>
          </div>
          <div class="actions" v-if="product.status === 1">
            <el-button type="primary" size="large" @click="addToCart" :loading="adding">加入购物车</el-button>
            <el-button size="large" @click="$router.push(`/chat/${product.sellerId}?productId=${product.id}&name=${encodeURIComponent(product.sellerName || '')}`)">联系卖家</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 评价区域 -->
    <el-card style="margin-top:24px">
      <template #header>
        <div style="display:flex;align-items:center;gap:12px">
          <h3 style="margin:0">商品评价 ({{ reviews.length }})</h3>
          <el-rate v-if="avgRating" :model-value="avgRating" disabled show-score size="small" />
        </div>
      </template>
      <div v-loading="revLoading">
        <el-empty v-if="!reviews.length" description="暂无评价" />
        <div v-for="r in reviews" :key="r.id" class="review-item">
          <div class="review-top">
            <el-rate :model-value="r.rating" disabled size="small" />
            <span class="review-meta">评分人ID：{{ r.reviewerId }}</span>
            <span class="review-meta">{{ formatDate(r.createTime) }}</span>
          </div>
          <div class="review-text" v-if="r.content">{{ r.content }}</div>
        </div>
      </div>
    </el-card>

  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { productApi, cartApi, reviewApi } from '../api'

const route = useRoute()
const product = ref(null)
const loading = ref(false)
const adding = ref(false)
const reviews = ref([])
const revLoading = ref(false)

function statusText(s) {
  const map = { 0: '已下架', 1: '在售', 2: '已售罄' }
  return map[s] || '未知'
}

async function fetchDetail() {
  loading.value = true
  try {
    const [p, r] = await Promise.all([
      productApi.detail(route.params.id),
      reviewApi.productReviews(route.params.id)
    ])
    product.value = p.data
    reviews.value = r.data || []
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  adding.value = true
  try {
    await cartApi.add(product.value.id)
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '请先登录')
  } finally { adding.value = false }
}

function formatDate(str) {
  return str ? new Date(str).toLocaleDateString('zh-CN') : ''
}

onMounted(fetchDetail)
</script>

<style scoped>
.img-section { }
.main-img { width: 100%; height: 380px; border-radius: 12px; background: #f5f7fa; }
.img-fallback { width: 100%; height: 380px; display: flex; align-items: center; justify-content: center; background: #f5f7fa; color: #c0c4cc; }
.thumb-list { display: flex; gap: 8px; margin-top: 12px; }
.thumb { width: 64px; height: 64px; border-radius: 8px; cursor: pointer; border: 2px solid transparent; }
.thumb.active { border-color: #409eff; }
.detail-info { padding: 8px 0; }
.tags { margin-bottom: 8px; }
.title { font-size: 22px; font-weight: 600; margin: 12px 0; color: #303133; }
.price-row { display: flex; align-items: baseline; gap: 12px; }
.price { font-size: 32px; font-weight: bold; color: #f56c6c; }
.original { font-size: 14px; color: #909399; text-decoration: line-through; }
.attr-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.attr-item { display: flex; gap: 8px; }
.attr-label { color: #909399; min-width: 50px; }
.desc-title { font-weight: 500; margin-bottom: 6px; color: #303133; }
.desc { color: #606266; line-height: 1.8; white-space: pre-wrap; }
.seller-info { display: flex; align-items: center; gap: 12px; margin-bottom: 24px; }
.seller-name { font-weight: 500; }
.post-time { font-size: 12px; color: #909399; }
.actions { display: flex; gap: 12px; }
.review-item { padding: 12px 0; border-bottom: 1px solid #ebeef5; }
.review-item:last-child { border-bottom: none; }
.review-top { display: flex; align-items: center; gap: 12px; }
.review-meta { font-size: 12px; color: #909399; }
.review-text { margin-top: 6px; font-size: 14px; color: #606266; }
</style>
