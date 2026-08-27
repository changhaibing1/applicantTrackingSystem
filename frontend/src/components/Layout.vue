<template>
  <div class="layout-container">
    <aside :class="['sidebar', { collapsed: !sidebarOpen }]">
      <div class="sidebar-header">
        <h2 class="logo" v-show="sidebarOpen">招聘数据跟踪系统</h2>
        <div class="logo-icon" v-show="!sidebarOpen">
          <el-icon><DataAnalysis /></el-icon>
        </div>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        mode="vertical"
        :collapse="!sidebarOpen"
        @select="handleMenuSelect"
      >
        <template v-for="menu in filteredMenuList" :key="menu.menuId">
          <template v-if="menu.menuType === 1">
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="getMenuIndex(menu)">
              <template #title>
                <el-icon><component :is="getMenuIcon(menu.menuName)" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <template v-for="child in menu.children" :key="child.menuId">
                <template v-if="child.menuType === 1">
                  <el-sub-menu v-if="child.children && child.children.length > 0" :index="getMenuIndex(child)">
                    <template #title>
                      <el-icon><component :is="getMenuIcon(child.menuName)" /></el-icon>
                      <span>{{ child.menuName }}</span>
                    </template>
                    <el-menu-item
                      v-for="grandchild in child.children"
                      :key="grandchild.menuId"
                      v-show="grandchild.menuType === 1"
                      :index="getMenuIndex(grandchild)"
                    >
                      {{ grandchild.menuName }}
                    </el-menu-item>
                  </el-sub-menu>
                  <el-menu-item v-else :index="getMenuIndex(child)">
                    {{ child.menuName }}
                  </el-menu-item>
                </template>
              </template>
            </el-sub-menu>
            <el-menu-item v-else :index="getMenuIndex(menu)">
              <el-icon><component :is="getMenuIcon(menu.menuName)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </template>
      </el-menu>
    </aside>
    <main class="main-content">
      <header class="header">
        <div class="header-left">
          <el-icon 
            class="toggle-btn" 
            @click="toggleSidebar"
          >
            <Fold v-if="sidebarOpen" />
            <Expand v-else />
          </el-icon>
          <span class="breadcrumb">{{ breadcrumb }}</span>
        </div>
        <div class="header-right">
          <el-badge :value="userStore.unreadCount" :max="99" class="notification-btn">
            <el-icon @click="showNotifications" class="header-icon">
              <Bell />
            </el-icon>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span class="username">{{ userInfo.username || '用户' }}</span>
              <span class="role-name" v-if="userInfo.roleName">({{ userInfo.roleName }})</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="account-settings">账户设置</el-dropdown-item>
                <el-dropdown-item command="change-password">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <div class="content-wrapper">
        <router-view />
      </div>
    </main>

    <!-- 账户安全弹窗 -->
    <el-dialog
      v-model="securityDialogVisible"
      title="账户安全"
      width="820px"
      :close-on-click-modal="false"
      custom-class="security-dialog"
      @open="handleSecurityOpen"
    >
      <div v-loading="securityLoading" class="security-content">
        <div class="security-card security-card-normal">
          <div class="security-card-info">
            <div class="security-card-title">绑定手机</div>
            <div class="security-card-value">{{ securityInfo.phone || '未绑定' }}</div>
          </div>
          <el-button class="security-card-btn" @click="openPhoneDialog">修改</el-button>
        </div>

        <div class="security-card security-card-normal">
          <div class="security-card-info">
            <div class="security-card-title">绑定邮箱</div>
            <div class="security-card-value">{{ securityInfo.email || '未绑定' }}</div>
          </div>
          <el-button class="security-card-btn" @click="openEmailDialog">修改</el-button>
        </div>

        <div class="security-card security-card-danger">
          <div class="security-card-info">
            <div class="security-card-title danger">注销账户</div>
            <div class="security-card-value danger">
              <el-icon class="security-card-icon"><Warning /></el-icon>
              账号注销后将无法恢复，请谨慎操作
            </div>
          </div>
          <el-button class="security-card-btn-danger" @click="handleDeactivateClick">注销账户</el-button>
        </div>
      </div>
      <template #footer>
        <div class="security-dialog-footer">
          <el-button @click="securityDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog
      v-model="passwordDialogVisible"
      title="修改密码"
      width="550px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="pwdFormRef"
        :model="pwdForm"
        :rules="pwdRules"
        label-width="110px"
        class="pwd-form"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" placeholder="至少6位，包含字母和数字" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword">确认</el-button>
      </template>
    </el-dialog>

    <!-- 修改手机号弹窗 -->
    <el-dialog
      v-model="phoneDialogVisible"
      title="修改绑定手机"
      width="460px"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form
        ref="phoneFormRef"
        :model="phoneForm"
        :rules="phoneRules"
        label-width="100px"
      >
        <el-form-item label="新手机号" prop="phone">
          <el-input v-model="phoneForm.phone" placeholder="请输入新手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="verify-code-row">
            <el-input v-model="phoneForm.code" placeholder="请输入验证码" maxlength="6" />
            <el-button
              type="primary"
              :loading="phoneCodeLoading"
              :disabled="phoneCodeCooldown > 0"
              @click="handleSendPhoneCode"
            >
              {{ phoneCodeCooldown > 0 ? phoneCodeCooldown + 's' : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="phoneDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="phoneSubmitting" @click="handleSubmitPhone">确认</el-button>
      </template>
    </el-dialog>

    <!-- 修改邮箱弹窗 -->
    <el-dialog
      v-model="emailDialogVisible"
      title="修改绑定邮箱"
      width="460px"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form
        ref="emailFormRef"
        :model="emailForm"
        :rules="emailRules"
        label-width="100px"
      >
        <el-form-item label="新邮箱" prop="email">
          <el-input v-model="emailForm.email" placeholder="请输入新邮箱地址" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="verify-code-row">
            <el-input v-model="emailForm.code" placeholder="请输入验证码" maxlength="6" />
            <el-button
              type="primary"
              :loading="emailCodeLoading"
              :disabled="emailCodeCooldown > 0"
              @click="handleSendEmailCode"
            >
              {{ emailCodeCooldown > 0 ? emailCodeCooldown + 's' : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="emailDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="emailSubmitting" @click="handleSubmitEmail">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  DataAnalysis, UserFilled, EditPen, OfficeBuilding, Document, PieChart,
  Fold, Expand, User, ArrowDown, Bell, Setting, Lock, Menu, DataBoard,
  TrendCharts, WarnTriangleFilled, Folder, FolderOpened, Box, Search, Warning
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getSecurityInfo, sendVerifyCode, changePhone, changeEmail,
  deactivateAccount, changePwd
} from '@/api/auth'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const sidebarOpen = ref(true)
const userInfo = ref(userStore.userInfo)
const menuList = ref([])
const activeMenu = computed(() => route.path)

const filterVisibleMenus = (menus) => {
  return menus
    .filter(menu => menu.visible !== 1)
    .map(menu => {
      if (menu.children && menu.children.length > 0) {
        const filteredChildren = filterVisibleMenus(menu.children)
        return { ...menu, children: filteredChildren }
      }
      return menu
    })
    .filter(menu => {
      if (menu.children && menu.children.length > 0) {
        return menu.children.length > 0
      }
      return true
    })
}

const filteredMenuList = computed(() => filterVisibleMenus(menuList.value))

// ============ 账户安全 ============
const securityDialogVisible = ref(false)
const securityLoading = ref(false)
const securityInfo = reactive({
  phone: '',
  email: '',
  status: null
})

const handleSecurityOpen = async () => {
  securityLoading.value = true
  try {
    const res = await getSecurityInfo()
    Object.assign(securityInfo, res.data || {})
  } catch (error) {
    console.error('获取安全信息失败:', error)
  } finally {
    securityLoading.value = false
  }
}

// ============ 修改密码 ============
const passwordDialogVisible = ref(false)
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePwdComplexity = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else if (value.length > 20) {
    callback(new Error('密码长度不能超过20位'))
  } else if (!/[a-zA-Z]/.test(value) || !/[0-9]/.test(value)) {
    callback(new Error('密码必须包含字母和数字'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, validator: validatePwdComplexity, trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const handleChangePassword = async () => {
  try {
    await pwdFormRef.value.validate()
    pwdLoading.value = true
    await changePwd({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordDialogVisible.value = false
    resetPwdForm()
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    }
  } finally {
    pwdLoading.value = false
  }
}

const resetPwdForm = () => {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdFormRef.value?.clearValidate()
}

// ============ 修改手机号 ============
const phoneDialogVisible = ref(false)
const phoneFormRef = ref(null)
const phoneCodeLoading = ref(false)
const phoneCodeCooldown = ref(0)
const phoneSubmitting = ref(false)
const phoneForm = reactive({
  phone: '',
  code: ''
})

const phoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

let phoneTimer = null

const handleSendPhoneCode = async () => {
  if (!phoneForm.phone) {
    ElMessage.warning('请先输入新手机号')
    return
  }
  try {
    phoneCodeLoading.value = true
    const res = await sendVerifyCode({ type: 'phone', target: phoneForm.phone })
    ElMessage.success(`验证码已发送：${res.data?.code || '（开发模式）'}`)
    phoneCodeCooldown.value = 60
    phoneTimer = setInterval(() => {
      phoneCodeCooldown.value--
      if (phoneCodeCooldown.value <= 0) {
        clearInterval(phoneTimer)
        phoneTimer = null
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.message || '验证码发送失败')
  } finally {
    phoneCodeLoading.value = false
  }
}

const openPhoneDialog = () => {
  phoneForm.phone = ''
  phoneForm.code = ''
  phoneDialogVisible.value = true
}

const handleSubmitPhone = async () => {
  try {
    await phoneFormRef.value.validate()
    phoneSubmitting.value = true
    await changePhone({ phone: phoneForm.phone, code: phoneForm.code })
    ElMessage.success('手机号修改成功')
    phoneDialogVisible.value = false
    handleSecurityOpen()
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    phoneSubmitting.value = false
  }
}

// ============ 修改邮箱 ============
const emailDialogVisible = ref(false)
const emailFormRef = ref(null)
const emailCodeLoading = ref(false)
const emailCodeCooldown = ref(0)
const emailSubmitting = ref(false)
const emailForm = reactive({
  email: '',
  code: ''
})

const emailRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

let emailTimer = null

const handleSendEmailCode = async () => {
  if (!emailForm.email) {
    ElMessage.warning('请先输入新邮箱')
    return
  }
  try {
    emailCodeLoading.value = true
    const res = await sendVerifyCode({ type: 'email', target: emailForm.email })
    ElMessage.success(`验证码已发送：${res.data?.code || '（开发模式）'}`)
    emailCodeCooldown.value = 60
    emailTimer = setInterval(() => {
      emailCodeCooldown.value--
      if (emailCodeCooldown.value <= 0) {
        clearInterval(emailTimer)
        emailTimer = null
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.message || '验证码发送失败')
  } finally {
    emailCodeLoading.value = false
  }
}

const openEmailDialog = () => {
  emailForm.email = ''
  emailForm.code = ''
  emailDialogVisible.value = true
}

const handleSubmitEmail = async () => {
  try {
    await emailFormRef.value.validate()
    emailSubmitting.value = true
    await changeEmail({ email: emailForm.email, code: emailForm.code })
    ElMessage.success('邮箱修改成功')
    emailDialogVisible.value = false
    handleSecurityOpen()
  } catch (error) {
    ElMessage.error(error.message || '修改失败')
  } finally {
    emailSubmitting.value = false
  }
}

// ============ 注销账户 ============
const handleDeactivateClick = async () => {
  try {
    await ElMessageBox.confirm(
      '注销账户后账号将被禁用且无法登录，所有数据将保留但不可恢复。确定要注销当前账户吗？',
      '注销账户 - 风险提示',
      {
        confirmButtonText: '我已了解，继续注销',
        cancelButtonText: '取消',
        type: 'error',
        closeOnClickModal: false,
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }

  try {
    const { value } = await ElMessageBox.prompt(
      '请输入登录密码以确认注销账户操作',
      '身份验证',
      {
        confirmButtonText: '确认注销',
        cancelButtonText: '取消',
        inputType: 'password',
        inputPlaceholder: '请输入密码',
        closeOnClickModal: false
      }
    )
    if (!value) return

    await deactivateAccount({ password: value })
    ElMessage.success('账户已注销，请重新登录')
    securityDialogVisible.value = false
    setTimeout(() => {
      userStore.logout()
      router.push('/login')
    }, 1500)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error.message || '注销失败')
    }
  }
}

// ============ 菜单与路由 ============
const breadcrumb = computed(() => {
  const breadcrumbs = {
    '/首页': '首页',
    '/dashboard': '数据概览',
    '/supplier': '供应商管理',
    '/supplier-audit': '注册审核',
    '/recruit': '招聘填报',
    '/draft': '填报草稿',
    '/job': '岗位管理',
    '/pool': '资源池管理',
    '/contract': '合同管理',
    '/statistics': '统计分析',
    '/system': '系统管理',
    '/role': '角色管理',
    '/user': '用户管理',
    '/export': '报表导出',
    '/warning': '预警消息',
    '/message': '消息列表',
    '/log': '操作日志',
    '/log-current': '当期日志',
    '/log-archive': '归档日志',
    '/archive': '数据归档',
    '/sysconfig': '系统配置',
    '/maintain': '数据维护',
    '/profile': '个人中心',
    '/supplier/dashboard': '数据概览',
    '/supplier/jobs': '岗位列表',
    '/supplier/contracts': '合同管理',
    '/supplier/fill': '数据填报',
    '/supplier/mydata': '我的数据',
    '/supplier/message': '消息中心',
    '/supplier/profile': '个人中心'
  }
  return breadcrumbs[route.path] || route.meta?.menuName || ''
})

const menuNameToIndexMap = {
  '首页': '/首页',
  '数据概览': '/dashboard',
  '供应商管理': '/supplier',
  '供应商列表': '/supplier',
  '注册审核': '/supplier-audit',
  '招聘填报': '/recruit',
  '填报列表': '/recruit',
  '填报草稿': '/draft',
  '快捷筛选': '/recruit-filter',
  '岗位管理': '/job',
  '岗位列表': '/job',
  '资源池管理': '/pool',
  '合同管理': '/contract',
  '合同列表': '/contract',
  '统计分析': '/statistics',
  '数据概览': '/dashboard',
  '供应商汇总': '/stat-supplier',
  '资源池汇总': '/stat-pool',
  '信创汇总': '/stat-xinchuang',
  '合同汇总': '/stat-contract',
  '月度汇总': '/stat-month',
  '图表分析': '/chart',
  '系统管理': '/system',
  '角色管理': '/role',
  '用户管理': '/user',
  '报表导出': '/export',
  '预警消息': '/warning',
  '消息列表': '/message',
  '预警配置': '/warn-config',
  '操作日志': '/log',
  '当期日志': '/log-current',
  '归档日志': '/log-archive',
  '数据归档': '/archive',
  '系统配置': '/sysconfig',
  '数据维护': '/maintain',
  '个人中心': '/profile',
  '我的数据': '/supplier/mydata',
  '消息中心': '/supplier/message',
  '个人中心': '/supplier/profile',
  '通知公告': '/system/notice'
}

const getMenuIndex = (menu) => {
  return menuNameToIndexMap[menu.menuName] || `/menu-${menu.menuId}`
}

const menuIconMap = {
  '首页': DataBoard,
  '数据概览': DataAnalysis,
  '供应商管理': UserFilled,
  '供应商列表': UserFilled,
  '注册审核': Lock,
  '招聘填报': EditPen,
  '填报列表': EditPen,
  '填报草稿': Document,
  '快捷筛选': Search,
  '岗位管理': OfficeBuilding,
  '岗位列表': OfficeBuilding,
  '资源池管理': DataBoard,
  '合同管理': Document,
  '合同列表': Document,
  '统计分析': PieChart,
  '供应商汇总': TrendCharts,
  '资源池汇总': TrendCharts,
  '信创汇总': TrendCharts,
  '合同汇总': TrendCharts,
  '月度汇总': TrendCharts,
  '图表分析': PieChart,
  '系统管理': Setting,
  '角色管理': UserFilled,
  '用户管理': UserFilled,
  '报表导出': Document,
  '预警消息': WarnTriangleFilled,
  '消息列表': Bell,
  '预警配置': Setting,
  '操作日志': Folder,
  '当期日志': Folder,
  '归档日志': FolderOpened,
  '数据归档': FolderOpened,
  '系统配置': Box,
  '数据维护': Box,
  '我的数据': Document,
  '消息中心': Bell,
  '个人中心': User,
  '通知公告': Bell
}

const getMenuIcon = (menuName) => {
  return menuIconMap[menuName] || Menu
}

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
    ElMessage.success('退出成功')
  } else if (command === 'account-settings') {
    securityDialogVisible.value = true
  } else if (command === 'change-password') {
    passwordDialogVisible.value = true
    resetPwdForm()
  }
}

const showNotifications = () => {
  const isSupplier = userStore.roleName === 'SUPPLIER'
  router.push(isSupplier ? '/supplier/message' : '/message')
}

const loadMenu = async () => {
  if (userStore.menuList.length === 0) {
    await userStore.fetchUserMenu()
  }
  menuList.value = userStore.menuList
}

const loadUnreadCount = async () => {
  try {
    await userStore.fetchUnreadCount()
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
  }
}

onMounted(() => {
  userInfo.value = userStore.userInfo
  loadMenu()
  loadUnreadCount()
})

watch(() => route.path, (newPath) => {
  if (newPath === '/message' || newPath === '/supplier/message') {
    loadUnreadCount()
  }
})

onBeforeUnmount(() => {
  if (phoneTimer) clearInterval(phoneTimer)
  if (emailTimer) clearInterval(emailTimer)
})
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100%;
  background-color: var(--bg-color);
}

.sidebar {
  width: 220px;
  background-color: var(--sidebar-bg);
  color: #fff;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar.collapsed ~ .main-content {
  margin-left: 64px;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  flex-shrink: 0;
}

.logo {
  font-size: 16px;
  font-weight: bold;
  color: #fff;
  white-space: nowrap;
}

.logo-icon {
  font-size: 24px;
  color: #fff;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-bottom: 20px;
}

.sidebar-menu::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.4);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  margin-left: 220px;
  transition: margin-left 0.3s;
}

.header {
  height: 60px;
  background-color: var(--header-bg);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.toggle-btn {
  font-size: 20px;
  cursor: pointer;
  color: var(--text-regular);
}

.breadcrumb {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-btn {
  cursor: pointer;
}

.header-icon {
  font-size: 20px;
  color: var(--text-regular);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--text-regular);
}

.username {
  font-weight: 500;
}

.role-name {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

.content-wrapper {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

/* ===== 账户安全弹窗 ===== */
.security-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 200px;
}

:deep(.security-dialog .el-dialog__body) {
  padding: 20px 36px 24px;
}

:deep(.security-dialog .el-dialog__header) {
  padding: 24px 36px 0;
  margin-right: 0;
}

:deep(.security-dialog .el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

:deep(.security-dialog .el-dialog__headerbtn .el-dialog__close) {
  font-size: 18px;
}

:deep(.security-dialog .el-dialog__headerbtn:hover) {
  background-color: #f2f3f5;
  border-radius: 50%;
}

:deep(.security-dialog .el-dialog__footer) {
  padding: 16px 36px 24px;
  border-top: none;
}

.security-dialog-footer {
  display: flex;
  justify-content: flex-end;
}

/* 卡片通用样式 */
.security-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px;
  border-radius: 8px;
  transition: box-shadow 0.2s ease;
}

.security-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* 普通卡片（手机/邮箱） */
.security-card-normal {
  background-color: #f8f9fb;
  border: 1px solid #eef0f3;
}

/* 危险卡片（注销） */
.security-card-danger {
  background-color: #fef0f0;
  border: 1px solid #fde2e2;
}

/* 左侧信息区 */
.security-card-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* 卡片标题 */
.security-card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.5;
}

.security-card-title.danger {
  color: #f56c6c;
}

/* 卡片值 */
.security-card-value {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.security-card-value.danger {
  color: #f56c6c;
  display: flex;
  align-items: center;
  gap: 4px;
}

.security-card-icon {
  font-size: 14px;
  color: #f56c6c;
}

/* 修改按钮（浅蓝色边框文字按钮） */
.security-card-btn {
  width: 80px;
  height: 32px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #409eff;
  background-color: #ecf5ff;
  border: 1px solid #b3d8ff;
  transition: all 0.2s ease;
}

.security-card-btn:hover {
  color: #1a7ae6;
  background-color: #d9ecff;
  border-color: #79bbff;
}

/* 注销按钮（红色实心高危按钮） */
.security-card-btn-danger {
  height: 36px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  background-color: #f56c6c;
  border: 1px solid #f56c6c;
  transition: all 0.2s ease;
}

.security-card-btn-danger:hover {
  background-color: #dd5a5a;
  border-color: #dd5a5a;
  color: #fff;
}

/* ===== 修改密码弹窗 ===== */
.pwd-form {
  padding: 0 20px;
}

/* ===== 验证码输入行 ===== */
.verify-code-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.verify-code-row .el-input {
  flex: 1;
}
</style>