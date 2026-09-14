<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">知识库</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="知识库列表">
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div v-for="wiki in wikis" :key="wiki.id" class="fade-in">
            <NuxtLink
              :to="{ path: '/wiki/' + wiki.id, query: { articleId: wiki.firstArticleId || undefined } }"
              class="wiki-card block"
            >
              <img :src="wiki.cover || defaultImage" :alt="String(wiki.title || '') + '封面'" width="640" height="140" class="wiki-card-cover" loading="lazy">
              <div class="p-4">
                <h2 class="wiki-card-name">{{ wiki.title }}</h2>
                <p v-if="wiki.summary" class="wiki-card-desc mt-1">{{ wiki.summary }}</p>
                <div class="mt-3 flex items-center justify-between border-t border-gray-100 pt-3 text-xs text-gray-400 dark:border-gray-800">
                  <span>{{ wiki.articleCount || 0 }} 篇文章</span>
                  <time :datetime="String(wiki.updateTime || '')">{{ wiki.updateTime }}</time>
                </div>
              </div>
            </NuxtLink>
          </div>
        </div>

        <div v-if="!wikis.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/></svg>
          <p class="text-gray-400">暂无知识库</p>
        </div>
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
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
import defaultImage from '~/assets/no-image.png'
import { getWikiList } from '~/composables/useWiki'
import { usePageSeo } from '~/composables/usePageSeo'

const { data: wikis } = await useAsyncData<any[]>('wiki-list', async () => {
  try {
    const res: any = await getWikiList({})
    return res?.success ? (res.data || []).filter((item: any) => item?.id) : []
  } catch {
    return []
  }
}, {
  default: () => []
})

usePageSeo({
  title: '知识库',
  description: '浏览终端旁的碎语知识库。',
  canonicalPath: '/wiki/list'
})
</script>
