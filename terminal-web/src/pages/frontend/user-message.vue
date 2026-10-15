<template>
    <main class="mx-auto w-full max-w-5xl px-4 py-8 text-gray-800 dark:text-gray-100 sm:px-5">
        <div class="mb-5 flex flex-wrap items-center justify-between gap-3">
            <h1 class="text-xl font-semibold">消息中心</h1>
            <el-button :disabled="!messageStore.unread[activeKey]" @click="markAllRead">全部已读</el-button>
        </div>
        <div class="mb-5 flex flex-wrap items-center justify-between gap-3 border-b border-gray-200 dark:border-gray-700">
            <div class="flex gap-1 overflow-x-auto" role="tablist" aria-label="消息分类">
                <button v-for="item in categories" :key="item.value" type="button" role="tab"
                        :aria-selected="category === item.value"
                        class="whitespace-nowrap border-b-2 px-3 py-2 text-sm"
                        :class="category === item.value ? 'border-emerald-600 text-emerald-700 dark:text-emerald-400' : 'border-transparent text-gray-500'"
                        @click="selectCategory(item.value)">
                    {{ item.label }}
                    <span v-if="messageStore.unread[item.key]" class="ml-1 text-xs text-red-600">
                        {{ messageStore.unread[item.key] }}
                    </span>
                </button>
            </div>
            <el-checkbox v-model="onlyUnread" label="只看未读" class="pb-2" />
        </div>
        <div v-loading="loading" class="min-h-48">
            <div v-if="loadError && !loading" class="py-12 text-center text-sm text-red-600">
                {{ loadError }}
                <el-button link type="primary" @click="loadMessages">重试</el-button>
            </div>
            <button v-for="item in messages" :key="item.id" type="button"
                    class="flex w-full items-start gap-3 border-b border-gray-100 px-2 py-4 text-left transition-colors hover:bg-gray-50 dark:border-gray-800 dark:hover:bg-gray-800"
                    @click="openMessage(item)">
                <span class="relative mt-0.5 h-10 w-10 shrink-0">
                    <span v-if="item.category === 'SYSTEM'"
                          class="flex h-10 w-10 items-center justify-center rounded-full bg-emerald-50 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-300">
                        <Bell :size="19" aria-hidden="true" />
                    </span>
                    <img v-else-if="item.senderAvatar && !item.avatarFailed" :src="item.senderAvatar"
                         :alt="`${item.senderNickname || '用户'}的头像`"
                         class="h-10 w-10 rounded-full object-cover"
                         @error="item.avatarFailed = true">
                    <span v-else class="flex h-10 w-10 items-center justify-center rounded-full bg-gray-100 text-sm font-medium text-gray-600 dark:bg-gray-700 dark:text-gray-200">
                        {{ (item.senderNickname || '用户').slice(0, 1) }}
                    </span>
                    <span v-if="!item.isRead" class="absolute -right-0.5 -top-0.5 h-2.5 w-2.5 rounded-full border-2 border-white bg-red-500 dark:border-gray-900" aria-label="未读" />
                </span>
                <span class="min-w-0 flex-1">
                    <span class="block break-words text-sm font-medium">{{ item.displayText }}</span>
                    <span v-if="item.commentAvailable === true" class="mt-1 block whitespace-pre-wrap break-words text-sm text-gray-600 dark:text-gray-300">{{ item.commentContent }}</span>
                    <span v-else-if="item.commentAvailable === false" class="mt-1 block text-sm text-gray-400">该评论已不可用</span>
                    <span class="mt-1.5 block text-xs text-gray-400">{{ formatTime(item.createTime) }}</span>
                </span>
                <ChevronRight :size="16" class="mt-1 shrink-0 text-gray-400" aria-hidden="true" />
            </button>
            <div v-if="!loading && !loadError && !messages.length" class="py-16 text-center text-sm text-gray-400">暂无消息</div>
        </div>
        <div v-if="total > size" class="mt-6 flex justify-end">
            <el-pagination v-model:current-page="current" :page-size="size" :total="total"
                           layout="prev, pager, next" @current-change="loadMessages" />
        </div>
        <FeedbackDetailDialog v-model="detailVisible" :feedback="selectedFeedback" :loading="detailLoading" />
    </main>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, ChevronRight } from 'lucide-vue-next'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import { getAdminFeedbackDetail } from '@/api/admin/feedback'
