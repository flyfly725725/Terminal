import { request } from '@/utils/request'

/**
 * 更新文章点赞状态并获取服务端确认后的计数。
 */
export function updateArticleLike(articleId, isLiked) {
  return request('/article/like/update', { articleId: Number(articleId), isLiked })
}

/**
 * 更新文章收藏状态并获取服务端确认后的计数。
 */
export function updateArticleFavorite(articleId, isFavorited) {
  return request('/article/favorite/update', { articleId: Number(articleId), isFavorited })
}
