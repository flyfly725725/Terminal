import axios from '@/axios'

export function getCreatorInteractionOverview() {
  return axios.post('/creator/interaction/overview')
}

export function getCreatorCommentPageList(data) {
  return axios.post('/creator/interaction/comment/list', data)
}

export function updateCreatorCommentStatus(id, status) {
  return axios.post('/creator/interaction/comment/status/update', { id, status })
}

export function getCreatorLikePageList(data) {
  return axios.post('/creator/interaction/like/list', data)
}

export function getCreatorFavoritePageList(data) {
  return axios.post('/creator/interaction/favorite/list', data)
}
