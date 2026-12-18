<template>
    <view class="toc-tree" :class="themeStore.themeClass">
        <view
            v-for="item in tocList"
            :key="item.id"
            class="toc-item"
            :class="{ active: item.id === activeId }"
            :style="{ paddingLeft: 24 + Math.max(0, item.level - 1) * 24 + 'rpx' }"
            @click="scrollToHeading(item.id)"
        >
            <text class="toc-text">{{ item.text }}</text>
        </view>
    </view>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
defineProps({
    tocList: {
        type: Array,
        default: () => []
    },
    activeId: {
        type: String,
        default: ''
    }
})

/**
 * 根据目录项定位正文标题，分别使用小程序与 H5 支持的滚动能力。
 */
function scrollToHeading(id) {
    // #ifdef MP-WEIXIN
    uni.createSelectorQuery()
        .select(`#${id}`)
        .boundingClientRect((rect) => {
            if (rect) {
                uni.pageScrollTo({
                    scrollTop: rect.top - 100,
                    duration: 300
                })
            }
        })
        .exec()
    // #endif

    // #ifdef H5
    const element = document.getElementById(id)
    if (element) {
        element.scrollIntoView({
            behavior: 'smooth',
            block: 'start'
        })
    }
    // #endif
}
</script>

<style lang="scss" scoped>
.toc-tree {
    display: flex;
    flex-direction: column;
    gap: 8rpx;
    padding: 16rpx 0;
    color: var(--beui-muted-foreground);
}
.toc-item {
    display: flex;
    align-items: center;
    min-height: max(88rpx, 44px);
    padding: 16rpx 24rpx;
    border-left: 4rpx solid transparent;
    border-radius: 9999rpx;
    transition: background-color 0.18s ease, color 0.18s ease;
}
.toc-item:active {
    background: var(--beui-card);
}
.toc-item.active {
    border-left-color: var(--beui-accent);
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-weight: 600;
}
.toc-text {
    min-width: 0;
    font-size: 26rpx;
    line-height: 1.5;
    overflow-wrap: anywhere;
}
</style>
