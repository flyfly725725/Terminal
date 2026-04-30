<template>
  <div>
    <Header></Header>
    <main class="max-w-screen-xl mx-auto px-4 py-6">
      <div class="mb-6">
        <h1 class="text-xl font-medium text-gray-900 dark:text-white">分类：{{ route.query.name }}</h1>
      </div>
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="flex-1 min-w-0">
          <div class="space-y-4">
            <div v-for="(article, index) in articles" :key="index"
                 @click="goArticleDetail(article.id)"
                 class="group flex gap-4 p-4 bg-white dark:bg-gray-800 rounded-lg cursor-pointer hover:shadow-md transition-shadow">
              <div class="flex-1 min-w-0">
                <h3 class="text-base font-medium text-gray-900 dark:text-white group-hover:text-blue-600 line-clamp-1">
                  {{ article.title }}
                </h3>
                <p class="mt-1 text-sm text-gray-500 dark:text-gray-400 line-clamp-1">{{ article.summary }}</p>
                <div class="flex items-center gap-3 text-xs text-gray-400 mt-2">
                  <span class="flex items-center gap-1">
                    <el-icon><Folder /></el-icon>
                    {{ article.categoryName || '未分类' }}
                  </span>
                  <span class="flex items-center gap-1">
                    <el-icon><Clock /></el-icon>
                    {{ article.createTime }}
                  </span>
                </div>
              </div>
              <img v-if="article.cover" :src="article.cover" class="w-24 h-20 rounded object-cover shrink-0" />
            </div>
          </div>
          <div v-if="loading" class="flex justify-center py-8">
            <div class="w-6 h-6 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
        </div>
        <aside class="w-full lg:w-64 shrink-0 space-y-4">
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
import { Folder, Clock } from '@element-plus/icons-vue'
import { getCategoryArticlePageList } from '~/composables/useCategory'

useSeoMeta({
  title: '分类文章列表 - Terminal 博客'
})

const route = useRoute()
const router = useRouter()
const articles = ref<any[]>([])
const loading = ref(false)

const loadArticles = () => {
  const id = Number(route.query.id)
  if (id) {
    loading.value = true
    getCategoryArticlePageList({ current: 1, size: 100, categoryId: id }).then((res: any) => {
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
