<template>
  <div class="outbound-form">
    <div class="page-header">
      <h2>新增出库单</h2>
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
          <div class="stock-info">
            <span>当前库存: </span>
            <el-tag :type="stockType" effect="dark">
              {{ selectedMaterial.stock ?? 0 }} {{ selectedMaterial.unit || '' }}
            </el-tag>
          </div>
        </el-form-item>

        <el-form-item label="出库数量" prop="quantity">
          <el-input-number
            v-model="form.quantity"
            :min="1"
            :max="maxQuantity"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="领用部门" prop="department">
          <el-input v-model="form.department" placeholder="请输入领用部门" />
        </el-form-item>

        <el-form-item label="领用人" prop="recipient">
          <el-input v-model="form.recipient" placeholder="请输入领用人" />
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
            {{ submitting ? '提交中...' : '提交出库' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useOutboundStore } from '@/stores/outbound'
import { useMaterialStore } from '@/stores/material'

const router = useRouter()
const outboundStore = useOutboundStore()
const materialStore = useMaterialStore()

const formRef = ref(null)
const submitting = ref(false)
const searchLoading = ref(false)
const materialOptions = ref([])
const selectedMaterial = ref(null)

const form = reactive({
  materialId: '',
  quantity: 1,
  department: '',
  recipient: '',
  remark: ''
})

const rules = {
  materialId: [{ required: true, message: '请选择物资', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入出库数量', trigger: 'blur' }],
  department: [{ required: true, message: '请输入领用部门', trigger: 'blur' }],
  recipient: [{ required: true, message: '请输入领用人', trigger: 'blur' }]
}

const maxQuantity = computed(() => {
  return selectedMaterial.value ? (selectedMaterial.value.stock ?? 0) : 999999
})

const stockType = computed(() => {
  const stock = selectedMaterial.value?.stock ?? 0
  const min = selectedMaterial.value?.minStock ?? selectedMaterial.value?.min_stock ?? 0
  return stock <= min ? 'danger' : 'warning'
})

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
  if (found && (found.stock ?? 0) < form.quantity) {
    form.quantity = found.stock ?? 1
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (form.quantity > maxQuantity.value) {
    ElMessage.error(`出库数量不能超过当前库存 (${maxQuantity.value})`)
    return
  }

  submitting.value = true
  try {
    await outboundStore.createRecord({
      materialId: form.materialId,
      quantity: form.quantity,
      department: form.department,
      recipient: form.recipient,
      remark: form.remark
    })
    ElMessage.success('出库成功')
    router.push('/outbound')
  } catch (err) {
    const msg = err?.message || '出库操作失败'
    ElMessage.error(msg)
    // Keep form open on error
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
.outbound-form {
  max-width: 100%;
}
.page-header {
  margin-bottom: 16px;
}
.page-header h2 {
  font-size: 22px;
  color: #303133;
}
.stock-info {
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
