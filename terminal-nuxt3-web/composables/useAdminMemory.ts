import { useHttp } from '~/composables/useHttp'

export const getAdminMemoryPageList = (data: any) => {
  return useHttp().post('/admin/memory/list', data)
}

export const getAdminMemoryDetail = (id: string | number) => {
  return useHttp().post('/admin/memory/detail', { id })
}

export const addAdminMemory = (data: any) => {
  return useHttp().post('/admin/memory/add', data)
}

export const updateAdminMemory = (data: any) => {
  return useHttp().post('/admin/memory/update', data)
}

export const deleteAdminMemory = (id: string | number) => {
  return useHttp().post('/admin/memory/delete', { id })
}
