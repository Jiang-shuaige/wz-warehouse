<template>
  <div class="outbound-list">
    <div class="page-header">
      <div>
        <h2>出库管理</h2>
        <p class="page-subtitle">登记领用出库，提交前自动校验库存</p>
      </div>
      <el-button type="primary" @click="goAdd">
        <el-icon><Plus /></el-icon>
        新增出库
      </el-button>
    </div>

    <el-card class="filter-bar">
      <el-form :model="query" inline label-width="auto">
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="物资">
          <el-select
            v-model="query.materialId"
            placeholder="选择物资"
            clearable
            filterable
            style="width: 160px"
          >
            <el-option
              v-for="item in materialOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="领用部门">
          <el-input
            v-model="query.department"
            placeholder="部门名称"
            clearable
            style="width: 140px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        :data="outboundStore.list"
        v-loading="outboundStore.loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="materialCode" label="物资编号" min-width="140" />
        <el-table-column prop="materialName" label="物资名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="department" label="领用部门" min-width="140" />
        <el-table-column prop="recipient" label="领用人" width="120" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="createdAt" label="出库时间" width="180" />
      </el-table>

      <el-empty v-if="!outboundStore.loading && outboundStore.list.length === 0" description="暂无出库记录" />

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="outboundStore.total"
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
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { useOutboundStore } from '@/stores/outbound'
import { useMaterialStore } from '@/stores/material'

const router = useRouter()
const outboundStore = useOutboundStore()
const materialStore = useMaterialStore()

const dateRange = ref([])

const query = reactive({
  materialId: '',
  department: '',
  startDate: '',
  endDate: '',
  page: 1,
  pageSize: 10
})

const materialOptions = ref([])

function fetchData() {
  const params = {
    page: query.page,
    pageSize: query.pageSize
  }
  if (query.materialId) params.materialId = query.materialId
  if (query.department) params.department = query.department
  if (query.startDate) params.startDate = query.startDate
  if (query.endDate) params.endDate = query.endDate
  outboundStore.fetchRecords(params)
}

function handleSearch() {
  if (dateRange.value && dateRange.value.length === 2) {
    query.startDate = dateRange.value[0]
    query.endDate = dateRange.value[1]
  } else {
    query.startDate = ''
    query.endDate = ''
  }
  query.page = 1
  fetchData()
}

function handleReset() {
  query.materialId = ''
  query.department = ''
  query.startDate = ''
  query.endDate = ''
  dateRange.value = []
  query.page = 1
  fetchData()
}

function goAdd() {
  router.push('/outbound/add')
}

onMounted(async () => {
  await materialStore.fetchMaterials({ page: 1, pageSize: 999 })
  materialOptions.value = materialStore.list || []
  fetchData()
})
</script>

<style scoped>
.outbound-list {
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
.filter-bar {
  margin-bottom: 16px;
}
.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
