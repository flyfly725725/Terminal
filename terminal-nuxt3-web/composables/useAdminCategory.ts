import { useHttp } from '~/composables/useHttp'

export const getCategoryPageList = (data: any) => {
  return useHttp().post('/admin/category/list', data)
}

export const deleteCategory = (data: any) => {
  return useHttp().post('/admin/category/delete', data)
}

export const addCategory = (data: any) => {
  return useHttp().post('/admin/category/add', data)
}

export const updateCategory = (data: any) => {
  return useHttp().post('/admin/category/update', data)
}

export const getCategorySelectList = () => {
  return useHttp().post('/admin/category/select/list')
}
