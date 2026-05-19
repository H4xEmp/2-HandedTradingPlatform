<template>
  <el-container class="app-container">
    <el-header>
      <div class="nav-bar">
        <div class="logo" @click="$router.push('/')">🎓 校园二手市场</div>
        <el-menu mode="horizontal" :router="true" :default-active="$route.path" class="nav-menu">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/products">全部商品</el-menu-item>
          <el-menu-item index="/publish" v-if="isLoggedIn && role >= 1">发布商品</el-menu-item>
          <el-menu-item index="/cart" v-if="isLoggedIn">购物车</el-menu-item>
          <el-menu-item index="/orders" v-if="isLoggedIn">订单</el-menu-item>
          <el-menu-item index="/messages" v-if="isLoggedIn">消息</el-menu-item>
        </el-menu>
        <div class="nav-right">
          <template v-if="isLoggedIn">
            <el-button text @click="$router.push('/user')"><el-icon style="margin-right:4px"><User /></el-icon>{{ username }}</el-button>
            <el-button @click="doLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button @click="showLogin = true">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
    <el-footer>© 2026 校园二手交易市场</el-footer>

    <!-- 登录弹窗 -->
    <el-dialog v-model="showLogin" title="登录" width="380px" :close-on-click-modal="false" center>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="70px" @keyup.enter="doLogin">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loginLoading" style="width:100%" @click="doLogin">登 录</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align:center">
        还没有账号？<el-link type="primary" @click="showLogin = false; $router.push('/register')">立即注册</el-link>
        &nbsp;|&nbsp;
        商家入驻：<el-link type="warning" @click="showLogin = false; $router.push('/register-merchant')">商家注册</el-link>
      </div>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from './api'

const router = useRouter()
const isLoggedIn = ref(false)
const username = ref('')
const role = ref(0)

// 登录弹窗
const showLogin = ref(false)
const loginLoading = ref(false)
const loginFormRef = ref()
const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function refreshAuth() {
  isLoggedIn.value = !!localStorage.getItem('token')
  username.value = localStorage.getItem('username') || ''
  role.value = parseInt(localStorage.getItem('role') || '0')
}

async function doLogin() {
  await loginFormRef.value.validate()
  loginLoading.value = true
  try {
    const res = await authApi.login(loginForm)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.user.nickname || res.data.user.username)
    localStorage.setItem('userId', res.data.user.id || '')
    localStorage.setItem('email', res.data.user.email || '')
    localStorage.setItem('role', res.data.user.role ?? 0)
    ElMessage.success('登录成功')
    showLogin.value = false
    loginForm.username = ''
    loginForm.password = ''
    refreshAuth()
  } catch (e) {
    const msg = e.response?.data?.message || ''
    if (msg.includes('待审核')) {
      showLogin.value = false
      router.push('/pending')
    } else {
      ElMessage.error(msg || '用户名或密码错误')
    }
  } finally {
    loginLoading.value = false
  }
}

watch(() => router.currentRoute.value.fullPath, refreshAuth)
window.addEventListener('focus', refreshAuth)
onMounted(refreshAuth)

function doLogout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
  localStorage.removeItem('email')
  localStorage.removeItem('role')
  refreshAuth()
  router.push('/')
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { background: #f5f7fa; font-family: 'PingFang SC', sans-serif; }
.app-container { min-height: 100vh; }
.el-header { background: #ffd500; box-shadow: none; border-bottom: none; padding: 0 24px; height: 84px !important; display: flex; align-items: center; }
.nav-bar { display: flex; align-items: center; width: 100%; gap: 20px; }
.logo { font-size: 22px; font-weight: 700; color: #333; cursor: pointer; white-space: nowrap; line-height: 1; }
.logo:hover { color: #333; }
.nav-menu { flex: 1; border-bottom: none !important; background: transparent; }
.nav-menu .el-menu-item { height: 84px !important; line-height: 84px !important; color: #555; font-weight: 500; font-size: 15px; display: inline-flex; align-items: center; }
.nav-menu .el-menu-item:hover { color: #333 !important; background: rgba(0,0,0,0.04) !important; border-bottom-color: transparent !important; }
.nav-menu .el-menu-item.is-active { color: #333 !important; font-weight: 600; background: transparent !important; border-bottom: 2px solid #333 !important; }
.el-menu--horizontal { border-bottom: none !important; }
.el-menu--horizontal > .el-menu-item { height: 84px !important; line-height: 84px !important; padding: 0 16px !important; display: inline-flex !important; align-items: center !important; }
.el-menu--horizontal > .el-menu-item:focus { background: transparent !important; }
.nav-right { display: flex; gap: 8px; align-items: center; flex-shrink: 0; line-height: 1; }
.nav-right .el-button { color: #333; font-weight: 500; font-size: 15px; }
.nav-right .el-button:hover { color: #000; background: rgba(0,0,0,0.05) !important; }
.nav-right .el-button:focus { background: transparent !important; }
.nav-right .el-button--primary { background: #333; border-color: #333; color: #ffd500; font-weight: 600; }
.nav-right .el-button--primary:hover { background: #444 !important; border-color: #444; color: #ffd500; }
.nav-right .el-button--primary:focus { background: #333 !important; }
.el-main { padding: 24px; max-width: 1600px; margin: 0 auto; width: 100%; }
.el-footer { text-align: center; color: #999; padding: 20px; }
</style>
