<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd">新增角色</el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 150px" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRoleList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="roleList" border stripe>
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleCode" label="角色标识" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button size="small" @click="handleAssignMenu(scope.row)">分配菜单</el-button>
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
        @current-change="handlePageChange"
      />
    </el-card>

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑角色' : '新增角色'" width="500px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleCode">
          <el-input v-model="formData.roleCode" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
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

    <el-dialog v-model="showMenuDialog" title="分配菜单权限" width="600px">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        :props="{ label: 'menuName', children: 'children' }"
        show-checkbox
        node-key="menuId"
        default-expand-all
        :default-checked-keys="checkedMenuIds"
      />
      <template #footer>
        <el-button @click="showMenuDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSaveMenu">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleListPage, createRole, updateRole, deleteRole, getMenuTree, assignMenu, getRoleMenuIds } from '@/api/role'
import { formatDateTime } from '@/utils/dateFormat'

const loading = ref(false)
const showDialog = ref(false)
const showMenuDialog = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const menuTreeRef = ref(null)

const searchForm = reactive({ roleName: '', status: null })
const formData = reactive({ roleName: '', roleCode: '', status: 1, remark: '' })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const roleList = ref([])
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const loadRoleList = async () => {
  try {
    const params = { ...searchForm, ...pagination }
    if (params.status === null || params.status === '') delete params.status
    const res = await getRoleListPage(params)
    roleList.value = res.data?.data || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载角色列表失败:', error)
    ElMessage.error('加载角色列表失败')
  }
}

const handleAdd = () => {
  isEdit.value = false
  formData.roleName = ''
  formData.roleCode = ''
  formData.status = 1
  formData.remark = ''
  showDialog.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentRoleId.value = row.roleId
  formData.roleName = row.roleName
  formData.roleCode = row.roleCode
  formData.status = row.status || 1
  formData.remark = row.remark || ''
  showDialog.value = true
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    if (isEdit.value) {
      await updateRole(currentRoleId.value, formData)
    } else {
      await createRole(formData)
    }

    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    showDialog.value = false
    loadRoleList()
  } catch (error) {
    if (error.response?.data?.msg) {
      ElMessage.error(error.response.data.msg)
    }
  } finally {
    loading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' })
    loading.value = true
    await deleteRole(row.roleId)
    ElMessage.success('删除成功')
    loadRoleList()
  } catch (error) {
    if (error !== 'cancel') {
      if (error.response?.data?.msg) {
        ElMessage.error(error.response.data.msg)
      }
    }
  } finally {
    loading.value = false
  }
}

const handleAssignMenu = async (row) => {
  currentRoleId.value = row.roleId
  try {
    const menuRes = await getMenuTree()
    menuTree.value = menuRes.data || []
    
    const menuIdsRes = await getRoleMenuIds(row.roleId)
    checkedMenuIds.value = menuIdsRes.data || []
    
    showMenuDialog.value = true
  } catch (error) {
    console.error('加载菜单树失败:', error)
    ElMessage.error('加载菜单树失败')
  }
}

const handleSaveMenu = async () => {
  try {
    loading.value = true
    const keys = menuTreeRef.value.getCheckedKeys()
    await assignMenu(currentRoleId.value, keys)
    ElMessage.success('菜单分配成功')
    showMenuDialog.value = false
    loadRoleList()
  } catch (error) {
    if (error.response?.data?.msg) {
      ElMessage.error(error.response.data.msg)
    }
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchForm.roleName = ''
  searchForm.status = null
  pagination.pageNum = 1
  loadRoleList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadRoleList()
}

const handlePageChange = (page) => {
  pagination.pageNum = page
  loadRoleList()
}

loadRoleList()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>