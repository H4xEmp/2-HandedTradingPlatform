<template>
  <div class="pending-container">
    <el-result icon="warning" title="账号审核中" sub-title="您的账号正在等待管理员审核，审核通过后即可登录使用。">
      <template #extra>
        <el-button @click="$router.push('/login')">返回登录</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.pending-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; }
</style>
