import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo, logout as logoutApi } from '@/api/admin/user'
import { removeToken } from '@/composables/cookie'

export const useUserStore = defineStore('user', () => {
  // 用户信息
  const userInfo = ref({})

  // 设置用户信息
  function setUserInfo() {
    // 调用后头获取用户信息接口
    getUserInfo().then(res => {
      if (res.success == true) {
        userInfo.value = res.data
      }
    })
  }

  // 退出登录
  function logout() {
    // 立即清除本地状态
    removeToken()
    userInfo.value = {}
    // 调用后端退出登录接口（无需等待结果）
    logoutApi().catch(() => {})
  }

  return { userInfo, setUserInfo, logout }
}, 
{
  // 开启持久化
  persist: true,
}
)