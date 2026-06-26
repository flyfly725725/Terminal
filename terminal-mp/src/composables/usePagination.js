import { ref } from 'vue'

/**
 * 分页逻辑封装
 * @param {Function} fetchApi - 获取数据的 API 函数
 * @param {object} options - 配置选项
 */
export function usePagination(fetchApi, options = {}) {
  const {
    pageSize = 10,
    immediate = true,
    extraParams = {}
  } = options

  const list = ref([])
  const current = ref(1)
  const total = ref(0)
  const loading = ref(false)
  const finished = ref(false)
  const refreshing = ref(false)

  /**
   * 加载数据
   * @param {boolean} isRefresh - 是否刷新
   */
  async function loadData(isRefresh = false) {
    if (loading.value) return

    if (isRefresh) {
      current.value = 1
      finished.value = false
      refreshing.value = true
    }

    if (finished.value) return

    loading.value = true

    try {
      const params = {
        current: current.value,
        size: pageSize,
        ...extraParams
      }

      const res = await fetchApi(params)

      if (res.success) {
        const newList = res.data || []
        total.value = res.total || 0

        if (isRefresh) {
          list.value = newList
        } else {
          list.value = [...list.value, ...newList]
        }

        // 判断是否加载完成
        if (list.value.length >= total.value || newList.length < pageSize) {
          finished.value = true
        }

        current.value++
      }
    } catch (error) {
      console.error('加载数据失败:', error)
    } finally {
      loading.value = false
      refreshing.value = false
    }
  }

  /**
   * 下拉刷新
   */
  async function onRefresh() {
    await loadData(true)
  }

  /**
   * 上拉加载更多
   */
  async function onLoadMore() {
    await loadData(false)
  }

  /**
   * 重置状态
   */
  function reset() {
    list.value = []
    current.value = 1
    total.value = 0
    loading.value = false
    finished.value = false
    refreshing.value = false
  }

  // 立即加载
  if (immediate) {
    loadData()
  }

  return {
    list,
    current,
    total,
    loading,
    finished,
    refreshing,
    onRefresh,
    onLoadMore,
    refresh: () => loadData(true),
    reset
  }
}
