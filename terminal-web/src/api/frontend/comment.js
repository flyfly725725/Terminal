import axios from '@/axios'

/**
 * 获取通知目标评论在根评论与回复分页中的位置。
 */
export function getCommentLocation(articleId, commentId) {
  return axios.post('/comment/location', { articleId, commentId })
}

export function getCommentPageList(data) {
  return axios.post('/comment/list', data)
}

export function getCommentReplyPageList(data) {
  return axios.post('/comment/reply/list', data)
}

export function addComment(articleId, content, parentId = null) {
  return axios.post('/comment/add', { articleId, content, parentId })
}

export function deleteComment(id) {
  return axios.post('/comment/delete', { id })
}
