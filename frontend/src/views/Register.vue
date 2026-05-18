<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <template #header><h2 class="auth-title">注册</h2></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-16位字母或数字" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="显示给其他用户的名称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入学校邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="至少6位" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" show-password />
        </el-form-item>
        <el-form-item label="验证码" prop="captcha">
          <Captcha v-model="form.captcha" ref="captchaRef" @validate="val => captchaValid = val" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="submit">注册</el-button>
        </el-form-item>
        <div class="auth-footer">
          已有账号？<el-link type="primary" @click="$router.push('/login')">立即登录</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import Captcha from '../components/Captcha.vue'

const router = useRouter()
const formRef = ref()
const captchaRef = ref()
const loading = ref(false)
const captchaValid = ref(false)
const form = ref({ username: '', nickname: '', email: '', password: '', confirmPassword: '', captcha: '' })

const validateConfirm = (rule, value, callback) => {
  if (value !== form.value.password) callback(new Error('两次密码不一致'))
  else callback()
}
const validateCaptcha = (rule, value, callback) => {
  if (!captchaValid.value) callback(new Error('验证码错误'))
  else callback()
}

const rules = {
  username: [{ required: true, pattern: /^[a-zA-Z0-9]{4,16}$/, message: '4-16位字母或数字', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ required: true, type: 'email', message: '请输入有效邮箱', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
  captcha: [{ required: true, validator: validateCaptcha, trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await authApi.register(form.value)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    captchaRef.value.refresh()
    ElMessage.error(e.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; }
.auth-card { width: 460px; }
.auth-title { text-align: center; font-size: 22px; }
.auth-footer { text-align: center; color: #909399; font-size: 14px; }
</style>
