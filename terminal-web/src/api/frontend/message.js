import axios from '@/axios'

/**
 * 读取当前用户各分类的未读消息数量。
 */
export function getUnreadSummary() {
    return axios.post('/message/unread/summary')
}

/**
 * 按分类分页读取当前用户消息。
 */
export function getMessagePage(data) {
    return axios.post('/message/page', data)
}

/**
 * 标记当前用户的一条消息为已读。
 */
export function readMessage(id) {
    return axios.post('/message/read', { id })
}

/**
 * 标记当前分类的全部消息为已读。
 */
export function readAllMessages(category) {
    return axios.post('/message/read/all', { category })
}
