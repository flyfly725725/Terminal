import { onCLS, onFCP, onINP, onLCP, onTTFB } from 'web-vitals'
import { getEventContext, getPageViewId, getSessionId } from '@/monitor/context'
import { monitorConfig } from '@/monitor/config'
import { enqueueMonitorEvent } from '@/monitor/reporter'
import { sanitizePath } from '@/monitor/sanitize'

/**
 * 按采样率安装 Core Web Vitals 指标采集回调。
 */
export function installWebVitalsCollector() {
    if (!isSampled()) return
    const pageViewId = getPageViewId()
    /**
     * 将 web-vitals 回调转换为标准性能事件。
     */
    const report = metric => enqueueMonitorEvent({
        ...getEventContext(),
        pageViewId,
        type: 'WEB_VITAL',
        pagePath: currentPath(),
        metricName: metric.name,
        metricValue: Math.max(0, Number(metric.value.toFixed(4))),
        metricRating: String(metric.rating || 'needs-improvement').replace('-', '_').toUpperCase(),
        navigationType: 'HARD'
    })
    onFCP(report)
    onLCP(report)
    onINP(report)
    onCLS(report)
    onTTFB(report)
}

/**
 * 根据固定采样率决定当前会话是否采集性能数据。
 */
function isSampled() {
    const sessionId = getSessionId().replaceAll('-', '')
    const bucket = Number.parseInt(sessionId.slice(0, 8), 16) / 0xffffffff
    return bucket < Math.max(0, Math.min(1, monitorConfig.performanceSampleRate))
}

/**
 * 获取不含查询参数和片段的当前页面路径。
 */
function currentPath() {
    const base = import.meta.env.BASE_URL.replace(/\/$/, '')
    return sanitizePath(window.location.pathname.replace(base, '') || '/')
}
