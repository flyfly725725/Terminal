<template>
  <div class="p-4">
    <h1 class="text-2xl font-bold mb-4 text-gray-900 dark:text-white">仪表盘</h1>
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-gray-500 text-sm">文章总数</h3>
        <p class="text-3xl font-bold text-gray-900 dark:text-white">{{ statistics.articleTotalCount || 0 }}</p>
      </div>
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-gray-500 text-sm">分类总数</h3>
        <p class="text-3xl font-bold text-gray-900 dark:text-white">{{ statistics.categoryTotalCount || 0 }}</p>
      </div>
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-gray-500 text-sm">标签总数</h3>
        <p class="text-3xl font-bold text-gray-900 dark:text-white">{{ statistics.tagTotalCount || 0 }}</p>
      </div>
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-gray-500 text-sm">总访问量</h3>
        <p class="text-3xl font-bold text-gray-900 dark:text-white">{{ statistics.pvTotalCount || 0 }}</p>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-4">
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-lg font-bold mb-4 text-gray-900 dark:text-white">文章发布日历</h3>
        <ArticlePublishCalendar></ArticlePublishCalendar>
      </div>
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-lg font-bold mb-4 text-gray-900 dark:text-white">文章阅读量趋势</h3>
        <ArticlePVLineChat></ArticlePVLineChat>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mt-4">
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-lg font-bold mb-4 text-gray-900 dark:text-white">分类分布</h3>
        <CategoryDistributionPieChart></CategoryDistributionPieChart>
      </div>
      <div class="bg-white p-6 rounded-lg dark:bg-gray-800">
        <h3 class="text-lg font-bold mb-4 text-gray-900 dark:text-white">标签分布</h3>
        <TagDistributionBarChart></TagDistributionBarChart>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import ArticlePublishCalendar from '~/components/charts/ArticlePublishCalendar.vue'
import ArticlePVLineChat from '~/components/charts/ArticlePVLineChat.vue'
import CategoryDistributionPieChart from '~/components/charts/CategoryDistributionPieChart.vue'
import TagDistributionBarChart from '~/components/charts/TagDistributionBarChart.vue'
import { getBaseStatisticsInfo } from '~/composables/useAdminDashboard'

definePageMeta({
  layout: 'admin',
  middleware: 'auth',
  pageTransition: false
})

useSeoMeta({ title: '仪表盘' })

const statistics = ref<any>({
  articleTotalCount: 0,
  categoryTotalCount: 0,
  tagTotalCount: 0,
  pvTotalCount: 0
})

onMounted(() => {
  getBaseStatisticsInfo().then((res: any) => {
    if (res.success) {
      statistics.value = res.data
    }
  })
})
</script>
