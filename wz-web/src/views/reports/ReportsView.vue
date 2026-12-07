<template>
  <div class="reports" v-loading="loading">
    <div class="page-header">
      <div>
        <h2>统计报表</h2>
        <p class="page-subtitle">从分类结构、时间趋势和物资流转三个维度分析库存情况</p>
      </div>
      <el-button type="primary" plain @click="exportCsv">
        <el-icon><Download /></el-icon>
        导出 CSV
      </el-button>
    </div>

    <!-- KPI 概览 -->
    <el-row :gutter="18" class="kpi-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="物资种类" :value="kpi.materials" icon="Box" color="#257de0" suffix="类" hint="在库物资品类总数" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="库存总量" :value="kpi.stock" icon="Coin" color="#00b894" suffix="件" hint="当前全部物资库存" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="累计入库" :value="kpi.inbound" icon="Download" color="#f2a600" suffix="件" hint="统计周期内入库合计" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard title="累计出库" :value="kpi.outbound" icon="Upload" color="#f47230" suffix="件" hint="统计周期内出库合计" />
      </el-col>
    </el-row>

    <!-- 分类分布 + 月度趋势 -->
    <el-row :gutter="18" class="panel-row">
      <el-col :xs="24" :lg="10">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <div>
                <span class="panel-title">物资分类分布</span>
                <span class="panel-subtitle">按库存量统计各分类占比</span>
              </div>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container pie-chart"></div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="14">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <div>
                <span class="panel-title">出入库月度趋势</span>
                <span class="panel-subtitle">入库与出库数量随时间的变化</span>
              </div>
              <el-select v-model="trendMonths" size="small" style="width: 118px" @change="loadTrend">
                <el-option label="近 6 个月" :value="6" />
                <el-option label="近 12 个月" :value="12" />
                <el-option label="近 24 个月" :value="24" />
              </el-select>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container line-chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 出入库排行 -->
    <el-card class="panel" shadow="never">
      <template #header>
        <div class="panel-header">
          <div>
            <span class="panel-title">物资流转 TOP10</span>
            <span class="panel-subtitle">按入库量 + 出库量排序，展示流转最频繁的物资</span>
          </div>
          <el-button link type="primary" @click="showTable = !showTable">
            {{ showTable ? '收起数据表' : '查看数据表' }}
          </el-button>
        </div>
      </template>
      <div ref="barChartRef" class="chart-container bar-chart"></div>

      <el-collapse-transition>
        <div v-show="showTable" class="data-table">
          <el-table :data="topFlow" size="small" stripe>
            <el-table-column type="index" label="#" width="52" />
            <el-table-column prop="materialCode" label="物资编号" width="110" />
            <el-table-column prop="materialName" label="物资名称" min-width="140" />
            <el-table-column prop="inboundTotal" label="累计入库" width="110" align="right" />
            <el-table-column prop="outboundTotal" label="累计出库" width="110" align="right" />
            <el-table-column label="净流入" width="110" align="right">
              <template #default="{ row }">
                <span :class="netOf(row) >= 0 ? 'net-positive' : 'net-negative'">
                  {{ netOf(row) >= 0 ? '+' : '' }}{{ netOf(row) }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-collapse-transition>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getCategory, getMonthlyTrend, getTopFlow } from '@/api/statistics'
import StatCard from '@/components/StatCard.vue'

const loading = ref(true)
const trendMonths = ref(12)
const showTable = ref(false)

const categoryData = ref([])
const topFlow = ref([])

const pieChartRef = ref(null)
const lineChartRef = ref(null)
const barChartRef = ref(null)
let pieChart = null
let lineChart = null
let barChart = null

// 校验通过的分类色板（相邻色对在色觉缺陷模拟下仍可区分）
const PALETTE = ['#257de0', '#f47230', '#00b894', '#f2a600', '#ee7fac', '#6a4ce2']
const IN_COLOR = '#257de0'
const OUT_COLOR = '#f47230'
const TEXT_SECONDARY = '#8a9099'
const GRID_COLOR = '#eef1f5'

const kpi = reactive({
  materials: 0,
  stock: 0,
  inbound: 0,
  outbound: 0
})

function netOf(row) {
  return Number(row.inboundTotal || 0) - Number(row.outboundTotal || 0)
}

