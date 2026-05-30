<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
      <h2 style="margin:0">商家等级管理</h2>
      <el-button type="primary" @click="openAdd">新增等级</el-button>
    </div>
    <el-table :data="levels" v-loading="loading">
      <el-table-column prop="levelName" label="等级名称" />
      <el-table-column prop="minScore" label="最低积分" width="100" />
      <el-table-column label="手续费率" width="100">
        <template #default="{ row }">{{ (row.feeRate * 100).toFixed(1) }}%</template>
      </el-table-column>
      <el-table-column label="折扣" width="80">
        <template #default="{ row }">{{ row.discount ? row.discount * 10 + '折' : '-' }}</template>
      </el-table-column>
      <el-table-column prop="description" label="描述" />
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" size="small" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" :title="form.id ? '编辑等级' : '新增等级'" width="400px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="等级名称"><el-input v-model="form.levelName" /></el-form-item>
        <el-form-item label="最低积分"><el-input-number v-model="form.minScore" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="手续费率">
          <el-input-number v-model="form.feeRate" :min="0" :max="1" :step="0.01" :precision="2" style="width:100%" />
          <div style="font-size:12px;color:#909399">例：0.05 = 5%</div>
        </el-form-item>
        <el-form-item label="折扣"><el-input-number v-model="form.discount" :min="0" :max="1" :step="0.1" :precision="1" style="width:100%" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../api/index.js'

const levels = ref([])
const loading = ref(false)
const showDialog = ref(false)
const form = ref({})

async function fetchLevels() {
  loading.value = true
  try {
    const res = await api.get('/admin/merchant-level/list')
    levels.value = res.data.data || []
  } finally { loading.value = false }
}

function openAdd() { form.value = { minScore: 0, feeRate: 0.05, discount: 1 }; showDialog.value = true }
function openEdit(row) { form.value = { ...row }; showDialog.value = true }

async function save() {
  try {
    if (form.value.id) {
      await api.put('/admin/merchant-level/update', form.value)
    } else {
      await api.post('/admin/merchant-level/add', form.value)
    }
    ElMessage.success('保存成功')
    showDialog.value = false
    fetchLevels()
  } catch (e) { ElMessage.error('保存失败') }
}

async function del(id) {
  await ElMessageBox.confirm('确定删除此等级？', '提示', { type: 'warning' })
  await api.delete(`/admin/merchant-level/${id}`)
  ElMessage.success('已删除')
  fetchLevels()
}

onMounted(fetchLevels)
</script>
