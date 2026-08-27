<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
          <el-button @click="handleExport">导出日志</el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operType" placeholder="请选择类型">
            <el-option label="全部" :value="undefined" />
            <el-option label="登录" value="登录" />
            <el-option label="新增" value="新增" />
            <el-option label="修改" value="修改" />
            <el-option label="删除" value="删除" />
            <el-option label="导入" value="导入" />
            <el-option label="导出" value="导出" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="searchForm.operUsername" placeholder="请输入操作人" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="searchForm.startTime" type="date" placeholder="开始时间" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="searchForm.endTime" type="date" placeholder="结束时间" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-tabs v-model="activeTab" type="card" class="log-tabs">
        <el-tab-pane label="当期日志" name="current">
          <el-table :data="currentLogs" border>
            <el-table-column prop="createTime" label="操作时间">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="operUsername" label="操作人" />
            <el-table-column prop="operType" label="操作类型">
              <template #default="scope">
                <el-tag :type="getOperTypeColor(scope.row.operType)">
                  {{ scope.row.operType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operContent" label="操作内容" show-overflow-tooltip />
            <el-table-column prop="operIp" label="操作IP" />
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination 
            class="pagination"
            v-model:current-page="currentPagination.pageNum"
            v-model:page-size="currentPagination.pageSize"
            :total="currentPagination.total"
            layout="total, prev, pager, next, jumper"
            @size-change="handleCurrentSizeChange"
            @current-change="handleCurrentPageChange"
          />
        </el-tab-pane>

        <el-tab-pane label="归档日志" name="archive">
          <el-table :data="archiveLogs" border>
            <el-table-column prop="createTime" label="操作时间" />
            <el-table-column prop="operUsername" label="操作人" />
            <el-table-column prop="operType" label="操作类型">
              <template #default="scope">
                <el-tag :type="getOperTypeColor(scope.row.operType)">
                  {{ scope.row.operType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operContent" label="操作内容" show-overflow-tooltip />
            <el-table-column prop="operIp" label="操作IP" />
          </el-table>
          <el-pagination 
            class="pagination"
            v-model:current-page="archivePagination.pageNum"
            v-model:page-size="archivePagination.pageSize"
            :total="archivePagination.total"
            layout="total, prev, pager, next, jumper"
            @size-change="handleArchiveSizeChange"
            @current-change="handleArchivePageChange"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="showDetailDialog" title="日志详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作人">{{ detailData.operUsername }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ detailData.operType }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detailData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ detailData.operIp || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作内容" :span="2">{{ detailData.operContent }}</el-descriptions-item>
        <el-descriptions-item label="变更前" :span="2">
          <pre class="pre-data">{{ detailData.beforeData || '-' }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="变更后" :span="2">
          <pre class="pre-data">{{ detailData.afterData || '-' }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperLogList, exportCurrentLog } from '@/api/log'
import { formatDateTime } from '@/utils/dateFormat'

const activeTab = ref('current')
const showDetailDialog = ref(false)

const searchForm = reactive({ operType: '', operUsername: '', startTime: '', endTime: '' })

const detailData = reactive({})

const currentPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const archivePagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const currentLogs = ref([])
const archiveLogs = ref([])

const getOperTypeColor = (type) => {
  const map = { '登录': 'info', '新增': 'success', '修改': 'warning', '删除': 'danger', '导入': 'primary', '导出': 'primary' }
  return map[type] || 'info'
}

const loadCurrentLogs = async () => {
  try {
    const res = await getOperLogList({ ...searchForm, archiveTag: 0, ...currentPagination })
    currentLogs.value = res.data?.records || []
    currentPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载当期日志失败:', error)
  }
}

const loadArchiveLogs = async () => {
  try {
    const res = await getOperLogList({ ...searchForm, archiveTag: 1, ...archivePagination })
    archiveLogs.value = res.data?.records || []
    archivePagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载归档日志失败:', error)
  }
}

const handleSearch = () => {
  currentPagination.pageNum = 1
  loadCurrentLogs()
}

const handleReset = () => {
  searchForm.operType = ''
  searchForm.operUsername = ''
  searchForm.startTime = ''
  searchForm.endTime = ''
  handleSearch()
}

const handleCurrentSizeChange = (size) => {
  currentPagination.pageSize = size
  loadCurrentLogs()
}

const handleCurrentPageChange = (page) => {
  currentPagination.pageNum = page
  loadCurrentLogs()
}

const handleArchiveSizeChange = (size) => {
  archivePagination.pageSize = size
  loadArchiveLogs()
}

const handleArchivePageChange = (page) => {
  archivePagination.pageNum = page
  loadArchiveLogs()
}

const handleDetail = (row) => {
  Object.assign(detailData, row)
  showDetailDialog.value = true
}

const handleExport = async () => {
  try {
    const params = activeTab.value === 'current' 
      ? { ...searchForm, archiveTag: 0 } 
      : { ...searchForm, archiveTag: 1 }
    const res = await exportCurrentLog(params)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `操作日志_${activeTab.value}_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  }
}

loadCurrentLogs()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.log-tabs { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
.pre-data { white-space: pre-wrap; word-break: break-all; max-height: 200px; overflow-y: auto; }
</style>