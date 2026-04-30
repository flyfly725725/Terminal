import { useHttp } from '~/composables/useHttp'

export const getWikiList = (data?: any) => {
  return useHttp().post('/wiki/list', data)
}

export const getWikiDetail = (wikiId: number) => {
  return useHttp().post('/wiki/detail', { wikiId })
}
