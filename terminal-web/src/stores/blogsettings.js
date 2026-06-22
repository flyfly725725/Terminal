import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBlogSettingsDetail } from '@/api/frontend/blogsettings'

export const useBlogSettingsStore = defineStore('blogsettings', () => {
    // 博客设置信息
    const blogSettings = ref({})
    const loading = ref(false)
    let loadingPromise = null

    // 获取博客设置信息
    function getBlogSettings(force = false) {
        if (!force && Object.keys(blogSettings.value || {}).length > 0) {
            return Promise.resolve(blogSettings.value)
        }

        if (loading.value && loadingPromise) {
            return loadingPromise
        }

        loading.value = true
        loadingPromise = getBlogSettingsDetail().then(res => {
            if (res.success) {
                blogSettings.value = res.data
            }
            return blogSettings.value
        }).finally(() => {
            loading.value = false
            loadingPromise = null
        })

        return loadingPromise
    }

    return { blogSettings, loading, getBlogSettings }
})
