import { ref } from 'vue'

/**
 * 请求逻辑封装
 * @param {Function} apiFn - API 函数
 * @param {object} options - 配置选项
 */
export function useRequest(apiFn, options = {}) {
  const {
    immediate = false,
    defaultData = null,
    onSuccess = null,
    onError = null
  } = options

  const data = ref(defaultData)
  const loading = ref(false)
  const error = ref(null)

  /**
   * 执行请求
   * @param {any} params - 请求参数
   */
  async function execute(params) {
    loading.value = true
    error.value = null

    try {
      const res = await apiFn(params)

      if (res.success) {
        data.value = res.data
        onSuccess?.(res)
      } else {
        error.value = res.message || '请求失败'
        onError?.(res)
      }

      return res
    } catch (err) {
      error.value = err.message || '请求失败'
      onError?.(err)
      throw err
    } finally {
      loading.value = false
    }
  }

  // 立即执行
  if (immediate) {
    execute()
  }

  return {
    data,
    loading,
    error,
    execute
  }
}
