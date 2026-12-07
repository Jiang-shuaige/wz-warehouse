<template>
  <div class="dashboard" v-loading="loading">
    <!-- 欢迎区 -->
    <section class="hero">
      <div class="hero-copy">
        <span class="hero-eyebrow">SMART WAREHOUSE · 物资库存储管理系统</span>
        <h1>{{ greeting }}，{{ displayName }} <span class="wave">👋</span></h1>
        <p class="hero-desc">
          {{ todayLabel }}，当前共管理
          <strong>{{ stats.totalMaterials }}</strong> 类物资，库存总量
          <strong>{{ stats.totalStock.toLocaleString() }}</strong>。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="router.push('/inbound/add')">
            <el-icon><Download /></el-icon>
            新增入库
          </el-button>
          <el-button size="large" round @click="router.push('/outbound/add')">
            <el-icon><Upload /></el-icon>
            新增出库
          </el-button>
        </div>
      </div>

      <div class="hero-health">
        <div class="health-ring" :style="ringStyle">
          <div class="health-inner">
            <span class="health-value">{{ healthScore }}</span>
            <span class="health-unit">分</span>
          </div>
        </div>
        <div class="health-meta">
          <span class="health-title">库存健康度</span>
          <span class="health-desc">
            {{ lowStockCount === 0 ? '所有物资库存充足' : `${lowStockCount} 项物资低于预警线` }}
          </span>
        </div>
      </div>
    </section>

    <!-- 核心指标 -->
    <el-row :gutter="18" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="物资总数"
          :value="stats.totalMaterials"
          icon="Box"
          color="#257de0"
          suffix="类"
          :hint="`覆盖 ${categoryCount} 个物资分类`"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="库存总量"
          :value="stats.totalStock"
          icon="Coin"
          color="#00b894"
          suffix="件"
          hint="全部物资实时库存汇总"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="今日入库"
          :value="stats.todayInbound"
          icon="Download"
          color="#f2a600"
          suffix="件"
          hint="今日累计入库数量"
        />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard
          title="今日出库"
          :value="stats.todayOutbound"
          icon="Upload"
          color="#f47230"
          suffix="件"
          hint="今日累计出库数量"
        />
      </el-col>
    </el-row>

    <!-- 趋势 + 预警 -->
    <el-row :gutter="18" class="panel-row">
      <el-col :xs="24" :lg="16">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <div>
                <span class="panel-title">出入库趋势</span>
                <span class="panel-subtitle">近 {{ trendDays }} 天物资流转情况</span>
              </div>
              <el-radio-group v-model="trendDays" size="small" @change="loadTrend">
                <el-radio-button :value="7">7 天</el-radio-button>
                <el-radio-button :value="14">14 天</el-radio-button>
                <el-radio-button :value="30">30 天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container trend-chart"></div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="8">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <div>
                <span class="panel-title">库存预警</span>
                <span class="panel-subtitle">低于最低库存阈值的物资</span>
              </div>
              <el-tag :type="lowStockCount ? 'danger' : 'success'" effect="light" round>
                {{ lowStockCount }} 项
              </el-tag>
            </div>
          </template>

          <div v-if="lowStockList.length === 0" class="empty-state">
            <el-icon :size="34"><CircleCheck /></el-icon>
            <p>暂无低库存物资</p>
            <span>所有物资库存均高于预警线</span>
          </div>

          <div v-else class="low-stock-list">
            <div v-for="item in lowStockList.slice(0, 5)" :key="item.id" class="low-stock-item">
              <div class="low-stock-top">
                <div class="low-stock-info">
                  <span class="low-stock-name">{{ item.name }}</span>
                  <span class="low-stock-specs">{{ item.specs || item.category || '—' }}</span>
                </div>
                <span class="low-stock-count">
                  <strong>{{ item.stock }}</strong> / {{ item.minStock }} {{ item.unit }}
                </span>
              </div>
              <el-progress
                :percentage="stockPercent(item)"
                :stroke-width="6"
                :show-text="false"
                color="#dc3c3d"
              />
            </div>
            <el-button class="low-stock-more" link type="primary" @click="router.push('/material')">
              查看全部物资 →
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 库存概览 -->
    <el-card class="panel" shadow="never">
      <template #header>
        <div class="panel-header">
          <div>
            <span class="panel-title">库存概览</span>
            <span class="panel-subtitle">库存量最高的 10 类物资，红色表示低于预警线</span>
          </div>
          <el-button link type="primary" @click="router.push('/material')">物资管理 →</el-button>
        </div>
      </template>
      <div ref="stockChartRef" class="chart-container stock-chart"></div>
    </el-card>

    <!-- 最近动态 -->
    <el-row :gutter="18" class="panel-row">
      <el-col :xs="24" :lg="12">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">最近入库</span>
              <el-button link type="primary" @click="router.push('/inbound')">全部记录 →</el-button>
            </div>
          </template>
          <el-table :data="recentInbound" size="small" class="recent-table">
            <el-table-column prop="materialName" label="物资" min-width="110">
              <template #default="{ row }">
                <span class="material-name">{{ row.materialName }}</span>
                <span class="material-code">{{ row.materialCode }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="78" align="right">
              <template #default="{ row }">
                <span class="qty-in">+{{ row.quantity }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="operator" label="操作人" width="92" />
            <el-table-column prop="createdAt" label="时间" width="150">
              <template #default="{ row }">
                <span class="time-text">{{ shortTime(row.createdAt) }}</span>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="recentInbound.length === 0" description="暂无入库记录" :image-size="60" />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="panel" shadow="never">
          <template #header>
            <div class="panel-header">
              <span class="panel-title">最近出库</span>
              <el-button link type="primary" @click="router.push('/outbound')">全部记录 →</el-button>
            </div>
          </template>
          <el-table :data="recentOutbound" size="small" class="recent-table">
            <el-table-column prop="materialName" label="物资" min-width="110">
              <template #default="{ row }">
                <span class="material-name">{{ row.materialName }}</span>
                <span class="material-code">{{ row.materialCode }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="78" align="right">
              <template #default="{ row }">
                <span class="qty-out">-{{ row.quantity }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="department" label="领用部门" width="100" />
            <el-table-column prop="createdAt" label="时间" width="150">
              <template #default="{ row }">
                <span class="time-text">{{ shortTime(row.createdAt) }}</span>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="recentOutbound.length === 0" description="暂无出库记录" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getDashboard, getDailyTrend, getCategory } from '@/api/statistics'
import { listMaterials } from '@/api/material'
import { useUserStore } from '@/stores/user'
import StatCard from '@/components/StatCard.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const trendDays = ref(7)
const categoryCount = ref(0)

const stats = reactive({
  totalMaterials: 0,
  totalStock: 0,
  todayInbound: 0,
  todayOutbound: 0
})
const lowStockList = ref([])
const recentInbound = ref([])
const recentOutbound = ref([])

const trendChartRef = ref(null)
const stockChartRef = ref(null)
let trendChart = null
let stockChart = null

const displayName = computed(() => userStore.realName || userStore.username || '管理员')
const lowStockCount = computed(() => lowStockList.value.length)

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const todayLabel = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

const healthScore = computed(() => {
  if (stats.totalMaterials === 0) return 100
  return Math.max(0, Math.round((1 - lowStockCount.value / stats.totalMaterials) * 100))
})

const healthColor = computed(() => {
  if (healthScore.value >= 90) return '#0aac23'
  if (healthScore.value >= 70) return '#fbb315'
  return '#dc3c3d'
})

const ringStyle = computed(() => ({
  background: `conic-gradient(${healthColor.value} ${healthScore.value * 3.6}deg, #eef1f5 0deg)`
}))

function stockPercent(item) {
  const min = Number(item.minStock || item.min_stock || 0)
  if (!min) return 0
  return Math.min(100, Math.round((Number(item.stock || 0) / min) * 100))
}

function shortTime(value) {
  if (!value) return '—'
  return String(value).slice(5, 16)
}

async function loadSummary() {
  try {
    const res = await getDashboard()
    const data = res.data || res
    stats.totalMaterials = Number(data.totalMaterials || 0)
    stats.totalStock = Number(data.totalStock || 0)
    stats.todayInbound = Number(data.todayInbound || 0)
    stats.todayOutbound = Number(data.todayOutbound || 0)
    lowStockList.value = data.lowStockMaterials || []
    recentInbound.value = (data.recentInbound || []).slice(0, 5)
    recentOutbound.value = (data.recentOutbound || []).slice(0, 5)
  } catch {
    // 保持默认值
  }
}

async function loadCategories() {
  try {
    const res = await getCategory()
    const data = res.data || res
    categoryCount.value = Array.isArray(data) ? data.length : 0
  } catch {
    categoryCount.value = 0
  }
}

async function loadTrend() {
  try {
    const res = await getDailyTrend(trendDays.value)
    const data = res.data || res
    renderTrend(data)
  } catch {
    renderTrend({ days: [], inbound: [], outbound: [] })
  }
}

async function loadStockOverview() {
  try {
    const res = await listMaterials({ page: 1, pageSize: 100 })
    const data = res.data || res
    const list = Array.isArray(data) ? data : (data.records || data.list || [])
    renderStock(list)
  } catch {
    renderStock([])
  }
}

// ============================================================
// 图表（配色取自可视化校验通过的分类色板）
// ============================================================
const IN_COLOR = '#257de0'
const OUT_COLOR = '#f47230'
const CRITICAL_COLOR = '#dc3c3d'
const TEXT_SECONDARY = '#8a9099'
const GRID_COLOR = '#eef1f5'

function renderTrend(data) {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)

  trendChart.setOption({
    color: [IN_COLOR, OUT_COLOR],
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
    grid: { left: 8, right: 30, bottom: 8, top: 40, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.days || data.months || [],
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
        smooth: 0.35,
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
        smooth: 0.35,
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

function renderStock(materials) {
  if (!stockChartRef.value) return
  if (!stockChart) stockChart = echarts.init(stockChartRef.value)

  const top = [...materials]
    .sort((a, b) => Number(b.stock || 0) - Number(a.stock || 0))
    .slice(0, 10)
    .reverse()

  stockChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(31, 41, 55, 0.92)',
      borderWidth: 0,
      textStyle: { color: '#fff', fontSize: 12 },
      formatter: (items) => {
        const item = items[0]
        const row = top[item.dataIndex]
        const warning = Number(row?.stock || 0) <= Number(row?.minStock || 0) ? '<br/>⚠ 低于预警线' : ''
        return `${row?.name || ''}<br/>库存：<b>${item.value}</b> ${row?.unit || ''}${warning}`
      }
    },
    grid: { left: 8, right: 32, bottom: 8, top: 10, containLabel: true },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: TEXT_SECONDARY, fontSize: 11 },
      splitLine: { lineStyle: { color: GRID_COLOR, type: 'solid' } }
    },
    yAxis: {
      type: 'category',
      data: top.map((item) => item.name),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#5b6472', fontSize: 12 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 12,
        data: top.map((item) => ({
          value: Number(item.stock || 0),
          itemStyle: {
            color: Number(item.stock || 0) <= Number(item.minStock || 0) ? CRITICAL_COLOR : IN_COLOR,
            borderRadius: [0, 4, 4, 0]
          }
        })),
        label: {
          show: true,
          position: 'right',
          color: TEXT_SECONDARY,
          fontSize: 11,
          formatter: '{c}'
        }
      }
    ]
  })
}

