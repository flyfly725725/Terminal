import { getEventContext } from '@/monitor/context'
import { enqueueMonitorEvent } from '@/monitor/reporter'
import { sanitizePath, sanitizeText, sanitizeUrl } from '@/monitor/sanitize'

let removeRouterErrorHandler = null
let previousVueErrorHandler = null

/**
 * 安装 Vue、浏览器、Promise 和路由错误采集器。
 */
export function installErrorCollector(app, router) {
    previousVueErrorHandler = app.config.errorHandler
    app.config.errorHandler = (error, instance, info) => {
        reportError({
            errorType: 'VUE',
            message: error?.message || String(error),
            stack: error?.stack,
            componentName: instance?.$options?.name || instance?.$?.type?.name,
            lifecycleHook: info
        })
        previousVueErrorHandler?.(error, instance, info)
    }
    window.addEventListener('error', handleWindowError, true)
    window.addEventListener('unhandledrejection', handleRejection)
    removeRouterErrorHandler = router.onError(error => reportError({
        errorType: 'ROUTE',
        message: error?.message || '路由资源加载失败',
        stack: error?.stack,
        resourceUrl: extractUrl(error?.message)
    }))
}

/**
 * 清洗并上报统一格式的前端错误事件。
 */
export function reportError(details) {
    enqueueMonitorEvent({
        ...getEventContext(),
        type: 'ERROR',
        pagePath: currentPath(),
        errorType: details.errorType || 'CUSTOM',
        message: sanitizeText(details.message || '未知错误', 1024),
        stack: sanitizeText(details.stack, 16000),
        sourceUrl: sanitizeUrl(details.sourceUrl),
        resourceUrl: sanitizeUrl(details.resourceUrl),
        resourceType: sanitizeText(details.resourceType, 32),
        componentName: sanitizeText(details.componentName, 255),
        lifecycleHook: sanitizeText(details.lifecycleHook, 64),
        lineNumber: details.lineNumber,
        columnNumber: details.columnNumber,
        requestMethod: sanitizeText(details.requestMethod, 16),
        requestPath: details.requestPath ? sanitizePath(details.requestPath) : undefined,
        httpStatus: details.httpStatus
    })
}

/**
 * 将 Axios 请求异常转换为不含敏感数据的接口错误事件。
 */
export function reportApiError(error) {
    const config = error?.config || {}
    const requestPath = sanitizePath(config.url || '/')
    if (requestPath.includes('/monitor/report/batch')) return
    reportError({
        errorType: 'API',
        message: error?.response ? `HTTP ${error.response.status}` : '网络请求失败',
        requestMethod: String(config.method || 'GET').toUpperCase(),
        requestPath,
        httpStatus: error?.response?.status
    })
}

/**
 * 恢复 Vue 错误处理器并移除全局错误监听。
 */
export function destroyErrorCollector(app) {
    window.removeEventListener('error', handleWindowError, true)
    window.removeEventListener('unhandledrejection', handleRejection)
    removeRouterErrorHandler?.()
    app.config.errorHandler = previousVueErrorHandler
}

/**
 * 区分资源加载错误和 JavaScript 运行时错误。
 */
function handleWindowError(event) {
    const target = event.target
    if (target && target !== window) {
        reportError({errorType: 'RESOURCE', message: '静态资源加载失败',
            resourceUrl: target.src || target.href, resourceType: target.tagName?.toLowerCase()})
        return
    }
    reportError({errorType: 'JS', message: event.message, stack: event.error?.stack,
        sourceUrl: event.filename, lineNumber: event.lineno, columnNumber: event.colno})
}

/**
 * 将未处理 Promise 拒绝转换为错误事件。
 */
function handleRejection(event) {
    const reason = event.reason
    reportError({errorType: 'PROMISE', message: reason?.message || String(reason || '未处理的 Promise 异常'),
        stack: reason?.stack})
}

/**
 * 获取不含查询参数和片段的当前页面路径。
 */
function currentPath() {
    const base = import.meta.env.BASE_URL.replace(/\/$/, '')
    return sanitizePath(window.location.pathname.replace(base, '') || '/')
}

/**
 * 从资源错误文本中提取并清理资源地址。
 */
function extractUrl(message = '') {
    return message.match(/https?:\/\/[^\s)]+/)?.[0]
}
