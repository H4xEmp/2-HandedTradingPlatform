<template>
  <div>
    <!-- 搜索和筛选 -->
    <el-card class="filter-bar">
      <el-row :gutter="16" align="middle">
        <el-col :span="8">
          <XSearch
            :placeholder="'搜索商品...'"
            :on-search="handleSearch"
            :show-results="false"
            @enter="doSearch"
          />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.category" placeholder="全部分类" @change="doSearch">
            <el-option label="全部" value="" />
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="filters.sort" @change="doSearch">
            <el-option label="最新发布" value="newest" />
            <el-option label="价格最低" value="priceAsc" />
            <el-option label="价格最高" value="priceDesc" />
            <el-option label="最受欢迎" value="popular" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-slider v-model="priceRange" range :max="5000" :step="50" @change="doSearch" />
        </el-col>
        <el-col :span="2">
          <span class="price-label">¥{{ priceRange[0] }}-{{ priceRange[1] }}</span>
        </el-col>
      </el-row>
    </el-card>

    <!-- 商品列表 -->
    <div v-loading="loading" style="min-height:200px">
      <XWaterfall :cols="4" :gap="16" :row-gap="16" :items="products" responsive>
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
import { productApi } from '../api'

const route = useRoute()
const products = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = 12
const priceRange = ref([0, 5000])
const filters = ref({ keyword: route.query.category ? '' : '', category: route.query.category || '', sort: 'newest' })
const categories = ['教材书籍', '电子产品', '生活用品', '运动器材', '服装鞋帽', '其他']

function doSearch() {
  currentPage.value = 1
  fetchProducts()
}

async function handleSearch(value) {
  filters.value.keyword = value
  doSearch()
}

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

onMounted(fetchProducts)
</script>

<style scoped>
.filter-bar { margin-bottom: 20px; }
.price-label { font-size: 12px; color: #606266; white-space: nowrap; }

.pagination { display: flex; justify-content: center; margin-top: 32px; }
</style>
