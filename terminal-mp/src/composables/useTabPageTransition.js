import { ref, watch } from 'vue'
import { onHide, onLoad, onShow } from '@dcloudio/uni-app'
import { useThemeStore } from '@/stores/theme'
import { useTabBarStore } from '@/stores/tabbar'

/**
 * 提前同步 Tab 页原生底色，并在每次显示时平滑呈现已有内容，保留列表和滚动状态。
 */
export function useTabPageTransition(currentPath) {
    const themeStore = useThemeStore()
    const tabbarStore = useTabBarStore()
    const contentEntryClass = ref('')
    let sequence = 0

    /**
     * 切栏前让旧正文轻退，并提前布置缓存目标页，避免先显示完整内容再启动动画。
     */
    function prepareContentTransition() {
        if (tabbarStore.transitionId === tabbarStore.consumedId) return
        const index = tabbarStore.getTabIndex(currentPath)
        const forward = tabbarStore.toIndex > tabbarStore.fromIndex
        if (index === tabbarStore.fromIndex) {
            contentEntryClass.value = forward ? 'is-leaving-left' : 'is-leaving-right'
        } else if (index === tabbarStore.toIndex) {
            contentEntryClass.value = forward ? 'is-prepared-right' : 'is-prepared-left'
        } else {
            contentEntryClass.value = ''
        }
    }

    prepareContentTransition()
    watch(() => tabbarStore.transitionId, prepareContentTransition, { flush: 'sync' })
    watch(() => tabbarStore.consumedId, () => {
        if (tabbarStore.consumedId !== tabbarStore.transitionId) return
        if (/^is-(leaving|prepared)-/.test(contentEntryClass.value)) contentEntryClass.value = ''
    })

    /**
     * 在原生页面首次显示之前应用用户主题，避免默认窗口底色先暴露。
     */
    function prepareTheme() {
        themeStore.initTheme()
        themeStore.applySystemTheme(themeStore.mode)
    }

    /**
     * 仅在菜单切栏时沿导航方向衔接正文入场，后台恢复或详情返回保持内容稳定。
     */
    function showContent() {
        themeStore.initTheme()
        // 微信可能在切换缓存 Tab 时恢复宿主窗口底色，不能沿用上次显示的同步缓存。
        themeStore.applySystemTheme(themeStore.mode, true)
        const index = tabbarStore.getTabIndex(currentPath)
        if (tabbarStore.toIndex !== index || tabbarStore.transitionId === tabbarStore.consumedId) {
            contentEntryClass.value = ''
            return
        }
        sequence += 1
        const direction = tabbarStore.toIndex > tabbarStore.fromIndex ? 'from-right' : 'from-left'
        contentEntryClass.value = `${sequence % 2 ? 'is-entering-a' : 'is-entering-b'} ${direction}`
    }

    onLoad(prepareTheme)
    onShow(showContent)
    onHide(() => {
        contentEntryClass.value = ''
    })

    return { contentEntryClass }
}
