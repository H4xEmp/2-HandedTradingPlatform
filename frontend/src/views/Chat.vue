<template>
  <div class="chat-page">
    <el-button text @click="$router.back()" style="margin-bottom:8px">← 返回</el-button>
    <XChat
      ref="chatRef"
      :height="'calc(100vh - 140px)'"
      :messages="chatMessages"
      :service-name="chatTitle"
      :service-online="true"
      :user-avatar="myAvatar"
      placeholder="输入消息..."
      empty-text="暂无消息，发送第一条消息开始对话"
      @send-message="handleSend"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { messageApi, authApi } from '../api'

const route = useRoute()
const targetUserId = ref(Number(route.params.userId))
const productId = ref(route.query.productId ? Number(route.query.productId) : null)
const chatMessages = ref([])
const chatTitle = ref('对话中...')

let timer = null

function formatMessages(raw) {
  const myId = Number(localStorage.getItem('userId') || 0)
  return raw.map(m => ({
    id: m.id,
    type: m.senderId === myId ? 'user' : 'service',
    content: m.content,
    timestamp: m.createTime ? new Date(m.createTime).getTime() : Date.now(),
    status: 'sent'
  }))
}

async function loadMessages() {
  try {
    const res = await messageApi.chat(targetUserId.value, productId.value)
    chatMessages.value = formatMessages(res.data || [])
  } catch {}
}

async function handleSend(content) {
  try {
    await messageApi.send({
      receiverId: targetUserId.value,
      productId: productId.value,
      content
    })
    await loadMessages()
  } catch (e) {
    ElMessage.error('发送失败')
  }
}

onMounted(async () => {
  // 从 URL 参数获取对方名称，或通过 API 查询
  if (route.query.name) {
    chatTitle.value = decodeURIComponent(route.query.name)
  } else {
    try {
      const r = await authApi.getUserById(targetUserId.value)
      chatTitle.value = r.data?.nickname || ('用户' + targetUserId.value)
    } catch {
      chatTitle.value = '用户' + targetUserId.value
    }
  }
  // 确保 userId 已存储（从 info 接口获取）
  if (!localStorage.getItem('userId')) {
    try {
      const info = await authApi.getInfo()
      localStorage.setItem('userId', info.data?.id || '')
    } catch {}
  }
  await loadMessages()
  timer = setInterval(loadMessages, 3000)
})
onUnmounted(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.chat-page { max-width: 700px; margin: 0 auto; }
</style>
