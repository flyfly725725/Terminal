import { onUnmounted, ref } from 'vue'
import { onHide, onLoad, onShow } from '@dcloudio/uni-app'
import { useThemeStore } from '@/stores/theme'
import { useTabBarStore } from '@/stores/tabbar'

/**
 * 提前同步 Tab 页原生底色，菜单切栏时轻柔呈现目标页正文，保留列表和滚动状态。
 */
export function useTabPageTransition(currentPath) {
    const themeStore = useThemeStore()
    const tabbarStore = useTabBarStore()
    const contentEntryClass = ref('')
    let sequence = 0
    let lastEntryId = null
    let entryTimer = null

    /**
     * 取消上一轮正文入场的清理任务，避免旧定时器覆盖新切栏的动画类。
     */
    function clearEntryTimer() {
        if (entryTimer !== null) {
            clearTimeout(entryTimer)
            entryTimer = null
        }
    }

    /**
     * 页面离开时清除正文入场，避免缓存页面再次显示时沿用旧的透明度。
     */
    function resetContentTransition() {
        clearEntryTimer()
        contentEntryClass.value = ''
    }

    /**
     * 在原生页面首次显示之前应用用户主题，避免默认窗口底色先暴露。
     */
    function prepareTheme() {
        themeStore.initTheme()
        themeStore.applySystemTheme(themeStore.mode)
    }

    /**
     * 仅在菜单切栏时为目标页正文淡入一次，后台恢复或详情返回保持内容稳定。
     */
    function showContent() {
        clearEntryTimer()
        themeStore.initTheme()
        // 微信可能在切换缓存 Tab 时恢复宿主窗口底色，不能沿用上次显示的同步缓存。
        themeStore.applySystemTheme(themeStore.mode, true)
        const pending = tabbarStore.peekPendingTransition(tabbarStore.getTabIndex(currentPath))
        if (!pending || pending.id === lastEntryId) {
            contentEntryClass.value = ''
            return
        }
        lastEntryId = pending.id
        sequence += 1
        contentEntryClass.value = sequence % 2 ? 'is-entering-a' : 'is-entering-b'
        entryTimer = setTimeout(() => {
            entryTimer = null
            contentEntryClass.value = ''
        }, 220)
    }

    onLoad(prepareTheme)
    onShow(showContent)
    onHide(resetContentTransition)
    onUnmounted(resetContentTransition)

    return { contentEntryClass }
}