async function loadCategory() {
  try {
    const res = await getCategory()
    const data = res.data || res
    const list = Array.isArray(data) ? data : (data.records || data.list || [])
    categoryData.value = list
    kpi.materials = list.reduce((sum, item) => sum + Number(item.count || 0), 0)
    kpi.stock = list.reduce((sum, item) => sum + Number(item.totalStock || 0), 0)
    renderPie(list)
  } catch {
    renderPie([])
  }
}

async function loadTrend() {
  try {
    const res = await getMonthlyTrend(trendMonths.value)
    const data = res.data || res
    renderLine(data)
  } catch {
    renderLine({ months: [], inbound: [], outbound: [] })
  }
}

async function loadTopFlow() {
  try {
    const res = await getTopFlow(10)
    const data = res.data || res
    const list = Array.isArray(data) ? data : (data.records || data.list || [])
    topFlow.value = list
    kpi.inbound = list.reduce((sum, item) => sum + Number(item.inboundTotal || 0), 0)
    kpi.outbound = list.reduce((sum, item) => sum + Number(item.outboundTotal || 0), 0)
    renderBar(list)
  } catch {
    renderBar([])
  }
}

function renderPie(list) {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)

  const total = list.reduce((sum, item) => sum + Number(item.totalStock || 0), 0)

  pieChart.setOption({
    color: PALETTE,
    aria: { enabled: true },
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(31, 41, 55, 0.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: ({ name, value, percent }) => `${name}<br/>库存：<b>${value}</b> 件（${percent}%）`
    },
    title: {
      text: total.toLocaleString(),
      subtext: '库存总量',
      left: 'center',
      top: '38%',
      textStyle: { fontSize: 24, fontWeight: 700, color: '#1f2937' },
      subtextStyle: { fontSize: 12, color: TEXT_SECONDARY }
    },
    legend: {
      bottom: 0,
      left: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 16,
      textStyle: { color: TEXT_SECONDARY, fontSize: 12 }
    },
    series: [
      {
        type: 'pie',
        radius: ['48%', '68%'],
        center: ['50%', '46%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#fff', borderWidth: 2, borderRadius: 4 },
        label: { show: false },
        labelLine: { show: false },
        emphasis: {
          scale: true,
          scaleSize: 4,
          itemStyle: { shadowBlur: 12, shadowColor: 'rgba(31, 41, 55, 0.18)' }
        },
        data: list.map((item) => ({
          name: item.category || '未分类',
          value: Number(item.totalStock || 0)
        }))
      }
    ]
  })
}

function renderLine(data) {
  if (!lineChartRef.value) return
  if (!lineChart) lineChart = echarts.init(lineChartRef.value)

  lineChart.setOption({
    color: [IN_COLOR, OUT_COLOR],
    aria: { enabled: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(31, 41, 55, 0.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      axisPointer: { type: 'line', lineStyle: { color: '#c9d2de', width: 1 } },
      valueFormatter: (value) => `${value} 件`
    },
    legend: {
      top: 0,
      right: 0,
      icon: 'roundRect',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { color: TEXT_SECONDARY, fontSize: 12 }
    },
    grid: { left: 8, right: 30, bottom: 8, top: 42, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.months || [],
      axisLine: { lineStyle: { color: GRID_COLOR } },
      axisTick: { show: false },
      axisLabel: { color: TEXT_SECONDARY, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: '数量',
      nameTextStyle: { color: TEXT_SECONDARY, fontSize: 11, padding: [0, 0, 0, -20] },
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: TEXT_SECONDARY, fontSize: 11 },
      splitLine: { lineStyle: { color: GRID_COLOR, type: 'solid' } }
    },
    series: [
      {
        name: '入库',
        type: 'line',
        smooth: 0.3,
        symbol: 'circle',
        symbolSize: 7,
        showSymbol: false,
        lineStyle: { width: 2.4 },
        itemStyle: { color: IN_COLOR, borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(37, 125, 224, 0.20)' },
            { offset: 1, color: 'rgba(37, 125, 224, 0.01)' }
          ])
        },
        data: data.inbound || []
      },
      {
        name: '出库',
        type: 'line',
        smooth: 0.3,
        symbol: 'circle',
        symbolSize: 7,
        showSymbol: false,
        lineStyle: { width: 2.4 },
        itemStyle: { color: OUT_COLOR, borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(244, 114, 48, 0.18)' },
            { offset: 1, color: 'rgba(244, 114, 48, 0.01)' }
          ])
        },
        data: data.outbound || []
      }
    ]
  })
}

