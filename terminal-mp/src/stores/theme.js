import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', () => {
    const mode = ref('light')
    const headerHeight = ref(88)
    const isDark = computed(() => mode.value === 'dark')
    const themeClass = computed(() => isDark.value ? 'theme-dark' : 'theme-light')
    const pageStyle = computed(() => {
        const background = isDark.value ? '#141414' : '#fafafa'
        const foreground = isDark.value ? '#f2f2f2' : '#0b0b0b'
        return `background-color: ${background}; color: ${foreground};`
    })
    const appliedPageThemes = new WeakMap()
    let initialized = false

    /**
     * 启用系统主题跟随并清理旧版手动偏好，避免升级后保留独立的深浅色设置。
     */
    function initTheme() {
        if (initialized) return
        initialized = true

        try {
            uni.removeStorageSync('terminal_theme_mode')
        } catch (error) {
            // 不再读取旧偏好，存储受限也不影响跟随系统。
        }
        syncSystemTheme()

        if (typeof uni.onThemeChange === 'function') {
            uni.onThemeChange(({ theme }) => {
                if (theme !== 'light' && theme !== 'dark') return
                mode.value = theme
                applySystemTheme(theme)
            })
        }
    }

    /**
     * 启动和返回前台时重新读取系统外观，补齐后台期间可能错过的主题变化。
     */
    function syncSystemTheme() {
        let systemMode
        try {
            systemMode = typeof uni.getAppBaseInfo === 'function' ? uni.getAppBaseInfo().theme : undefined
        } catch (error) {
            // 旧基础库继续使用兼容接口。
        }
        if (systemMode !== 'light' && systemMode !== 'dark') {
            try {
                systemMode = uni.getSystemInfoSync().theme
            } catch (error) {
                systemMode = 'light'
            }
        }

        mode.value = systemMode === 'dark' ? 'dark' : 'light'
        applySystemTheme(mode.value)
    }

    /**
     * 将页面主题同步到系统导航栏、下拉背景以及 H5 根节点。
     */
    function applySystemTheme(targetMode, force = false) {
        const dark = targetMode === 'dark'
        const backgroundColor = dark ? '#141414' : '#fafafa'
        const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
        const page = pages[pages.length - 1]
        const previous = page ? appliedPageThemes.get(page) : null
        const needsNativeUpdate = page && (force || previous?.mode !== targetMode)
        const applied = { mode: targetMode }
        if (needsNativeUpdate) appliedPageThemes.set(page, applied)
        if (needsNativeUpdate && typeof uni.setNavigationBarColor === 'function') {
            uni.setNavigationBarColor({
                frontColor: dark ? '#ffffff' : '#000000',
                backgroundColor,
                fail: () => {
                    if (appliedPageThemes.get(page) === applied) appliedPageThemes.delete(page)
                }
            })
        }
        if (needsNativeUpdate && typeof uni.setBackgroundColor === 'function') {
            uni.setBackgroundColor({
                backgroundColor,
                backgroundColorTop: backgroundColor,
                backgroundColorBottom: backgroundColor,
                fail: () => {
                    if (appliedPageThemes.get(page) === applied) appliedPageThemes.delete(page)
                }
            })
        }
        // #ifdef H5
        if (typeof document !== 'undefined') {
            document.documentElement.classList.toggle('theme-dark', dark)
            document.documentElement.classList.toggle('theme-light', !dark)
            document.documentElement.style.backgroundColor = backgroundColor
            document.documentElement.style.colorScheme = targetMode
            if (document.body) document.body.style.backgroundColor = backgroundColor
        }
        // #endif
    }

    /**
     * 保存顶部栏的实际像素高度，供页面吸顶内容避让。
     */
    function setHeaderHeight(height) {
        const nextHeight = Number(height)
        if (Number.isFinite(nextHeight) && nextHeight > 0) headerHeight.value = nextHeight
    }

    return {
        mode,
        headerHeight,
        isDark,
        themeClass,
        pageStyle,
        initTheme,
        syncSystemTheme,
        applySystemTheme,
        setHeaderHeight
    }
})
