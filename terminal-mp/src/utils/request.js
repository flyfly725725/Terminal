/**
 * 网络请求封装
 */

// 后端 API 基础地址
// 注意：小程序必须使用完整 URL，不能使用相对路径
// 开发环境：使用本地后端地址
// const BASE_URL = 'https://localhost:8881/blog'
// 生产环境：使用线上后端地址
export const BASE_URL = 'https://byfly.top/api'
const UNAUTHORIZED_CODE = '10004'

/**
 * 仅在失败请求仍属于当前会话时移除过期 Token。
 */
function clearExpiredSession(requestToken) {
  if (uni.getStorageSync('token') !== requestToken) return false
  uni.removeStorageSync('token')
  return true
}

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
            const isStaleUnauthorized = result.errorCode === UNAUTHORIZED_CODE &&
              !clearExpiredSession(token)
            if (!isStaleUnauthorized) {
              uni.showToast({
                title: result.message || '请求失败',
                icon: 'none',
                duration: 2000
              })
            }
            reject(result)
          } else {
            resolve(result)
          }
        } else if (res.statusCode === 401) {
          // 旧请求的 401 不应清除用户刚登录取得的新 Token。
          if (clearExpiredSession(token)) {
            uni.showToast({
              title: '请先登录',
              icon: 'none',
              duration: 2000
            })
          }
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

/**
 * 上传文件
 * @param {string} url - 接口路径
 * @param {string} filePath - 本地文件路径
 * @param {string} name - 文件字段名
 * @param {object} options - 配置选项
 */
export function uploadFile(url, filePath, name = 'file', options = {}) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    const header = {
      Authorization: token ? 'Bearer ' + token : '',
      ...options.header
    }

    uni.uploadFile({
      url: BASE_URL + url,
      filePath,
      name,
      header,
      formData: options.formData || {},
      success: (res) => {
        let result = res.data
        if (typeof result === 'string') {
          try {
            result = JSON.parse(result)
          } catch (error) {
            result = { success: false, message: '上传响应格式错误' }
          }
        }

        if (res.statusCode === 200 && result.success !== false) {
          resolve(result)
          return
        }

        uni.showToast({
          title: result.message || '上传失败',
          icon: 'none',
          duration: 2000
        })
        reject(result)
      },
      fail: (err) => {
        uni.showToast({
          title: '上传失败，请稍后重试',
          icon: 'none',
          duration: 2000
        })
        reject(err)
      }
    })
  })
}
