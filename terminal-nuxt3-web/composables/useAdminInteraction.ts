import { useHttp } from '~/composables/useHttp'

export const getAdminInteractionOverview = () => {
  return useHttp().post('/admin/interaction/overview')
}

export const getAdminCommentPageList = (data: any) => {
  return useHttp().post('/admin/interaction/comment/list', data)
}

export const updateAdminCommentStatus = (id: string | number, status: number) => {
  return useHttp().post('/admin/interaction/comment/status/update', { id, status })
}

export const deleteAdminComment = (id: string | number) => {
  return useHttp().post('/admin/interaction/comment/delete', { id })
}

export const getAdminLikePageList = (data: any) => {
  return useHttp().post('/admin/interaction/like/list', data)
}

export const getAdminFavoritePageList = (data: any) => {
  return useHttp().post('/admin/interaction/favorite/list', data)
}
