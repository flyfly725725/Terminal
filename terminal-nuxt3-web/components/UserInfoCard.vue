<template>
  <div class="w-full py-5 px-2 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
    <div class="flex flex-col items-center">
      <img class="w-14 h-14 mb-3 rounded-full shadow" :src="blogSettingsStore.blogSettings.avatar"/>
      <h5 class="mb-2 text-xl font-medium text-gray-900 dark:text-white">{{ blogSettingsStore.blogSettings.author }}</h5>
      <span class="mb-5 text-sm text-gray-500 dark:text-gray-400">{{ blogSettingsStore.blogSettings.introduction }}</span>

      <div class="flex justify-center gap-5 mb-2">
        <div @click="router.push('/archive/list')" class="flex items-center flex-col gap-1 hover:text-blue-700 hover:scale-110 cursor-pointer">
          <CountTo :value="statistics.articleTotalCount || 0" customClass="text-lg font-bold"></CountTo>
          <div class="text-sm dark:text-white">文章</div>
        </div>
        <div @click="router.push('/category/list')" class="flex items-center flex-col gap-1 hover:text-blue-700 hover:scale-110 cursor-pointer">
          <CountTo :value="statistics.categoryTotalCount || 0" customClass="text-lg font-bold"></CountTo>
          <div class="text-sm dark:text-white">分类</div>
        </div>
        <div @click="router.push('/tag/list')" class="flex items-center flex-col gap-1 hover:text-blue-700 hover:scale-110 cursor-pointer">
          <CountTo :value="statistics.tagTotalCount || 0" customClass="text-lg font-bold"></CountTo>
          <div class="text-sm dark:text-white">标签</div>
        </div>
        <div class="flex items-center flex-col gap-1">
          <CountTo :value="statistics.pvTotalCount || 0" customClass="text-lg font-bold"></CountTo>
          <div class="text-sm dark:text-white">总访问量</div>
        </div>
      </div>

      <div class="flex justify-center gap-2">
        <svg v-if="blogSettingsStore.blogSettings.githubHomepage" @click="jump(blogSettingsStore.blogSettings.githubHomepage)"
             class="icon w-7 h-7 mt-5 cursor-pointer hover:scale-110" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
          <path d="M512 512m-512 0a512 512 0 1 0 1024 0 512 512 0 1 0-1024 0Z" fill="#4186F5"></path>
          <path d="M611.944 302.056c0-15.701 2.75-30.802 7.816-44.917a384.238 384.238 0 0 0-186.11 2.956c-74.501-50.063-93.407-71.902-107.975-39.618a136.243 136.243 0 0 0-3.961 102.287 149.515 149.515 0 0 0-39.949 104.806c0 148.743 92.139 181.875 179.961 191.61a83.898 83.898 0 0 0-25.192 51.863c-40.708 22.518-91.94 8.261-115.181-32.058a83.117 83.117 0 0 0-60.466-39.98s-38.871-0.361-2.879 23.408a102.97 102.97 0 0 1 43.912 56.906s23.398 75.279 133.531 51.863v65.913c0 10.443 13.548 42.63 102.328 42.63 71.275 0 94.913-30.385 94.913-42.987V690.485a90.052 90.052 0 0 0-26.996-72.03c83.996-9.381 173.328-40.204 179.6-176.098a164.706 164.706 0 0 1-21.129 1.365c-84.07 0-152.223-63.426-152.223-141.666z" fill="#FFFFFF"></path>
        </svg>
        <svg v-if="blogSettingsStore.blogSettings.giteeHomepage" @click="jump(blogSettingsStore.blogSettings.giteeHomepage)"
             class="icon w-7 h-7 mt-5 cursor-pointer hover:scale-110" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
          <path d="M512 1024C229.222 1024 0 794.778 0 512S229.222 0 512 0s512 229.222 512 512-229.222 512-512 512z" fill="#C71D23"></path>
        </svg>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { getStatisticsInfo } from '~/composables/useSearch'
import CountTo from './CountTo.vue'

const blogSettingsStore = useBlogSettingsStore()
const router = useRouter()
const statistics = ref<any>({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})

onMounted(() => {
  getStatisticsInfo().then((res: any) => {
    if (res.success) {
      statistics.value = res.data
    }
  })
})

const jump = (url: string) => {
  window.open(url, '_blank')
}
</script>
