import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getToken, removeToken, setToken } from '@/composables/cookie'
import { getWebUserInfo, webLogin, webLogout } from '@/api/frontend/auth'

export const useFrontendUserStore = defineStore('frontend-user', () => {
  const userInfo = ref({})
  const loading = ref(false)
  const isLoggedIn = computed(() => Boolean(userInfo.value?.uuid && getToken()))
  const roles = computed(() => userInfo.value?.roles || [])
  const isCreator = computed(() => roles.value.includes('CREATOR'))
  const isReader = computed(() => roles.value.includes('READER'))
  const isAdmin = computed(() => roles.value.includes('ADMIN'))
  const canEnterCreator = computed(() => isCreator.value || isReader.value)
  let fetchUserInfoPromise = null

  async function fetchUserInfo(options = {}) {
    if (!getToken()) {
      userInfo.value = {}
      return null
    }
    if (fetchUserInfoPromise) return fetchUserInfoPromise

    loading.value = true
    fetchUserInfoPromise = getWebUserInfo(options)
      .then((res) => {
        if (res?.success) {
          userInfo.value = res.data || {}
          return userInfo.value
        }
        return null
      })
      .catch(() => {
        clearSession()
        return null
      })
      .finally(() => {
        loading.value = false
        fetchUserInfoPromise = null
      })

    return fetchUserInfoPromise
  }

  // 应用启动时恢复 Cookie 中对应的前台用户信息
  function restoreSession() {
    return fetchUserInfo({ skipAuthRedirect: true })
  }

  async function login(email, password) {
    const res = await webLogin(email, password)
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
    clearSession,
  }
})
