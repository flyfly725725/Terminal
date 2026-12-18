<template>
    <view class="page-shell page-wiki-detail" :class="themeStore.themeClass">
        <AppHeader variant="page" :title="wikiDetail?.title || '知识库详情'" />
        <view v-if="loading" class="loading-state">
            <view class="loading-spinner" />
            <text class="loading-label">正在整理目录</text>
        </view>
        <view v-else-if="catalogs.length" class="wiki-content">
            <view class="reading-toolbar">
                <view class="chapter-breadcrumb">
                    <text v-if="currentCategory" class="breadcrumb-category">{{ currentCategory }}</text>
                    <text class="breadcrumb-title">{{ currentArticle?.title || '请选择章节' }}</text>
                </view>
                <button class="outline-button" :aria-expanded="catalogOpen" @click="catalogOpen = !catalogOpen">
                    目录
                </button>
            </view>
            <view v-if="articleLoading" class="loading-state">
                <view class="loading-spinner" />
                <text class="loading-label">正在打开章节</text>
            </view>
            <view v-else-if="currentArticle" class="article-section">
                <text class="article-title">{{ currentArticle.title }}</text>
                <text v-if="currentArticle.summary" class="article-summary">{{ currentArticle.summary }}</text>
                <view class="article-meta tabular-nums">
                    <text v-if="currentArticle.readTime">{{ currentArticle.readTime }}</text>
                    <text v-if="currentArticle.totalWords">{{ currentArticle.totalWords }} 字</text>
                </view>
                <view class="article-body">
                    <MarkdownRenderer :key="currentArticleId" :content="currentArticle.content || ''" />
                </view>
                <view v-if="preNext" class="article-navigation">
                    <view v-if="preNext.preArticle" class="nav-item" role="button"
                            @click="goToArticleById(preNext.preArticle.articleId)">
                        <text class="nav-label">上一篇</text>
                        <text class="nav-title">← {{ preNext.preArticle.articleTitle }}</text>
                    </view>
                    <view v-if="preNext.nextArticle" class="nav-item next" role="button"
                            @click="goToArticleById(preNext.nextArticle.articleId)">
                        <text class="nav-label">下一篇</text>
                        <text class="nav-title">{{ preNext.nextArticle.articleTitle }} →</text>
                    </view>
                </view>
            </view>
            <EmptyState v-else text="暂无章节内容，请从目录选择章节" />
        </view>
        <EmptyState v-else text="知识库不存在或暂无目录" :show-button="true"
                button-text="返回知识库列表" @action="goToWikiList" />

        <view v-if="catalogOpen" class="catalog-overlay" @touchmove.stop.prevent>
            <view class="catalog-backdrop" @click="catalogOpen = false" />
            <view class="catalog-drawer" :style="{ paddingTop: themeStore.headerHeight + 'px' }" @touchmove.stop>
                <view class="catalog-head">
                    <text class="catalog-title">目录</text>
                    <button class="close-button" aria-label="关闭目录" @click="catalogOpen = false">×</button>
                </view>
                <scroll-view class="catalog-scroll" scroll-y :show-scrollbar="false">
                    <view class="catalog-list">
                        <view v-for="(catalog, index) in catalogs" :key="catalog.id" class="catalog-group">
                            <view class="catalog-category" role="button" :aria-expanded="expandedCategories[index]"
                                    @click="toggleCategory(index)">
                                <text class="category-arrow" :class="{ expanded: expandedCategories[index] }">›</text>
                                <text class="category-title">{{ catalog.title }}</text>
                            </view>
                            <view v-if="expandedCategories[index] && catalog.children?.length" class="catalog-children">
                                <view v-for="child in catalog.children" :key="child.id" class="catalog-child"
                                        :class="{ active: currentArticleId === Number(child.articleId) }"
                                        role="button" @click="goToArticle(child)">
                                    <text class="child-title">{{ child.title }}</text>
                                </view>
                            </view>
                        </view>
                    </view>
                </scroll-view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { computed, nextTick, reactive, ref } from 'vue'
import { onLoad, onPullDownRefresh, onShow, onUnload } from '@dcloudio/uni-app'
import { getWikiList, getWikiCatalogs, getWikiArticlePreNext } from '@/api/wiki'
import { getArticleDetail } from '@/api/article'
import { useThemeStore } from '@/stores/theme'
import EmptyState from '@/components/EmptyState.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import AppHeader from '@/components/AppHeader.vue'

