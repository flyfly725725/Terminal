<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-5xl flex-1 px-5 py-10">
    <h1 class="sr-only">{{ siteName }}</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
      <section aria-label="最新文章">
        <div v-if="pending && !articles.length" class="py-16 text-center text-sm text-gray-400">正在加载文章...</div>
        <div v-else-if="!articles.length" class="py-16 text-center text-sm text-gray-400">暂时还没有文章</div>
        <div v-else>
          <ArticleListItem v-for="article in articles" :key="article.id" :article="article" />
        </div>

        <div v-if="loadMoreLoading" class="flex justify-center py-10">
          <div class="h-6 w-6 animate-spin rounded-full border-2 border-gray-300 border-t-accent"></div>
        </div>
        <div v-else-if="!finished && articles.length" class="flex justify-center py-10">
          <button
            type="button"
            class="rounded-lg border border-gray-200 px-5 py-2 text-sm text-gray-400 transition-all duration-300 hover:border-accent hover:text-accent dark:border-gray-800"
            @click="loadMore"
          >
            加载更多
          </button>
        </div>
        <p v-else-if="finished && articles.length" class="flex justify-center py-10 text-sm text-gray-400">已经到底了~</p>
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
        <CategoryListCard />
        <TagListCard />
        <CopyrightCard />
      </aside>
    </div>
  </main>

  <ScrollToTopButton />
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import ArticleListItem from '~/components/ArticleListItem.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import CopyrightCard from '~/components/CopyrightCard.vue'
import Header from '~/components/Header.vue'
import ScrollToTopButton from '~/components/ScrollToTopButton.vue'
import TagListCard from '~/components/TagListCard.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import { usePageSeo } from '~/composables/usePageSeo'
import { getArticlePageList } from '~/composables/useArticle'
import { useBlogSettingsStore } from '~/stores/blogsettings'

type ArticlePage = {
  items: any[]
  current: number
  pages: number
  size: number
}

const emptyPage = (): ArticlePage => ({ items: [], current: 1, pages: 1, size: 10 })
const { data: initialPage, pending } = await useAsyncData<ArticlePage>('home-articles', async () => {
  try {
    const res: any = await getArticlePageList({ current: 1, size: 10 })
    return res?.success
      ? { items: res.data || [], current: Number(res.current || 1), pages: Number(res.pages || 1), size: Number(res.size || 10) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage
})

const blogSettingsStore = useBlogSettingsStore()
const settings = computed(() => blogSettingsStore.blogSettings || {})
const siteName = computed(() => settings.value.name || '终端旁的碎语')
const introduction = computed(() => settings.value.introduction || '记录技术实践、阅读思考与日常碎记。')
const articles = ref<any[]>(initialPage.value?.items || [])
const current = ref(initialPage.value?.current || 1)
const pages = ref(initialPage.value?.pages || 1)
const size = ref(initialPage.value?.size || 10)
const loadMoreLoading = ref(false)
const finished = ref(current.value >= pages.value)

const loadMore = async () => {
  if (loadMoreLoading.value || finished.value) return
  loadMoreLoading.value = true
  try {
    const nextPage = current.value + 1
    const res: any = await getArticlePageList({ current: nextPage, size: size.value })
    if (res?.success) {
      articles.value = [...articles.value, ...(res.data || [])]
      current.value = Number(res.current || nextPage)
      pages.value = Number(res.pages || pages.value)
      size.value = Number(res.size || size.value)
      finished.value = current.value >= pages.value
    }
  } finally {
    loadMoreLoading.value = false
  }
}

usePageSeo({
  title: '首页',
  description: introduction,
  canonicalPath: '/'
})
</script>
