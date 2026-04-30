import { useHttp } from '~/composables/useHttp'

export const getFriendLinkPageList = (data: any) => {
  return useHttp().post('/admin/friendLink/list', data)
}

export const deleteFriendLink = (data: any) => {
  return useHttp().post('/admin/friendLink/delete', data)
}

export const addFriendLink = (data: any) => {
  return useHttp().post('/admin/friendLink/addLink', data)
}

export const updateFriendLink = (data: any) => {
  return useHttp().post('/admin/friendLink/updateLink', data)
}

export const auditFriendLink = (data: any) => {
  return useHttp().post('/admin/friendLink/audit', data)
}
