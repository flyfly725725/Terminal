import axios from '@/axios'

export function updateArticleLike(articleId, isLiked) {
  return axios.post('/article/like/update', { articleId, isLiked })
}

export function updateArticleFavorite(articleId, isFavorited) {
  return axios.post('/article/favorite/update', { articleId, isFavorited })
}
