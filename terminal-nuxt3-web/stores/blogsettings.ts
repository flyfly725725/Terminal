import { getBlogSettingsDetail } from '~/composables/useBlogSettings'

export const useBlogSettingsStore = defineStore('blogsettings', () => {
  const blogSettings = ref<any>({})

  const getBlogSettings = () => {
    if (!import.meta.client) return
    getBlogSettingsDetail().then((res: any) => {
      if (res.success) {
        blogSettings.value = res.data
      }
    })
  }

  return { blogSettings, getBlogSettings }
})
