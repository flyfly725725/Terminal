import { defineStore } from 'pinia'
import { ref } from 'vue'
import { creatorLogout,getUserInfo } from '@/api/creator/auth'
import { removeToken } from '@/composables/cookie'

export const useCreatorStore = defineStore('creator', () => {
  // 创作者信息
  const creatorInfo = ref({})

  // 是否已登录（不持久化，每次应用启动时重新验证）
  const isLogined = ref(false)

  // 设置创作者信息
  function setCreatorInfo() {
    // 调用后端获取用户信息接口
    return getUserInfo().then(res => {
      if (res.success == true) {
        creatorInfo.value = res.data
        isLogined.value = true
      }
      return res
    })
  }

  function clearSession() {
    removeToken()
    creatorInfo.value = {}
    isLogined.value = false
  }

  // 退出登录
  function logout() {
    // 立即清除本地状态
    clearSession()
    // 调用后端退出登录接口（无需等待结果）
    creatorLogout().catch(() => {})
  }

  return { creatorInfo, isLogined, setCreatorInfo, clearSession, logout }
},
{
  // 持久化配置：只持久化 creatorInfo，不持久化 isLogined
  persist: {
    paths: ['creatorInfo'],
  },
}
)
