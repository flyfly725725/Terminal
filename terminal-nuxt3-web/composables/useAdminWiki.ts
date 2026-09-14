import { useHttp } from '~/composables/useHttp'

export const getWikiPageList = (data: any) => {
  return useHttp().post('/admin/wiki/list', data)
}

export const deleteWiki = (data: any) => {
  return useHttp().post('/admin/wiki/delete', data)
}

export const addWiki = (data: any) => {
  return useHttp().post('/admin/wiki/add', data)
}

export const updateWiki = (data: any) => {
  return useHttp().post('/admin/wiki/update', data)
}

export const updateWikiIsTop = (data: any) => {
  return useHttp().post('/admin/wiki/isTop/update', data)
}

export const updateWikiIsPublish = (data: any) => {
  return useHttp().post('/admin/wiki/isPublish/update', data)
}

export const getAdminWikiCatalogs = (data: any) => {
  return useHttp().post('/admin/wiki/catalog/list', data)
}

export const updateWikiCatalogs = (data: any) => {
  return useHttp().post('/admin/wiki/catalog/update', data)
}
