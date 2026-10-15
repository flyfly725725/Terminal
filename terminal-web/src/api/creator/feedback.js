import axios from '@/axios'

/**
 * 查询反馈中心分页数据
 *
 * @param {Object} data 分页和筛选参数
 * @returns {Promise} 反馈分页响应
 */
export function getCreatorFeedbackPageList(data) {
    return axios.post('/creator/feedback/list', data)
}

/**
 * 提交一条 Markdown 反馈
 *
 * @param {Object} data 反馈标题和内容
 * @returns {Promise} 提交响应
 */
export function addCreatorFeedback(data) {
    return axios.post('/creator/feedback/add', data)
}

/**
 * 查询反馈详情
 *
 * @param {number} id 反馈 ID
 * @returns {Promise} 反馈详情响应
 */
export function getCreatorFeedbackDetail(id) {
    return axios.post('/creator/feedback/detail', { id })
}

/**
 * 删除当前用户允许删除的反馈
 *
 * @param {number} id 反馈 ID
 * @returns {Promise} 删除响应
 */
export function deleteCreatorFeedback(id) {
    return axios.post('/creator/feedback/delete', { id })
}

/**
 * 查询反馈状态汇总
 *
 * @returns {Promise} 状态汇总响应
 */
export function getCreatorFeedbackStatusSummary() {
    return axios.post('/creator/feedback/status/sum')
}
