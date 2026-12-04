import axios from '@/axios'

export function updateArticleLike(articleId, isLiked, options) {
  return axios.post('/article/like/update', { articleId, isLiked }, options)
}

export function updateArticleFavorite(articleId, isFavorited, options) {
  return axios.post('/article/favorite/update', { articleId, isFavorited }, options)
}
