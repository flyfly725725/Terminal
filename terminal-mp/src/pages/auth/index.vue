<template>
  <AuthPanel
    :initial-mode="initialMode"
    :origin="authOrigin"
    :back-url="returnTab"
  />
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import AuthPanel from '@/components/auth-panel.vue'

const initialMode = ref('login')
const authOrigin = ref('about')
const returnTab = ref('/pages/index/index')

onLoad((options = {}) => {
  if (options.mode === 'register') initialMode.value = 'register'
  if (['my', 'about', 'article'].includes(options.from)) authOrigin.value = options.from
  if (options.back) {
    const candidate = decodeURIComponent(options.back)
    const validTabs = [
      '/pages/index/index',
      '/pages/category/list',
      '/pages/tag/list',
      '/pages/about/index'
    ]
    if (validTabs.includes(candidate)) returnTab.value = candidate
  }
})
</script>
