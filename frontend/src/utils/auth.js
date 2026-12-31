const TOKEN_KEY = 'erp-practice-token'
const NICKNAME_KEY = 'erp-practice-nickname'
const ROLE_KEY = 'erp-practice-role'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

export function getNickname() {
  return localStorage.getItem(NICKNAME_KEY) || ''
}

export function setNickname(nickname) {
  localStorage.setItem(NICKNAME_KEY, nickname)
}

export function removeNickname() {
  localStorage.removeItem(NICKNAME_KEY)
}

export function getRole() {
  return localStorage.getItem(ROLE_KEY) || ''
}

export function setRole(role) {
  localStorage.setItem(ROLE_KEY, role)
}

export function removeRole() {
  localStorage.removeItem(ROLE_KEY)
}
