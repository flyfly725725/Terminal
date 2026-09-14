import { useHttp } from '~/composables/useHttp'

export const getCreatorInteractionOverview = () => {
  return useHttp().post('/creator/interaction/overview')
}

export const getCreatorCommentPageList = (data: any) => {
  return useHttp().post('/creator/interaction/comment/list', data)
}

export const updateCreatorCommentStatus = (id: string | number, status: number) => {
  return useHttp().post('/creator/interaction/comment/status/update', { id, status })
}

export const getCreatorLikePageList = (data: any) => {
  return useHttp().post('/creator/interaction/like/list', data)
}

export const getCreatorFavoritePageList = (data: any) => {
  return useHttp().post('/creator/interaction/favorite/list', data)
}
