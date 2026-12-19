import axios from '@/axios'

/**
 * 按关键词、变更类型和发布状态查询管理员可维护的日志。
 */
export function getAdminChangelogPageList(data) {
    return axios.post('/admin/changelog/list', data)
}

/**
 * 保存一个新版本的更新明细和发布设置。
 */
export function addAdminChangelog(data) {
    return axios.post('/admin/changelog/add', data)
}

/**
 * 保存指定版本的正文及其发布设置。
 */
export function updateAdminChangelog(data) {
    return axios.post('/admin/changelog/update', data)
}

/**
 * 从前后台列表中移除指定日志并保留删除记录。
 */
export function deleteAdminChangelog(id) {
    return axios.post('/admin/changelog/delete', { id })
}

/**
 * 单独切换日志的公开状态，保留正文和版本信息。
 */
export function updateAdminChangelogStatus(id, status) {
    return axios.post('/admin/changelog/status/update', { id, status })
}
