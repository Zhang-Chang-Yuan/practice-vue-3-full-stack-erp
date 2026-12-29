import request from '@/utils/request'

// 工单列表：params = { pageNum, pageSize, keyword, status, workshop }
export function listWorkOrder(params) {
  return request({
    url: '/workOrder/list',
    method: 'get',
    params
  })
}

// 报工：doneQty 为累计完工数量
export function reportWorkOrder(id, doneQty) {
  return request({
    url: `/workOrder/${id}/progress`,
    method: 'patch',
    data: { doneQty }
  })
}
