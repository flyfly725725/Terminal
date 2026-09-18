import { getEventContext, startPageView } from '@/monitor/context'
import { enqueueMonitorEvent } from '@/monitor/reporter'
import { sanitizePath } from '@/monitor/sanitize'

/**
 * 监听路由完成事件并采集页面访问及站内来源信息。
 */
export function installPageViewCollector(router) {
    let previousPath = initialReferrerPath()
    /**
     * 将单次路由访问转换为标准页面访问事件。
     */
    const report = route => {
        startPageView()
        enqueueMonitorEvent({
            ...getEventContext(),
            type: 'PAGE_VIEW',
            pagePath: sanitizePath(route.path),
            pageType: route.meta.monitorPageType || 'OTHER',
            contentId: resolveContentId(route),
            referrerPath: previousPath
        }, {immediate: true})
        previousPath = sanitizePath(route.path)
    }
    report(router.currentRoute.value)
    return router.afterEach((to, from, failure) => {
        if (!failure) report(to)
    })
}

/**
 * 从业务路由参数中解析文章、知识库或碎记内容标识。
 */
function resolveContentId(route) {
    const paramName = route.meta.monitorContentParam
    const queryName = route.meta.monitorContentQuery
    const value = paramName ? route.params[paramName] : queryName ? route.query[queryName] : undefined
    return Array.isArray(value) ? value[0] : value ? String(value).slice(0, 64) : undefined
}

/**
 * 仅保留同源初始来源页面路径。
 */
function initialReferrerPath() {
    if (!document.referrer) return undefined
    try {
        const referrer = new URL(document.referrer)
        return referrer.origin === window.location.origin ? sanitizePath(referrer.pathname) : undefined
    } catch {
        return undefined
    }
}
