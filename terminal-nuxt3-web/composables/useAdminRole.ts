import { useHttp } from '~/composables/useHttp'

export const getAdminRolePageList = (data: any) => {
  return useHttp().post('/admin/role/list', data)
}

export const addAdminRole = (data: any) => {
  return useHttp().post('/admin/role/add', data)
}

export const updateAdminRole = (data: any) => {
  return useHttp().post('/admin/role/update', data)
}

export const deleteAdminRole = (id: string | number) => {
  return useHttp().post('/admin/role/delete', { id })
}
