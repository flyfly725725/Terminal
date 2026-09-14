import { useHttp } from '~/composables/useHttp'

export const getAdminArticlePageList = (data: any) => {
  return useHttp().post('/admin/article/list', data)
}

export const deleteArticle = (data: any) => {
  return useHttp().post('/admin/article/delete', data)
}

export const publishArticle = (data: any) => {
  return useHttp().post('/admin/article/publish', data)
}

export const getAdminArticleDetail = (data: any) => {
  return useHttp().post('/admin/article/detail', data)
}

export const updateArticle = (data: any) => {
  return useHttp().post('/admin/article/update', data)
}

export const updateArticleIsTop = (data: any) => {
  return useHttp().post('/admin/article/isTop/update', data)
}

export const uploadArticleImage = (data: FormData) => {
  return useHttp().post('/admin/file/upload', data)
}
