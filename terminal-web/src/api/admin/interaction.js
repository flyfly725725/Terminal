import axios from '@/axios'

export function getAdminInteractionOverview() {
  return axios.post('/admin/interaction/overview')
}

export function getAdminCommentPageList(data) {
  return axios.post('/admin/interaction/comment/list', data)
}

export function updateAdminCommentStatus(id, status) {
  return axios.post('/admin/interaction/comment/status/update', { id, status })
}

export function deleteAdminComment(id) {
  return axios.post('/admin/interaction/comment/delete', { id })
}

export function getAdminLikePageList(data) {
  return axios.post('/admin/interaction/like/list', data)
}

export function getAdminFavoritePageList(data) {
  return axios.post('/admin/interaction/favorite/list', data)
}
