<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>统计报表</span>
          <el-button @click="handleExport">导出报表</el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" type="card" class="stat-tabs">
        <el-tab-pane label="供应商汇总" name="supplier">
          <el-form :model="supplierForm" inline class="search-form">
            <el-form-item label="统计月份">
              <el-date-picker v-model="supplierForm.statMonth" type="month" placeholder="选择月份" value-format="YYYY-MM" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadSupplierData">查询</el-button>
            </el-form-item>
          </el-form>
          
          <div class="chart-section">
            <el-card class="chart-card">
              <template #header>
                <span>供应商投递量柱状图</span>
              </template>
              <div ref="supplierBarChart" class="chart-container"></div>
            </el-card>
            
            <el-card class="chart-card">
              <template #header>
                <span>供应商转化率折线图</span>
              </template>
              <div ref="supplierRateChart" class="chart-container"></div>
            </el-card>
          </div>

          <el-table :data="supplierSummary" border>
            <el-table-column prop="supplierName" label="供应商" />
            <el-table-column prop="sendCvNum" label="总投递量" />
            <el-table-column prop="planPassNum" label="初筛通过" />
            <el-table-column prop="deptPassNum" label="复筛通过" />
            <el-table-column prop="interviewPassNum" label="面试通过" />
            <el-table-column prop="entryNum" label="入场人数" />
            <el-table-column prop="firstScreenRate" label="初筛通过率">
              <template #default="scope">{{ scope.row.rates?.firstScreenRate || 0 }}%</template>
            </el-table-column>
            <el-table-column prop="secondScreenRate" label="复筛通过率">
              <template #default="scope">{{ scope.row.rates?.secondScreenRate || 0 }}%</template>
            </el-table-column>
            <el-table-column prop="interviewRate" label="面试通过率">
              <template #default="scope">{{ scope.row.rates?.interviewRate || 0 }}%</template>
            </el-table-column>
            <el-table-column prop="recruitSuccessRate" label="入场率">
              <template #default="scope">{{ scope.row.rates?.recruitSuccessRate || 0 }}%</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="资源池汇总" name="pool">
          <el-form :model="poolForm" inline class="search-form">
            <el-form-item label="统计月份">
              <el-date-picker v-model="poolForm.statMonth" type="month" placeholder="选择月份" value-format="YYYY-MM" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadPoolData">查询</el-button>
            </el-form-item>
          </el-form>

          <div class="chart-section">
            <el-card class="chart-card">
              <template #header>
                <span>资源池入场饼图</span>
              </template>
              <div ref="poolPieChart" class="chart-container"></div>
            </el-card>
            
            <el-card class="chart-card">
              <template #header>
                <span>资源池投递量柱状图</span>
              </template>
              <div ref="poolBarChart" class="chart-container"></div>
            </el-card>
          </div>

          <el-table :data="poolSummary" border>
            <el-table-column prop="poolName" label="资源池" />
            <el-table-column prop="sendCvNum" label="总投递量" />
            <el-table-column prop="planPassNum" label="初筛通过" />
            <el-table-column prop="deptPassNum" label="复筛通过" />
            <el-table-column prop="interviewPassNum" label="面试通过" />
            <el-table-column prop="entryNum" label="入场人数" />
            <el-table-column prop="entryRate" label="入场率">
              <template #default="scope">{{ (scope.row.entryNum / (scope.row.interviewPassNum || 1) * 100).toFixed(1) }}%</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="月度汇总" name="month">
          <el-form :model="monthForm" inline class="search-form">
            <el-form-item label="年份">
              <el-select v-model="monthForm.year" placeholder="选择年份">
                <el-option v-for="year in yearOptions" :key="year" :label="year + '年'" :value="year" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadMonthData">查询</el-button>
            </el-form-item>
          </el-form>

          <div class="chart-section">
            <el-card class="chart-card full-width">
              <template #header>
                <span>月度趋势图</span>
              </template>
              <div ref="monthTrendChart" class="chart-container"></div>
            </el-card>
          </div>

          <el-table :data="monthSummary" border>
            <el-table-column prop="month" label="月份" />
            <el-table-column prop="sendCvNum" label="总投递量" />
            <el-table-column prop="planPassNum" label="初筛通过" />
            <el-table-column prop="deptPassNum" label="复筛通过" />
            <el-table-column prop="interviewPassNum" label="面试通过" />
            <el-table-column prop="entryNum" label="入场人数" />
            <el-table-column prop="avgEntryRate" label="平均入场率">
              <template #default="scope">{{ scope.row.rates?.recruitSuccessRate || 0 }}%</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="合同汇总" name="contract">
          <el-form :model="contractForm" inline class="search-form">
            <el-form-item label="统计月份">
              <el-date-picker v-model="contractForm.statMonth" type="month" placeholder="选择月份" value-format="YYYY-MM" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadContractData">查询</el-button>
            </el-form-item>
          </el-form>

          <div class="chart-section">
            <el-card class="chart-card">
              <template #header>
                <span>合同投递量柱状图</span>
              </template>
              <div ref="contractBarChart" class="chart-container"></div>
            </el-card>
            
            <el-card class="chart-card">
              <template #header>
                <span>合同入场饼图</span>
              </template>
              <div ref="contractPieChart" class="chart-container"></div>
            </el-card>
          </div>

          <el-table :data="contractSummary" border>
            <el-table-column prop="contractNo" label="合同编号" />
            <el-table-column prop="sendCvNum" label="总投递量" />
            <el-table-column prop="planPassNum" label="初筛通过" />
            <el-table-column prop="deptPassNum" label="复筛通过" />
            <el-table-column prop="interviewPassNum" label="面试通过" />
            <el-table-column prop="entryNum" label="入场人数" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import { getSupplierSummary, getPoolSummary, getMonthSummary, getContractSummary, exportStatReport } from '@/api/stat'

