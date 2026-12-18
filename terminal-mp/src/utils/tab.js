import { getActivePinia } from 'pinia'
import { DEFAULT_TAB, TAB_PATHS } from '@/constants/tabbar'
import { useTabBarStore } from '@/stores/tabbar'

/**
 * 微信使用自定义底栏入口，其他平台隐藏系统底栏以免与悬浮导航重叠。
 */
export function hideNativeTabBar() {
    // #ifndef MP-WEIXIN
    if (typeof uni.hideTabBar === 'function') {
        uni.hideTabBar({ animation: false, fail: () => {} })
    }
    // #endif
}

/**
 * 判断目标地址是否属于已注册的底部导航页面。
 */
export function isTabPage(path) {
    return TAB_PATHS.has(path)
}

/**
 * 通知栏目进入前台并记录访问顺序，为滑动动画和登录返回提供导航来源。
 */
export function trackTab(path) {
    hideNativeTabBar()
    if (!isTabPage(path)) return
    if (getActivePinia()) useTabBarStore().notifyTabShow(path)
    const savedTab = uni.getStorageSync('currentTab')
    const currentTab = isTabPage(savedTab) ? savedTab : DEFAULT_TAB
    if (currentTab === path) return

    uni.setStorageSync('previousTab', currentTab)
    uni.setStorageSync('currentTab', path)
}

/**
 * 返回上次访问的合法 Tab，历史记录无效时回到首页。
 */
export function getPreviousTab() {
    const previousTab = uni.getStorageSync('previousTab')
    return isTabPage(previousTab) ? previousTab : DEFAULT_TAB
}
