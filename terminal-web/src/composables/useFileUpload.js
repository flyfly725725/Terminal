import { uploadFile } from '@/api/admin/file'
import { showMessage } from '@/composables/util'

/**
 * 文件上传 composable
 * 封装 el-upload 的 onChange 处理逻辑
 */
export function useFileUpload() {
    /**
     * 创建文件上传处理器
     * @param {Function} onSuccess 上传成功回调，参数为文件 URL
     * @param {Object} [options] 可选配置
     * @param {string} [options.successMsg='上传成功'] 成功提示消息
     * @param {Function} [options.onError] 错误回调
     * @returns {Function} el-upload 的 onChange 处理函数
     */
    function createUploader(onSuccess, options = {}) {
        const { successMsg = '上传成功', onError } = options

        return (file) => {
            const formData = new FormData()
            formData.append('file', file.raw)
            uploadFile(formData).then((res) => {
                if (res.success === false) {
                    showMessage(res.message, 'error')
                    onError?.(res.message)
                    return
                }
                onSuccess(res.data.url)
                showMessage(successMsg)
            })
        }
    }

    return { createUploader }
}
