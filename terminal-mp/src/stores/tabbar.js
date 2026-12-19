import { ref } from 'vue'
import { defineStore } from 'pinia'
import { TAB_ITEMS } from '@/constants/tabbar'

export const useTabBarStore = defineStore('tabbar', () => {
    const fromIndex = ref(-1)
    const fromPosition = ref(-1)
    const transitionFromDrag = ref(false)
    const toIndex = ref(-1)
    const transitionId = ref(0)
    const consumedId = ref(0)
    const activePath = ref('')
    const showTick = ref(0)

    /**
     * 将已注册栏目地址映射到指示器位置，排除非 Tab 页面。
     */
    function getTabIndex(path) {
        return TAB_ITEMS.findIndex(item => item.path === path)
    }

    /**
     * 保存跨页滑动的起止位置和手势来源，拖动切换时延续松手位置。
     */
    function beginTransition(fromPath, toPath, startPosition, fromDrag = false) {
        const sourceIndex = getTabIndex(fromPath)
        const targetIndex = getTabIndex(toPath)
        if (sourceIndex < 0 || targetIndex < 0 || sourceIndex === targetIndex) return

        fromIndex.value = sourceIndex
        fromPosition.value = Number.isFinite(startPosition)
                ? Math.min(Math.max(startPosition, 0), TAB_ITEMS.length - 1) : sourceIndex
        transitionFromDrag.value = fromDrag
        toIndex.value = targetIndex
        transitionId.value += 1
        return transitionId.value
    }

    /**
     * 通知栏目已进入前台，让首次挂载和缓存页面使用相同的动画入口。
     */
    function notifyTabShow(path) {
        if (getTabIndex(path) < 0) return
        activePath.value = path
        showTick.value += 1
    }

    /**
     * 为目标栏目读取尚未播放的过渡，避免返回页面时重复滑动。
     */
    function peekPendingTransition(targetIndex) {
        if (targetIndex < 0 || toIndex.value !== targetIndex || transitionId.value === consumedId.value) return null
        return {
            id: transitionId.value,
            fromIndex: fromIndex.value,
            fromPosition: fromPosition.value,
            fromDrag: transitionFromDrag.value,
            toIndex: toIndex.value
        }
    }

    /**
     * 结束已播放或切换失败的当前过渡，防止旧回调覆盖后续切换状态。
     */
    function consumeTransition(id) {
        if (id === transitionId.value) consumedId.value = id
    }

    return {
        fromIndex,
        fromPosition,
        transitionFromDrag,
        toIndex,
        transitionId,
        consumedId,
        activePath,
        showTick,
        getTabIndex,
        beginTransition,
        notifyTabShow,
        peekPendingTransition,
        consumeTransition
    }
})
