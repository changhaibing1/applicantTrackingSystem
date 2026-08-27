<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据填报</span>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="岗位编码">
          <el-input v-model="searchForm.jobCode" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询岗位</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="jobList" border @row-click="handleSelectJob">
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
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleSelectJob(scope.row)">选择填报</el-button>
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

    <el-card v-if="selectedJob">
      <template #header>
        <div class="card-header">
          <span>填报岗位：{{ selectedJob.jobCode }}</span>
          <el-button @click="selectedJob = null">取消选择</el-button>
        </div>
      </template>

      <div class="rules-tip">
        <el-alert
          title="填报规则说明"
          type="info"
          :closable="false"
          show-icon
        >
          <div class="rules-content">
            <p><strong>数值流转规则：</strong></p>
            <p class="rule-item">简历投递量 ≥ 企划初筛通过量 ≥ 用人复筛通过量 ≥ 面试通过人数 ≥ 实际入场人数</p>
            <p><strong>填写说明：</strong></p>
            <ul>
              <li><span class="rule-label">简历投递量</span>：本期累计投递简历总数量</li>
              <li><span class="rule-label">企划初筛通过量</span>：企划部门筛选通过的数量</li>
              <li><span class="rule-label">用人复筛通过量</span>：用人部门复筛通过、进入面试环节的数量</li>
              <li><span class="rule-label">平均耗时(天)</span>：用人复筛通过至组织面试的平均间隔天数</li>
              <li><span class="rule-label">面试通过人数</span>：面试考核通过的人数</li>
              <li><span class="rule-label">实际入场人数</span>：最终到岗入职的人数</li>
            </ul>
            <p class="warning-text">⚠️ 所有数值必须为非负整数，且需符合上述流转规则</p>
          </div>
        </el-alert>
      </div>

      <el-form ref="formRef" :model="formData" :rules="rules" label-width="140px" :disabled="submitted">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同编号" prop="contractId">
              <el-select v-model="formData.contractId" placeholder="请选择合同">
                <el-option label="无合同" :value="undefined" />
                <el-option v-for="item in contractList" :key="item.contractId" :label="item.contractNo" :value="item.contractId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="简历投递量" prop="sendCvNum">
              <el-input-number 
                v-model="formData.sendCvNum" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.sendCvNum" class="error-tip">{{ validateErrors.sendCvNum }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企划初筛通过量" prop="planPassNum">
              <el-input-number 
                v-model="formData.planPassNum" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.planPassNum" class="error-tip">{{ validateErrors.planPassNum }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用人复筛通过量" prop="deptPassNum">
              <el-input-number 
                v-model="formData.deptPassNum" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.deptPassNum" class="error-tip">{{ validateErrors.deptPassNum }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="平均耗时(天)" prop="interviewDay">
              <el-input-number 
                v-model="formData.interviewDay" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.interviewDay" class="error-tip">{{ validateErrors.interviewDay }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面试通过人数" prop="interviewPassNum">
              <el-input-number 
                v-model="formData.interviewPassNum" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.interviewPassNum" class="error-tip">{{ validateErrors.interviewPassNum }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="实际入场人数" prop="entryNum">
              <el-input-number 
                v-model="formData.entryNum" 
                :min="0" 
                :disabled="submitted"
                @change="handleValueChange"
              />
              <span v-if="validateErrors.entryNum" class="error-tip">{{ validateErrors.entryNum }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input 
            v-model="formData.remark" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入备注说明"
            :disabled="submitted"
          />
        </el-form-item>

        <el-form-item>
          <el-button 
            :loading="loading" 
            :disabled="submitted || hasErrors" 
            @click="handleSaveDraft"
          >
            保存草稿
          </el-button>
          <el-button 
            type="primary" 
            :loading="loading" 
            :disabled="submitted || hasErrors" 
            @click="handleSubmit"
          >
            提交数据
          </el-button>
          <el-button 
            v-if="submitted" 
            @click="resetForm()"
          >
            重新填报
          </el-button>
        </el-form-item>

        <el-alert
          v-if="submitted"
          title="数据已提交，如需修改请联系管理员"
          type="success"
          :closable="false"
          show-icon
        />
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobList } from '@/api/job'
import { getContractList } from '@/api/contract'
import { saveDraft, getDraftByJob, submit } from '@/api/recruit'

const loading = ref(false)
const submitted = ref(false)
const selectedJob = ref(null)
const formRef = ref(null)

const searchForm = reactive({ jobCode: '' })

const formData = reactive({
  jobId: '',
  contractId: '',
  sendCvNum: 0,
  planPassNum: 0,
  deptPassNum: 0,
  interviewDay: 0,
  interviewPassNum: 0,
  entryNum: 0,
  remark: ''
})

const validateErrors = reactive({
  sendCvNum: '',
  planPassNum: '',
  deptPassNum: '',
  interviewDay: '',
  interviewPassNum: '',
  entryNum: ''
})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const jobList = ref([])
const contractList = ref([])

const rules = {
  sendCvNum: [{ required: true, message: '请输入简历投递量', trigger: 'blur' }],
  planPassNum: [{ required: true, message: '请输入企划初筛通过量', trigger: 'blur' }],
  deptPassNum: [{ required: true, message: '请输入用人复筛通过量', trigger: 'blur' }],
  interviewPassNum: [{ required: true, message: '请输入面试通过人数', trigger: 'blur' }],
  entryNum: [{ required: true, message: '请输入实际入场人数', trigger: 'blur' }]
}

