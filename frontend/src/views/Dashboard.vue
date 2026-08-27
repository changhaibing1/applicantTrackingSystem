<template>
  <div class="dashboard">
    <div class="filter-bar">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        :shortcuts="dateShortcuts"
        @change="handleDateChange"
        class="date-picker"
      />
      <el-button type="primary" @click="refreshAll" :loading="loading">刷新</el-button>
    </div>

    <div class="stats-card" v-loading="overviewLoading">
      <div class="stat-item">
        <el-icon class="stat-icon blue"><UserFilled /></el-icon>
        <div class="stat-info">
          <span class="stat-value">{{ formatNumber(stats.totalSupplier) }}</span>
          <span class="stat-label">供应商总数</span>
        </div>
      </div>
      <div class="stat-item">
        <el-icon class="stat-icon green"><EditPen /></el-icon>
        <div class="stat-info">
          <span class="stat-value">{{ formatNumber(stats.totalRecruit) }}</span>
          <span class="stat-label">填报总数</span>
        </div>
      </div>
      <div class="stat-item">
        <el-icon class="stat-icon orange"><OfficeBuilding /></el-icon>
        <div class="stat-info">
          <span class="stat-value">{{ formatNumber(stats.totalJob) }}</span>
          <span class="stat-label">岗位总数</span>
        </div>
      </div>
      <div class="stat-item">
        <el-icon class="stat-icon purple"><Document /></el-icon>
        <div class="stat-info">
          <span class="stat-value">{{ formatNumber(stats.totalContract) }}</span>
          <span class="stat-label">合同总数</span>
        </div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-card">
        <h3 class="chart-title">供应商投递量统计</h3>
        <div ref="supplierChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">转化率趋势</h3>
        <div ref="rateChart" class="chart-container"></div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-card">
        <h3 class="chart-title">资源池入场占比</h3>
        <div ref="poolChart" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">月度趋势</h3>
        <div ref="monthChart" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { UserFilled, EditPen, OfficeBuilding, Document } from '@element-plus/icons-vue'
import {
  getDashboardOverview,
  getDashboardSupplierCv,
  getDashboardConversionRate,
  getDashboardPoolRatio,
  getDashboardMonthTrend
} from '@/api/dashboard'

const dateShortcuts = [
  {
    text: '本月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setDate(1)
      return [start, end]
    }
  },
  {
    text: '上月',
    value: () => {
      const end = new Date()
      end.setDate(0)
      const start = new Date(end.getFullYear(), end.getMonth(), 1)
      return [start, end]
    }
  },
  {
    text: '近3月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setMonth(start.getMonth() - 3)
      return [start, end]
    }
  },
  {
    text: '今年',
    value: () => {
      const now = new Date()
      return [new Date(now.getFullYear(), 0, 1), now]
    }
  }
]

const dateRange = ref(null)
const loading = ref(false)
const overviewLoading = ref(false)

const stats = reactive({
  totalSupplier: 0,
  totalRecruit: 0,
  totalJob: 0,
  totalContract: 0
})

const supplierChart = ref(null)
const rateChart = ref(null)
const poolChart = ref(null)
const monthChart = ref(null)

let supplierChartInstance = null
let rateChartInstance = null
let poolChartInstance = null
let monthChartInstance = null

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return Number(num).toLocaleString('zh-CN')
}

const getParams = () => {
  const params = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0] + ' 00:00:00'
    params.endDate = dateRange.value[1] + ' 23:59:59'
  }
  return params
}

const handleDateChange = () => {
  refreshAll()
}

const initSupplierChart = () => {
  supplierChartInstance = echarts.init(supplierChart.value)
  supplierChartInstance.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: [], axisLabel: { interval: 0, rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      data: [],
      type: 'bar',
      itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] },
      barWidth: '50%',
      emphasis: { itemStyle: { color: '#66b1ff' } }
    }]
  })
}

const initRateChart = () => {
  rateChartInstance = echarts.init(rateChart.value)
  rateChartInstance.setOption({
    tooltip: { trigger: 'axis', formatter: (params) => {
      const p = params[0]
      return `${p.name}<br/>转化率: ${p.value}%`
    }},
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: [] },
    yAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' } },
    series: [{
      data: [],
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      itemStyle: { color: '#67C23A' },
      lineStyle: { width: 2 },
      areaStyle: { color: {
        type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
          { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
        ]
      }}
    }]
  })
}

