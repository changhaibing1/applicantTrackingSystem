<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>岗位管理</span>
          <div class="header-right">
            <el-button type="primary" @click="handleAdd">新增岗位</el-button>
            <el-button @click="handleImport">批量导入</el-button>
          </div>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="岗位编码">
          <el-input v-model="searchForm.jobCode" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item label="资源池">
          <el-select v-model="searchForm.poolId" placeholder="请选择资源池">
            <el-option v-for="item in poolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolId" />
          </el-select>
        </el-form-item>
        <el-form-item label="信创标识">
          <el-select v-model="searchForm.isXinchuang" placeholder="请选择">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="jobCode" label="岗位编码" />
        <el-table-column prop="poolName" label="资源池">
          <template #default="scope">
            <el-tag type="info">{{ getPoolLabel(scope.row.poolId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isXinchuang" label="信创标识">
          <template #default="scope">
            <el-tag :type="scope.row.isXinchuang === 1 ? 'success' : 'info'">
              {{ scope.row.isXinchuang === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishDate" label="发布日期" />
        
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-dropdown trigger="click" @command="(cmd) => handleDropdownCommand(cmd, scope.row)">
              <el-button size="small">
                更多
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="delete" style="color: #f56c6c;">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑岗位' : '新增岗位'" width="600px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item label="岗位编码" prop="jobCode">
          <el-input v-model="formData.jobCode" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item label="资源池" prop="poolId">
          <el-select v-model="formData.poolId" placeholder="请选择资源池">
            <el-option v-for="item in poolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolId" />
          </el-select>
        </el-form-item>
        <el-form-item label="信创标识" prop="isXinchuang">
          <el-select v-model="formData.isXinchuang">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布日期" prop="publishDate">
          <el-date-picker v-model="formData.publishDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="供应商" prop="supplierName">
          <el-input v-model="formData.supplierName" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showImportDialog" title="批量导入" width="700px">
      <div v-if="!importResult">
        <div class="import-area">
          <el-upload
            class="upload-demo"
            drag
            :auto-upload="false"
            :on-change="handleFileChange"
            accept=".xlsx,.xls"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          </el-upload>
          <el-button style="margin-top: 16px;" @click="handleDownloadTemplate">下载模板</el-button>
        </div>
      </div>
      <div v-else>
        <el-descriptions :column="2" border style="margin-bottom: 20px;">
          <el-descriptions-item label="成功条数">
            <span style="color: green; font-weight: bold;">{{ importResult.successCount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="失败条数">
            <span style="color: red; font-weight: bold;">{{ importResult.failCount }}</span>
          </el-descriptions-item>
        </el-descriptions>
        <div v-if="importResult.failDetails && importResult.failDetails.length > 0">
          <p style="margin-bottom: 10px; font-weight: bold;">失败明细：</p>
          <el-table :data="importResult.failDetails" border size="small" style="max-height: 300px; overflow-y: auto;">
            <el-table-column prop="rowNum" label="行号" width="80" />
            <el-table-column prop="reason" label="失败原因" />
          </el-table>
          <el-button style="margin-top: 10px;" @click="copyFailInfo">复制失败信息</el-button>
        </div>
      </div>
      <template #footer>
        <template v-if="!importResult">
          <el-button @click="showImportDialog = false">取消</el-button>
          <el-button type="primary" :loading="importLoading" @click="handleConfirmImport">确认导入</el-button>
        </template>
        <template v-else>
          <el-button @click="handleCloseImport">关闭</el-button>
        </template>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, ArrowDown } from '@element-plus/icons-vue'
import { getJobList, createJob, updateJob, deleteJob, batchImportJobs, downloadJobTemplate } from '@/api/job'
import { getResourcePoolList } from '@/api/pool'

const loading = ref(false)
const importLoading = ref(false)
const showDialog = ref(false)
const showImportDialog = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const selectedIds = ref([])
const importFile = ref(null)
const currentJobId = ref(null)
const importResult = ref(null)

const searchForm = reactive({ jobCode: '', poolId: null, isXinchuang: null })

const formData = reactive({ jobCode: '', poolId: '', isXinchuang: 0, publishDate: '', supplierName: '', remark: '' })

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const poolOptions = ref([])

const rules = {
  jobCode: [{ required: true, message: '请输入岗位编码', trigger: 'blur' }],
  poolId: [{ required: true, message: '请选择资源池', trigger: 'change' }],
  publishDate: [{ required: true, message: '请选择发布日期', trigger: 'change' }]
}

const getPoolLabel = (poolId) => {
  const pool = poolOptions.value.find(item => item.poolId === poolId)
  return pool ? pool.poolName : '未知'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  try {
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  } catch (e) {
    return dateStr
  }
}

const loadPoolOptions = async () => {
  try {
    const res = await getResourcePoolList()
    poolOptions.value = res.data || []
  } catch (error) {
    console.error('加载资源池列表失败:', error)
  }
}

const loadData = async () => {
  try {
    const params = { ...searchForm, ...pagination }
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === null || params[key] === undefined) {
        delete params[key]
      }
    })
    const res = await getJobList(params)
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.jobCode = ''
  searchForm.poolId = null
  searchForm.isXinchuang = null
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

const handleSelectionChange = (val) => {
  selectedIds.value = val.map(item => item.jobId)
}

const handleAdd = () => {
  isEdit.value = false
  formData.jobCode = ''
  formData.poolId = ''
  formData.isXinchuang = 0
  formData.publishDate = ''
  formData.supplierName = ''
  formData.remark = ''
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentJobId.value = row.jobId
  formData.jobCode = row.jobCode
  formData.poolId = row.poolId
  formData.isXinchuang = row.isXinchuang
  formData.publishDate = row.publishDate
  formData.supplierName = row.supplierName || ''
  formData.remark = row.remark || ''
  showDialog.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    if (isEdit.value) {
      await updateJob(currentJobId.value, formData)
    } else {
      await createJob(formData)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    showDialog.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  ElMessage.info(`岗位详情：${row.jobCode}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该岗位吗？', '提示', { type: 'warning' })
    await deleteJob(row.jobId)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

const handleDropdownCommand = (command, row) => {
  if (command === 'delete') {
    handleDelete(row)
  }
}

const handleImport = () => {
  showImportDialog.value = true
  importResult.value = null
}

const handleFileChange = (file) => {
  importFile.value = file.raw
}

const handleDownloadTemplate = async () => {
  try {
    const response = await downloadJobTemplate()
    const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '岗位导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('模板下载成功')
  } catch (error) {
    ElMessage.error('下载模板失败')
  }
}

const handleConfirmImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  try {
    importLoading.value = true
    const formData = new FormData()
    formData.append('file', importFile.value)
    const res = await batchImportJobs(formData)
    importResult.value = res.data || {}
    if (importResult.value.successCount > 0) {
      ElMessage.success(`导入成功，成功${importResult.value.successCount}条`)
    }
  } catch (error) {
    console.error('导入失败:', error)
    importResult.value = { successCount: 0, failCount: 0, failDetails: [{ rowNum: '-', reason: error.message || '导入失败' }] }
  } finally {
    importLoading.value = false
  }
}

const handleCloseImport = () => {
  showImportDialog.value = false
  importResult.value = null
  importFile.value = null
  loadData()
}

const copyFailInfo = () => {
  if (!importResult.value?.failDetails?.length) return
  const text = importResult.value.failDetails.map(item => `第${item.rowNum}行：${item.reason}`).join('\n')
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('复制成功')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

watch(() => searchForm.poolId, (val) => {
  if (val !== null && val !== '' && typeof val === 'string') {
    searchForm.poolId = parseInt(val) || null
  }
})

watch(() => searchForm.isXinchuang, (val) => {
  if (val !== null && val !== '' && typeof val === 'string') {
    searchForm.isXinchuang = parseInt(val) || null
  }
})

const init = async () => {
  await loadPoolOptions()
  await loadData()
}

init()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
.import-area { padding: 20px; }
</style>