function renderBar(list) {
  if (!barChartRef.value) return
  if (!barChart) barChart = echarts.init(barChartRef.value)

  const rows = [...list].reverse()

  barChart.setOption({
    color: [IN_COLOR, OUT_COLOR],
    aria: { enabled: true },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(31, 41, 55, 0.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 }
    },
    legend: {
      top: 0,
      right: 0,
      icon: 'roundRect',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { color: TEXT_SECONDARY, fontSize: 12 }
    },
    grid: { left: 8, right: 24, bottom: 8, top: 40, containLabel: true },
    xAxis: {
      type: 'value',
      name: '数量',
      nameTextStyle: { color: TEXT_SECONDARY, fontSize: 11, padding: [0, 0, 0, -20] },
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: TEXT_SECONDARY, fontSize: 11 },
      splitLine: { lineStyle: { color: GRID_COLOR, type: 'solid' } }
    },
    yAxis: {
      type: 'category',
      data: rows.map((item) => item.materialName || item.name || item.materialCode),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#5b6472', fontSize: 12 }
    },
    series: [
      {
        name: '入库',
        type: 'bar',
        barWidth: 10,
        barGap: '35%',
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        data: rows.map((item) => Number(item.inboundTotal || 0))
      },
      {
        name: '出库',
        type: 'bar',
        barWidth: 10,
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        data: rows.map((item) => Number(item.outboundTotal || 0))
      }
    ]
  })
}

function exportCsv() {
  const lines = [['报表类型', '名称', '数值']]
  categoryData.value.forEach((item) => {
    lines.push(['分类库存', item.category || '未分类', item.totalStock || 0])
  })
  topFlow.value.forEach((item) => {
    lines.push(['物资累计入库', `${item.materialName}（${item.materialCode}）`, item.inboundTotal || 0])
    lines.push(['物资累计出库', `${item.materialName}（${item.materialCode}）`, item.outboundTotal || 0])
  })
  const date = new Date().toISOString().slice(0, 10)
  const csv = lines.map((row) => row.map((cell) => `"${String(cell).replace(/"/g, '""')}"`).join(',')).join('\n')
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `物资统计报表_${date}.csv`
  link.click()
  URL.revokeObjectURL(url)
  ElMessage.success('报表已导出')
}

function handleResize() {
  pieChart?.resize()
  lineChart?.resize()
  barChart?.resize()
}

onMounted(async () => {
  await nextTick()
  if (pieChartRef.value) pieChart = echarts.init(pieChartRef.value)
  if (lineChartRef.value) lineChart = echarts.init(lineChartRef.value)
  if (barChartRef.value) barChart = echarts.init(barChartRef.value)

  await Promise.all([loadCategory(), loadTrend(), loadTopFlow()])
  loading.value = false
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
  barChart?.dispose()
})
</script>

<style scoped>
.reports {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}
.page-header h2 {
  font-size: 22px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}
.page-subtitle {
  margin: 6px 0 0;
  font-size: 13px;
  color: #9aa0a8;
}
.kpi-row,
.panel-row {
  row-gap: 18px;
}
.panel {
  border-radius: 16px;
  border: 1px solid #eef0f5;
  background: #fff;
}
.panel :deep(.el-card__header) {
  padding: 18px 22px 0;
  border-bottom: none;
}
.panel :deep(.el-card__body) {
  padding: 14px 22px 20px;
}
.panel-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}
.panel-title {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}
.panel-subtitle {
  display: block;
  margin-top: 3px;
  font-size: 12px;
  color: #9aa0a8;
}
.chart-container {
  width: 100%;
}
.pie-chart {
  height: 340px;
}
.line-chart {
  height: 340px;
}
.bar-chart {
  height: 420px;
}
.data-table {
  margin-top: 18px;
  border-top: 1px solid #f2f4f7;
  padding-top: 16px;
}
.net-positive {
  color: #0aac23;
  font-weight: 600;
}
.net-negative {
  color: #dc3c3d;
  font-weight: 600;
}
@media (max-width: 576px) {
  .page-header {
    flex-direction: column;
  }
  .panel :deep(.el-card__header) {
    padding: 16px 16px 0;
  }
  .panel :deep(.el-card__body) {
    padding: 12px 16px 16px;
  }
}
</style>
