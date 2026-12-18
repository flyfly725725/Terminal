<template>
    <view class="page-shell page-friendlink-list" :class="themeStore.themeClass">
        <AppHeader variant="page" title="友情链接" />
        <view class="friendlink-section">
            <view class="friendlink-heading">
                <text class="friendlink-title">友情链接</text>
                <text class="friendlink-subtitle">互联网上值得常去的地方，点击卡片复制链接。</text>
            </view>
            <view class="friendlink-list">
                <FriendLinkCard v-for="link in links" :key="link.id" :link="link" />
            </view>
            <view v-if="loading" class="loading-state">
                <view class="loading-spinner" />
                <text class="loading-label">正在加载友链</text>
            </view>
            <EmptyState v-else-if="!links.length" text="暂无友情链接" />
            <view class="site-card">
                <view class="site-head">
                    <text class="site-title">本站友链信息</text>
                    <button class="copy-button" @click="copySiteInfo">一键复制</button>
                </view>
                <view v-for="field in siteInfo" :key="field.key" class="site-row">
                    <text class="site-label">{{ field.label }}</text>
                    <view class="site-value">
                        <image v-if="field.key === 'avatar' && field.value" class="site-avatar"
                                :src="field.value" mode="aspectFill" />
                        <text selectable>{{ field.value || '暂未设置' }}</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getFriendLinkList } from '@/api/friendlink'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useThemeStore } from '@/stores/theme'
import FriendLinkCard from '@/components/FriendLinkCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const blogSettingsStore = useBlogSettingsStore()
const links = ref([])
const loading = ref(false)
const siteInfo = computed(() => [
    { key: 'name', label: '名称', value: blogSettingsStore.settings.name },
    { key: 'description', label: '简介', value: blogSettingsStore.settings.description },
    { key: 'avatar', label: '头像', value: blogSettingsStore.settings.avatar }
])

/**
 * 读取公开友链列表，保留既有接口结构与下拉刷新行为。
 */
async function loadLinks() {
    if (loading.value) return
    loading.value = true
    try {
        const res = await getFriendLinkList()
        if (res.success && res.data) links.value = res.data.friendLinkList || []
    } catch (error) {
        console.error('加载友链失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 将当前站点已配置的友链资料汇总复制，方便在其他站点添加。
 */
function copySiteInfo() {
    const data = siteInfo.value.filter(field => field.value)
            .map(field => `${field.label}：${field.value}`).join('\n')
    if (!data) {
        uni.showToast({ title: '暂无可复制的站点信息', icon: 'none' })
        return
    }
    uni.setClipboardData({
        data,
        success: () => uni.showToast({ title: '站点信息已复制', icon: 'success' })
    })
}

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onPullDownRefresh(async () => {
    await loadLinks()
    uni.stopPullDownRefresh()
})
onMounted(() => {
    loadLinks()
    blogSettingsStore.getBlogSettings()
})
</script>

<style lang="scss" scoped>
.friendlink-section {
    padding: 40rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
}
.friendlink-heading {
    margin-bottom: 32rpx;
}
.friendlink-title {
    display: block;
    color: var(--beui-foreground);
    font-size: 44rpx;
    font-weight: 600;
}
.friendlink-subtitle {
    display: block;
    margin-top: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
.friendlink-list {
    display: flex;
    flex-direction: column;
    gap: 16rpx;
}
.site-card {
    margin-top: 32rpx;
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.site-head {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12rpx;
    margin-bottom: 20rpx;
}
.site-title {
    color: var(--beui-foreground);
    font-size: 30rpx;
    font-weight: 600;
}
.copy-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 12rpx 24rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.copy-button:active {
    background: var(--beui-card);
}
.site-row {
    display: grid;
    grid-template-columns: 80rpx minmax(0, 1fr);
    gap: 20rpx;
    padding: 16rpx 0;
    border-top: 1rpx solid var(--beui-border);
    font-size: 24rpx;
}
.site-label {
    color: var(--beui-muted-foreground);
}
.site-value {
    min-width: 0;
    color: var(--beui-foreground);
    overflow-wrap: anywhere;
}
.site-avatar {
    display: block;
    width: 72rpx;
    height: 72rpx;
    margin-bottom: 12rpx;
    border-radius: 16rpx;
    background: var(--beui-card);
}
</style>
