import axios from '@/axios'

/**
 * 查询当前账号的在线登录设备。
 */
export function getMySessionList() {
    return axios.post('/creator/session/list')
}

/**
 * 下线当前账号中由会话句柄指定的其他设备。
 */
export function kickoutMySession(sessionKey) {
    return axios.post('/creator/session/kickout', { sessionKey })
}

/**
 * 下线当前账号除本机外的全部在线设备。
 */
export function kickoutOtherSessions() {
    return axios.post('/creator/session/kickout-others')
}
