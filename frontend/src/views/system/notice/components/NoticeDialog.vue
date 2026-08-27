<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑公告' : '新增公告'"
    width="750px"
    class="notice-dialog"
    @close="handleClose"
  >
    <el-form 
      :model="formData" 
      :rules="formRules" 
      ref="formRef" 
      label-width="auto"
      label-position="top"
      :disabled="isReadOnly"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="消息类型" prop="msgType">
            <el-radio-group v-model="formData.msgType">
              <el-radio :label="1">系统消息</el-radio>
              <el-radio :label="2">通知公告</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否置顶">
            <el-switch v-model="formData.isTop" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="通告标题" prop="title">
        <el-input 
          v-model="formData.title" 
          placeholder="请输入通告标题" 
          maxlength="200" 
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="通告摘要" prop="summary">
        <el-input 
          v-model="formData.summary" 
          type="textarea" 
          :rows="3"
          placeholder="请输入通告摘要"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="接收用户" prop="receiveType">
            <el-radio-group v-model="formData.receiveType" @change="handleReceiveTypeChange">
              <el-radio :label="1">全体用户</el-radio>
              <el-radio :label="2">指定用户</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12" v-if="formData.receiveType === 2">
          <el-form-item label="指定用户">
            <div class="supplier-select-row">
              <el-input
                v-model="formData.receiverNameStr"
                placeholder="请选择指定用户"
                readonly
                class="supplier-select-input"
              />
              <el-button
                type="success"
                @click="handleSelectSuppliers"
                :disabled="isReadOnly"
              >
                选择
              </el-button>
            </div>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="公告分类">
            <el-select v-model="formData.noticeCategory" placeholder="请选择公告分类" clearable>
              <el-option label="系统通知" value="系统通知" />
              <el-option label="活动公告" value="活动公告" />
              <el-option label="维护通知" value="维护通知" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="优先级" prop="priority">
            <el-radio-group v-model="formData.priority">
              <el-radio :label="1">高</el-radio>
              <el-radio :label="2">中</el-radio>
              <el-radio :label="3">低</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="是否审批">
            <el-radio-group v-model="formData.isAudit">
              <el-radio :label="1">是</el-radio>
              <el-radio :label="0">否</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公告模版">
            <el-select v-model="formData.templateId" placeholder="请选择公告模版" clearable>
              <el-option label="模版一" :value="1" />
              <el-option label="模版二" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="通告附件">
        <el-upload
          :file-list="displayFileList"
          :action="undefined"
          :http-request="handleFileUpload"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          :on-exceed="handleExceed"
          :before-upload="beforeUpload"
          :limit="10"
          multiple
          :disabled="isReadOnly"
        >
          <el-button type="primary" size="small" :disabled="isReadOnly">选择文件</el-button>
          <template #tip>
            <div class="el-upload__tip">
              支持上传多个文件，单个文件不超过10MB
            </div>
          </template>
        </el-upload>
      </el-form-item>

      <el-form-item class="quill-form-item" prop="noticeContent">
        <template #label>
          <span>通告内容</span>
        </template>
        <div class="quill-editor-wrapper">
          <QuillEditor
            v-model:content="formData.noticeContent"
            contentType="html"
            :toolbar="quillToolbar"
            :disabled="isReadOnly"
            theme="snow"
          />
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button 
        type="primary" 
        @click="handleSubmit"
        :loading="submitting"
        :disabled="isReadOnly"
      >
        {{ submitting ? '提交中...' : '确定' }}
      </el-button>
    </template>

    <el-dialog
      v-model="supplierSelectVisible"
      title="选择供应商"
      width="650px"
      append-to-body
      @close="handleCancelSupplierSelect"
    >
      <div class="supplier-search">
        <el-input
          v-model="supplierSearchKeyword"
          placeholder="搜索供应商名称"
          clearable
          style="width: 250px;"
          @keyup.enter="handleSupplierSearch"
          @clear="handleSupplierSearch"
        />
        <el-button type="primary" size="small" @click="handleSupplierSearch">搜索</el-button>
      </div>
      <el-table
        row-key="supplierId"
        :data="supplierList"
        @selection-change="handleSupplierSelectionChange"
        ref="supplierTableRef"
        v-loading="supplierLoading"
        height="350"
        @row-click="handleSupplierRowClick"
      >
        <el-table-column type="selection" width="55" :reserve-selection="true" />
        <el-table-column prop="supplierName" label="供应商名称" />
      </el-table>
      <div class="supplier-pagination">
        <el-pagination
          :current-page="supplierPageNum"
          :page-size="supplierPageSize"
          :total="supplierTotal"
          layout="total, prev, pager, next"
          @current-change="handleSupplierPageChange"
          background
        />
      </div>
      <template #footer>
        <!-- <span class="selection-count">已选 {{ selectedSuppliers.length }} 家供应商</span> -->
        <el-button @click="handleCancelSupplierSelect">取消</el-button>
        <el-button type="primary" @click="handleConfirmSupplierSelect">确定</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { addNotice, updateNotice, getNoticeSupplierList, getSupplierNamesByIds, uploadNoticeFile, downloadNoticeFile } from '@/api/notice'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  noticeData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isEdit = computed(() => props.noticeData && props.noticeData.id)
