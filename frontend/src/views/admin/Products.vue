<template>
  <div>
    <el-table :data="list" v-loading="loading" row-key="id">
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="expand-detail">
            <div class="detail-section">
              <h4>商品图片</h4>
              <div class="img-row">
                <el-image v-for="(url, i) in (row.images?.split(',') || [])" :key="i"
                  :src="url" fit="cover" class="detail-img"
                  :preview-src-list="row.images?.split(',') || []" />
                <span v-if="!row.images" class="no-data">无图片</span>
              </div>
            </div>
            <div class="detail-grid">
              <div class="detail-item"><label>商品描述</label><span>{{ row.description || '无' }}</span></div>
              <div class="detail-item"><label>使用说明</label><span>{{ row.usageInstructions || '无' }}</span></div>
              <div class="detail-item"><label>新旧程度</label><span>{{ row.conditionLevel }}（{{ row.quality }}/10分）</span></div>
              <div class="detail-item"><label>尺寸规格</label><span>{{ row.size || '未填写' }}</span></div>
              <div class="detail-item"><label>是否议价</label><span>{{ row.negotiable === 1 ? '可议价' : '不议价' }}</span></div>
              <div class="detail-item"><label>商品数量</label><span>{{ row.stock || 1 }} 件</span></div>
              <div class="detail-item"><label>原价</label><span>{{ row.originalPrice ? '¥' + row.originalPrice : '未设置' }}</span></div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="商品名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column label="售价" width="90">
        <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="成色" width="90">
        <template #default="{ row }">{{ row.conditionLevel }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="60" />
      <el-table-column label="卖家ID" width="70">
        <template #default="{ row }">{{ row.sellerId }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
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
  try {
    const res = await adminApi.pendingProducts()
    list.value = res.data?.records || []
  } finally { loading.value = false }
}
async function approve(row) {
  await adminApi.approveProduct(row.id)
  list.value = list.value.filter(p => p.id !== row.id)
  ElMessage.success('已通过审核')
}
async function reject(row) {
  await adminApi.rejectProduct(row.id)
  list.value = list.value.filter(p => p.id !== row.id)
  ElMessage.success('已拒绝')
}
onMounted(fetch)
</script>

<style scoped>
.expand-detail { padding: 16px 24px; }
.detail-section { margin-bottom: 16px; }
.detail-section h4 { margin-bottom: 8px; font-size: 14px; color: #303133; }
.img-row { display: flex; gap: 8px; flex-wrap: wrap; }
.detail-img { width: 100px; height: 100px; border-radius: 8px; cursor: pointer; }
.no-data { color: #909399; font-size: 13px; }
.detail-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.detail-item { }
.detail-item label { display: block; font-size: 12px; color: #909399; margin-bottom: 4px; }
.detail-item span { font-size: 14px; color: #303133; }
</style>
