<template>
  <el-card class="product-card" @click="$router.push(`/product/${product.id}`)">
    <div class="img-wrap">
      <img :src="product.images?.split(',')[0] || '/placeholder.jpg'" :alt="product.title" />
      <el-tag class="status-tag" :type="statusTag(product.status).type" size="small">
        {{ statusTag(product.status).text }}
      </el-tag>
    </div>
    <div class="info">
      <div class="title">{{ product.title }}</div>
      <div class="price">¥ {{ product.price?.toFixed(2) }}</div>
      <div class="meta">
        <span>{{ product.category }}</span>
        <span>{{ product.sellerName || '卖家' }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
defineProps({ product: Object })

function statusTag(s) {
  // 后端返回整数：0-下架 1-在售 2-已售罄 3-待审核
  const map = {
    0: { type: 'info', text: '已下架' },
    1: { type: 'success', text: '在售' },
    2: { type: 'info', text: '已售罄' },
    3: { type: 'warning', text: '待审核' }
  }
  return map[s] || { type: 'info', text: '未知' }
}
</script>

<style scoped>
.product-card { cursor: pointer; transition: all .2s; border-radius: 12px; overflow: hidden; }
.product-card:hover { transform: translateY(-4px); box-shadow: 0 12px 32px rgba(0,0,0,.12); }
.img-wrap { position: relative; height: 180px; overflow: hidden; background: #f5f7fa; }
.img-wrap img { width: 100%; height: 100%; object-fit: cover; }
.status-tag { position: absolute; top: 8px; right: 8px; }
.info { padding: 12px 0 0; }
.title { font-size: 14px; font-weight: 500; color: #303133; margin-bottom: 8px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.price { font-size: 18px; font-weight: bold; color: #f56c6c; margin-bottom: 8px; }
.meta { display: flex; justify-content: space-between; font-size: 12px; color: #909399; }
</style>
