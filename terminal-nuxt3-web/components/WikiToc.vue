<template>
  <div class="w-full py-5 px-2 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 sticky top-20">
    <h3 class="text-lg font-bold text-gray-900 dark:text-white mb-4 px-3">目录</h3>
    <div class="space-y-2 px-3">
      <div v-for="(heading, index) in headings" :key="index"
           :class="['cursor-pointer py-1 text-sm hover:text-blue-600 dark:hover:text-blue-400', heading.level === 2 ? '' : 'pl-4']"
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
      const h2s = content.querySelectorAll('h2')
      const h3s = content.querySelectorAll('h3')
      headings.value = [
        ...Array.from(h2s).map((h, i) => ({ id: `wiki-h2-${i}`, text: h.textContent, level: 2 })),
        ...Array.from(h3s).map((h, i) => ({ id: `wiki-h3-${i}`, text: h.textContent, level: 3 }))
      ]
    }
  }, 500)
})

const scrollToHeading = (id: string) => {
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' })
  }
}
</script>
