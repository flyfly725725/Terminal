import { ref } from 'vue'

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

    /**
     * 获取分页数据
     */
    function getTableData() {
        tableLoading.value = true
        fetchApi({
            current: current.value,
            size: size.value,
            ...searchParams()
        }).then((res) => {
            if (res.success) {
                // 支持嵌套和非嵌套两种响应格式
                const data = fieldMap.records === 'data' ? res.data : res.data?.records
                tableData.value = data || []
                current.value = res[fieldMap.current] ?? res.data?.[fieldMap.current] ?? current.value
                size.value = res[fieldMap.size] ?? res.data?.[fieldMap.size] ?? size.value
                total.value = res[fieldMap.total] ?? res.data?.[fieldMap.total] ?? 0
            }
        }).finally(() => {
            tableLoading.value = false
        })
    }

    /**
     * 每页条数变化
     */
    const handleSizeChange = (chooseSize) => {
        size.value = chooseSize
        getTableData()
    }

    return {
        tableData,
        tableLoading,
        current,
        size,
        total,
        getTableData,
        handleSizeChange
    }
}
