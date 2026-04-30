import { useHttp } from '~/composables/useHttp'

export const getBaseStatisticsInfo = () => {
  return useHttp().post('/admin/dashboard/statistics')
}

export const getPublishArticleStatisticsInfo = () => {
  return useHttp().post('/admin/dashboard/publishArticle/statistics')
}

export const getArticlePVStatisticsInfo = () => {
  return useHttp().post('/admin/dashboard/pv/statistics')
}

export const getCategoryDistributionInfo = () => {
  return useHttp().post('/admin/dashboard/category')
}

export const getTagDistributionInfo = () => {
  return useHttp().post('/admin/dashboard/tag')
}
