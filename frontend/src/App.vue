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
        </el-menu>
        <div class="nav-right">
          <template v-if="isLoggedIn">
            <el-button text @click="$router.push('/user')">{{ username }}</el-button>
            <el-button @click="logout">退出</el-button>
          </template>
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
    <el-footer>© 2026 校园二手交易市场</el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const username = computed(() => localStorage.getItem('username') || '我的')
const role = computed(() => parseInt(localStorage.getItem('role') || '0'))

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('email')
  localStorage.removeItem('role')
  router.push('/login')
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { background: #f5f7fa; font-family: 'PingFang SC', sans-serif; }
.app-container { min-height: 100vh; }
.el-header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,.08); padding: 0 24px; height: 60px !important; }
.nav-bar { display: flex; align-items: center; height: 60px; gap: 16px; }
.logo { font-size: 20px; font-weight: bold; color: #409eff; cursor: pointer; white-space: nowrap; }
.nav-menu { flex: 1; border-bottom: none; }
.nav-right { display: flex; gap: 8px; align-items: center; }
.el-main { padding: 24px; max-width: 1200px; margin: 0 auto; width: 100%; }
.el-footer { text-align: center; color: #999; padding: 20px; }
</style>
