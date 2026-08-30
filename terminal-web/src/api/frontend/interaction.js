import axios from '@/axios'

export function updateArticleLike(articleId, isLiked) {
  return axios.post('/article/like/update', { articleId, isLiked })
}

export function updateArticleFavorite(articleId, isFavorited) {
  return axios.post('/article/favorite/update', { articleId, isFavorited })
}

export function getMyLikePageList(data) {
  return axios.post('/user/interaction/like/list', data)
}

export function getMyFavoritePageList(data) {
  return axios.post('/user/interaction/favorite/list', data)
}

export function getMyCommentPageList(data) {
  return axios.post('/user/interaction/comment/list', data)
}
