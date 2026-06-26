import { request } from '@/utils/request'

/**
 * 获取文章归档分页数据
 * @param {object} data - { current, size }
 */
export function getArchivePageList(data) {
  return request('/archive/list', data)
}