const initPoolChart = () => {
  poolChartInstance = echarts.init(poolChart.value)
  poolChartInstance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0,
      left: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 11 }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '72%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}: {d}%', fontSize: 11 },
      labelLine: { show: true, length: 10, length2: 10 },
      data: [],
      color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#5470C6', '#91CC75', '#FAC858', '#EE6666', '#73C0DE', '#3BA272']
    }]
  })
}

const initMonthChart = () => {
  monthChartInstance = echarts.init(monthChart.value)
  monthChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: [] },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      data: [],
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      itemStyle: { color: '#409EFF' },
      lineStyle: { width: 2 },
      areaStyle: { color: {
        type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ]
      }}
    }]
  })
}

const loadOverview = async () => {
  overviewLoading.value = true
  try {
    const res = await getDashboardOverview(getParams())
    const d = res.data || {}
    stats.totalSupplier = d.totalSupplier || 0
    stats.totalRecruit = d.totalRecruit || 0
    stats.totalJob = d.totalJob || 0
    stats.totalContract = d.totalContract || 0
  } catch (e) {
    console.error('加载概览失败:', e)
  } finally {
    overviewLoading.value = false
  }
}

const loadSupplierChart = async () => {
  try {
    const res = await getDashboardSupplierCv(getParams())
    const d = res.data || {}
    await nextTick()
    if (!supplierChartInstance) initSupplierChart()
    supplierChartInstance.setOption({
      xAxis: { data: d.xAxis || [] },
      series: [{ data: d.series?.data || [] }]
    })
  } catch (e) {
    console.error('加载供应商投递失败:', e)
  }
}

const loadRateChart = async () => {
  try {
    const res = await getDashboardConversionRate(getParams())
    const d = res.data || {}
    await nextTick()
    if (!rateChartInstance) initRateChart()
    rateChartInstance.setOption({
      xAxis: { data: d.xAxis || [] },
      series: [{ data: d.series?.data || [] }]
    })
  } catch (e) {
    console.error('加载转化率失败:', e)
  }
}

const loadPoolChart = async () => {
  try {
    const res = await getDashboardPoolRatio(getParams())
    const d = res.data || {}
    await nextTick()
    if (!poolChartInstance) initPoolChart()
    const pieData = (d.data || []).filter(item => item.value > 0)
    poolChartInstance.setOption({
      series: [{ data: pieData }]
    })
  } catch (e) {
    console.error('加载资源池占比失败:', e)
  }
}

const loadMonthChart = async () => {
  try {
    const res = await getDashboardMonthTrend(getParams())
    const d = res.data || {}
    await nextTick()
    if (!monthChartInstance) initMonthChart()
    monthChartInstance.setOption({
      xAxis: { data: d.xAxis || [] },
      series: [{ data: d.series?.data || [] }]
    })
  } catch (e) {
    console.error('加载月度趋势失败:', e)
  }
}

const refreshAll = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadOverview(),
      loadSupplierChart(),
      loadRateChart(),
      loadPoolChart(),
      loadMonthChart()
    ])
  } finally {
    loading.value = false
  }
}

const handleResize = () => {
  supplierChartInstance?.resize()
  rateChartInstance?.resize()
  poolChartInstance?.resize()
  monthChartInstance?.resize()
}

onMounted(async () => {
  initSupplierChart()
  initRateChart()
  initPoolChart()
  initMonthChart()
  await refreshAll()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  supplierChartInstance?.dispose()
  rateChartInstance?.dispose()
  poolChartInstance?.dispose()
  monthChartInstance?.dispose()
})
</script>

<style scoped>
.dashboard { padding: 20px; }

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}
.date-picker { width: 300px; }

.stats-card { display: flex; gap: 20px; margin-bottom: 20px; }
.stat-item { flex: 1; display: flex; align-items: center; gap: 16px; padding: 20px; background-color: #fff; border-radius: 8px; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.stat-icon { font-size: 32px; }
.stat-icon.blue { color: #409EFF; }
.stat-icon.green { color: #67C23A; }
.stat-icon.orange { color: #E6A23C; }
.stat-icon.purple { color: #909399; }
.stat-info { display: flex; flex-direction: column; }
.stat-value { font-size: 24px; font-weight: bold; color: #303133; }
.stat-label { font-size: 14px; color: #909399; }

.chart-row { display: flex; gap: 20px; margin-bottom: 20px; }
.chart-card { flex: 1; background-color: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.chart-title { font-size: 16px; font-weight: 500; color: #303133; margin-bottom: 16px; }
.chart-container { height: 320px; }

@media (max-width: 1200px) {
  .stats-card { flex-wrap: wrap; }
  .stat-item { min-width: calc(50% - 10px); }
  .chart-row { flex-direction: column; }
}
</style>