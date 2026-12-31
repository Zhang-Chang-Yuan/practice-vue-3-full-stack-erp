<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">经营工作台</h3>
      <p class="page-desc">
        数据口径：销售金额/订单数取近 12 个月；应收余额与逾期取全部未收发票；生产完成率 = 累计完工 / 累计计划。
      </p>

      <!-- KPI 卡片区 -->
      <div class="stat-grid" v-loading="loading">
        <StatCard label="销售金额" :value="kpi.salesAmount" unit="元" :precision="2" icon="Money" />
        <StatCard label="订单数" :value="kpi.orderCount" unit="单" icon="Document" />
        <StatCard label="应收余额" :value="kpi.arOutstanding" unit="元" :precision="2" icon="Wallet" />
        <StatCard label="生产完成率" :value="kpi.productionRate" unit="%" :precision="1" icon="SetUp">
          <span>在制工单 {{ kpi.runningWorkOrders ?? '--' }} 张</span>
        </StatCard>
      </div>

      <!-- 图表区 -->
      <div class="chart-grid">
        <div class="chart-box">
          <div class="chart-title">
            近 6 个月销售趋势
            <span class="chart-sub">单位：元</span>
          </div>
          <BaseChart :option="trendOption" :height="300" />
        </div>

        <div class="chart-box">
          <div class="chart-title">工单状态分布</div>
          <BaseChart :option="statusOption" :height="300" />
        </div>
      </div>

      <el-alert
        class="todo-hint"
        type="info"
        :closable="false"
        show-icon
        title="本页对应题目：V01（数字格式化）、V20（图表组件）、V21（并行取数 + 错误兜底）"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import StatCard from '@/components/StatCard/index.vue'
import BaseChart from '@/components/BaseChart/index.vue'
import { getKpi, getSalesTrend, getWorkOrderStatus } from '@/api/bi'

const loading = ref(false)
const kpi = ref({})
const trend = ref([])
const workOrderStatus = ref([])

/**
 * 并行取数 + 错误兜底：
 * - 三个接口同时发出，用 Promise.allSettled，任一接口失败不影响其它两块展示
 * - 业务 code !== 200 也算失败；失败时保留上一次数据，不清空成 0
 * - 汇总失败项，用 ElMessage 明确指出哪块没拿到；loading 在 finally 关闭
 */
async function loadData() {
  loading.value = true
  try {
    const [kpiResult, trendResult, statusResult] = await Promise.allSettled([
      getKpi(),
      getSalesTrend(),
      getWorkOrderStatus()
    ])
    const failed = []

    const kpiOk = kpiResult.status === 'fulfilled' && kpiResult.value?.code === 200
    if (kpiOk) {
      kpi.value = kpiResult.value.data || {}
    } else {
      failed.push('KPI 指标')
    }

    const trendOk = trendResult.status === 'fulfilled' && trendResult.value?.code === 200
    if (trendOk) {
      trend.value = trendResult.value.data || []
    } else {
      failed.push('销售趋势')
    }

    const statusOk = statusResult.status === 'fulfilled' && statusResult.value?.code === 200
    if (statusOk) {
      workOrderStatus.value = statusResult.value.data || []
    } else {
      failed.push('工单状态')
    }

    if (failed.length) {
      ElMessage.error('看板数据加载失败：' + failed.join('、'))
    }
  } finally {
    loading.value = false
  }
}

// 折线图配置（真正渲染还需要完成 V20 的 BaseChart）
const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 60, right: 20, top: 30, bottom: 40 },
  xAxis: { type: 'category', data: trend.value.map((i) => i.month) },
  yAxis: { type: 'value' },
  series: [
    {
      name: '销售额',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.15 },
      data: trend.value.map((i) => Number(i.amount))
    }
  ]
}))

// 饼图配置
const statusOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [
    {
      name: '工单状态',
      type: 'pie',
      radius: ['40%', '65%'],
      data: workOrderStatus.value.map((i) => ({ name: i.status, value: Number(i.count) }))
    }
  ]
}))

onMounted(loadData)
</script>

<style scoped>
.chart-box {
  background: #fff;
  border-radius: 6px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-sub {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}
</style>
