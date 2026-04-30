import { useHttp } from '~/composables/useHttp'

export const getArticlePageList = (data: any) => {
  return useHttp().post('/article/list', data)
}

export const getArticleDetail = (articleId: number) => {
  return useHttp().post('/article/detail', { articleId })
}

export const getUserInfo = () => {
  return useHttp().post('/admin/user/info')
}

export const login = (username: string, password: string) => {
  return useHttp().post('/login', { username, password })
}

export const updateAdminPassword = (data: any) => {
  return useHttp().post('/admin/password/update', data)
}
