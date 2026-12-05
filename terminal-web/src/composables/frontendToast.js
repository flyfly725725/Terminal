let frontendToastHandler = null

/**
 * 注册由根组件挂载的 BeUI 轻提示处理函数，供全局请求拦截器、路由守卫与各端页面复用。
 */
export function registerFrontendToast(handler) {
    frontendToastHandler = typeof handler === 'function' ? handler : null
}

/**
 * 优先调用全局 BeUI 轻提示，返回是否已由 BeUI 处理。
 */
export function triggerBeuiToast(message, type = 'success') {
    if (!frontendToastHandler) return false
    frontendToastHandler(message, type)
    return true
}

/**
 * 统一通过 BeUI 轻提示展示操作与接口反馈，未挂载时回退默认弹窗提示。
 */
export function showAdaptiveMessage(message, type = 'success') {
    if (triggerBeuiToast(message, type)) return
    return typeof ElMessage === 'function' ? ElMessage({ type, message }) : undefined
}
