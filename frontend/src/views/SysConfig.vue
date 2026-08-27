<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统配置</span>
          <el-button type="primary" @click="handleSave">保存配置</el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" type="card" class="config-tabs">
        <el-tab-pane label="预警阈值" name="warn">
          <el-form ref="warnFormRef" :model="warnConfig" label-width="180px" class="config-form">
            <el-form-item label="岗位无简历预警天数" prop="warnNoCvDays">
              <el-input-number v-model="warnConfig.warnNoCvDays" :min="1" :max="90" />
              <span class="form-tip">岗位发布后N天无简历投递触发预警</span>
            </el-form-item>
            <el-form-item label="最低入场率阈值" prop="warnMinEntryRate">
              <el-input-number v-model="warnConfig.warnMinEntryRate" :min="0" :max="1" :step="0.01" />
              <span class="form-tip">入场率低于此值触发预警(如0.3表示30%)</span>
            </el-form-item>
            <el-form-item label="最低岗位响应率阈值" prop="warnMinResponseRate">
              <el-input-number v-model="warnConfig.warnMinResponseRate" :min="0" :max="1" :step="0.01" />
              <span class="form-tip">响应率低于此值触发预警(如0.5表示50%)</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="消息周期" name="message">
          <el-form ref="msgFormRef" :model="msgConfig" label-width="180px" class="config-form">
            <el-form-item label="站内消息保留天数" prop="msgKeepDays">
              <el-input-number v-model="msgConfig.msgKeepDays" :min="7" :max="365" />
              <span class="form-tip">消息自动清理周期</span>
            </el-form-item>
            <el-form-item label="预警消息检查周期(小时)" prop="warnCheckHours">
              <el-input-number v-model="msgConfig.warnCheckHours" :min="1" :max="24" />
              <span class="form-tip">系统定时检查预警的间隔时间</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="日志存储" name="log">
          <el-form ref="logFormRef" :model="logConfig" label-width="180px" class="config-form">
            <el-form-item label="操作日志存储年限" prop="logKeepYear">
              <el-input-number v-model="logConfig.logKeepYear" :min="1" :max="10" />
              <span class="form-tip">操作日志归档周期</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="Excel模板" name="excel">
          <el-form ref="excelFormRef" :model="excelConfig" label-width="180px" class="config-form">
            <el-form-item label="模板名称">
              <el-input v-model="excelConfig.templateName" disabled />
            </el-form-item>
            <el-form-item label="模板版本">
              <el-input v-model="excelConfig.templateVersion" disabled />
            </el-form-item>
            <el-form-item label="模板描述">
              <el-input v-model="excelConfig.templateDesc" disabled />
            </el-form-item>
          </el-form>
          <div class="template-actions">
            <el-button @click="handleDownloadTemplate">下载模板</el-button>
            <el-button type="primary" @click="handleUploadTemplate">上传新模板</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllConfig, updateConfig, downloadTemplate } from '@/api/config'

const activeTab = ref('warn')
const loading = ref(false)

const warnConfig = reactive({ warnNoCvDays: 10, warnMinEntryRate: 0.3, warnMinResponseRate: 0.5 })
const msgConfig = reactive({ msgKeepDays: 45, warnCheckHours: 6 })
const logConfig = reactive({ logKeepYear: 1 })
const excelConfig = reactive({ templateName: '招聘数据填报模板', templateVersion: 'V1.0', templateDesc: '用于供应商填报招聘数据的Excel模板' })

const warnFormRef = ref(null)
const msgFormRef = ref(null)
const logFormRef = ref(null)
const excelFormRef = ref(null)

const loadConfig = async () => {
  try {
    const res = await getAllConfig()
    const configMap = {}
    (res.data || []).forEach(item => {
      configMap[item.configKey] = item.configValue
    })
    warnConfig.warnNoCvDays = parseInt(configMap.warnNoCvDays) || 10
    warnConfig.warnMinEntryRate = parseFloat(configMap.warnMinEntryRate) || 0.3
    warnConfig.warnMinResponseRate = parseFloat(configMap.warnMinResponseRate) || 0.5
    msgConfig.msgKeepDays = parseInt(configMap.msgKeepDays) || 45
    logConfig.logKeepYear = parseInt(configMap.logKeepYear) || 1
  } catch (error) {
    console.error('加载配置失败:', error)
  }
}

const handleSave = async () => {
  try {
    loading.value = true
    const configList = []
    configList.push({ configKey: 'warnNoCvDays', configValue: String(warnConfig.warnNoCvDays) })
    configList.push({ configKey: 'warnMinEntryRate', configValue: String(warnConfig.warnMinEntryRate) })
    configList.push({ configKey: 'warnMinResponseRate', configValue: String(warnConfig.warnMinResponseRate) })
    configList.push({ configKey: 'msgKeepDays', configValue: String(msgConfig.msgKeepDays) })
    configList.push({ configKey: 'logKeepYear', configValue: String(logConfig.logKeepYear) })
    await updateConfig({ configList })
    ElMessage.success('配置保存成功，已实时生效')
  } catch (error) {
    console.error('保存配置失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadTemplate()
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `招聘数据填报模板.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('模板下载成功')
  } catch (error) {
    console.error('下载模板失败:', error)
  }
}

const handleUploadTemplate = () => {
  ElMessage.info('请选择新的Excel模板文件')
}

loadConfig()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.config-tabs { margin-bottom: 20px; }
.config-form { max-width: 600px; }
.form-tip { margin-left: 12px; color: #909399; font-size: 13px; }
.template-actions { margin-top: 20px; }
</style>