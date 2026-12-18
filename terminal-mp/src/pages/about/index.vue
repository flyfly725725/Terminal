<template>
    <page-meta :page-style="themeStore.pageStyle" />
    <view class="page-shell page-about" :class="themeStore.themeClass">
        <AppHeader variant="tab" title="关于" />
        <view class="tab-page-content" :class="contentEntryClass">
            <view class="about-content">
                <view class="compact-card profile-card">
                    <view class="profile-heading">
                        <image v-if="blogSettings.avatar" :src="blogSettings.avatar" class="avatar" mode="aspectFill" />
                        <view v-else class="brand-mark"><text>{{ '>' }}</text><text class="brand-cursor">_</text></view>
                        <view class="profile-copy">
                            <text class="profile-name">{{ blogSettings.name || '终端旁的碎语' }}</text>
                            <text class="profile-desc">{{ profileDescription }}</text>
                        </view>
                    </view>
                    <view class="statistics-box">
                        <view class="stat-item">
                            <text class="stat-value">{{ statistics.articleTotalCount || 0 }}</text>
                            <text class="stat-label">文章</text>
                        </view>
                        <view class="stat-item">
                            <text class="stat-value">{{ statistics.categoryTotalCount || 0 }}</text>
                            <text class="stat-label">分类</text>
                        </view>
                        <view class="stat-item">
                            <text class="stat-value">{{ statistics.tagTotalCount || 0 }}</text>
                            <text class="stat-label">标签</text>
                        </view>
                        <view class="stat-item">
                            <text class="stat-value">{{ formatCount(statistics.pvTotalCount) }}</text>
                            <text class="stat-label">阅读</text>
                        </view>
                    </view>
                    <button class="share-button" open-type="share">↗ 分享博客</button>
                </view>
                <view class="compact-card">
                    <text class="card-title">站点栏目</text>
                    <view v-for="item in menuItems" :key="item.code" class="menu-item"
                            role="button" @click="navigate(item.url)">
                        <view class="menu-copy">
                            <text class="menu-title">{{ item.title }}</text>
                            <text class="menu-desc">{{ item.description }}</text>
                        </view>
                        <text class="menu-arrow">→</text>
                    </view>
                </view>
                <view class="compact-card copyright-card">
                    <text class="card-title">关于本站</text>
                    <text>© {{ currentYear }} {{ blogSettings.name || '终端旁的碎语' }}</text>
                    <text>{{ blogSettings.footer || profileDescription }}</text>
                    <text class="runtime">已运行 {{ runtime.days }} 天 {{ runtime.hours }} 小时</text>
                </view>
            </view>
        </view>
        <CustomTabBar current="/pages/about/index" />
    </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onShareAppMessage, onShow } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { getStatisticsInfo } from '@/api/statistics'
import AppHeader from '@/components/AppHeader.vue'
import CustomTabBar from '@/components/CustomTabBar.vue'
import { useThemeStore } from '@/stores/theme'
import { useTabPageTransition } from '@/composables/useTabPageTransition'
import { trackTab } from '@/utils/tab'

const themeStore = useThemeStore()
const { contentEntryClass } = useTabPageTransition('/pages/about/index')
const currentYear = new Date().getFullYear()
const runtime = ref({ days: 0, hours: 0 })
const blogSettingsStore = useBlogSettingsStore()
const blogSettings = computed(() => blogSettingsStore.settings)
const profileDescription = computed(() => {
    return blogSettings.value.description || blogSettings.value.introduction || '终端敲出逻辑，碎语写下心得。'
})
const statistics = ref({
    articleTotalCount: 0,
    categoryTotalCount: 0,
    tagTotalCount: 0,
    pvTotalCount: 0
})
const menuItems = [
    { code: 'AR', title: '文章归档', description: '按月份回看全部记录', url: '/pages/archive/list' },
    { code: 'KB', title: '知识库', description: '持续维护的技术专题', url: '/pages/wiki/list' },
    { code: 'MM', title: '碎记', description: '不够长，但值得记下的片段', url: '/pages/memory/list' },
    { code: 'LK', title: '友情链接', description: '互联网上值得常去的地方', url: '/pages/friendlink/list' }
]

