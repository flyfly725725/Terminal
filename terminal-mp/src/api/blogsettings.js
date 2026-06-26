import { request } from '@/utils/request'

/**
 * 获取博客设置详情
 */
export function getBlogSettingsDetail() {
  return request('/blog/settings/detail')
}
