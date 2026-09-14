<template>
  <NuxtLink :to="`/article/${article.id}`" class="article-item fade-in">
    <time class="article-date" :datetime="dateValue">{{ formatDate(dateValue, compact) }}</time>

    <h2 class="article-title">
      {{ article.title }}
      <el-icon class="article-arrow" aria-hidden="true"><ArrowRight /></el-icon>
    </h2>

    <p v-if="!compact && article.summary" class="article-summary">{{ article.summary }}</p>

    <div class="article-meta">
      <template v-if="!compact">
        <span v-if="article.author" class="inline-flex items-center gap-0.5">
          <el-icon><User /></el-icon>
          {{ article.author }}
        </span>
        <span v-if="article.author" class="dot"></span>
        <span v-for="tag in article.tags || []" :key="tag.id" class="mini-tag">{{ tag.name }}</span>
        <span class="dot"></span>
        <span>{{ article.category?.name || article.categoryName || '未分类' }}</span>
        <span v-if="article.wordCount || article.totalWords" class="dot"></span>
        <span v-if="article.wordCount || article.totalWords">{{ article.wordCount || article.totalWords }} 字</span>
        <span v-if="article.readNum" class="dot"></span>
        <span v-if="article.readNum" class="inline-flex items-center gap-0.5">
          <el-icon><View /></el-icon>
          {{ article.readNum }}
        </span>
        <span v-if="article.isTop" class="ml-2 rounded bg-red-500 px-2 py-0.5 text-xs text-white">置顶</span>
      </template>
      <template v-else>
        <span>{{ article.createDate || article.createTime }}</span>
      </template>
    </div>
  </NuxtLink>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowRight, User, View } from '@element-plus/icons-vue'

const props = defineProps<{
  article: any
  compact?: boolean
}>()

const compact = computed(() => Boolean(props.compact))
const dateValue = computed(() => props.article?.createDate || props.article?.createTime || '')

const formatDate = (value: string, isCompact: boolean) => {
  if (!value) return ''
  const parts = String(value).split(/[-/\s]/)
  if (isCompact && parts.length >= 2) {
    const month = parts[1].padStart(2, '0')
    const day = (parts[2] || '01').padStart(2, '0')
    return `${month} / ${day}`
  }
  if (parts.length >= 3) {
    return `${parts[0]} / ${parts[1].padStart(2, '0')} / ${parts[2].padStart(2, '0')}`
  }
  return String(value)
}
</script>