function handleResize() {
  trendChart?.resize()
  stockChart?.resize()
}

onMounted(async () => {
  await Promise.all([loadSummary(), loadCategories()])
  await nextTick()
  renderTrend({ days: [], inbound: [], outbound: [] })
  renderStock([])
  await Promise.all([loadTrend(), loadStockOverview()])
  loading.value = false
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  stockChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

/* ---------- Hero ---------- */
.hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  padding: 32px 36px;
  border-radius: 20px;
  color: #fff;
  overflow: hidden;
  background:
    radial-gradient(120% 160% at 92% 12%, rgba(96, 165, 250, 0.45) 0%, rgba(96, 165, 250, 0) 46%),
    radial-gradient(90% 120% at 4% 96%, rgba(45, 212, 191, 0.28) 0%, rgba(45, 212, 191, 0) 42%),
    linear-gradient(120deg, #14294a 0%, #1d3f74 52%, #2563b8 100%);
  box-shadow: 0 18px 40px rgba(20, 41, 74, 0.22);
}
.hero::after {
  content: '';
  position: absolute;
  right: -60px;
  top: -80px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: inset 0 0 0 46px rgba(255, 255, 255, 0.03);
  pointer-events: none;
}
.hero-copy {
  position: relative;
  z-index: 1;
}
.hero-eyebrow {
  display: inline-block;
  font-size: 11px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.62);
  margin-bottom: 10px;
}
.hero h1 {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.3;
  margin: 0 0 8px;
  letter-spacing: 0.3px;
}
.wave {
  display: inline-block;
  animation: wave 2.4s ease-in-out infinite;
  transform-origin: 70% 70%;
}
@keyframes wave {
  0%, 60%, 100% { transform: rotate(0deg); }
  10%, 30% { transform: rotate(16deg); }
  20%, 40% { transform: rotate(-8deg); }
}
.hero-desc {
  margin: 0 0 22px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.78);
  line-height: 1.7;
}
.hero-desc strong {
  color: #fff;
  font-size: 16px;
}
.hero-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.hero-actions :deep(.el-button) {
  border: none;
  font-weight: 600;
}
.hero-actions :deep(.el-button--primary) {
  background: #fff;
  color: #1d3f74;
}
.hero-actions :deep(.el-button--primary:hover) {
  background: #f0f5ff;
  color: #1d3f74;
}
.hero-actions :deep(.el-button:not(.el-button--primary)) {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.28);
}
.hero-actions :deep(.el-button:not(.el-button--primary):hover) {
  background: rgba(255, 255, 255, 0.2);
}

