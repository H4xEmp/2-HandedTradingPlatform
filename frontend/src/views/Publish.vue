<template>
  <div class="publish-container">
    <el-card>
      <template #header><h2>发布商品</h2></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入商品标题" />
        </el-form-item>
        <el-form-item label="商品分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格（元）" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="描述商品成色、使用情况等" />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload action="/api/upload" list-type="picture-card" :limit="3"
            :on-success="handleUpload" :on-remove="handleRemove">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="微信号或手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">发布商品</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { productApi } from '../api'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const form = ref({ title: '', category: '', price: 0, description: '', contact: '', imageUrls: [] })
const categories = ['教材书籍', '电子产品', '生活用品', '运动器材', '服装鞋帽', '其他']
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

function handleUpload(res) { form.value.imageUrls.push(res.data) }
function handleRemove(file) {
  form.value.imageUrls = form.value.imageUrls.filter(u => u !== file.response?.data)
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await productApi.create({ ...form.value, imageUrl: form.value.imageUrls[0] || '' })
    ElMessage.success('发布成功')
    router.push('/user')
  } catch {
    ElMessage.error('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.publish-container { max-width: 700px; margin: 0 auto; }
</style>
