import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBlogSettingsDetail } from '@/api/blogsettings'

export const useBlogSettingsStore = defineStore('blogsettings', () => {
  // 博客设置信息
  const settings = ref({
    name: '终端旁的碎语',
    avatar: '',
    description: '',
    footer: '',
    notice: '',
    logo: ''
  })

  // 是否已加载
  const loaded = ref(false)

  /**
   * 获取博客设置信息
   */
  async function getBlogSettings() {
    if (loaded.value) return

    try {
      const res = await getBlogSettingsDetail()
      if (res.success && res.data) {
        settings.value = {
          ...settings.value,
          ...res.data,
          description: res.data.description || res.data.introduction || settings.value.description
        }
        loaded.value = true
      }
    } catch (error) {
      console.error('获取博客设置失败:', error)
    }
  }

  return {
    settings,
    loaded,
    getBlogSettings
  }
})
