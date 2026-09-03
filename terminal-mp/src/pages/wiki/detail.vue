<template>
  <view class="page-wiki-detail">
    <AppHeader variant="page" title="知识库" />

    <view v-if="loading" class="loading-state">
      <view class="loading-spinner"></view>
      <text class="loading-label">正在整理目录</text>
    </view>

    <view v-else-if="catalogs.length" class="wiki-content">
      <view class="catalog-section">
        <view class="catalog-head">
          <view>
            <text class="section-kicker">CONTENTS</text>
            <text class="catalog-title">专题目录</text>
          </view>
          <text class="catalog-count">{{ catalogs.length }} CHAPTERS</text>
        </view>
        <view class="catalog-list">
          <view v-for="(catalog, index) in catalogs" :key="catalog.id" class="catalog-group">
            <view class="catalog-category" @click="toggleCategory(index)">
              <text class="category-index">{{ String(index + 1).padStart(2, '0') }}</text>
              <text class="category-title">{{ catalog.title }}</text>
              <text class="category-arrow" :class="{ expanded: expandedCategories[index] }">›</text>
            </view>
            <view v-if="expandedCategories[index] && catalog.children?.length" class="catalog-children">
              <view
                v-for="child in catalog.children"
                :key="child.id"
                class="catalog-child"
                :class="{ active: currentArticleId === Number(child.articleId) }"
                @click="goToArticle(child)"
              >
                <text class="child-mark">—</text>
                <text class="child-title">{{ child.title }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="currentArticle" class="article-section">
        <text class="section-kicker">CURRENT NOTE</text>
        <text class="article-title">{{ currentArticle.title }}</text>
        <text v-if="currentArticle.summary" class="article-summary">{{ currentArticle.summary }}</text>
        <view class="article-meta">
          <text v-if="currentArticle.readTime">{{ currentArticle.readTime }}</text>
          <text v-if="currentArticle.totalWords">{{ currentArticle.totalWords }} 字</text>
        </view>
        <view class="article-body">
          <MarkdownRenderer
            v-if="currentArticle.content"
            :key="currentArticleId"
            :content="currentArticle.content"
          />
        </view>

        <view v-if="preNext" class="article-navigation">
          <view v-if="preNext.preArticle" class="nav-item" @click="goToArticleById(preNext.preArticle.articleId)">
            <text class="nav-label">PREVIOUS</text>
            <text class="nav-title">← {{ preNext.preArticle.articleTitle }}</text>
          </view>
          <view v-if="preNext.nextArticle" class="nav-item next" @click="goToArticleById(preNext.nextArticle.articleId)">
            <text class="nav-label">NEXT</text>
            <text class="nav-title">{{ preNext.nextArticle.articleTitle }} →</text>
          </view>
        </view>
      </view>
    </view>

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
import { reactive, ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import { getWikiCatalogs, getWikiArticlePreNext } from '@/api/wiki'
import { getArticleDetail } from '@/api/article'
import EmptyState from '@/components/EmptyState.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import AppHeader from '@/components/AppHeader.vue'

const wikiId = ref(null)
const initialArticleId = ref(null)
const catalogs = ref([])
const expandedCategories = reactive({})
const currentArticleId = ref(null)
const currentArticle = ref(null)
const preNext = ref(null)
const loading = ref(true)

function findFirstChild(catalogList) {
  for (const catalog of catalogList) {
    if (catalog.children?.length) return catalog.children[0]
  }
  return null
}

function expandCategoryByArticleId(articleId) {
  const targetId = Number(articleId)
  catalogs.value.forEach((catalog, index) => {
    if (catalog.children?.some(child => Number(child.articleId) === targetId)) {
      expandedCategories[index] = true
    }
  })
}

async function loadCatalogs() {
  loading.value = true
  try {
    const res = await getWikiCatalogs(wikiId.value)
    if (res.success) {
      catalogs.value = res.data || []
      catalogs.value.forEach((_, index) => {
        expandedCategories[index] = index === 0
      })
      const articleId = initialArticleId.value || findFirstChild(catalogs.value)?.articleId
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

function toggleCategory(index) {
  expandedCategories[index] = !expandedCategories[index]
}

async function loadArticle(articleId) {
  const targetId = Number(articleId)
  if (!targetId) return
  try {
    currentArticleId.value = targetId
    currentArticle.value = null
    preNext.value = null
    const res = await getArticleDetail(targetId)
    if (res.success) currentArticle.value = res.data
    await loadPreNext(targetId)
  } catch (error) {
    console.error('加载文章失败:', error)
  }
}

async function loadPreNext(articleId) {
  try {
    const res = await getWikiArticlePreNext({ id: wikiId.value, articleId })
    if (res.success) preNext.value = res.data
  } catch (error) {
    console.error('加载上下篇失败:', error)
  }
}

function goToArticle(child) {
  if (child.articleId) loadArticle(child.articleId)
}

function goToArticleById(articleId) {
  const targetId = Number(articleId)
  if (!targetId) return
  expandCategoryByArticleId(targetId)
  loadArticle(targetId)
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
  background: #f7f8f6;
}

.catalog-section {
  padding: 44rpx 40rpx 48rpx;
  border-bottom: 1rpx solid #dfe4e0;
  background: #eef2ee;
}

.catalog-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20rpx;
  margin-bottom: 26rpx;
}

.catalog-title {
  display: block;
  margin-top: 8rpx;
  color: #17201c;
  font-size: 38rpx;
  font-weight: 700;
}

.catalog-count {
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
}

.catalog-list {
  border-top: 2rpx solid #17201c;
}

.catalog-group {
  border-bottom: 1rpx solid #cfd7d1;
}

.catalog-category {
  min-height: 92rpx;
  display: grid;
  grid-template-columns: 42rpx 1fr auto;
  align-items: center;
  gap: 18rpx;
}

.category-index {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
  font-weight: 700;
}

.category-title {
  color: #17201c;
  font-size: 27rpx;
  font-weight: 650;
}

.category-arrow {
  color: #7f8984;
  font-size: 34rpx;
  transform: rotate(0deg);
  transition: transform 0.18s ease;
}

.category-arrow.expanded {
  transform: rotate(90deg);
}

.catalog-children {
  padding: 0 0 18rpx 60rpx;
}

.catalog-child {
  min-height: 72rpx;
  display: grid;
  grid-template-columns: 24rpx 1fr;
  align-items: center;
  gap: 12rpx;
  padding: 0 16rpx;
  border-left: 4rpx solid transparent;
}

.catalog-child.active {
  border-left-color: #0b9b6d;
  background: #e6f6ef;
}

.child-mark {
  color: #7f8984;
}

.child-title {
  color: #4f5b55;
  font-size: 24rpx;
}

.catalog-child.active .child-title {
  color: #087451;
  font-weight: 600;
}

.article-section {
  padding: 54rpx 40rpx 70rpx;
}

.article-title {
  display: block;
  margin-top: 18rpx;
  color: #17201c;
  font-size: 46rpx;
  font-weight: 750;
  line-height: 1.45;
}

.article-summary {
  display: block;
  margin-top: 18rpx;
  color: #4f5b55;
  font-size: 26rpx;
  line-height: 1.75;
}

.article-meta {
  display: flex;
  gap: 18rpx;
  margin-top: 22rpx;
  color: #7f8984;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 18rpx;
}

.article-body {
  margin-top: 52rpx;
}

.article-navigation {
  margin-top: 64rpx;
  border-top: 1rpx solid #dfe4e0;
}

.nav-item {
  padding: 32rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
}

.nav-item.next {
  text-align: right;
}

.nav-label {
  display: block;
  margin-bottom: 8rpx;
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 17rpx;
  font-weight: 650;
}

.nav-title {
  color: #17201c;
  font-size: 25rpx;
  line-height: 1.55;
}
</style>
