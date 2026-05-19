<template>
  <div>
    <h2 style="margin-bottom:16px">我的消息</h2>
    <div v-loading="loading">
      <el-empty v-if="!conversations.length" description="暂无消息" />
      <el-card v-for="conv in conversations" :key="conv.userId"
        class="conv-card" shadow="hover" @click="$router.push(`/chat/${conv.userId}?name=${encodeURIComponent(conv.name)}&productId=${conv.productId || ''}`)">
        <div class="conv-row">
          <el-avatar :size="40">{{ (conv.name || '?')[0] }}</el-avatar>
          <div class="conv-info">
            <div class="conv-name">
              {{ conv.name }}
              <el-tag v-if="conv.productTitle" size="small" type="info" style="margin-left:8px">{{ conv.productTitle }}</el-tag>
            </div>
            <div class="conv-last">{{ conv.lastContent }}</div>
          </div>
          <div class="conv-time">{{ formatTime(conv.lastTime) }}</div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { messageApi, productApi, authApi } from '../api'

const loading = ref(false)
const conversations = ref([])

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return d.toLocaleDateString('zh-CN')
}

async function getUserName(uid) {
  try {
    const res = await authApi.getUserById(uid)
    return res.data?.nickname || ('用户' + uid)
  } catch { return '用户' + uid }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await messageApi.conversations()
    const all = res.data || []
    const myId = Number(localStorage.getItem('userId') || 0)
    const map = new Map()
    for (const m of all) {
      const otherId = m.senderId === myId ? m.receiverId : m.senderId
      if (!map.has(otherId)) {
        map.set(otherId, { ...m, userId: otherId })
      }
    }
    const result = []
    for (const [uid, m] of map) {
      const name = await getUserName(uid)
      let productTitle = ''
      if (m.productId) {
        try {
          const r = await productApi.detail(m.productId)
          productTitle = r.data?.title || ''
        } catch {}
      }
      result.push({
        userId: uid,
        name,
        lastContent: m.content,
        lastTime: m.createTime,
        productId: m.productId,
        productTitle
      })
    }
    conversations.value = result
  } finally { loading.value = false }
})
</script>

<style scoped>
.conv-card { margin-bottom: 8px; cursor: pointer; }
.conv-row { display: flex; align-items: center; gap: 12px; }
.conv-info { flex: 1; min-width: 0; }
.conv-name { font-weight: 500; }
.conv-last { font-size: 13px; color: #909399; margin-top: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.conv-time { font-size: 12px; color: #c0c4cc; white-space: nowrap; }
</style>
