import { useHttp } from '~/composables/useHttp'

export const getCreatorWikiPageList = (data: any) => {
  return useHttp().post('/creator/wiki/list', data)
}

export const addCreatorWiki = (data: any) => {
  return useHttp().post('/creator/wiki/add', data)
}

export const updateCreatorWiki = (data: any) => {
  return useHttp().post('/creator/wiki/update', data)
}

export const deleteCreatorWiki = (id: string | number) => {
  return useHttp().post('/creator/wiki/delete', { id })
}

export const updateCreatorWikiPublishStatus = (id: string | number, isPublish: boolean) => {
  return useHttp().post('/creator/wiki/isPublish/update', { id, isPublish })
}

export const getCreatorWikiCatalogList = (id: string | number) => {
  return useHttp().post('/creator/wiki/catalog/list', { id })
}

export const updateCreatorWikiCatalog = (id: string | number, catalogs: any[]) => {
  return useHttp().post('/creator/wiki/catalog/update', { id, catalogs })
}
