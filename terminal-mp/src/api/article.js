import { request } from '@/utils/request'

/**
 * 获取文章列表
 * @param {object} data - { current, size, categoryId, tagId }
 */
export function getArticlePageList(data) {
  return request('/article/list', data)
}

/**
 * 获取文章详情
 * @param {number} articleId - 文章 ID
 */
export function getArticleDetail(articleId) {
  return request('/article/detail', { articleId: Number(articleId) })
}
