<template>
  <section v-if="tags.length" class="card p-5">
    <h2 class="mb-3 text-sm font-semibold text-gray-900 dark:text-white">标签</h2>
    <nav aria-label="文章标签" class="flex flex-wrap gap-2">
      <NuxtLink
        v-for="tag in tags"
        :key="tag.id"
        :to="{ path: '/tag/article/list', query: { id: String(tag.id), name: tag.name } }"
        class="tag-pill"
      >
        {{ tag.name }}
      </NuxtLink>
    </nav>
  </section>
</template>

<script setup lang="ts">
import { getTagList } from '~/composables/useTag'

const { data: tags } = await useAsyncData('sidebar-tags', async () => {
  try {
    const res: any = await getTagList()
    return res?.success ? (res.data || []) : []
  } catch {
    return []
  }
}, {
  default: () => []
})
</script>
