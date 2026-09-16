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
  const userInfo = ref(uni.getStorageSync('userInfo') || {})
  const loading = ref(false)
  const isLoggedIn = computed(() => Boolean(uni.getStorageSync('token') && userInfo.value?.email))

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
    if (!uni.getStorageSync('token')) {
      clearSession()
      return null
    }

    loading.value = true
    try {
      const res = await getUserInfo()
      if (res.success) {
        userInfo.value = {
          ...userInfo.value,
          ...normalizeUserInfo(res.data)
        }
        uni.setStorageSync('userInfo', userInfo.value)
        return userInfo.value
      }
      return null
    } catch (error) {
      clearSession()
      return null
    } finally {
      loading.value = false
    }
  }

  async function fetchProfileInfo() {
    if (!uni.getStorageSync('token')) return null

    try {
      const res = await getProfileInfo()
      if (res.success) {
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
    if (!uni.getStorageSync('token')) return null
    return fetchUserInfo()
  }

  async function loginWithEmail(email, password) {
    const res = await login(email, password)
    if (res.success && res.data?.token) {
      uni.setStorageSync('token', res.data.token)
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
