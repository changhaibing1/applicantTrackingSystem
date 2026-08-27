<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的数据</span>
          <div class="header-right">
            <el-button @click="handleDownloadTemplate">下载模板</el-button>
            <el-button @click="handleExportDetail">明细导出</el-button>
            <el-button @click="handleExportSummary">汇总导出</el-button>
            <el-button @click="handlePrintPage">打印页面</el-button>
            <el-upload
              class="upload-btn"
              :show-file-list="false"
              :before-upload="beforeUpload"
              @change="handleUploadChange"
              accept=".xlsx,.xls"
            >
              <el-button type="success">导入数据</el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="岗位编码">
          <el-input v-model="searchForm.jobCode" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="jobCode" label="岗位编码" />
        <el-table-column prop="sendCvNum" label="简历投递量" />
        <el-table-column prop="planPassNum" label="企划初筛通过" />
        <el-table-column prop="deptPassNum" label="用人复筛通过" />
        <el-table-column prop="interviewDay" label="平均耗时(天)" />
        <el-table-column prop="interviewPassNum" label="面试通过人数" />
        <el-table-column prop="entryNum" label="实际入场人数" />
        <el-table-column prop="createTime" label="提交时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="small" @click="handlePrint(scope.row)">打印</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination 
        class="pagination"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="showDetailDialog" title="数据详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="岗位编码">{{ detailData.jobCode }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="简历投递量" :span="2">{{ detailData.sendCvNum }}</el-descriptions-item>
        <el-descriptions-item label="企划初筛通过" :span="2">{{ detailData.planPassNum }}</el-descriptions-item>
        <el-descriptions-item label="用人复筛通过" :span="2">{{ detailData.deptPassNum }}</el-descriptions-item>
        <el-descriptions-item label="平均耗时(天)" :span="2">{{ detailData.interviewDay }}</el-descriptions-item>
        <el-descriptions-item label="面试通过人数" :span="2">{{ detailData.interviewPassNum }}</el-descriptions-item>
        <el-descriptions-item label="实际入场人数" :span="2">{{ detailData.entryNum }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ formatDateTime(detailData.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <div v-if="printData" ref="printSingleContent" class="print-content">
      <h2>招聘数据详情</h2>
      <table border="1">
        <tr><td>岗位编码</td><td>{{ printData.jobCode }}</td></tr>
        <tr><td>供应商</td><td>{{ printData.supplierName }}</td></tr>
        <tr><td>简历投递量</td><td>{{ printData.sendCvNum }}</td></tr>
        <tr><td>企划初筛通过</td><td>{{ printData.planPassNum }}</td></tr>
        <tr><td>用人复筛通过</td><td>{{ printData.deptPassNum }}</td></tr>
        <tr><td>平均耗时(天)</td><td>{{ printData.interviewDay }}</td></tr>
        <tr><td>面试通过人数</td><td>{{ printData.interviewPassNum }}</td></tr>
        <tr><td>实际入场人数</td><td>{{ printData.entryNum }}</td></tr>
        <tr><td>备注</td><td>{{ printData.remark || '-' }}</td></tr>
        <tr><td>提交时间</td><td>{{ printData.createTime }}</td></tr>
      </table>
    </div>

    <el-dialog v-model="showImportResultDialog" :title="importResult.success ? '导入成功' : '导入失败'" width="500px">
      <div v-if="importResult.success">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="总条数">{{ importResult.total }}</el-descriptions-item>
          <el-descriptions-item label="成功条数">{{ importResult.successCount }}</el-descriptions-item>
          <el-descriptions-item label="失败条数">{{ importResult.failureCount }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="总条数">{{ importResult.total }}</el-descriptions-item>
          <el-descriptions-item label="成功条数">{{ importResult.successCount }}</el-descriptions-item>
          <el-descriptions-item label="失败条数">{{ importResult.failureCount }}</el-descriptions-item>
          <el-descriptions-item label="错误信息">{{ importResult.message }}</el-descriptions-item>
        </el-descriptions>
        <el-button v-if="importResult.errorLogFileName" type="primary" @click="handleDownloadErrorLog">下载错误日志</el-button>
      </div>
    </el-dialog>

    <el-progress v-if="importProgress > 0 && importProgress < 100" :percentage="importProgress" />

    <div ref="printPageContent" class="print-page-content">
      <h2>我的招聘数据报表</h2>
      <div class="print-info">打印时间: {{ new Date().toLocaleString() }}</div>
      <table border="1">
        <thead>
          <tr>
            <th>岗位编码</th>
            <th>简历投递量</th>
            <th>企划初筛通过</th>
            <th>用人复筛通过</th>
            <th>平均耗时(天)</th>
            <th>面试通过人数</th>
            <th>实际入场人数</th>
            <th>提交时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in tableData" :key="item.dataId">
            <td>{{ item.jobCode }}</td>
            <td>{{ item.sendCvNum }}</td>
            <td>{{ item.planPassNum }}</td>
            <td>{{ item.deptPassNum }}</td>
            <td>{{ item.interviewDay }}</td>
            <td>{{ item.interviewPassNum }}</td>
            <td>{{ item.entryNum }}</td>
            <td>{{ formatDateTime(item.createTime) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getRecruitList } from '@/api/recruit'
import { batchImport, downloadErrorLog, exportDetailReport, exportSummaryReport, downloadImportTemplate } from '@/api/excel'
import { formatDateTime } from '@/utils/dateFormat'

const showDetailDialog = ref(false)
const showImportResultDialog = ref(false)
const printSingleContent = ref(null)
const printPageContent = ref(null)
const printData = ref(null)
const importProgress = ref(0)

const importResult = reactive({
  success: false,
  total: 0,
  successCount: 0,
  failureCount: 0,
  message: '',
  errorLogFileName: ''
})

const searchForm = reactive({ jobCode: '' })

const detailData = reactive({})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const loadData = async () => {
  try {
    const res = await getRecruitList({ ...searchForm, ...pagination })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.jobCode = ''
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadData()
}

const handleDetail = (row) => {
  Object.assign(detailData, row)
  showDetailDialog.value = true
}

const handlePrint = (row) => {
  printData.value = { ...row }
  setTimeout(() => {
    window.print()
    printData.value = null
  }, 100)
}

const beforeUpload = (file) => {
  const isExcel = file.name.endsWith('.xlsx') || file.name.endsWith('.xls')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB')
    return false
  }
  return true
}

const handleUploadChange = async (file) => {
  if (!file || !file.raw) return
  importProgress.value = 10
  try {
    const res = await batchImport(file.raw)
    importProgress.value = 100
    Object.assign(importResult, {
      success: true,
      total: res.data?.total || 0,
      successCount: res.data?.successCount || 0,
      failureCount: res.data?.failureCount || 0,
      message: '',
      errorLogFileName: res.data?.errorLogFileName || ''
    })
    showImportResultDialog.value = true
    loadData()
  } catch (error) {
    importProgress.value = 0
    let errorMsg = '导入失败'
    let errorLogFileName = ''
    if (error.response) {
      try {
        const errorData = JSON.parse(error.response.data)
        errorMsg = errorData.msg || errorMsg
        errorLogFileName = errorData.errorLogFileName || ''
      } catch (e) {
        errorMsg = error.message || errorMsg
      }
    } else {
      errorMsg = error.message || errorMsg
    }
    Object.assign(importResult, {
      success: false,
      total: 0,
      successCount: 0,
      failureCount: 0,
      message: errorMsg,
      errorLogFileName: errorLogFileName
    })
    showImportResultDialog.value = true
  }
}

const handleDownloadErrorLog = async () => {
  try {
    const res = await downloadErrorLog(importResult.errorLogFileName)
    const blob = new Blob([res.data], { type: 'text/csv;charset=utf-8' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = importResult.errorLogFileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('下载错误日志失败')
  }
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadImportTemplate()
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '招聘数据导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('下载模板失败')
  }
}

const handleExportDetail = async () => {
  try {
    ElMessage.info('正在导出明细数据...')
    const res = await exportDetailReport(searchForm)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `我的数据明细_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('明细导出成功')
  } catch (error) {
    ElMessage.error('导出明细失败')
  }
}

const handleExportSummary = async () => {
  try {
    ElMessage.info('正在导出汇总数据...')
    const res = await exportSummaryReport(searchForm)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `我的数据汇总_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('汇总导出成功')
  } catch (error) {
    ElMessage.error('导出汇总失败')
  }
}

const handlePrintPage = () => {
  window.print()
}

loadData()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
.upload-btn { display: inline-block; }
.print-content, .print-page-content { display: none; }
@media print {
  .page-container > *:not(.print-content):not(.print-page-content) { display: none !important; }
  .print-content, .print-page-content { display: block !important; padding: 20px; }
  .print-content h2, .print-page-content h2 { text-align: center; margin-bottom: 20px; }
  .print-content table, .print-page-content table { width: 100%; border-collapse: collapse; }
  .print-content td { padding: 8px; border: 1px solid #ccc; }
}
</style>