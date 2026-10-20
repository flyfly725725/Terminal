import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, logout as logoutApi } from '@/api/admin/user'
import { getToken, removeToken } from '@/composables/cookie'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref({})
  let logoutPromise = null
  let verifiedToken = null
  let userInfoRequest = null
  let requestedToken = null

  /**
   * 验证当前会话并加载用户资料，同一 Token 的并发请求复用结果。
   */
  function setUserInfo() {
    const token = getToken()
    if (userInfoRequest && requestedToken === token) return userInfoRequest
    requestedToken = token
    const request = getUserInfo().then(res => {
      if (res.success && token === getToken()) {
        userInfo.value = res.data
        verifiedToken = token
      }
      return res
    }).finally(() => {
      if (userInfoRequest === request) userInfoRequest = null
    })
    userInfoRequest = request
    return request
  }

  /**
   * 仅在本次运行期间验证过同一个 Token 时复用会话，不依赖昵称或用户名字段。
   */
  function isSessionVerified() {
    const token = getToken()
    return Boolean(token && token === verifiedToken)
  }

  function clearSession() {
    verifiedToken = null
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

  return { userInfo, setUserInfo, isSessionVerified, clearSession, logout }
}, 
{
  // 开启持久化
  persist: true,
}
)
