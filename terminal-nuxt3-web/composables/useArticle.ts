import { useHttp } from '~/composables/useHttp'

export const getArticlePageList = (data: any) => {
  return useHttp().post('/article/list', data)
}

export const getArticleDetail = (articleId: number) => {
  return useHttp().post('/article/detail', { articleId })
}
