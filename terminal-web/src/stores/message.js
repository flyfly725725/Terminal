import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadSummary } from '@/api/frontend/message'

export const useMessageStore = defineStore('message', () => {
    const unread = ref({ total: 0, like: 0, favorite: 0, comment: 0, system: 0 })
    let requestId = 0

    /**
     * 从服务端刷新各分类未读数，忽略退出登录前的迟到响应。
     */
    async function refresh() {
        const currentId = ++requestId
        const result = await getUnreadSummary()
        if (result?.success && currentId === requestId) unread.value = result.data
    }

    /**
     * 退出登录时清除上一用户的未读状态。
     */
    function clear() {
        requestId++
        unread.value = { total: 0, like: 0, favorite: 0, comment: 0, system: 0 }
    }

    return { unread, refresh, clear }
})
