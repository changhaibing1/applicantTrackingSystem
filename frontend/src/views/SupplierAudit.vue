<template>
  <div class="page-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">注册审核</span>
        </div>
      </template>

      <div class="tab-content">
        <el-form :model="auditForm" inline class="search-form">
          <el-form-item label="供应商名称">
            <el-input v-model="auditForm.supplierName" placeholder="请输入名称" style="width: 200px;" />
          </el-form-item>
          <el-form-item label="信用代码">
            <el-input v-model="auditForm.usci" placeholder="请输入统一社会信用代码" style="width: 220px;" />
          </el-form-item>
          <el-form-item label="审核状态">
            <el-select v-model="auditForm.auditStatus" placeholder="请选择状态" style="width: 120px;">
              <el-option label="全部" :value="undefined" />
              <el-option label="待审核" :value="0" />
              <el-option label="已通过" :value="1" />
              <el-option label="已拒绝" :value="-1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleAuditSearch">查询</el-button>
            <el-button @click="handleAuditReset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="auditData" border style="width: 100%;">
          <el-table-column prop="supplierName" label="供应商名称" min-width="150" />
          <el-table-column prop="usci" label="统一社会信用代码" width="200" />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="auditStatus" label="审核状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.auditStatus === 0 ? 'warning' : (scope.row.auditStatus === 1 ? 'success' : 'danger')">
                {{ scope.row.auditStatus === 0 ? '待审核' : (scope.row.auditStatus === 1 ? '已通过' : '已拒绝') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" align="center">
            <template #default="scope">
              <el-button size="small" @click="handleViewDetail(scope.row)">详情</el-button>
              <template v-if="scope.row.auditStatus === 0">
                <el-dropdown trigger="click" @command="(cmd) => handleDropdownCommand(cmd, scope.row)">
                  <el-button size="small">
                    更多
                    <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="approve" style="color: #67c23a;">通过</el-dropdown-item>
                      <el-dropdown-item command="reject" style="color: #f56c6c;">拒绝</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination 
          class="pagination"
          v-model:current-page="auditPagination.pageNum"
          v-model:page-size="auditPagination.pageSize"
          :total="auditPagination.total"
          layout="total, prev, pager, next, jumper"
          @size-change="handleAuditSizeChange"
          @current-change="handleAuditCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { getRegisterList, approveRegister } from '@/api/supplier'
import { formatDateTime } from '@/utils/dateFormat'

const loading = ref(false)

const auditForm = reactive({ supplierName: '', usci: '', auditStatus: undefined })

const auditPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const auditData = ref([])

const loadAuditData = async () => {
  try {
    const res = await getRegisterList({ ...auditForm, ...auditPagination })
    auditData.value = res.data || []
    auditPagination.total = res.total || 0
  } catch (error) {
    console.error('加载注册审核列表失败:', error)
  }
}

const handleAuditSearch = () => {
  auditPagination.pageNum = 1
  loadAuditData()
}

const handleAuditReset = () => {
  auditForm.supplierName = ''
  auditForm.usci = ''
  auditForm.auditStatus = undefined
  handleAuditSearch()
}

const handleAuditSizeChange = (size) => {
  auditPagination.pageSize = size
  loadAuditData()
}

const handleAuditCurrentChange = (page) => {
  auditPagination.pageNum = page
  loadAuditData()
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过该注册申请吗？', '提示', { type: 'warning' })
    await approveRegister(row.regId, 1)
    ElMessage.success('审核通过')
    loadAuditData()
  } catch (error) {
    if (error !== 'cancel') console.error('操作失败:', error)
  }
}

const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定要拒绝该注册申请吗？', '提示', { type: 'warning' })
    await approveRegister(row.regId, 2)
    ElMessage.success('已拒绝')
    loadAuditData()
  } catch (error) {
    if (error !== 'cancel') console.error('操作失败:', error)
  }
}

const handleViewDetail = (row) => {
  ElMessage.info(`供应商详情：${row.supplierName}`)
}

const handleDropdownCommand = (command, row) => {
  if (command === 'approve') {
    handleApprove(row)
  } else if (command === 'reject') {
    handleReject(row)
  }
}

loadAuditData()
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