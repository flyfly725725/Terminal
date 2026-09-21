import { request } from '@/utils/request'

/**
 * 分页读取文章的公开评论。
 */
export function getCommentPageList(data) {
  return request('/comment/list', data)
}

/**
 * 分页读取根评论下的回复。
 */
export function getCommentReplyPageList(data) {
  return request('/comment/reply/list', data)
}

/**
 * 发表文章评论或回复。
 */
export function addComment(articleId, content, parentId = null) {
  return request('/comment/add', { articleId: Number(articleId), content, parentId })
}

/**
 * 删除当前用户发表的评论。
 */
export function deleteComment(id) {
  return request('/comment/delete', { id })
}
