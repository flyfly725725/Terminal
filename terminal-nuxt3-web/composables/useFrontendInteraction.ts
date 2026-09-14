import { useHttp } from '~/composables/useHttp'

export const updateArticleLike = (articleId: number, isLiked: boolean) => {
  return useHttp().post('/article/like/update', { articleId, isLiked })
}

export const updateArticleFavorite = (articleId: number, isFavorited: boolean) => {
  return useHttp().post('/article/favorite/update', { articleId, isFavorited })
}

export const getCommentPageList = (data: any) => {
  return useHttp().post('/comment/list', data)
}

export const getCommentReplyPageList = (data: any) => {
  return useHttp().post('/comment/reply/list', data)
}

export const addComment = (articleId: number, content: string, parentId: number | null = null) => {
  return useHttp().post('/comment/add', { articleId, content, parentId })
}

export const deleteComment = (id: number) => {
  return useHttp().post('/comment/delete', { id })
}

export const getMyLikePageList = (data: any) => {
  return useHttp().post('/user/interaction/like/list', data)
}

export const getMyFavoritePageList = (data: any) => {
  return useHttp().post('/user/interaction/favorite/list', data)
}

export const getMyCommentPageList = (data: any) => {
  return useHttp().post('/user/interaction/comment/list', data)
}
