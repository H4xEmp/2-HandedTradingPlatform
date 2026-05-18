<template>
  <el-card class="product-card" @click="$router.push(`/product/${product.id}`)">
    <div class="img-wrap">
      <img :src="product.imageUrl || '/placeholder.png'" :alt="product.title" />
      <el-tag class="status-tag" :type="product.status === 'AVAILABLE' ? 'success' : 'info'" size="small">
        {{ product.status === 'AVAILABLE' ? '在售' : '已售' }}
      </el-tag>
    </div>
    <div class="info">
      <div class="title">{{ product.title }}</div>
      <div class="price">¥ {{ product.price }}</div>
      <div class="meta">
        <span>{{ product.category }}</span>
        <span>{{ product.sellerName }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
defineProps({ product: Object })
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
