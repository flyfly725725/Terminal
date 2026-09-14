import { getBlogSettingsDetail } from '~/composables/useBlogSettings'

export const useBlogSettingsStore = defineStore('blogsettings', () => {
  const blogSettings = ref<any>({})
  const loading = ref(false)
  let loadingPromise: Promise<any> | null = null

  const setBlogSettings = (settings: any) => {
    blogSettings.value = settings || {}
  }

  const getBlogSettings = (force = false) => {
    if (!force && Object.keys(blogSettings.value || {}).length > 0) {
      return Promise.resolve(blogSettings.value)
    }

    if (loadingPromise) return loadingPromise

    loading.value = true
    loadingPromise = getBlogSettingsDetail().then((res: any) => {
      if (res.success) {
        setBlogSettings(res.data)
      }
      return blogSettings.value
    }).finally(() => {
      loading.value = false
      loadingPromise = null
    })

    return loadingPromise
  }

  return { blogSettings, loading, setBlogSettings, getBlogSettings }
})
