<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>招聘数据管理</span>
          <div class="header-right">
            <el-button type="primary" @click="handleAdd">新增数据</el-button>
            <el-button @click="handleBatchCorrect" :disabled="selectedIds.length === 0">批量修正</el-button>
            <el-button @click="showTemplatePreview = true">模板预览</el-button>
            <el-button @click="handleDownloadTemplate">下载模板</el-button>
            <el-button @click="handleExportDetail">明细导出</el-button>
            <el-button @click="handleExportSummary">汇总导出</el-button>
            <el-button @click="handlePrintPage">打印页面</el-button>
            <el-upload
              class="upload-btn"
              :show-file-list="false"
              :auto-upload="false"
              :before-upload="beforeUpload"
              @change="handleUploadChange"
              accept=".xlsx,.xls"
              action="#"
            >
              <el-button type="success">导入数据</el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="供应商">
          <el-input 
            v-model="searchForm.supplierName" 
            placeholder="请输入供应商名称" 
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="合同编号">
          <el-input 
            v-model="searchForm.contractNo" 
            placeholder="请输入合同编号" 
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="岗位编码">
          <el-input 
            v-model="searchForm.jobCode" 
            placeholder="请输入岗位编码" 
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <template v-if="!searchCollapsed">
          <el-form-item label="资源池类型">
            <el-input 
              v-model="searchForm.resourcePoolCategory" 
              placeholder="请输入资源池类型" 
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>
        </template>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" link @click="toggleSearch">{{ searchCollapsed ? '展开' : '收起' }}</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="contractNo" label="合同编号" />
        <el-table-column prop="jobCode" label="岗位编码" />
        <el-table-column prop="resourcePoolCategory" label="资源池类型" />
        <el-table-column prop="sendCvNum" label="简历投递量" />
        <el-table-column prop="planPassNum" label="企划初筛通过" />
        <el-table-column prop="deptPassNum" label="用人复筛通过" />
        <el-table-column prop="interviewDay" label="平均耗时(天)" />
        <el-table-column prop="interviewPassNum" label="面试通过人数" />
        <el-table-column prop="entryNum" label="实际入场人数" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">修改</el-button>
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

    <el-dialog v-model="showDialog" :title="isEdit ? '修改招聘数据' : '新增招聘数据'" width="600px">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="formData.supplierId" placeholder="请选择供应商">
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="合同编号" prop="contractNo">
          <el-select v-model="formData.contractNo" placeholder="请选择合同编号" filterable>
            <el-option v-for="item in contractOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="岗位编码" prop="jobCode">
          <el-select v-model="formData.jobCode" placeholder="请选择岗位编码" filterable>
            <el-option v-for="item in jobOptions" :key="item.jobId" :label="item.jobCode" :value="item.jobCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源池类型">
          <el-select v-model="formData.resourcePoolCategory" placeholder="请选择资源池类型">
            <el-option v-for="item in resourcePoolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolName" />
          </el-select>
        </el-form-item>
        <el-form-item label="简历投递量" prop="sendCvNum">
          <el-input-number v-model="formData.sendCvNum" :min="0" />
        </el-form-item>
        <el-form-item label="企划初筛通过" prop="planPassNum">
          <el-input-number v-model="formData.planPassNum" :min="0" />
        </el-form-item>
        <el-form-item label="用人复筛通过" prop="deptPassNum">
          <el-input-number v-model="formData.deptPassNum" :min="0" />
        </el-form-item>
        <el-form-item label="平均耗时(天)" prop="interviewDay">
          <el-input-number v-model="formData.interviewDay" :min="0" />
        </el-form-item>
        <el-form-item label="面试通过人数" prop="interviewPassNum">
          <el-input-number v-model="formData.interviewPassNum" :min="0" />
        </el-form-item>
        <el-form-item label="实际入场人数" prop="entryNum">
          <el-input-number v-model="formData.entryNum" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmitForm">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="数据详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="合同编号">{{ detailData.contractNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位编码">{{ detailData.jobCode }}</el-descriptions-item>
        <el-descriptions-item label="资源池类型">{{ detailData.resourcePoolCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="简历投递量" :span="2">{{ detailData.sendCvNum }}</el-descriptions-item>
        <el-descriptions-item label="企划初筛通过" :span="2">{{ detailData.planPassNum }}</el-descriptions-item>
        <el-descriptions-item label="用人复筛通过" :span="2">{{ detailData.deptPassNum }}</el-descriptions-item>
        <el-descriptions-item label="平均耗时(天)" :span="2">{{ detailData.interviewDay }}</el-descriptions-item>
        <el-descriptions-item label="面试通过人数" :span="2">{{ detailData.interviewPassNum }}</el-descriptions-item>
        <el-descriptions-item label="实际入场人数" :span="2">{{ detailData.entryNum }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ formatDateTime(detailData.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="showBatchCorrectDialog" title="批量修正" width="500px">
      <el-form ref="batchFormRef" :model="batchForm" label-width="100px">
        <el-form-item label="修正字段">
          <el-select v-model="batchForm.field" placeholder="请选择字段">
            <el-option label="合同编号" value="contractNo" />
            <el-option label="资源池类型" value="resourcePoolCategory" />
            <el-option label="简历投递量" value="sendCvNum" />
            <el-option label="企划初筛通过" value="planPassNum" />
            <el-option label="用人复筛通过" value="deptPassNum" />
            <el-option label="平均耗时(天)" value="interviewDay" />
            <el-option label="面试通过人数" value="interviewPassNum" />
            <el-option label="实际入场人数" value="entryNum" />
          </el-select>
        </el-form-item>
        <el-form-item label="修正值">
          <el-select v-if="batchForm.field === 'contractNo'" v-model="batchForm.value" placeholder="请选择合同编号">
            <el-option v-for="item in contractOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-else-if="batchForm.field === 'resourcePoolCategory'" v-model="batchForm.value" placeholder="请选择资源池类型">
            <el-option v-for="item in resourcePoolOptions" :key="item.poolId" :label="item.poolName" :value="item.poolName" />
          </el-select>
          <el-input-number v-else v-model="batchForm.value" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBatchCorrectDialog = false">取消</el-button>
        <el-button type="primary" :loading="batchLoading" @click="handleConfirmBatchCorrect">确认修正</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showImportResultDialog" :title="importResult.success ? '导入成功' : '导入失败'" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="成功条数">
          <span style="color: green; font-weight: bold;">{{ importResult.successCount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="失败条数">
          <span style="color: red; font-weight: bold;">{{ importResult.failureCount }}</span>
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
    </el-dialog>

    <el-progress v-if="importProgress > 0 && importProgress < 100" :percentage="importProgress" />

    <el-dialog v-model="showTemplatePreview" title="下载模板预览" width="900px">
      <div class="template-preview-container">
        <table class="template-preview-table">
          <thead>
            <tr>
              <th class="col-header-grey">供应商</th>
              <th class="col-header-grey">合同编号</th>
              <th class="col-header-grey">岗位编码</th>
              <th class="col-header-grey">资源池类型</th>
              <th class="col-header-grey">简历投递量</th>
              <th class="col-header-grey">企划初筛通过</th>
              <th class="col-header-grey">用人复筛通过</th>
              <th class="col-header-grey">平均耗时(天)</th>
              <th class="col-header-grey">面试通过人数</th>
              <th class="col-header-grey">实际入场人数</th>
              <th class="col-header-grey">说明</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>深圳市法本信息技术股份有限公司</td>
              <td>CBIT-2024-1-ZC-JC-01086</td>
              <td>TEST-2026002</td>
              <td></td>
              <td>10</td>
              <td>8</td>
              <td>5</td>
              <td>3</td>
              <td>3</td>
              <td>2</td>
              <td>示例数据，请删除此行后填写真实数据</td>
            </tr>
            <tr>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
            </tr>
            <tr>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
              <td></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="template-note">
        <p><strong>填写说明：</strong></p>
        <ul>
          <li>供应商、合同编号、岗位编码、简历投递量为必填项</li>
          <li>各类数量、耗时必须填写非负整数</li>
          <li>简历投递量 >= 企划初筛通过 >= 用人复筛通过 >= 面试通过人数 >= 实际入场人数</li>
          <li>供应商名称需与供应商管理中的名称一致</li>
          <li>合同编号需与合同管理中的编号一致</li>
          <li>岗位编码需与岗位管理中的编码一致</li>
          <li>请删除示例数据行后填写真实数据</li>
        </ul>
      </div>
      <template #footer>
        <el-button @click="showTemplatePreview = false">关闭</el-button>
        <el-button type="primary" @click="handleDownloadTemplate">下载模板</el-button>
      </template>
    </el-dialog>

    <div ref="printContent" class="print-content">
      <h2>招聘数据管理报表</h2>
      <div class="print-info">打印时间: {{ new Date().toLocaleString() }}</div>
      <table border="1">
        <thead>
          <tr>
            <th>供应商</th>
            <th>合同编号</th>
            <th>岗位编码</th>
            <th>资源池类型</th>
            <th>简历投递量</th>
            <th>企划初筛通过</th>
            <th>用人复筛通过</th>
            <th>平均耗时(天)</th>
            <th>面试通过人数</th>
            <th>实际入场人数</th>
            <th>创建时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in tableData" :key="item.dataId">
            <td>{{ item.supplierName }}</td>
            <td>{{ item.contractNo || '-' }}</td>
            <td>{{ item.jobCode }}</td>
            <td>{{ item.resourcePoolCategory || '-' }}</td>
            <td>{{ item.sendCvNum }}</td>
            <td>{{ item.planPassNum }}</td>
            <td>{{ item.deptPassNum }}</td>
            <td>{{ item.interviewDay }}</td>
            <td>{{ item.interviewPassNum }}</td>
            <td>{{ item.entryNum }}</td>
            <td>{{ item.createTime }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getAdminRecruitList, getRecruitList, createRecruit, adminUpdateRecruit, adminDeleteRecruit, batchCorrect, getResourcePoolList, submit as submitRecruitData, saveDraft } from '@/api/recruit'
import { batchImport, downloadErrorLog, exportDetailReport, exportSummaryReport, downloadImportTemplate } from '@/api/excel'
import { getJobList } from '@/api/job'
import { getSupplierList, getSupplierSelfInfo } from '@/api/supplier'
import { getContractList } from '@/api/contract'
import { formatDateTime } from '@/utils/dateFormat'

const userStore = useUserStore()

const loading = ref(false)
const batchLoading = ref(false)
const showDialog = ref(false)
const showDetailDialog = ref(false)
const showBatchCorrectDialog = ref(false)
const showImportResultDialog = ref(false)
const showTemplatePreview = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const batchFormRef = ref(null)
const selectedIds = ref([])
const importProgress = ref(0)
const printContent = ref(null)

const importResult = reactive({
  success: false,
  total: 0,
  successCount: 0,
  failureCount: 0,
  failDetails: []
})

const searchForm = reactive({ supplierName: '', jobCode: '', contractNo: '', resourcePoolCategory: '' })
const searchCollapsed = ref(true)

const toggleSearch = () => {
  searchCollapsed.value = !searchCollapsed.value
}

const formData = reactive({ 
  supplierId: '', 
  contractNo: '',
  jobCode: '', 
  resourcePoolCategory: '',
  sendCvNum: 0, 
  planPassNum: 0, 
  deptPassNum: 0, 
  interviewDay: 0, 
  interviewPassNum: 0, 
  entryNum: 0,
  remark: '' 
})

const batchForm = reactive({ field: '', value: 0 })

const detailData = reactive({})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const supplierOptions = ref([])

const jobOptions = ref([])

const contractOptions = ref([])

const resourcePoolOptions = ref([])

const rules = {
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  jobCode: [{ required: true, message: '请选择岗位编码', trigger: 'change' }],
  sendCvNum: [{ required: true, message: '请输入简历投递量', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const isAdmin = ['SUPER_ADMIN', 'ADMIN'].includes(userStore.userInfo.roleCode)
    const res = isAdmin 
      ? await getAdminRecruitList({ page: pagination.pageNum, size: pagination.pageSize, ...searchForm })
      : await getRecruitList({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm })
    
    const data = res.data || {}
    tableData.value = Array.isArray(data) ? data : (data.records || data.data || [])
    pagination.total = data.total || res.total || 0
  } catch (error) {
    console.error('加载招聘数据失败:', error)
  }
}

const loadSupplierOptions = async () => {
  try {
    const isSupplier = userStore.userInfo.roleCode === 'SUPPLIER'
    if (isSupplier && userStore.userInfo.supplierId) {
      try {
        const res = await getSupplierSelfInfo()
        if (res.code === 200 && res.data) {
          supplierOptions.value = [{
            value: res.data.supplierId,
            label: res.data.supplierName
          }]
          return
        }
      } catch (e) {
        console.warn('获取供应商自身信息失败，使用默认值', e.message)
      }
      supplierOptions.value = [{
        value: userStore.userInfo.supplierId,
        label: userStore.userInfo.realName || userStore.userInfo.username
      }]
      return
    }
    const res = await getSupplierList({ pageNum: 1, pageSize: 100 })
    const data = Array.isArray(res.data) ? res.data : (res.data?.records || res.data || [])
    supplierOptions.value = data.map(item => ({
      value: item.supplierId,
      label: item.supplierName
    }))
  } catch (error) {
    console.error('加载供应商列表失败:', error)
  }
}

const loadJobOptions = async () => {
  try {
    const res = await getJobList({ pageNum: 1, pageSize: 100 })
    let data = []
    if (Array.isArray(res.data)) {
      data = res.data
    } else if (res.data?.records) {
      data = res.data.records
    } else if (res.data?.data) {
      data = res.data.data
    }
    jobOptions.value = data.map(item => ({
      jobId: item.jobId,
      jobCode: item.jobCode
    }))
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  }
}

const loadContractOptions = async () => {
  try {
    const res = await getContractList({ pageNum: 1, pageSize: 100 })
    let data = []
    if (Array.isArray(res.data)) {
      data = res.data
    } else if (res.data?.data) {
      data = res.data.data
    } else if (res.data?.records) {
      data = res.data.records
    }
    contractOptions.value = data.map(item => ({
      value: item.contractNo,
      label: item.contractNo
    }))
  } catch (error) {
    console.error('加载合同列表失败:', error)
  }
}

const loadResourcePoolOptions = async () => {
  try {
    const res = await getResourcePoolList()
    let data = []
    if (Array.isArray(res.data)) {
      data = res.data
    } else if (res.data?.records) {
      data = res.data.records
    } else if (res.data?.data) {
      data = res.data.data
    }
    resourcePoolOptions.value = data.map(item => ({
      poolId: item.poolId,
      poolName: item.poolName
    }))
  } catch (error) {
    console.warn('加载资源池列表失败:', error.message || error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.supplierName = ''
  searchForm.contractNo = ''
  searchForm.jobCode = ''
  searchForm.resourcePoolCategory = ''
  searchCollapsed.value = true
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
  selectedIds.value = val.map(item => item.dataId)
}

const handleAdd = () => {
  isEdit.value = false
  const isSupplier = userStore.userInfo.roleCode === 'SUPPLIER'
  formData.supplierId = isSupplier ? userStore.userInfo.supplierId : ''
  formData.contractNo = ''
  formData.jobCode = ''
  formData.resourcePoolCategory = ''
  formData.sendCvNum = 0
  formData.planPassNum = 0
  formData.deptPassNum = 0
  formData.interviewDay = 0
  formData.interviewPassNum = 0
  formData.entryNum = 0
  formData.remark = ''
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  formData.supplierId = row.supplierId
  formData.contractNo = row.contractNo || ''
  formData.jobCode = row.jobCode
  formData.resourcePoolCategory = row.resourcePoolCategory || ''
  formData.sendCvNum = row.sendCvNum || 0
  formData.planPassNum = row.planPassNum || 0
  formData.deptPassNum = row.deptPassNum || 0
  formData.interviewDay = row.interviewDay || 0
  formData.interviewPassNum = row.interviewPassNum || 0
  formData.entryNum = row.entryNum || 0
  formData.remark = row.remark || ''
  showDialog.value = true
}

const handleSubmitForm = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const isSupplier = userStore.userInfo.roleCode === 'SUPPLIER'

    if (isSupplier) {
      await submitRecruitData(formData)
    } else {
      if (isEdit.value) {
        await adminUpdateRecruit(tableData.value.find(item => item.supplierId === formData.supplierId && item.jobCode === formData.jobCode)?.dataId, formData)
      } else {
        await createRecruit(formData)
      }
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
  Object.assign(detailData, row)
  showDetailDialog.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该数据吗？', '提示', { type: 'warning' })
    await adminDeleteRecruit(row.dataId)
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

const handleBatchCorrect = () => {
  batchForm.field = ''
  batchForm.value = 0
  showBatchCorrectDialog.value = true
}

const handleConfirmBatchCorrect = async () => {
  if (!batchForm.field) {
    ElMessage.warning('请选择修正字段')
    return
  }
  if (!batchForm.value && batchForm.value !== 0) {
    ElMessage.warning('请输入修正值')
    return
  }
  try {
    const fieldLabels = {
      contractNo: '合同编号',
      resourcePoolCategory: '资源池类型',
      sendCvNum: '简历投递量',
      planPassNum: '企划初筛通过',
      deptPassNum: '用人复筛通过',
      interviewDay: '平均耗时(天)',
      interviewPassNum: '面试通过人数',
      entryNum: '实际入场人数'
    }
    await ElMessageBox.confirm(`确定要将选中数据的${fieldLabels[batchForm.field]}修正为${batchForm.value}吗？`, '提示', { type: 'warning' })
    batchLoading.value = true
    await batchCorrect({ ids: selectedIds.value, field: batchForm.field, value: batchForm.value })
    ElMessage.success('批量修正成功')
    showBatchCorrectDialog.value = false
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('批量修正失败:', error)
  } finally {
    batchLoading.value = false
  }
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
      failDetails: res.data?.failDetails || []
    })
    showImportResultDialog.value = true
    loadData()
  } catch (error) {
    importProgress.value = 0
    let errorMsg = '导入失败'
    if (error.response) {
      try {
        const errorData = JSON.parse(error.response.data)
        errorMsg = errorData.msg || errorMsg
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
      failDetails: [{ rowNum: 0, reason: errorMsg }]
    })
    showImportResultDialog.value = true
  }
}

const copyFailInfo = () => {
  if (!importResult.failDetails || importResult.failDetails.length === 0) {
    return
  }
  const text = importResult.failDetails.map(item => `第${item.rowNum}行：${item.reason}`).join('\n')
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('复制成功')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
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
    link.download = `招聘数据明细_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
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
    link.download = `招聘数据汇总_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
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

const init = async () => {
  await loadData()
  await loadSupplierOptions()
  await loadJobOptions()
  await loadContractOptions()
  await loadResourcePoolOptions()
}

init()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
.upload-btn { display: inline-block; }
.print-content { display: none; }

.template-preview-container {
  max-height: 600px;
  overflow-y: auto;
}

.template-preview-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 12px;
}

.template-preview-table th,
.template-preview-table td {
  padding: 8px;
  border: 1px solid #ccc;
  text-align: center;
  vertical-align: middle;
  white-space: normal;
  word-break: break-all;
}

.col-header-grey {
  background-color: #E0E0E0;
  font-weight: bold;
}

.template-preview-table td {
  background-color: #fff;
}

.template-note {
  margin-top: 15px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.template-note p {
  margin-bottom: 10px;
  color: #333;
}

.template-note ul {
  margin: 0;
  padding-left: 20px;
}

.template-note li {
  margin-bottom: 5px;
  color: #666;
  font-size: 13px;
}

@media print {
  .page-container > *:not(.print-content) { display: none !important; }
  .print-content { display: block !important; padding: 20px; }
  .print-content h2 { text-align: center; margin-bottom: 20px; }
  .print-content .print-info { text-align: right; margin-bottom: 15px; color: #666; }
  .print-content table { width: 100%; border-collapse: collapse; }
  .print-content th, .print-content td { padding: 8px; border: 1px solid #ccc; text-align: center; }
  .print-content th { background-color: #f5f5f5; }
}
</style>