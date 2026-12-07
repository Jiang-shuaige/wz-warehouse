<template>
  <div class="material-form">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑物资' : '新增物资' }}</h2>
    </div>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="物资编号" prop="code">
          <el-input v-model="form.code" :disabled="true" placeholder="自动生成">
            <template v-if="!isEdit" #suffix>
              <el-tooltip content="系统自动生成" placement="top">
                <el-icon><InfoFilled /></el-icon>
              </el-tooltip>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="物资名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入物资名称" />
        </el-form-item>

        <el-form-item label="规格型号" prop="specs">
          <el-input v-model="form.specs" placeholder="请输入规格型号" />
        </el-form-item>

        <el-form-item label="单位" prop="unit">
          <el-select v-model="form.unit" placeholder="请选择单位" style="width: 100%">
            <el-option label="件" value="件" />
            <el-option label="个" value="个" />
            <el-option label="条" value="条" />
            <el-option label="根" value="根" />
            <el-option label="只" value="只" />
            <el-option label="台" value="台" />
            <el-option label="套" value="套" />
            <el-option label="箱" value="箱" />
            <el-option label="瓶" value="瓶" />
            <el-option label="盒" value="盒" />
            <el-option label="公斤" value="公斤" />
            <el-option label="米" value="米" />
          </el-select>
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" clearable style="width: 100%">
            <el-option
              v-for="cat in CATEGORIES"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="最低库存" prop="minStock">
          <el-input-number v-model="form.minStock" :min="0" style="width: 100%" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入物资描述"
          />
        </el-form-item>

        <el-form-item label="图片" prop="photo">
          <ImageUpload v-model="form.photo" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSave">
            {{ submitting ? '保存中...' : '保存' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { useMaterialStore } from '@/stores/material'
import ImageUpload from '@/components/ImageUpload.vue'

const CATEGORIES = ['五金件', '电气材料', '劳保用品', '办公用品', '化工材料', '工具', '其它']

const router = useRouter()
const route = useRoute()
const materialStore = useMaterialStore()

const isEdit = computed(() => !!route.params.id)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  code: '',
  name: '',
  specs: '',
  unit: '',
  category: '',
  minStock: 0,
  description: '',
  photo: ''
})

const rules = {
  name: [{ required: true, message: '请输入物资名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请选择单位', trigger: 'change' }]
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await materialStore.updateMaterial(route.params.id, { ...form })
      ElMessage.success('更新成功')
    } else {
      await materialStore.createMaterial({ ...form })
      ElMessage.success('创建成功')
    }
    router.push('/material')
  } catch (err) {
    const msg = err?.response?.data?.message || err?.message || '保存失败'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.back()
}

onMounted(async () => {
  if (isEdit.value) {
    try {
      const data = await materialStore.getMaterialById(route.params.id)
      if (data) {
        form.code = data.code || ''
        form.name = data.name || ''
        form.specs = data.specs || ''
        form.unit = data.unit || ''
        form.category = data.category || ''
        form.minStock = data.minStock ?? data.min_stock ?? 0
        form.description = data.description || ''
        form.photo = data.photo || ''
      }
    } catch {
      ElMessage.error('获取物资信息失败')
      router.push('/material')
    }
  }
})
</script>

<style scoped>
.material-form {
  max-width: 100%;
}
.page-header {
  margin-bottom: 16px;
}
.page-header h2 {
  font-size: 22px;
  color: #303133;
}
</style>
