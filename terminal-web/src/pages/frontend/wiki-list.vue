<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：知识库列表 -->
      <div class="lg:col-span-2">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div v-for="(wiki, index) in wikis" :key="index" class="fade-in">
            <div @click="goWikiArticleDetailPage(wiki.id, wiki.firstArticleId)" class="wiki-card cursor-pointer">
              <img :src="wiki.cover || defaultImage" class="wiki-card-cover" alt="">
              <div class="p-4">
                <div class="wiki-card-name">{{ wiki.title }}</div>
                <div v-if="wiki.summary" class="wiki-card-desc mt-1">{{ wiki.summary }}</div>
                <div class="flex items-center justify-between mt-3 pt-3 border-t border-gray-100 dark:border-gray-800 text-xs text-gray-400">
                  <span>{{ wiki.articleCount || 0 }} 篇文章</span>
                  <span>{{ wiki.updateTime }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="wikis.length === 0" class="flex flex-col items-center justify-center py-20">
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/></svg>
          <p class="text-gray-400">暂无知识库</p>
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
        <UserInfoCard></UserInfoCard>
      </aside>
    </div>
  </main>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import defaultImage from '@/assets/no-image.png'
import { getWikiList } from '@/api/frontend/wiki'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const wikis = ref([])
getWikiList().then(res => {
  if (res.success) {
    wikis.value = res.data
  }
})

const goWikiArticleDetailPage = (wikiId, articleId) => {
  router.push({ path: '/wiki/' + wikiId, query: { articleId } })
}
</script>
