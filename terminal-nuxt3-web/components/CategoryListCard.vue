<template>
  <div class="w-full py-5 px-2 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
    <h3 class="text-lg font-bold text-gray-900 dark:text-white mb-4 px-3">分类</h3>
    <div class="space-y-2">
      <div v-for="category in categoryList" :key="category.id"
           @click="goCategoryArticleList(category.id, category.name)"
           class="cursor-pointer flex items-center justify-between px-3 py-2 hover:bg-gray-50 dark:hover:bg-gray-700 rounded-lg">
        <span class="text-gray-700 dark:text-gray-300">{{ category.name }}</span>
        <span class="text-gray-400 text-sm">{{ category.articleCount }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getCategoryList } from '~/composables/useCategory'

const router = useRouter()
const categoryList = ref<any[]>([])

onMounted(() => {
  getCategoryList().then((res: any) => {
    if (res.success) {
      categoryList.value = res.data
    }
  })
})

const goCategoryArticleList = (id: number, name: string) => {
  router.push({ path: '/category/article/list', query: { id: String(id), name } })
}
</script>
