import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, logout as logoutApi } from '@/api/admin/user'
import { getToken, removeToken } from '@/composables/cookie'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref({})
  let logoutPromise = null

  // 设置用户信息
  function setUserInfo() {
    // 调用后头获取用户信息接口
    getUserInfo().then(res => {
      if (res.success == true) {
        userInfo.value = res.data
      }
    })
  }

  function clearSession() {
    removeToken()
    userInfo.value = {}
  }

  // 退出登录
  function logout() {
    if (logoutPromise) return logoutPromise
    if (!getToken()) {
      clearSession()
      return Promise.resolve()
    }

    logoutPromise = logoutApi()
      .catch(() => {})
      .finally(() => {
        clearSession()
        logoutPromise = null
      })
    return logoutPromise
  }

  return { userInfo, setUserInfo, clearSession, logout }
}, 
{
  // 开启持久化
  persist: true,
}
)
