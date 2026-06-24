<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：分类列表 -->
      <div class="lg:col-span-2">
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div v-for="(category, index) in categories" :key="index" class="fade-in">
            <div @click="goCategoryArticleListPage(category.id, category.name)" class="cat-card cursor-pointer">
              <div class="cat-card-icon">{{ category.icon || '📁' }}</div>
              <div class="cat-card-name">{{ category.name }}</div>
              <div v-if="category.description" class="cat-card-desc">{{ category.description }}</div>
              <span class="cat-count">{{ category.count }} 篇</span>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="categories.length === 0" class="flex flex-col items-center justify-center py-20">
          <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z"/></svg>
          <p class="text-gray-400">暂无分类</p>
        </div>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
        <UserInfoCard></UserInfoCard>
        <TagListCard></TagListCard>
      </aside>
    </div>
  </main>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import { getCategoryList } from '@/api/frontend/category'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const categories = ref([])
getCategoryList().then((res) => {
  if (res.success) {
    categories.value = res.data
  }
})

const goCategoryArticleListPage = (id, name) => {
  router.push({ path: '/category/article/list', query: { id, name } })
}
</script>
