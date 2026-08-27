<template>
  <div class="page-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">当期日志</span>
          <el-button type="primary" icon="Download" @click="handleExport">导出</el-button>
        </div>
      </template>

      <div class="tab-content">
        <el-form :model="searchForm" inline class="search-form">
          <el-form-item label="操作人">
            <el-input v-model="searchForm.operUsername" placeholder="请输入操作人" style="width: 150px;" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="操作模块">
            <el-select v-model="searchForm.operModule" placeholder="请选择模块" style="width: 140px;" clearable>
              <el-option v-for="module in moduleOptions" :key="module" :label="module" :value="module" />
            </el-select>
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="searchForm.operType" placeholder="请选择类型" style="width: 120px;" clearable>
              <el-option v-for="type in typeOptions" :key="type" :label="type" :value="type" />
            </el-select>
          </el-form-item>
          <template v-if="!searchCollapsed">
            <el-form-item label="操作时间">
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
            <el-form-item label="操作结果">
              <el-select v-model="searchForm.operResult" placeholder="请选择结果" style="width: 100px;" clearable>
                <el-option label="成功" value="成功" />
                <el-option label="失败" value="失败" />
              </el-select>
            </el-form-item>
          </template>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
            <el-button type="primary" link @click="toggleSearch">{{ searchCollapsed ? '展开' : '收起' }}</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="logData" border>
          <el-table-column prop="operUsername" label="操作人" min-width="100" />
          <el-table-column prop="operModule" label="操作模块" min-width="120" />
          <el-table-column prop="operType" label="操作类型" min-width="100" />
          <el-table-column prop="operIp" label="操作IP" min-width="140" />
          <el-table-column prop="createTime" label="操作时间" min-width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="operResult" label="操作结果" min-width="100">
            <template #default="scope">
              <el-tag :type="scope.row.operResult === '成功' ? 'success' : 'danger'">
                {{ scope.row.operResult || '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" min-width="100" fixed="right" align="center">
            <template #default="scope">
              <el-button size="small" @click="handleViewDetail(scope.row)">详情</el-button>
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
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="日志详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="日志ID">{{ detailData.logId }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detailData.operUsername }}</el-descriptions-item>
        <el-descriptions-item label="操作模块">{{ detailData.operModule }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ detailData.operType }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ detailData.operIp }}</el-descriptions-item>
        <el-descriptions-item label="操作结果">
          <el-tag :type="detailData.operResult === '成功' ? 'success' : 'danger'">
            {{ detailData.operResult || '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">{{ detailData.operContent }}</el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ detailData.createTime }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="detailData.beforeData" class="detail-section">
        <h4>请求参数</h4>
        <pre class="detail-pre">{{ formatJson(detailData.beforeData) }}</pre>
      </div>

      <div v-if="detailData.afterData" class="detail-section">
        <h4>响应结果</h4>
        <pre class="detail-pre">{{ formatJson(detailData.afterData) }}</pre>
      </div>

      <div v-if="detailData.errorMsg" class="detail-section error-section">
        <h4>异常信息</h4>
        <pre class="detail-pre error-pre">{{ detailData.errorMsg }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { queryLogList, getLogDetail, exportLogs } from '@/api/log'
import { formatDateTime } from '@/utils/dateFormat'

const moduleOptions = [
  '供应商管理', '岗位管理', '合同管理', '招聘填报', 
  '系统管理', '系统配置', '统计分析', '预警消息', 
  '认证授权', '权限管理', '资源池管理', '日志管理', '数据归档', '其他'
]

const typeOptions = ['登录', '登出', '新增', '修改', '删除', '查询', '导入', '导出', '注册', '修改密码', '其他']

const searchForm = reactive({
  operUsername: '',
  operModule: '',
  operType: '',
  operResult: '',
  startTime: '',
  endTime: ''
})

const dateRange = ref([])
const searchCollapsed = ref(true)

const toggleSearch = () => {
  searchCollapsed.value = !searchCollapsed.value
}

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const logData = ref([])
const detailDialogVisible = ref(false)
const detailData = reactive({})

const loadLogData = async () => {
  try {
    if (dateRange.value.length === 2) {
      searchForm.startTime = dateRange.value[0]
      searchForm.endTime = dateRange.value[1]
    }
    const params = {}
    if (searchForm.operUsername) params.operUsername = searchForm.operUsername
    if (searchForm.operModule) params.operModule = searchForm.operModule
    if (searchForm.operType) params.operType = searchForm.operType
    if (searchForm.operResult) params.operResult = searchForm.operResult
    if (searchForm.startTime) params.startTime = searchForm.startTime
    if (searchForm.endTime) params.endTime = searchForm.endTime
    params.pageNum = pagination.pageNum
    params.pageSize = pagination.pageSize
    const res = await queryLogList(params)
    logData.value = res.data || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载日志列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadLogData()
}

const handleReset = () => {
  searchForm.operUsername = ''
  searchForm.operModule = ''
  searchForm.operType = ''
  searchForm.operResult = ''
  searchForm.startTime = ''
  searchForm.endTime = ''
  dateRange.value = []
  searchCollapsed.value = true
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadLogData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadLogData()
}

const handleViewDetail = async (row) => {
  try {
    const res = await getLogDetail(row.logId)
    Object.assign(detailData, res.data)
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取日志详情失败')
  }
}

const handleExport = async () => {
  try {
    if (dateRange.value.length === 2) {
      searchForm.startTime = dateRange.value[0]
      searchForm.endTime = dateRange.value[1]
    }
    const params = {}
    if (searchForm.operUsername) params.operUsername = searchForm.operUsername
    if (searchForm.operModule) params.operModule = searchForm.operModule
    if (searchForm.operType) params.operType = searchForm.operType
    if (searchForm.operResult) params.operResult = searchForm.operResult
    if (searchForm.startTime) params.startTime = searchForm.startTime
    if (searchForm.endTime) params.endTime = searchForm.endTime
    const res = await exportLogs(params)
    if (res && res.data) {
      const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `当期日志_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '')}.xlsx`
      link.click()
      window.URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }
  } catch (error) {
    console.error('导出日志失败:', error)
  }
}

const formatJson = (jsonString) => {
  try {
    const obj = JSON.parse(jsonString)
    return JSON.stringify(obj, null, 2)
  } catch {
    return jsonString
  }
}

loadLogData()
</script>

<style scoped>
.page-container { padding: 20px; }
.main-card { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 18px; font-weight: bold; }
.tab-content { padding: 15px 0; }
.search-form { margin-bottom: 15px; padding: 10px; background-color: #fafafa; border-radius: 6px; }
.pagination { margin-top: 15px; display: flex; justify-content: flex-end; }

.detail-section { margin-top: 20px; }
.detail-section h4 { font-size: 14px; font-weight: bold; color: #303133; margin-bottom: 8px; }
.detail-pre { background-color: #f5f7fa; padding: 12px; border-radius: 4px; font-size: 12px; color: #606266; max-height: 300px; overflow-y: auto; }
.error-section h4 { color: #f56c6c; }
.error-pre { background-color: #fef0f0; color: #f56c6c; }
</style>
