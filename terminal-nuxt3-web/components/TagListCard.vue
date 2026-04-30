<template>
  <div class="w-full py-5 px-2 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
    <h3 class="text-lg font-bold text-gray-900 dark:text-white mb-4 px-3">标签</h3>
    <div class="flex flex-wrap gap-2 px-3">
      <span v-for="tag in tagList" :key="tag.id"
            @click="goTagArticleList(tag.id, tag.name)"
            class="cursor-pointer bg-green-100 text-green-800 text-sm font-medium px-2.5 py-0.5 rounded hover:bg-green-200 hover:text-green-900 dark:bg-green-900 dark:text-green-300 dark:hover:bg-green-950">
        {{ tag.name }}
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getTagList } from '~/composables/useTag'

const router = useRouter()
const tagList = ref<any[]>([])

onMounted(() => {
  getTagList().then((res: any) => {
    if (res.success) {
      tagList.value = res.data
    }
  })
})

const goTagArticleList = (id: number, name: string) => {
  router.push({ path: '/tag/article/list', query: { id: String(id), name } })
}
</script>
