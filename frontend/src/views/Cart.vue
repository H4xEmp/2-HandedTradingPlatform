<template>
  <div>
    <h2 style="margin-bottom:16px">购物车</h2>

    <!-- 余额提示 -->
    <el-alert type="info" :closable="false" style="margin-bottom:16px" v-if="walletBalance !== null">
      <template #title>钱包余额：<strong>¥{{ walletBalance }}</strong></template>
    </el-alert>

    <div v-loading="loading">
      <el-empty v-if="!items.length" description="购物车是空的">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>

      <template v-else>
        <el-table :data="items" @selection-change="handleSelectionChange" ref="tableRef">
          <el-table-column type="selection" width="50" :selectable="checkSelectable" />
          <el-table-column label="商品" min-width="260">
            <template #default="{ row }">
              <div class="product-cell">
                <el-image :src="row.productImage" fit="cover" class="cart-img">
                  <template #error><div class="img-placeholder"><el-icon><Goods /></el-icon></div></template>
                </el-image>
                <div class="product-info">
                  <el-link type="primary" @click="$router.push(`/product/${row.productId}`)">
                    {{ row.productTitle }}
                  </el-link>
                  <div class="seller">卖家：{{ row.sellerName }}</div>
                  <el-tag v-if="row.productStatus !== 1" type="danger" size="small" effect="plain">已下架</el-tag>
                  <el-tag v-else-if="row.productStock === 0" type="warning" size="small" effect="plain">已售罄</el-tag>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="110">
            <template #default="{ row }">¥{{ row.productPrice?.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="140">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :max="Math.max(row.productStock || 1, 1)"
                :disabled="row.productStatus !== 1" size="small" @change="updateItem(row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="110">
            <template #default="{ row }">¥{{ (row.productPrice * row.quantity).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ row }">
              <el-button text type="danger" size="small" @click="removeItem(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
          <div class="cart-summary">
            <span>已选 <strong>{{ selected.length }}</strong> 件</span>
            <span class="total-label">合计：</span>
            <span class="total-price">¥{{ checkoutTotal }}</span>
            <el-button type="primary" size="large" :disabled="!selected.length" :loading="paying" @click="showCheckoutDialog = true">
              一键结算
            </el-button>
          </div>
        </div>
      </template>
    </div>

    <!-- 结算确认弹窗 -->
    <el-dialog v-model="showCheckoutDialog" title="确认下单" width="440px" :close-on-click-modal="false">
      <div class="checkout-info">
        <div class="checkout-row">
          <span>结算商品</span><span>{{ selected.length }} 件</span>
        </div>
        <div class="checkout-row">
          <span>商品合计</span><span class="checkout-total">¥{{ checkoutTotal }}</span>
        </div>
        <el-divider />
        <div class="checkout-row">
          <span>我的积分</span><span><strong>{{ userPoints }}</strong> 分</span>
        </div>
        <div class="checkout-row" v-if="userPoints >= 100">
          <span>积分抵扣</span>
          <el-switch v-model="usePointsEnabled" active-text="100分=1元" />
        </div>
        <div class="checkout-row" v-if="usePointsEnabled">
          <span>兑换积分</span>
          <el-slider v-model="usePoints" :min="0" :max="maxUsablePoints" :step="100"
            show-stops :marks="pointsMarks" style="width:100%" @change="calcDiscount" />
        </div>
        <div class="checkout-row" v-if="discountYuan > 0">
          <span>积分抵扣</span><span class="discount">-¥{{ discountYuan.toFixed(2) }}</span>
        </div>
        <div class="checkout-row" v-if="userPoints < 100">
          <span class="tip-text">再攒 {{ 100 - userPoints }} 分即可抵扣 1 元</span>
        </div>
        <el-divider />
        <div class="checkout-row pay-row">
          <span>实付金额</span><span class="checkout-total">¥{{ finalPay.toFixed(2) }}</span>
        </div>
        <el-divider />
        <div class="checkout-row">
          <span>当前余额</span><span>¥{{ (walletBalance || 0).toFixed(2) }}</span>
        </div>
        <div class="checkout-detail">
          <p v-for="item in selected" :key="item.id">
            {{ item.productTitle }} × {{ item.quantity }} — ¥{{ (item.productPrice * item.quantity).toFixed(2) }}
          </p>
        </div>
        <el-alert v-if="walletBalance !== null && walletBalance < finalPay"
          title="余额不足，请先充值" type="error" :closable="false" style="margin-top:8px" />
        <el-alert v-else title="确认后将立即从余额中扣款" type="warning" :closable="false" style="margin-top:8px" />
      </div>
      <template #footer>
        <el-button @click="showCheckoutDialog = false">取消</el-button>
        <el-button type="primary" :loading="paying"
          :disabled="walletBalance !== null && walletBalance < finalPay"
          @click="confirmCheckout">确认支付 ¥{{ finalPay.toFixed(2) }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Goods } from '@element-plus/icons-vue'