const router = useRouter()

const activeTab = ref('supplier')

const supplierForm = reactive({ statMonth: '' })
const poolForm = reactive({ statMonth: '' })
const monthForm = reactive({ year: new Date().getFullYear() })
const contractForm = reactive({ statMonth: '' })

const supplierSummary = ref([])
const poolSummary = ref([])
const monthSummary = ref([])
const contractSummary = ref([])

const yearOptions = [new Date().getFullYear(), new Date().getFullYear() - 1, new Date().getFullYear() - 2]

const supplierBarChart = ref(null)
const supplierRateChart = ref(null)
const poolPieChart = ref(null)
const poolBarChart = ref(null)
const monthTrendChart = ref(null)
const contractBarChart = ref(null)
const contractPieChart = ref(null)

const charts = []

const loadSupplierData = async () => {
  try {
    const params = supplierForm.statMonth ? {
      startDate: supplierForm.statMonth + '-01',
      endDate: new Date(new Date(supplierForm.statMonth + '-01').getMonth() + 1, 0).toISOString().split('T')[0]
    } : {}
    const res = await getSupplierSummary(params)
    supplierSummary.value = res.data || []
    nextTick(() => {
      initSupplierBarChart()
      initSupplierRateChart()
    })
  } catch (error) {
    console.error('加载供应商汇总失败:', error)
  }
}

const loadPoolData = async () => {
  try {
    const params = poolForm.statMonth ? {
      startDate: poolForm.statMonth + '-01',
      endDate: new Date(new Date(poolForm.statMonth + '-01').getMonth() + 1, 0).toISOString().split('T')[0]
    } : {}
    const res = await getPoolSummary(params)
    poolSummary.value = res.data || []
    nextTick(() => {
      initPoolPieChart()
      initPoolBarChart()
    })
  } catch (error) {
    console.error('加载资源池汇总失败:', error)
  }
}

const loadMonthData = async () => {
  try {
    const res = await getMonthSummary(monthForm)
    monthSummary.value = res.data || []
    nextTick(() => {
      initMonthTrendChart()
    })
  } catch (error) {
    console.error('加载月度汇总失败:', error)
  }
}

