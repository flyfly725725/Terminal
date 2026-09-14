import { defineStore } from 'pinia'
import { creatorLogout, getCreatorUserInfo } from '~/composables/useCreatorAuth'
import { getToken, removeToken } from '~/composables/useCookie'

export const useCreatorStore = defineStore('creator', () => {
  const creatorInfo = ref<any>({})
  const isLogined = ref(false)

  const setCreatorInfo = async () => {
    if (!getToken()) {
      creatorInfo.value = {}
      isLogined.value = false
      return null
    }

    const res: any = await getCreatorUserInfo()
    if (res?.success) {
      creatorInfo.value = res.data || {}
      isLogined.value = true
      return creatorInfo.value
    }

    creatorInfo.value = {}
    isLogined.value = false
    return null
  }

  const clearSession = () => {
    removeToken()
    creatorInfo.value = {}
    isLogined.value = false
  }

  const logout = async () => {
    try {
      if (getToken()) await creatorLogout()
    } finally {
      clearSession()
    }
  }

  return { creatorInfo, isLogined, setCreatorInfo, clearSession, logout }
}, {
  persist: true
})
