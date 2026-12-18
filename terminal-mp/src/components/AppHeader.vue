<template>
    <view class="app-header" :class="themeStore.themeClass" :style="headerStyle">
        <view class="header-main" :style="mainStyle">
            <view v-if="variant === 'brand'" class="brand" role="button" aria-label="返回首页" @click="goHome">
                <view class="brand-mark" aria-hidden="true">
                    <text>{{ '>' }}</text>
                    <text class="cursor">_</text>
                </view>
                <view class="brand-copy">
                    <text class="brand-name">{{ blogSettingsStore.settings.name || '终端旁的碎语' }}</text>
                    <text class="brand-subtitle">TERMINAL NOTES</text>
                </view>
            </view>
            <template v-else>
                <button v-if="isPageHeader" class="icon-button back-button" aria-label="返回" @click="goBack">
                    <view class="icon-circle"><view class="header-icon icon-back" /></view>
                </button>
                <text class="header-title">{{ title }}</text>
            </template>
            <view class="header-actions">
                <button v-if="!isPageHeader && showSearch" class="icon-button" aria-label="搜索文章" @click="goSearch">
                    <view class="icon-circle"><view class="header-icon icon-search" /></view>
                </button>
                <button v-if="variant === 'detail'" class="icon-button" aria-label="分享" open-type="share">
                    <view class="icon-circle"><view class="header-icon icon-share" /></view>
                </button>
            </view>
        </view>
    </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useThemeStore } from '@/stores/theme'
import { DEFAULT_TAB } from '@/constants/tabbar'
import { isTabPage } from '@/utils/tab'

const props = defineProps({
    variant: {
        type: String,
        default: 'brand',
        validator: value => ['brand', 'tab', 'page', 'detail'].includes(value)
    },
    title: { type: String, default: '' },
    backUrl: { type: String, default: '' },
    showSearch: { type: Boolean, default: true }
})

const blogSettingsStore = useBlogSettingsStore()
const themeStore = useThemeStore()
const statusBarHeight = ref(0)
const navigationHeight = ref(58)
const rightInset = ref(16)
const menuButton = ref(null)
const isPageHeader = computed(() => props.variant === 'page' || props.variant === 'detail')
const headerStyle = computed(() => ({
    height: `${statusBarHeight.value + navigationHeight.value}px`,
    paddingTop: `${statusBarHeight.value}px`
}))
const mainStyle = computed(() => ({
    height: `${navigationHeight.value}px`,
    paddingRight: `${rightInset.value}px`
}))

/**
 * 同步状态栏和微信胶囊尺寸，保留触控热区并为页面提供吸顶偏移。
 */
function updateHeaderMetrics() {
    let systemInfo = {}
    try {
        systemInfo = typeof uni.getWindowInfo === 'function' ? uni.getWindowInfo() : uni.getSystemInfoSync()
    } catch (error) {
        // 无窗口信息时使用可触控的默认导航高度。
    }
    statusBarHeight.value = Number(systemInfo.statusBarHeight || 0)
    const touchHeight = Math.max(Number(systemInfo.windowWidth || 375) * 88 / 750, 44)
    navigationHeight.value = Math.max(58, touchHeight)
    rightInset.value = 16

    // #ifdef MP-WEIXIN
    try {
        menuButton.value = typeof uni.getMenuButtonBoundingClientRect === 'function'
                ? uni.getMenuButtonBoundingClientRect() : null
        if (menuButton.value?.height && menuButton.value.left > 0) {
            const topGap = Math.max(menuButton.value.top - statusBarHeight.value, 0)
            navigationHeight.value = Math.max(menuButton.value.height + topGap * 2, touchHeight)
            rightInset.value = Math.max(Number(systemInfo.windowWidth || 375) - menuButton.value.left + 8, 16)
        }
    } catch (error) {
        // 微信胶囊尺寸暂不可用时保留默认布局。
    }
    // #endif

    themeStore.setHeaderHeight(statusBarHeight.value + navigationHeight.value)
}

/**
 * 通过系统 Tab 路由返回首页，保留各栏目的页面状态。
 */
function goHome() {
    uni.switchTab({ url: DEFAULT_TAB })
}

/**
 * 打开独立搜索页，保留当前页面以便搜索结束后返回。
 */
function goSearch() {
    uni.navigateTo({ url: '/pages/search/index' })
}

/**
 * 优先返回指定来源，否则退回上一页，无页面栈时回到首页。
 */
