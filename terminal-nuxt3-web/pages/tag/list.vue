<template>
  <div>
    <Header></Header>
    <main class="max-w-screen-xl mx-auto px-4 py-6">
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="flex-1 min-w-0">
          <div class="flex flex-wrap gap-3">
            <div v-for="tag in tagList" :key="tag.id"
                 @click="goTagArticleList(tag.id, tag.name)"
                 class="px-4 py-2 bg-white dark:bg-gray-800 rounded-lg cursor-pointer hover:shadow-md transition-shadow">
              <span class="text-sm font-medium text-gray-700 dark:text-gray-200">{{ tag.name }}</span>
              <span class="ml-2 text-xs text-gray-400">({{ tag.articleCount }})</span>
            </div>
          </div>
          <div v-if="loading" class="flex justify-center py-8">
            <div class="w-6 h-6 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
        </div>
        <aside class="w-full lg:w-64 shrink-0 space-y-4">
          <UserInfoCard></UserInfoCard>
          <CategoryListCard></CategoryListCard>
        </aside>
      </div>
    </main>
    <Footer></Footer>
  </div>
</template>

<script setup lang="ts">
import Header from '~/components/Header.vue'
import Footer from '~/components/Footer.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import { getTagList } from '~/composables/useTag'

useSeoMeta({
  title: '标签列表 - Terminal 博客'
})

const router = useRouter()
const tagList = ref<any[]>([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getTagList().then((res: any) => {
    if (res.success && res.data) {
      tagList.value = res.data
    }
  }).finally(() => {
    loading.value = false
  })
})

const goTagArticleList = (id: number, name: string) => {
  router.push({ path: '/tag/article/list', query: { id: String(id), name } })
}
</script>
