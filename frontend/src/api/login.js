import request from '@/utils/request'

// 登录：{ username, password } → { token, nickname, role }
export function login(data) {
  return request({
    url: '/login',
    method: 'post',
    data
  })
}
