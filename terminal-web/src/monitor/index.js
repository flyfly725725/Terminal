import { installPageViewCollector } from '@/monitor/collectors/page-view'
import { installWebVitalsCollector } from '@/monitor/collectors/web-vitals'
import { destroyErrorCollector, installErrorCollector } from '@/monitor/collectors/error'
import { destroyMonitorReporter, startMonitorReporter } from '@/monitor/reporter'

let removeRouteHook = null
let currentApp = null

/**
 * 安装页面访问、性能、错误采集器并启动批量上报。
 */
export function initializeMonitor({ app, router }) {
    currentApp = app
    startMonitorReporter()
    installErrorCollector(app, router)
    removeRouteHook = installPageViewCollector(router)
    installWebVitalsCollector()
}

/**
 * 清理监控采集器、监听器和上报定时器。
 */
export function destroyMonitor() {
    removeRouteHook?.()
    if (currentApp) destroyErrorCollector(currentApp)
    destroyMonitorReporter()
    currentApp = null
}
