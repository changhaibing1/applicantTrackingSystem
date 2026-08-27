<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>合同列表</span>
          <div class="header-right">
            <el-button type="primary" @click="handleAdd">新增合同</el-button>
            <el-button v-if="isAdmin" @click="handleImport">批量导入</el-button>
          </div>
        </div>
      </template>
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="合同编号">
          <el-input v-model="searchForm.contractNo" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="合同名称">
          <el-input v-model="searchForm.contractName" placeholder="请输入合同名称" />
        </el-form-item>
        <el-form-item label="资源池类别">
          <el-select v-model="searchForm.resourcePoolCategory" placeholder="请选择资源池类别">
            <el-option v-for="item in poolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolName" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border>
        <el-table-column prop="contractId" label="ID" width="60" />
        <el-table-column prop="contractNo" label="合同编号" />
        <el-table-column prop="contractName" label="合同名称" />
        <el-table-column prop="resourcePoolCategory" label="资源池类别" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button class="btn-detail" size="small" @click="handleDetail(scope.row)">详情</el-button>
            <template v-if="isAdmin">
              <el-dropdown trigger="click" @command="(cmd) => handleDropdownCommand(cmd, scope.row)">
                <el-button size="small">
                  更多
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="edit">编辑</el-dropdown-item>
                    <el-dropdown-item command="delete" style="color: #f56c6c;">删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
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

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑合同' : '新增合同'" width="500px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item label="合同编号" prop="contractNo">
          <el-input v-model="formData.contractNo" placeholder="请输入合同编号" />
        </el-form-item>
        <el-form-item label="合同名称" prop="contractName">
          <el-input v-model="formData.contractName" placeholder="请输入合同名称" />
        </el-form-item>
        <el-form-item label="资源池类别" prop="resourcePoolCategory">
          <el-select v-model="formData.resourcePoolCategory" placeholder="请选择资源池类别" style="width: 100%">
            <el-option v-for="item in poolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolName" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isAdmin" label="供应商" prop="supplierId">
          <el-select v-model="formData.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option v-for="supplier in supplierList" :key="supplier.supplierId" :label="supplier.supplierName" :value="supplier.supplierId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="合同详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="合同编号">{{ detailData.contractNo }}</el-descriptions-item>
        <el-descriptions-item label="合同名称">{{ detailData.contractName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="资源池类别">{{ detailData.resourcePoolCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, ArrowDown } from '@element-plus/icons-vue'
import { getContractList, addContract, updateContract, deleteContract, batchImportContracts, downloadContractTemplate } from '@/api/contract'
import { getSupplierList } from '@/api/supplier'
import { getResourcePoolList } from '@/api/pool'

const loading = ref(false)
const importLoading = ref(false)
const showDialog = ref(false)
const showDetailDialog = ref(false)
const showImportDialog = ref(false)
const formRef = ref(null)
const isAdmin = ref(false)
const isEdit = ref(false)
const supplierList = ref([])
const poolOptions = ref([])
const currentContractId = ref(null)
const importFile = ref(null)
const importResult = ref(null)

const searchForm = reactive({
  contractNo: '',
  contractName: '',
  resourcePoolCategory: ''
})

const formData = reactive({
  contractNo: '',
  contractName: '',
  resourcePoolCategory: '',
  supplierId: null
})

const detailData = reactive({})

const tableData = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const rules = {
  contractNo: [{ required: true, message: '请输入合同编号', trigger: 'blur' }],
  contractName: [{ required: true, message: '请输入合同名称', trigger: 'blur' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }]
}

const checkAdmin = () => {
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    try {
      const user = JSON.parse(userInfo)
      isAdmin.value = user.roleCode === 'SUPER_ADMIN' || user.roleCode === 'ADMIN'
    } catch (e) {
      isAdmin.value = false
    }
  }
}

const loadSupplierList = async () => {
  if (!isAdmin.value) return
  try {
    const res = await getSupplierList({ pageNum: 1, pageSize: 100 })
    supplierList.value = res.data?.records || res.data || []
  } catch (error) {
    console.error('加载供应商列表失败:', error)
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
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (searchForm.contractNo && searchForm.contractNo.trim()) {
      params.contractNo = searchForm.contractNo.trim()
    }
    if (searchForm.contractName && searchForm.contractName.trim()) {
      params.contractName = searchForm.contractName.trim()
    }
    if (searchForm.resourcePoolCategory && searchForm.resourcePoolCategory.trim()) {
      params.resourcePoolCategory = searchForm.resourcePoolCategory.trim()
    }
    const res = await getContractList(params)
    tableData.value = res.data?.data || res.data || []
    pagination.total = res.data?.total || res.total || tableData.value.length
  } catch (error) {
    console.error('加载合同列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.contractNo = ''
  searchForm.contractName = ''
  searchForm.resourcePoolCategory = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  currentContractId.value = null
  formData.contractNo = ''
  formData.contractName = ''
  formData.resourcePoolCategory = ''
  formData.supplierId = null
  loadSupplierList()
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentContractId.value = row.contractId
  formData.contractNo = row.contractNo
  formData.contractName = row.contractName || ''
  formData.resourcePoolCategory = row.resourcePoolCategory || ''
  formData.supplierId = row.supplierId
  loadSupplierList()
  showDialog.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const submitData = { ...formData }
    if (isEdit.value && currentContractId.value) {
      submitData.contractId = currentContractId.value
      await updateContract(submitData)
      ElMessage.success('修改成功')
    } else {
      await addContract(submitData)
      ElMessage.success('新增成功')
    }
    showDialog.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  detailData.contractId = row.contractId
  detailData.contractNo = row.contractNo
  detailData.contractName = row.contractName
  detailData.resourcePoolCategory = row.resourcePoolCategory
  detailData.supplierName = row.supplierName
  detailData.createTime = row.createTime
  showDetailDialog.value = true
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadData()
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

const handleImport = () => {
  importFile.value = null
  importResult.value = null
  showImportDialog.value = true
}

const handleFileChange = (file) => {
  importFile.value = file.raw
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadContractTemplate()
    const blobData = res.data || res
    const blob = new Blob([blobData], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '合同导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('下载模板失败:', error)
    console.error('错误详情:', error.response || error.message)
    const errorMsg = error.response?.data?.msg || error.message || '下载模板失败'
    ElMessage.error(errorMsg)
  }
}

const handleConfirmImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请选择要导入的文件')
    return
  }
  
  const fileName = importFile.value.name
  if (!fileName.endsWith('.xlsx') && !fileName.endsWith('.xls')) {
    ElMessage.warning('仅支持Excel文件导入')
    return
  }
  
  importLoading.value = true
  const formData = new FormData()
  formData.append('file', importFile.value)
  
  try {
    const res = await batchImportContracts(formData)
    importResult.value = res.data || res
    ElMessage.success('导入完成')
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

const copyFailInfo = () => {
  if (!importResult.value || !importResult.value.failDetails || importResult.value.failDetails.length === 0) {
    return
  }
  
  const text = importResult.value.failDetails.map(item => `第${item.rowNum}行：${item.reason}`).join('\n')
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('复制成功')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const handleCloseImport = () => {
  showImportDialog.value = false
  importFile.value = null
  importResult.value = null
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该条合同数据？删除后数据无法恢复', '提示', {
    confirmButtonText: '确认删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteContract(row.contractId)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    ElMessage.info('已取消删除')
  })
}

const handleDropdownCommand = (command, row) => {
  if (command === 'edit') {
    handleEdit(row)
  } else if (command === 'delete') {
    handleDelete(row)
  }
}

onMounted(() => {
  checkAdmin()
  loadPoolOptions()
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

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.btn-detail {
  --el-button-border-radius: 4px;
  --el-button-bg-color: #f5f5f5;
  --el-button-text-color: #666666;
  --el-button-border-color: #d9d9d9;
  --el-button-hover-bg-color: #e8e8e8;
  --el-button-hover-text-color: #4d4d4d;
  --el-button-hover-border-color: #bfbfbf;
  margin-right: 8px;
  padding: 4px 12px;
  font-size: 12px;
}

.btn-edit {
  --el-button-border-radius: 4px;
  --el-button-bg-color: #e6f7ff;
  --el-button-text-color: #1890ff;
  --el-button-border-color: #91d5ff;
  --el-button-hover-bg-color: #bae7ff;
  --el-button-hover-text-color: #096dd9;
  --el-button-hover-border-color: #59bfff;
  margin-right: 8px;
  padding: 4px 12px;
  font-size: 12px;
}

.btn-delete {
  --el-button-border-radius: 4px;
  --el-button-bg-color: #fff1f0;
  --el-button-text-color: #ff4d4f;
  --el-button-border-color: #ffccc7;
  --el-button-hover-bg-color: #ffccc7;
  --el-button-hover-text-color: #ff1a1a;
  --el-button-hover-border-color: #ffa39e;
  padding: 4px 12px;
  font-size: 12px;
}
</style>