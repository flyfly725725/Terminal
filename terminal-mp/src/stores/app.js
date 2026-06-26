import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 系统信息
  const systemInfo = ref(null)

  // 网络状态
  const networkType = ref('unknown')

  // 是否为 iPhone X 系列（底部安全区域）
  const isIphoneX = ref(false)

  /**
   * 初始化系统信息
   */
  function initSystemInfo() {
    try {
      const info = uni.getSystemInfoSync()
      systemInfo.value = info

      // 判断是否为 iPhone X 系列
      if (info.platform === 'ios' && info.safeArea) {
        const { bottom } = info.safeArea
        isIphoneX.value = info.screenHeight - bottom > 0
      }
    } catch (e) {
      console.error('获取系统信息失败:', e)
    }
  }

  /**
   * 监听网络状态变化
   */
  function watchNetworkStatus() {
    uni.onNetworkStatusChange((res) => {
      networkType.value = res.networkType

      if (!res.isConnected) {
        uni.showToast({
          title: '网络已断开',
          icon: 'none',
          duration: 2000
        })
      }
    })

    // 获取当前网络状态
    uni.getNetworkType({
      success: (res) => {
        networkType.value = res.networkType
      }
    })
  }

  return {
    systemInfo,
    networkType,
    isIphoneX,
    initSystemInfo,
    watchNetworkStatus
  }
})