const isReadOnly = computed(() => {
  return isEdit.value && props.noticeData.publishStatus !== 0
})

const formRef = ref(null)
const submitting = ref(false)
const displayFileList = ref([])
const tempUrlMap = {}
const selectedSuppliers = ref([])
const supplierSelectVisible = ref(false)
const supplierList = ref([])
const supplierTableRef = ref(null)
const supplierSearchKeyword = ref('')
const supplierLoading = ref(false)
const supplierPageNum = ref(1)
const supplierPageSize = ref(10)
const supplierTotal = ref(0)

const quillToolbar = [
  ['heading', 'font'],
  ['bold', 'italic', 'underline'],
  ['color'],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ align: [] }],
  ['image'],
  ['clean']
]

const formData = reactive({
  id: null,
  msgType: 2,
  title: '',
  summary: '',
  noticeContent: '',
  receiveType: 1,
  priority: 2,
  isTop: 0,
  noticeCategory: '',
  isAudit: 0,
  templateId: null,
  attachment: '',
  noticeReceiverIds: '',
  receiverNameStr: ''
})

const formRules = {
  msgType: [
    { required: true, message: '请选择消息类型', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入通告标题', trigger: 'blur' },
    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' }
  ],
  summary: [
    { required: true, message: '请输入通告摘要', trigger: 'blur' }
  ],
  receiveType: [
    { required: true, message: '请选择接收用户类型', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ],
  noticeContent: [
    { required: true, message: '请输入通告内容', trigger: 'blur' }
  ]
}

const supplierSnapshot = ref({ ids: '', names: '', suppliers: [] })
const supplierConfirmed = ref(false)

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    msgType: 2,
    title: '',
    summary: '',
    noticeContent: '',
    receiveType: 1,
    priority: 2,
    isTop: 0,
    noticeCategory: '',
    isAudit: 0,
    templateId: null,
    attachment: '',
    noticeReceiverIds: '',
    receiverNameStr: ''
  })
  displayFileList.value = []
  Object.keys(tempUrlMap).forEach(k => delete tempUrlMap[k])
  selectedSuppliers.value = []
}

watch(() => props.noticeData, async (newData) => {
  if (newData) {
    Object.assign(formData, {
      id: newData.id,
      msgType: newData.msgType || 2,
      title: newData.title || '',
      summary: newData.summary || '',
      noticeContent: newData.content || '',
      receiveType: newData.receiveType || 1,
      priority: newData.priority || 2,
      isTop: newData.isTop || 0,
      noticeCategory: newData.noticeCategory || '',
      isAudit: newData.isAudit || 0,
      templateId: newData.templateId || null,
      attachment: newData.attachment || '',
      noticeReceiverIds: newData.noticeReceiverIds || '',
      receiverNameStr: ''
    })

    if (newData.attachment) {
      displayFileList.value = parseAttachmentStr(newData.attachment)
    } else {
      displayFileList.value = []
    }

    if (newData.noticeReceiverIds) {
      selectedSuppliers.value = []
      try {
        const res = await getSupplierNamesByIds(newData.noticeReceiverIds)
        if (res.code === 200 && res.data) {
          const names = []
          res.data.forEach(item => {
            selectedSuppliers.value.push({ supplierId: item.supplierId, supplierName: item.supplierName })
            names.push(item.supplierName)
          })
          formData.receiverNameStr = names.join(',')
        }
      } catch (e) {
        console.error('回显供应商名称失败:', e)
      }
    } else {
      selectedSuppliers.value = []
      formData.receiverNameStr = ''
    }
  } else {
    resetForm()
  }
}, { immediate: true })

const handleReceiveTypeChange = (value) => {
  if (value === 1) {
    selectedSuppliers.value = []
    formData.noticeReceiverIds = ''
    formData.receiverNameStr = ''
  }
}

const handleSelectSuppliers = () => {
  supplierSnapshot.value = {
    ids: formData.noticeReceiverIds,
    names: formData.receiverNameStr,
    suppliers: JSON.parse(JSON.stringify(selectedSuppliers.value))
  }
  supplierConfirmed.value = false
  supplierSelectVisible.value = true
  supplierSearchKeyword.value = ''
  supplierPageNum.value = 1
  loadSupplierList(1, supplierPageSize.value, '')
}

