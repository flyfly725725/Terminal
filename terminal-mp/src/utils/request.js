/**
 * 网络请求封装
 */

// 后端 API 基础地址
// 注意：小程序必须使用完整 URL，不能使用相对路径
// 开发环境：使用本地后端地址
// const BASE_URL = 'https://localhost:8881/blog'
// 生产环境：使用线上后端地址
const BASE_URL = 'https://byfly.top/api'

/**
 * 封装 uni.request
 * @param {string} url - 接口路径
 * @param {object} data - 请求数据
 * @param {object} options - 配置选项
 * @returns {Promise}
 */
export function request(url, data = {}, options = {}) {
  return new Promise((resolve, reject) => {
    // 获取本地存储的 Token
    const token = uni.getStorageSync('token')
    const method = options.method || 'POST'
    const header = {
      'content-type': 'application/json',
      'Authorization': token ? 'Bearer ' + token : '',
      ...options.header
    }
    const contentType = header['content-type'] || header['Content-Type'] || ''
    const requestData = method.toUpperCase() !== 'GET' &&
      typeof data === 'object' &&
      data !== null &&
      contentType.includes('application/json')
      ? JSON.stringify(data)
      : data

    uni.request({
      url: BASE_URL + url,
      method,
      data: requestData,
      header,
      success: (res) => {
        if (res.statusCode === 200) {
          const result = res.data
          // 统一处理业务错误
          if (result.success === false) {
            uni.showToast({
              title: result.message || '请求失败',
              icon: 'none',
              duration: 2000
            })
            reject(result)
          } else {
            resolve(result)
          }
        } else if (res.statusCode === 401) {
          // 未授权，清除 Token 并提示
          uni.removeStorageSync('token')
          uni.showToast({
            title: '请先登录',
            icon: 'none',
            duration: 2000
          })
          reject(res)
        } else {
          uni.showToast({
            title: res.data?.message || '请求失败',
            icon: 'none',
            duration: 2000
          })
          reject(res)
        }
      },
      fail: (err) => {
        uni.showToast({
          title: '网络错误，请稍后重试',
          icon: 'none',
          duration: 2000
        })
        reject(err)
      }
    })
  })
}

/**
 * GET 请求
 * @param {string} url - 接口路径
 * @param {object} data - 请求数据
 */
export function get(url, data = {}) {
  return request(url, data, { method: 'GET' })
}

/**
 * POST 请求
 * @param {string} url - 接口路径
 * @param {object} data - 请求数据
 */
export function post(url, data = {}) {
  return request(url, data, { method: 'POST' })
}
