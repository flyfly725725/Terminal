import { useHttp } from '~/composables/useHttp'

export const getFriendLinkList = (data?: any) => {
  return useHttp().post('/friendLink/list', data)
}

export const submitFriendLink = (data?: any) => {
  return useHttp().post('/friendLink/addLink', data)
}
