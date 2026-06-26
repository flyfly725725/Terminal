/**
 * 分享功能封装
 */

/**
 * 分享到朋友
 * @param {object} options - 分享配置
 */
export function onShareAppMessage(options = {}) {
  const {
    title = '终端旁的碎语',
    path = '/pages/index/index',
    imageUrl = ''
  } = options

  return {
    title,
    path,
    imageUrl
  }
}

/**
 * 分享到朋友圈
 * @param {object} options - 分享配置
 */
export function onShareTimeline(options = {}) {
  const {
    title = '终端旁的碎语',
    query = '',
    imageUrl = ''
  } = options

  return {
    title,
    query,
    imageUrl
  }
}

/**
 * 复制链接
 * @param {string} url - 链接地址
 */
export function copyLink(url) {
  uni.setClipboardData({
    data: url,
    success: () => {
      uni.showToast({
        title: '链接已复制',
        icon: 'success',
        duration: 2000
      })
    }
  })
}

/**
 * 保存图片到相册
 * @param {string} imageUrl - 图片地址
 */
export function saveImage(imageUrl) {
  uni.showActionSheet({
    itemList: ['保存图片'],
    success: (res) => {
      if (res.tapIndex === 0) {
        uni.downloadFile({
          url: imageUrl,
          success: (res) => {
            if (res.statusCode === 200) {
              uni.saveImageToPhotosAlbum({
                filePath: res.tempFilePath,
                success: () => {
                  uni.showToast({
                    title: '保存成功',
                    icon: 'success'
                  })
                },
                fail: () => {
                  uni.showToast({
                    title: '保存失败',
                    icon: 'none'
                  })
                }
              })
            }
          }
        })
      }
    }
  })
}
