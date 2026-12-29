<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">生产工单</h3>
      <p class="page-desc">对应题目：V05（加载态与空态）、V10（进度条与状态标签）、V23（权限按钮）</p>

      <el-form :inline="true" class="toolbar" @submit.prevent>
        <el-form-item label="工单">
          <el-input v-model="query.keyword" placeholder="工单号 / 物料" clearable style="width: 200px" @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="车间">
          <el-select v-model="query.workshop" placeholder="全部" clearable style="width: 150px" @change="handleQuery">
            <el-option v-for="w in WORKSHOPS" :key="w" :label="w" :value="w" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px" @change="handleQuery">
            <el-option v-for="d in dict.options.value" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!--
        TODO V05：加载态与空态
          1) 表格加 v-loading="loading"（现在没有，数据加载期间是一片空白）
          2) 数据为空时不要只显示「暂无数据」四个小字：
             用 <template #empty><el-empty description="没有符合条件的工单" :image-size="80" /></template>
          3) 再顺手把「查询中…」期间的按钮禁用掉（:loading），避免连点
      -->
      <el-table :data="rows" border stripe>
        <el-table-column prop="orderNo" label="工单号" width="150" />
        <el-table-column prop="materialName" label="产出物料" min-width="180" show-overflow-tooltip />
        <el-table-column prop="workshop" label="车间" width="120" />
        <el-table-column prop="planQty" label="计划数" width="90" align="right" />
        <el-table-column prop="doneQty" label="完工数" width="90" align="right" />

        <!--
          TODO V10：进度列
            要求：
              - 用 el-progress 展示 doneQty / planQty 的百分比（:percentage 要取整、不能超过 100）
              - 有文字：:text-inside 或 :format="p => p + '%'"，自己定
              - 颜色：100% 用 success 状态，< 30% 用 exception，其余默认
              - 旁边再放一个状态 el-tag，颜色用 dict.typeOf(row.status)
            验收：已完工的工单进度条满格变绿；计划 500 完工 60 的工单显示 12%
        -->
        <el-table-column label="生产进度" min-width="200">
          <template #default="{ row }">
            <span class="progress-placeholder">{{ row.doneQty }} / {{ row.planQty }}（TODO V10）</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="dict.typeOf(row.status)" size="small">{{ dict.labelOf(row.status) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="planStart" label="计划开工" width="110" />
        <el-table-column prop="planEnd" label="计划完工" width="110" />

        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-hasPermi="['mes:workOrder:report']" link type="primary" @click="openReport(row)">报工</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination v-model:page="query.pageNum" v-model:limit="query.pageSize" :total="total" @pagination="getList" />
    </div>

    <!-- 报工弹窗（已实现，供你参考 v-model / 数字校验的写法） -->
    <el-dialog v-model="reportVisible" title="生产报工" width="420px">
      <el-form label-width="90px">
        <el-form-item label="工单号">{{ reportForm.orderNo }}</el-form-item>
        <el-form-item label="计划数量">{{ reportForm.planQty }}</el-form-item>
        <el-form-item label="累计完工">
          <el-input-number v-model="reportForm.doneQty" :min="0" :max="reportForm.planQty" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" :loading="reporting" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Pagination from '@/components/Pagination/index.vue'
import { listWorkOrder, reportWorkOrder } from '@/api/workOrder'
import { useDict } from '@/composables/useDict'

const WORKSHOPS = ['总装一车间', '总装二车间', '机加车间', '电装车间']
const dict = useDict('workOrderStatus')

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', workshop: undefined, status: undefined })

async function getList() {
  loading.value = true
  try {
    const res = await listWorkOrder(query)
    rows.value = res.rows || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('工单加载失败')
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
  query.workshop = undefined
  query.status = undefined
  handleQuery()
}

// ---- 报工 ----
const reportVisible = ref(false)
const reporting = ref(false)
const reportForm = reactive({ id: null, orderNo: '', planQty: 0, doneQty: 0 })

function openReport(row) {
  Object.assign(reportForm, { id: row.id, orderNo: row.orderNo, planQty: row.planQty, doneQty: row.doneQty })
  reportVisible.value = true
}

async function submitReport() {
  reporting.value = true
  try {
    await reportWorkOrder(reportForm.id, reportForm.doneQty)
    ElMessage.success('报工成功')
    reportVisible.value = false
    getList()
  } catch (e) {
    ElMessage.error(e?.message || '报工失败')
  } finally {
    reporting.value = false
  }
}

onMounted(getList)
</script>

<style scoped>
.progress-placeholder {
  color: #909399;
  font-size: 12px;
}
</style>
