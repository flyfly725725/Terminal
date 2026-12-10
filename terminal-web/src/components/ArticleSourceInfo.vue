<template>
    <p v-if="details && sourceType === 2" class="article-source-notice">
        <template v-if="validSourceUrl">
            本文转载自：<a :href="sourceUrl.trim()" target="_blank"
                      rel="noopener noreferrer">{{ sourceUrl.trim() }}</a>，版权归原作者所有。
        </template>
        <template v-else>转载文章，版权归原作者所有。</template>
    </p>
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
.is-original { color: var(--beui-success, #047857); }
.is-reprint { color: var(--beui-warning-text, #b45309); }
.article-source-notice {
    margin: 0 0 12px;
    color: var(--beui-muted-foreground, #4b5563);
    font-size: 13px;
    line-height: 1.6;
    overflow-wrap: anywhere;
}
.article-source-notice a {
    color: var(--beui-accent-text, #047857);
    text-decoration: underline;
    text-underline-offset: 3px;
}
</style>
