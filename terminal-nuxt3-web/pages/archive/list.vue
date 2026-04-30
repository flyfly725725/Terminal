<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div v-if="loading" class="flex justify-center items-center py-8">
            <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
          <div v-else>
            <div v-for="(archive, index) in archives" :key="index"
                 class="p-5 mb-4 border border-gray-200 rounded-lg bg-white dark:bg-gray-800 dark:border-gray-700">
              <time class="text-lg font-semibold text-gray-900 dark:text-white">{{ archive.month }}</time>
              <ol class="mt-3 divide-y divider-gray-200 dark:divide-gray-700">
                <li v-for="(article, index2) in archive.articles" :key="index2">
                  <a @click="goArticleDetail(article.id)" class="items-center block p-3 sm:flex hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer">
                    <img class="w-24 h-12 mb-3 mr-3 rounded-lg sm:mb-0" :src="article.cover || defaultImage"/>
                    <div class="text-gray-900 dark:text-white">
                      <h2 class="text-base font-normal">
                        {{ article.title }}
                      </h2>
                      <span class="inline-flex items-center text-xs font-normal text-gray-500 dark:text-gray-400">
                        <svg class="inline w-2.5 h-2.5 mr-2 text-gray-400" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                          <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 1v3m5-3v3m5-3v3M1 7h18M5 11h10M2 3h16a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" />
                        </svg>
                        <span class="dark:text-gray-400">{{ article.createDate }}</span>
                      </span>
                    </div>
                  </a>
                </li>
              </ol>
            </div>
          </div>
        </div>
        <aside class="col-span-4 md:col-span-1">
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
import defaultImage from '~/assets/no-image.png'

useSeoMeta({
  title: '归档 - Terminal 博客',
  description: '文章归档'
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
