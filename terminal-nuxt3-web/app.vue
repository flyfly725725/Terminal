<template>
  <el-config-provider :locale="locale">
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </el-config-provider>
</template>

<script setup lang="ts">
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { getBlogSettingsDetail } from '~/composables/useBlogSettings'
import { hidePageLoading, showPageLoading } from '~/composables/useUtil'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const locale = zhCn
const blogSettingsStore = useBlogSettingsStore()
const frontendUserStore = useFrontendUserStore()

if (import.meta.client) {
  const nuxtApp = useNuxtApp()
  nuxtApp.hook('page:start', () => showPageLoading())
  nuxtApp.hook('page:finish', () => hidePageLoading())
  nuxtApp.hook('app:error', () => hidePageLoading())
}

const { data: settings } = await useAsyncData('blog-settings', async () => {
  try {
    const res: any = await getBlogSettingsDetail()
    return res?.success ? res.data : {}
  } catch {
    return {}
  }
}, {
  default: () => ({})
})

if (settings.value) {
  blogSettingsStore.setBlogSettings(settings.value)
}

watch(settings, (value) => {
  if (value) blogSettingsStore.setBlogSettings(value)
})

onMounted(() => {
  frontendUserStore.restoreSession()
})
</script>