import { cartApi, pointsApi } from '../api'

const items = ref([])
const selected = ref([])
const loading = ref(false)
const paying = ref(false)
const showCheckoutDialog = ref(false)
const walletBalance = ref(null)
const tableRef = ref()
const selectAll = ref(false)
const userPoints = ref(0)
const usePointsEnabled = ref(false)
const usePoints = ref(0)
const discountYuan = ref(0)

const maxUsablePoints = computed(() => Math.floor(userPoints.value / 100) * 100)
const pointsMarks = computed(() => {
  const m = {}
  for (let i = 0; i <= maxUsablePoints.value; i += 100) {
    m[i] = i === 0 ? '0' : `减¥${i / 100}`
  }
  return m
})

const checkoutTotal = computed(() =>
  selected.value.reduce((sum, row) => sum + row.productPrice * row.quantity, 0).toFixed(2)
)
const finalPay = computed(() => {
  const t = parseFloat(checkoutTotal.value) || 0
  return Math.max(0, t - discountYuan.value)
})

function calcDiscount() {
  const usable = Math.floor(usePoints.value / 100) * 100
  usePoints.value = usable
  discountYuan.value = usable / 100
}

function checkSelectable(row) {
  return row.productStatus === 1 && row.productStock > 0
}

function handleSelectionChange(val) {
  selected.value = val
  selectAll.value = val.length === items.value.filter(i => checkSelectable(i)).length
}

function toggleSelectAll(val) {
  if (val) {
    tableRef.value?.toggleAllSelection()
  } else {
    tableRef.value?.clearSelection()
  }
}

async function fetchCart() {
  loading.value = true
  try {
    const res = await cartApi.list()
    const data = res.data
    items.value = data.items || []
    walletBalance.value = data.walletBalance ?? null
    // 同时拉取积分
    try {
      const pts = await pointsApi.balance()
      userPoints.value = pts.data?.balance || 0
    } catch {}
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
  selected.value = selected.value.filter(i => i.id !== id)
}

async function confirmCheckout() {
  paying.value = true
  try {
    const ids = selected.value.map(i => i.id)
    const payload = { cartItemIds: ids }
    if (usePoints.value > 0) payload.usePoints = usePoints.value
    const res = await cartApi.checkout(payload)
    const msg = discountYuan.value > 0
      ? `已用${usePoints.value}积分抵扣¥${discountYuan.value}，实付¥${finalPay.value.toFixed(2)}`
      : `已扣款 ¥${finalPay.value.toFixed(2)}`
    ElMessage.success(msg)
    showCheckoutDialog.value = false
    usePointsEnabled.value = false
    usePoints.value = 0
    discountYuan.value = 0
    await fetchCart()
    selected.value = []
    if (res.data) {
      walletBalance.value = res.data.remainBalance
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '下单失败')
  } finally {
    paying.value = false
  }
}

onMounted(fetchCart)
</script>

<style scoped>
.product-cell { display: flex; align-items: center; gap: 12px; }
.cart-img { width: 64px; height: 64px; border-radius: 8px; flex-shrink: 0; }
.img-placeholder { width: 64px; height: 64px; display: flex; align-items: center; justify-content: center; background: #f5f7fa; border-radius: 8px; color: #c0c4cc; }
.product-info { flex: 1; min-width: 0; }
.seller { font-size: 12px; color: #909399; margin-top: 4px; }
.cart-footer { display: flex; align-items: center; gap: 16px; margin-top: 20px; padding-top: 16px; border-top: 1px solid #ebeef5; }
.cart-summary { display: flex; align-items: center; gap: 12px; margin-left: auto; }
.total-label { color: #606266; }
.total-price { font-size: 22px; font-weight: bold; color: #f56c6c; }
.checkout-info { }
.checkout-row { display: flex; justify-content: space-between; padding: 6px 0; }
.checkout-total { font-size: 20px; font-weight: bold; color: #f56c6c; }
.checkout-detail { font-size: 13px; color: #606266; max-height: 150px; overflow-y: auto; }
.checkout-detail p { margin: 4px 0; }
.insufficient { color: #f56c6c; }
.discount { color: #67c23a; font-weight: 600; }
.tip-text { font-size: 12px; color: #909399; }
.pay-row { padding: 8px 0; }
.pay-row .checkout-total { font-size: 24px; }
</style>
