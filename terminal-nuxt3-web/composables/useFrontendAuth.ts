import { useHttp } from '~/composables/useHttp'

export const webLogin = (email: string, password: string) => {
  return useHttp().post('/auth/login', { email, password })
}

export const webRegister = (email: string, code: string, password: string) => {
  return useHttp().post('/auth/register', { email, code, password })
}

export const sendWebVerificationCode = (email: string) => {
  return useHttp().post('/auth/code/send', { email })
}

export const getWebUserInfo = () => {
  return useHttp().post('/user/info')
}

export const webLogout = () => {
  return useHttp().post('/auth/logout')
}