const loadSupplierList = async (pageNum, pageSize, keyword) => {
  try {
    supplierLoading.value = true
    const params = {
      pageNum: pageNum || supplierPageNum.value,
      pageSize: pageSize || supplierPageSize.value
    }
    if (keyword !== undefined && keyword !== null) {
      params.keyword = keyword
    }
    const res = await getNoticeSupplierList(params)
    if (res.code === 200) {
      supplierList.value = res.data || []
      supplierTotal.value = res.total || 0
      nextTick(() => {
        restoreSelection()
      })
    } else {
      ElMessage.error(res.msg || '加载供应商列表失败')
    }
  } catch (error) {
    console.error('加载供应商列表失败:', error)
    ElMessage.error('加载供应商列表失败')
  } finally {
    supplierLoading.value = false
  }
}

const restoreSelection = () => {
  if (!supplierTableRef.value) return
  supplierList.value.forEach(row => {
    const exists = selectedSuppliers.value.some(s => String(s.supplierId) === String(row.supplierId))
    supplierTableRef.value.toggleRowSelection(row, exists)
  })
}

const handleSupplierSelectionChange = (selection) => {
  const currentPageRows = supplierList.value
  currentPageRows.forEach(row => {
    const existsInSelected = selectedSuppliers.value.some(s => String(s.supplierId) === String(row.supplierId))
    const isNowSelected = selection.some(s => String(s.supplierId) === String(row.supplierId))
    if (isNowSelected && !existsInSelected) {
      selectedSuppliers.value.push({ supplierId: row.supplierId, supplierName: row.supplierName })
    } else if (!isNowSelected && existsInSelected) {
      selectedSuppliers.value = selectedSuppliers.value.filter(s => String(s.supplierId) !== String(row.supplierId))
    }
  })
}

const handleSupplierRowClick = (row) => {
  if (!supplierTableRef.value) return
  supplierTableRef.value.toggleRowSelection(row)
}

const handleSupplierPageChange = (page) => {
  supplierPageNum.value = page
  loadSupplierList(page, supplierPageSize.value, supplierSearchKeyword.value)
}

const handleSupplierSearch = () => {
  supplierPageNum.value = 1
  loadSupplierList(1, supplierPageSize.value, supplierSearchKeyword.value)
}

const handleConfirmSupplierSelect = () => {
  if (selectedSuppliers.value.length > 0) {
    formData.noticeReceiverIds = selectedSuppliers.value.map(s => s.supplierId).join(',')
    formData.receiverNameStr = selectedSuppliers.value.map(s => s.supplierName).join(',')
  } else {
    formData.noticeReceiverIds = ''
    formData.receiverNameStr = ''
  }
  supplierConfirmed.value = true
  supplierSelectVisible.value = false
}

const handleCancelSupplierSelect = () => {
  if (supplierConfirmed.value) {
    supplierConfirmed.value = false
    return
  }
  formData.noticeReceiverIds = supplierSnapshot.value.ids
  formData.receiverNameStr = supplierSnapshot.value.names
  selectedSuppliers.value = supplierSnapshot.value.suppliers
  supplierSelectVisible.value = false
}

const beforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 <= 10
  if (!isLt10M) {
    ElMessage.error('单个文件大小不能超过 10MB')
    return false
  }
  if (file.name.includes('|')) {
    ElMessage.error('文件名不能包含竖线 | 字符，请修改文件名后再上传')
    return false
  }
  return true
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传 10 个附件')
}

const handleFileUpload = async (options) => {
  const { file, onSuccess, onError } = options
  try {
    const res = await uploadNoticeFile(file)
    if (res.code === 200) {
      const url = res.data
      if (url) {
        const item = displayFileList.value.find(f => f.uid === file.uid)
        if (item) {
          item.url = url
        } else {
          displayFileList.value.push({ name: file.name, url: url, uid: file.uid })
        }
      }
      onSuccess && onSuccess(res)
    } else {
      onError && onError(new Error(res.msg || '上传失败'))
    }
  } catch (error) {
    onError && onError(error)
  }
}

const handleFileChange = (file) => {
  if (file.status === 'ready') {
    const exists = displayFileList.value.some(f => f.uid === file.uid)
    if (!exists) {
      displayFileList.value.push({ name: file.name, url: '', uid: file.uid })
    }
  } else if (file.status === 'fail') {
    const idx = displayFileList.value.findIndex(f => f.uid === file.uid)
    if (idx >= 0) {
      displayFileList.value.splice(idx, 1)
    }
  }
}

const handleFileRemove = (file) => {
  const idx = displayFileList.value.findIndex(f => f.uid === file.uid)
  if (idx >= 0) {
    displayFileList.value.splice(idx, 1)
  }
}

