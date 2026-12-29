<template>
  <div class="page-container">
    <div class="page-card">
      <div class="detail-head">
        <div>
          <h3 class="page-title">销售订单详情</h3>
          <p class="page-desc">对应题目：V14（路由传参 + 详情加载）。路由：/erp/salesOrder/detail/:id</p>
        </div>
        <el-button icon="Back" @click="goBack">返回列表</el-button>
      </div>

      <el-alert
        class="todo-hint"
        type="info"
        :closable="false"
        show-icon
        title="TODO V14：还没写取数逻辑，所以下面没有数据"
      />

      <!--
        TODO V14 要求（一共 3 步）：
          1) 用 useRoute() 拿到 route.params.id（注意是字符串，转成数字再传）
          2) 调 getSalesOrder(id)，把返回的 { order, items } 分别存进 order / items
          3) 页面用 el-descriptions 展示抬头（订单号/客户/下单日期/状态/业务员/金额），
             用 el-table 展示行项目（物料、数量、单价、行金额），并算一个「行金额合计」
        验收：列表双击任意一行 → 详情页抬头和明细都对得上；浏览器刷新后仍能加载
              （提示：刷新还能用，说明你用的是路由参数而不是上一个页面传的值）
      -->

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

      <el-table v-if="items.length" :data="items" border stripe style="margin-top: 16px">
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

      <el-empty v-else description="暂无明细（完成 TODO V14 后出现）" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSalesOrder } from '@/api/salesOrder'
import { useDict } from '@/composables/useDict'

const route = useRoute()
const router = useRouter()
const dict = useDict('orderStatus')

const order = ref(null)
const items = ref([])

const itemTotal = computed(() => items.value.reduce((sum, i) => sum + Number(i.amount || 0), 0))

async function loadDetail() {
  // TODO V14：拿 route.params.id → 调 getSalesOrder → 赋值 order / items
  //   建议加个 loading 态；订单不存在时后端返回 code=500 + msg，用 ElMessage.error 提示
  ElMessage.info('TODO V14：详情加载还没写，id = ' + route.params.id)
}

function money(v) {
  return Number(v || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function goBack() {
  router.push({ name: 'SalesOrder' })
}

onMounted(loadDetail)
</script>

<style scoped>
.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
</style>
