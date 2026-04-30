<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="mb-4">
        <h1 class="text-3xl font-bold text-gray-900 dark:text-white">标签：{{ route.query.name }}</h1>
      </div>
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div v-for="(article, index) in articles" :key="index"
               class="mb-4 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
            <div class="flex gap-4">
              <img v-if="article.cover" :src="article.cover" class="w-32 h-24 object-cover rounded-lg">
              <div class="flex-1">
                <h3 @click="goArticleDetail(article.id)" class="text-xl font-bold text-gray-900 dark:text-white cursor-pointer hover:text-blue-600 mb-2">
                  {{ article.title }}
                </h3>
                <p class="text-gray-500 dark:text-gray-400 text-sm line-clamp-2">{{ article.summary }}</p>
                <div class="flex items-center gap-4 mt-2 text-sm text-gray-400">
                  <span>{{ article.createTime }}</span>
                </div>
              </div>
            </div>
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
import { getTagArticlePageList } from '~/composables/useTag'

useSeoMeta({
  title: '标签文章列表 - Terminal 博客',
  description: '标签下的文章列表'
})

const route = useRoute()
const router = useRouter()
const articles = ref<any[]>([])
const loading = ref(false)

const loadArticles = () => {
  const id = Number(route.query.id)
  if (id) {
    loading.value = true
    getTagArticlePageList({ current: 1, size: 100, tagId: id }).then((res: any) => {
      if (res.success && res.data) {
        articles.value = res.data
      }
    }).finally(() => {
      loading.value = false
    })
  }
}

onMounted(loadArticles)
watch(() => route.query.id, loadArticles)

const goArticleDetail = (id: number) => {
  router.push('/article/' + id)
}
</script>
