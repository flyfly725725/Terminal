<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div v-for="tag in tagList" :key="tag.id"
               class="inline-block mr-3 mb-3 px-4 py-2 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 hover:border-blue-500 cursor-pointer"
               @click="goTagArticleList(tag.id, tag.name)">
            <span class="text-lg font-medium text-gray-900 dark:text-white">{{ tag.name }}</span>
            <span class="ml-2 text-sm text-gray-500 dark:text-gray-400">({{ tag.articleCount }})</span>
          </div>
          <div v-if="loading" class="flex justify-center items-center py-8">
            <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
        </div>
        <aside class="col-span-4 md:col-span-1">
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
  title: '标签列表 - Terminal 博客',
  description: '博客标签列表'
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
