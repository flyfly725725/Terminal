<template>
    <div v-if="details && sourceType === 2" class="article-source-notice">
        <strong>转载说明</strong>
        <p>本文为转载文章，版权归原作者所有。</p>
        <a v-if="validSourceUrl" :href="sourceUrl.trim()" target="_blank" rel="noopener noreferrer">
            原文链接：{{ sourceUrl.trim() }}
        </a>
        <p v-else>原文链接待补充</p>
    </div>
    <span v-else-if="!details && sourceLabel" class="article-source-badge"
          :class="sourceType === 1 ? 'is-original' : 'is-reprint'">{{ sourceLabel }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { ARTICLE_SOURCE_OPTIONS, isValidArticleSourceUrl } from '@/composables/articleSource'

const props = defineProps({
    sourceType: { type: Number, default: null },
    sourceUrl: { type: String, default: '' },
    details: { type: Boolean, default: false }
})
const sourceLabel = computed(() => ARTICLE_SOURCE_OPTIONS.find(option => option.value === props.sourceType)?.label)
const validSourceUrl = computed(() => isValidArticleSourceUrl(props.sourceUrl))
</script>

<style scoped>
.article-source-badge {
    display: inline-flex;
    flex: none;
    align-items: center;
    padding: 1px 6px;
    border: 1px solid currentColor;
    border-radius: 4px;
    font-size: 11px;
    font-weight: 400;
    line-height: 18px;
    white-space: nowrap;
}
.is-original { color: #047857; }
.is-reprint { color: #b45309; }
.article-source-notice {
    margin: 20px 0;
    padding: 14px 16px;
    border: 1px solid #e5e7eb;
    border-radius: 8px;
    color: #4b5563;
    background: #f9fafb;
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}
.article-source-notice strong { font-weight: 500; }
.article-source-notice p { margin: 4px 0; }
.article-source-notice a { color: #047857; text-decoration: underline; text-underline-offset: 3px; }
:global(.dark .article-source-badge.is-original) { color: #6ee7b7; }
:global(.dark .article-source-badge.is-reprint) { color: #fbbf24; }
:global(.dark .article-source-notice) { color: #d1d5db; border-color: #374151; background: #1f2937; }
:global(.dark .article-source-notice a) { color: #6ee7b7; }
</style>
