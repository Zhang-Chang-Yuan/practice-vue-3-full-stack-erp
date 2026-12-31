import request from '@/utils/request'

// 客户列表（分页）：params = { pageNum, pageSize, name, industry, status }
export function listCustomer(params) {
  return request({
    url: '/customer/list',
    method: 'get',
    params
  })
}

// 客户详情
export function getCustomer(id) {
  return request({
    url: `/customer/${id}`,
    method: 'get'
  })
}

// 新增客户
export function addCustomer(data) {
  return request({
    url: '/customer',
    method: 'post',
    data
  })
}

// 修改客户
export function updateCustomer(data) {
  return request({
    url: '/customer',
    method: 'put',
    data
  })
}

// 删除客户
export function delCustomer(id) {
  return request({
    url: `/customer/${id}`,
    method: 'delete'
  })
}
