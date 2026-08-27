<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" type="card" class="role-tabs">
      <el-tab-pane label="角色管理" name="role">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>角色列表</span>
              <el-button type="primary" @click="handleAddRole">新增角色</el-button>
            </div>
          </template>

          <el-table :data="roleList" border>
            <el-table-column prop="roleName" label="角色名称" />
            <el-table-column prop="roleCode" label="角色代码" />
            <el-table-column prop="roleDesc" label="角色描述" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="250">
              <template #default="scope">
                <el-button size="small" @click="handleAssignMenu(scope.row)">分配菜单</el-button>
                <el-button size="small" @click="handleEditRole(scope.row)">编辑</el-button>
                <el-button size="small" :type="scope.row.status === 1 ? 'warning' : 'success'" @click="handleToggleRoleStatus(scope.row)">
                  {{ scope.row.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button size="small" type="danger" @click="handleDeleteRole(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="用户角色分配" name="user">
        <el-card>
          <template #header>
            <span>用户列表</span>
          </template>

          <el-form :model="userSearchForm" inline class="search-form">
            <el-form-item label="用户名">
              <el-input v-model="userSearchForm.username" placeholder="请输入用户名" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadUserList">查询</el-button>
              <el-button @click="handleUserReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="userList" border>
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="realName" label="真实姓名" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="roleName" label="当前角色" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button size="small" @click="handleAssignUserRole(scope.row)">分配角色</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination 
            class="pagination"
            v-model:current-page="userPagination.pageNum"
            v-model:page-size="userPagination.pageSize"
            :total="userPagination.total"
            layout="total, prev, pager, next, jumper"
            @size-change="handleUserSizeChange"
            @current-change="handleUserPageChange"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showRoleDialog" :title="isEditRole ? '编辑角色' : '新增角色'" width="500px">
      <el-form ref="roleFormRef" :model="roleForm" :rules="roleRules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色代码" prop="roleCode">
          <el-input v-model="roleForm.roleCode" placeholder="请输入角色代码" />
        </el-form-item>
        <el-form-item label="角色描述" prop="roleDesc">
          <el-input v-model="roleForm.roleDesc" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="roleForm.status">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSaveRole">确认</el-button>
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
        <el-button type="primary" :loading="loading" @click="handleSaveMenuAssign">确认分配</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showUserRoleDialog" title="分配角色" width="400px">
      <el-form ref="userRoleFormRef" :model="userRoleForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input :value="userRoleForm.username" disabled />
        </el-form-item>
        <el-form-item label="选择角色" prop="roleId">
          <el-select v-model="userRoleForm.roleId" placeholder="请选择角色">
            <el-option v-for="role in roleOptions" :key="role.roleId" :label="role.roleName" :value="role.roleId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUserRoleDialog = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSaveUserRole">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole, getMenuTree, assignMenu, getUserList, assignRole } from '@/api/role'
import { formatDateTime } from '@/utils/dateFormat'

const activeTab = ref('role')
const loading = ref(false)
const showRoleDialog = ref(false)
const showMenuDialog = ref(false)
const showUserRoleDialog = ref(false)
const isEditRole = ref(false)
const roleFormRef = ref(null)
const menuTreeRef = ref(null)
const userRoleFormRef = ref(null)

const roleForm = reactive({ roleName: '', roleCode: '', roleDesc: '', status: 1 })
const userSearchForm = reactive({ username: '' })
const userRoleForm = reactive({ userId: '', username: '', roleId: '' })

const userPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const roleList = ref([])
const userList = ref([])
const menuTree = ref([])
const roleOptions = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const roleRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色代码', trigger: 'blur' }]
}

const loadRoleList = async () => {
  try {
    const res = await getRoleList()
    roleList.value = res.data || []
    roleOptions.value = res.data || []
  } catch (error) {
    console.error('加载角色列表失败:', error)
  }
}

const loadUserList = async () => {
  try {
    const res = await getUserList({ ...userSearchForm, ...userPagination })
    userList.value = res.data?.records || []
    userPagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
  }
}

const handleAddRole = () => {
  isEditRole.value = false
  roleForm.roleName = ''
  roleForm.roleCode = ''
  roleForm.roleDesc = ''
  roleForm.status = 1
  showRoleDialog.value = true
}

const handleEditRole = (row) => {
  isEditRole.value = true
  roleForm.roleName = row.roleName
  roleForm.roleCode = row.roleCode
  roleForm.roleDesc = row.roleDesc || ''
  roleForm.status = row.status
  showRoleDialog.value = true
}

const handleSaveRole = async () => {
  try {
    await roleFormRef.value.validate()
    loading.value = true
    if (isEditRole.value) {
      const role = roleList.value.find(r => r.roleName === roleForm.roleName)
      await updateRole(role.roleId, roleForm)
    } else {
      await createRole(roleForm)
    }
    ElMessage.success(isEditRole.value ? '修改成功' : '新增成功')
    showRoleDialog.value = false
    loadRoleList()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    loading.value = false
  }
}

const handleToggleRoleStatus = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要${row.status === 1 ? '禁用' : '启用'}该角色吗？`, '提示', { type: 'warning' })
    await updateRole(row.roleId, { status: row.status === 1 ? 0 : 1 })
    ElMessage.success(`${row.status === 1 ? '禁用' : '启用'}成功`)
    loadRoleList()
  } catch (error) {
    if (error !== 'cancel') console.error('操作失败:', error)
  }
}

const handleDeleteRole = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' })
    await deleteRole(row.roleId)
    ElMessage.success('删除成功')
    loadRoleList()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

const handleAssignMenu = async (row) => {
  currentRoleId.value = row.roleId
  try {
    const res = await getMenuTree()
    menuTree.value = res.data || []
    checkedMenuIds.value = row.menuIds || []
    showMenuDialog.value = true
  } catch (error) {
    console.error('加载菜单树失败:', error)
  }
}

const handleSaveMenuAssign = async () => {
  try {
    loading.value = true
    const keys = menuTreeRef.value.getCheckedKeys()
    await assignMenu(currentRoleId.value, keys)
    ElMessage.success('菜单分配成功')
    showMenuDialog.value = false
    loadRoleList()
  } catch (error) {
    console.error('分配菜单失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAssignUserRole = (row) => {
  userRoleForm.userId = row.userId
  userRoleForm.username = row.username
  userRoleForm.roleId = row.roleId || ''
  showUserRoleDialog.value = true
}

const handleSaveUserRole = async () => {
  try {
    loading.value = true
    await assignRole(userRoleForm.userId, userRoleForm.roleId)
    ElMessage.success('角色分配成功')
    showUserRoleDialog.value = false
    loadUserList()
  } catch (error) {
    console.error('分配角色失败:', error)
  } finally {
    loading.value = false
  }
}

const handleUserReset = () => {
  userSearchForm.username = ''
  loadUserList()
}

const handleUserSizeChange = (size) => {
  userPagination.pageSize = size
  loadUserList()
}

const handleUserPageChange = (page) => {
  userPagination.pageNum = page
  loadUserList()
}

loadRoleList()
loadUserList()
</script>

<style scoped>
.page-container { padding: 20px; }
.role-tabs { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>