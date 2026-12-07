<template>
  <div class="material-list">
    <div class="page-header">
      <div>
        <h2>物资管理</h2>
        <p class="page-subtitle">维护物资档案、分类与最低库存阈值</p>
      </div>
      <el-button type="primary" @click="goAdd">
        <el-icon><Plus /></el-icon>
        新增物资
      </el-button>
    </div>

    <el-card class="search-bar">
      <el-form :model="query" inline label-width="auto">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="物资编号/名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="query.category"
            placeholder="选择分类"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="cat in CATEGORIES"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        :data="materialStore.list"
        v-loading="materialStore.loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="code" label="物资编号" min-width="140" />
        <el-table-column prop="name" label="物资名称" min-width="160" />
        <el-table-column prop="specs" label="规格型号" min-width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column label="分类" min-width="100">
          <template #default="{ row }">
            <el-tag effect="plain" type="info">
              {{ row.category || row.categoryName || '未分类' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="当前库存" width="110">
          <template #default="{ row }">
            <el-tag
              :type="row.stock > (row.minStock ?? row.min_stock ?? 0) ? 'success' : 'danger'"
              effect="plain"
            >
              {{ row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最低库存" width="100">
          <template #default="{ row }">
            {{ row.minStock ?? row.min_stock ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="goEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="materialStore.total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="fetchData"
          @size-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useMaterialStore } from '@/stores/material'

const CATEGORIES = ['五金件', '电气材料', '劳保用品', '办公用品', '化工材料', '工具', '其它']

const router = useRouter()
const route = useRoute()
const materialStore = useMaterialStore()

const query = reactive({
  keyword: '',
  category: '',
  page: 1,
  pageSize: 10
})

function fetchData() {
  const params = {
    page: query.page,
    pageSize: query.pageSize
  }
  if (query.keyword) params.keyword = query.keyword
  if (query.category) params.category = query.category
  materialStore.fetchMaterials(params)
}

function handleSearch() {
  query.page = 1
  fetchData()
}

function handleReset() {
  query.keyword = ''
  query.category = ''
  query.page = 1
  fetchData()
}

function goAdd() {
  router.push('/material/add')
}

function goEdit(row) {
  router.push(`/material/${row.id}/edit`)
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除物资"${row.name}"吗？此操作不可恢复。`, '确认删除', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await materialStore.deleteMaterial(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // cancelled or error
  }
}

onMounted(() => {
  fetchData()
})

watch(
  () => route.query,
  () => {
    fetchData()
  }
)
</script>

<style scoped>
.material-list {
  max-width: 100%;
}
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.page-header h2 {
  font-size: 22px;
  color: #303133;
}
.search-bar {
  margin-bottom: 16px;
}
.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
