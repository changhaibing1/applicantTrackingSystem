<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>消息列表</span>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="消息类型">
          <el-select v-model="searchForm.msgType" placeholder="全部" clearable style="width: 140px">
            <el-option label="全部" value="" />
            <el-option label="通知公告" :value="1" />
            <el-option label="预警消息" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="searchForm.keyword" placeholder="搜索标题" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="searchForm.startTime" type="date" placeholder="开始时间" value-format="YYYY-MM-DD" />
        </el-form-item>
        <template v-if="!searchCollapsed">
          <el-form-item label="结束时间">
            <el-date-picker v-model="searchForm.endTime" type="date" placeholder="结束时间" value-format="YYYY-MM-DD" />
          </el-form-item>
        </template>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" link @click="toggleSearch">{{ searchCollapsed ? '展开' : '收起' }}</el-button>
          <el-button type="success" @click="handleMarkAllRead">全部已读</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border v-loading="loading">
        <el-table-column label="消息类型" width="110">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'primary' : 'warning'">
              {{ scope.row.typeName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" show-overflow-tooltip>
          <template #default="scope">
            <div :class="['title-cell', { 'unread': scope.row.readTag === 0 }]">
              <span v-if="scope.row.readTag === 0" class="unread-dot"></span>
              {{ scope.row.title }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="readTag" label="状态" width="90">
          <template #default="scope">
            <el-tag :type="scope.row.readTag === 0 ? 'danger' : 'success'">
              {{ scope.row.readTag === 0 ? '未读' : '已读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        background
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="showNoticeDetail" title="通知公告详情" width="700px">
      <div class="notice-detail">
        <div class="detail-item">
          <span class="detail-label">标题：</span>
          <span>{{ noticeDetailData.title }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">状态：</span>
          <el-tag :type="noticeDetailData.readTag === 0 ? 'danger' : 'success'">
            {{ noticeDetailData.readTag === 0 ? '未读' : '已读' }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="detail-label">发布时间：</span>
          <span>{{ noticeDetailData.createTime }}</span>
        </div>
        <div class="detail-item" v-if="noticeDetailData.receiverNames && noticeDetailData.receiverNames.length > 0">
          <span class="detail-label">接收范围：</span>
          <div class="receiver-names">
            <el-tag v-for="name in noticeDetailData.receiverNames" :key="name" style="margin-right: 6px; margin-bottom: 4px;">
              {{ name }}
            </el-tag>
          </div>
        </div>
        <div class="detail-item" v-else>
          <span class="detail-label">接收范围：</span>
          <span>全体用户</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">内容：</span>
        </div>
        <div class="notice-content" v-html="noticeDetailData.content"></div>
        <div class="detail-item attachment-section" v-if="noticeDetailData">
          <span class="detail-label">附件：</span>
          <div v-if="parseAttachments(noticeDetailData.notice_attachment).length === 0" class="no-attachment">无附件</div>
          <div v-else class="attachment-list">
            <div v-for="(item, index) in parseAttachments(noticeDetailData.notice_attachment)" :key="index" class="attachment-item">
              <span class="attachment-name">{{ item.name }}</span>
              <el-button type="primary" link size="small" @click="handleDownloadAttachment(item.url, item.name)">下载</el-button>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showNoticeDetail = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showWarnDetail" title="预警消息详情" width="500px">
      <div class="detail-content">
        <div class="detail-item">
          <span class="detail-label">标题：</span>
          <span>{{ warnDetailData.title }}</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">状态：</span>
          <el-tag :type="warnDetailData.readTag === 0 ? 'danger' : 'success'">
            {{ warnDetailData.readTag === 0 ? '未读' : '已读' }}
          </el-tag>
        </div>
        <div class="detail-item">
          <span class="detail-label">内容：</span>
        </div>
        <div class="detail-content-text">{{ warnDetailData.content }}</div>
        <div class="detail-item">
          <span class="detail-label">发布时间：</span>
          <span>{{ warnDetailData.createTime }}</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="showWarnDetail = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAggregateMsgList, markAggregateRead, markAllRead } from '@/api/warn'
import { downloadNoticeFile } from '@/api/notice'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const showNoticeDetail = ref(false)
const showWarnDetail = ref(false)
const searchCollapsed = ref(true)

const toggleSearch = () => {
  searchCollapsed.value = !searchCollapsed.value
}

const searchForm = reactive({ msgType: '', keyword: '', startTime: '', endTime: '' })

const noticeDetailData = reactive({})
const warnDetailData = reactive({})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const loadData = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (searchForm.msgType !== '' && searchForm.msgType !== null) {
      params.msgType = searchForm.msgType
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    if (searchForm.startTime) {
      params.startTime = searchForm.startTime
    }
    if (searchForm.endTime) {
      params.endTime = searchForm.endTime
    }
    const res = await getAggregateMsgList(params)
    if (res.code === 200) {
      tableData.value = res.data?.records || res.data || []
      pagination.total = res.total || 0
    } else {
      ElMessage.error(res.msg || '加载消息列表失败')
    }
  } catch (error) {
    console.error('加载消息列表失败:', error)
    ElMessage.error('加载消息列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.msgType = ''
  searchForm.keyword = ''
  searchForm.startTime = ''
  searchForm.endTime = ''
  searchCollapsed.value = true
  handleSearch()
}

const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm(
      '确定将当前列表所有消息标记为已读？',
      '全部已读确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const params = {}
    if (searchForm.msgType !== '' && searchForm.msgType !== null) {
      params.msgType = searchForm.msgType
    }
    if (searchForm.keyword) {
      params.keyword = searchForm.keyword
    }
    if (searchForm.startTime) {
      params.startTime = searchForm.startTime
    }
    if (searchForm.endTime) {
      params.endTime = searchForm.endTime
    }
    const res = await markAllRead(params)
    if (res.code === 200) {
      ElMessage.success(res.msg || '已标记为已读')
      loadData()
      userStore.refreshUnreadCount()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('全部已读失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadData()
}

const handleDetail = async (row) => {
  if (row.readTag === 0) {
    try {
      await markAggregateRead(row.type, row.id)
      row.readTag = 1
      userStore.refreshUnreadCount()
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }

  if (row.type === 1) {
    Object.assign(noticeDetailData, row)
    showNoticeDetail.value = true
  } else if (row.type === 2) {
    Object.assign(warnDetailData, row)
    showWarnDetail.value = true
  }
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
    const blob = await downloadNoticeFile(fileUrl, fileName, noticeDetailData.id)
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
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
.title-cell { display: flex; align-items: center; gap: 8px; }
.unread { font-weight: 500; }
.unread-dot { width: 8px; height: 8px; background-color: #F56C6C; border-radius: 50%; }
.detail-content { padding: 10px; }
.detail-item { margin-bottom: 12px; display: flex; align-items: center; gap: 8px; }
.detail-label { font-weight: 500; color: #606266; }
.detail-content-text { padding: 16px; background-color: #f5f7fa; border-radius: 4px; color: #606266; }
.notice-detail { padding: 10px; }
.notice-content {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #303133;
  line-height: 1.8;
  max-height: 400px;
  overflow-y: auto;
}

.attachment-section {
  flex-direction: column;
  align-items: flex-start;
}

.attachment-section .detail-label {
  margin-bottom: 8px;
}

.no-attachment {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #909399;
  font-size: 14px;
  text-align: center;
  width: 100%;
}

.attachment-list {
  width: 100%;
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