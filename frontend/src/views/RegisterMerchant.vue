<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <template #header><h2 class="auth-title">商家入驻申请</h2></template>
      <el-alert type="info" :closable="false" style="margin-bottom:16px"
        description="提交后需等待管理员审核，审核通过后方可登录使用" show-icon />
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-16位字母或数字" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="MALE">男</el-radio>
            <el-radio value="FEMALE">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="银行账号" prop="bankAccount">
          <el-input v-model="form.bankAccount" placeholder="16位银行卡号" maxlength="16" />
        </el-form-item>
        <el-form-item label="身份证" prop="idCardUrl">
          <el-upload action="/api/upload/image" :limit="1" list-type="picture-card"
            :file-list="idCardFiles" :on-success="(res, file) => onUpload(res, file, 'idCard')"
            :on-error="onUploadError" :on-remove="() => removeFile('idCard')">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="营业执照" prop="licenseUrl">
          <el-upload action="/api/upload/image" :limit="1" list-type="picture-card"
            :file-list="licenseFiles" :on-success="(res, file) => onUpload(res, file, 'license')"
            :on-error="onUploadError" :on-remove="() => removeFile('license')">
            <el-icon><Plus /></el-icon>
          </el-upload>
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
          <el-button type="primary" :loading="loading" style="width:100%" @click="submit">提交申请</el-button>
        </el-form-item>
        <div class="auth-footer">
          普通用户？<el-link type="primary" @click="$router.push('/register')">普通注册</el-link>
          &nbsp;|&nbsp; 已有账号？<el-link @click="$router.push('/login')">去登录</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { authApi } from '../api'
import Captcha from '../components/Captcha.vue'

const router = useRouter()
const formRef = ref()
const captchaRef = ref()
const loading = ref(false)
const captchaValid = ref(false)
const idCardFiles = ref([])
const licenseFiles = ref([])
const form = ref({
  username: '', name: '', gender: 'MALE', phone: '',
  bankAccount: '', idCardUrl: '', licenseUrl: '',
  password: '', confirmPassword: '', captcha: ''
})

function onUpload(res, file, type) {
  // el-upload 用原生 XHR，自动解析 JSON response
  const data = typeof res === 'string' ? JSON.parse(res) : res
  const url = data.data || data.url || ''
  if (type === 'idCard') {
    form.value.idCardUrl = url
  } else {
    form.value.licenseUrl = url
  }
}
function onUploadError(err) {
  // 尝试从 response 中提取错误信息
  let msg = '上传失败'
  try {
    if (err) {
      const body = JSON.parse(err.message || '')
      msg = body.message || msg
    }
  } catch {}
  ElMessage.error(msg + '，请确保后端已重启')
}
function removeFile(type) {
  if (type === 'idCard') {
    idCardFiles.value = []
    form.value.idCardUrl = ''
  } else {
    licenseFiles.value = []
    form.value.licenseUrl = ''
  }
}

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
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true }],
  phone: [{ required: true, pattern: /^1[3-9]\d{9}$/, message: '请输入有效手机号', trigger: 'blur' }],
  bankAccount: [{ required: true, pattern: /^\d{16}$/, message: '请输入16位银行卡号', trigger: 'blur' }],
  idCardUrl: [{ required: true, message: '请上传身份证', trigger: 'change' }],
  licenseUrl: [{ required: true, message: '请上传营业执照', trigger: 'change' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
  captcha: [{ required: true, validator: validateCaptcha, trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const { confirmPassword, captcha, ...payload } = form.value
    await authApi.registerMerchant(payload)
    ElMessage.success('申请已提交，请等待管理员审核')
    router.push('/login')
  } catch (e) {
    captchaRef.value.refresh()
    ElMessage.error(e.response?.data?.message || '提交失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-container { display: flex; justify-content: center; align-items: center; min-height: 60vh; padding: 24px 0; }
.auth-card { width: 520px; }
.auth-title { text-align: center; font-size: 22px; }
.auth-footer { text-align: center; color: #909399; font-size: 14px; }
</style>
