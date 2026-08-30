<template>
  <Header />
  <main class="interaction-page">
    <header><h1>我的互动</h1><p>{{ userStore.userInfo.nickname }}</p></header>
    <div v-if="!userStore.isLoggedIn" class="empty-state"><button type="button" @click="openLogin">登录后查看</button></div>
    <template v-else>
      <div class="interaction-tabs" role="tablist">
        <button v-for="tab in tabs" :key="tab.value" type="button" :class="{ active: activeTab === tab.value }" @click="switchTab(tab.value)">{{ tab.label }}</button>
      </div>
      <div v-if="loading" class="empty-state">正在加载</div>
      <div v-else-if="!records.length" class="empty-state">暂无记录</div>
      <div v-else class="interaction-list">
        <article v-for="item in records" :key="item.id" @click="router.push(`/article/${item.articleId}`)">
          <img v-if="item.articleCover" :src="item.articleCover" alt="文章封面">
          <div><h2>{{ item.articleTitle }}</h2><p v-if="item.content">{{ item.content }}</p><time>{{ formatTime(item.createTime) }}</time></div>
        </article>
      </div>
      <el-pagination v-if="total > size" v-model:current-page="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchRecords" />
    </template>
  </main>
  <Footer />
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { getMyCommentPageList, getMyFavoritePageList, getMyLikePageList } from '@/api/frontend/interaction'

const router = useRouter()
const userStore = useFrontendUserStore()
const tabs = [{ label: '我的评论', value: 'comment' }, { label: '我的点赞', value: 'like' }, { label: '我的收藏', value: 'favorite' }]
const activeTab = ref('comment')
const records = ref([])
const loading = ref(false)
const current = ref(1)
const size = ref(10)
const total = ref(0)

async function fetchRecords() {
  if (!userStore.isLoggedIn) return
  loading.value = true
  try {
    const api = { comment: getMyCommentPageList, like: getMyLikePageList, favorite: getMyFavoritePageList }[activeTab.value]
    const res = await api({ current: current.value, size: size.value })
    records.value = res.data || []
    total.value = res.total || 0
  } finally { loading.value = false }
}
function switchTab(value) { activeTab.value = value; current.value = 1; fetchRecords() }
function openLogin() { window.dispatchEvent(new CustomEvent('open-login-dialog')) }
function formatTime(value) { return value ? String(value).replace('T', ' ').slice(0, 16) : '' }
onMounted(async () => { if (!userStore.isLoggedIn) await userStore.fetchUserInfo({ skipAuthRedirect: true }); fetchRecords() })
</script>

<style scoped>
.interaction-page { width: min(860px, calc(100% - 32px)); min-height: calc(100vh - 150px); margin: 0 auto; padding: 42px 0 80px; }
.interaction-page header { margin-bottom: 26px; }
.interaction-page h1 { margin: 0; color: #111827; font-size: 28px; }
.interaction-page header p { margin: 5px 0 0; color: #9ca3af; font-size: 13px; }
:global(.dark) .interaction-page h1 { color: #f3f4f6; }
.interaction-tabs { display: flex; gap: 4px; margin-bottom: 24px; padding-bottom: 10px; border-bottom: 1px solid #e5e7eb; }
.interaction-tabs button { height: 36px; padding: 0 14px; color: #6b7280; background: transparent; border: 0; border-radius: 6px; cursor: pointer; }
.interaction-tabs button.active { color: #047857; background: #ecfdf5; }
.interaction-list article { display: flex; gap: 16px; padding: 20px 0; border-bottom: 1px solid #e5e7eb; cursor: pointer; }
.interaction-list img { width: 112px; height: 72px; border-radius: 6px; object-fit: cover; }
.interaction-list h2 { margin: 0 0 6px; color: #111827; font-size: 16px; }
.interaction-list p { display: -webkit-box; margin: 0 0 8px; overflow: hidden; color: #6b7280; font-size: 13px; -webkit-box-orient: vertical; -webkit-line-clamp: 2; }
.interaction-list time { color: #9ca3af; font-size: 12px; }
:global(.dark) .interaction-list h2 { color: #f3f4f6; }
:global(.dark) .interaction-list article, :global(.dark) .interaction-tabs { border-color: #374151; }
.empty-state { padding: 80px 0; color: #9ca3af; text-align: center; }
.empty-state button { height: 36px; padding: 0 16px; color: white; background: #10b981; border: 0; border-radius: 6px; cursor: pointer; }
@media (max-width: 600px) { .interaction-list img { width: 84px; height: 60px; } .interaction-page h1 { font-size: 24px; } }
</style>
