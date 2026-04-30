<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div v-for="category in categoryList" :key="category.id"
               class="mb-4 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-xl font-bold text-gray-900 dark:text-white">{{ category.name }}</h3>
              <span class="text-sm text-gray-500 dark:text-gray-400">共 {{ category.articleCount }} 篇文章</span>
            </div>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div v-for="article in category.articleDTOList" :key="article.id"
                   @click="goArticleDetail(article.id)"
                   class="cursor-pointer p-3 border border-gray-200 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 dark:border-gray-700">
                <h4 class="text-lg font-medium text-gray-900 dark:text-white mb-2 hover:text-blue-600 dark:hover:text-blue-400">
                  {{ article.title }}
                </h4>
                <p class="text-sm text-gray-500 dark:text-gray-400 line-clamp-2">{{ article.summary }}</p>
              </div>
            </div>
          </div>
          <div v-if="loading" class="flex justify-center items-center py-8">
            <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
        </div>
        <aside class="col-span-4 md:col-span-1">
          <UserInfoCard></UserInfoCard>
          <TagListCard></TagListCard>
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
import TagListCard from '~/components/TagListCard.vue'
import { getCategoryList } from '~/composables/useCategory'

useSeoMeta({
  title: '分类列表 - Terminal 博客',
  description: '博客分类列表'
})

const router = useRouter()
const categoryList = ref<any[]>([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getCategoryList().then((res: any) => {
    if (res.success && res.data) {
      categoryList.value = res.data
    }
  }).finally(() => {
    loading.value = false
  })
})

const goArticleDetail = (id: number) => {
  router.push('/article/' + id)
}
</script>
