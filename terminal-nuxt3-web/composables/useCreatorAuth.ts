import { useHttp } from '~/composables/useHttp'

export const creatorLogin = (username: string, password: string) => {
  return useHttp().post('/admin/auth/login', { username, password })
}

export const getCreatorUserInfo = () => {
  return useHttp().post('/creator/user/info')
}

export const creatorLogout = () => {
  return useHttp().post('/admin/auth/logout')
}

export const updateCreatorInfo = (data: any) => {
  return useHttp().post('/creator/user/update', data)
}

export const uploadCreatorAvatar = (data: FormData) => {
  return useHttp().post('/creator/user/avatar/upload', data)
}

export const sendCreatorEmailChangeCode = (email: string) => {
  return useHttp().post('/creator/user/email/code/send', { email })
}

export const updateCreatorPassword = (data: any) => {
  return useHttp().post('/creator/user/password/update', data)
}
