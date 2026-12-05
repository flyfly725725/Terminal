import { showMessage } from '@/composables/util'

let frontendToastHandler = null

/**
 * 注册由根组件挂载的 BeUI 轻提示处理函数，供请求拦截器与路由守卫复用。
 */
export function registerFrontendToast(handler) {
    frontendToastHandler = typeof handler === 'function' ? handler : null
}

/**
 * 按当前路由体系选择提示样式：管理后台与登录页沿用 Element Plus，前台与创作者中心统一使用 BeUI 轻提示。
 */
export function showAdaptiveMessage(message, type = 'success', routePath = '') {
    if (routePath.startsWith('/admin') || routePath === '/login' || !frontendToastHandler) {
        return showMessage(message, type)
    }
    return frontendToastHandler(message, type)
}
