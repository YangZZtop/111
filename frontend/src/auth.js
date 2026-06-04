// 极简登录态管理：读者与管理员分别存储
export function setSession(user) {
  localStorage.setItem('token', user.token || '')
  localStorage.setItem('user', JSON.stringify(user))
}

export function getUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (e) {
    return null
  }
}

export function clearSession() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

export function isAdmin() {
  const u = getUser()
  return u && u.role === 'ADMIN'
}
