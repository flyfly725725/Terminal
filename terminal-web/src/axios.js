import axios from "axios";
import {getToken} from "@/composables/cookie"
import { useUserStore } from '@/stores/user'
import { showMessage} from '@/composables/util'
import router from '@/router'
import { reportApiError } from '@/monitor/collectors/error'

// 标记是否已触发未登录跳转，防止多个接口同时返回 10004 时重复弹窗和跳转
let isRedirectingToLogin = false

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

    // 检测未登录状态
    if (data.errorCode === '10004') {
        if (response.config.skipAuthRedirect) {
            return Promise.reject(data)
        }
        // 如果已经在登录页或首页，不再弹窗和跳转
        const currentPath = router.currentRoute.value.path
        if (currentPath === '/login' || currentPath === '/') {
            return Promise.reject(data)
        }
        if (!isRedirectingToLogin) {
            isRedirectingToLogin = true
            showMessage(data.message || '无访问权限，请先登录', 'warning')
            // 已无权限，无需调后端 logout，直接清除本地状态
            let userStore = useUserStore()
            userStore.clearSession()
            // 创作者后台跳转到首页，管理员后台跳转到登录页
            if (currentPath.startsWith('/creator')) {
                router.replace('/')
            } else {
                router.replace('/login')
            }
            // 跳转后重置标志位
            setTimeout(() => { isRedirectingToLogin = false }, 1000)
        }
        return Promise.reject(data)
    }

    // 检测权限不足状态
    if (data.errorCode === '10007') {
        showMessage(data.message || '暂无权限，请联系管理员授权', 'warning')
        router.push('/')
        return Promise.reject(data)
    }

    // 当 success 为 false 时，显示错误信息
    if (data.success === false && data.message) {
        reportApiError({config: response.config, response: {status: response.status}})
        showMessage(data.message, 'error')
        return Promise.reject(data)
    }

    return data
}, function (error) {
    reportApiError(error)
    // 超出 2xx 范围的状态码都会触发该函数。
    if (error.config?.skipAuthRedirect) {
        return Promise.reject(error)
    }
    let status = error.response?.status

    // 状态码 401
    if (status === 401) {
        const currentPath = router.currentRoute.value.path
        if (!isRedirectingToLogin) {
            isRedirectingToLogin = true
            let userStore = useUserStore()
            userStore.clearSession()
            showMessage('登录已过期，请重新登录', 'warning')
            router.replace(currentPath.startsWith('/creator') ? '/' : '/login')
            setTimeout(() => { isRedirectingToLogin = false }, 1000)
        }
        return Promise.reject(error)
    }

    // 若后台有错误提示就用提示文字，默认提示为 '请求失败'
    let errorMsg = error.response?.data?.message || error.message || '请求失败'
    // 弹错误提示
    showMessage(errorMsg, 'error')

    return Promise.reject(error)
})

// 暴露出去
export default instance;
