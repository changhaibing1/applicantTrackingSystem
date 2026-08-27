<template>
  <div class="forbidden-container">
    <div class="forbidden-content">
      <div class="icon-wrapper">
        <el-icon class="forbidden-icon">
          <Lock />
        </el-icon>
      </div>
      <h1 class="title">403</h1>
      <p class="message">抱歉，您没有访问该页面的权限</p>
      <p class="hint">请联系管理员获取权限</p>
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
import { Lock } from '@element-plus/icons-vue'

const goBack = () => {
  window.location.href = '/'
}
</script>

<style scoped>
.forbidden-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.forbidden-content {
  text-align: center;
  padding: 60px 40px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.icon-wrapper {
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
  background-color: #fef0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.forbidden-icon {
  font-size: 60px;
  color: #f56c6c;
}

.title {
  font-size: 48px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 16px;
}

.message {
  font-size: 18px;
  color: #606266;
  margin: 0 0 8px;
}

.hint {
  font-size: 14px;
  color: #909399;
  margin: 0 0 32px;
}

.el-button {
  width: 160px;
  height: 44px;
  font-size: 16px;
}
</style>