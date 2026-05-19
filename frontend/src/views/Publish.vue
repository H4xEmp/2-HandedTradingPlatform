<template>
  <div class="publish-container">
    <el-card>
      <template #header><h2>发布商品</h2></template>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入商品标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" style="width:100%">
                <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="售价（元）" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价（元）">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="新旧程度" prop="conditionLevel">
              <el-select v-model="form.conditionLevel" style="width:100%">
                <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="成色评分" prop="quality">
              <el-rate v-model="form.quality" :max="10" show-score />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品数量" prop="stock">
              <el-input-number v-model="form.stock" :min="1" :step="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="尺寸规格">
              <el-input v-model="form.size" placeholder="如：M码 / 15寸" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="使用说明" prop="usageInstructions">
          <el-input v-model="form.usageInstructions" type="textarea" :rows="2"
            placeholder="如使用注意事项、购买时间等" />
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4"
            placeholder="详细描述商品成色、使用情况等" />
        </el-form-item>

        <el-form-item label="商品图片">
          <el-upload action="/api/upload/image" :headers="uploadHeaders"
            list-type="picture-card" :limit="5" :file-list="fileList"
            :on-success="(res, file) => { fileList.push({ url: res.data, name: file.name }) }"
            :on-remove="(file) => { fileList = fileList.filter(f => f.url !== file.url) }"
            :on-error="() => ElMessage.error('图片上传失败')">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="是否议价">
          <el-switch v-model="form.negotiable" :active-value="1" :inactive-value="0" />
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
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { productApi } from '../api'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const fileList = ref([])
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})
const form = reactive({
  title: '',
  category: '',
  price: 0,
  originalPrice: null,
  conditionLevel: '九成新',
  quality: 7,
  stock: 1,
  size: '',
  usageInstructions: '',
  description: '',
  negotiable: 0
})

const categories = ['教材书籍', '电子产品', '生活用品', '运动器材', '服装鞋帽', '其他']
const conditions = ['全新', '九九成新', '九成新', '八成新', '七成新', '六成新及以下']

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  conditionLevel: [{ required: true, message: '请选择新旧程度', trigger: 'change' }],
  quality: [{ required: true, message: '请评分', trigger: 'change' }],
  stock: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  usageInstructions: [{ required: true, message: '请输入使用说明', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const images = fileList.value.filter(f => f.url).map(f => f.url).join(',')
    const payload = { ...form, images }
    const res = await productApi.create(payload)
    ElMessage.success('发布成功，等待管理员审核')
    router.push('/user')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '发布失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.publish-container { max-width: 800px; margin: 0 auto; }
</style>
