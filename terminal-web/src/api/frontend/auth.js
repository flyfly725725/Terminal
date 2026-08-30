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

export function getWebUserInfo(options = {}) {
  return axios.post('/user/info', null, options)
}

export function webLogout() {
  return axios.post('/auth/logout', null, { skipAuthRedirect: true })
}
