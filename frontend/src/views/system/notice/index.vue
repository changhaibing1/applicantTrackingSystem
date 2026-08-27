<template>
  <div class="notice-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">通知公告管理</span>
          <el-button 
            v-if="!isSupplier" 
            type="primary" 
            icon="Plus" 
            @click="handleAdd"
          >
            新增公告
          </el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="标题">
          <el-input 
            v-model="searchForm.title" 
            placeholder="请输入标题" 
            clearable 
            @keyup.enter="handleSearch"
            style="width: 200px;" 
          />
        </el-form-item>
        <el-form-item label="消息类型">
          <el-select 
            v-model="searchForm.msgType" 
            placeholder="请选择消息类型" 
            clearable
            style="width: 150px;"
          >
            <el-option label="系统消息" :value="1" />
            <el-option label="通知公告" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select 
            v-model="searchForm.publishStatus" 
            placeholder="请选择发布状态" 
            clearable
            style="width: 150px;"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已撤销" :value="2" />
          </el-select>
        </el-form-item>
        <template v-if="!searchCollapsed">
          <el-form-item label="发布时间">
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
        </template>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" link @click="toggleSearch">{{ searchCollapsed ? '展开' : '收起' }}</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="msgType" label="消息类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.msgType === 1" type="info">系统消息</el-tag>
            <el-tag v-else type="success">通知公告</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.priority === 1" type="danger">高</el-tag>
            <el-tag v-else-if="scope.row.priority === 2" type="warning">中</el-tag>
            <el-tag v-else type="info">低</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiveType" label="接收范围" width="100">
          <template #default="scope">
            <span v-if="scope.row.receiveType === 1">全体用户</span>
            <span v-else>指定供应商</span>
          </template>
        </el-table-column>
        <el-table-column prop="publishUserName" label="发布人" width="120" />
        <el-table-column prop="publishStatus" label="发布状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.publishStatus === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="scope.row.publishStatus === 1" type="success">已发布</el-tag>
            <el-tag v-else type="danger">已撤销</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button 
              size="small" 
              type="primary"
              link
              @click="handleViewDetail(scope.row)"
            >
              查看
            </el-button>
            <template v-if="!isSupplier">
              <el-button 
                size="small" 
                @click="handleEdit(scope.row)"
                :disabled="scope.row.publishStatus !== 0"
              >
                编辑
              </el-button>
              <el-dropdown trigger="click" @command="(cmd) => handleDropdownCommand(cmd, scope.row)">
                <el-button size="small">
                  更多
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item 
                      command="publish"
                      :disabled="scope.row.publishStatus !== 0"
                    >
                      发布
                    </el-dropdown-item>
                    <el-dropdown-item 
                      command="cancel"
                      :disabled="scope.row.publishStatus !== 1"
                    >
                      撤销
                    </el-dropdown-item>
                    <el-dropdown-item 
                      command="delete"
                      style="color: #f56c6c;"
                    >
                      删除
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination 
        class="pagination"
        :current-page="pagination.pageNum"
        :page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </el-card>

    <NoticeDialog 
      v-model="dialogVisible" 
      :notice-data="currentNotice"
      @success="handleDialogSuccess"
    />

    <el-dialog
      v-model="detailVisible"
      title="公告详情"
      width="800px"
    >
      <div v-if="detailData" class="detail-container">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题" :span="2">
            {{ detailData.title }}
          </el-descriptions-item>
          <el-descriptions-item label="消息类型">
            {{ detailData.msgType === 1 ? '系统消息' : '通知公告' }}
          </el-descriptions-item>
          <el-descriptions-item label="优先级">
            {{ detailData.priority === 1 ? '高' : detailData.priority === 2 ? '中' : '低' }}
          </el-descriptions-item>
          <el-descriptions-item label="接收范围" :span="2">
            <span v-if="detailData.receiveType === 1">全体用户</span>
            <span v-else>
              指定供应商
              <el-tag v-if="detailData.receiverNames && detailData.receiverNames.length > 0" 
                v-for="name in detailData.receiverNames" 
                :key="name" 
                style="margin-left: 5px;"
              >
                {{ name }}
              </el-tag>
              <span v-if="(!detailData.receiverNames || detailData.receiverNames.length === 0)" style="color: #909399;">（无）</span>
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="发布状态">
            <el-tag v-if="detailData.publishStatus === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="detailData.publishStatus === 1" type="success">已发布</el-tag>
            <el-tag v-else type="danger">已撤销</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发布人">
            {{ detailData.publishUserName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="发布时间">
            {{ formatDateTime(detailData.publishTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="公告分类">
            {{ detailData.noticeCategory || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="摘要" :span="2">
            {{ detailData.summary || '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <div class="detail-content">
          <div class="content-label">公告内容</div>
          <div class="content-body" v-html="detailData.content"></div>
        </div>
        <div class="detail-content" v-if="detailData">
          <div class="content-label">附件列表</div>
          <div v-if="parseAttachments(detailData.attachment).length === 0" class="no-attachment">无附件</div>
          <div v-else class="attachment-list">
            <div v-for="(item, index) in parseAttachments(detailData.attachment)" :key="index" class="attachment-item">
              <span class="attachment-name">{{ item.name }}</span>
              <el-button type="primary" link size="small" @click="handleDownloadAttachment(item.url, item.name)">下载</el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getNoticePage, getNoticeDetail, publishNotice, cancelNotice, deleteNotice, downloadNoticeFile } from '@/api/notice'
import NoticeDialog from './components/NoticeDialog.vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const currentNotice = ref(null)
const dateRange = ref([])
const detailVisible = ref(false)
const detailData = ref(null)
const searchCollapsed = ref(true)

const toggleSearch = () => {
  searchCollapsed.value = !searchCollapsed.value
}

const searchForm = reactive({
  title: '',
  msgType: null,
  publishStatus: null,
  startTime: '',
  endTime: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const isSupplier = computed(() => {
  const roleCode = localStorage.getItem('roleCode')
  return roleCode === 'SUPPLIER' || roleCode === 'SUPPLIER_ADMIN'
})

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const loadData = async () => {
  try {
    loading.value = true
    if (dateRange.value && dateRange.value.length === 2) {
      searchForm.startTime = dateRange.value[0]
      searchForm.endTime = dateRange.value[1]
    } else {
      searchForm.startTime = null
      searchForm.endTime = null
    }
    
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (searchForm.title) params.title = searchForm.title
    if (searchForm.msgType) params.msgType = searchForm.msgType
    if (searchForm.publishStatus != null) params.publishStatus = searchForm.publishStatus
    if (searchForm.startTime) params.startTime = searchForm.startTime
    if (searchForm.endTime) params.endTime = searchForm.endTime
    
    const res = await getNoticePage(params)
    if (res.code === 200) {
      tableData.value = res.data || []
      pagination.total = res.total || 0
    } else {
      ElMessage.error(res.msg || '加载数据失败')
    }
  } catch (error) {
    console.error('加载公告列表失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.title = ''
  searchForm.msgType = null
  searchForm.publishStatus = null
  searchForm.startTime = null
  searchForm.endTime = null
  dateRange.value = []
  searchCollapsed.value = true
  pagination.pageNum = 1
  loadData()
}

const handleAdd = () => {
  currentNotice.value = null
  dialogVisible.value = true
}

const handleEdit = (row) => {
  if (row.publishStatus !== 0) {
    ElMessage.warning('仅草稿状态可编辑')
    return
  }
  currentNotice.value = { ...row }
  dialogVisible.value = true
}

const handlePublish = async (row) => {
  if (row.publishStatus !== 0) {
    ElMessage.warning('仅草稿可发布')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要发布公告"${row.title}"吗？`,
      '发布确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await publishNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      loadData()
    } else {
      ElMessage.error(res.msg || '发布失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布公告失败:', error)
      ElMessage.error('发布失败')
    }
  }
}

const handleCancel = async (row) => {
  if (row.publishStatus !== 1) {
    ElMessage.warning('仅已发布公告可撤销')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要撤销公告"${row.title}"吗？`,
      '撤销确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await cancelNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('撤销成功')
      loadData()
    } else {
      ElMessage.error(res.msg || '撤销失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('撤销公告失败:', error)
      ElMessage.error('撤销失败')
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除公告"${row.title}"吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await deleteNotice(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除公告失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleDropdownCommand = (command, row) => {
  if (command === 'publish') {
    handlePublish(row)
  } else if (command === 'cancel') {
    handleCancel(row)
  } else if (command === 'delete') {
    handleDelete(row)
  }
}

const handleViewDetail = async (row) => {
  try {
    const res = await getNoticeDetail(row.id)
    if (res.code === 200) {
      detailData.value = res.data
      detailVisible.value = true
    } else {
      ElMessage.error(res.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取公告详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleDialogSuccess = () => {
  dialogVisible.value = false
  loadData()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadData()
}

const parseAttachments = (attachmentStr) => {
  if (!attachmentStr) return []
  return attachmentStr.split(',').map(item => {
    const trimmed = item.trim()
    if (!trimmed) return null
    const pipeIdx = trimmed.indexOf('|')
    if (pipeIdx >= 0) {
      return { name: trimmed.substring(0, pipeIdx), url: trimmed.substring(pipeIdx + 1) }
    }
    const fileName = trimmed.split('/').pop() || trimmed
    return { name: fileName, url: trimmed }
  }).filter(Boolean)
}

const handleDownloadAttachment = async (fileUrl, fileName) => {
  try {
    const blob = await downloadNoticeFile(fileUrl, fileName, detailData.value?.id)
    if (!(blob instanceof Blob)) {
      throw new Error('返回数据不是 Blob 类型')
    }
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName || 'download'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('附件下载失败:', error)
    ElMessage.error('附件下载失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.notice-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
}

.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-container {
  padding: 10px;
}

.detail-content {
  margin-top: 20px;
}

.content-label {
  font-weight: bold;
  font-size: 14px;
  color: #303133;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.content-body {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  min-height: 150px;
  line-height: 1.8;
  font-size: 14px;
  color: #303133;
  word-break: break-word;
}

.content-body :deep(img) {
  max-width: 100%;
  height: auto;
}

.content-body :deep(p) {
  margin: 8px 0;
}

.content-body :deep(h1),
.content-body :deep(h2),
.content-body :deep(h3),
.content-body :deep(h4) {
  margin: 12px 0 8px;
}

.no-attachment {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #909399;
  font-size: 14px;
  text-align: center;
}

.attachment-list {
  padding: 10px 0;
}

.attachment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
}

.attachment-item:last-child {
  margin-bottom: 0;
}

.attachment-name {
  color: #303133;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 12px;
}
</style>