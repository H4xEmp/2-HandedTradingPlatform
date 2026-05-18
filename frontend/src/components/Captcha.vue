<template>
  <div class="captcha-wrap">
    <el-input v-model="inputVal" :placeholder="placeholder" @input="onInput" />
    <div class="captcha-img-wrap" @click="refresh" title="点击换一张">
      <img :src="current.img" :alt="current.alt" />
      <el-icon class="refresh-icon"><Refresh /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

const CAPTCHAS = [
  { img: '/captcha/c1.png', answer: 'FHZJ' },
  { img: '/captcha/c2.png', answer: 'dYmg' },
  { img: '/captcha/c3.png', answer: 'QUhV' },
  { img: '/captcha/c4.png', answer: 'Zut6' },
  { img: '/captcha/c5.png', answer: 'pKcd' },
  { img: '/captcha/c6.png', answer: 'WZS3' },
  { img: '/captcha/c7.png', answer: 'LimW' },
  { img: '/captcha/c8.png', answer: '5Szg' },
  { img: '/captcha/c9.png', answer: 'PSW6' },
  { img: '/captcha/c10.png', answer: 'vHqA' },
]

const props = defineProps({
  modelValue: String,
  placeholder: { type: String, default: '请输入验证码' }
})
const emit = defineEmits(['update:modelValue', 'validate'])

const inputVal = ref(props.modelValue || '')
const current = ref(pick())

function pick() {
  return CAPTCHAS[Math.floor(Math.random() * CAPTCHAS.length)]
}

function refresh() {
  current.value = pick()
  inputVal.value = ''
  emit('update:modelValue', '')
  emit('validate', false)
}

function onInput(val) {
  emit('update:modelValue', val)
  emit('validate', val.trim() === current.value.answer)
}

// 暴露 refresh 供父组件调用（如提交失败后刷新）
defineExpose({ refresh })
</script>

<style scoped>
.captcha-wrap { display: flex; gap: 8px; align-items: center; }
.captcha-wrap .el-input { flex: 1; }
.captcha-img-wrap { position: relative; cursor: pointer; flex-shrink: 0; border-radius: 6px; overflow: hidden; border: 1px solid #dcdfe6; }
.captcha-img-wrap img { display: block; height: 40px; width: 120px; object-fit: cover; }
.refresh-icon { position: absolute; bottom: 4px; right: 4px; color: #fff; font-size: 12px; background: rgba(0,0,0,.3); border-radius: 50%; padding: 2px; }
</style>
