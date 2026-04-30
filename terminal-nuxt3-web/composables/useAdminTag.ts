import { useHttp } from '~/composables/useHttp'

export const getTagPageList = (data: any) => {
  return useHttp().post('/admin/tag/list', data)
}

export const deleteTag = (data: any) => {
  return useHttp().post('/admin/tag/delete', data)
}

export const addTag = (data: any) => {
  return useHttp().post('/admin/tag/add', data)
}

export const updateTag = (data: any) => {
  return useHttp().post('/admin/tag/update', data)
}

export const searchTags = (name: string) => {
  return useHttp().post('/admin/tag/search', { name })
}

export const getTagSelectList = () => {
  return useHttp().post('/admin/tag/select/list')
}
