<template>
  <div class="inbound-form">
    <div class="page-header">
      <h2>新增入库单</h2>
    </div>

    <el-card>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px"
      >
        <el-form-item label="选择物资" prop="materialId">
          <el-select
            v-model="form.materialId"
            placeholder="搜索并选择物资"
            filterable
            remote
            :remote-method="searchMaterial"
            :loading="searchLoading"
            style="width: 100%"
            @change="onMaterialChange"
          >
            <el-option
              v-for="item in materialOptions"
              :key="item.id"
              :label="`${item.name} (${item.code})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item v-if="selectedMaterial" label=" ">
          <el-alert
            :title="`当前库存: ${selectedMaterial.stock ?? selectedMaterial.stock ?? 0} ${selectedMaterial.unit || ''}`"
            type="info"
            show-icon
            :closable="false"
          />
        </el-form-item>

        <el-form-item label="入库数量" prop="quantity">
          <el-input-number
            v-model="form.quantity"
            :min="1"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="供应商" prop="supplier">
          <el-input v-model="form.supplier" placeholder="请输入供应商名称" />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ submitting ? '提交中...' : '提交入库' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useInboundStore } from '@/stores/inbound'
import { useMaterialStore } from '@/stores/material'

const router = useRouter()
const inboundStore = useInboundStore()
const materialStore = useMaterialStore()

const formRef = ref(null)
const submitting = ref(false)
const searchLoading = ref(false)
const materialOptions = ref([])
const selectedMaterial = ref(null)

const form = reactive({
  materialId: '',
  quantity: 1,
  supplier: '',
  remark: ''
})

const rules = {
  materialId: [{ required: true, message: '请选择物资', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入入库数量', trigger: 'blur' }],
  supplier: [{ required: true, message: '请输入供应商', trigger: 'blur' }]
}

async function searchMaterial(keyword) {
  if (!keyword) {
    materialOptions.value = []
    return
  }
  searchLoading.value = true
  try {
    await materialStore.fetchMaterials({ keyword, page: 1, pageSize: 20 })
    materialOptions.value = materialStore.list || []
  } finally {
    searchLoading.value = false
  }
}

function onMaterialChange(id) {
  const found = materialOptions.value.find((m) => m.id === id)
  selectedMaterial.value = found || null
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await inboundStore.createRecord({
      materialId: form.materialId,
      quantity: form.quantity,
      supplier: form.supplier,
      remark: form.remark
    })
    ElMessage.success('入库成功')
    router.push('/inbound')
  } catch (err) {
    const msg = err?.response?.data?.message || err?.message || '入库失败'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.back()
}

onMounted(async () => {
  await materialStore.fetchMaterials({ page: 1, pageSize: 20 })
  materialOptions.value = materialStore.list || []
})
</script>

<style scoped>
.inbound-form {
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
