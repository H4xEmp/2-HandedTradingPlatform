<template>
  <el-container style="min-height:100vh">
    <el-aside width="200px" style="background:#001529">
      <div style="color:#fff;font-size:16px;font-weight:bold;padding:20px 24px;border-bottom:1px solid #1f3a5f">
        管理后台
      </div>
      <el-menu router background-color="#001529" text-color="#ccc" active-text-color="#fff"
        :default-active="$route.path">
        <el-menu-item index="/admin/dashboard">概览</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/products">商品审核</el-menu-item>
        <el-menu-item index="/admin/merchants">商家审核</el-menu-item>
        <el-menu-item index="/admin/merchant-levels">商家等级</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#fff;display:flex;align-items:center;justify-content:flex-end;
        padding:0 24px;box-shadow:0 1px 4px rgba(0,0,0,.1)">
        <el-button text @click="logout">退出登录</el-button>
      </el-header>
      <el-main style="background:#f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
function logout() {
  localStorage.clear()
  router.push('/admin/login')
}
</script>
