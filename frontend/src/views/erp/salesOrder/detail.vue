<template>
  <div class="page-container">
    <div class="page-card" v-loading="loading">
      <div class="detail-head">
        <div>
          <h3 class="page-title">销售订单详情</h3>
          <p class="page-desc">对应题目：V14（路由传参 + 详情加载）。路由：/erp/salesOrder/detail/:id</p>
        </div>
        <el-button icon="Back" @click="goBack">返回列表</el-button>
      </div>

      <el-descriptions v-if="order" :column="3" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ order.customerName }}</el-descriptions-item>
        <el-descriptions-item label="下单日期">{{ order.orderDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="dict.typeOf(order.status)">{{ dict.labelOf(order.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="业务员">{{ order.salesman }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">{{ money(order.totalAmount) }} 元</el-descriptions-item>
      </el-descriptions>

      <template v-if="items.length">
        <el-table :data="items" border stripe style="margin-top: 16px">
          <el-table-column type="index" label="#" width="60" />
          <el-table-column prop="materialName" label="物料" min-width="200" />
          <el-table-column prop="qty" label="数量" width="110" align="right" />
          <el-table-column prop="price" label="单价(元)" width="130" align="right">
            <template #default="{ row }">{{ money(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="行金额(元)" width="150" align="right">
            <template #default="{ row }">{{ money(row.amount) }}</template>
          </el-table-column>
        </el-table>

        <div class="item-total">
          行金额合计：<span class="item-total-amount">{{ money(itemTotal) }} 元</span>
        </div>
      </template>

      <el-empty v-else :description="emptyText" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSalesOrder } from '@/api/salesOrder'
import { useDict } from '@/composables/useDict'

const route = useRoute()
const router = useRouter()
const dict = useDict('orderStatus')

const loading = ref(false)
const order = ref(null)
const items = ref([])

const itemTotal = computed(() => items.value.reduce((sum, i) => sum + Number(i.amount || 0), 0))

const emptyText = computed(() => {
  if (loading.value) return '加载中…'
  return order.value ? '暂无订单明细' : '订单不存在或加载失败'
})

async function loadDetail() {
  // route.params.id 是字符串，后端 @PathVariable Long 需要数字
  const id = Number(route.params.id)
  loading.value = true
  order.value = null
  items.value = []
  try {
    const res = await getSalesOrder(id)
    // 后端约定：业务失败时 HTTP 仍为 200，code=500，msg 为可读错误
    if (res.code !== 200) {
      ElMessage.error(res.msg || '订单加载失败')
      return
    }
    const data = res.data || {}
    order.value = data.order || null
    items.value = data.items || []
  } catch (e) {
    ElMessage.error(e?.response?.data?.msg || '订单详情加载失败')
  } finally {
    loading.value = false
  }
}

function money(v) {
  return Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function goBack() {
  router.push({ name: 'SalesOrder' })
}

// 同一路由只改 params.id 时组件会被复用，重新加载，避免停留在上一张单
watch(() => route.params.id, () => loadDetail())

onMounted(loadDetail)
</script>

<style scoped>
.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.item-total {
  margin-top: 12px;
  text-align: right;
  font-size: 13px;
  color: #606266;
}

.item-total-amount {
  font-weight: 600;
  color: #303133;
}
</style>
