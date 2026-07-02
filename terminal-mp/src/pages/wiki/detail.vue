<template>
  <view class="page-wiki-detail">
    <!-- 加载中 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 知识库内容 -->
    <view v-else-if="catalogs.length > 0" class="wiki-content">
      <!-- 目录列表 -->
      <view class="catalog-section">
        <view class="section-header">
          <text class="section-title">目录</text>
        </view>
        <view class="catalog-list">
          <view v-for="(catalog, index) in catalogs" :key="`catalog-${catalog.id}`" class="catalog-group">
            <!-- 一级目录标题（分类） -->
            <view
              class="catalog-category"
              @click="toggleCategory(index)"
            >
              <text class="category-title">{{ catalog.title }}</text>
              <text class="category-arrow" :class="{ expanded: expandedCategories[index] }">▸</text>
            </view>
            <!-- 二级目录（文章列表） -->
            <view v-if="expandedCategories[index] && catalog.children && catalog.children.length" class="catalog-children">
              <view
                v-for="child in catalog.children"
                :key="`child-${child.id}`"
                class="catalog-child"
                :class="{ active: currentArticleId === Number(child.articleId) }"
                @click="goToArticle(child)"
              >
                <text class="child-title">{{ child.title }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 文章内容 -->
      <view v-if="currentArticle" class="article-section">
        <view class="article-header">
          <text class="article-title">{{ currentArticle.title }}</text>
        </view>
        <view class="article-body">
          <MarkdownRenderer
            v-if="currentArticle.content"
            :key="currentArticleId"
            :content="currentArticle.content"
          />
        </view>

        <!-- 上下篇导航 -->
        <view class="article-navigation" v-if="preNext">
          <view
            v-if="preNext.preArticle"
            class="nav-item"
            @click="goToArticleById(preNext.preArticle.articleId)"
          >
            <text class="nav-label">← 上一篇</text>
            <text class="nav-title">{{ preNext.preArticle.articleTitle }}</text>
          </view>
          <view
            v-if="preNext.nextArticle"
            class="nav-item next"
            @click="goToArticleById(preNext.nextArticle.articleId)"
          >
            <text class="nav-label">下一篇 →</text>
            <text class="nav-title">{{ preNext.nextArticle.articleTitle }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else
      text="知识库不存在"
      :show-button="true"
      button-text="返回知识库列表"
      @action="goToWikiList"
    />
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import { getWikiCatalogs, getWikiArticlePreNext } from '@/api/wiki'
import { getArticleDetail } from '@/api/article'
import EmptyState from '@/components/EmptyState.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'

const wikiId = ref(null)
const initialArticleId = ref(null)
const catalogs = ref([])
const expandedCategories = reactive({})
const currentArticleId = ref(null)
const currentArticle = ref(null)
const preNext = ref(null)
const loading = ref(true)

async function loadCatalogs() {
  try {
    console.log('wikiId:', wikiId.value, 'initialArticleId:', initialArticleId.value)
    const res = await getWikiCatalogs(wikiId.value)
    console.log('目录接口返回:', JSON.stringify(res))
    if (res.success) {
      catalogs.value = res.data || []
      console.log('catalogs:', JSON.stringify(catalogs.value))
      // 默认展开所有一级目录
      catalogs.value.forEach((_, index) => {
        expandedCategories[index] = true
      })
      // 加载文章
      if (initialArticleId.value) {
        // 优先使用 URL 传入的 articleId，与 PC 端 /wiki/:wikiId?articleId=xx 保持一致
        loadArticle(initialArticleId.value)
        // 展示对应的一级目录
        expandCategoryByArticleId(initialArticleId.value)
      } else if (catalogs.value.length > 0) {
        // 默认加载第一篇二级文章
        const firstChild = findFirstChild(catalogs.value)
        if (firstChild && firstChild.articleId) {
          loadArticle(Number(firstChild.articleId))
        }
      }
    }
  } catch (error) {
    console.error('加载目录失败:', JSON.stringify(error))
  } finally {
    loading.value = false
  }
}

// 查找第一个有 articleId 的子目录
function findFirstChild(catalogList) {
  for (const catalog of catalogList) {
    if (catalog.children && catalog.children.length > 0) {
      return catalog.children[0]
    }
  }
  return null
}

// 根据 articleId 找到并展开对应的一级目录
function expandCategoryByArticleId(articleId) {
  const targetArticleId = Number(articleId)
  catalogs.value.forEach((catalog, index) => {
    if (catalog.children && catalog.children.some(child => Number(child.articleId) === targetArticleId)) {
      expandedCategories[index] = true
    }
  })
}

function toggleCategory(index) {
  expandedCategories[index] = !expandedCategories[index]
}

async function loadArticle(articleId) {
  const targetArticleId = Number(articleId)
  if (!targetArticleId) return

  try {
    currentArticleId.value = targetArticleId
    currentArticle.value = null
    preNext.value = null

    const res = await getArticleDetail(targetArticleId)
    if (res.success) {
      currentArticle.value = res.data
    }
    // 加载上下篇
    loadPreNext(targetArticleId)
  } catch (error) {
    console.error('加载文章失败:', error)
  }
}

async function loadPreNext(articleId) {
  try {
    const res = await getWikiArticlePreNext({ id: wikiId.value, articleId })
    if (res.success) {
      preNext.value = res.data
    }
  } catch (error) {
    console.error('加载上下篇失败:', error)
  }
}

function goToArticle(child) {
  if (child.articleId) {
    loadArticle(Number(child.articleId))
  }
}

function goToArticleById(articleId) {
  const targetArticleId = Number(articleId)
  if (targetArticleId) {
    loadArticle(targetArticleId)
    expandCategoryByArticleId(targetArticleId)
  }
}

function goToWikiList() {
  uni.navigateBack()
}

onLoad((options) => {
  wikiId.value = Number(options.id)
  initialArticleId.value = Number(options.articleId || options.article_id)
  loadCatalogs()
})

onPullDownRefresh(async () => {
  await loadCatalogs()
  uni.stopPullDownRefresh()
})
</script>

<style scoped>

.page-wiki-detail {
  min-height: 100vh;
  background: #fff;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.loading-spinner {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #f0f0f0;
  border-top-color: #10b981;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  font-size: 28rpx;
  color: #888;
  margin-top: 24rpx;
}

.catalog-section {
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.section-header {
  margin-bottom: 16rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.catalog-list {
  background: #f5f5f5;
  border-radius: 12rpx;
  padding: 12rpx 0;
}

.catalog-group {
  /* 一级目录分组 */
}

.catalog-category {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 24rpx;
}

.category-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.category-arrow {
  font-size: 24rpx;
  color: #888;
  transition: transform 0.2s;
}

.category-arrow.expanded {
  transform: rotate(90deg);
}

.catalog-children {
  padding-bottom: 8rpx;
}

.catalog-child {
  padding: 16rpx 24rpx 16rpx 48rpx;
  border-left: 4rpx solid transparent;
}

.catalog-child.active {
  border-left-color: #10b981;
  background: #f0fdf4;
}

.catalog-child:active {
  background: #f5f5f5;
}

.child-title {
  font-size: 28rpx;
  color: #1a1a1a;
}

.catalog-child.active .child-title {
  color: #10b981;
  font-weight: 500;
}

.article-section {
  padding: 32rpx 32rpx;
}

.article-header {
  margin-bottom: 32rpx;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.article-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.article-body {
  margin-bottom: 60rpx;
}

.article-navigation {
  border-top: 1rpx solid #f0f0f0;
  padding-top: 24rpx;
}

.nav-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.nav-item:last-child {
  border-bottom: none;
}

.nav-item:active {
  background: #f5f5f5;
}

.nav-item.next {
  text-align: right;
}

.nav-label {
  font-size: 22rpx;
  color: #888;
  display: block;
  margin-bottom: 8rpx;
}

.nav-title {
  font-size: 28rpx;
  color: #1a1a1a;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
