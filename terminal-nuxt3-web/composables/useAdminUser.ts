import { useHttp } from '~/composables/useHttp'

export const getAdminUserPageList = (data: any) => {
  return useHttp().post('/admin/user/list', data)
}

export const addAdminUser = (data: any) => {
  return useHttp().post('/admin/user/add', data)
}

export const updateAdminUser = (data: any) => {
  return useHttp().post('/admin/user/update', data)
}

export const deleteAdminUser = (uuid: string) => {
  return useHttp().post('/admin/user/delete', { uuid })
}

export const updateAdminUserState = (uuid: string, state: number) => {
  return useHttp().post('/admin/user/state/update', { uuid, state })
}

export const assignAdminUserRole = (userUuid: string, roleKeys: string[]) => {
  return useHttp().post('/admin/role/assign', { userUuid, roleKeys })
}
