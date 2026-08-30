<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：标签列表 -->
      <div class="lg:col-span-2">
        <div class="flex flex-wrap gap-3">
          <div v-for="(tag, index) in tags" :key="tag.id" class="fade-in" :style="{ animationDelay: `${index * 0.03}s` }">
            <div @click="goTagArticleListPage(tag.id, tag.name)" class="tag-pill flex items-center gap-2">
              <span>{{ tag.name }}</span>
              <span class="text-xs opacity-60">{{ tag.count }}</span>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="tags.length === 0" class="flex flex-col items-center justify-center py-20">
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"/></svg>
          <p class="text-gray-400">暂无标签</p>
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
        <UserInfoCard></UserInfoCard>
        <CategoryListCard></CategoryListCard>
      </aside>
    </div>
  </main>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import { getTagList } from '@/api/frontend/tag'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const tags = ref([])
getTagList().then((res) => {
  if (res.success) {
    tags.value = res.data
  }
})

const goTagArticleListPage = (id, name) => {
  router.push({ path: '/tag/article/list', query: { id, name } })
}
</script>
