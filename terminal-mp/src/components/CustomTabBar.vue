<template>
    <view class="custom-tabbar" :class="themeStore.themeClass">
        <view class="custom-tabbar-spacer" :style="spacerStyle" />
        <view v-show="!keyboardVisible" class="custom-tabbar-wrap" :style="wrapStyle">
            <view class="custom-tabbar-pill" role="tablist" aria-label="主导航">
                <view class="custom-tabbar-material" aria-hidden="true" />
                <view class="custom-tabbar-track" @touchstart="handleTouchStart"
                        @touchmove.stop.prevent="handleTouchMove" @touchend="handleTouchEnd"
                        @touchcancel="handleTouchCancel">
                    <view class="tab-indicator"
                            :class="{
                                'is-animated': (animationState.animated || pressPosition !== null)
                                        && dragPosition === null,
                                'is-pressed': glassTouch.pressed,
                                'is-dragging': dragPosition !== null
                            }"
                            :style="indicatorStyle" aria-hidden="true">
                        <view class="tab-press" :style="glassStyle">
                            <view class="tab-glass">
                                <view class="tab-refraction" />
                                <view class="tab-glass-highlight" />
                            </view>
                        </view>
                    </view>
                    <view class="tab-buttons">
                        <button v-for="(item, index) in TAB_ITEMS" :key="item.key" class="tab-button"
                                :class="{ 'is-active': visualActiveIndex === index }" role="tab" hover-class="none"
                                :aria-selected="current === item.path" :aria-label="item.label"
                                @click="selectTab(item.path)">
                            <view class="tab-icon" :class="`icon-${item.key}`" aria-hidden="true">
                                <view class="icon-part part-one" />
                                <view class="icon-part part-two" />
                                <view class="icon-part part-three" />
                                <view class="icon-part part-four" />
                            </view>
                            <text class="tab-label">{{ item.label }}</text>
                        </button>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { computed, getCurrentInstance, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { onHide } from '@dcloudio/uni-app'
import { TAB_ITEMS } from '@/constants/tabbar'
import { useTabBarStore } from '@/stores/tabbar'
import { useThemeStore } from '@/stores/theme'
import { hideNativeTabBar, isTabPage } from '@/utils/tab'

const props = defineProps({
    current: { type: String, required: true }
})

const themeStore = useThemeStore()
const component = getCurrentInstance()
const tabbarStore = useTabBarStore()
const currentIndex = computed(() => tabbarStore.getTabIndex(props.current))
const initialTransition = tabbarStore.peekPendingTransition(currentIndex.value)
const animationState = ref({
    index: initialTransition ? initialTransition.fromPosition : currentIndex.value,
    animated: false,
    direction: 1,
    distance: 1
})
const bottomInset = ref(10)
const keyboardVisible = ref(false)
const dragPosition = ref(null)
const pressPosition = ref(null)
const releaseLift = ref(initialTransition ? 1 : 0)
const glassTouch = ref({ pressed: false, deformation: 0, direction: 0, lightX: 50, lightY: 25 })
const indicatorPosition = computed(() => dragPosition.value ?? pressPosition.value ?? animationState.value.index)
const visualActiveIndex = computed(() => Math.round(indicatorPosition.value))
const indicatorStyle = computed(() => ({
    width: `${100 / TAB_ITEMS.length}%`,
    transform: `translateX(${indicatorPosition.value * 100}%)`,
    '--tabbar-glass-origin': animationState.value.direction > 0 ? '25% 50%' : '75% 50%',
    '--tabbar-glass-stretch': Math.min(1.12 + animationState.value.distance * 0.03, 1.24)
}))
const glassStyle = computed(() => {
    const lift = glassTouch.value.pressed ? 1 : releaseLift.value
    const deformation = glassTouch.value.pressed ? glassTouch.value.deformation : 0
    const scaleX = 1 + lift * 0.14 + deformation * 0.12
    const scaleY = 1 + lift * 0.22 - deformation * 0.08
    const skew = -glassTouch.value.direction * deformation * 2.5
    const origin = indicatorPosition.value / (TAB_ITEMS.length - 1) * 100
    return {
        transform: `scale(${scaleX.toFixed(3)}, ${scaleY.toFixed(3)}) skewX(${skew.toFixed(2)}deg)`,
        transformOrigin: `${origin}% 50%`,
        '--tabbar-light-x': `${glassTouch.value.lightX}%`,
        '--tabbar-light-y': `${glassTouch.value.lightY}%`,
        '--tabbar-refraction-offset': `${(glassTouch.value.direction * deformation * 7).toFixed(2)}rpx`
    }
})
const wrapStyle = computed(() => ({ paddingBottom: `${bottomInset.value}px` }))
const spacerStyle = computed(() => ({ height: `calc(max(144rpx, 72px) + ${bottomInset.value}px)` }))
let keyboardListening = false
let resizeListening = false
let transitionTimer = null
let transitionVersion = 0
let trackRect = null
let touchGesture = null
let suppressClickUntil = 0
let disposed = false
let navigationTimer = null
let navigationVersion = 0
let pendingNavigationId = null

/**
 * 取消尚未提交的菜单导航，快速连点、离开或卸载时保留最后一次有效操作。
 */
function cancelPendingNavigation() {
    navigationVersion += 1
    if (navigationTimer !== null) {
        clearTimeout(navigationTimer)
        navigationTimer = null
    }
    if (pendingNavigationId !== null) {
        tabbarStore.consumeTransition(pendingNavigationId)
        pendingNavigationId = null
    }
}

/**
 * 读取窗口底部安全区并收紧胶囊离底距离，旧基础库使用兼容接口。
 */
function updateBottomInset() {
    for (const api of ['getWindowInfo', 'getSystemInfoSync']) {
        try {
            if (typeof uni[api] !== 'function') continue
            const info = uni[api]()
            const safeBottom = Number(info.safeAreaInsets?.bottom
                    ?? (info.safeArea?.bottom != null ? info.screenHeight - info.safeArea.bottom : NaN))
            if (!Number.isFinite(safeBottom)) continue
            bottomInset.value = safeBottom > 0 ? Math.max(12, Math.round(safeBottom - 15)) : 10
            return
        } catch (error) {
            // 窗口信息不可用时尝试旧接口，最终保留默认贴底距离。
        }
    }
    bottomInset.value = 10
}

/**
 * 取消尚未开始的滑动，避免快速切栏或卸载后执行旧动画。
 */
function clearTransitionTimer() {
    transitionVersion += 1
    if (transitionTimer !== null) {
        clearTimeout(transitionTimer)
        transitionTimer = null
    }
}

/**
 * 在关闭过渡后同步高亮和文字位置，保证切入页面的首帧稳定。
 */
function resetIndicator(index) {
    animationState.value = { index, animated: false, direction: 1, distance: 1 }
}

/**
 * 测量当前组件的实际轨道，供拖动按手指所在位置定位高亮背景。
 */
function measureTrack() {
    if (disposed || typeof uni.createSelectorQuery !== 'function') return
    try {
        uni.createSelectorQuery().in(component.proxy).select('.custom-tabbar-track')
                .boundingClientRect((rect) => {
                    if (disposed || !Number.isFinite(rect?.left) || !(rect?.width > 0)) return
                    trackRect = { left: rect.left, top: rect.top, width: rect.width, height: rect.height }
                    if (touchGesture && !touchGesture.rect) touchGesture.rect = trackRect
                }).exec()
    } catch (error) {
        // 首帧尚未提供节点时保留窗口尺寸兜底，后续显示时重新测量。
    }
}

/**
 * 轨道尚未完成测量时，按当前胶囊的左右间距和内边距提供首帧触摸定位。
 */
function getGestureTrack() {
    if (trackRect) return trackRect
    for (const api of ['getWindowInfo', 'getSystemInfoSync']) {
        try {
            if (typeof uni[api] !== 'function') continue
            const width = Number(uni[api]().windowWidth)
            if (!(width > 0)) continue
            const left = width * 37 / 750 + 1.5
            return { left, width: width - left * 2 }
        } catch (error) {
            // 窗口不可用时继续尝试兼容接口，点击导航不依赖测量结果。
        }
    }
    return null
}

/**
 * 清除本页手势预览，避免缓存页面保留上一轮尚未提交的触摸位置。
 */
function resetTouchState() {
    touchGesture = null
    dragPosition.value = null
    pressPosition.value = null
    releaseLift.value = 0
    glassTouch.value = { pressed: false, deformation: 0, direction: 0, lightX: 50, lightY: 25 }
}

/**
 * 按触点位置与移动速度调整玻璃形变和反光，移动停止时逐步减小拉伸。
 */
function updateGlassTouch(x, y) {
    const rect = touchGesture?.rect
    const now = Date.now()
    const previousX = touchGesture?.lastX ?? x
    const elapsed = Math.max(now - (touchGesture?.lastTime ?? now), 16)
    const velocity = Math.min(Math.abs(x - previousX) / elapsed / 1.5, 1)
    const deformation = touchGesture?.dragging
            ? glassTouch.value.deformation * 0.35 + velocity * 0.65 : 0
    const itemWidth = rect?.width / TAB_ITEMS.length
    const lightX = itemWidth > 0
            ? Math.min(Math.max((x - rect.left - indicatorPosition.value * itemWidth)
                    / itemWidth * 100, 8), 92) : 50
    const lightY = Number.isFinite(rect?.top) && rect?.height > 0
            ? Math.min(Math.max((y - rect.top) / rect.height * 100, 8), 92) : 25
    glassTouch.value = {
        pressed: true,
        deformation,
        direction: x === previousX ? glassTouch.value.direction : Math.sign(x - previousX),
        lightX,
        lightY
    }
    if (touchGesture) {
        touchGesture.lastX = x
        touchGesture.lastTime = now
    }
}

/**
 * 从松手或取消的位置吸附回当前栏目，不触发重复点击时的回顶行为。
 */
function settleCurrentTab(position) {
    clearTransitionTimer()
    resetIndicator(position)
    const version = transitionVersion
    nextTick(() => {
        if (disposed || version !== transitionVersion) return
        animationState.value = {
            index: currentIndex.value,
            animated: true,
            direction: Math.sign(currentIndex.value - position),
            distance: Math.abs(currentIndex.value - position)
        }
    })
}

/**
 * 单指按下时放大对应菜单的玻璃气泡，横向超过阈值后启动连续跟手。
 */
function handleTouchStart(event) {
    cancelPendingNavigation()
    if (touchGesture) handleTouchCancel()
    if (keyboardVisible.value || event.touches?.length !== 1) return
    const touch = event.touches[0]
    const x = Number(touch.clientX ?? touch.pageX)
    const y = Number(touch.clientY ?? touch.pageY)
    if (!Number.isFinite(x) || !Number.isFinite(y)) return
    suppressClickUntil = 0
    clearTransitionTimer()
    releaseLift.value = 0
    const pending = tabbarStore.peekPendingTransition(currentIndex.value)
    if (pending) tabbarStore.consumeTransition(pending.id)
    touchGesture = {
        id: touch.identifier,
        startX: x,
        startY: y,
        dragging: false,
        rejected: false,
        rect: getGestureTrack()
    }
    const rect = touchGesture.rect
    if (rect?.width > 0) {
        const index = Math.floor((x - rect.left) / (rect.width / TAB_ITEMS.length))
        pressPosition.value = Math.min(Math.max(index, 0), TAB_ITEMS.length - 1)
    }
    updateGlassTouch(x, y)
    measureTrack()
}

/**
 * 按单指横向位移实时更新连续位置，限制边界并排除纵向滑动。
 */
function updateDragPosition(touch) {
    if (!touchGesture || touchGesture.rejected || !touch) return
    const x = Number(touch.clientX ?? touch.pageX)
    const y = Number(touch.clientY ?? touch.pageY)
    if (!Number.isFinite(x) || !Number.isFinite(y)) return
    if (!touchGesture.dragging) {
        const deltaX = Math.abs(x - touchGesture.startX)
        const deltaY = Math.abs(y - touchGesture.startY)
        if (Math.max(deltaX, deltaY) < 6) return
        if (deltaY > deltaX) {
            touchGesture.rejected = true
            const position = indicatorPosition.value
            pressPosition.value = null
            glassTouch.value = { pressed: false, deformation: 0, direction: 0, lightX: 50, lightY: 25 }
            settleCurrentTab(position)
            return
        }
        touchGesture.dragging = true
        clearTransitionTimer()
        const pending = tabbarStore.peekPendingTransition(currentIndex.value)
        if (pending) tabbarStore.consumeTransition(pending.id)
    }
    const rect = touchGesture.rect
    if (!rect || !(rect.width > 0)) return
    const position = (x - rect.left) / (rect.width / TAB_ITEMS.length) - 0.5
    dragPosition.value = Math.min(Math.max(position, 0), TAB_ITEMS.length - 1)
    updateGlassTouch(x, y)
}

/**
 * 跟踪同一根手指，拖动时直接绘制高亮位置，不执行栏目路由切换。
 */
function handleTouchMove(event) {
    if (!touchGesture) return
    if (event.touches?.length !== 1) {
        handleTouchCancel()
        return
    }
    const touch = event.touches[0]
    if (touch.identifier !== touchGesture.id) return
    updateDragPosition(touch)
}

/**
 * 松手后提交按压或拖动选择，恢复气泡尺寸并拦截随后生成的重复点击。
 */
function handleTouchEnd(event) {
    if (!touchGesture) return
    if (event.touches?.length) {
        handleTouchCancel()
        return
    }
    const touch = event.changedTouches?.find(item => item.identifier === touchGesture.id)
    updateDragPosition(touch)
    const gesture = touchGesture
    const position = dragPosition.value ?? pressPosition.value
    resetTouchState()
    if (!gesture.dragging && !gesture.rejected && position === null) return
    suppressClickUntil = Date.now() + 400
    if (gesture.rejected || position === null) return
    activateTab(TAB_ITEMS[Math.round(position)].path, position, !gesture.dragging)
}

/**
 * 触摸被系统中断或出现多指时回到当前栏目，避免误提交导航。
 */
function handleTouchCancel() {
    const position = dragPosition.value ?? pressPosition.value
    const pressed = glassTouch.value.pressed
    if (touchGesture) suppressClickUntil = Date.now() + 400
    resetTouchState()
    if (position !== null || pressed) settleCurrentTab(position ?? animationState.value.index)
}

/**
 * 窗口尺寸改变时重新测量轨道并取消旧坐标下的拖动，保持定位准确。
 */
function handleWindowResize() {
    trackRect = null
    handleTouchCancel()
    nextTick(measureTrack)
}

/**
 * 先绘制来源栏目，再按切换方向播放玻璃拉伸回弹，并消费本次过渡。
 */
function runPendingTransition() {
    clearTransitionTimer()
    const pending = tabbarStore.peekPendingTransition(currentIndex.value)
    if (!pending) {
        releaseLift.value = 0
        resetIndicator(currentIndex.value)
        return
    }

    resetIndicator(pending.fromPosition)
    releaseLift.value = 1
    const version = transitionVersion
    nextTick(() => {
        if (version !== transitionVersion || tabbarStore.activePath !== props.current) return
        transitionTimer = setTimeout(() => {
            if (version !== transitionVersion) return
            transitionTimer = null
            const latest = tabbarStore.peekPendingTransition(currentIndex.value)
            if (latest?.id !== pending.id || tabbarStore.activePath !== props.current) return
            releaseLift.value = 0
            animationState.value = {
                index: currentIndex.value,
                animated: true,
                direction: Math.sign(pending.toIndex - pending.fromPosition),
                distance: Math.abs(pending.toIndex - pending.fromPosition)
            }
            tabbarStore.consumeTransition(pending.id)
        }, 32)
    })
}

watch(() => tabbarStore.transitionId, () => {
    resetTouchState()
    clearTransitionTimer()
    const pending = tabbarStore.peekPendingTransition(currentIndex.value)
    resetIndicator(pending ? pending.fromPosition : currentIndex.value)
}, { flush: 'sync' })

watch(() => tabbarStore.showTick, () => {
    resetTouchState()
    if (tabbarStore.activePath === props.current) {
        nextTick(measureTrack)
        runPendingTransition()
    } else {
        clearTransitionTimer()
    }
})

/**
 * 切换到指定栏目，重复点击当前栏目时平滑返回页面顶部。
 */
function selectTab(path) {
    if (Date.now() < suppressClickUntil) return
    activateTab(path)
}

/**
 * 提交点击或拖动选择，跨页动画从连续拖动位置开始，失败时恢复当前栏目。
 */
function activateTab(path, startPosition, scrollOnRepeat = !Number.isFinite(startPosition)) {
    if (!isTabPage(path)) return
    cancelPendingNavigation()
    hideNativeTabBar()
    if (path === props.current) {
        settleCurrentTab(Number.isFinite(startPosition) ? startPosition : currentIndex.value)
        if (scrollOnRepeat) {
            uni.pageScrollTo({ scrollTop: 0, duration: 240 })
        }
        return
    }
    const id = tabbarStore.beginTransition(props.current, path, startPosition)
    if (Number.isFinite(startPosition)) resetIndicator(startPosition)
    pendingNavigationId = id
    const version = navigationVersion
    nextTick(() => {
        if (disposed || version !== navigationVersion) return
        // 先提交正文轻退，再切换原生页面；不延迟手指拖动或玻璃按压反馈。
        navigationTimer = setTimeout(() => {
            navigationTimer = null
            if (disposed || version !== navigationVersion) return
            pendingNavigationId = null
            uni.switchTab({
                url: path,
                fail: () => {
                    if (tabbarStore.transitionId !== id) return
                    tabbarStore.consumeTransition(id)
                    settleCurrentTab(Number.isFinite(startPosition) ? startPosition : currentIndex.value)
                }
            })
        }, 140)
    })
}

/**
 * 输入键盘弹出时收起悬浮导航，避免遮挡输入区域。
 */
function handleKeyboardHeightChange({ height }) {
    keyboardVisible.value = Number(height) > 0
    if (keyboardVisible.value) handleTouchCancel()
}

updateBottomInset()

onMounted(() => {
    hideNativeTabBar()
    runPendingTransition()
    nextTick(measureTrack)
    if (typeof uni.onWindowResize === 'function') {
        uni.onWindowResize(handleWindowResize)
        resizeListening = true
    }
    if (typeof uni.onKeyboardHeightChange === 'function') {
        uni.onKeyboardHeightChange(handleKeyboardHeightChange)
        keyboardListening = true
    }
})

onHide(cancelPendingNavigation)

onUnmounted(() => {
    disposed = true
    cancelPendingNavigation()
    resetTouchState()
    clearTransitionTimer()
    if (keyboardListening && typeof uni.offKeyboardHeightChange === 'function') {
        uni.offKeyboardHeightChange(handleKeyboardHeightChange)
    }
    if (resizeListening && typeof uni.offWindowResize === 'function') {
        uni.offWindowResize(handleWindowResize)
    }
})
</script>

<style lang="scss" scoped>
.custom-tabbar {
    --beui-tabbar-selected-bg: rgba(23, 23, 23, 0.045);
    --beui-tabbar-glass-surface: rgba(252, 252, 252, 0.20);
    --beui-tabbar-glass-top: rgba(255, 255, 255, 0.40);
    --beui-tabbar-glass-bottom: rgba(255, 255, 255, 0.025);
    --beui-tabbar-glass-rim: rgba(255, 255, 255, 0.86);
    --beui-tabbar-glass-edge: rgba(11, 11, 11, 0.11);
    --beui-tabbar-glass-shadow: rgba(11, 11, 11, 0.10);
    --beui-tabbar-glass-sheen: rgba(255, 255, 255, 0.55);
}

.custom-tabbar.theme-dark {
    --beui-tabbar-selected-bg: rgba(245, 245, 245, 0.07);
    --beui-tabbar-glass-surface: rgba(28, 28, 28, 0.22);
    --beui-tabbar-glass-top: rgba(255, 255, 255, 0.16);
    --beui-tabbar-glass-bottom: rgba(255, 255, 255, 0.015);
    --beui-tabbar-glass-rim: rgba(255, 255, 255, 0.38);
    --beui-tabbar-glass-edge: rgba(255, 255, 255, 0.18);
    --beui-tabbar-glass-shadow: rgba(0, 0, 0, 0.22);
    --beui-tabbar-glass-sheen: rgba(255, 255, 255, 0.24);
}

.custom-tabbar-wrap {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 60;
    padding-bottom: 10px;
    pointer-events: none;
}

.custom-tabbar-pill {
    position: relative;
    z-index: 0;
    display: flex;
    align-items: center;
    pointer-events: auto;
    margin: 0 calc(28rpx + 1.5px);
    padding: 8rpx;
    border-radius: 9999rpx;
    background: transparent;
    border: 1rpx solid var(--beui-border-strong);
    box-shadow: inset 0 1rpx 0 var(--beui-tabbar-glass-rim), var(--beui-tabbar-shadow);
}

.custom-tabbar-material {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    z-index: 0;
    border-radius: inherit;
    background: var(--beui-tabbar-glass-surface);
    backdrop-filter: blur(10px) saturate(180%);
    -webkit-backdrop-filter: blur(10px) saturate(180%);
    pointer-events: none;
}

.custom-tabbar-spacer {
    height: calc(max(144rpx, 72px) + 10px);
}

.custom-tabbar-track {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    width: 100%;
    touch-action: none;
    user-select: none;
    -webkit-user-select: none;
}

.tab-indicator {
    position: absolute;
    top: 0;
    bottom: 0;
    left: 0;
    z-index: 0;
    border-radius: 9999rpx;
    pointer-events: none;
    transition: none;
}

.tab-indicator.is-animated {
    transition: transform 0.62s cubic-bezier(0.25, 0.68, 0.3, 1);
}

.tab-press {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    border-radius: 9999rpx;
    transition: transform 0.52s cubic-bezier(0.22, 1.08, 0.32, 1);
}

.tab-indicator.is-pressed .tab-press {
    transition: transform 0.20s cubic-bezier(0.2, 0.75, 0.3, 1);
}

.tab-indicator.is-dragging .tab-press {
    transition: transform 0.08s linear;
}

.tab-glass {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    overflow: hidden;
    border: 1rpx solid var(--beui-tabbar-glass-edge);
    border-radius: inherit;
    background: radial-gradient(ellipse at var(--tabbar-light-x, 50%) var(--tabbar-light-y, 25%),
            var(--beui-tabbar-glass-top), transparent 70%),
            linear-gradient(145deg, transparent 30%, var(--beui-tabbar-glass-bottom)),
            var(--beui-tabbar-selected-bg);
    box-shadow: inset 1rpx 2rpx 1rpx var(--beui-tabbar-glass-rim),
            inset -1rpx -2rpx 4rpx var(--beui-tabbar-glass-edge),
            0 4rpx 12rpx var(--beui-tabbar-glass-shadow);
    transform-origin: var(--tabbar-glass-origin);
}

.tab-refraction,
.tab-glass-highlight {
    position: absolute;
    pointer-events: none;
}

.tab-glass::before {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    border: 1rpx solid var(--beui-tabbar-glass-rim);
    border-right-color: transparent;
    border-bottom-color: transparent;
    border-radius: inherit;
    pointer-events: none;
}

.tab-refraction {
    top: -40%;
    left: -30%;
    width: 160%;
    height: 180%;
    background: radial-gradient(ellipse at var(--tabbar-light-x, 50%) var(--tabbar-light-y, 25%),
            transparent 38%, var(--beui-tabbar-glass-bottom) 45%, var(--beui-tabbar-glass-rim) 53%, transparent 60%);
    opacity: 0.45;
    transform: translateX(var(--tabbar-refraction-offset, 0rpx));
}

.tab-glass-highlight {
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    background: radial-gradient(ellipse at var(--tabbar-light-x, 50%) var(--tabbar-light-y, 25%),
            var(--beui-tabbar-glass-sheen), transparent 62%);
    opacity: 0;
}

.tab-indicator.is-animated .tab-glass {
    animation: tabbar-liquid-settle 0.62s cubic-bezier(0.25, 0.68, 0.3, 1) both;
}

.tab-indicator.is-animated .tab-glass-highlight {
    animation: tabbar-liquid-sheen 0.62s ease-in-out both;
}

.tab-indicator.is-pressed .tab-glass,
.tab-indicator.is-pressed .tab-glass-highlight {
    animation: none;
}

.tab-indicator.is-pressed .tab-glass {
    box-shadow: inset 0 2rpx 2rpx var(--beui-tabbar-glass-rim),
            inset 0 -2rpx 4rpx var(--beui-tabbar-glass-edge),
            0 8rpx 18rpx var(--beui-tabbar-glass-shadow);
}

.tab-indicator.is-pressed .tab-refraction {
    opacity: 0.72;
}

.tab-indicator.is-pressed .tab-glass-highlight {
    opacity: 0.45;
}

@keyframes tabbar-liquid-settle {
    0% { transform: scale(1, 1); }
    40% { transform: scale(var(--tabbar-glass-stretch), 0.90); }
    78% { transform: scale(0.98, 1.02); }
    100% { transform: scale(1, 1); }
}

@keyframes tabbar-liquid-sheen {
    0% { transform: translateX(-100%); opacity: 0; }
    40% { opacity: 0.60; }
    100% { transform: translateX(100%); opacity: 0; }
}

.tab-buttons {
    position: relative;
    z-index: 1;
    display: flex;
    width: 100%;
}

.tab-button {
    position: relative;
    display: flex;
    flex: 1 1 0;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6rpx;
    min-width: 0;
    min-height: 56px;
    margin: 0;
    padding: 12rpx 0;
    border: 0;
    border-radius: 9999rpx;
    color: var(--beui-muted-foreground);
    background: transparent;
    line-height: 1.2;
}

.tab-button::after { border: 0; }
.tab-button.is-active { color: var(--beui-primary); }
.tab-label { font-size: 20rpx; font-weight: 600; }

.tab-icon {
    position: relative;
    width: 32rpx;
    height: 32rpx;
    color: inherit;
}

.tab-label,
.tab-icon {
    color: var(--beui-muted-foreground);
}

.tab-button.is-active .tab-label,
.tab-button.is-active .tab-icon {
    color: var(--beui-primary);
}

@media (prefers-reduced-motion: reduce) {
    .tab-indicator.is-animated,
    .tab-press,
    .tab-indicator.is-pressed .tab-press,
    .tab-indicator.is-dragging .tab-press {
        transition: none;
    }

    .tab-indicator.is-animated .tab-glass,
    .tab-indicator.is-animated .tab-glass-highlight {
        animation: none;
    }
}

.icon-part { position: absolute; display: none; box-sizing: border-box; }

.icon-category .icon-part {
    display: block;
    width: 13rpx;
    height: 13rpx;
    border: 2rpx solid currentColor;
    border-radius: 4rpx;
}

.icon-category .part-one { top: 0; left: 0; }
.icon-category .part-two { top: 0; right: 0; }
.icon-category .part-three { bottom: 0; left: 0; }
.icon-category .part-four { bottom: 0; right: 0; }

.icon-tag .part-one {
    display: block;
    top: 5rpx;
    left: 3rpx;
    width: 27rpx;
    height: 23rpx;
    border: 2rpx solid currentColor;
    border-radius: 5rpx 9rpx 5rpx 5rpx;
    transform: rotate(-40deg);
}

.icon-tag .part-two {
    display: block;
    top: 9rpx;
    right: 8rpx;
    width: 4rpx;
    height: 4rpx;
    border-radius: 50%;
    background: currentColor;
}

.icon-home .part-one {
    display: block;
    top: 2rpx;
    left: 5rpx;
    width: 23rpx;
    height: 23rpx;
    border-top: 2rpx solid currentColor;
    border-left: 2rpx solid currentColor;
    border-radius: 3rpx 0 0;
    transform: rotate(45deg);
}

.icon-home .part-two {
    display: block;
    bottom: 0;
    left: 4rpx;
    width: 24rpx;
    height: 20rpx;
    border: 2rpx solid currentColor;
    border-top: 0;
    border-radius: 0 0 4rpx 4rpx;
}

.icon-home .part-three {
    display: block;
    bottom: 0;
    left: 12rpx;
    width: 8rpx;
    height: 12rpx;
    border: 2rpx solid currentColor;
    border-bottom: 0;
    border-radius: 3rpx 3rpx 0 0;
}

.icon-about { border: 2rpx solid currentColor; border-radius: 50%; }

.icon-about .part-one {
    display: block;
    top: 6rpx;
    left: 12rpx;
    width: 4rpx;
    height: 4rpx;
    border-radius: 50%;
    background: currentColor;
}

.icon-about .part-two {
    display: block;
    top: 13rpx;
    left: 12rpx;
    width: 4rpx;
    height: 10rpx;
    border-radius: 2rpx;
    background: currentColor;
}

.icon-profile .part-one {
    display: block;
    top: 0;
    left: 9rpx;
    width: 14rpx;
    height: 14rpx;
    border: 2rpx solid currentColor;
    border-radius: 50%;
}

.icon-profile .part-two {
    display: block;
    bottom: 0;
    left: 2rpx;
    width: 28rpx;
    height: 15rpx;
    border: 2rpx solid currentColor;
    border-radius: 16rpx 16rpx 5rpx 5rpx;
}

</style>
