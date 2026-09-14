<template>
  <nav class="wiki-catalog" aria-label="知识库目录">
    <p v-if="!catalogs.length" class="px-3 py-4 text-sm text-gray-400">暂无目录</p>

    <template v-for="catalog in catalogs" :key="catalog.id || catalog.title">
      <details v-if="catalog.children?.length" class="wiki-catalog-group" :open="isExpanded(catalog)">
        <summary class="wiki-catalog-summary">
          <span class="min-w-0 flex-1 truncate" v-html="catalog.title"></span>
          <el-icon class="wiki-catalog-arrow"><ArrowDown /></el-icon>
        </summary>
        <ul class="wiki-catalog-children">
          <li v-for="child in catalog.children" :key="child.id || child.articleId || child.title">
            <NuxtLink
              v-if="child.articleId"
              :to="articleLink(child.articleId)"
              class="wiki-catalog-link"
              :class="{ active: isActive(child.articleId) }"
              :aria-current="isActive(child.articleId) ? 'page' : undefined"
            >
              <span class="truncate" v-html="child.title"></span>
            </NuxtLink>
            <span v-else class="wiki-catalog-link text-gray-400" v-html="child.title"></span>
          </li>
        </ul>
      </details>

      <NuxtLink
        v-else-if="catalog.articleId"
        :to="articleLink(catalog.articleId)"
        class="wiki-catalog-summary"
        :class="{ active: isActive(catalog.articleId) }"
        :aria-current="isActive(catalog.articleId) ? 'page' : undefined"
      >
        <span class="min-w-0 flex-1 truncate" v-html="catalog.title"></span>
      </NuxtLink>
      <div v-else class="wiki-catalog-summary">
        <span class="min-w-0 flex-1 truncate" v-html="catalog.title"></span>
      </div>
    </template>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'

const props = defineProps<{
  catalogs?: any[]
  wikiId: string | number
  currentArticleId?: string | number
}>()

const catalogs = computed(() => props.catalogs || [])

const articleLink = (articleId: string | number) => ({
  path: `/wiki/${props.wikiId}`,
  query: { articleId: String(articleId) }
})

const isActive = (articleId?: string | number | null) => Boolean(articleId) && String(articleId) === String(props.currentArticleId || '')

const isExpanded = (catalog: any) => {
  if (isActive(catalog.articleId)) return true
  return (catalog.children || []).some((child: any) => isActive(child.articleId))
}
</script>

<style scoped>
.wiki-catalog {
  color: #6b7280;
  font-size: 14px;
}

.wiki-catalog-group {
  margin-bottom: 2px;
}

.wiki-catalog-summary {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  color: #6b7280;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  list-style: none;
  text-align: left;
  text-decoration: none;
  transition: background-color .2s, color .2s;
}

.wiki-catalog-summary::-webkit-details-marker {
  display: none;
}

.wiki-catalog-summary:hover,
.wiki-catalog-summary.active {
  color: #10b981;
  background: #f3f4f6;
}

.wiki-catalog-arrow {
  flex: none;
  transition: transform .2s;
}

.wiki-catalog-group[open] .wiki-catalog-arrow {
  transform: rotate(180deg);
}

.wiki-catalog-children {
  margin: 2px 0 4px;
  padding: 0;
  list-style: none;
}

.wiki-catalog-link {
  display: flex;
  min-width: 0;
  align-items: center;
  padding: 8px 12px 8px 40px;
  color: #6b7280;
  border-radius: 8px;
  line-height: 1.5;
  text-decoration: none;
  transition: background-color .2s, color .2s;
}

.wiki-catalog-link:hover,
.wiki-catalog-link.active {
  color: #10b981;
  background: #f3f4f6;
}

:global(.dark) .wiki-catalog,
:global(.dark) .wiki-catalog-summary,
:global(.dark) .wiki-catalog-link {
  color: #9ca3af;
}

:global(.dark) .wiki-catalog-summary:hover,
:global(.dark) .wiki-catalog-summary.active,
:global(.dark) .wiki-catalog-link:hover,
:global(.dark) .wiki-catalog-link.active {
  color: #10b981;
  background: #1f2937;
}
</style>
