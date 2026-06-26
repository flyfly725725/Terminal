import { request } from '@/utils/request'

/**
 * 获取标签列表
 * @param {object} data - 请求参数
 */
export function getTagList(data) {
  return request('/tag/list', data)
}

/**
 * 获取标签下的文章列表
 * @param {object} data - { current, size, id }
 */
export function getTagArticlePageList(data) {
  return request('/tag/article/list', data)
}
