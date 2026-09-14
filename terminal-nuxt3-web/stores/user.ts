import { defineStore } from 'pinia'
import { adminLogout, getAdminUserInfo } from '~/composables/useAdminAuth'
import { removeToken } from '~/composables/useCookie'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<any>({})

  const setUserInfo = async () => {
    if (!import.meta.client) return

    const res: any = await getAdminUserInfo()
    if (res.success) {
      userInfo.value = res.data
    }
  }

  const logout = () => {
    return adminLogout().catch(() => {}).finally(() => {
      removeToken()
      userInfo.value = {}
    })
  }

  return { userInfo, setUserInfo, logout }
}, {
  persist: true
})
