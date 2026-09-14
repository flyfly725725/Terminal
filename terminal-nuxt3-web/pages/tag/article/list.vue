<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">{{ tagName ? '标签：' + tagName : '标签文章' }}</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="标签文章列表">
        <h2 class="mb-6 text-lg font-semibold text-gray-900 dark:text-white"># {{ tagName }}</h2>

        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载文章...</div>
        <div v-else>
          <ArticleListItem v-for="article in articles" :key="article.id" :article="article" compact />
        </div>

        <div v-if="!pending && !articles.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"/></svg>
          <p class="text-gray-400">此标签下还未发布文章哦~</p>
        </div>

        <PagePagination
          path="/tag/article/list"
          :current="current"
          :pages="pages"
          :query="{ id: tagId || undefined, name: tagName || undefined }"
        />
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
        <CategoryListCard />
        <TagListCard />
      </aside>
    </div>
  </main>

  <Footer />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import ArticleListItem from '~/components/ArticleListItem.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import PagePagination from '~/components/PagePagination.vue'
import TagListCard from '~/components/TagListCard.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import { getTagArticlePageList } from '~/composables/useTag'
import { usePageSeo } from '~/composables/usePageSeo'

type ArticlePage = { items: any[]; current: number; pages: number }
const route = useRoute()
const tagId = computed(() => Number(route.query.id) || 0)
const tagName = computed(() => String(route.query.name || ''))
const page = computed(() => Math.max(1, Number(route.query.page) || 1))
const emptyPage = (): ArticlePage => ({ items: [], current: 1, pages: 1 })

const { data: pageData, pending } = await useAsyncData<ArticlePage>('tag-article-page', async () => {
  if (!tagId.value) return emptyPage()
  try {
    const res: any = await getTagArticlePageList({ current: page.value, size: 10, id: tagId.value })
    return res?.success
      ? { items: res.data || [], current: Number(res.current || page.value), pages: Number(res.pages || 1) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage,
  watch: [tagId, page]
})

const articles = computed(() => pageData.value?.items || [])
const current = computed(() => pageData.value?.current || page.value)
const pages = computed(() => pageData.value?.pages || 1)

usePageSeo({
  title: computed(() => tagName.value ? '标签：' + tagName.value : '标签文章'),
  description: computed(() => tagName.value ? '浏览标签“' + tagName.value + '”下的文章。' : '浏览标签文章。'),
  canonicalPath: computed(() => route.fullPath),
  noindex: computed(() => !tagId.value)
})
</script>
