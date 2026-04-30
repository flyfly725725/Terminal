import { useHttp } from '~/composables/useHttp'

export const getCategoryList = (data?: any) => {
  return useHttp().post('/category/list', data)
}

export const getCategoryArticlePageList = (data: any) => {
  return useHttp().post('/category/article/list', data)
}
