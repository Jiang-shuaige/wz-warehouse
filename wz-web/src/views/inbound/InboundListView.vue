<template>
  <div class="inbound-list">
    <div class="page-header">
      <div>
        <h2>入库管理</h2>
        <p class="page-subtitle">记录每一笔入库流水，库存自动累加</p>
      </div>
      <el-button type="primary" @click="goAdd">
        <el-icon><Plus /></el-icon>
        新增入库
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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <el-table
        :data="inboundStore.list"
        v-loading="inboundStore.loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="materialCode" label="物资编号" min-width="140" />
        <el-table-column prop="materialName" label="物资名称" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="supplier" label="供应商" min-width="140" />
        <el-table-column prop="operator" label="操作人" width="120" />
        <el-table-column prop="createdAt" label="入库时间" width="180" />
      </el-table>

      <el-empty v-if="!inboundStore.loading && inboundStore.list.length === 0" description="暂无入库记录" />

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="inboundStore.total"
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
import { useInboundStore } from '@/stores/inbound'
import { useMaterialStore } from '@/stores/material'

const router = useRouter()
const inboundStore = useInboundStore()
const materialStore = useMaterialStore()

const dateRange = ref([])

const query = reactive({
  materialId: '',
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
  if (query.startDate) params.startDate = query.startDate
  if (query.endDate) params.endDate = query.endDate
  inboundStore.fetchRecords(params)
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
  query.startDate = ''
  query.endDate = ''
  dateRange.value = []
  query.page = 1
  fetchData()
}

function goAdd() {
  router.push('/inbound/add')
}

onMounted(async () => {
  await materialStore.fetchMaterials({ page: 1, pageSize: 999 })
  materialOptions.value = materialStore.list || []
  fetchData()
})
</script>

<style scoped>
.inbound-list {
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
