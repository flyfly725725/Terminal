import axios from '@/axios'

/**
 * 获取已发布的更新日志，支持按主变更类型筛选和分页。
 */
export function getChangelogPageList(data, options) {
    return axios.post('/changelog/list', data, options)
}
