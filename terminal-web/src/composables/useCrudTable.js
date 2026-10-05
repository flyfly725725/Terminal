import { onScopeDispose, ref } from 'vue'

/**
 * 通用 CRUD 表格 composable
 * 封装分页查询、表格加载状态等通用逻辑
 *
 * @param {Object} options 配置项
 * @param {Function} options.fetchApi 获取分页数据的 API 函数
 * @param {Function} options.searchParams 返回搜索参数的函数
 * @param {Object} [options.paginationFieldMap] 分页字段映射，默认 { current: 'current', size: 'size', records: 'data', total: 'total' }
 * @param {number} [options.defaultSize] 默认每页条数，默认 10
 */
export function useCrudTable(options) {
    const {
        fetchApi,
        searchParams = () => ({}),
        paginationFieldMap = {},
        defaultSize = 10
    } = options

    // 字段映射，兼容不同后端返回格式
    const fieldMap = {
        current: 'current',
        size: 'size',
        records: 'data',
        total: 'total',
        ...paginationFieldMap
    }

    // 表格数据
    const tableData = ref([])
    // 表格加载状态
    const tableLoading = ref(false)
    // 当前页码
    const current = ref(1)
    // 每页条数
    const size = ref(defaultSize)
    // 总条数
    const total = ref(0)
    let requestId = 0
    let disposed = false

    onScopeDispose(() => {
        disposed = true
        requestId++
    })

    /**
     * 查询当前页，并防止较早发出的请求覆盖用户最新选择的结果。
     */
    async function getTableData() {
        const currentRequest = ++requestId
        tableLoading.value = true
        try {
            const res = await fetchApi({
                current: current.value,
                size: size.value,
                ...searchParams()
            })
            if (disposed || currentRequest !== requestId || !res.success) return

            const data = fieldMap.records === 'data' ? res.data : res.data?.[fieldMap.records]
            tableData.value = data || []
            current.value = res[fieldMap.current] ?? res.data?.[fieldMap.current] ?? current.value
            size.value = res[fieldMap.size] ?? res.data?.[fieldMap.size] ?? size.value
            total.value = res[fieldMap.total] ?? res.data?.[fieldMap.total] ?? 0
        } catch {
            // 请求拦截器已提示错误，表格保留上一次成功加载的数据。
        } finally {
            if (!disposed && currentRequest === requestId) {
                tableLoading.value = false
            }
        }
    }

    /**
     * 筛选条件变化后从第一页重新查询，避免停留在已经不存在的页码。
     */
    function searchTableData() {
        current.value = 1
        return getTableData()
    }

    /**
     * 每页条数变化时回到第一页并刷新表格。
     */
    function handleSizeChange(chooseSize) {
        size.value = chooseSize
        return searchTableData()
    }

    return {
        tableData,
        tableLoading,
        current,
        size,
        total,
        getTableData,
        searchTableData,
        handleSizeChange
    }
}
