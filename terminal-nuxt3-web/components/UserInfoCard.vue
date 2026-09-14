<template>
  <section class="card p-5">
    <div v-if="isCreatorLogined" class="mb-4 flex items-center gap-3">
      <img
        :src="creatorStore.creatorInfo.avatar || '/favicon.svg'"
        :alt="`${creatorStore.creatorInfo.nickName || '用户'}头像`"
        class="h-12 w-12 rounded-full object-cover"
      >
      <div class="space-y-1">
        <h2 class="font-semibold text-gray-900 dark:text-white">{{ creatorStore.creatorInfo.nickName || '创作者' }}</h2>
        <p class="text-xs text-gray-400">{{ creatorStore.creatorInfo.remark }}</p>
      </div>
    </div>

    <div v-else class="mb-4 flex items-center gap-3">
      <img
        :src="settings.avatar || '/favicon.svg'"
        :alt="`${settings.author || siteName}头像`"
        class="h-12 w-12 rounded-full object-cover"
      >
      <div class="space-y-1">
        <h2 class="font-semibold text-gray-900 dark:text-white">{{ settings.author || siteName }}</h2>
        <p class="text-xs text-gray-400">{{ settings.introduction }}</p>
      </div>
    </div>

    <h3 class="mb-3 border-t border-gray-100 pt-4 text-sm font-semibold text-gray-900 dark:border-gray-800 dark:text-white">本站数据</h3>
    <div class="grid grid-cols-3 gap-3">
      <NuxtLink to="/archive/list" class="text-center transition-colors hover:text-accent">
        <strong class="block text-lg font-bold text-accent">{{ statistics.articleTotalCount || 0 }}</strong>
        <span class="mt-0.5 block text-xs text-gray-400">文章</span>
      </NuxtLink>
      <NuxtLink to="/category/list" class="text-center transition-colors hover:text-accent">
        <strong class="block text-lg font-bold text-accent">{{ statistics.categoryTotalCount || 0 }}</strong>
        <span class="mt-0.5 block text-xs text-gray-400">分类</span>
      </NuxtLink>
      <NuxtLink to="/tag/list" class="text-center transition-colors hover:text-accent">
        <strong class="block text-lg font-bold text-accent">{{ statistics.tagTotalCount || 0 }}</strong>
        <span class="mt-0.5 block text-xs text-gray-400">标签</span>
      </NuxtLink>
    </div>

    <div v-if="hasSocialLinks" class="mt-4 flex justify-center gap-3 border-t border-gray-100 pt-4 dark:border-gray-800">
      <a
        v-if="settings.githubHomepage"
        :href="settings.githubHomepage"
        target="_blank"
        rel="noopener noreferrer"
        class="flex h-8 w-8 items-center justify-center rounded-full bg-gray-100 text-gray-500 transition-colors hover:bg-gray-200 hover:text-accent dark:bg-gray-800 dark:hover:bg-gray-700"
        title="GitHub"
        aria-label="GitHub"
      >
        <svg class="h-4 w-4" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
      </a>
      <a
        v-if="settings.giteeHomepage"
        :href="settings.giteeHomepage"
        target="_blank"
        rel="noopener noreferrer"
        class="flex h-8 w-8 items-center justify-center rounded-full bg-gray-100 text-gray-500 transition-colors hover:bg-gray-200 hover:text-accent dark:bg-gray-800 dark:hover:bg-gray-700"
        title="Gitee"
        aria-label="Gitee"
      >
        <svg class="h-4 w-4" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path d="M11.984 0A12 12 0 0 0 0 12a12 12 0 0 0 12 12 12 12 0 0 0 12-12A12 12 0 0 0 12 0a12 12 0 0 0-.016 0zm6.09 5.333c.328 0 .593.128.793.376.21.249.317.569.317.955 0 .386-.107.708-.317.955-.2.248-.465.376-.793.376s-.593-.128-.793-.376c-.21-.247-.317-.569-.317-.955 0-.386.107-.708.317-.955.2-.248.465-.569.793-.955zM7.333 7.333h9.334v2H7.333zm0 4h9.334v2H7.333zm0 4h9.334v2H7.333z"/></svg>
      </a>
      <a
        v-if="settings.zhihuHomepage"
        :href="settings.zhihuHomepage"
        target="_blank"
        rel="noopener noreferrer"
        class="flex h-8 w-8 items-center justify-center rounded-full bg-gray-100 text-gray-500 transition-colors hover:bg-gray-200 hover:text-accent dark:bg-gray-800 dark:hover:bg-gray-700"
        title="知乎"
        aria-label="知乎"
      >
        <svg class="h-4 w-4" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path d="M5.721 0C2.251 0 0 2.25 0 5.719V18.28C0 21.751 2.252 24 5.721 24h12.56C21.751 24 24 21.75 24 18.281V5.72C24 2.249 21.75 0 18.281 0zm1.964 4.078h5.36c.076-.328.15-.66.224-.991h-5.27c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h5.809c.076-.328.15-.66.224-.992H7.237c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.258c.076-.328.15-.66.224-.992H7.013c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.707c.076-.328.15-.66.224-.992H6.789c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.156c.076-.328.15-.66.224-.992H6.565c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.605c.076-.328.15-.66.224-.992H6.341c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.054c.076-.328.15-.66.224-.992H6.117c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.503c.076-.328.15-.66.224-.992H5.893c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.952c.076-.328.15-.66.224-.992H5.669c-.266 0-.398-.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h9.401c.076-.328.15-.66.224-.992H5.445c-.266 0-.398-.156-.398.224zm-.224 1.328h9.85c.076-.328.15-.66.224-.992H5.221c-.266 0-.398-.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.299c.076-.328.15-.66.224-.992H4.997c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.748c.076-.328.15-.66.224-.992H4.773c-.266 0-.398-.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h11.197c.076-.328.15-.66.224-.992H4.549c-.266 0-.398.156-.398.224zm-.224 1.328h11.646c.076-.328.15-.66.224-.992H4.325c-.266 0-.398-.156-.398.224zm-.224 1.328h12.095c.076-.328.15-.66.224-.992H4.101c-.266 0-.398.156-.398.224z"/></svg>
      </a>
      <a
        v-if="settings.csdnHomepage"
        :href="settings.csdnHomepage"
        target="_blank"
        rel="noopener noreferrer"
        class="flex h-8 w-8 items-center justify-center rounded-full bg-gray-100 text-gray-500 transition-colors hover:bg-gray-200 hover:text-accent dark:bg-gray-800 dark:hover:bg-gray-700"
        title="CSDN"
        aria-label="CSDN"
      >
        <svg class="h-4 w-4" fill="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm0 2c5.523 0 10 4.477 10 10s-4.477 10-10 10S2 17.523 2 12 6.477 2 12 2zm0 4c-3.314 0-6 2.686-6 6s2.686 6 6 6 6-2.686 6-6-2.686-6-6-6zm0 2c2.21 0 4 1.79 4 4s-1.79 4-4 4-4-1.79-4-4 1.79-4 4-4z"/></svg>
      </a>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { getStatisticsInfo } from '~/composables/useSearch'
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useCreatorStore } from '~/stores/creator'

const blogSettingsStore = useBlogSettingsStore()
const creatorStore = useCreatorStore()
const settings = computed(() => blogSettingsStore.blogSettings || {})
const siteName = computed(() => settings.value.name || '终端旁的碎语')
const isCreatorLogined = computed(() => creatorStore.isLogined)

const { data: statistics } = await useAsyncData('site-statistics', async () => {
  try {
    const res: any = await getStatisticsInfo()
    return res?.success ? (res.data || {}) : {}
  } catch {
    return {}
  }
}, {
  default: () => ({})
})

const hasSocialLinks = computed(() => Boolean(
  settings.value.githubHomepage ||
  settings.value.giteeHomepage ||
  settings.value.zhihuHomepage ||
  settings.value.csdnHomepage
))
</script>
