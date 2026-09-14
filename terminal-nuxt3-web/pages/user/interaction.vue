<template>
  <div class="flex min-h-screen flex-col">
    <Header />
    <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
      <header class="mb-8">
        <p class="mb-3 font-mono text-xs font-semibold tracking-[0.22em] text-accent">ACCOUNT</p>
        <h1 class="text-3xl font-bold text-gray-900 dark:text-white">我的互动</h1>
        <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">{{ userStore.userInfo.nickname || '登录后查看你的评论、点赞和收藏。' }}</p>
      </header>

      <div v-if="!userStore.isLoggedIn" class="border-y border-gray-100 py-20 text-center dark:border-gray-800">
        <p class="text-sm text-gray-400">登录后查看你的互动记录</p>
        <button type="button" class="primary-button mt-5" @click="openLogin">登录 / 注册</button>
      </div>

      <template v-else>
        <nav class="mb-6 flex gap-5 border-b border-gray-100 dark:border-gray-800" aria-label="互动类型">
          <NuxtLink
            v-for="tab in tabs"
            :key="tab.value"
            :to="{ path: '/user/interaction', query: tab.value === 'comment' ? {} : { tab: tab.value } }"
            class="interaction-tab"
            :class="{ active: activeTab === tab.value }"
          >
            {{ tab.label }}
          </NuxtLink>
        </nav>

        <div v-if="pending" class="py-16 text-center text-sm text-gray-400">正在加载记录...</div>
        <div v-else-if="!records.length" class="py-16 text-center text-sm text-gray-400">暂无记录</div>
        <div v-else class="interaction-list">
          <NuxtLink v-for="item in records" :key="item.id" :to="'/article/' + item.articleId" class="interaction-record">
            <img v-if="item.articleCover" :src="item.articleCover" :alt="String(item.articleTitle || '') + '封面'" width="112" height="72" loading="lazy">
            <div class="min-w-0 flex-1">
              <h2 class="truncate text-base font-semibold text-gray-900 dark:text-white">{{ item.articleTitle }}</h2>
              <p v-if="item.content" class="mt-1 line-clamp-2 text-sm leading-6 text-gray-500 dark:text-gray-400">{{ item.content }}</p>
              <time class="mt-2 block text-xs text-gray-400" :datetime="String(item.createTime || '')">{{ formatTime(item.createTime) }}</time>
            </div>
          </NuxtLink>
        </div>

        <PagePagination
          path="/user/interaction"
          :current="current"
          :pages="pages"
          :query="{ tab: activeTab === 'comment' ? undefined : activeTab }"
        />
      </template>
    </main>
    <Footer />
  </div>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import PagePagination from '~/components/PagePagination.vue'
import { getMyCommentPageList, getMyFavoritePageList, getMyLikePageList } from '~/composables/useFrontendInteraction'
import { getToken } from '~/composables/useCookie'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { usePageSeo } from '~/composables/usePageSeo'

definePageMeta({
  middleware: 'auth'
})

const userStore = useFrontendUserStore()
if (getToken()) await userStore.fetchUserInfo()

const route = useRoute()
const tabs = [
  { label: '我的评论', value: 'comment' },
  { label: '我的点赞', value: 'like' },
  { label: '我的收藏', value: 'favorite' }
] as const
const activeTab = computed(() => tabs.some(tab => tab.value === route.query.tab) ? String(route.query.tab) as typeof tabs[number]['value'] : 'comment')
const page = computed(() => Math.max(1, Number(route.query.page) || 1))
type InteractionPage = { records: any[]; current: number; pages: number }
const emptyPage = (): InteractionPage => ({ records: [], current: 1, pages: 1 })

const { data: pageData, pending, refresh } = await useAsyncData<InteractionPage>('my-interaction-page', async () => {
  if (!userStore.isLoggedIn) return emptyPage()
  const api = {
    comment: getMyCommentPageList,
    like: getMyLikePageList,
    favorite: getMyFavoritePageList
  }[activeTab.value]
  try {
    const res: any = await api({ current: page.value, size: 10 })
    return res?.success
      ? { records: res.data || [], current: Number(res.current || page.value), pages: Number(res.pages || 1) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage,
  watch: [activeTab, page]
})

const records = computed(() => pageData.value?.records || [])
const current = computed(() => pageData.value?.current || page.value)
const pages = computed(() => pageData.value?.pages || 1)

const openLogin = () => {
  if (import.meta.client) window.dispatchEvent(new CustomEvent('open-login-dialog'))
}

const formatTime = (value: string) => value ? String(value).replace('T', ' ').slice(0, 16) : ''

watch(() => userStore.isLoggedIn, () => refresh())

usePageSeo({
  title: '我的互动',
  description: '查看你的评论、点赞和收藏记录。',
  canonicalPath: computed(() => route.fullPath),
  noindex: true
})
</script>

<style scoped>
.interaction-tab {
  position: relative;
  padding: 0 0 12px;
  color: #6b7280;
  font-size: 13px;
}

.interaction-tab.active {
  color: #059669;
}

.interaction-tab.active::after {
  position: absolute;
  right: 0;
  bottom: -1px;
  left: 0;
  height: 2px;
  background: #10b981;
  content: '';
}

.interaction-record {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.dark .interaction-record {
  border-color: #222;
}

.interaction-record img {
  width: 112px;
  height: 72px;
  flex: 0 0 auto;
  border-radius: 6px;
  object-fit: cover;
}

.primary-button {
  height: 36px;
  padding: 0 16px;
  color: #fff;
  background: #10b981;
  border: 0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
}

@media (max-width: 640px) {
  .interaction-record img {
    width: 84px;
    height: 60px;
  }
}
</style>
