<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <template #header><h2 class="auth-title">登录</h2></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password @keyup.enter="submit" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%" @click="submit">登录</el-button>
        </el-form-item>
        <div class="auth-footer">
          还没有账号？<el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
          &nbsp;|&nbsp; 商家入驻：<el-link type="warning" @click="$router.push('/register-merchant')">商家注册</el-link>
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

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await authApi.login(form.value)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.user.nickname || res.data.user.username)
    localStorage.setItem('email', res.data.user.email || '')
    localStorage.setItem('role', res.data.user.role ?? 0)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    const msg = e.response?.data?.message || ''
    if (msg.includes('待审核')) {
      router.push('/pending')
    } else {
      ElMessage.error(msg || '用户名或密码错误')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; }
.auth-card { width: 420px; }
.auth-title { text-align: center; font-size: 22px; }
.auth-footer { text-align: center; color: #909399; font-size: 14px; }
</style>
