<template>
  <div>
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>

<script setup lang="ts">
import { useBlogSettingsStore } from '~/stores/blogsettings'

const blogSettingsStore = useBlogSettingsStore()

onMounted(() => {
  blogSettingsStore.getBlogSettings()
})
</script>
