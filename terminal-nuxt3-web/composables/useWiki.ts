import { useHttp } from '~/composables/useHttp'

export const getWikiList = (data: any = {}) => {
  return useHttp().post('/wiki/list', data)
}

export const getWikiArticlePreNext = (data: any) => {
  return useHttp().post('/wiki/article/preNext', data)
}

export const getWikiCatalogs = (id: number | string) => {
  return useHttp().post('/wiki/catalog/list', { id })
}
