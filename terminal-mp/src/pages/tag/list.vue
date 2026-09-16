<template>
  <view class="page-shell page-tag-list">
    <AppHeader />

    <view class="page-intro">
      <text class="eyebrow">INDEX OF IDEAS</text>
      <text class="page-title">标签索引</text>
      <text class="page-subtitle">{{ tags.length }} 个关键词，连接散落在文章里的想法。</text>
    </view>

    <view class="tag-search">
      <image src="/static/icons/search-magnifier.png" class="search-icon" mode="aspectFit" />
      <input
        v-model="keyword"
        class="search-input"
        type="text"
        placeholder="筛选标签"
        confirm-type="search"
      />
      <text v-if="keyword" class="clear-button" @click="keyword = ''">×</text>
    </view>

    <view v-if="!keyword && quickTags.length" class="quick-section">
      <text class="section-kicker">TRENDING</text>
      <text class="section-title">常读标签</text>
      <view class="quick-tags">
        <TagCard
          v-for="(tag, index) in quickTags"
          :key="`quick-${tag.id}`"
          :tag="tag"
          :emphasized="index < 2"
        />
      </view>
    </view>

    <view class="all-tags-section">
      <view class="section-head">
        <view>
          <text class="section-kicker">A — Z</text>
          <text class="section-title">全部标签</text>
        </view>
        <text class="result-count">显示 {{ filteredTags.length }} 个</text>
      </view>
      <view class="tag-index-list">
        <view v-for="group in groupedTags" :key="group.letter" class="tag-letter-group">
          <text class="tag-letter">{{ group.letter }}</text>
          <view class="letter-tags">
            <text
              v-for="tag in group.tags"
              :key="tag.id"
              class="letter-tag"
              @click="goToArticles(tag)"
            >
              {{ tag.name }}
            </text>
          </view>
        </view>
      </view>
    </view>

    <EmptyState v-if="!loading && filteredTags.length === 0" :text="keyword ? '没有匹配的标签' : '暂无标签'" />
  </view>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getTagList } from '@/api/tag'
import TagCard from '@/components/TagCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import AppHeader from '@/components/AppHeader.vue'
import { trackTab } from '@/utils/tab'

const tags = ref([])
const keyword = ref('')
const loading = ref(false)
onShow(() => trackTab('/pages/tag/list'))
const quickTags = computed(() => tags.value.slice(0, 6))
const filteredTags = computed(() => {
  const word = keyword.value.trim().toLowerCase()
  if (!word) return tags.value
  return tags.value.filter(tag => (tag.name || '').toLowerCase().includes(word))
})
const groupedTags = computed(() => {
  const groupMap = new Map()
  filteredTags.value.forEach((tag) => {
    const name = String(tag.name || '').trim()
    const firstChar = name.charAt(0).toUpperCase()
    const letter = /^[A-Z]$/.test(firstChar) ? firstChar : '中'
    if (!groupMap.has(letter)) groupMap.set(letter, [])
    groupMap.get(letter).push(tag)
  })

  return Array.from(groupMap.entries())
    .sort(([left], [right]) => {
      if (left === '中') return 1
      if (right === '中') return -1
      return left.localeCompare(right)
    })
    .map(([letter, groupTags]) => ({ letter, tags: groupTags }))
})

async function loadTags() {
  loading.value = true
  try {
    const res = await getTagList()
    if (res.success) tags.value = res.data || []
  } catch (error) {
    console.error('加载标签失败:', error)
  } finally {
    loading.value = false
  }
}

function goToArticles(tag) {
  uni.navigateTo({
    url: `/pages/tag/articles?id=${tag.id}&name=${encodeURIComponent(tag.name || '')}`
  })
}

onPullDownRefresh(async () => {
  await loadTags()
  uni.stopPullDownRefresh()
})

onMounted(loadTags)
</script>

<style scoped>
.tag-search {
  height: 88rpx;
  display: grid;
  grid-template-columns: 32rpx 1fr auto;
  align-items: center;
  gap: 16rpx;
  margin: 36rpx 40rpx 0;
  padding: 0 24rpx;
  border: 1rpx solid #dfe4e0;
  border-radius: 12rpx;
  background: #ffffff;
}

.search-icon {
  width: 32rpx;
  height: 32rpx;
}

.search-input {
  width: 100%;
  height: 86rpx;
  color: #17201c;
  font-size: 26rpx;
}

.clear-button {
  color: #7f8984;
  font-size: 34rpx;
  text-align: center;
}

.quick-section,
.all-tags-section {
  padding: 52rpx 40rpx 0;
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
  margin-top: 26rpx;
}

.result-count {
  color: #7f8984;
  font-size: 20rpx;
}

.tag-index-list {
  border-top: 2rpx solid #17201c;
}

.tag-letter-group {
  min-height: 140rpx;
  display: grid;
  grid-template-columns: 76rpx 1fr;
  gap: 0;
  padding: 32rpx 0;
  border-bottom: 1rpx solid #dfe4e0;
}

.tag-letter {
  color: #087451;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 24rpx;
  font-weight: 700;
  line-height: 1.5;
}

.letter-tags {
  display: flex;
  flex-wrap: wrap;
  align-content: flex-start;
  gap: 14rpx 28rpx;
}

.letter-tag {
  color: #4f5b55;
  font-size: 23rpx;
  line-height: 1.6;
}

.letter-tag:active {
  color: #087451;
}
</style>
