import { getToken } from '@/composables/cookie'
import { MONITOR_REPORT_PATH } from '@/api/frontend/monitor'
import { monitorConfig } from '@/monitor/config'

let queue = []
let flushTimer = null
let destroyed = false
let flushing = false

/**
 * 将监控事件加入内存队列，并在达到批量上限时立即发送。
 */
export function enqueueMonitorEvent(event, options = {}) {
    if (destroyed || !event) return
    queue.push(event)
    if (options.immediate || queue.length >= monitorConfig.batchSize) {
        void flushMonitorEvents()
    }
}

/**
 * 分批发送队列事件，失败时保留有限数量等待下次重试。
 */
export async function flushMonitorEvents(useBeacon = false) {
    if (destroyed || flushing || queue.length === 0) return
    flushing = true
    try {
        while (queue.length > 0) {
            const batch = takeBatch()
            if (batch.length === 0) break
            const payload = buildPayload(batch)
            let sent = useBeacon && !getToken() ? sendBeacon(payload) : false
            if (!sent) sent = await sendWithRetry(payload)
            if (!sent) {
                queue = batch.concat(queue).slice(0, 200)
                break
            }
        }
    } finally {
        flushing = false
    }
}

/**
 * 启动定时上报和页面隐藏监听。
 */
export function startMonitorReporter() {
    if (flushTimer) return
    flushTimer = window.setInterval(() => flushMonitorEvents(), monitorConfig.flushInterval)
    document.addEventListener('visibilitychange', handleVisibilityChange)
    window.addEventListener('pagehide', handlePageHide)
}

/**
 * 停止定时上报、移除监听器并尽力发送剩余事件。
 */
export function destroyMonitorReporter() {
    if (flushTimer) window.clearInterval(flushTimer)
    flushTimer = null
    document.removeEventListener('visibilitychange', handleVisibilityChange)
    window.removeEventListener('pagehide', handlePageHide)
    flushMonitorEvents(true)
    destroyed = true
}

/**
 * 在事件数量和请求体大小限制内取出下一个批次。
 */
function takeBatch() {
    const batch = []
    while (queue.length > 0 && batch.length < monitorConfig.batchSize) {
        const candidate = batch.concat(queue[0])
        if (byteLength(JSON.stringify(buildPayload(candidate))) > monitorConfig.maxPayloadBytes) {
            if (batch.length === 0) queue.shift()
            break
        }
        batch.push(queue.shift())
    }
    return batch
}

/**
 * 组装后端批量上报协议要求的请求体。
 */
function buildPayload(events) {
    return {
        appCode: monitorConfig.appCode,
        sdkVersion: monitorConfig.sdkVersion,
        releaseVersion: monitorConfig.releaseVersion,
        sentAt: Date.now(),
        events
    }
}

/**
 * 对网络错误、限流和服务端错误执行有限次数指数退避重试。
 */
async function sendWithRetry(payload) {
    for (let attempt = 0; attempt <= monitorConfig.maxRetries; attempt += 1) {
        try {
            const token = getToken()
            const response = await fetch(MONITOR_REPORT_PATH, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    ...(token ? { Authorization: `Bearer ${token}` } : {})
                },
                body: JSON.stringify(payload),
                keepalive: true,
                credentials: 'same-origin'
            })
            if (response.ok) return true
            if (![408, 429].includes(response.status) && response.status < 500) return true
        } catch {
            // 网络异常按有限次数退避重试。
        }
        if (attempt < monitorConfig.maxRetries) {
            await delay((2 ** attempt) * 500 + Math.random() * 250)
        }
    }
    return false
}

/**
 * 在页面退出阶段使用 Beacon 尽力发送监控批次。
 */
function sendBeacon(payload) {
    const body = new Blob([JSON.stringify(payload)], { type: 'application/json' })
    return navigator.sendBeacon?.(MONITOR_REPORT_PATH, body) || false
}

/**
 * 页面进入隐藏状态时触发退出阶段上报。
 */
function handleVisibilityChange() {
    if (document.visibilityState === 'hidden') flushMonitorEvents(true)
}

/**
 * 在移动浏览器页面被销毁或进入页面缓存前尽力发送剩余事件。
 */
function handlePageHide() {
    flushMonitorEvents(true)
}

/**
 * 计算 UTF-8 请求体实际字节数。
 */
function byteLength(value) {
    if (typeof TextEncoder !== 'undefined') return new TextEncoder().encode(value).length
    return unescape(encodeURIComponent(value)).length
}

/**
 * 创建不阻塞主线程的重试等待。
 */
function delay(duration) {
    return new Promise(resolve => window.setTimeout(resolve, duration))
}