const parseAttachmentStr = (str) => {
  if (!str) return []
  return str.split(',').map(item => {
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

const handleSubmit = async () => {
  try {
    await formRef.value.validate()

    if (formData.receiveType === 2 && (!formData.noticeReceiverIds || formData.noticeReceiverIds === '')) {
      ElMessage.warning('指定供应商模式下，请至少选择一个供应商')
      return
    }

    submitting.value = true

    const submitData = { ...formData, content: formData.noticeContent }
    delete submitData.noticeContent
    delete submitData.receiverNameStr

    const validAttachments = displayFileList.value
      .filter(f => f.url)
      .map(f => `${f.name}|${f.url}`)

    if (validAttachments.length > 0) {
      submitData.attachment = validAttachments.join(',')
    } else {
      submitData.attachment = ''
    }

    let res
    if (isEdit.value) {
      res = await updateNotice(submitData)
    } else {
      res = await addNotice(submitData)
    }

    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      emit('success')
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    if (error !== false) {
      console.error('提交失败:', error)
      ElMessage.error('操作失败')
    }
  } finally {
    submitting.value = false
  }
}

const handleClose = () => {
  formRef.value?.resetFields()
  resetForm()
  emit('update:modelValue', false)
}
</script>

<style scoped>
.notice-dialog {
  max-width: 750px;
}

.notice-dialog :deep(.el-dialog__body) {
  padding-top: 8px;
  padding-bottom: 10px;
  max-height: 65vh;
  overflow-y: auto;
}

.notice-dialog :deep(.el-dialog__header) {
  padding: 12px 20px;
}

.notice-dialog :deep(.el-dialog__footer) {
  padding: 10px 20px;
}

.el-form-item {
  margin-bottom: 12px;
}

:deep(.el-upload-list) {
  max-height: 150px;
  overflow-y: auto;
}

.quill-form-item {
  margin-bottom: 12px;
}

.quill-form-item :deep(.el-form-item__label) {
  float: none;
  display: block;
  width: 100% !important;
  text-align: left;
  padding-right: 0;
  margin-bottom: 4px;
  line-height: 1.4;
  box-sizing: border-box;
}

.quill-form-item :deep(.el-form-item__content) {
  margin-left: 0 !important;
  line-height: normal;
  display: block;
  width: 100%;
  box-sizing: border-box;
}

.quill-editor-wrapper {
  width: 100% !important;
  max-width: 100%;
  box-sizing: border-box;
  margin: 0;
  padding: 0;
  clear: both;
  overflow: hidden;
}

.quill-editor-wrapper :deep(.ql-toolbar.ql-snow) {
  width: 100% !important;
  max-width: 100%;
  border: 1px solid #dcdfe6;
  border-bottom: none;
  box-sizing: border-box !important;
  white-space: nowrap !important;
  display: flex !important;
  flex-wrap: nowrap !important;
  align-items: center;
  padding: 2px 6px;
  margin: 0 !important;
  background: #fafafa;
  border-radius: 4px 4px 0 0;
}

.quill-editor-wrapper :deep(.ql-toolbar.ql-snow .ql-formats) {
  display: inline-flex !important;
  flex-wrap: nowrap !important;
  white-space: nowrap !important;
  align-items: center;
  margin-right: 2px;
}

.quill-editor-wrapper :deep(.ql-snow .ql-toolbar button),
.quill-editor-wrapper :deep(.ql-snow .ql-toolbar .ql-picker-label),
.quill-editor-wrapper :deep(.ql-snow .ql-toolbar .ql-picker) {
  height: 26px;
  line-height: 26px;
  padding: 0 4px;
}

.quill-editor-wrapper :deep(.ql-container.ql-snow) {
  width: 100% !important;
  max-width: 100%;
  border: 1px solid #dcdfe6;
  border-top: none;
  box-sizing: border-box !important;
  min-height: 280px;
  max-height: 400px;
  font-size: 14px;
  overflow-y: auto;
  margin: 0 !important;
  border-radius: 0 0 4px 4px;
}

.quill-editor-wrapper :deep(.ql-editor) {
  min-height: 280px;
  max-height: 400px;
  overflow-y: auto;
  padding: 8px 12px;
  line-height: 1.6;
}

.quill-editor-wrapper :deep(.ql-editor.ql-blank::before) {
  left: 12px;
  font-style: normal;
  color: #c0c4cc;
}

.supplier-search {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
}

.supplier-pagination {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

.selection-count {
  color: #606266;
  font-size: 13px;
  margin-right: auto;
}

.supplier-select-row {
  display: flex;
  gap: 10px;
  align-items: center;
  width: 100%;
}

.supplier-select-input {
  flex: 1;
}

.supplier-select-input :deep(.el-input__wrapper) {
  cursor: default;
  background-color: #f5f7fa;
}
</style>
