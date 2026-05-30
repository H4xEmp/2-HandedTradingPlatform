<template>
  <div>
    <h2 style="margin-bottom:16px">我的订单</h2>

    <el-tabs v-model="tab">
      <el-tab-pane label="我购买的" name="buyer" />
      <el-tab-pane label="我售出的" name="seller" v-if="role >= 1" />
    </el-tabs>

    <el-row :gutter="12" style="margin-bottom:16px" v-if="tab === 'buyer'">
      <el-col :span="3" v-for="s in statuses" :key="s.value">
        <el-button :type="buyerStatus === s.value ? 'primary' : ''" size="small"
          style="width:100%" @click="buyerStatus = s.value; page = 1; fetchOrders()">{{ s.label }}</el-button>
      </el-col>
    </el-row>

    <div v-loading="loading">
      <el-empty v-if="!orders.length" description="暂无订单" />
      <template v-else>
        <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <el-tag :type="statusTag(order.status)">{{ statusText(order.status) }}</el-tag>
          </div>
          <div class="order-body">
            <el-image :src="getProduct(order.productId).images?.split(',')[0] || '/placeholder.jpg'"
              class="order-product-img" fit="cover" />
            <div class="order-product-info">
              <el-link type="primary" @click="$router.push(`/product/${order.productId}`)">
                {{ getProduct(order.productId).title || '商品ID:' + order.productId }}
              </el-link>
              <div class="order-meta">
                <span>¥{{ order.totalAmount?.toFixed(2) }}</span>
                <span>×{{ order.quantity }}</span>
                <span v-if="tab === 'buyer'">卖家ID：{{ order.sellerId }}</span>
                <span v-if="tab === 'seller'">买家ID：{{ order.buyerId }}</span>
              </div>
            </div>
          </div>
          <div class="order-time">
            <span v-if="order.payTime">付款：{{ format(order.payTime) }}</span>
            <span v-if="order.shipTime"> · 发货：{{ format(order.shipTime) }}</span>
            <span v-if="order.finishTime"> · 完成：{{ format(order.finishTime) }}</span>
            <span v-if="order.createTime"> · 创建：{{ format(order.createTime) }}</span>
          </div>
          <div class="order-actions" v-if="tab === 'buyer'">
            <el-button v-if="order.status === 0" type="success" size="small" @click="payOrder(order.id)">去付款</el-button>
            <el-button v-if="order.status === 0" type="danger" size="small" @click="cancelOrder(order.id, order.status)">取消订单</el-button>
            <el-button v-if="order.status === 3" type="warning" size="small" @click="requestReturn(order.id)">申请退货</el-button>
            <el-button v-if="order.status === 3" type="success" size="small" @click="openProductReview(order)">评价商品</el-button>
          </div>
          <div class="order-actions" v-if="tab === 'seller'">
            <el-button v-if="order.status === 3" type="success" size="small" @click="reviewBuyer(order)">评价买家</el-button>
            <el-button v-if="order.status === 5" type="warning" size="small" @click="reviewReturn(order.id, true)">同意退货</el-button>
            <el-button v-if="order.status === 5" type="danger" size="small" @click="reviewReturn(order.id, false)">拒绝退货</el-button>
          </div>
        </el-card>

        <div class="pagination">
          <el-pagination background layout="prev, pager, next" :total="total" :page-size="10"
            v-model:current-page="page" @current-change="fetchOrders" />
        </div>
      </template>
    </div>

    <!-- 评价商品弹窗 -->
    <el-dialog v-model="showProductReview" title="评价商品" width="380px">
      <el-form v-if="reviewingOrder">
        <el-form-item label="评分"><el-rate v-model="productRating" show-score /></el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="productComment" type="textarea" :rows="3" placeholder="描述商品实际情况..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProductReview = false">取消</el-button>
        <el-button type="primary" @click="submitProductReview">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 评价买家弹窗 -->
    <el-dialog v-model="showBuyerReview" title="评价买家" width="380px">
      <el-form v-if="reviewingOrder">
        <el-form-item label="买家ID">{{ reviewingOrder.buyerId }}</el-form-item>
        <el-form-item label="订单号">{{ reviewingOrder.orderNo }}</el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="buyerRating" show-score />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="buyerComment" type="textarea" :rows="3" placeholder="描述买家的表现..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBuyerReview = false">取消</el-button>
        <el-button type="primary" @click="submitBuyerReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, reviewApi, productApi } from '../api'

const role = computed(() => parseInt(localStorage.getItem('role') || '0'))
const tab = ref('buyer')
const buyerStatus = ref(-1)
const orders = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const productMap = ref({})

