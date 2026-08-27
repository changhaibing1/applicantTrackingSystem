<template>
  <div class="register-container">
    <div class="register-wrapper">
      <div class="register-header">
        <h1 class="title">供应商招聘数据跟踪系统</h1>
        <p class="subtitle">Supplier Recruitment Data Tracking System</p>
      </div>

      <div class="register-card">
        <h2>供应商注册</h2>
        
        <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" class="register-form">
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入账号" size="large" prefix-icon="User" clearable />
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" size="large" prefix-icon="Lock" clearable />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码" size="large" prefix-icon="Lock" clearable />
          </el-form-item>

          <el-form-item prop="supplierName">
            <el-input v-model="registerForm.supplierName" placeholder="请输入供应商名称" size="large" prefix-icon="Building" clearable />
          </el-form-item>

          <el-form-item prop="usci">
            <el-input v-model="registerForm.usci" placeholder="请输入统一社会信用代码（18位）" size="large" clearable maxlength="18" show-word-limit />
          </el-form-item>

          <el-form-item prop="contactName">
            <el-input v-model="registerForm.contactName" placeholder="请输入联系人姓名" size="large" prefix-icon="User" clearable />
          </el-form-item>

          <el-form-item prop="contactPhone">
            <el-input v-model="registerForm.contactPhone" placeholder="请输入联系电话" size="large" prefix-icon="Phone" clearable />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" class="register-btn" @click="handleRegister" :loading="loading">
              提交注册
            </el-button>
          </el-form-item>
        </el-form>

        <p class="login-link">
          已有账号？<a href="/login">立即登录</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerSupplier } from '@/api/supplier'

const router = useRouter()

const loading = ref(false)

const registerFormRef = ref(null)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  supplierName: '',
  usci: '',
  contactName: '',
  contactPhone: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度3-20字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value !== registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }, trigger: 'blur' }
  ],
  supplierName: [
    { required: true, message: '请输入供应商名称', trigger: 'blur' }
  ],
  usci: [
    { required: true, message: '请输入统一社会信用代码', trigger: 'blur' },
    { len: 18, message: '统一社会信用代码必须为18位', trigger: 'blur' },
    { pattern: /^[0-9A-HJ-NPQRTUWXY][0-9]{6}[0-9A-HJ-NPQRTUWXY]{10}[0-9A-HJ-NPQRTUWXY]$/, message: '统一社会信用代码格式不正确', trigger: 'blur' }
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  try {
    await registerFormRef.value.validate()
    loading.value = true

    const { confirmPassword, ...data } = registerForm
    await registerSupplier(data)

    ElMessage.success('注册成功！请等待管理员审核')
    router.push('/login')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('注册失败:', error)
      ElMessage.error(error.msg || '注册失败，请稍后重试')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.register-wrapper {
  width: 420px;
  padding: 40px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header .title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.register-header .subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.register-card {
  text-align: center;
}

.register-card h2 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 24px 0;
}

.register-form {
  margin-bottom: 20px;
}

.register-btn {
  width: 100%;
}

.login-link {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.login-link a {
  color: #409EFF;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>