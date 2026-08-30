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
  const isAdmin = computed(() => roles.value.includes('ADMIN'))

  async function fetchUserInfo(options = {}) {
    if (!getToken()) {
      userInfo.value = {}
      return null
    }
    loading.value = true
    try {
      const res = await getWebUserInfo(options)
      if (res?.success) {
        userInfo.value = res.data || {}
        return userInfo.value
      }
    } catch {
      clearSession()
    } finally {
      loading.value = false
    }
    return null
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

  return { userInfo, loading, isLoggedIn, roles, isCreator, isAdmin, fetchUserInfo, login, logout, clearSession }
})
