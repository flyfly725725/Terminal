import { useHttp } from '~/composables/useHttp'

export const getFriendLinkPageList = (data: any) => {
  return useHttp().post('/admin/Link/list', data)
}

export const deleteFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/delete', data)
}

export const addAdminFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/addLink', data)
}

export const updateFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/update', data)
}

export const auditFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/audit', data)
}