function goBack() {
    if (props.backUrl) {
        if (isTabPage(props.backUrl)) {
            uni.switchTab({ url: props.backUrl })
        } else {
            uni.redirectTo({ url: props.backUrl })
        }
        return
    }
    if (getCurrentPages().length > 1) {
        uni.navigateBack()
        return
    }
    goHome()
}

updateHeaderMetrics()
onMounted(() => {
    updateHeaderMetrics()
})
</script>

<style lang="scss" scoped>
.app-header {
    position: sticky;
    z-index: 50;
    top: 0;
    width: 100%;
    box-sizing: border-box;
    color: var(--beui-foreground);
    border-bottom: 1rpx solid var(--beui-border);
    background: var(--beui-header-bg);
    backdrop-filter: blur(14px);
    -webkit-backdrop-filter: blur(14px);
}

.header-main {
    position: relative;
    width: 100%;
    display: flex;
    align-items: center;
    box-sizing: border-box;
    padding-left: 24rpx;
}

.brand {
    min-width: 0;
    min-height: 88rpx;
    display: flex;
    align-items: center;
    gap: 16rpx;
    flex: 1 1 0;
}

.brand-mark {
    width: 64rpx;
    height: 64rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 2rpx;
    flex: 0 0 auto;
    border-radius: 12rpx;
    background: #17201c;
    color: #74e0b7;
    font-family: "SF Mono", "Fira Code", Consolas, monospace;
    font-size: 29rpx;
    font-weight: 700;
    line-height: 1;
}

.cursor {
    animation: cursor-blink 1.2s steps(1) infinite;
}

.brand-copy {
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 3rpx;
}

.brand-name {
    overflow: hidden;
    color: var(--beui-foreground);
    font-size: 28rpx;
    font-weight: 700;
    line-height: 1.2;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.brand-subtitle {
    color: var(--beui-muted-foreground);
    font-family: "SF Mono", "Fira Code", Consolas, monospace;
    font-size: 14rpx;
    font-weight: 600;
    line-height: 1.2;
}

.header-title {
    min-width: 0;
    flex: 1 1 0;
    overflow: hidden;
    color: var(--beui-foreground);
    font-size: 34rpx;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.header-actions {
    display: flex;
    align-items: center;
    flex: 0 0 auto;
    margin-left: auto;
}

.icon-button {
    display: flex;
    align-items: center;
    justify-content: center;
    flex: 0 0 auto;
    min-width: 88rpx;
    min-height: 88rpx;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 9999rpx;
    color: var(--beui-foreground);
    background: transparent;
    line-height: 1;
}

.icon-button::after {
    border: 0;
}

.icon-circle {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 68rpx;
    height: 68rpx;
    border-radius: 50%;
    border: 1rpx solid var(--beui-border);
    background: var(--beui-background);
    transition: background-color 0.18s ease, transform 0.18s ease;
}

.icon-button:active .icon-circle {
    background: var(--beui-muted);
    transform: scale(0.96);
}

.header-icon {
    position: relative;
    width: 30rpx;
    height: 30rpx;
    box-sizing: border-box;
    color: inherit;
}

.icon-search {
    width: 25rpx;
    height: 25rpx;
    margin: -5rpx 5rpx 0 0;
    border: 3rpx solid currentColor;
    border-radius: 50%;
}

.icon-search::after {
    content: '';
    position: absolute;
    right: -10rpx;
    bottom: -5rpx;
    width: 12rpx;
    height: 3rpx;
    border-radius: 3rpx;
    background: currentColor;
    transform: rotate(45deg);
}

.icon-back::before,
.icon-share::before {
    content: '';
    position: absolute;
    width: 17rpx;
    height: 17rpx;
    border-top: 3rpx solid currentColor;
    border-left: 3rpx solid currentColor;
}

.icon-back::before {
    top: 5rpx;
    left: 3rpx;
    transform: rotate(-45deg);
}

.icon-back::after,
.icon-share::after {
    content: '';
    position: absolute;
    top: 14rpx;
    left: 3rpx;
    width: 25rpx;
    height: 3rpx;
    border-radius: 3rpx;
    background: currentColor;
}

.icon-share::before {
    top: 2rpx;
    right: 2rpx;
    transform: rotate(90deg);
}

.icon-share::after {
    transform: rotate(-45deg);
}

@keyframes cursor-blink {
    0%, 48% { opacity: 1; }
    49%, 100% { opacity: 0.16; }
}

@media (prefers-reduced-motion: reduce) {
    .cursor { animation: none; }
}
</style>
