/**
 * 直接读取微信宿主的当前系统外观，与原生窗口主题保持一致。
 */
function resolveThemeMode() {
    try {
        const theme = typeof wx.getAppBaseInfo === 'function' ? wx.getAppBaseInfo().theme : undefined
        if (theme === 'light' || theme === 'dark') return theme
    } catch (error) {
        // 新接口暂不可用时继续尝试旧基础库接口。
    }
    try {
        return wx.getSystemInfoSync().theme === 'dark' ? 'dark' : 'light'
    } catch (error) {
        return 'light'
    }
}

/**
 * 在原生 Tab 显示阶段恢复系统主题底色，避免窗口显示与 Vue 更新之间出现色差。
 */
function syncWindowTheme() {
    const dark = resolveThemeMode() === 'dark'
    const backgroundColor = dark ? '#141414' : '#fafafa'
    if (typeof wx.setBackgroundColor === 'function') {
        wx.setBackgroundColor({
            backgroundColor,
            backgroundColorTop: backgroundColor,
            backgroundColorBottom: backgroundColor,
            fail: () => {}
        })
    }
    if (typeof wx.setNavigationBarColor === 'function') {
        wx.setNavigationBarColor({
            frontColor: dark ? '#ffffff' : '#000000',
            backgroundColor,
            fail: () => {}
        })
    }
}

// 导航仍由页面内的 Vue 胶囊渲染；此原生入口只负责更早同步窗口主题，不添加遮罩。
Component({
    lifetimes: {
        attached: syncWindowTheme
    },
    pageLifetimes: {
        show: syncWindowTheme
    }
})
