import { request } from '@/utils/request'

/**
 * 文章搜索
 * @param {object} data - { current, size, word }
 */
export function getArticleSearchPageList(data) {
  return request('/article/search', data)
}
