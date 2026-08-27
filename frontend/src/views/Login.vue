<template>
  <div class="login-container">
    <div class="login-wrapper">
      <!-- 头部标题 -->
      <div class="login-header">
        <h1 class="title">供应商招聘数据跟踪系统</h1>
        <p class="subtitle">Supplier Recruitment Data Tracking System</p>
      </div>

      <!-- 登录模式切换Tab -->
      <div class="login-tabs">
        <div 
          :class="['tab-item', { active: loginMode === 'password' }]"
          @click="loginMode = 'password'"
        >
          <el-icon><User /></el-icon>
          <span>账号密码登录</span>
        </div>
        <div 
          :class="['tab-item', { active: loginMode === 'sms' }]"
          @click="loginMode = 'sms'"
        >
          <el-icon><Message /></el-icon>
          <span>短信验证码登录</span>
        </div>
      </div>

      <!-- 账号密码登录表单 -->
      <el-form 
        v-if="loginMode === 'password'"
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="passwordRules" 
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入账号" 
            size="large"
            prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="login-btn"
            :loading="loading"
            @click="handlePasswordLogin"
          >
            登录
          </el-button>
        </el-form-item>
        <div class="login-footer">
          <span class="link" @click="showResetPwd = true">忘记密码？</span>
          <span class="link">|</span>
          <span class="link" @click="$router.push('/register')">注册账号</span>
        </div>
      </el-form>

      <!-- 短信验证码登录表单 -->
      <el-form 
        v-if="loginMode === 'sms'"
        ref="smsFormRef" 
        :model="smsForm" 
        :rules="smsRules" 
        class="login-form"
      >
        <el-form-item prop="phone">
          <el-input 
            v-model="smsForm.phone" 
            placeholder="请输入手机号" 
            size="large"
            prefix-icon="Phone"
            clearable
          />
        </el-form-item>
        <el-form-item prop="code">
          <el-input 
            v-model="smsForm.code" 
            placeholder="请输入验证码" 
            size="large"
            prefix-icon="Message"
            clearable
          >
            <template #append>
              <el-button 
                :disabled="smsCountDown > 0 || !smsForm.phone" 
                @click="getSmsCode"
                size="small"
              >
                {{ smsCountDown > 0 ? `${smsCountDown}s` : '获取验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="login-btn"
            :loading="loading"
            @click="handleSmsLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 密码重置弹窗 -->
    <el-dialog 
      v-model="showResetPwd" 
      title="密码重置" 
      width="420px"
      :close-on-click-modal="false"
    >
      <!-- 步骤指示器 -->
      <div class="reset-steps">
        <div :class="['step', { active: resetStep >= 1, done: resetStep > 1 }]">
          <span class="step-num">1</span>
          <span class="step-text">验证手机号</span>
        </div>
        <div class="step-line" :class="{ active: resetStep > 1 }"></div>
        <div :class="['step', { active: resetStep >= 2, done: resetStep > 2 }]">
          <span class="step-num">2</span>
          <span class="step-text">输入验证码</span>
        </div>
        <div class="step-line" :class="{ active: resetStep > 2 }"></div>
        <div :class="['step', { active: resetStep >= 3 }]">
          <span class="step-num">3</span>
          <span class="step-text">设置新密码</span>
        </div>
      </div>

      <!-- 步骤1: 验证手机号 -->
      <el-form 
        v-if="resetStep === 1"
        ref="resetPhoneFormRef" 
        :model="resetForm" 
        :rules="resetPhoneRules"
      >
        <el-form-item prop="phone">
          <el-input 
            v-model="resetForm.phone" 
            placeholder="请输入注册手机号" 
            size="large"
            prefix-icon="Phone"
            clearable
          />
        </el-form-item>
        <template #footer>
          <el-button @click="showResetPwd = false">取消</el-button>
          <el-button type="primary" @click="handleResetStep1">下一步</el-button>
        </template>
      </el-form>

      <!-- 步骤2: 输入验证码 -->
      <el-form 
        v-if="resetStep === 2"
        ref="resetCodeFormRef" 
        :model="resetForm" 
        :rules="resetCodeRules"
      >
        <el-form-item prop="code">
          <el-input 
            v-model="resetForm.code" 
            placeholder="请输入验证码" 
            size="large"
            prefix-icon="Message"
            clearable
          >
            <template #append>
              <el-button 
                :disabled="resetCountDown > 0" 
                @click="getResetCode"
                size="small"
              >
                {{ resetCountDown > 0 ? `${resetCountDown}s` : '获取验证码' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <template #footer>
          <el-button @click="resetStep = 1">上一步</el-button>
          <el-button type="primary" @click="handleResetStep2">下一步</el-button>
        </template>
      </el-form>

      <!-- 步骤3: 设置新密码 -->
      <el-form 
        v-if="resetStep === 3"
        ref="resetPwdFormRef" 
        :model="resetForm" 
        :rules="resetPwdRules"
      >
        <el-form-item prop="newPassword">
          <el-input 
            v-model="resetForm.newPassword" 
            type="password"
            placeholder="请输入新密码" 
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="resetForm.confirmPassword" 
            type="password"
            placeholder="请确认新密码" 
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>
        <template #footer>
          <el-button @click="resetStep = 2">上一步</el-button>
          <el-button type="primary" :loading="resetLoading" @click="handleResetStep3">确认重置</el-button>
        </template>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { login, smsLogin, getSmsCode as fetchSmsCode, resetPwd } from '@/api/auth'
import { ElMessage } from 'element-plus'
import { User, Message, Phone, Lock } from '@element-plus/icons-vue'
import { initDynamicRoutes, getFirstRoutePath } from '@/router'

// 路由和状态管理
const router = useRouter()
const userStore = useUserStore()

// 登录模式：password-账号密码登录，sms-短信验证码登录
const loginMode = ref('password')

// 加载状态
const loading = ref(false)
const resetLoading = ref(false)

// 密码重置相关状态
const showResetPwd = ref(false)
const resetStep = ref(1) // 1-验证手机号 2-输入验证码 3-设置新密码
const resetCountDown = ref(0)
const smsCountDown = ref(0)
let smsTimer = null
let resetTimer = null

// 表单引用
const loginFormRef = ref(null)
const smsFormRef = ref(null)
const resetPhoneFormRef = ref(null)
const resetCodeFormRef = ref(null)
const resetPwdFormRef = ref(null)

// 账号密码登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 短信验证码登录表单
const smsForm = reactive({
  phone: '',
  code: ''
})

// 密码重置表单
const resetForm = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

/**
 * 账号密码登录校验规则
 */
const passwordRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度3-20字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20字符', trigger: 'blur' }
  ]
}

/**
 * 短信验证码登录校验规则
 */
const smsRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

/**
 * 密码重置-手机号校验规则
 */
const resetPhoneRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

/**
 * 密码重置-验证码校验规则
 */
const resetCodeRules = {
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

/**
 * 密码重置-新密码校验规则
 */
const resetPwdRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20字符', trigger: 'blur' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d]{6,20}$/, message: '密码需包含字母和数字', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== resetForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

/**
 * 处理账号密码登录
 */
const handlePasswordLogin = async () => {
  try {
    await loginFormRef.value.validate()
    loading.value = true
    
    const res = await login(loginForm)
    await processLoginSuccess(res.data)
    
    ElMessage.success('登录成功')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 获取短信验证码（登录用）
 */
const getSmsCode = async () => {
  try {
    await smsFormRef.value.validateField('phone')
    
    await fetchSmsCode({ phone: smsForm.phone })
    ElMessage.success('验证码已发送，请注意查收')
    
    smsCountDown.value = 60
    if (smsTimer) clearInterval(smsTimer)
    smsTimer = setInterval(() => {
      smsCountDown.value--
      if (smsCountDown.value <= 0) {
        clearInterval(smsTimer)
        smsTimer = null
      }
    }, 1000)
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

/**
 * 处理短信验证码登录
 */
const handleSmsLogin = async () => {
  try {
    await smsFormRef.value.validate()
    loading.value = true
    
    const res = await smsLogin(smsForm)
    await processLoginSuccess(res.data)
    
    ElMessage.success('登录成功')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 登录成功后处理逻辑
 * @param {Object} data - 登录返回数据
 */
const processLoginSuccess = async (data) => {
  userStore.login({
    token: data.token,
    userInfo: {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      roleCode: data.roleCode,
      roleName: data.roleName,
      supplierId: data.supplierId
    }
  })
  
  try {
    await initDynamicRoutes()
  } catch (e) {
    console.error('初始化动态路由失败:', e)
  }
  
  const redirectPath = getFirstRoutePath()
  router.push(redirectPath)
}

/**
 * 密码重置步骤1：验证手机号
 */
const handleResetStep1 = async () => {
  try {
    await resetPhoneFormRef.value.validate()
    resetStep.value = 2
    // 自动获取验证码
    getResetCode()
  } catch (error) {
    console.error('验证失败:', error)
  }
}

/**
 * 获取密码重置验证码
 */
const getResetCode = async () => {
  try {
    await fetchSmsCode({ phone: resetForm.phone })
    ElMessage.success('验证码已发送，请注意查收')
    
    resetCountDown.value = 60
    if (resetTimer) clearInterval(resetTimer)
    resetTimer = setInterval(() => {
      resetCountDown.value--
      if (resetCountDown.value <= 0) {
        clearInterval(resetTimer)
        resetTimer = null
      }
    }, 1000)
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

/**
 * 密码重置步骤2：验证验证码
 */
const handleResetStep2 = async () => {
  try {
    await resetCodeFormRef.value.validate()
    resetStep.value = 3
  } catch (error) {
    console.error('验证失败:', error)
  }
}

/**
 * 密码重置步骤3：提交新密码
 */
const handleResetStep3 = async () => {
  try {
    await resetPwdFormRef.value.validate()
    resetLoading.value = true
    
    await resetPwd({
      phone: resetForm.phone,
      code: resetForm.code,
      newPassword: resetForm.newPassword
    })
    
    ElMessage.success('密码重置成功，请使用新密码登录')
    
    // 关闭弹窗，切换到账号密码登录模式
    showResetPwd.value = false
    resetStep.value = 1
    loginMode.value = 'password'
    
    // 清空表单
    resetForm.phone = ''
    resetForm.code = ''
    resetForm.newPassword = ''
    resetForm.confirmPassword = ''
  } catch (error) {
    console.error('密码重置失败:', error)
  } finally {
    resetLoading.value = false
  }
}

/**
 * 监听密码重置弹窗关闭，重置步骤
 */
watch(showResetPwd, (newVal) => {
  if (!newVal) {
    resetStep.value = 1
  }
})

onUnmounted(() => {
  if (smsTimer) clearInterval(smsTimer)
  if (resetTimer) clearInterval(resetTimer)
})
</script>

<style scoped>
/* 登录容器 */
.login-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

/* 登录卡片 */
.login-wrapper {
  width: 420px;
  padding: 40px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

/* 头部标题 */
.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 14px;
  color: #909399;
}

/* 登录模式切换Tab */
.login-tabs {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid #ebeef5;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  cursor: pointer;
  font-size: 16px;
  color: #909399;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}

.tab-item.active {
  color: #409EFF;
  border-bottom-color: #409EFF;
  font-weight: 500;
}

.tab-item:hover {
  color: #409EFF;
}

/* 登录表单 */
.login-form {
  width: 100%;
}

.login-btn {
  width: 100%;
  margin-top: 10px;
  height: 44px;
  font-size: 16px;
}

/* 登录页脚 */
.login-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.link {
  color: #409EFF;
  cursor: pointer;
  font-size: 14px;
}

.link:hover {
  text-decoration: underline;
}

/* 密码重置步骤指示器 */
.reset-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 30px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-num {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #f5f5f5;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.step.active .step-num {
  background-color: #409EFF;
  color: #fff;
}

.step.done .step-num {
  background-color: #67c23a;
  color: #fff;
}

.step-text {
  font-size: 12px;
  color: #909399;
}

.step.active .step-text,
.step.done .step-text {
  color: #303133;
}

.step-line {
  width: 40px;
  height: 2px;
  background-color: #f5f5f5;
  margin: 0 10px;
  transition: all 0.3s;
}

.step-line.active {
  background-color: #409EFF;
}
</style>