const loadContractData = async () => {
  try {
    const params = contractForm.statMonth ? {
      startDate: contractForm.statMonth + '-01',
      endDate: new Date(new Date(contractForm.statMonth + '-01').getMonth() + 1, 0).toISOString().split('T')[0]
    } : {}
    const res = await getContractSummary(params)
    contractSummary.value = res.data || []
    nextTick(() => {
      initContractBarChart()
      initContractPieChart()
    })
  } catch (error) {
    console.error('加载合同汇总失败:', error)
  }
}

const initSupplierBarChart = () => {
  if (!supplierBarChart.value) return
  const chart = echarts.init(supplierBarChart.value)
  charts.push(chart)
  
  const names = supplierSummary.value.map(item => item.supplierName || '未知')
  const sendCvData = supplierSummary.value.map(item => item.sendCvNum || 0)
  const entryData = supplierSummary.value.map(item => item.entryNum || 0)
  
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['简历投递量', '入场人数'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value' },
    series: [
      { name: '简历投递量', type: 'bar', data: sendCvData, itemStyle: { color: '#409EFF' } },
      { name: '入场人数', type: 'bar', data: entryData, itemStyle: { color: '#67C23A' } }
    ]
  })
  
  chart.on('click', (params) => {
    const item = supplierSummary.value[params.dataIndex]
    if (item.supplierId) {
      router.push(`/supplier?supplierId=${item.supplierId}`)
    }
  })
}

const initSupplierRateChart = () => {
  if (!supplierRateChart.value) return
  const chart = echarts.init(supplierRateChart.value)
  charts.push(chart)
  
  const names = supplierSummary.value.map(item => item.supplierName || '未知')
  const firstScreenRate = supplierSummary.value.map(item => (item.rates?.firstScreenRate || 0))
  const secondScreenRate = supplierSummary.value.map(item => (item.rates?.secondScreenRate || 0))
  const interviewRate = supplierSummary.value.map(item => (item.rates?.interviewRate || 0))
  const recruitSuccessRate = supplierSummary.value.map(item => (item.rates?.recruitSuccessRate || 0))
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['初筛通过率', '复筛通过率', '面试通过率', '入场率'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
    series: [
      { name: '初筛通过率', type: 'line', data: firstScreenRate, smooth: true },
      { name: '复筛通过率', type: 'line', data: secondScreenRate, smooth: true },
      { name: '面试通过率', type: 'line', data: interviewRate, smooth: true },
      { name: '入场率', type: 'line', data: recruitSuccessRate, smooth: true }
    ]
  })
  
  chart.on('click', (params) => {
    const item = supplierSummary.value[params.dataIndex]
    if (item.supplierId) {
      router.push(`/supplier?supplierId=${item.supplierId}`)
    }
  })
}

const initPoolPieChart = () => {
  if (!poolPieChart.value) return
  const chart = echarts.init(poolPieChart.value)
  charts.push(chart)
  
  const pieData = poolSummary.value.map(item => ({
    name: item.poolName || '未知',
    value: item.entryNum || 0,
    poolId: item.poolId
  }))
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['55%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 18, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: pieData
    }]
  })
  
  chart.on('click', (params) => {
    if (params.data.poolId) {
      router.push(`/recruit?poolId=${params.data.poolId}`)
    }
  })
}

const initPoolBarChart = () => {
  if (!poolBarChart.value) return
  const chart = echarts.init(poolBarChart.value)
  charts.push(chart)
  
  const names = poolSummary.value.map(item => item.poolName || '未知')
  const sendCvData = poolSummary.value.map(item => item.sendCvNum || 0)
  
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value' },
    series: [{ name: '投递量', type: 'bar', data: sendCvData, itemStyle: { color: '#E6A23C' } }]
  })
  
  chart.on('click', (params) => {
    const item = poolSummary.value[params.dataIndex]
    if (item.poolId) {
      router.push(`/recruit?poolId=${item.poolId}`)
    }
  })
}