const statuses = [
  { label: '全部', value: -1 },
  { label: '待付款', value: 0 },
  { label: '已付款', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 },
  { label: '退款中', value: 5 },
]

const statusTexts = ['待付款', '已付款', '已发货', '已完成', '已取消', '退款中', '已退货']
function statusText(s) { return statusTexts[s] || '未知' }
function statusTag(s) {
  const map = ['info', '', '', 'success', 'info', 'warning', 'info']
  return map[s] || ''
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = { page: page.value, size: 10 }
    if (buyerStatus.value >= 0) params.status = buyerStatus.value
    const apiFn = tab.value === 'buyer' ? orderApi.buyerOrders : orderApi.sellerOrders
    const res = await apiFn(params)
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
    // 批量拉取商品详情
    const pids = [...new Set(orders.value.map(o => o.productId))]
    await Promise.all(pids.map(async pid => {
      try {
        const r = await productApi.detail(pid)
        productMap.value[pid] = r.data
      } catch {}
    }))
  } finally { loading.value = false }
}

function getProduct(pid) { return productMap.value[pid] || {} }

async function payOrder(id) {
  await orderApi.pay(id)
  ElMessage.success('支付成功')
  fetchOrders()
}

async function shipOrder(id) {
  await orderApi.ship(id)
  ElMessage.success('已发货')
  fetchOrders()
}

async function confirmReceive(id) {
  await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'warning' })
  await orderApi.confirm(id)
  ElMessage.success('已确认收货')
  fetchOrders()
}

async function cancelOrder(id, status) {
  const msg = status === 1 ? '已付款订单取消需商家审核同意后才退款，确定申请取消？' : '确定取消此订单？'
  await ElMessageBox.confirm(msg, '取消订单', { type: 'warning' })
  await orderApi.cancel(id)
  ElMessage.success(status === 1 ? '取消申请已提交，等待商家审核' : '已取消')
  fetchOrders()
}

async function requestReturn(id) {
  await ElMessageBox.confirm('确定申请退货？收货24小时内有效', '申请退货', { type: 'warning' })
  try {
    await orderApi.requestReturn(id)
    ElMessage.success('退货申请已提交')
    fetchOrders()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '申请失败')
  }
}

async function reviewReturn(id, approve) {
  await orderApi.reviewReturn(id, approve)
  ElMessage.success(approve ? '已同意退货' : '已拒绝退货')
  fetchOrders()
}

// 评价商品
const showProductReview = ref(false)
const productRating = ref(5)
const productComment = ref('')

function openProductReview(order) {
  reviewingOrder.value = order
  productRating.value = 5
  productComment.value = ''
  showProductReview.value = true
}

async function submitProductReview() {
  try {
    await reviewApi.create({
      orderId: reviewingOrder.value.id,
      productId: reviewingOrder.value.productId,
      rating: productRating.value,
      content: productComment.value
    })
    ElMessage.success('评价成功')
    showProductReview.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '评价失败')
  }
}

// 评价买家
const showBuyerReview = ref(false)
const reviewingOrder = ref(null)
const buyerRating = ref(0)
const buyerComment = ref('')

function reviewBuyer(order) {
  reviewingOrder.value = order
  buyerRating.value = 5
  buyerComment.value = ''
  showBuyerReview.value = true
}

async function submitBuyerReview() {
  try {
    await reviewApi.create({
      orderId: reviewingOrder.value.id,
      rating: buyerRating.value,
      content: buyerComment.value
    })
    ElMessage.success('已评价买家')
    showBuyerReview.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '评价失败')
  }
}

function format(s) {
  return s ? new Date(s).toLocaleString('zh-CN') : ''
}

onMounted(fetchOrders)
watch(tab, () => { page.value = 1; fetchOrders() })
</script>

<style scoped>
.order-card { margin-bottom: 12px; cursor: default; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.order-no { font-size: 12px; color: #909399; }
.order-body { display: flex; gap: 14px; }
.order-product-img { width: 80px; height: 80px; border-radius: 10px; flex-shrink: 0; background: #f5f7fa; }
.order-product-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; }
.order-meta { display: flex; gap: 16px; font-size: 13px; color: #909399; margin-top: 4px; }
.order-time { font-size: 12px; color: #909399; margin-top: 8px; }
.order-actions { display: flex; gap: 8px; margin-top: 10px; justify-content: flex-end; }
.pagination { display: flex; justify-content: center; margin-top: 20px; }
</style>
