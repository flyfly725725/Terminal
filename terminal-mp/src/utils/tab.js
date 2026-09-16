const DEFAULT_TAB = '/pages/index/index'

export function trackTab(path) {
  const currentTab = uni.getStorageSync('currentTab') || DEFAULT_TAB
  if (currentTab === path) return

  uni.setStorageSync('previousTab', currentTab)
  uni.setStorageSync('currentTab', path)
}

export function getPreviousTab() {
  return uni.getStorageSync('previousTab') || DEFAULT_TAB
}
