<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">应收发票 / 账龄</h3>
      <p class="page-desc">
        对应题目：V22（前端导出 CSV）。口径：余额 = 应收 - 已收；逾期天数 = 今天 - 到期日（未到期为 0）。
      </p>

      <el-form :inline="true" class="toolbar" @submit.prevent>
        <el-form-item label="发票">
          <el-input v-model="query.keyword" placeholder="发票号 / 客户" clearable style="width: 220px" @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="收款状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px" @change="handleQuery">
            <el-option v-for="d in dict.options.value" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="只看逾期">
          <el-switch v-model="query.overdueOnly" @change="handleQuery" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
        <div class="spacer" />
        <!--
          TODO V22-2：导出按钮接上 exportCsv
            要求：传当前列表 rows、列定义 columns（发票号/客户/开票日/到期日/应收/已收/余额/状态/逾期天数）、
                  文件名带日期，例如 `应收账龄_2026-12-27`
            验收：点导出得到 csv，用 Excel 打开中文不乱码，行数与表格一致（不只当前页 → 自己判断导出全部还是本页，并在 README 说明）
        -->
        <el-button type="success" icon="Download" @click="handleExport">导出 CSV</el-button>
      </el-form>

      <el-table :data="rows" v-loading="loading" border stripe show-summary :summary-method="summaryMethod">
        <el-table-column prop="invoiceNo" label="发票号" width="160" />
        <el-table-column prop="customerName" label="客户" min-width="150" show-overflow-tooltip />
        <el-table-column prop="invoiceDate" label="开票日" width="110" />
        <el-table-column prop="dueDate" label="到期日" width="110" />
        <el-table-column prop="amount" label="应收(元)" width="130" align="right">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column prop="receivedAmount" label="已收(元)" width="130" align="right">
          <template #default="{ row }">{{ money(row.receivedAmount) }}</template>
        </el-table-column>
        <el-table-column label="余额(元)" width="130" align="right">
          <template #default="{ row }">
            <span :class="{ 'text-danger': balanceOf(row) > 0 }">{{ money(balanceOf(row)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="dict.typeOf(row.status)" size="small">{{ dict.labelOf(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="逾期天数" width="100" align="right">
          <template #default="{ row }">
            <el-tag v-if="row.overdueDays > 0 && balanceOf(row) > 0" type="danger" size="small">{{ row.overdueDays }} 天</el-tag>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:limit="query.pageSize" :total="total" @pagination="getList" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import { listArInvoice } from '@/api/arInvoice'
import { useDict } from '@/composables/useDict'
import { exportCsv } from '@/utils/download'

const dict = useDict('invoiceStatus')

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined, overdueOnly: false })

async function getList() {
  loading.value = true
  try {
    const res = await listArInvoice(query)
    rows.value = res.rows || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('应收发票加载失败')
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNum = 1
  getList()
}

function handleReset() {
  query.keyword = ''
  query.status = undefined
  query.overdueOnly = false
  handleQuery()
}

function balanceOf(row) {
  return Number(row.amount || 0) - Number(row.receivedAmount || 0)
}

function money(v) {
  return Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 表格合计行：只合计金额类列
function summaryMethod({ columns, data }) {
  return columns.map((col, index) => {
    if (index === 0) return '本页合计'
    if (['amount', 'receivedAmount'].includes(col.property)) {
      const sum = data.reduce((s, r) => s + Number(r[col.property] || 0), 0)
      return money(sum)
    }
    if (col.label === '余额(元)') {
      return money(data.reduce((s, r) => s + balanceOf(r), 0))
    }
    return ''
  })
}

// 导出列定义（供 TODO V22-2 使用）
const columns = [
  { label: '发票号', prop: 'invoiceNo' },
  { label: '客户', prop: 'customerName' },
  { label: '开票日', prop: 'invoiceDate' },
  { label: '到期日', prop: 'dueDate' },
  { label: '应收', prop: 'amount' },
  { label: '已收', prop: 'receivedAmount' },
  { label: '状态', prop: 'status' },
  { label: '逾期天数', prop: 'overdueDays' }
]

function handleExport() {
  // TODO V22-2
  const today = new Date().toISOString().slice(0, 10)
  exportCsv(rows.value, columns, '应收账龄_' + today)
}

onMounted(getList)
</script>

<style scoped>
.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.text-muted {
  color: #c0c4cc;
}
</style>
