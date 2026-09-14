<template>
  <section v-if="categories.length" class="card p-5">
    <h2 class="mb-3 text-sm font-semibold text-gray-900 dark:text-white">分类</h2>
    <nav aria-label="文章分类" class="space-y-1">
      <NuxtLink
        v-for="category in categories"
        :key="category.id"
        :to="{ path: '/category/article/list', query: { id: String(category.id), name: category.name } }"
        class="cat-item"
      >
        <span class="cat-name">{{ category.name }}</span>
        <span class="cat-count">{{ category.count ?? category.articleCount ?? 0 }}</span>
      </NuxtLink>
    </nav>
  </section>
</template>

<script setup lang="ts">
import { getCategoryList } from '~/composables/useCategory'

const { data: categories } = await useAsyncData('sidebar-categories', async () => {
  try {
    const res: any = await getCategoryList()
    return res?.success ? (res.data || []) : []
  } catch {
    return []
  }
}, {
  default: () => []
})
</script>
