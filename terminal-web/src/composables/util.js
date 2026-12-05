import { triggerBeuiToast } from './frontendToast'

// 自定义进度条控制
let loadingStartTimer = null
let loadingDoneTimer = null

function getLoadingBar() {
    return document.querySelector('.page-loading-bar')
}

/**
 * 统一展示操作反馈消息，优先走全局 BeUI 轻提示。
 */
export function showMessage(message = '提示内容', type = 'success', customClass = '') {
    if (triggerBeuiToast(message, type)) return
    return ElMessage({
        type: type,
        message,
        customClass,
    })
}

// 弹出确认框
export function showModel(content = '提示内容', type = 'warning', title = '') {
    return ElMessageBox.confirm(
        content,
        title,
        {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type,
        }
    )
}

// 显示页面加载 Loading
export function showPageLoading() {
    const bar = getLoadingBar()
    if (!bar) return

    if (loadingStartTimer) {
        clearTimeout(loadingStartTimer)
    }
    if (loadingDoneTimer) {
        clearTimeout(loadingDoneTimer)
        loadingDoneTimer = null
    }

    bar.classList.remove('done')
    loadingStartTimer = setTimeout(() => {
        bar.classList.add('active')
        loadingStartTimer = null
    }, 120)
}

// 隐藏页面加载 Loading
export function hidePageLoading() {
    const bar = getLoadingBar()
    if (!bar) return

    if (loadingStartTimer) {
        clearTimeout(loadingStartTimer)
        loadingStartTimer = null
    }
    if (!bar.classList.contains('active')) return

    bar.classList.remove('active')
    bar.classList.add('done')

    loadingDoneTimer = setTimeout(() => {
        bar.classList.remove('done')
        loadingDoneTimer = null
    }, 300)
}
