<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资源池汇总</span>
          <el-button type="primary" @click="handleExport">导出Excel</el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="填报时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 280px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="categoryName" label="资源池分类" width="150" fixed="left" />
        <el-table-column prop="jobDemand" label="岗位需求" width="100" align="right" />
        <el-table-column prop="respondedJobs" label="被响应的岗位" width="120" align="right" />
        <el-table-column prop="jobResponseRate" label="岗位响应率" width="120" align="right" />
        <el-table-column prop="resumeSupply" label="简历供给" width="100" align="right" />
        <el-table-column prop="firstScreenPass" label="初筛通过简历" width="120" align="right" />
        <el-table-column prop="firstScreenPassRate" label="初筛通过率" width="120" align="right" />
        <el-table-column prop="interviewCount" label="面试数" width="100" align="right" />
        <el-table-column prop="secondScreenPassRate" label="二筛通过率" width="120" align="right" />
        <el-table-column prop="proposedHireCount" label="拟录用人数" width="120" align="right" />
        <el-table-column prop="interviewPassRate" label="面试通过率" width="120" align="right" />
        <el-table-column prop="entryCount" label="入场人数" width="100" align="right" />
        <el-table-column prop="hireSuccessRate" label="招录成功率" width="120" align="right" />
        <el-table-column prop="jobSatisfactionRate" label="岗位满足率" width="120" align="right" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getResourcePoolSummary, exportResourcePoolSummary } from '@/api/stat'

const loading = ref(false)
const tableData = ref([])
const dateRange = ref([])

const searchForm = reactive({
  startDate: '',
  endDate: ''
})

const loadData = async () => {
  try {
    loading.value = true
    if (dateRange.value && dateRange.value.length === 2) {
      searchForm.startDate = dateRange.value[0]
      searchForm.endDate = dateRange.value[1]
    } else {
      searchForm.startDate = ''
      searchForm.endDate = ''
    }
    const res = await getResourcePoolSummary(searchForm)
    tableData.value = res.data || []
  } catch (error) {
    console.error('加载资源池汇总数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadData()
}

const handleReset = () => {
  dateRange.value = []
  loadData()
}

const handleExport = async () => {
  try {
    if (dateRange.value && dateRange.value.length === 2) {
      searchForm.startDate = dateRange.value[0]
      searchForm.endDate = dateRange.value[1]
    } else {
      searchForm.startDate = ''
      searchForm.endDate = ''
    }
    const res = await exportResourcePoolSummary(searchForm)
    if (res && res.data) {
      const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `资源池汇总_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '')}.xlsx`
      link.click()
      window.URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }
  } catch (error) {
    console.error('导出资源池汇总失败:', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>