<template>
  <div class="card p-5">
    <!-- 已登录：显示用户信息 -->
    <div v-if="isCreatorLogined" class="flex items-center gap-3 mb-4">
      <img :src="creatorStore.creatorInfo.avatar" class="w-12 h-12 rounded-full" alt="用户头像">
      <div class="space-y-1">
        <div class="font-semibold text-gray-900 dark:text-white">{{ creatorStore.creatorInfo.nickName }}</div>
        <div class="text-xs text-gray-400">{{ creatorStore.creatorInfo.remark }}</div>
      </div>
    </div>
    <!-- 未登录：显示博主信息 -->
    <div v-else class="flex items-center gap-3 mb-4">
      <img :src="blogSettingsStore.blogSettings.avatar" class="w-12 h-12 rounded-full" alt="博主头像">
      <div class="space-y-1">
        <div class="font-semibold text-gray-900 dark:text-white">{{ blogSettingsStore.blogSettings.author }}</div>
        <div class="text-xs text-gray-400">{{ blogSettingsStore.blogSettings.introduction }}</div>
      </div>
    </div>

    <!-- 本站数据 -->
    <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3 pt-4 border-t border-gray-100 dark:border-gray-800">本站数据</h3>
    <div class="grid grid-cols-3 gap-3">
      <div @click="router.push('/archive/list')" class="text-center cursor-pointer hover:text-accent transition-colors">
        <div class="font-bold text-accent text-lg">{{ statisticsInfo.articleTotalCount || 0 }}</div>
        <div class="text-xs text-gray-400 mt-0.5">文章</div>
      </div>
      <div @click="router.push('/category/list')" class="text-center cursor-pointer hover:text-accent transition-colors">
        <div class="font-bold text-accent text-lg">{{ statisticsInfo.categoryTotalCount || 0 }}</div>
        <div class="text-xs text-gray-400 mt-0.5">分类</div>
      </div>
      <div @click="router.push('/tag/list')" class="text-center cursor-pointer hover:text-accent transition-colors">
        <div class="font-bold text-accent text-lg">{{ statisticsInfo.tagTotalCount || 0 }}</div>
        <div class="text-xs text-gray-400 mt-0.5">标签</div>
      </div>
    </div>

    <!-- 社交平台链接 -->
    <div v-if="hasSocialLinks" class="flex justify-center gap-3 mt-4 pt-4 border-t border-gray-100 dark:border-gray-800">
      <!-- GitHub -->
      <a v-if="blogSettingsStore.blogSettings.githubHomepage" @click="jump(blogSettingsStore.blogSettings.githubHomepage)" class="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-800 flex items-center justify-center text-gray-500 hover:text-accent hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors cursor-pointer" title="GitHub">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
      </a>
      <!-- Gitee -->
      <a v-if="blogSettingsStore.blogSettings.giteeHomepage" @click="jump(blogSettingsStore.blogSettings.giteeHomepage)" class="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-800 flex items-center justify-center text-gray-500 hover:text-accent hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors cursor-pointer" title="Gitee">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M11.984 0A12 12 0 0 0 0 12a12 12 0 0 0 12 12 12 12 0 0 0 12-12A12 12 0 0 0 12 0a12 12 0 0 0-.016 0zm6.09 5.333c.328 0 .593.128.793.376.21.249.317.569.317.955 0 .386-.107.708-.317.955-.2.248-.465.376-.793.376s-.593-.128-.793-.376c-.21-.247-.317-.569-.317-.955 0-.386.107-.708.317-.955.2-.248.465-.376.793-.376zM7.333 7.333h9.334v2H7.333zm0 4h9.334v2H7.333zm0 4h9.334v2H7.333z"/></svg>
      </a>
      <!-- 知乎 -->
      <a v-if="blogSettingsStore.blogSettings.zhihuHomepage" @click="jump(blogSettingsStore.blogSettings.zhihuHomepage)" class="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-800 flex items-center justify-center text-gray-500 hover:text-accent hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors cursor-pointer" title="知乎">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M5.721 0C2.251 0 0 2.25 0 5.719V18.28C0 21.751 2.252 24 5.721 24h12.56C21.751 24 24 21.75 24 18.281V5.72C24 2.249 21.75 0 18.281 0zm1.964 4.078h5.36c.076-.328.15-.66.224-.991h-5.27c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h5.809c.076-.328.15-.66.224-.992H7.237c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.258c.076-.328.15-.66.224-.992H7.013c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.707c.076-.328.15-.66.224-.992H6.789c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.156c.076-.328.15-.66.224-.992H6.565c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.605c.076-.328.15-.66.224-.992H6.341c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.054c.076-.328.15-.66.224-.992H6.117c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.503c.076-.328.15-.66.224-.992H5.893c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.952c.076-.328.15-.66.224-.992H5.669c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h9.401c.076-.328.15-.66.224-.992H5.445c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h9.85c.076-.328.15-.66.224-.992H5.221c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.299c.076-.328.15-.66.224-.992H4.997c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.748c.076-.328.15-.66.224-.992H4.773c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h11.197c.076-.328.15-.66.224-.992H4.549c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h11.646c.076-.328.15-.66.224-.992H4.325c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h12.095c.076-.328.15-.66.224-.992H4.101c-.266 0-.398.156-.398.398 0 .076.012.15.037.224z"/></svg>
      </a>
      <!-- CSDN -->
      <a v-if="blogSettingsStore.blogSettings.csdnHomepage" @click="jump(blogSettingsStore.blogSettings.csdnHomepage)" class="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-800 flex items-center justify-center text-gray-500 hover:text-accent hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors cursor-pointer" title="CSDN">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm0 2c5.523 0 10 4.477 10 10s-4.477 10-10 10S2 17.523 2 12 6.477 2 12 2zm0 4c-3.314 0-6 2.686-6 6s2.686 6 6 6 6-2.686 6-6-2.686-6-6-6zm0 2c2.21 0 4 1.79 4 4s-1.79 4-4 4-4-1.79-4-4 1.79-4 4-4z"/></svg>
      </a>
    </div>
  </div>
</template>

<script setup>
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useCreatorStore } from '@/stores/creator'
import { computed, ref } from 'vue'
import { getStatisticsInfo } from '@/api/frontend/statistics'
import { useRouter } from 'vue-router'

const router = useRouter()
const blogSettingsStore = useBlogSettingsStore()
const creatorStore = useCreatorStore()

// 创作者登录状态
const isCreatorLogined = computed(() => creatorStore.isLogined)

// 统计信息
const statisticsInfo = ref({})
getStatisticsInfo().then(res => {
  if (res.success) {
    statisticsInfo.value = res.data
  }
})

// 是否有社交链接
const hasSocialLinks = computed(() => {
  const s = blogSettingsStore.blogSettings
  return s.githubHomepage || s.giteeHomepage || s.zhihuHomepage || s.csdnHomepage
})

const jump = (url) => {
  window.open(url, '_blank')
}
</script>
