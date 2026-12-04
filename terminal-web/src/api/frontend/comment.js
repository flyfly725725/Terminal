import axios from '@/axios'

/**
 * 获取通知目标评论在根评论与回复分页中的位置。
 */
export function getCommentLocation(articleId, commentId, options) {
  return axios.post('/comment/location', { articleId, commentId }, options)
}

export function getCommentPageList(data, options) {
  return axios.post('/comment/list', data, options)
}

export function getCommentReplyPageList(data, options) {
  return axios.post('/comment/reply/list', data, options)
}

export function addComment(articleId, content, parentId = null, options) {
  return axios.post('/comment/add', { articleId, content, parentId }, options)
}

export function deleteComment(id, options) {
  return axios.post('/comment/delete', { id }, options)
}
