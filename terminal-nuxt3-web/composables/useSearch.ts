import { useHttp } from '~/composables/useHttp'

export const getArticleSearchPageList = (data: any) => {
  return useHttp().post('/article/search/list', data)
}

export const getStatisticsInfo = () => {
  return useHttp().post('/statistics/info')
}

export const getArchiveList = (data: any = { current: 1, size: 100 }) => {
  return useHttp().post('/archive/list', data)
}
