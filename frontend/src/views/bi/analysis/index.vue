<template>
  <div class="page-container">
    <div class="page-card">
      <h3 class="page-title">经营分析</h3>
      <p class="page-desc">
        对应题目：V16（useTable 组合式函数）、V20（BaseChart 图表封装）。图表没出来，先看这两题的 TODO 是否完成。
      </p>

      <div class="chart-grid">
        <div class="chart-box">
          <div class="chart-title">客户销售额 TOP 5</div>
          <BaseChart :option="topOption" :height="320" />
        </div>
        <div class="chart-box">
          <div class="chart-title">物料分类销售占比</div>
          <BaseChart :option="categoryOption" :height="320" />
        </div>
      </div>
    </div>

    <div class="page-card">
      <h4 class="section-title">应收发票明细</h4>
      <p class="page-desc">
        V16：这一段用了尚未实现的 useTable(composables/useTable.js)，所以表里没数据。
        写完后：查询 / 重置 / 分页 / 加载态都会自动生效，页面代码里一行 if 都不需要写。
      </p>

      <el-form :inline="true" class="toolbar" @submit.prevent>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="发票号 / 客户" clearable style="width: 220px" @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="invoiceNo" label="发票号" width="170" />
        <el-table-column prop="customerName" label="客户" min-width="150" />
        <el-table-column prop="invoiceDate" label="开票日" width="110" />
        <el-table-column prop="dueDate" label="到期日" width="110" />
        <el-table-column prop="amount" label="应收(元)" width="130" align="right" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="overdueDays" label="逾期天数" width="100" align="right" />
      </el-table>

      <Pagination
        v-model:page="query.pageNum"
        v-model:limit="query.pageSize"
        :total="total"
        @pagination="getList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import BaseChart from '@/components/BaseChart/index.vue'
import Pagination from '@/components/Pagination/index.vue'
import { getTopCustomers, getCategoryShare } from '@/api/bi'
import { listArInvoice } from '@/api/arInvoice'
import { useTable } from '@/composables/useTable'

// 图表数据（接口已接好，渲染依赖 V20）
const top = ref([])
const category = ref([])

const topOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 110, right: 30, top: 20, bottom: 30 },
  xAxis: { type: 'value' },
  yAxis: { type: 'category', data: top.value.map((i) => i.customerName).reverse() },
  series: [
    {
      type: 'bar',
      barWidth: 16,
      itemStyle: { color: '#409eff', borderRadius: [0, 4, 4, 0] },
      data: top.value.map((i) => Number(i.amount)).reverse()
    }
  ]
}))

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 元 ({d}%)' },
  legend: { bottom: 0 },
  series: [
    {
      type: 'pie',
      radius: ['35%', '60%'],
      data: category.value.map((i) => ({ name: i.category, value: Number(i.amount) }))
    }
  ]
}))

// 表格：TODO V16 的 useTable
const { loading, list, total, query, getList, handleQuery, resetQuery } = useTable(listArInvoice, { keyword: '' })

onMounted(async () => {
  getList()
  const [t, c] = await Promise.all([getTopCustomers(5), getCategoryShare()])
  top.value = t.data || []
  category.value = c.data || []
})
</script>

<style scoped>
.section-title {
  margin: 0 0 4px;
  font-size: 15px;
}

.chart-box {
  background: #fafafa;
  border: 1px dashed #e4e7ed;
  border-radius: 6px;
  padding: 12px;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}
</style>
