const VISITOR_KEY = 'terminal-monitor-visitor-id'
const SESSION_KEY = 'terminal-monitor-session-id'

let currentPageViewId = null
let fallbackVisitorId = null
let fallbackSessionId = null

/**
 * 生成兼容现代和旧浏览器的事件唯一标识。
 */
export function createId() {
    if (globalThis.crypto?.randomUUID) return globalThis.crypto.randomUUID()
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, char => {
        const random = Math.random() * 16 | 0
        return (char === 'x' ? random : (random & 0x3 | 0x8)).toString(16)
    })
}

/**
 * 获取或创建长期保存在本地的匿名访客标识。
 */
export function getVisitorId() {
    try {
        let visitorId = localStorage.getItem(VISITOR_KEY)
        if (!visitorId) {
            visitorId = createId()
            localStorage.setItem(VISITOR_KEY, visitorId)
        }
        return visitorId
    } catch {
        if (!fallbackVisitorId) fallbackVisitorId = createId()
        return fallbackVisitorId
    }
}

/**
 * 获取或创建当前浏览器会话标识。
 */
export function getSessionId() {
    try {
        let sessionId = sessionStorage.getItem(SESSION_KEY)
        if (!sessionId) {
            sessionId = createId()
            sessionStorage.setItem(SESSION_KEY, sessionId)
        }
        return sessionId
    } catch {
        if (!fallbackSessionId) fallbackSessionId = createId()
        return fallbackSessionId
    }
}

/**
 * 为一次页面访问创建新的页面访问标识。
 */
export function startPageView() {
    currentPageViewId = createId()
    return currentPageViewId
}

/**
 * 获取当前页面访问标识。
 */
export function getPageViewId() {
    return currentPageViewId
}

/**
 * 组装每类采集事件共享的上下文字段。
 */
export function getEventContext() {
    return {
        eventId: createId(),
        pageViewId: getPageViewId(),
        sessionId: getSessionId(),
        visitorId: getVisitorId(),
        clientTime: Date.now()
    }
}