.hero-health {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 16px 22px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(6px);
}
.health-ring {
  width: 92px;
  height: 92px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.health-inner {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #18335c;
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
  padding-top: 24px;
  box-sizing: border-box;
}
.health-value {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
}
.health-unit {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}
.health-meta {
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.health-title {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
}
.health-desc {
  font-size: 13px;
  color: #fff;
  max-width: 150px;
  line-height: 1.5;
}

/* ---------- Panels ---------- */
.stats-row {
  row-gap: 18px;
}
.stats-row :deep(.el-col) {
  margin-bottom: 0;
}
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

/* ---------- Charts ---------- */
.chart-container {
  width: 100%;
}
.trend-chart {
  height: 300px;
}
.stock-chart {
  height: 320px;
}

/* ---------- Low stock ---------- */
.empty-state {
  min-height: 220px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #0aac23;
}
.empty-state p {
  margin: 4px 0 0;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}
.empty-state span {
  font-size: 12px;
  color: #9aa0a8;
}
.low-stock-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 220px;
}
.low-stock-item {
  display: flex;
  flex-direction: column;
  gap: 7px;
}
.low-stock-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.low-stock-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.low-stock-name {
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.low-stock-specs {
  font-size: 11px;
  color: #9aa0a8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.low-stock-count {
  font-size: 12px;
  color: #8a9099;
  white-space: nowrap;
}
.low-stock-count strong {
  font-size: 15px;
  color: #dc3c3d;
}
.low-stock-more {
  align-self: center;
  font-size: 12px;
  margin-top: auto;
}

/* ---------- Recent tables ---------- */
.recent-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.recent-table :deep(th.el-table__cell) {
  background: #fafbfc;
  color: #8a9099;
  font-weight: 500;
  font-size: 12px;
}
.recent-table :deep(td.el-table__cell) {
  border-bottom: 1px solid #f2f4f7;
}
.material-name {
  display: block;
  font-size: 13px;
  color: #1f2937;
  font-weight: 500;
}
.material-code {
  display: block;
  font-size: 11px;
  color: #9aa0a8;
}
.qty-in {
  color: #0aac23;
  font-weight: 600;
}
.qty-out {
  color: #e76624;
  font-weight: 600;
}
.time-text {
  color: #8a9099;
  font-size: 12px;
}

@media (max-width: 992px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
    padding: 26px;
  }
  .hero-health {
    width: 100%;
    justify-content: flex-start;
  }
}
@media (max-width: 576px) {
  .hero h1 {
    font-size: 22px;
  }
  .panel :deep(.el-card__header) {
    padding: 16px 16px 0;
  }
  .panel :deep(.el-card__body) {
    padding: 12px 16px 16px;
  }
}
</style>
