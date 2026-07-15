// 自定义进度条控制
let loadingTimer = null

function getLoadingBar() {
    return document.querySelector('.page-loading-bar')
}

// 消息提示
export function showMessage(message = '提示内容', type = 'success', customClass = '') {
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

    // 清除之前的定时器
    if (loadingTimer) {
        clearTimeout(loadingTimer)
        loadingTimer = null
    }

    // 重置状态并开始加载
    bar.classList.remove('done')
    // 强制重绘以重置动画
    void bar.offsetWidth
    bar.classList.add('active')
}

// 隐藏页面加载 Loading
export function hidePageLoading() {
    const bar = getLoadingBar()
    if (!bar) return

    // 移除 active，添加 done
    bar.classList.remove('active')
    bar.classList.add('done')

    // 延迟后移除所有状态
    loadingTimer = setTimeout(() => {
        bar.classList.remove('done')
        bar.style.transform = ''
        bar.style.opacity = ''
    }, 300)
}