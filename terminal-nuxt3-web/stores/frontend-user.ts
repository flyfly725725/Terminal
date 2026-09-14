import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { getToken, removeToken, setToken } from '~/composables/useCookie'
import { getWebUserInfo, webLogin, webLogout } from '~/composables/useFrontendAuth'

export const useFrontendUserStore = defineStore('frontend-user', () => {
  const userInfo = ref<any>({})
  const loading = ref(false)
  const isLoggedIn = computed(() => Boolean(userInfo.value?.uuid && getToken()))
  const roles = computed(() => userInfo.value?.roles || [])
  const isCreator = computed(() => roles.value.includes('CREATOR'))
  const isReader = computed(() => roles.value.includes('READER'))
  const isAdmin = computed(() => roles.value.includes('ADMIN'))
  const canEnterCreator = computed(() => isCreator.value || isReader.value)
  let fetchUserInfoPromise: Promise<any> | null = null

  async function fetchUserInfo() {
    if (!getToken()) {
      userInfo.value = {}
      return null
    }
    if (fetchUserInfoPromise) return fetchUserInfoPromise

    loading.value = true
    fetchUserInfoPromise = getWebUserInfo().then((res: any) => {
      if (res?.success) {
        userInfo.value = res.data || {}
        return userInfo.value
      }
      return null
    }).catch(() => {
      clearSession()
      return null
    }).finally(() => {
      loading.value = false
      fetchUserInfoPromise = null
    })

    return fetchUserInfoPromise
  }

  function restoreSession() {
    return fetchUserInfo()
  }

  async function login(email: string, password: string) {
    const res: any = await webLogin(email, password)
    if (!res?.success) return res
    setToken(res.data.token)
    await fetchUserInfo()
    return res
  }

  function clearSession() {
    removeToken()
    userInfo.value = {}
  }

  async function logout() {
    try {
      if (getToken()) await webLogout()
    } finally {
      clearSession()
    }
  }

  return {
    userInfo,
    loading,
    isLoggedIn,
    roles,
    isCreator,
    isReader,
    isAdmin,
    canEnterCreator,
    fetchUserInfo,
    restoreSession,
    login,
    logout,
    clearSession
  }
})
