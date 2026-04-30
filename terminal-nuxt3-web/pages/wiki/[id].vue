<template>
  <main class="container max-w-screen-xl mx-auto p-4">
    <div class="grid grid-cols-4 gap-7">
      <div class="col-span-4 md:col-span-3 mb-3">
        <div class="bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
          <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-4">{{ wiki.title }}</h1>
          <div class="flex items-center gap-4 text-sm text-gray-400 mb-6">
            <span>{{ wiki.createTime }}</span>
            <span v-if="wiki.categoryName">分类：{{ wiki.categoryName }}</span>
          </div>
          <div class="article-content" v-html="wiki.content"></div>
        </div>
      </div>
      <aside class="col-span-4 md:col-span-1">
        <WikiToc></WikiToc>
      </aside>
    </div>
  </main>
</template>

<script setup lang="ts">
definePageMeta({
  layout: 'wiki'
})

import WikiToc from '~/components/WikiToc.vue'
import { getWikiDetail } from '~/composables/useWiki'

const route = useRoute()
const wiki = ref<any>({})

const wikiId = Number(route.params.id)

getWikiDetail(wikiId).then((res: any) => {
  if (res.success) {
    wiki.value = res.data
  }
})

useSeoMeta({
  title: () => wiki.value.title,
  description: () => wiki.value.description
})
</script>

<style scoped>
:deep(.article-content) {
  line-height: 1.8;
  color: #4c4e4d;
}

:deep(.article-content h2) {
  font-size: 24px;
  font-weight: bold;
  margin-top: 30px;
  margin-bottom: 15px;
  color: #292525;
}

:deep(.article-content h3) {
  font-size: 20px;
  font-weight: 600;
  margin-top: 25px;
  margin-bottom: 10px;
  color: #292525;
}

:deep(.article-content p) {
  margin-bottom: 15px;
}

:deep(.article-content a) {
  color: #167bc2;
}

:deep(.article-content img) {
  max-width: 100%;
  border-radius: 8px;
}
</style>
