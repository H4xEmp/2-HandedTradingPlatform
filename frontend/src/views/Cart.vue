<template>
  <div>
    <h2 style="margin-bottom:16px">购物车</h2>
    <div v-loading="loading">
      <el-empty v-if="!items.length" description="购物车是空的" />
      <template v-else>
        <el-table :data="items" @selection-change="selected = $event">
          <el-table-column type="selection" width="50" />
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <div style="display:flex;align-items:center;gap:10px">
                <el-image :src="row.product?.images?.split(',')[0]" style="width:60px;height:60px;object-fit:cover;border-radius:4px" />
                <span>{{ row.product?.title }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.product?.price }}</template>
          </el-table-column>
          <el-table-column label="数量" width="140">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :max="row.product?.stock"
                size="small" @change="updateItem(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="100">
            <template #default="{ row }">¥{{ (row.product?.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button text type="danger" size="small" @click="removeItem(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="display:flex;justify-content:flex-end;align-items:center;gap:16px;margin-top:16px">
          <span>已选 {{ selected.length }} 件，合计：<strong style="color:#f56c6c;font-size:20px">¥{{ total }}</strong></span>
          <el-button type="primary" size="large" :disabled="!selected.length" :loading="paying" @click="checkout">
            一键结算
          </el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { cartApi, productApi } from '../api'

const items = ref([])
const selected = ref([])
const loading = ref(false)
const paying = ref(false)

const total = computed(() =>
  selected.value.reduce((sum, row) => sum + (row.product?.price || 0) * row.quantity, 0).toFixed(2)
)

async function fetchCart() {
  loading.value = true
  try {
    const res = await cartApi.list()
    const cartItems = res.data || []
    // 补充商品详情
    await Promise.all(cartItems.map(async item => {
      const r = await productApi.detail(item.productId)
      item.product = r.data
    }))
    items.value = cartItems
  } finally {
    loading.value = false
  }
}

async function updateItem(row) {
  await cartApi.update(row.id, row.quantity)
}

async function removeItem(id) {
  await cartApi.remove(id)
  items.value = items.value.filter(i => i.id !== id)
}

async function checkout() {
  paying.value = true
  try {
    const ids = selected.value.map(i => i.id)
    await cartApi.checkout(ids)
    ElMessage.success('下单成功，已从余额扣款')
    await fetchCart()
    selected.value = []
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '下单失败')
  } finally {
    paying.value = false
  }
}

onMounted(fetchCart)
</script>