onShow(() => {
    trackTab('/pages/about/index')
    themeStore.applySystemTheme(themeStore.mode)
    updateRuntime()
})

/**
 * 根据与 PC 端相同的上线日期计算站点运行时长。
 */
function updateRuntime() {
    const launchTime = new Date('2025-06-09T00:00:00+08:00').getTime()
    const hours = Math.floor(Math.max(0, Date.now() - launchTime) / 3600000)
    runtime.value = { days: Math.floor(hours / 24), hours: hours % 24 }
}

/**
 * 读取站点聚合统计，用于名片中的文章和访问数量。
 */
async function loadStatistics() {
    try {
        const res = await getStatisticsInfo()
        if (res.success && res.data) statistics.value = { ...statistics.value, ...res.data }
    } catch (error) {
        console.error('加载统计信息失败:', error)
    }
}

/**
 * 缩写较大的访问数量，保证窄屏下统计数字完整显示。
 */
function formatCount(value) {
    const count = Number(value || 0)
    return count >= 10000 ? `${(count / 10000).toFixed(1)}w` : count
}

/**
 * 从关于页打开归档、知识库等扩展栏目。
 */
function navigate(url) {
    uni.navigateTo({ url })
}

onPullDownRefresh(async () => {
    await Promise.all([loadStatistics(), blogSettingsStore.getBlogSettings()])
    uni.stopPullDownRefresh()
})

onShareAppMessage(() => ({
    title: blogSettings.value.name || '终端旁的碎语',
    path: '/pages/index/index'
}))

onMounted(loadStatistics)

</script>

<style lang="scss" scoped>
.about-content { display: flex; flex-direction: column; gap: 20rpx; padding: 28rpx; }
.compact-card {
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.profile-heading { display: flex; align-items: center; gap: 24rpx; }
.avatar, .brand-mark { width: 112rpx; height: 112rpx; flex: 0 0 112rpx; border-radius: 50%; }
.brand-mark {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #17201c;
    color: #74e0b7;
    font: 700 36rpx Consolas, monospace;
}
.brand-cursor { animation: cursor-blink 1.2s steps(1) infinite; }
.profile-copy, .menu-copy { display: flex; flex-direction: column; min-width: 0; gap: 8rpx; }
.profile-name { font-size: 32rpx; font-weight: 600; color: var(--beui-foreground); overflow-wrap: anywhere; }
.profile-desc { font-size: 24rpx; color: var(--beui-muted-foreground); line-height: 1.7; }
.statistics-box {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    margin-top: 28rpx;
    padding: 8rpx;
    border-radius: 24rpx;
    background: var(--beui-card);
}
.stat-item { display: flex; flex-direction: column; align-items: center; padding: 16rpx 0; }
.stat-value { font-size: 36rpx; font-weight: 600; font-variant-numeric: tabular-nums; }
.stat-label { color: var(--beui-muted-foreground); font-size: 22rpx; }
.share-button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: max(88rpx, 44px);
    margin: 24rpx 0 0;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.card-title { display: block; margin-bottom: 12rpx; font-size: 28rpx; font-weight: 600; color: var(--beui-foreground); }
.menu-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
    min-height: max(88rpx, 44px);
    padding: 20rpx 0;
    border-bottom: 1rpx solid var(--beui-border);
}
.menu-item:last-child { border: 0; padding-bottom: 0; }
.menu-item:active { background: var(--beui-card); }
.menu-title { color: var(--beui-foreground); font-size: 28rpx; }
.menu-desc, .menu-arrow { color: var(--beui-muted-foreground); font-size: 24rpx; }
.copyright-card {
    display: flex;
    flex-direction: column;
    gap: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.runtime { font-variant-numeric: tabular-nums; }
@keyframes cursor-blink { 0%, 48% { opacity: 1; } 49%, 100% { opacity: 0.16; } }
</style>
