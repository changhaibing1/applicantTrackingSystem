<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="登录账号">
          <el-input v-model="searchForm.username" placeholder="请输入账号" style="width: 200px" />
        </el-form-item>
        <el-form-item label="用户昵称">
          <el-input v-model="searchForm.realName" placeholder="请输入昵称" style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 150px" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.roleId" placeholder="请选择角色" style="width: 150px" clearable>
            <el-option v-for="role in roleOptions" :key="role.roleId" :label="role.roleName" :value="role.roleId" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadUserList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="userList" border stripe>
        <el-table-column prop="username" label="登录账号" width="150" />
        <el-table-column prop="realName" label="用户昵称" width="150" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roleNames" label="所属角色" width="200" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
            <el-button size="small" @click="handleAssignRole(scope.row)">分配角色</el-button>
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

    <el-dialog v-model="showDialog" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="formData.username" :disabled="isEdit" placeholder="请输入登录账号" />
        </el-form-item>
        <el-form-item label="用户昵称" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入用户昵称" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="formData.password" type="password" :placeholder="isEdit ? '不修改请留空' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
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

    <el-dialog v-model="showRoleDialog" title="分配角色" width="400px">
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :value="roleForm.username" disabled />
        </el-form-item>
        <el-form-item label="选择角色">
          <el-checkbox-group v-model="roleForm.roleIds">
            <el-checkbox v-for="role in roleOptions" :key="role.roleId" :label="role.roleId" :value="role.roleId">
              {{ role.roleName }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSaveRole">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, getUserById, addUser, updateUser, deleteUser, assignUserRole, getRoleList } from '@/api/user'
import { formatDateTime } from '@/utils/dateFormat'

const loading = ref(false)
const showDialog = ref(false)
const showRoleDialog = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({ username: '', realName: '', status: null, roleId: null })
const formData = reactive({ username: '', realName: '', password: '', phone: '', email: '', status: 1, remark: '' })
const roleForm = reactive({ userId: '', username: '', roleIds: [] })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const userList = ref([])
const roleOptions = ref([])
const currentUserId = ref(null)

const formRules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入用户昵称', trigger: 'blur' }],
  password: [{ required: !isEdit.value, message: '请输入密码', trigger: 'blur' }]
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const loadUserList = async () => {
  try {
    const params = { ...searchForm, ...pagination }
    if (params.status === null || params.status === '') delete params.status
    if (params.roleId === null || params.roleId === '') delete params.roleId
    const res = await getUserList(params)
    userList.value = res.data?.data || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

const loadRoleList = async () => {
  try {
    const res = await getRoleList()
    roleOptions.value = res.data || []
  } catch (error) {
    console.error('加载角色列表失败:', error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  formData.username = ''
  formData.realName = ''
  formData.password = ''
  formData.phone = ''
  formData.email = ''
  formData.status = 1
  formData.remark = ''
  showDialog.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  currentUserId.value = row.userId
  try {
    const res = await getUserById(row.userId)
    const data = res.data || {}
    formData.username = data.username || ''
    formData.realName = data.realName || ''
    formData.password = ''
    formData.phone = data.phone || ''
    formData.email = data.email || ''
    formData.status = data.status !== undefined ? data.status : 1
    formData.remark = data.remark || ''
    showDialog.value = true
  } catch (error) {
    console.error('获取用户详情失败:', error)
    ElMessage.error('获取用户详情失败')
  }
}

const handleSubmit = async () => {
  try {
    if (!isEdit.value && !formData.password) {
      ElMessage.warning('新增用户请输入密码')
      return
    }
    loading.value = true

    if (isEdit.value) {
      await updateUser(currentUserId.value, formData)
    } else {
      await addUser(formData)
    }

    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    showDialog.value = false
    loadUserList()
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
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', { type: 'warning' })
    loading.value = true
    await deleteUser(row.userId)
    ElMessage.success('删除成功')
    loadUserList()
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

const handleAssignRole = async (row) => {
  roleForm.userId = row.userId
  roleForm.username = row.username
  try {
    const res = await getUserById(row.userId)
    roleForm.roleIds = res.data?.roleIds || []
    showRoleDialog.value = true
  } catch (error) {
    console.error('获取用户角色失败:', error)
    ElMessage.error('获取用户角色失败')
  }
}

const handleSaveRole = async () => {
  try {
    loading.value = true
    await assignUserRole(roleForm.userId, roleForm.roleIds)
    ElMessage.success('角色分配成功')
    showRoleDialog.value = false
    loadUserList()
  } catch (error) {
    if (error.response?.data?.msg) {
      ElMessage.error(error.response.data.msg)
    }
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  searchForm.username = ''
  searchForm.realName = ''
  searchForm.status = null
  searchForm.roleId = null
  pagination.pageNum = 1
  loadUserList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadUserList()
}

const handlePageChange = (page) => {
  pagination.pageNum = page
  loadUserList()
}

onMounted(() => {
  loadUserList()
  loadRoleList()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>