<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">{{ categoryName ? '分类：' + categoryName : '分类文章' }}</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="分类文章列表">
        <h2 class="mb-6 text-lg font-semibold text-gray-900 dark:text-white">{{ categoryName }}</h2>

        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载文章...</div>
        <div v-else>
          <ArticleListItem v-for="article in articles" :key="article.id" :article="article" compact />
        </div>

        <div v-if="!pending && !articles.length" class="flex flex-col items-center justify-center py-20">
          <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z"/></svg>
          <p class="text-gray-400">此分类下还未发布文章哦~</p>
        </div>

        <PagePagination
          path="/category/article/list"
          :current="current"
          :pages="pages"
          :query="{ id: categoryId || undefined, name: categoryName || undefined }"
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
import { getCategoryArticlePageList } from '~/composables/useCategory'
import { usePageSeo } from '~/composables/usePageSeo'

type ArticlePage = { items: any[]; current: number; pages: number }
const route = useRoute()
const categoryId = computed(() => Number(route.query.id) || 0)
const categoryName = computed(() => String(route.query.name || ''))
const page = computed(() => Math.max(1, Number(route.query.page) || 1))
const emptyPage = (): ArticlePage => ({ items: [], current: 1, pages: 1 })

const { data: pageData, pending } = await useAsyncData<ArticlePage>('category-article-page', async () => {
  if (!categoryId.value) return emptyPage()
  try {
    const res: any = await getCategoryArticlePageList({ current: page.value, size: 10, id: categoryId.value })
    return res?.success
      ? { items: res.data || [], current: Number(res.current || page.value), pages: Number(res.pages || 1) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage,
  watch: [categoryId, page]
})

const articles = computed(() => pageData.value?.items || [])
const current = computed(() => pageData.value?.current || page.value)
const pages = computed(() => pageData.value?.pages || 1)

usePageSeo({
  title: computed(() => categoryName.value ? '分类：' + categoryName.value : '分类文章'),
  description: computed(() => categoryName.value ? '浏览分类“' + categoryName.value + '”下的文章。' : '浏览分类文章。'),
  canonicalPath: computed(() => route.fullPath),
  noindex: computed(() => !categoryId.value)
})
</script>
