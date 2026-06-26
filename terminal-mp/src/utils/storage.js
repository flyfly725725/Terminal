/**
 * 本地存储工具函数
 */

/**
 * 设置存储
 * @param {string} key - 键名
 * @param {any} value - 值
 * @param {number} expire - 过期时间（秒）
 */
export function setStorage(key, value, expire = 0) {
  const data = {
    value,
    timestamp: Date.now(),
    expire: expire > 0 ? expire * 1000 : 0
  }
  uni.setStorageSync(key, JSON.stringify(data))
}

/**
 * 获取存储
 * @param {string} key - 键名
 * @param {any} defaultValue - 默认值
 * @returns {any}
 */
export function getStorage(key, defaultValue = null) {
  try {
    const json = uni.getStorageSync(key)
    if (!json) return defaultValue

    const data = JSON.parse(json)

    // 检查是否过期
    if (data.expire > 0 && Date.now() - data.timestamp > data.expire) {
      uni.removeStorageSync(key)
      return defaultValue
    }

    return data.value
  } catch (e) {
    return defaultValue
  }
}

/**
 * 删除存储
 * @param {string} key - 键名
 */
export function removeStorage(key) {
  uni.removeStorageSync(key)
}

/**
 * 清空存储
 */
export function clearStorage() {
  uni.clearStorageSync()
}

/**
 * 获取存储信息
 * @returns {object}
 */
export function getStorageInfo() {
  return uni.getStorageInfoSync()
}

/**
 * 设置搜索历史
 * @param {string} keyword - 搜索关键词
 * @param {number} maxCount - 最大保存数量
 */
export function setSearchHistory(keyword, maxCount = 10) {
  if (!keyword || !keyword.trim()) return

  const history = getStorage('searchHistory', [])
  const index = history.indexOf(keyword.trim())

  // 如果已存在，先删除
  if (index > -1) {
    history.splice(index, 1)
  }

  // 添加到最前面
  history.unshift(keyword.trim())

  // 超过最大数量，删除最后一个
  if (history.length > maxCount) {
    history.pop()
  }

  setStorage('searchHistory', history)
}

/**
 * 获取搜索历史
 * @returns {array}
 */
export function getSearchHistory() {
  return getStorage('searchHistory', [])
}

/**
 * 清空搜索历史
 */
export function clearSearchHistory() {
  removeStorage('searchHistory')
}
