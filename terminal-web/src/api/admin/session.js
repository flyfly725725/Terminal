import axios from '@/axios'

/**
 * 按筛选条件和页码查询在线会话。
 */
export function getOnlineSessionPageList(data) {
    return axios.post('/admin/session/list', data)
}

/**
 * 获取后台在线设备和用户的汇总数量。
 */
export function getOnlineSessionSummary() {
    return axios.post('/admin/session/summary')
}

/**
 * 下线指定账号的单个在线会话。
 */
export function kickoutOnlineSession(userUuid, sessionKey) {
    return axios.post('/admin/session/kickout', { userUuid, sessionKey })
}

/**
 * 批量下线指定账号的在线设备，并保留当前操作会话。
 */
export function kickoutUserSessions(userUuid) {
    return axios.post('/admin/session/kickout-user', { userUuid })
}
