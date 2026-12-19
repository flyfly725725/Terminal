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
                                'is-instant': animationState.instant,
                                'is-sliding': animationState.sliding,
                                'is-lifted': releaseLift > 0,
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
const INDICATOR_PAINT_TIMEOUT_MS = 64
const INDICATOR_FRAME_MS = 16
const currentIndex = computed(() => tabbarStore.getTabIndex(props.current))
const initialTransition = tabbarStore.peekPendingTransition(currentIndex.value)
const animationState = ref({
    index: initialTransition?.fromPosition ?? currentIndex.value,
    instant: Boolean(initialTransition),
    sliding: false,
    delta: initialTransition ? currentIndex.value - initialTransition.fromPosition : 0
})
const bottomInset = ref(10)
const keyboardVisible = ref(false)
const dragPosition = ref(null)
const releaseLift = ref(initialTransition?.fromDrag ? 1 : 0)
const glassTouch = ref({ pressed: false, deformation: 0, direction: 0, lightX: 50, lightY: 25 })
const indicatorPosition = computed(() => dragPosition.value ?? animationState.value.index)
const visualActiveIndex = computed(() => Math.round(indicatorPosition.value))
const slideDuration = computed(() => {
    const distance = Math.abs(animationState.value.delta)
    if (distance <= 1) return 380
    return distance <= 2 ? 450 : 500
})
const indicatorStyle = computed(() => {
    const delta = animationState.value.delta
    const stretch = Math.min(1.12 + Math.max(0, Math.abs(delta) - 1) * 0.04, 1.22)
    const movingLeft = delta < 0
    return {
        width: `${100 / TAB_ITEMS.length}%`,
        transform: `translateX(${indicatorPosition.value * 100}%)`,
        '--tabbar-slide-duration': `${slideDuration.value}ms`,
        '--tabbar-glide-stretch': stretch.toFixed(2),
        '--tabbar-glass-origin': movingLeft ? '72% 50%' : '28% 50%',
        '--tabbar-sheen-from': movingLeft ? '100%' : '-100%',
        '--tabbar-sheen-to': movingLeft ? '-100%' : '100%'
    }
})
const glassStyle = computed(() => {
    const lift = glassTouch.value.pressed ? 1 : releaseLift.value
    const deformation = glassTouch.value.pressed ? glassTouch.value.deformation : 0
    const scaleX = 1 + lift * 0.10 + deformation * 0.10
    const scaleY = 1 + lift * 0.18 - deformation * 0.06
    const skew = -glassTouch.value.direction * deformation * 2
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
let pendingIndicatorId = null
let hiddenAtShowTick = -1
let trackRect = null
let touchGesture = null
let suppressClickUntil = 0
let disposed = false
let navigationVersion = 0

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
 * 取消玻璃滑动的回执和定时任务，避免快速切栏或离开页面时执行旧动画。
 */
function clearTransitionTimer() {
    transitionVersion += 1
    pendingIndicatorId = null
    if (transitionTimer !== null) {
        clearTimeout(transitionTimer)
        transitionTimer = null
    }
}

/**
 * 静默放置高亮起点，同步选中文字并提前设置滑动距离和方向。
 */
function resetIndicator(index) {
    animationState.value = { index, instant: true, sliding: false, delta: currentIndex.value - index }
}

/**
 * 等待渲染层布局回执后恢复过渡，留出一帧再提交滑动终点。
 */
function waitForIndicatorPaint(version, callback) {
    nextTick(() => {
        if (disposed || version !== transitionVersion) return
        let done = false

        /**
         * 让布局回执和超时兜底共用一次起滑机会，防止迟到的回执重复播放。
         */
        function finish() {
            if (done || disposed || version !== transitionVersion) return
            done = true
            clearTimeout(transitionTimer)
            animationState.value.instant = false
            transitionTimer = setTimeout(() => {
                if (version !== transitionVersion) return
                transitionTimer = null
                callback()
            }, INDICATOR_FRAME_MS)
        }

        transitionTimer = setTimeout(finish, INDICATOR_PAINT_TIMEOUT_MS)
        try {
            uni.createSelectorQuery().in(component.proxy).select('.tab-indicator')
                    .boundingClientRect(rect => {
                        if (rect) finish()
                    }).exec()
        } catch (error) {
            // 查询不可用时仍由超时兜底推进起滑。
        }
    })
}

/**
 * 让玻璃沿松手或来源位置吸附到当前栏目，落定后恢复静息材质。
 */
function animateIndicator() {
    const index = currentIndex.value
    releaseLift.value = 0
    animationState.value.index = index
    if (animationState.value.delta === 0) return
    animationState.value.sliding = true
    const version = transitionVersion
    transitionTimer = setTimeout(() => {
        if (version !== transitionVersion) return
        transitionTimer = null
        animationState.value.sliding = false
    }, slideDuration.value)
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
 * 从松手或取消的位置吸附回当前栏目，到位的气泡只恢复尺寸。
 */
function settleCurrentTab(position) {
    clearTransitionTimer()
    if (position === currentIndex.value) {
        releaseLift.value = 0
        if (animationState.value.index !== position || animationState.value.sliding) resetIndicator(position)
        return
    }
    resetIndicator(position)
    waitForIndicatorPaint(transitionVersion, animateIndicator)
}

/**
 * 记录轻点目标，按下当前栏目时才让玻璃在原地隆起。
 */
function handleTouchStart(event) {
    navigationVersion += 1
    if (touchGesture) handleTouchCancel()
    if (event.touches?.length > 1) suppressClickUntil = Date.now() + 400
    if (keyboardVisible.value || event.touches?.length !== 1) return
    const touch = event.touches[0]
    const x = Number(touch.clientX ?? touch.pageX)
    const y = Number(touch.clientY ?? touch.pageY)
    if (!Number.isFinite(x) || !Number.isFinite(y)) return
    suppressClickUntil = 0
    const rect = getGestureTrack()
    const itemWidth = rect?.width / TAB_ITEMS.length
    const pressedIndex = itemWidth > 0
            ? Math.min(Math.max(Math.floor((x - rect.left) / itemWidth), 0), TAB_ITEMS.length - 1) : -1
    touchGesture = {
        id: touch.identifier,
        startX: x,
        startY: y,
        lastX: x,
        lastTime: Date.now(),
        pressedIndex,
        dragging: false,
        rejected: false,
        rect
    }
    if (pressedIndex === currentIndex.value && pressedIndex >= 0) {
        clearTransitionTimer()
        const pending = tabbarStore.peekPendingTransition(currentIndex.value)
        if (pending) tabbarStore.consumeTransition(pending.id)
        releaseLift.value = 0
        if (animationState.value.index !== pressedIndex || animationState.value.sliding) resetIndicator(pressedIndex)
        updateGlassTouch(x, y)
    }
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
        if (Math.max(deltaX, deltaY) <= 6) return
        if (deltaY > deltaX) {
            touchGesture.rejected = true
            glassTouch.value = { pressed: false, deformation: 0, direction: 0, lightX: 50, lightY: 25 }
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
 * 松手时立即导航，轻点从当前栏目起滑，拖动从实际松手位置吸附。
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
    const position = dragPosition.value
    const index = gesture.dragging ? (position === null ? -1 : Math.round(position)) : gesture.pressedIndex
    resetTouchState()
    if (!gesture.dragging && !gesture.rejected && index < 0) return
    suppressClickUntil = Date.now() + 400
    if (gesture.rejected || index < 0) return
    activateTab(TAB_ITEMS[index].path, position ?? currentIndex.value, gesture.dragging)
}

/**
 * 触摸被系统中断或出现多指时回到当前栏目，避免误提交导航。
 */
function handleTouchCancel() {
    const position = dragPosition.value
    if (touchGesture) suppressClickUntil = Date.now() + 400
    resetTouchState()
    if (position !== null) settleCurrentTab(position)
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
 * 先绘制滑动起点，再移到当前栏目，只有真实拖动才延续松手时的抬升。
 */
function runPendingTransition() {
    if (disposed || tabbarStore.activePath !== props.current || hiddenAtShowTick === tabbarStore.showTick) return
    clearTransitionTimer()
    const pending = tabbarStore.peekPendingTransition(currentIndex.value)
    if (!pending) {
        releaseLift.value = 0
        if (animationState.value.index !== currentIndex.value || animationState.value.sliding) {
            resetIndicator(currentIndex.value)
        }
        return
    }

    resetIndicator(pending.fromPosition)
    releaseLift.value = pending.fromDrag ? 1 : 0
    pendingIndicatorId = pending.id
    waitForIndicatorPaint(transitionVersion, () => {
        pendingIndicatorId = null
        const latest = tabbarStore.peekPendingTransition(currentIndex.value)
        if (latest?.id !== pending.id || tabbarStore.activePath !== props.current) {
            releaseLift.value = 0
            resetIndicator(currentIndex.value)
            return
        }
        animateIndicator()
        tabbarStore.consumeTransition(pending.id)
    })
}

/**
 * 页面离开时停止本页的手势和动画，避免未播放的高亮在普通返回时补播。
 */
function stopTabBarMotion() {
    navigationVersion += 1
    hiddenAtShowTick = tabbarStore.showTick
    const activePending = tabbarStore.activePath === props.current
            ? tabbarStore.peekPendingTransition(currentIndex.value) : null
    const pendingId = pendingIndicatorId ?? activePending?.id
    clearTransitionTimer()
    if (pendingId != null) tabbarStore.consumeTransition(pendingId)
    resetTouchState()
    if (animationState.value.index !== currentIndex.value || animationState.value.sliding) {
        resetIndicator(currentIndex.value)
    }
}

watch(() => tabbarStore.transitionId, () => {
    resetTouchState()
    clearTransitionTimer()
    const pending = tabbarStore.peekPendingTransition(currentIndex.value)
    if (pending || animationState.value.index !== currentIndex.value || animationState.value.sliding) {
        resetIndicator(pending?.fromPosition ?? currentIndex.value)
    }
    releaseLift.value = pending?.fromDrag ? 1 : 0
}, { flush: 'sync' })

watch(() => tabbarStore.showTick, () => {
    if (tabbarStore.activePath === props.current) {
        resetTouchState()
        nextTick(measureTrack)
        runPendingTransition()
    } else {
        stopTabBarMotion()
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
 * 立即导航到选中栏目，拖动时延续松手位置，切换失败时恢复当前栏目。
 */
function activateTab(path, startPosition = currentIndex.value, fromDrag = false) {
    if (!isTabPage(path)) return
    const version = ++navigationVersion
    hideNativeTabBar()
    if (path === props.current) {
        const pending = tabbarStore.peekPendingTransition(currentIndex.value)
        if (pending) tabbarStore.consumeTransition(pending.id)
        releaseLift.value = fromDrag ? 1 : 0
        settleCurrentTab(startPosition)
        if (!fromDrag) {
            uni.pageScrollTo({ scrollTop: 0, duration: 240 })
        }
        return
    }
    const position = fromDrag ? startPosition : currentIndex.value
    const id = tabbarStore.beginTransition(props.current, path, position, fromDrag)
    if (fromDrag) {
        resetIndicator(position)
        releaseLift.value = 1
    }
    uni.switchTab({
        url: path,
        fail: () => {
            if (tabbarStore.transitionId !== id) return
            tabbarStore.consumeTransition(id)
            if (version === navigationVersion) settleCurrentTab(position)
        }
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

onHide(stopTabBarMotion)

onUnmounted(() => {
    disposed = true
    stopTabBarMotion()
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
    --tabbar-material: linear-gradient(180deg,
            rgba(255, 255, 255, 0.72) 0%, rgba(246, 248, 252, 0.54) 54%, rgba(255, 255, 255, 0.64) 100%);
    --tabbar-material-fallback: rgba(250, 251, 253, 0.94);
    --tabbar-material-filter: blur(22px) saturate(210%) brightness(1.04);
    --tabbar-pill-border: rgba(255, 255, 255, 0.76);
    --tabbar-pill-rim: inset 0 2rpx 1rpx rgba(255, 255, 255, 0.96),
            inset 0 -2rpx 3rpx rgba(255, 255, 255, 0.54),
            inset 2rpx 0 4rpx rgba(255, 255, 255, 0.40), inset -2rpx 0 4rpx rgba(255, 255, 255, 0.40);
    --tabbar-pill-shadow: 0 0 0 1rpx rgba(15, 23, 42, 0.07),
            0 14rpx 36rpx rgba(15, 23, 42, 0.10), 0 3rpx 10rpx rgba(15, 23, 42, 0.05);
    --tabbar-pill-top-light: rgba(255, 255, 255, 0.74);
    --tabbar-pill-bottom-light: rgba(255, 255, 255, 0.52);
    --tabbar-glass-surface: linear-gradient(180deg, rgba(15, 23, 42, 0.075), rgba(15, 23, 42, 0.05));
    --tabbar-glass-border: rgba(15, 23, 42, 0.06);
    --tabbar-glass-shadow: inset 0 1.5rpx 1rpx rgba(255, 255, 255, 0.88),
            inset 0 -1rpx 2rpx rgba(15, 23, 42, 0.06), 0 2rpx 8rpx rgba(15, 23, 42, 0.05);
    --tabbar-lens-shadow: inset 0 2rpx 1rpx rgba(255, 255, 255, 0.96),
            inset 0 -2rpx 3rpx rgba(255, 255, 255, 0.64),
            0 9rpx 20rpx rgba(15, 23, 42, 0.15), 0 2rpx 5rpx rgba(15, 23, 42, 0.08);
    --tabbar-lens-top-light: rgba(255, 255, 255, 0.94);
    --tabbar-lens-bottom-light: rgba(255, 255, 255, 0.76);
    --tabbar-lens-rim: rgba(255, 255, 255, 0.56);
    --tabbar-rim-cyan: rgba(116, 220, 235, 0.26);
    --tabbar-rim-violet: rgba(174, 153, 235, 0.23);
    --tabbar-label: rgba(11, 11, 11, 0.56);
    --tabbar-label-active: #0b0b0b;
}

.custom-tabbar.theme-dark {
    --tabbar-material: linear-gradient(180deg,
            rgba(58, 60, 68, 0.62) 0%, rgba(28, 30, 34, 0.56) 56%, rgba(44, 46, 54, 0.60) 100%);
    --tabbar-material-fallback: rgba(32, 34, 38, 0.92);
    --tabbar-material-filter: blur(24px) saturate(195%) brightness(1.08);
    --tabbar-pill-border: rgba(255, 255, 255, 0.16);
    --tabbar-pill-rim: inset 0 1.5rpx 1rpx rgba(255, 255, 255, 0.36),
            inset 0 -1.5rpx 2rpx rgba(255, 255, 255, 0.12),
            inset 1.5rpx 0 3rpx rgba(255, 255, 255, 0.14), inset -1.5rpx 0 3rpx rgba(255, 255, 255, 0.14);
    --tabbar-pill-shadow: 0 0 0 1rpx rgba(255, 255, 255, 0.07),
            0 18rpx 44rpx rgba(0, 0, 0, 0.48), 0 4rpx 12rpx rgba(0, 0, 0, 0.28);
    --tabbar-pill-top-light: rgba(255, 255, 255, 0.20);
    --tabbar-pill-bottom-light: rgba(210, 221, 255, 0.12);
    --tabbar-glass-surface: linear-gradient(180deg, rgba(255, 255, 255, 0.19), rgba(255, 255, 255, 0.11));
    --tabbar-glass-border: rgba(255, 255, 255, 0.16);
    --tabbar-glass-shadow: inset 0 1.5rpx 1rpx rgba(255, 255, 255, 0.38),
            inset 0 -1rpx 2rpx rgba(255, 255, 255, 0.08), 0 4rpx 12rpx rgba(0, 0, 0, 0.24);
    --tabbar-lens-shadow: inset 0 2rpx 1rpx rgba(255, 255, 255, 0.54),
            inset 0 -2rpx 4rpx rgba(255, 255, 255, 0.21),
            0 10rpx 24rpx rgba(0, 0, 0, 0.38), 0 3rpx 6rpx rgba(0, 0, 0, 0.25);
    --tabbar-lens-top-light: rgba(255, 255, 255, 0.58);
    --tabbar-lens-bottom-light: rgba(214, 229, 255, 0.31);
    --tabbar-lens-rim: rgba(255, 255, 255, 0.30);
    --tabbar-rim-cyan: rgba(117, 222, 238, 0.22);
    --tabbar-rim-violet: rgba(184, 160, 255, 0.23);
    --tabbar-label: rgba(242, 242, 242, 0.58);
    --tabbar-label-active: #ffffff;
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
    border: 1rpx solid var(--tabbar-pill-border);
    box-shadow: var(--tabbar-pill-shadow);
}

.custom-tabbar-pill::after,
.custom-tabbar-material {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    z-index: 0;
    border-radius: inherit;
    pointer-events: none;
}

.custom-tabbar-pill::after {
    content: '';
    box-shadow: var(--tabbar-pill-rim);
}

.custom-tabbar-material {
    background: var(--tabbar-material-fallback);
}

.custom-tabbar-material::before,
.custom-tabbar-material::after {
    content: '';
    position: absolute;
    right: 3%;
    left: 3%;
    border-radius: 50%;
}

.custom-tabbar-material::before {
    top: 1rpx;
    height: 28%;
    background: radial-gradient(ellipse at 34% 0%, var(--tabbar-pill-top-light), transparent 72%);
}

.custom-tabbar-material::after {
    bottom: 1rpx;
    height: 23%;
    background: radial-gradient(ellipse at 66% 100%, var(--tabbar-pill-bottom-light), transparent 72%);
}

@supports ((backdrop-filter: blur(1px)) or (-webkit-backdrop-filter: blur(1px))) {
    .custom-tabbar-material {
        background: var(--tabbar-material);
        -webkit-backdrop-filter: var(--tabbar-material-filter);
        backdrop-filter: var(--tabbar-material-filter);
    }
}

@supports not ((backdrop-filter: blur(1px)) or (-webkit-backdrop-filter: blur(1px))) {
    .custom-tabbar-material {
        background: var(--tabbar-material-fallback);
    }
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
    transition: transform var(--tabbar-slide-duration, 380ms) cubic-bezier(0.22, 1.05, 0.36, 1);
}

.tab-press {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    border-radius: 9999rpx;
    transition: transform var(--tabbar-slide-duration, 380ms) cubic-bezier(0.22, 1.05, 0.36, 1);
}

.tab-indicator.is-pressed .tab-press {
    transition: transform 0.14s cubic-bezier(0.22, 1, 0.36, 1);
}

.tab-indicator.is-instant,
.tab-indicator.is-dragging,
.tab-indicator.is-lifted .tab-press,
.tab-indicator.is-dragging .tab-press {
    transition: none;
}

.tab-glass {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    overflow: hidden;
    border: 1rpx solid var(--tabbar-glass-border);
    border-radius: inherit;
    background: var(--tabbar-glass-surface);
    box-shadow: var(--tabbar-glass-shadow);
    transition: box-shadow 0.24s ease;
}

.tab-glass::before,
.tab-glass::after,
.tab-refraction,
.tab-glass-highlight {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    border-radius: inherit;
    pointer-events: none;
}

.tab-glass::before,
.tab-glass::after {
    content: '';
    opacity: 0;
    transition: opacity 0.24s ease;
}

.tab-glass::before {
    border: 1rpx solid var(--tabbar-lens-rim);
    background: radial-gradient(ellipse 72% 39% at var(--tabbar-light-x, 50%) 0%,
            var(--tabbar-lens-top-light), transparent 75%),
            radial-gradient(ellipse 56% 42% at var(--tabbar-light-x, 50%) var(--tabbar-light-y, 25%),
            var(--tabbar-lens-rim), transparent 80%);
}

.tab-glass::after {
    background: radial-gradient(ellipse 76% 32% at 58% 100%, var(--tabbar-lens-bottom-light), transparent 78%);
}

.tab-refraction {
    background: radial-gradient(ellipse 28% 60% at 0% 28%, var(--tabbar-rim-cyan), transparent 82%),
            radial-gradient(ellipse 33% 62% at 100% 75%, var(--tabbar-rim-violet), transparent 82%);
    opacity: 0.12;
    transform: translateX(var(--tabbar-refraction-offset, 0rpx));
    transition: opacity 0.24s ease;
}

.tab-glass-highlight {
    background: linear-gradient(128deg, transparent 35%, var(--tabbar-lens-top-light) 50%, transparent 65%);
    opacity: 0;
}

.tab-indicator {
    &.is-pressed,
    &.is-dragging,
    &.is-lifted,
    &.is-sliding {
        .tab-glass { box-shadow: var(--tabbar-lens-shadow); }

        .tab-glass::before,
        .tab-glass::after { opacity: 1; }

        .tab-refraction { opacity: 0.42; }
    }

    &.is-pressed,
    &.is-dragging,
    &.is-lifted {
        .tab-refraction { opacity: 0.65; }
    }
}

.tab-indicator.is-sliding .tab-glass {
    transform-origin: var(--tabbar-glass-origin, 50% 50%);
    animation: tabbar-liquid-glide var(--tabbar-slide-duration, 380ms) ease-in-out;
}

.tab-indicator.is-sliding .tab-glass-highlight {
    animation: tabbar-liquid-sheen var(--tabbar-slide-duration, 380ms) ease-out;
}

@keyframes tabbar-liquid-glide {
    0% { transform: scale(1, 1); }
    35% { transform: scale(var(--tabbar-glide-stretch, 1.16), 0.93); }
    75% { transform: scale(0.985, 1.02); }
    100% { transform: scale(1, 1); }
}

@keyframes tabbar-liquid-sheen {
    0% { transform: translateX(var(--tabbar-sheen-from, -100%)); opacity: 0; }
    42% { opacity: 0.12; }
    100% { transform: translateX(var(--tabbar-sheen-to, 100%)); opacity: 0; }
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
    color: var(--tabbar-label);
    background: transparent;
    line-height: 1.2;
}

.tab-button::after { border: 0; }
.tab-button.is-active { color: var(--tabbar-label-active); }
.tab-label { font-size: 20rpx; font-weight: 600; }

.tab-icon {
    position: relative;
    width: 32rpx;
    height: 32rpx;
    color: inherit;
}

.tab-label,
.tab-icon {
    color: inherit;
    transition: color 0.24s ease, transform 0.34s cubic-bezier(0.22, 1.08, 0.36, 1);
}

.tab-button.is-active .tab-icon {
    transform: scale(1.06);
}

@media (prefers-reduced-motion: reduce) {
    .tab-indicator,
    .tab-press,
    .tab-label,
    .tab-icon,
    .tab-indicator.is-pressed .tab-press,
    .tab-indicator.is-dragging .tab-press,
    .tab-glass,
    .tab-glass::before,
    .tab-glass::after,
    .tab-refraction {
        transition: none;
    }

    .tab-indicator.is-sliding .tab-glass,
    .tab-indicator.is-sliding .tab-glass-highlight {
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
