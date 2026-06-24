<template>
  <div v-if="categories && categories.length > 0" class="card p-5">
    <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">分类</h3>
    <div class="space-y-1">
      <a @click="goCategoryArticleListPage(category.id, category.name)" v-for="(category, index) in categories" :key="index" class="cat-item">
        <span class="cat-name">{{ category.name }}</span>
        <span class="cat-count">{{ category.count }}</span>
      </a>
    </div>
  </div>
</template>

<script setup>
import { getCategoryList } from '@/api/frontend/category'
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const goCategoryArticleListPage = (id, name) => {
  router.push({ path: '/category/article/list', query: { id, name } })
}

const categories = ref([])
getCategoryList().then((res) => {
  if (res.success) {
    categories.value = res.data
  }
})
</script>
