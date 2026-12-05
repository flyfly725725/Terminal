import axios from "axios";
import {getToken} from "@/composables/cookie"
import { useUserStore } from '@/stores/user'
import { showAdaptiveMessage } from '@/composables/frontendToast'
import router from '@/router'
import { reportApiError } from '@/monitor/collectors/error'

let isRedirectingToHome = false

/**
 * 清理失效会话并回到前台首页，合并并发请求产生的鉴权提示。
 */
function redirectHomeAfterAuthFailure(message, notifyError) {
    if (isRedirectingToHome) return

    isRedirectingToHome = true
    useUserStore().clearSession()
    notifyError(message, 'warning')
    router.replace('/')
    setTimeout(() => { isRedirectingToHome = false }, 1000)
}

// 创建 Axios 实例
const instance = axios.create({
    baseURL: "/api", // 你的 API 基础 URL
    timeout: 60000, // 请求超时时间：1 分钟
})

// 添加请求拦截器
instance.interceptors.request.use(function (config) {
    // 在发送请求之前做些什么
    const token = getToken()
    //console.log('统一添加请求头中的 Token:' + token)

    // 当 token 不为空时
    if (token) {
        // 添加请求头, key 为 Authorization，value 值的前缀为 'Bearer '
        config.headers['Authorization'] = 'Bearer ' + token
    }

    return config;
}, function (error) {
    // 对请求错误做些什么
    return Promise.reject(error)
});

// 添加响应拦截器
instance.interceptors.response.use(function (response) {
    // 2xx 范围内的状态码都会触发该函数。
    const data = response.data
    const currentPath = router.currentRoute.value.path
    const notifyError = response.config.notifyError ?? ((msg, type) => showAdaptiveMessage(msg, type, currentPath))

    // 检测未登录状态
    if (data.errorCode === '10004') {
        if (response.config.skipAuthRedirect) {
            return Promise.reject(data)
        }
        // 如果已经在登录页或首页，不再弹窗和跳转
        if (currentPath === '/login' || currentPath === '/') {
            return Promise.reject(data)
        }
        redirectHomeAfterAuthFailure(data.message || '无访问权限，请先登录', notifyError)
        return Promise.reject(data)
    }

    // 检测权限不足状态
    if (data.errorCode === '10007') {
        notifyError(data.message || '暂无权限，请联系管理员授权', 'warning')
        if (router.currentRoute.value.path !== '/login') router.push('/')
        return Promise.reject(data)
    }

    // 当 success 为 false 时，显示错误信息
    if (data.success === false && data.message) {
        reportApiError({config: response.config, response: {status: response.status}})
        notifyError(data.message, 'error')
        return Promise.reject(data)
    }

    return data
}, function (error) {
    reportApiError(error)
    // 超出 2xx 范围的状态码都会触发该函数。
    if (error.config?.skipAuthRedirect) {
        return Promise.reject(error)
    }
    const status = error.response?.status
    const currentPath = router.currentRoute.value.path
    const notifyError = error.config?.notifyError ?? ((msg, type) => showAdaptiveMessage(msg, type, currentPath))

    // 状态码 401
    if (status === 401) {
        if (router.currentRoute.value.path === '/login') {
            notifyError(error.response.data?.message || '登录失败，请重试', 'warning')
        } else {
            redirectHomeAfterAuthFailure('登录已过期，请重新登录', notifyError)
        }
        return Promise.reject(error)
    }

    // 若后台有错误提示就用提示文字，默认提示为 '请求失败'
    let errorMsg = error.response?.data?.message || error.message || '请求失败'
    // 弹错误提示
    notifyError(errorMsg, 'error')

    return Promise.reject(error)
})

// 暴露出去
export default instance;
