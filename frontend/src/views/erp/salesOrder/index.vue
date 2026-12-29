<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">销售订单</h3>
      <p class="page-desc">对应题目：V03（本页合计）、V14（详情页跳转）、V15（查询参数与分页）</p>

      <el-form :inline="true" class="toolbar" @submit.prevent>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="订单号 / 客户名称" clearable style="width: 220px" @keyup.enter="handleQuery" />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px" @change="handleQuery">
            <el-option v-for="d in orderDict.options.value" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="下单日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
            @change="handleQuery"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="rows" v-loading="loading" border stripe @row-dblclick="goDetail">
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column prop="customerName" label="客户" min-width="160" show-overflow-tooltip />
        <el-table-column prop="orderDate" label="下单日期" width="120" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderDict.typeOf(row.status)" size="small">{{ orderDict.labelOf(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额(元)" width="150" align="right">
          <template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column prop="salesman" label="业务员" width="100" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="order-footer">
        <span>共 {{ total }} 条</span>
        <span class="page-total">本页合计：{{ pageTotal }}</span>
      </div>

      <Pagination v-model:page="query.pageNum" v-model:limit="query.pageSize" :total="total" @pagination="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import { listSalesOrder } from '@/api/salesOrder'
import { useDict } from '@/composables/useDict'

const router = useRouter()
const orderDict = useDict('orderStatus')

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const dateRange = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: undefined
})

/**
 * TODO V15：把查询条件真正带给后端
 *   1) params = { pageNum, pageSize }
 *   2) keyword / status 有值才带
 *   3) dateRange 是 ['2026-01-01', '2026-06-30'] 这种数组，拆成 beginDate / endDate
 *   4) 日期控件清空时 dateRange 为 null，注意判空
 *   验收：选状态「已完成」+ 日期 2026-10-01~2026-10-31 → 表格只剩该区间的已完成订单，total 跟着变
 */
async function loadData() {
  loading.value = true
  try {
    const res = await listSalesOrder({ pageNum: query.pageNum, pageSize: query.pageSize })
    rows.value = res.rows || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('订单列表加载失败')
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.keyword = ''
  query.status = undefined
  dateRange.value = []
  handleQuery()
}

/**
 * TODO V03：本页合计
 *   把当前页所有订单的 totalAmount 加起来，输出「¥ 1,234,567.89」这种格式
 *   提示：
 *     - 用 computed 包起来，rows 变化自动重算
 *     - reduce 时注意 totalAmount 可能是字符串（后端 BigDecimal 序列化成数字，但别假设）
 *     - 没有数据时显示 ¥ 0.00
 */
const pageTotal = computed(() => {
  return '¥ 0.00'
})

function formatMoney(v) {
  const n = Number(v || 0)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function goDetail(row) {
  router.push({ name: 'SalesOrderDetail', params: { id: row.id } })
}

onMounted(loadData)
</script>

<style scoped>
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 2px 0;
  font-size: 13px;
  color: #606266;
}

.page-total {
  font-weight: 600;
  color: #303133;
}
</style>
