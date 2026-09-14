<template>
  <nav v-if="pages > 1" class="mt-10 flex justify-center" aria-label="分页">
    <div class="flex items-center gap-2">
      <NuxtLink
        v-if="current > 1"
        :to="pageLocation(current - 1)"
        class="rounded border border-gray-300 bg-white px-3 py-1 text-sm text-gray-500 transition-colors hover:bg-gray-100 dark:border-gray-700 dark:bg-gray-800 dark:hover:bg-gray-700"
        rel="prev"
      >
        上一页
      </NuxtLink>
      <span class="text-sm text-gray-500">{{ current }} / {{ pages }}</span>
      <NuxtLink
        v-if="current < pages"
        :to="pageLocation(current + 1)"
        class="rounded border border-gray-300 bg-white px-3 py-1 text-sm text-gray-500 transition-colors hover:bg-gray-100 dark:border-gray-700 dark:bg-gray-800 dark:hover:bg-gray-700"
        rel="next"
      >
        下一页
      </NuxtLink>
    </div>
  </nav>
</template>

<script setup lang="ts">
const props = defineProps<{
  path: string
  current: number
  pages: number
  query?: Record<string, string | number | undefined>
}>()

const pageLocation = (page: number) => ({
  path: props.path,
  query: {
    ...(props.query || {}),
    ...(page > 1 ? { page: String(page) } : {})
  }
})
</script>
