import { request } from '@/utils/request'

/**
 * 获取碎记分页数据
 * @param {object} data - { current, size, typeId }
 */
export function getMemoryPageList(data) {
  return request('/memory/list', data)
}

/**
 * 获取碎记详情
 * @param {number} id - 碎记 ID
 */
export function getMemoryDetail(id) {
  return request('/memory/detail', { id: Number(id) })
}

/**
 * 获取碎记类型列表
 */
export function getMemoryTypeList() {
  return request('/memory/type')
}