const initMonthTrendChart = () => {
  if (!monthTrendChart.value) return
  const chart = echarts.init(monthTrendChart.value)
  charts.push(chart)
  
  const months = monthSummary.value.map(item => item.month?.substring(5) || '')
  const sendCvData = monthSummary.value.map(item => item.sendCvNum || 0)
  const planPassData = monthSummary.value.map(item => item.planPassNum || 0)
  const deptPassData = monthSummary.value.map(item => item.deptPassNum || 0)
  const interviewPassData = monthSummary.value.map(item => item.interviewPassNum || 0)
  const entryData = monthSummary.value.map(item => item.entryNum || 0)
  
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['简历投递', '初筛通过', '复筛通过', '面试通过', '入场人数'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: months },
    yAxis: { type: 'value' },
    series: [
      { name: '简历投递', type: 'line', data: sendCvData, smooth: true },
      { name: '初筛通过', type: 'line', data: planPassData, smooth: true },
      { name: '复筛通过', type: 'line', data: deptPassData, smooth: true },
      { name: '面试通过', type: 'line', data: interviewPassData, smooth: true },
      { name: '入场人数', type: 'line', data: entryData, smooth: true }
    ]
  })
  
  chart.on('click', (params) => {
    const item = monthSummary.value[params.dataIndex]
    if (item.month) {
      router.push(`/recruit?startDate=${item.month}-01&endDate=${new Date(new Date(item.month + '-01').getMonth() + 1, 0).toISOString().split('T')[0]}`)
    }
  })
}

const initContractBarChart = () => {
  if (!contractBarChart.value) return
  const chart = echarts.init(contractBarChart.value)
  charts.push(chart)
  
  const names = contractSummary.value.map(item => item.contractNo || '未知')
  const sendCvData = contractSummary.value.map(item => item.sendCvNum || 0)
  
  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: names },
    yAxis: { type: 'value' },
    series: [{ name: '投递量', type: 'bar', data: sendCvData, itemStyle: { color: '#909399' } }]
  })
  
  chart.on('click', (params) => {
    const item = contractSummary.value[params.dataIndex]
    if (item.contractId) {
      router.push(`/recruit?contractId=${item.contractId}`)
    }
  })
}

const initContractPieChart = () => {
  if (!contractPieChart.value) return
  const chart = echarts.init(contractPieChart.value)
  charts.push(chart)
  
  const pieData = contractSummary.value.map(item => ({
    name: item.contractNo || '未知',
    value: item.entryNum || 0,
    contractId: item.contractId
  }))
  
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['55%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 18, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: pieData
    }]
  })
  
  chart.on('click', (params) => {
    if (params.data.contractId) {
      router.push(`/recruit?contractId=${params.data.contractId}`)
    }
  })
}

const handleExport = async () => {
  try {
    const res = await exportStatReport({ type: activeTab.value, ...(activeTab.value === 'supplier' ? supplierForm : activeTab.value === 'pool' ? poolForm : activeTab.value === 'month' ? monthForm : contractForm) })
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `统计报表_${activeTab.value}_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

const handleResize = () => {
  charts.forEach(chart => chart.resize())
}

onMounted(() => {
  loadSupplierData()
  window.addEventListener('resize', handleResize)
})

watch(activeTab, (newTab) => {
  if (newTab === 'supplier') {
    loadSupplierData()
  } else if (newTab === 'pool') {
    loadPoolData()
  } else if (newTab === 'month') {
    loadMonthData()
  } else if (newTab === 'contract') {
    loadContractData()
  }
})
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.stat-tabs { margin-bottom: 20px; }
.search-form { margin-bottom: 20px; }

.chart-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.chart-section .full-width {
  grid-column: span 2;
}

.chart-card {
  height: 350px;
}

.chart-container {
  height: calc(100% - 50px);
}

@media screen and (max-width: 768px) {
  .chart-section {
    grid-template-columns: 1fr;
  }
  .chart-section .full-width {
    grid-column: span 1;
  }
}
</style>
