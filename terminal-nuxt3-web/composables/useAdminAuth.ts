import { useHttp } from '~/composables/useHttp'

export const adminLogin = (username: string, password: string) => {
  return useHttp().post('/admin/auth/login', { username, password })
}

export const getAdminUserInfo = () => {
  return useHttp().post('/admin/user/info')
}

export const adminLogout = () => {
  return useHttp().post('/admin/auth/logout')
}

export const updateAdminPassword = (data: any) => {
  return useHttp().post('/admin/auth/password/update', data)
}
