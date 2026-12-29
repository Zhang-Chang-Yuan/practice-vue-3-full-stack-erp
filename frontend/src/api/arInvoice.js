import request from '@/utils/request'

// 应收发票列表：params = { pageNum, pageSize, keyword, status, overdueOnly }
export function listArInvoice(params) {
  return request({
    url: '/arInvoice/list',
    method: 'get',
    params
  })
}
