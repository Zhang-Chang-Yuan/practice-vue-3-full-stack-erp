import request from '@/utils/request'

// 销售订单列表：params = { pageNum, pageSize, keyword, status, beginDate, endDate }
export function listSalesOrder(params) {
  return request({
    url: '/salesOrder/list',
    method: 'get',
    params
  })
}

// 订单详情（抬头 + 行项目）：data = { order: {...}, items: [...] }
export function getSalesOrder(id) {
  return request({
    url: `/salesOrder/${id}`,
    method: 'get'
  })
}

// 新建订单
export function addSalesOrder(data) {
  return request({
    url: '/salesOrder',
    method: 'post',
    data
  })
}

// 改状态：status ∈ 待审核/已审核/部分发货/已完成/已取消
export function changeOrderStatus(id, status) {
  return request({
    url: `/salesOrder/${id}/status`,
    method: 'patch',
    data: { status }
  })
}
