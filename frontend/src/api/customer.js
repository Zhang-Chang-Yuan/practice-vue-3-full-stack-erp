import request from '@/utils/request'

// 客户列表（分页）：params = { pageNum, pageSize, name, industry, status }
export function listCustomer(params) {
  return request({
    url: '/customer/list',
    method: 'get',
    params
  })
}

// TODO V12：照着 listCustomer 的写法，补全下面 4 个方法
//   getCustomer(id)       → GET    /customer/{id}
//   addCustomer(data)     → POST   /customer
//   updateCustomer(data)  → PUT    /customer
//   delCustomer(id)       → DELETE /customer/{id}
// 注意：路径里的 id 用模板字符串拼，例如 `/customer/${id}`

export function getCustomer(id) {
  return Promise.reject(new Error('TODO V12：getCustomer 未实现'))
}

export function addCustomer(data) {
  return Promise.reject(new Error('TODO V12：addCustomer 未实现'))
}

export function updateCustomer(data) {
  return Promise.reject(new Error('TODO V12：updateCustomer 未实现'))
}

export function delCustomer(id) {
  return Promise.reject(new Error('TODO V12：delCustomer 未实现'))
}
