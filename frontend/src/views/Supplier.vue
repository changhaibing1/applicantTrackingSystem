<template>
  <div class="page-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">供应商列表</span>
          <el-button type="primary" @click="handleAdd">新增供应商</el-button>
        </div>
      </template>

      <div class="tab-content">
        <el-form :model="searchForm" inline class="search-form">
          <el-form-item label="供应商名称">
            <el-input v-model="searchForm.supplierName" placeholder="请输入名称" style="width: 200px;" />
          </el-form-item>
          <el-form-item label="信用代码">
            <el-input v-model="searchForm.usci" placeholder="请输入统一社会信用代码" style="width: 220px;" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 120px;">
              <el-option label="全部" :value="undefined" />
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="tableData" border @selection-change="handleSelectionChange" style="width: 100%;">
          <el-table-column type="selection" width="50" />
          <el-table-column prop="supplierName" label="供应商名称" min-width="150" />
          <el-table-column prop="usci" label="统一社会信用代码" width="200" />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right" align="center">
            <template #default="scope">
              <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button size="small" :type="scope.row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(scope.row)">
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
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
      </div>
    </el-card>

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑供应商' : '新增供应商'" width="500px">
      <el-form ref="formRef" :model="formData" :rules="isEdit ? editRules : rules" label-width="100px">
        <el-form-item label="供应商名称" prop="supplierName">
          <el-input v-model="formData.supplierName" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="信用代码" prop="usci">
          <el-input v-model="formData.usci" placeholder="请输入统一社会信用代码（18位）" maxlength="18" show-word-limit />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="formData.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="登录账号" prop="username">
          <el-input v-model="formData.username" placeholder="请输入登录账号" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="登录密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入登录密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getSupplierList, createSupplier, updateSupplier, deleteSupplier, updateSupplierStatus } from '@/api/supplier'
import { formatDateTime } from '@/utils/dateFormat'

const loading = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const selectedIds = ref([])

const searchForm = reactive({ supplierName: '', usci: '', status: '' })

const formData = reactive({ supplierId: null, supplierName: '', usci: '', contactName: '', contactPhone: '', username: '', password: '' })

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const rules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  usci: [
    { required: true, message: '请输入统一社会信用代码', trigger: 'blur' },
    { len: 18, message: '统一社会信用代码必须为18位', trigger: 'blur' },
    { pattern: /^[0-9A-HJ-NPQRTUWXY][0-9]{6}[0-9A-HJ-NPQRTUWXY]{10}[0-9A-HJ-NPQRTUWXY]$/, message: '统一社会信用代码格式不正确', trigger: 'blur' }
  ],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }]
}

const editRules = {
  supplierName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  usci: [
    { validator: (rule, value, callback) => {
      if (value && !/^[0-9A-HJ-NPQRTUWXY][0-9]{6}[0-9A-HJ-NPQRTUWXY]{10}[0-9A-HJ-NPQRTUWXY]$/.test(value)) {
        callback(new Error('统一社会信用代码格式不正确'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const res = await getSupplierList({ ...searchForm, ...pagination })
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (error) {
    console.error('加载供应商列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.supplierName = ''
  searchForm.usci = ''
  searchForm.status = ''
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
  selectedIds.value = val.map(item => item.supplierId)
}

const handleAdd = () => {
  isEdit.value = false
  formData.supplierId = null
  formData.supplierName = ''
  formData.usci = ''
  formData.contactName = ''
  formData.contactPhone = ''
  formData.username = ''
  formData.password = ''
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  formData.supplierId = row.supplierId
  formData.supplierName = row.supplierName
  formData.usci = row.usci || ''
  formData.contactName = row.contactName
  formData.contactPhone = row.contactPhone
  showDialog.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    if (isEdit.value) {
      await updateSupplier(formData.supplierId, formData)
    } else {
      await createSupplier(formData)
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

const handleToggleStatus = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要${row.status === 1 ? '禁用' : '启用'}该供应商吗？`, '提示', { type: 'warning' })
    await updateSupplierStatus(row.supplierId, row.status === 1 ? 0 : 1)
    ElMessage.success(`${row.status === 1 ? '禁用' : '启用'}成功`)
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('操作失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该供应商吗？', '提示', { type: 'warning' })
    await deleteSupplier(row.supplierId)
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

loadData()
</script>

<style scoped>
.page-container { padding: 20px; }
.main-card { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 18px; font-weight: bold; }
.tab-content { padding: 15px 0; }
.search-form { margin-bottom: 15px; padding: 10px; background-color: #fafafa; border-radius: 6px; }
.pagination { margin-top: 15px; display: flex; justify-content: flex-end; }
</style>