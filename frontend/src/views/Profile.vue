<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <span>个人中心</span>
      </template>

      <el-tabs v-model="activeTab" type="card" class="profile-tabs">
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border class="info-descriptions">
            <el-descriptions-item label="用户ID">{{ selfInfo.userId }}</el-descriptions-item>
            <el-descriptions-item label="用户名">{{ selfInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ selfInfo.realName }}</el-descriptions-item>
            <el-descriptions-item label="手机号码">{{ selfInfo.phone }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag :type="'primary'">{{ selfInfo.roleName }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selfInfo.status === 1 ? 'success' : 'danger'">
                {{ selfInfo.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(selfInfo.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="最后登录时间">{{ formatDateTime(selfInfo.lastLoginTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="120px" class="pwd-form">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword">修改密码</el-button>
              <el-button @click="handleResetPwd">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, changePwd } from '@/api/auth'
import { formatDateTime } from '@/utils/dateFormat'

const activeTab = ref('info')
const pwdFormRef = ref(null)
const pwdLoading = ref(false)

const selfInfo = reactive({})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认新密码', trigger: 'blur' }, { validator: confirmPasswordValidator, trigger: 'blur' }]
}

const confirmPasswordValidator = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const loadSelfInfo = async () => {
  try {
    const res = await getUserInfo()
    Object.assign(selfInfo, res.data)
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const handleChangePassword = async () => {
  try {
    await pwdFormRef.value.validate()
    pwdLoading.value = true
    await changePwd({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    handleResetPwd()
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    pwdLoading.value = false
  }
}

const handleResetPwd = () => {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
}

onMounted(() => {
  loadSelfInfo()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.profile-tabs { margin-top: 20px; }
.info-descriptions { margin-top: 20px; }
.pwd-form { margin-top: 20px; }
</style>