import { getCreatorFeedbackDetail } from '@/api/creator/feedback'
import { getMessagePage, readAllMessages, readMessage } from '@/api/frontend/message'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useMessageStore } from '@/stores/message'
import { showMessage } from '@/composables/util'

const route = useRoute()
const router = useRouter()
const userStore = useFrontendUserStore()
const messageStore = useMessageStore()
const categories = [
    { value: 'ALL', label: '全部', key: 'total' },
    { value: 'LIKE', label: '点赞', key: 'like' },
    { value: 'FAVORITE', label: '收藏', key: 'favorite' },
    { value: 'COMMENT', label: '评论', key: 'comment' },
    { value: 'SYSTEM', label: '系统', key: 'system' }
]
const category = computed(() => categories.some(item => item.value === route.query.category)
    ? route.query.category : 'ALL')
const activeKey = computed(() => categories.find(item => item.value === category.value)?.key || 'total')
const current = ref(1)
const size = ref(20)
const total = ref(0)
const onlyUnread = ref(false)
const messages = ref([])
const loading = ref(false)
const loadError = ref('')
const detailVisible = ref(false)
const detailLoading = ref(false)
const selectedFeedback = ref(null)
let listRequestId = 0
let shouldAutoRead = true

watch([category, onlyUnread], () => {
    current.value = 1
    loadMessages()
})
onMounted(() => loadMessages())

/**
 * 将当前分类写进地址，刷新和浏览器后退后仍能还原筛选。
 */
function selectCategory(value) {
    router.push({ path: '/user/message', query: { category: value } })
}

/**
 * 只接收最后一次筛选请求的结果，避免快速切换时列表错位。
 */
async function loadMessages() {
    const requestId = ++listRequestId
    loading.value = true
    loadError.value = ''
    try {
        const result = await getMessagePage({ current: current.value, size: size.value,
            category: category.value, onlyUnread: onlyUnread.value })
        if (requestId !== listRequestId) return
        if (!result?.success) throw new Error('消息加载失败')
        messages.value = result.data || []
        total.value = result.total || 0
        if (shouldAutoRead) {
            shouldAutoRead = false
            markOpenedMessagesRead()
        }
    } catch {
        if (requestId === listRequestId) {
            messages.value = []
            loadError.value = '消息加载失败'
        }
    } finally {
        if (requestId === listRequestId) loading.value = false
    }
}

/**
 * 首次进入时在后台清除未读数，保留本次列表中的未读提示供用户辨认。
 */
async function markOpenedMessagesRead() {
    try {
        const result = await readAllMessages('ALL')
        if (!result?.success) throw new Error('标记已读失败')
        await messageStore.refresh()
    } catch {
        showMessage('消息自动标记已读失败', 'warning')
    }
}

/**
 * 一次标记当前分类的未读消息并同步通知徽标。
 */
async function markAllRead() {
    const result = await readAllMessages(category.value)
    if (!result.success) return
    await Promise.all([loadMessages(), messageStore.refresh()])
}

/**
 * 标记单条已读后打开文章、评论位置或反馈弹窗。
 */
async function openMessage(item) {
    if (!item.isRead) {
        const result = await readMessage(item.id)
        if (!result.success) return
        item.isRead = true
        await messageStore.refresh()
        if (onlyUnread.value) loadMessages()
    }
    if (item.feedbackId) {
        await openFeedback(item.feedbackId)
    } else if (item.articleId) {
        router.push({ path: `/article/${item.articleId}`,
            query: item.commentId ? { commentId: item.commentId } : {} })
    }
}

/**
 * 在消息中心的普通弹窗中展示当前可用的反馈详情。
 */
async function openFeedback(id) {
    selectedFeedback.value = null
    detailVisible.value = true
    detailLoading.value = true
    try {
        const result = await (userStore.isAdmin ? getAdminFeedbackDetail(id) : getCreatorFeedbackDetail(id))
        if (!result?.success) throw new Error('反馈已不可用')
        selectedFeedback.value = result.data
    } catch {
        detailVisible.value = false
        showMessage('反馈已不可用', 'warning')
    } finally {
        detailLoading.value = false
    }
}

/**
 * 格式化通知产生的时间。
 */
function formatTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}
</script>
