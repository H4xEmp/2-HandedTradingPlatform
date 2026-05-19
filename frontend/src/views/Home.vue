<template>
  <div>
    <!-- 搜索框 -->
    <div class="search-section">
      <XSearch
        placeholder="搜索校园二手商品..."
        :on-search="handleSearch"
        button-position="right"
        @select="handleSearchSelect"
      />
    </div>

    <!-- 轮播横幅 -->
    <el-carousel height="280px" class="banner">
      <el-carousel-item v-for="item in banners" :key="item.title">
        <div class="banner-item" :style="{ background: item.bg }">
          <h2>{{ item.title }}</h2>
          <p>{{ item.desc }}</p>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 分类快捷入口 -->
    <div class="section">
      <h3 class="section-title">商品分类</h3>
      <div class="category-grid">
        <div class="category-item" v-for="cat in categories" :key="cat.name"
          @click="$router.push({ path: '/products', query: cat.name === '全部' ? {} : { category: cat.name } })">
          <el-icon :size="32"><component :is="cat.icon" /></el-icon>
          <span>{{ cat.name }}</span>
        </div>
      </div>
    </div>

    <!-- 最新商品 -->
    <div class="section">
      <div class="section-header">
        <h3 class="section-title">最新上架</h3>
        <el-button text type="primary" @click="$router.push('/products')">查看全部 →</el-button>
      </div>
      <XWaterfall :cols="4" :gap="16" :row-gap="16" :items="latestProducts" responsive>
        <template #item="{ item }">
          <XCard
            type="product"
            :title="item.title"
            :price="'¥' + (item.price?.toFixed(2) || '0.00')"
            :image="item.images?.split(',')[0] || '/placeholder.jpg'"
            :label="item.category"
            :show-description="false"
            :show-like="false"
            :fixed-image-ratio="false"
            @click="$router.push(`/product/${item.id}`)"
          />
        </template>
      </XWaterfall>
      <el-empty v-if="latestProducts.length === 0" description="暂无商品" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '../api'

const router = useRouter()
const latestProducts = ref([])

const banners = [
  { title: '校园二手，物尽其用', desc: '让闲置物品找到新主人', bg: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { title: '安全交易，放心购买', desc: '校内同学之间的可信交易平台', bg: 'linear-gradient(135deg,#f093fb,#f5576c)' },
  { title: '发布闲置，轻松变现', desc: '一键发布，快速出售', bg: 'linear-gradient(135deg,#4facfe,#00f2fe)' }
]

const categories = [
  { name: '全部', icon: 'Menu' },
  { name: '教材书籍', icon: 'Reading' },
  { name: '电子产品', icon: 'Monitor' },
  { name: '生活用品', icon: 'House' },
  { name: '运动器材', icon: 'Trophy' },
  { name: '服装鞋帽', icon: 'Goods' },
  { name: '其他', icon: 'More' }
]

async function handleSearch(value) {
  try {
    const res = await productApi.list({ keyword: value, page: 1, size: 6 })
    return (res.data?.records || []).map(p => ({
      label: p.title,
      value: p.id,
      price: p.price,
      image: p.images?.split(',')[0]
    }))
  } catch {
    return []
  }
}

function handleSearchSelect(item) {
  if (item.value) {
    router.push(`/product/${item.value}`)
  } else {
    router.push({ path: '/products', query: { keyword: item.label || item } })
  }
}

onMounted(async () => {
  try {
    const res = await productApi.list({ page: 1, size: 8 })
    latestProducts.value = res.data?.records || []
  } catch {
    // 后端未就绪时展示空列表
  }
})
</script>

<style scoped>
.search-section { max-width: 500px; margin: 0 auto 24px; }
.banner { border-radius: 12px; overflow: hidden; margin-bottom: 32px; }
.banner-item { height: 100%; display: flex; flex-direction: column; justify-content: center; align-items: center; color: #fff; }
.banner-item h2 { font-size: 28px; margin-bottom: 8px; }
.section { margin-bottom: 40px; }
.section-title { font-size: 20px; font-weight: 600; margin-bottom: 16px; color: #303133; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.category-grid { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; }
.category-item { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 20px 12px;
  background: #fff; border-radius: 12px; cursor: pointer; transition: all .2s; color: #409eff; }
.category-item:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(64,158,255,.2); }
.category-item span { font-size: 13px; color: #606266; }

</style>
