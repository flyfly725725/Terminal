<template>
  <div>
    <Header></Header>
    <main class="max-w-screen-xl mx-auto px-4 py-6">
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="flex-1 min-w-0">
          <div class="space-y-6">
            <div v-for="(archive, index) in archives" :key="index"
                 class="bg-white dark:bg-gray-800 rounded-lg p-5">
              <h3 class="text-base font-medium text-gray-900 dark:text-white mb-4">{{ archive.month }}</h3>
              <div class="space-y-3">
                <div v-for="(article, index2) in archive.articles" :key="index2"
                     @click="goArticleDetail(article.id)"
                     class="flex gap-3 items-center p-3 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer">
                  <img v-if="article.cover" :src="article.cover" class="w-16 h-12 rounded object-cover" />
                  <div class="flex-1 min-w-0">
                    <h4 class="text-sm font-medium text-gray-900 dark:text-white line-clamp-1">{{ article.title }}</h4>
                    <p class="text-xs text-gray-400 mt-1">{{ article.createDate }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div v-if="loading" class="flex justify-center py-8">
            <div class="w-6 h-6 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
        </div>
        <aside class="w-full lg:w-64 shrink-0 space-y-4">
          <UserInfoCard></UserInfoCard>
          <CategoryListCard></CategoryListCard>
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
import CategoryListCard from '~/components/CategoryListCard.vue'
import TagListCard from '~/components/TagListCard.vue'
import { getArchiveList } from '~/composables/useSearch'

useSeoMeta({
  title: '归档 - Terminal 博客'
})

const router = useRouter()
const archives = ref<any[]>([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getArchiveList({ current: 1, size: 100 }).then((res: any) => {
    if (res.success && res.data) {
      archives.value = res.data
    }
  }).finally(() => {
    loading.value = false
  })
})

const goArticleDetail = (id: number) => {
  router.push('/article/' + id)
}
</script>
