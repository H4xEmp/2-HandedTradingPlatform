<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <template #header><h2 class="auth-title">注册</h2></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="注册类型">
          <el-radio-group v-model="isMerchant">
            <el-radio :value="false">普通用户</el-radio>
            <el-radio :value="true">商家</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-16位字母或数字" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="显示给其他用户的名称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="至少6位" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" show-password />
        </el-form-item>

        <!-- 商家额外字段 -->
        <template v-if="isMerchant">
          <el-divider>商家信息</el-divider>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" />
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="银行账号" prop="bankAccount">
            <el-input v-model="form.bankAccount" placeholder="16位银行卡号" maxlength="16" />
          </el-form-item>
          <el-form-item label="营业执照" prop="businessLicense">
            <el-upload action="/api/upload/image" :headers="uploadHeaders" :show-file-list="false"
              accept="image/*" :on-success="res => form.businessLicense = res.data" :on-error="() => ElMessage.error('营业执照上传失败')">
              <el-image v-if="form.businessLicense" :src="form.businessLicense" style="width:120px;height:80px;object-fit:cover" />
              <el-button v-else>点击上传</el-button>
            </el-upload>
          </el-form-item>
          <el-form-item label="身份证" prop="idCardImage">
            <el-upload action="/api/upload/image" :headers="uploadHeaders" :show-file-list="false"
              accept="image/*" :on-success="res => form.idCardImage = res.data" :on-error="() => ElMessage.error('身份证上传失败')">
              <el-image v-if="form.idCardImage" :src="form.idCardImage" style="width:120px;height:80px;object-fit:cover" />
              <el-button v-else>点击上传</el-button>
            </el-upload>
          </el-form-item>
        </template>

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
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import Captcha from '../components/Captcha.vue'

const router = useRouter()
const formRef = ref()
const captchaRef = ref()
const loading = ref(false)
const captchaValid = ref(false)
const isMerchant = ref(false)

const form = ref({
  username: '', nickname: '', email: '', password: '', confirmPassword: '', captcha: '',
  realName: '', gender: 1, phone: '', bankAccount: '', businessLicense: '', idCardImage: ''
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

// 切换类型时清空商家字段验证
watch(isMerchant, () => formRef.value?.clearValidate())

const validateConfirm = (rule, value, callback) =>
  value !== form.value.password ? callback(new Error('两次密码不一致')) : callback()
const validateCaptcha = (rule, value, callback) =>
  !captchaValid.value ? callback(new Error('验证码错误')) : callback()

const rules = computed(() => ({
  username: [{ required: true, pattern: /^[a-zA-Z0-9]{4,16}$/, message: '4-16位字母或数字', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ required: true, type: 'email', message: '请输入有效邮箱', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
  captcha: [{ required: true, validator: validateCaptcha, trigger: 'blur' }],
  ...(isMerchant.value ? {
    realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
    phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入有效手机号', trigger: 'blur' }],
    bankAccount: [{ required: true, pattern: /^\d{16}$/, message: '请输入16位银行卡号', trigger: 'blur' }],
    businessLicense: [{ required: true, message: '请上传营业执照', trigger: 'change' }],
    idCardImage: [{ required: true, message: '请上传身份证', trigger: 'change' }],
  } : {})
}))

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await authApi.register({ ...form.value, isMerchant: isMerchant.value })
    ElMessage.success('注册成功，请等待管理员审核后登录')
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
.auth-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; padding: 24px 0; }
.auth-card { width: 500px; }
.auth-title { text-align: center; font-size: 22px; }
.auth-footer { text-align: center; color: #909399; font-size: 14px; }
</style>
