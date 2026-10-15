import axios from '@/axios'

/**
 * 允许仅持有管理员角色的用户提交反馈。
 */
export function addAdminFeedback(data) {
    return axios.post('/admin/feedback/add', data)
}

/**
 * 查询管理员反馈分页数据
 *
 * @param {Object} data 分页和筛选参数
 * @returns {Promise} 反馈分页响应
 */
export function getAdminFeedbackPageList(data) {
    return axios.post('/admin/feedback/list', data)
}

/**
 * 查询管理员反馈详情
 *
 * @param {number} id 反馈 ID
 * @returns {Promise} 反馈详情响应
 */
export function getAdminFeedbackDetail(id) {
    return axios.post('/admin/feedback/detail', { id })
}

/**
 * 更新反馈处理状态
 *
 * @param {number} id 反馈 ID
 * @param {number} status 新状态
 * @returns {Promise} 更新响应
 */
export function updateAdminFeedbackStatus(id, status) {
    return axios.post('/admin/feedback/status/update', { id, status })
}

/**
 * 删除反馈
 *
 * @param {number} id 反馈 ID
 * @returns {Promise} 删除响应
 */
export function deleteAdminFeedback(id) {
    return axios.post('/admin/feedback/delete', { id })
}

/**
 * 查询反馈状态汇总
 *
 * @returns {Promise} 状态汇总响应
 */
export function getAdminFeedbackStatusSummary() {
    return axios.post('/admin/feedback/status/sum')
}
