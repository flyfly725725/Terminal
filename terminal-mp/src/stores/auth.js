import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  getProfileInfo,
  getUserInfo,
  login,
  logout,
  register,
  updateUserInfo
} from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(uni.getStorageSync('userInfo') || {})
  const loading = ref(false)
  const isLoggedIn = computed(() => Boolean(token.value))

  /**
   * 同步本地会话，确保从登录页返回时互动入口立即更新。
   */
  function syncSession() {
    const storedToken = uni.getStorageSync('token') || ''
    if (!storedToken) {
      clearSession()
      return false
    }
    token.value = storedToken
    return true
  }

  function normalizeUserInfo(info = {}) {
    return {
      ...info,
      nickName: info.nickName || info.nickname || '',
      nickname: info.nickname || info.nickName || ''
    }
  }

  function setUserInfo(info = {}) {
    userInfo.value = {
      ...userInfo.value,
      ...normalizeUserInfo(info)
    }
    uni.setStorageSync('userInfo', userInfo.value)
    return userInfo.value
  }

  async function fetchUserInfo() {
    if (!syncSession()) return null

    const activeToken = token.value
    loading.value = true
    try {
      const res = await getUserInfo()
      if (res.success && token.value === activeToken) {
        userInfo.value = {
          ...userInfo.value,
          ...normalizeUserInfo(res.data)
        }
        uni.setStorageSync('userInfo', userInfo.value)
        return userInfo.value
      }
      return null
    } catch (error) {
      if (token.value === activeToken && !uni.getStorageSync('token')) clearSession()
      return null
    } finally {
      loading.value = false
    }
  }

  async function fetchProfileInfo() {
    if (!syncSession()) return null

    const activeToken = token.value
    try {
      const res = await getProfileInfo()
      if (res.success && token.value === activeToken) {
        userInfo.value = {
          ...userInfo.value,
          ...normalizeUserInfo(res.data)
        }
        uni.setStorageSync('userInfo', userInfo.value)
      }
    } catch (error) {
      // 基础用户信息已经足够维持登录状态，详情接口失败时不清除 token。
    }

    return userInfo.value
  }

  async function restoreSession() {
    if (!syncSession()) return null
    return fetchUserInfo()
  }

  async function loginWithEmail(email, password) {
    const res = await login(email, password)
    if (res.success && res.data?.token) {
      uni.setStorageSync('token', res.data.token)
      token.value = res.data.token
      userInfo.value = {}
      setUserInfo({ email })
      fetchProfileInfo()
    }
    return res
  }

  async function registerWithEmail(email, code, password) {
    return register(email, code, password)
  }

  async function updateProfile(data) {
    const res = await updateUserInfo(data)
    if (res.success) {
      userInfo.value = {
        ...userInfo.value,
        ...normalizeUserInfo(data)
      }
      uni.setStorageSync('userInfo', userInfo.value)
      await fetchProfileInfo()
    }
    return res
  }

  function clearSession() {
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    token.value = ''
    userInfo.value = {}
  }

  async function logoutAndClear() {
    try {
      if (uni.getStorageSync('token')) await logout()
    } catch (error) {
      // 本地会话仍需清理，避免退出接口异常时继续显示已登录状态。
    } finally {
      clearSession()
    }
  }

  return {
    userInfo,
    loading,
    isLoggedIn,
    syncSession,
    setUserInfo,
    fetchUserInfo,
    fetchProfileInfo,
    restoreSession,
    loginWithEmail,
    registerWithEmail,
    updateProfile,
    clearSession,
    logoutAndClear
  }
})