const themeStore = useThemeStore()
const wikiId = ref(null)
const wikiDetail = ref(null)
const initialArticleId = ref(null)
const catalogs = ref([])
const expandedCategories = reactive({})
const catalogOpen = ref(false)
const currentArticleId = ref(null)
const currentArticle = ref(null)
const preNext = ref(null)
const loading = ref(true)
const articleLoading = ref(false)
let articleSequence = 0
const currentCategory = computed(() => catalogs.value.find(catalog =>
        catalog.children?.some(child => Number(child.articleId) === currentArticleId.value))?.title || '')

/**
 * 在既有目录结构中定位默认章节，维持原有首篇文章选择逻辑。
 */
function findFirstChild(catalogList) {
    for (const catalog of catalogList) {
        if (catalog.children?.length) return catalog.children[0]
    }
    return null
}

/**
 * 展开目标章节所在的目录分组，使上下篇跳转后仍可定位当前文章。
 */
function expandCategoryByArticleId(articleId) {
    const targetId = Number(articleId)
    catalogs.value.forEach((catalog, index) => {
        if (catalog.children?.some(child => Number(child.articleId) === targetId)) {
            expandedCategories[index] = true
        }
    })
}

/**
 * 从现有知识库列表接口读取标题，不影响目录与文章的独立加载。
 */
async function loadWikiInfo() {
    try {
        const res = await getWikiList()
        if (res.success) wikiDetail.value = (res.data || []).find(wiki => Number(wiki.id) === wikiId.value) || null
    } catch (error) {
        console.error('加载知识库信息失败:', error)
    }
}

/**
 * 读取专题目录，保留路由双参数入口，刷新时继续阅读当前章节。
 */
async function loadCatalogs() {
    loading.value = true
    try {
        const res = await getWikiCatalogs(wikiId.value)
        if (res.success) {
            catalogs.value = res.data || []
            catalogs.value.forEach((_, index) => {
                expandedCategories[index] = index === 0
            })
            const articleId = currentArticleId.value || initialArticleId.value
                    || findFirstChild(catalogs.value)?.articleId
            if (articleId) {
                expandCategoryByArticleId(articleId)
                await loadArticle(articleId)
            }
        }
    } catch (error) {
        console.error('加载目录失败:', error)
    } finally {
        loading.value = false
    }
}

/**
 * 切换目录分组展开状态，保持其余分组的浏览位置。
 */
function toggleCategory(index) {
    expandedCategories[index] = !expandedCategories[index]
}

/**
 * 读取章节并忽略过期响应，正文渲染后滚回顶部以便从头阅读。
 */
async function loadArticle(articleId, scrollToTop = false) {
    const targetId = Number(articleId)
    if (!targetId) return
    const sequence = ++articleSequence
    currentArticleId.value = targetId
    currentArticle.value = null
    preNext.value = null
    articleLoading.value = true
    try {
        const res = await getArticleDetail(targetId)
        if (sequence !== articleSequence) return
        if (res.success) currentArticle.value = res.data
        await loadPreNext(targetId, sequence)
    } catch (error) {
        if (sequence === articleSequence) console.error('加载文章失败:', error)
    } finally {
        if (sequence === articleSequence) {
            articleLoading.value = false
            if (scrollToTop) {
                await nextTick()
                if (sequence === articleSequence) uni.pageScrollTo({ scrollTop: 0, duration: 200 })
            }
        }
    }
}

/**
 * 获取当前专题内的上下篇，仅接受仍对应当前章节的导航响应。
 */
async function loadPreNext(articleId, sequence) {
    try {
        const res = await getWikiArticlePreNext({ id: wikiId.value, articleId })
        if (sequence === articleSequence && res.success) preNext.value = res.data
    } catch (error) {
        if (sequence === articleSequence) console.error('加载上下篇失败:', error)
    }
}

/**
 * 从目录选择章节后关闭抽屉，沿用与上下篇相同的阅读流程。
 */
function goToArticle(child) {
    if (child.articleId) goToArticleById(child.articleId)
}

/**
 * 切换到指定章节，展开对应目录并将阅读位置回到正文顶部。
 */
function goToArticleById(articleId) {
    const targetId = Number(articleId)
    if (!targetId) return
    catalogOpen.value = false
    expandCategoryByArticleId(targetId)
    loadArticle(targetId, true)
}

/**
 * 从无效知识库返回列表，无页面栈时直接打开知识库列表。
 */
function goToWikiList() {
    if (getCurrentPages().length > 1) uni.navigateBack()
    else uni.redirectTo({ url: '/pages/wiki/list' })
}

onLoad((options) => {
    wikiId.value = Number(options.id)
    initialArticleId.value = Number(options.articleId || options.article_id)
    loadWikiInfo()
    loadCatalogs()
})
onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
onPullDownRefresh(async () => {
    await loadCatalogs()
    uni.stopPullDownRefresh()
})
onUnload(() => { ++articleSequence })
</script>

