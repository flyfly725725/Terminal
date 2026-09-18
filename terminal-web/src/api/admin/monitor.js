import axios from '@/axios'

/**
 * 获取监控核心指标概览。
 */
export function getMonitorOverview(data) {
    return axios.post('/admin/monitor/overview', data)
}

/**
 * 获取访问趋势和热门页面。
 */
export function getMonitorTraffic(data) {
    return axios.post('/admin/monitor/traffic', data)
}

/**
 * 获取 Web Vitals 和慢页面数据。
 */
export function getMonitorPerformance(data) {
    return axios.post('/admin/monitor/performance', data)
}

/**
 * 分页获取前端错误日志。
 */
export function getMonitorErrorPage(data) {
    return axios.post('/admin/monitor/error/page/list', data)
}

/**
 * 获取指定前端错误详情。
 */
export function getMonitorErrorDetail(id) {
    return axios.post('/admin/monitor/error/detail', {id})
}

/**
 * 获取站点可用性数据。
 */
export function getMonitorUptime(data) {
    return axios.post('/admin/monitor/uptime', data)
}

/**
 * 分页获取用户访问明细。
 */
export function getMonitorVisitPage(data) {
    return axios.post('/admin/monitor/visit/page/list', data)
}
