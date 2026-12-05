import axios from '@/axios'

export function webLogin(email, password) {
  return axios.post('/auth/login', { email, password })
}

export function webRegister(email, code, password) {
  return axios.post('/auth/register', { email, code, password })
}

export function sendWebVerificationCode(email) {
  return axios.post('/auth/code/send', { email })
}

/**
 * 向已注册邮箱发送忘记密码重置验证码。
 */
export function sendWebResetPasswordCode(email) {
  return axios.post('/auth/password/code/send', { email })
}

/**
 * 提交邮箱、验证码和新密码完成前台密码重置。
 */
export function webResetPassword(email, code, password) {
  return axios.post('/auth/password/reset', { email, code, password })
}

export function getWebUserInfo(options = {}) {
  return axios.post('/user/info', null, options)
}

export function webLogout() {
  return axios.post('/auth/logout', null, { skipAuthRedirect: true })
}
