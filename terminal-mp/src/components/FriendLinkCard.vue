<template>
    <view class="friend-link-card" :class="themeStore.themeClass" role="button" @click="goToLink">
        <image v-if="link.logo && !logoFailed" :src="link.logo" class="avatar"
                mode="aspectFill" @error="logoFailed = true" />
        <view v-else class="avatar avatar-placeholder" aria-hidden="true">{{ (link.name || '友').slice(0, 1) }}</view>
        <view class="info">
            <text class="link-name">{{ link.name }}</text>
            <text class="link-desc">{{ link.description || '一位值得关注的朋友' }}</text>
        </view>
    </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    link: { type: Object, required: true }
})
const themeStore = useThemeStore()
const logoFailed = ref(false)
watch(() => props.link.logo, () => { logoFailed.value = false })

/**
 * 复制友站地址，支持小程序中无法直接跳转的站外链接。
 */
function goToLink() {
    if (!props.link.url) return
    uni.setClipboardData({
        data: props.link.url,
        success: () => uni.showToast({ title: '链接已复制', icon: 'success' })
    })
}
</script>

<style lang="scss" scoped>
.friend-link-card {
    display: flex;
    align-items: center;
    gap: 24rpx;
    min-height: 44px;
    padding: 24rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.friend-link-card:active {
    border-color: var(--beui-border-strong);
}
.avatar {
    width: 84rpx;
    height: 84rpx;
    flex: 0 0 84rpx;
    border-radius: 20rpx;
    background: var(--beui-card);
}
.avatar-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--beui-muted-foreground);
    font-size: 32rpx;
}
.info {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 8rpx;
    min-width: 0;
}
.link-name, .link-desc {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.link-name {
    color: var(--beui-foreground);
    font-size: 28rpx;
    font-weight: 600;
}
.link-desc {
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
</style>
