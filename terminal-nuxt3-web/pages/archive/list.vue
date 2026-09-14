<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">文章归档</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="文章归档">
        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载归档...</div>
        <div v-else class="timeline">
          <div v-for="archive in archives" :key="String(archive.month)" class="fade-in">
            <div class="tl-month">
              <div class="flex items-center gap-3">
                <h2 class="tl-month-title">{{ archive.month }}</h2>
                <span class="cat-count">{{ archive.articles?.length || 0 }} 篇</span>
              </div>
            </div>

            <NuxtLink
              v-for="article in archive.articles || []"
              :key="article.id"
              :to="'/article/' + article.id"
              class="tl-article"
            >
              <time class="tl-article-date" :datetime="String(article.createDate || '')">{{ formatDay(article.createDate) }}</time>
              <span class="tl-article-dot" aria-hidden="true"></span>
              <span class="tl-article-title">{{ article.title }}</span>
              <img v-if="article.cover" :src="article.cover" :alt="String(article.title || '') + '封面'" width="56" height="34" class="tl-article-thumb" loading="lazy">
            </NuxtLink>
          </div>
        </div>

        <div v-if="!pending && !archives.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M5 8h14M5 8a2 2 0 110-4h14a2 2 0 110 4M5 8v10a2 2 0 002 2h10a2 2 0 002-2V8m-9 4h4"/></svg>
          <p class="text-gray-400">暂无归档。</p>
        </div>

        <PagePagination path="/archive/list" :current="current" :pages="pages" />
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
import { computed } from 'vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import PagePagination from '~/components/PagePagination.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import { getArchiveList } from '~/composables/useSearch'
import { usePageSeo } from '~/composables/usePageSeo'

type ArchivePage = { items: any[]; current: number; pages: number }
const route = useRoute()
const page = computed(() => Math.max(1, Number(route.query.page) || 1))
const emptyPage = (): ArchivePage => ({ items: [], current: 1, pages: 1 })

const { data: pageData, pending } = await useAsyncData<ArchivePage>('archive-page', async () => {
  try {
    const res: any = await getArchiveList({ current: page.value, size: 10 })
    return res?.success
      ? { items: res.data || [], current: Number(res.current || page.value), pages: Number(res.pages || 1) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage,
  watch: [page]
})

const archives = computed(() => pageData.value?.items || [])
const current = computed(() => pageData.value?.current || page.value)
const pages = computed(() => pageData.value?.pages || 1)

const formatDay = (value: string) => {
  if (!value) return ''
  const parts = String(value).split(/[-/\s]/)
  return parts.length >= 3 ? parts[2].padStart(2, '0') : String(value)
}

usePageSeo({
  title: '文章归档',
  description: '按时间浏览终端旁的碎语全部文章。',
  canonicalPath: computed(() => route.fullPath)
})
</script>
