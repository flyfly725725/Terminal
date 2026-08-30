import axios from '@/axios'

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
