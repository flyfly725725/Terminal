import { request } from '@/utils/request'

/**
 * 获取友链列表
 */
export function getFriendLinkList() {
  return request('/friendLink/list')
}

/**
 * 添加友链
 * @param {object} data - 友链信息
 */
export function addFriendLink(data) {
  return request('/friendLink/addLink', data)
}
