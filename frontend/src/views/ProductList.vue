<template>
  <div>
    <!-- 搜索和筛选 -->
    <el-card class="filter-bar">
      <el-row :gutter="16" align="middle">
        <el-col :span="8">
          <el-input v-model="filters.keyword" placeholder="搜索商品..." clearable @keyup.enter="search">
            <template #append><el-button :icon="Search" @click="search" /></template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.category" placeholder="全部分类" clearable @change="search">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.sort" @change="search">
            <el-option label="最新发布" value="createdAt" />
            <el-option label="价格最低" value="priceAsc" />
            <el-option label="价格最高" value="priceDesc" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-slider v-model="priceRange" range :max="5000" :step="50" @change="search" />
        </el-col>
        <el-col :span="2">
          <span class="price-label">¥{{ priceRange[0] }}-{{ priceRange[1] }}</span>
        </el-col>
      </el-row>
    </el-card>

    <!-- 商品列表 -->
    <div v-loading="loading" class="product-grid">
      <ProductCard v-for="p in products" :key="p.id" :product="p" />
    </div>
    <el-empty v-if="!loading && products.length === 0" description="没有找到相关商品" />

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination background layout="prev, pager, next" :total="total"
        :page-size="pageSize" v-model:current-page="currentPage" @current-change="fetchProducts" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { productApi } from '../api'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const products = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = 12
const priceRange = ref([0, 5000])
const filters = ref({ keyword: '', category: route.query.category || '', sort: 'createdAt' })
const categories = ['教材书籍', '电子产品', '生活用品', '运动器材', '服装鞋帽', '其他']

async function fetchProducts() {
  loading.value = true
  try {
    const res = await productApi.list({
      page: currentPage.value, size: pageSize,
      keyword: filters.value.keyword,
      category: filters.value.category,
      sort: filters.value.sort,
      minPrice: priceRange.value[0],
      maxPrice: priceRange.value[1]
    })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    products.value = []
  } finally {
    loading.value = false
  }
}

function search() { currentPage.value = 1; fetchProducts() }
onMounted(fetchProducts)
</script>

<style scoped>
.filter-bar { margin-bottom: 20px; }
.price-label { font-size: 12px; color: #606266; white-space: nowrap; }
.product-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; min-height: 200px; }
.pagination { display: flex; justify-content: center; margin-top: 32px; }
</style>
