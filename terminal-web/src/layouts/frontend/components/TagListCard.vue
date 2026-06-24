<template>
  <div v-if="tags && tags.length > 0" class="card p-5">
    <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">标签</h3>
    <div class="flex flex-wrap gap-2">
      <span v-for="(tag, index) in tags" :key="index" @click="goTagArticleListPage(tag.id, tag.name)" class="tag-pill">
        {{ tag.name }}
      </span>
    </div>
  </div>
</template>

<script setup>
import { getTagList } from '@/api/frontend/tag'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const tags = ref([])
getTagList().then((res) => {
  if (res.success) {
    tags.value = res.data
  }
})

const goTagArticleListPage = (id, name) => {
  router.push({ path: '/tag/article/list', query: { id, name } })
}
</script>
