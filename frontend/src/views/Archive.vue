<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>归档数据查询</span>
          <el-button @click="handleExport">导出数据</el-button>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="供应商">
          <el-select v-model="searchForm.supplierId" placeholder="请选择供应商">
            <el-option label="全部" :value="undefined" />
            <el-option v-for="item in supplierOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="jobCode" label="岗位编码" />
        <el-table-column prop="sendCvNum" label="简历投递量" />
        <el-table-column prop="planPassNum" label="企划初筛通过" />
        <el-table-column prop="deptPassNum" label="用人复筛通过" />
        <el-table-column prop="interviewDay" label="平均耗时(天)" />
        <el-table-column prop="interviewPassNum" label="面试通过人数" />
        <el-table-column prop="entryNum" label="实际入场人数" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">详情</el-button>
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
        @current-change="handleCurrentChange"
      />
    </el-card>

    <el-dialog v-model="showDetailDialog" title="归档数据详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="供应商">{{ detailData.supplierName }}</el-descriptions-item>
        <el-descriptions-item label="岗位编码">{{ detailData.jobCode }}</el-descriptions-item>
        <el-descriptions-item label="简历投递量" :span="2">{{ detailData.sendCvNum }}</el-descriptions-item>
        <el-descriptions-item label="企划初筛通过" :span="2">{{ detailData.planPassNum }}</el-descriptions-item>
        <el-descriptions-item label="用人复筛通过" :span="2">{{ detailData.deptPassNum }}</el-descriptions-item>
        <el-descriptions-item label="平均耗时(天)" :span="2">{{ detailData.interviewDay }}</el-descriptions-item>
        <el-descriptions-item label="面试通过人数" :span="2">{{ detailData.interviewPassNum }}</el-descriptions-item>
        <el-descriptions-item label="实际入场人数" :span="2">{{ detailData.entryNum }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ formatDateTime(detailData.updateTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getArchiveList, exportArchive } from '@/api/archive'
import { formatDateTime } from '@/utils/dateFormat'

const showDetailDialog = ref(false)
const exportLoading = ref(false)

const searchForm = reactive({ supplierId: '' })

const detailData = reactive({})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const supplierOptions = [
  { value: 1, label: '供应商A' },
  { value: 2, label: '供应商B' },
  { value: 3, label: '供应商C' }
]

const loadData = async () => {
  try {
    const res = await getArchiveList({ ...searchForm, ...pagination })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载归档数据失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.supplierId = ''
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadData()
}

const handleCurrentChange = (page) => {
  pagination.pageNum = page
  loadData()
}

const handleDetail = (row) => {
  Object.assign(detailData, row)
  showDetailDialog.value = true
}

const handleExport = async () => {
  try {
    exportLoading.value = true
    const res = await exportArchive({ ...searchForm })
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `归档数据_${new Date().toISOString().slice(0, 10)}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
  } finally {
    exportLoading.value = false
  }
}

loadData()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>