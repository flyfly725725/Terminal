import { request } from '@/utils/request'

/**
 * 获取分类列表
 * @param {object} data - 请求参数
 */
export function getCategoryList(data) {
  return request('/category/list', data)
}

/**
 * 获取分类下的文章列表
 * @param {object} data - { current, size, id }
 */
export function getCategoryArticlePageList(data) {
  return request('/category/article/list', data)
}
