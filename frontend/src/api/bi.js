import request from '@/utils/request'

// 首页 KPI：{ salesAmount, orderCount, arOutstanding, overdueAmount, productionRate, runningWorkOrders }
export function getKpi() {
  return request({ url: '/bi/kpi', method: 'get' })
}

// 近 N 个月销售趋势：[{ month, amount }]
export function getSalesTrend(months = 6) {
  return request({ url: '/bi/salesTrend', method: 'get', params: { months } })
}

// 客户销售额 TOP N：[{ customerName, amount }]
export function getTopCustomers(limit = 5) {
  return request({ url: '/bi/topCustomers', method: 'get', params: { limit } })
}

// 物料分类销售占比：[{ category, amount }]
export function getCategoryShare() {
  return request({ url: '/bi/categoryShare', method: 'get' })
}

// 工单状态分布：[{ status, count }]
export function getWorkOrderStatus() {
  return request({ url: '/bi/workOrderStatus', method: 'get' })
}

// 应收账龄分档：[{ bucket, count, amount }]
export function getAging() {
  return request({ url: '/bi/aging', method: 'get' })
}
