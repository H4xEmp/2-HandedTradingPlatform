<template>
  <div>
    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <div class="user-header">
        <el-avatar :size="64">{{ (username || '?')[0] }}</el-avatar>
        <div>
          <h2>{{ username }}</h2>
          <p class="user-meta">余额：<strong>¥{{ wallet?.balance?.toFixed(2) || '0.00' }}</strong> | 积分：<strong>{{ points?.balance || 0 }}</strong></p>
        </div>
        <div style="margin-left:auto;display:flex;gap:8px">
          <el-button size="small" @click="showRecharge = true">充值</el-button>
          <el-button size="small" @click="showPassword = true">改密</el-button>
          <el-button size="small" @click="openEdit">编辑资料</el-button>
        </div>
      </div>
    </el-card>

    <el-tabs v-model="activeTab" style="margin-top:20px">
      <el-tab-pane label="钱包流水" name="wallet" />
      <el-tab-pane label="积分记录" name="points" />
      <el-tab-pane label="我的商品" name="products" />
      <el-tab-pane label="我的评价" name="reviews" />
    </el-tabs>

    <!-- 钱包流水 -->
    <div v-if="activeTab === 'wallet'" v-loading="recLoading">
      <el-empty v-if="!records.length" description="暂无流水" />
      <el-table :data="records" v-else>
        <el-table-column prop="description" label="说明" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }">
            <span :style="{ color: [1,4,5].includes(row.type) ? '#67c23a' : '#f56c6c' }">
              {{ [1,4,5].includes(row.type) ? '+' : '-' }}¥{{ row.amount?.toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="recordTypeTag(row.type)" size="small">{{ recordTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ format(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 积分记录 -->
    <div v-if="activeTab === 'points'" v-loading="ptsLoading">
      <el-empty v-if="!ptsRecords.length" description="暂无积分记录" />
      <el-table :data="ptsRecords" v-else>
        <el-table-column prop="description" label="说明" />
        <el-table-column label="积分" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.points > 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.points > 0 ? '+' : '' }}{{ row.points }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="ptsTypeTag(row.type)" size="small">{{ ptsTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ format(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 我的商品 -->
    <div v-if="activeTab === 'products'" v-loading="prodLoading">
      <el-button type="primary" size="small" @click="$router.push('/publish')" style="margin-bottom:12px" v-if="role >= 1">+ 发布商品</el-button>
      <el-empty v-if="!myProducts.length" description="暂无商品" />
      <el-table :data="myProducts" v-else>
        <el-table-column prop="title" label="名称" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column label="价格" width="100"><template #default="{ row }">¥{{ row.price }}</template></el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="productStatusTag(row.status)" size="small">{{ productStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push(`/product/${row.id}`)">查看</el-button>
            <el-button text type="danger" size="small" @click="deleteProduct(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 我的评价 -->
    <div v-if="activeTab === 'reviews'" v-loading="revLoading">
      <el-empty v-if="!myReviews.length" description="暂无评价" />
      <el-card v-for="r in myReviews" :key="r.id" class="review-card">
        <div class="review-header">
          <span>商品ID：{{ r.productId }} | </span>
          <el-rate :model-value="r.rating" disabled show-score size="small" />
          <span v-if="r.serviceRating"> | 服务：</span>
          <el-rate v-if="r.serviceRating" :model-value="r.serviceRating" disabled size="small" />
        </div>
        <div class="review-content" v-if="r.content">{{ r.content }}</div>
        <div class="review-time">{{ format(r.createTime) }}</div>
      </el-card>
    </div>

    <!-- 充值弹窗 -->
    <el-dialog v-model="showRecharge" title="钱包充值" width="360px">
      <el-form @submit.prevent="doRecharge">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="1" :step="10" style="width:100%" />
        </el-form-item>
        <el-alert title="模拟充值，不对接真实支付" type="info" :closable="false" />
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" :loading="recharging" @click="doRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 改密弹窗 -->
    <el-dialog v-model="showPassword" title="修改密码" width="360px">
      <el-form :model="pwdForm" ref="pwdRef">
        <el-form-item label="原密码"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPassword = false">取消</el-button>
        <el-button type="primary" @click="doChangePassword">确认</el-button>
      </template>
    </el-dialog>

    <!-- 编辑资料弹窗 -->
    <el-dialog v-model="showEdit" title="编辑资料" width="400px">
      <el-form :model="editForm">
        <el-form-item label="昵称"><el-input v-model="editForm.nickname" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="editForm.email" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="editForm.city" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender">
            <el-radio :value="0">未知</el-radio>
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="银行账号">
          <el-input v-model="editForm.bankAccount" maxlength="16" show-word-limit placeholder="16位数字" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" @click="doUpdateInfo">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authApi, productApi, walletApi, pointsApi, reviewApi } from '../api'

const username = ref(localStorage.getItem('username') || '')
const role = computed(() => parseInt(localStorage.getItem('role') || '0'))
const activeTab = ref('wallet')
const wallet = ref(null)
const points = ref(null)
const records = ref([])
const ptsRecords = ref([])
const myProducts = ref([])
const myReviews = ref([])
const recLoading = ref(false)
const ptsLoading = ref(false)
const prodLoading = ref(false)
const revLoading = ref(false)
const showRecharge = ref(false)
const showPassword = ref(false)
const showEdit = ref(false)
const recharging = ref(false)
const rechargeAmount = ref(100)
const pwdForm = ref({ oldPassword: '', newPassword: '' })
const editForm = ref({ nickname: '', email: '', phone: '', city: '', gender: 0, bankAccount: '' })

const recordTypes = { 1: '充值', 2: '提现', 3: '支付', 4: '收入', 5: '退款' }
function recordTypeText(t) { return recordTypes[t] || '未知' }
function recordTypeTag(t) { return t === 3 ? 'danger' : 'success' }

const ptsTypes = { 1: '购物奖励', 2: '签到', 3: '评价奖励', 4: '消费抵扣' }
function ptsTypeText(t) { return ptsTypes[t] || '未知' }
function ptsTypeTag(t) { return t === 4 ? 'warning' : 'success' }

const productStatusMap = { 0: { text: '已下架', tag: 'info' }, 1: { text: '在售', tag: 'success' }, 2: { text: '已售罄', tag: 'info' }, 3: { text: '待审核', tag: 'warning' } }
function productStatusText(s) { return productStatusMap[s]?.text || '未知' }
function productStatusTag(s) { return productStatusMap[s]?.tag || 'info' }

async function fetchData() {
  try {
    const [w, r] = await Promise.all([walletApi.balance(), walletApi.records()])
    wallet.value = w.data
    records.value = r.data || []
  } catch (e) {
    console.warn('钱包数据加载失败:', e)
  }
  try {
    const p = await pointsApi.balance()
    points.value = p.data
    console.log('积分余额:', p.data)
  } catch (e) {
    console.warn('积分余额加载失败:', e)
  }
  try {
    const res = await productApi.myList()
    myProducts.value = res.data?.records || res.data || []
  } catch (e) {
    console.warn('商品列表加载失败:', e)
  }
}

async function fetchPtsRecords() {
  ptsLoading.value = true
  try {
    const res = await pointsApi.records()
    ptsRecords.value = res.data || []
    console.log('积分记录:', ptsRecords.value.length, '条')
  } catch (e) {
    console.warn('积分记录加载失败:', e)
  } finally { ptsLoading.value = false }
}

// 切换 tab 时重新加载
watch(activeTab, (tab) => {
  if (tab === 'points') fetchPtsRecords()
})

async function fetchReviews() {
  revLoading.value = true
  try {
    const info = await authApi.getInfo()
    const userId = info.data?.id
    if (userId) {
      const res = await reviewApi.userReviews(userId)
      myReviews.value = res.data || []
    }
  } finally { revLoading.value = false }
}

async function doRecharge() {
  recharging.value = true
  try {
    await walletApi.recharge({ amount: rechargeAmount.value })
    ElMessage.success('充值成功')
    showRecharge.value = false
    fetchData()
  } catch { ElMessage.error('充值失败') }
  finally { recharging.value = false }
}

async function doChangePassword() {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) return ElMessage.warning('请填写完整')
  try {
    await authApi.updatePassword(pwdForm.value)
    ElMessage.success('密码已修改')
    showPassword.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  }
}

async function openEdit() {
  try {
    const res = await authApi.getInfo()
    const u = res.data
    editForm.value = { nickname: u.nickname || '', email: u.email || '', phone: u.phone || '', city: u.city || '', gender: u.gender ?? 0, bankAccount: u.bankAccount || '' }
  } catch {}
  showEdit.value = true
}

async function doUpdateInfo() {
  if (editForm.value.bankAccount && !/^\d{16}$/.test(editForm.value.bankAccount)) {
    return ElMessage.warning('银行账号须为16位数字')
  }
  try {
    await authApi.updateInfo(editForm.value)
    ElMessage.success('资料已更新')
    showEdit.value = false
  } catch { ElMessage.error('更新失败') }
}

async function deleteProduct(id) {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  await productApi.delete(id)
  myProducts.value = myProducts.value.filter(p => p.id !== id)
  ElMessage.success('已删除')
}

function format(s) { return s ? new Date(s).toLocaleString('zh-CN') : '' }

onMounted(() => { fetchData(); fetchReviews(); fetchPtsRecords() })
</script>

<style scoped>
.user-card { }
.user-header { display: flex; align-items: center; gap: 16px; }
.user-meta { color: #606266; font-size: 14px; margin-top: 4px; }
.review-card { margin-bottom: 8px; }
.review-header { display: flex; align-items: center; gap: 8px; }
.review-content { font-size: 14px; color: #606266; margin-top: 6px; }
.review-time { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
