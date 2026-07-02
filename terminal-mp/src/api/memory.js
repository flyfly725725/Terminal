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
 * @param {string} id - 碎记 ID
 */
export function getMemoryDetail(id) {
  if (id === '' || id === null || id === undefined) {
    return Promise.reject(new Error('碎记详情 id 不能为空'))
  }

  const memoryId = String(id)
  const payload = { id: memoryId }
  return request('/memory/detail', payload)
}

/**
 * 获取碎记类型列表
 */
export function getMemoryTypeList() {
  return request('/memory/type')
}
