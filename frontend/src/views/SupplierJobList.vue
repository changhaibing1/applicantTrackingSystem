<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>岗位列表</span>
        </div>
      </template>

      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="岗位编码">
          <el-input v-model="searchForm.jobCode" placeholder="请输入岗位编码" />
        </el-form-item>
        <el-form-item label="资源池">
          <el-select v-model="searchForm.poolId" placeholder="请选择资源池">
            <el-option label="全部" :value="undefined" />
            <el-option label="研发池" :value="1" />
            <el-option label="测试池" :value="2" />
            <el-option label="运维池" :value="3" />
            <el-option label="产品池" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="信创标识">
          <el-select v-model="searchForm.isXinchuang" placeholder="请选择">
            <el-option label="全部" :value="undefined" />
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border>
        <el-table-column prop="jobCode" label="岗位编码" />
        <el-table-column prop="poolName" label="资源池">
          <template #default="scope">
            <el-tag type="info">{{ getPoolLabel(scope.row.poolId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isXinchuang" label="信创标识">
          <template #default="scope">
            <el-tag :type="scope.row.isXinchuang === 1 ? 'success' : 'info'">
              {{ scope.row.isXinchuang === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishDate" label="发布日期" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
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

    <el-dialog v-model="showDetailDialog" title="岗位详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="岗位编码">{{ detailData.jobCode }}</el-descriptions-item>
        <el-descriptions-item label="资源池">{{ getPoolLabel(detailData.poolId) }}</el-descriptions-item>
        <el-descriptions-item label="信创标识">{{ detailData.isXinchuang === 1 ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="发布日期">{{ detailData.publishDate }}</el-descriptions-item>
        <el-descriptions-item label="供应商">{{ detailData.supplierName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { getJobList } from '@/api/job'
import { formatDateTime } from '@/utils/dateFormat'

const showDetailDialog = ref(false)

const searchForm = reactive({ jobCode: '', poolId: '', isXinchuang: '' })

const detailData = reactive({})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const tableData = ref([])

const getPoolLabel = (poolId) => {
  const map = { 1: '研发池', 2: '测试池', 3: '运维池', 4: '产品池' }
  return map[poolId] || '未知'
}

const loadData = async () => {
  try {
    const res = await getJobList({ ...searchForm, ...pagination })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    console.error('加载岗位列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.jobCode = ''
  searchForm.poolId = ''
  searchForm.isXinchuang = ''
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

loadData()
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>