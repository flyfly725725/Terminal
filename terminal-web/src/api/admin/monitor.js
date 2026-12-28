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
 * 获取可用性页面的汇总、趋势和故障数据。
 */
export function getMonitorUptimeDashboard(data) {
    return axios.post('/admin/monitor/uptime/dashboard', data)
}

/**
 * 分页获取用户访问明细。
 */
export function getMonitorVisitPage(data) {
    return axios.post('/admin/monitor/visit/page/list', data)
}

/**
 * 获取访问明细页的逐小时访问趋势。
 */
export function getMonitorVisitHourlyTrend(data) {
    return axios.post('/admin/monitor/visit/hourly/trend', data)
}

/**
 * 获取指定应用在服务器当前自然日的访问总量。
 */
export function getMonitorVisitTodayCount(data) {
    return axios.post('/admin/monitor/visit/today/count', data)
}

/**
 * 分页获取服务器当日访问 IP 统计（按访问次数从高到低排序）。
 * @param {Object} data 应用筛选和分页参数
 * @returns {Promise} 当日访问 IP 统计分页响应
 */
export function getMonitorVisitIpStats(data) {
    return axios.post('/admin/monitor/visit/ip/stats', data)
}

/**
 * 获取筛选范围内的访问归属地统计。
 */
export function getMonitorVisitLocationStats(data) {
    return axios.post('/admin/monitor/visit/location/stats', data)
}

/**
 * 封禁指定 IP 的全站接口访问。
 */
export function banMonitorIp(data) {
    return axios.post('/admin/monitor/ip/ban', data)
}

/**
 * 解除指定封禁记录或 IP 的全站限制。
 */
export function unbanMonitorIp(data) {
    return axios.post('/admin/monitor/ip/unban', data)
}

/**
 * 按 IP 和封禁状态分页查询黑名单。
 */
export function getMonitorIpBlacklistPage(data) {
    return axios.post('/admin/monitor/ip/blacklist/page/list', data)
}
