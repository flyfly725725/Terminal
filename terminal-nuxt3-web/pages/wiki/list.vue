<template>
  <div>
    <Header></Header>
    <main class="container max-w-screen-xl mx-auto p-4">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div v-if="loading" class="flex justify-center items-center py-8">
            <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
          <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div v-for="wiki in wikiList" :key="wiki.id"
                 @click="goWikiDetail(wiki.id)"
                 class="cursor-pointer bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5 hover:border-blue-500 transition-colors">
              <h3 class="text-xl font-bold text-gray-900 dark:text-white mb-2">{{ wiki.title }}</h3>
              <p class="text-gray-500 dark:text-gray-400 text-sm line-clamp-3">{{ wiki.description }}</p>
              <div class="flex items-center gap-4 mt-3 text-sm text-gray-400">
                <span>{{ wiki.createTime }}</span>
                <span v-if="wiki.categoryName">分类：{{ wiki.categoryName }}</span>
              </div>
            </div>
          </div>
        </div>
        <aside class="col-span-4 md:col-span-1">
          <UserInfoCard></UserInfoCard>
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
import { getWikiList } from '~/composables/useWiki'

useSeoMeta({
  title: '知识库 - Terminal 博客',
  description: '知识库列表'
})

const router = useRouter()
const wikiList = ref<any[]>([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getWikiList().then((res: any) => {
    if (res.success && res.data) {
      wikiList.value = res.data.filter((item: any) => item && item.id)
    }
  }).finally(() => {
    loading.value = false
  })
})

const goWikiDetail = (id: number) => {
  router.push('/wiki/' + id)
}
</script>
