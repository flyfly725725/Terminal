<template>
  <el-config-provider :locale="locale">
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </el-config-provider>
</template>

<script setup lang="ts">
import { useBlogSettingsStore } from '~/stores/blogsettings'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const locale = zhCn
const blogSettingsStore = useBlogSettingsStore()

onMounted(() => {
  blogSettingsStore.getBlogSettings()
})
</script>
