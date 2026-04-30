<template>
  <div>
    <Header></Header>
    <main class="max-w-screen-xl mx-auto px-4 py-6">
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="flex-1 min-w-0">
          <div v-if="loading" class="flex justify-center py-8">
            <div class="w-6 h-6 border-2 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
          </div>
          <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div v-for="wiki in wikiList" :key="wiki.id"
                 @click="goWikiDetail(wiki.id)"
                 class="bg-white dark:bg-gray-800 rounded-lg p-4 cursor-pointer hover:shadow-md transition-shadow">
              <h3 class="text-base font-medium text-gray-900 dark:text-white mb-2 line-clamp-1">{{ wiki.title }}</h3>
              <p class="text-xs text-gray-400 line-clamp-2">{{ wiki.description }}</p>
              <div class="flex items-center gap-3 text-xs text-gray-400 mt-2">
                <span>{{ wiki.createTime }}</span>
                <span v-if="wiki.categoryName">{{ wiki.categoryName }}</span>
              </div>
            </div>
          </div>
        </div>
        <aside class="w-full lg:w-64 shrink-0 space-y-4">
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
  title: '知识库 - Terminal 博客'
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
