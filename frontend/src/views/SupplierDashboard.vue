<template>
  <div class="dashboard-container">
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-icon resume">
          <DocumentCopy />
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ overviewData.sendCvNum || 0 }}</div>
          <div class="stat-label">简历投递量</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon interview">
          <CircleCheck />
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ overviewData.interviewPassNum || 0 }}</div>
          <div class="stat-label">面试通过人数</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon entry">
          <User />
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ overviewData.entryNum || 0 }}</div>
          <div class="stat-label">实际入场人数</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon rate">
          <TrendCharts />
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ (overviewData.entryRate || 0) * 100 }}%</div>
          <div class="stat-label">入场率</div>
        </div>
      </el-card>
    </div>

    <div class="charts-row">
      <el-card class="chart-card">
        <template #header>
          <span>招聘数据趋势</span>
        </template>
        <div ref="trendChart" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card">
        <template #header>
          <span>各阶段转化率</span>
        </template>
        <div ref="rateChart" class="chart-container"></div>
      </el-card>
    </div>

    <div class="bottom-row">
      <el-card class="table-card">
        <template #header>
          <span>预警提醒</span>
          <el-button size="small" @click="loadWarnData">刷新</el-button>
        </template>
        <el-table :data="warnList" border>
          <el-table-column prop="msgTitle" label="标题" show-overflow-tooltip />
          <el-table-column prop="msgContent" label="内容" show-overflow-tooltip />
          <el-table-column prop="createTime" label="时间">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      <el-card class="table-card">
        <template #header>
          <span>最新填报数据</span>
          <el-button size="small" type="primary" @click="goToFill">去填报</el-button>
        </template>
        <el-table :data="latestData" border>
          <el-table-column prop="jobCode" label="岗位编码" />
          <el-table-column prop="sendCvNum" label="投递量" />
          <el-table-column prop="entryNum" label="入场人数" />
          <el-table-column prop="createTime" label="提交时间">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { DocumentCopy, CircleCheck, User, TrendCharts } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getOverview } from '@/api/statistics'
import { getWarnMsgList } from '@/api/warn'
import { getRecruitList } from '@/api/recruit'
import { useRouter } from 'vue-router'
import { formatDateTime } from '@/utils/dateFormat'

const router = useRouter()
const trendChart = ref(null)
const rateChart = ref(null)

const overviewData = reactive({
  sendCvNum: 0,
  planPassNum: 0,
  deptPassNum: 0,
  interviewPassNum: 0,
  entryNum: 0,
  entryRate: 0
})

const warnList = ref([])
const latestData = ref([])

const loadOverview = async () => {
  try {
    const res = await getOverview({})
    const data = res.data || {}
    overviewData.sendCvNum = data.sendCvNum || 0
    overviewData.planPassNum = data.planPassNum || 0
    overviewData.deptPassNum = data.deptPassNum || 0
    overviewData.interviewPassNum = data.interviewPassNum || 0
    overviewData.entryNum = data.entryNum || 0
    overviewData.entryRate = data.entryRate || 0
  } catch (error) {
    console.error('加载概览数据失败:', error)
  }
}

const loadWarnData = async () => {
  try {
    const res = await getWarnMsgList({ pageNum: 1, pageSize: 5 })
    warnList.value = res.data?.records || []
  } catch (error) {
    console.error('加载预警消息失败:', error)
  }
}

const loadLatestData = async () => {
  try {
    const res = await getRecruitList({ pageNum: 1, pageSize: 5 })
    latestData.value = res.data?.records || []
  } catch (error) {
    console.error('加载最新数据失败:', error)
  }
}

const initCharts = () => {
  if (trendChart.value) {
    const chart = echarts.init(trendChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月']
      },
      yAxis: { type: 'value' },
      series: [
        { name: '简历投递', type: 'line', data: [120, 200, 150, 180, 220, 190] },
        { name: '面试通过', type: 'line', data: [40, 60, 50, 55, 70, 65] },
        { name: '实际入场', type: 'line', data: [25, 40, 35, 38, 50, 45] }
      ]
    })
  }

  if (rateChart.value) {
    const chart = echarts.init(rateChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['初筛通过率', '二筛通过率', '面试通过率', '入场率'] },
      yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
      series: [{
        type: 'bar',
        data: [
          { value: ((overviewData.planPassNum / overviewData.sendCvNum) * 100 || 0).toFixed(1), itemStyle: { color: '#67C23A' } },
          { value: ((overviewData.deptPassNum / overviewData.planPassNum) * 100 || 0).toFixed(1), itemStyle: { color: '#409EFF' } },
          { value: ((overviewData.interviewPassNum / overviewData.deptPassNum) * 100 || 0).toFixed(1), itemStyle: { color: '#E6A23C' } },
          { value: ((overviewData.entryNum / overviewData.interviewPassNum) * 100 || 0).toFixed(1), itemStyle: { color: '#F56C6C' } }
        ]
      }]
    })
  }
}

const goToFill = () => {
  router.push('/supplier/fill')
}

onMounted(async () => {
  await loadOverview()
  await loadWarnData()
  await loadLatestData()
  nextTick(() => {
    initCharts()
  })
})
</script>

<style scoped>
.dashboard-container { padding: 20px; }
.stats-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; gap: 16px; padding: 20px; }
.stat-icon { width: 50px; height: 50px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 24px; }
.stat-icon.resume { background-color: #E8F5E9; color: #67C23A; }
.stat-icon.interview { background-color: #E3F2FD; color: #409EFF; }
.stat-icon.entry { background-color: #FFF8E1; color: #E6A23C; }
.stat-icon.rate { background-color: #FCE4EC; color: #F56C6C; }
.stat-value { font-size: 28px; font-weight: 600; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
.charts-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; margin-bottom: 20px; }
.chart-card { height: 300px; }
.chart-container { height: calc(100% - 50px); }
.bottom-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.table-card { height: 300px; }
</style>