<style lang="scss" scoped>
.page-wiki-detail {
    background: var(--beui-background);
}
.wiki-content {
    padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}
.reading-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24rpx;
    padding: 24rpx 32rpx;
    border-bottom: 1rpx solid var(--beui-border);
}
.chapter-breadcrumb {
    flex: 1;
    min-width: 0;
}
.breadcrumb-category, .breadcrumb-title {
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.breadcrumb-category {
    margin-bottom: 4rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.breadcrumb-title {
    color: var(--beui-foreground);
    font-size: 26rpx;
}
.outline-button, .close-button {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 12rpx 28rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.outline-button:active, .close-button:active {
    background: var(--beui-card);
}
.article-section {
    min-width: 0;
    padding: 36rpx 32rpx 0;
}
.article-title {
    display: block;
    color: var(--beui-foreground);
    font-size: 44rpx;
    font-weight: 600;
    line-height: 1.45;
    overflow-wrap: anywhere;
}
.article-summary {
    display: block;
    margin-top: 20rpx;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.75;
}
.article-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 20rpx;
    margin-top: 20rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.article-body {
    margin-top: 36rpx;
}
.article-navigation {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16rpx;
    margin-top: 48rpx;
}
.nav-item {
    min-width: 0;
    min-height: max(88rpx, 44px);
    padding: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    background: var(--beui-background);
}
.nav-item:active {
    background: var(--beui-card);
}
.nav-item.next {
    grid-column: 2;
    text-align: right;
}
.nav-label {
    display: block;
    margin-bottom: 12rpx;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.nav-title {
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.55;
    overflow-wrap: anywhere;
}
.catalog-overlay {
    position: fixed;
    z-index: 90;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
}
.catalog-backdrop {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    background: var(--beui-modal-backdrop);
}
.catalog-drawer {
    position: absolute;
    top: 0;
    bottom: 0;
    left: 0;
    display: flex;
    flex-direction: column;
    width: 86%;
    max-width: 640rpx;
    padding-top: calc(24rpx + env(safe-area-inset-top));
    overflow: hidden;
    border-radius: 0 32rpx 32rpx 0;
    background: var(--beui-background);
    box-shadow: var(--beui-overlay-shadow);
}
.catalog-head {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: space-between;
    gap: 20rpx;
    padding: 16rpx 24rpx 20rpx 32rpx;
    border-bottom: 1rpx solid var(--beui-border);
}
.catalog-title {
    color: var(--beui-foreground);
    font-size: 32rpx;
    font-weight: 600;
}
.close-button {
    padding: 0;
    border: 0;
    font-size: 40rpx;
}
.catalog-scroll {
    flex: 1;
    height: 0;
    min-height: 0;
}
.catalog-list {
    padding: 20rpx 24rpx calc(32rpx + env(safe-area-inset-bottom));
}
.catalog-category {
    display: flex;
    align-items: center;
    gap: 16rpx;
    min-height: max(88rpx, 44px);
    padding: 12rpx 16rpx;
    border-radius: 16rpx;
}
.catalog-category:active {
    background: var(--beui-card);
}
.category-arrow {
    flex: 0 0 auto;
    color: var(--beui-muted-foreground);
    font-size: 32rpx;
    transition: transform 0.18s ease;
}
.category-arrow.expanded {
    transform: rotate(90deg);
}
.category-title {
    color: var(--beui-foreground);
    font-size: 26rpx;
    font-weight: 600;
    overflow-wrap: anywhere;
}
.catalog-children {
    margin: 0 0 16rpx 28rpx;
    padding-left: 16rpx;
    border-left: 1rpx solid var(--beui-border-strong);
}
.catalog-child {
    position: relative;
    display: flex;
    align-items: center;
    min-height: max(88rpx, 44px);
    padding: 16rpx 24rpx;
    border-radius: 9999rpx;
    color: var(--beui-muted-foreground);
}
.catalog-child::before {
    content: '';
    position: absolute;
    top: 50%;
    left: -16rpx;
    width: 16rpx;
    height: 1rpx;
    background: var(--beui-border-strong);
}
.catalog-child.active {
    background: var(--beui-card);
    color: var(--beui-foreground);
    font-weight: 600;
}
.child-title {
    font-size: 24rpx;
    line-height: 1.6;
    overflow-wrap: anywhere;
}
@media (max-width: 360px) {
    .article-navigation {
        grid-template-columns: minmax(0, 1fr);
    }
    .nav-item.next {
        grid-column: auto;
    }
}
</style>
