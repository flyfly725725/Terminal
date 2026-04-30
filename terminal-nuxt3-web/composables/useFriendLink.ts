import { useHttp } from '~/composables/useHttp'

export const getFriendLinkList = (data?: any) => {
  return useHttp().post('/friendLink/list', data)
}

export const addFriendLink = (data?: any) => {
  return useHttp().post('/friendLink/add', data)
}
