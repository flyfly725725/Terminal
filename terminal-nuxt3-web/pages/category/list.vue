<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">文章分类</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="分类列表">
        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载分类...</div>
        <div v-else class="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div v-for="category in categories" :key="category.id" class="fade-in">
            <NuxtLink
              :to="{ path: '/category/article/list', query: { id: String(category.id), name: category.name } }"
              class="cat-card block"
            >
              <div class="cat-card-icon">{{ category.icon || '📁' }}</div>
              <h2 class="cat-card-name">{{ category.name }}</h2>
              <p v-if="category.description" class="cat-card-desc">{{ category.description }}</p>
              <span class="cat-count">{{ category.count ?? category.articleCount ?? 0 }} 篇</span>
            </NuxtLink>
          </div>
        </div>

        <div v-if="!pending && !categories.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z"/></svg>
          <p class="text-gray-400">暂无分类</p>
        </div>
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
        <TagListCard />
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
import TagListCard from '~/components/TagListCard.vue'
import { getCategoryList } from '~/composables/useCategory'
import { usePageSeo } from '~/composables/usePageSeo'

const { data: categories, pending } = await useAsyncData<any[]>('category-list', async () => {
  try {
    const res: any = await getCategoryList()
    return res?.success ? (res.data || []) : []
  } catch {
    return []
  }
}, {
  default: () => []
})

usePageSeo({
  title: '文章分类',
  description: '浏览终端旁的碎语文章分类。',
  canonicalPath: '/category/list'
})
</script>