const hasErrors = computed(() => {
  return Object.values(validateErrors).some(v => v !== '')
})

const getPoolLabel = (poolId) => {
  const map = { 1: '研发池', 2: '测试池', 3: '运维池', 4: '产品池' }
  return map[poolId] || '未知'
}

const loadJobList = async () => {
  try {
    const res = await getJobList({ ...searchForm, ...pagination })
    jobList.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  }
}

const loadContractList = async () => {
  try {
    const res = await getContractList()
    contractList.value = res.data || []
  } catch (error) {
    console.error('加载合同列表失败:', error)
  }
}

const loadDraft = async (jobId) => {
  try {
    const res = await getDraftByJob(jobId)
    const draft = res.data
    if (draft) {
      formData.contractId = draft.contractId
      formData.sendCvNum = draft.sendCvNum || 0
      formData.planPassNum = draft.planPassNum || 0
      formData.deptPassNum = draft.deptPassNum || 0
      formData.interviewDay = draft.interviewDay || 0
      formData.interviewPassNum = draft.interviewPassNum || 0
      formData.entryNum = draft.entryNum || 0
      formData.remark = draft.remark || ''
      validateAll()
      ElMessage.info('已加载草稿数据')
    } else {
      resetForm()
    }
  } catch (error) {
    resetForm()
  }
}

const resetForm = () => {
  submitted.value = false
  formData.jobId = selectedJob.value?.jobId || ''
  formData.contractId = ''
  formData.sendCvNum = 0
  formData.planPassNum = 0
  formData.deptPassNum = 0
  formData.interviewDay = 0
  formData.interviewPassNum = 0
  formData.entryNum = 0
  formData.remark = ''
  Object.keys(validateErrors).forEach(key => {
    validateErrors[key] = ''
  })
}

const validateAll = () => {
  const { sendCvNum, planPassNum, deptPassNum, interviewPassNum, entryNum } = formData
  
  validateErrors.sendCvNum = ''
  validateErrors.planPassNum = ''
  validateErrors.deptPassNum = ''
  validateErrors.interviewPassNum = ''
  validateErrors.entryNum = ''

  if (sendCvNum < 0) {
    validateErrors.sendCvNum = '简历投递量不能为负数'
  }
  if (planPassNum < 0) {
    validateErrors.planPassNum = '企划初筛通过量不能为负数'
  }
  if (deptPassNum < 0) {
    validateErrors.deptPassNum = '用人复筛通过量不能为负数'
  }
  if (interviewPassNum < 0) {
    validateErrors.interviewPassNum = '面试通过人数不能为负数'
  }
  if (entryNum < 0) {
    validateErrors.entryNum = '实际入场人数不能为负数'
  }

  if (sendCvNum < planPassNum) {
    validateErrors.planPassNum = `企划初筛通过量(${planPassNum})不能大于简历投递量(${sendCvNum})`
  }
  if (planPassNum < deptPassNum) {
    validateErrors.deptPassNum = `用人复筛通过量(${deptPassNum})不能大于企划初筛通过量(${planPassNum})`
  }
  if (deptPassNum < interviewPassNum) {
    validateErrors.interviewPassNum = `面试通过人数(${interviewPassNum})不能大于用人复筛通过量(${deptPassNum})`
  }
  if (interviewPassNum < entryNum) {
    validateErrors.entryNum = `实际入场人数(${entryNum})不能大于面试通过人数(${interviewPassNum})`
  }
}

const handleValueChange = () => {
  validateAll()
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadJobList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadJobList()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadJobList()
}

const handleSelectJob = (row) => {
  selectedJob.value = row
  formData.jobId = row.jobId
  submitted.value = false
  loadDraft(row.jobId)
}

const validateData = () => {
  validateAll()
  if (hasErrors.value) {
    ElMessage.warning('数据校验未通过，请检查红色提示')
    return false
  }
  return true
}

const handleSaveDraft = async () => {
  if (!validateData()) return
  try {
    await formRef.value.validate()
    loading.value = true
    await saveDraft(formData)
    ElMessage.success('草稿保存成功')
  } catch (error) {
    console.error('保存草稿失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!validateData()) return
  try {
    await formRef.value.validate()
    await ElMessageBox.confirm(
      '确定要提交该数据吗？提交后表单将被锁定，不可再编辑。', 
      '提交确认', 
      { 
        type: 'warning',
        confirmButtonText: '确定提交',
        cancelButtonText: '取消'
      }
    )
    loading.value = true
    await submit(formData)
    ElMessage.success('提交成功')
    submitted.value = true
  } catch (error) {
    if (error !== 'cancel') console.error('提交失败:', error)
  } finally {
    loading.value = false
  }
}

watch(selectedJob, (newVal) => {
  if (newVal) {
    loadContractList()
  }
})

watch(formData, () => {
  validateAll()
}, { deep: true })

loadJobList()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }

.rules-tip { margin-bottom: 24px; }
.rules-content { font-size: 14px; line-height: 1.8; }
.rules-content p { margin-bottom: 8px; }
.rule-item { color: #E6A23C; font-weight: 500; }
.rules-content ul { margin: 0; padding-left: 20px; }
.rules-content li { margin-bottom: 6px; }
.rule-label { color: #409EFF; font-weight: 500; }
.warning-text { color: #F56C6C; margin-top: 12px !important; }

.error-tip {
  color: #F56C6C;
  font-size: 12px;
  margin-left: 8px;
  display: inline-block;
}
</style>
