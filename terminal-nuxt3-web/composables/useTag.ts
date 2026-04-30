import { useHttp } from '~/composables/useHttp'

export const getTagList = (data?: any) => {
  return useHttp().post('/tag/list', data)
}

export const getTagArticlePageList = (data: any) => {
  return useHttp().post('/tag/article/list', data)
}
