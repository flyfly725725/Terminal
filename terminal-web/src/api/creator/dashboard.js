import axios from '@/axios'

/**
 * 获取当前创作者的内容数量、文章总浏览量和近一年发文日历。
 */
export function getCreatorStatistics() {
  return axios.post('/creator/dashboard/statistics')
}
