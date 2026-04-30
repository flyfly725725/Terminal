import { defineStore } from 'pinia'
import { getUserInfo } from '~/composables/useArticle'
import { removeToken } from '~/composables/useCookie'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<any>({})

  const setUserInfo = async () => {
    if (!import.meta.client) return

    const res: any = await getUserInfo()
    if (res.success) {
      userInfo.value = res.data
    }
  }

  const logout = () => {
    removeToken()
    userInfo.value = {}
  }

  return { userInfo, setUserInfo, logout }
}, {
  persist: true
})
