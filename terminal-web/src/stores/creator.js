import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo } from '@/api/admin/user'
import { creatorLogout } from '@/api/creator/auth'
import { removeToken } from '@/composables/cookie'

export const useCreatorStore = defineStore('creator', () => {
  // 创作者信息
  const creatorInfo = ref({})

  // 是否已登录（不持久化，每次应用启动时重新验证）
  const isLogined = ref(false)

  // 设置创作者信息
  function setCreatorInfo() {
    // 调用后端获取用户信息接口
    getUserInfo().then(res => {
      if (res.success == true) {
        creatorInfo.value = res.data
        isLogined.value = true
      }
    })
  }

  // 退出登录
  function logout() {
    // 调用后端退出登录接口
    return creatorLogout().catch(() => {}).then(() => {
      // 删除 cookie 中的 token 令牌
      removeToken()
      // 删除创作者信息
      creatorInfo.value = {}
      isLogined.value = false
    })
  }

  return { creatorInfo, isLogined, setCreatorInfo, logout }
},
{
  // 持久化配置：只持久化 creatorInfo，不持久化 isLogined
  persist: {
    paths: ['creatorInfo'],
  },
}
)
