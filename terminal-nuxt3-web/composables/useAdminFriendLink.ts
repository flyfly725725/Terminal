import { useHttp } from '~/composables/useHttp'

export const getFriendLinkPageList = (data: any) => {
  return useHttp().post('/admin/Link/list', data)
}

export const deleteFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/delete', data)
}

export const addFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/addLink', data)
}

export const updateFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/updateLink', data)
}

export const auditFriendLink = (data: any) => {
  return useHttp().post('/admin/Link/audit', data)
}
