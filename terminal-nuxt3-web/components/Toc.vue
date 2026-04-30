<template>
  <div class="sticky top-4 w-full max-h-[calc(100vh-8rem)] overflow-y-auto py-4 px-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
    <h3 class="text-sm font-bold text-gray-900 dark:text-white mb-3">目录</h3>
    <div class="space-y-1.5">
      <div v-for="heading in headings" :key="heading.id"
           :class="['cursor-pointer text-xs py-1 hover:text-blue-600 dark:hover:text-blue-400 truncate', heading.level === 2 ? 'pl-0' : 'pl-3']"
           @click="scrollToHeading(heading.id)">
        {{ heading.text }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const headings = ref<any[]>([])

onMounted(() => {
  setTimeout(() => {
    const content = document.querySelector('.article-content')
    if (content) {
      const elements = content.querySelectorAll('h2, h3')
      const headingData: any[] = []
      elements.forEach((h, i) => {
        const id = h.id || `heading-${i}`
        if (!h.id) h.id = id
        headingData.push({
          id,
          text: h.textContent?.replace(/[^\u4e00-\u9fa5a-zA-Z0-9]/g, '').slice(0, 20) || '',
          level: h.tagName.toLowerCase() === 'h2' ? 2 : 3
        })
      })
      headings.value = headingData
    }
  }, 500)
})

const scrollToHeading = (id: string) => {
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}
</script>
