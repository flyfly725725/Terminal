<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">文章标签</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="标签列表">
        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载标签...</div>
        <div v-else class="flex flex-wrap gap-3">
          <NuxtLink
            v-for="tag in tags"
            :key="tag.id"
            :to="{ path: '/tag/article/list', query: { id: String(tag.id), name: tag.name } }"
            class="tag-pill flex items-center gap-2"
          >
            <span>{{ tag.name }}</span>
            <span class="text-xs opacity-60">{{ tag.count ?? tag.articleCount ?? 0 }}</span>
          </NuxtLink>
        </div>

        <div v-if="!pending && !tags.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"/></svg>
          <p class="text-gray-400">暂无标签</p>
        </div>
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
        <CategoryListCard />
      </aside>
    </div>
  </main>

  <Footer />
  </div>
</template>

<script setup lang="ts">
import Header from '~/components/Header.vue'
import Footer from '~/components/Footer.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import { getTagList } from '~/composables/useTag'
import { usePageSeo } from '~/composables/usePageSeo'

const { data: tags, pending } = await useAsyncData<any[]>('tag-list', async () => {
  try {
    const res: any = await getTagList()
    return res?.success ? (res.data || []) : []
  } catch {
    return []
  }
}, {
  default: () => []
})

usePageSeo({
  title: '文章标签',
  description: '浏览终端旁的碎语文章标签。',
  canonicalPath: '/tag/list'
})
</script>
