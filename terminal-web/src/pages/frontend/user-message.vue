<template>
    <main class="message-center mx-auto w-full max-w-5xl px-4 py-8 sm:px-5">
        <div class="mb-5 flex flex-wrap items-center justify-between gap-3">
            <h1 class="text-xl font-semibold">消息中心</h1>
            <ButtonBase variant="outline" size="sm" :disabled="!messageStore.unread[activeKey]" @click="markAllRead">
                全部已读
            </ButtonBase>
        </div>
        <Tabs
            :model-value="category"
            variant="underline"
            :labels="{ list: '消息分类' }"
            @value-change="selectCategory"
        >
            <div class="message-toolbar mb-5 flex flex-wrap items-center justify-between gap-x-3 gap-y-2 pb-1">
                <TabsList class="message-tabs">
                    <TabsTrigger v-for="item in categories" :key="item.value" :value="item.value">
                        {{ item.label }}
                        <span v-if="messageStore.unread[item.key]" class="message-alert ml-1 text-xs">
                            {{ messageStore.unread[item.key] }}
                        </span>
                    </TabsTrigger>
                </TabsList>
                <Checkbox v-model="onlyUnread" label="只看未读" />
            </div>

            <TabsContent v-for="tab in categories" :key="tab.value" :value="tab.value">
                <div v-if="category === tab.value" class="min-h-48" :aria-busy="loading">
                    <div v-if="loading" class="message-loader" role="status" aria-label="正在加载消息">
                        <Loader variant="comet" :size="24" />
                    </div>
                    <div v-else-if="loadError" class="message-alert flex items-center justify-center gap-2 py-12 text-center text-sm">
                        <span>{{ loadError }}</span>
                        <ButtonBase variant="ghost" size="sm" @click="loadMessages">重试</ButtonBase>
                    </div>
                    <SharedLayoutBg v-else-if="messages.length" as="ul" :inset="0" aria-label="消息列表">
                        <li v-for="item in messages" :key="item.id" class="message-row">
                            <button type="button" class="message-row-button" @click="openMessage(item)">
                                <span class="relative mt-0.5 h-10 w-10 shrink-0">
                                    <span v-if="item.category === 'SYSTEM'" class="message-avatar message-system-avatar">
                                        <Bell :size="19" aria-hidden="true" />
                                    </span>
                                    <img v-else-if="item.senderAvatar && !item.avatarFailed"
                                         :src="item.senderAvatar"
                                         :alt="`${item.senderNickname || '用户'}的头像`"
                                         class="h-10 w-10 rounded-full object-cover"
                                         @error="item.avatarFailed = true">
                                    <span v-else class="message-avatar message-user-avatar">
                                        {{ (item.senderNickname || '用户').slice(0, 1) }}
                                    </span>
                                    <span v-if="!item.isRead" class="message-unread-dot">
                                        <span class="sr-only">未读</span>
                                    </span>
                                </span>
                                <span class="min-w-0 flex-1">
                                    <span class="block break-words text-sm font-medium">{{ item.displayText }}</span>
                                    <span v-if="item.commentAvailable === true"
                                          class="message-secondary mt-1 block whitespace-pre-wrap break-words text-sm">
                                        {{ item.commentContent }}
                                    </span>
                                    <span v-else-if="item.commentAvailable === false"
                                          class="message-secondary mt-1 block text-sm">该评论已不可用</span>
                                    <span class="message-secondary mt-1.5 block text-xs">
                                        {{ formatTime(item.createTime) }}
                                    </span>
                                </span>
                                <ChevronRight :size="16" class="message-secondary mt-1 shrink-0" aria-hidden="true" />
                            </button>
                        </li>
                    </SharedLayoutBg>
                    <div v-else class="message-secondary py-16 text-center text-sm">暂无消息</div>
                </div>
                <div v-if="category === tab.value && total > size" class="mt-6 flex justify-end">
                    <Pagination
                        :page="current"
                        :total-pages="Math.max(1, Math.ceil(total / size))"
                        :siblings="0"
                        :disabled="loading"
                        :labels="paginationLabels"
                        @change="changePage"
                    />
                </div>
            </TabsContent>
        </Tabs>
        <FeedbackDetailDialog v-model="detailVisible" beui :feedback="selectedFeedback" :loading="detailLoading" />
    </main>
</template>

<script setup>
import { computed, inject, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ButtonBase, Checkbox, Loader, Pagination, SharedLayoutBg, Tabs, TabsContent, TabsList, TabsTrigger } from 'beui-vue'
import { Bell, ChevronRight } from 'lucide-vue-next'
import FeedbackDetailDialog from '@/components/FeedbackDetailDialog.vue'
import { getAdminFeedbackDetail } from '@/api/admin/feedback'
import { getCreatorFeedbackDetail } from '@/api/creator/feedback'
import { getMessagePage, readAllMessages, readMessage } from '@/api/frontend/message'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { useMessageStore } from '@/stores/message'

const route = useRoute()
const router = useRouter()
const showMessage = inject('showFrontendToast')
const userStore = useFrontendUserStore()
const messageStore = useMessageStore()
const paginationLabels = {
    label: '消息分页',
    previous: '上一页',
    next: '下一页',
    back: '向前 {count} 页',
    forward: '向后 {count} 页',
    page: '第 {page} 页'
}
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
 * 切换消息列表页码并重新加载当前分类消息。
 */
function changePage(page) {
    if (page === current.value || loading.value) return
    current.value = page
    loadMessages()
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
        showMessage?.('消息自动标记已读失败', 'warning')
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
 * 在消息中心的 BeUI 弹窗中展示当前可用的反馈详情。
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
        showMessage?.('反馈已不可用', 'warning')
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

<style scoped>
.message-center { color: var(--beui-foreground); }
.message-secondary { color: var(--beui-muted-foreground); }
.message-alert { color: var(--beui-destructive); }
.message-loader {
    display: grid;
    place-items: center;
    min-height: 12rem;
    color: var(--beui-muted-foreground);
}

.message-toolbar {
    border-bottom: 1px solid var(--beui-border-strong);
}

.message-tabs {
    min-width: 0;
    max-width: 100%;
}

.message-row + .message-row {
    border-top: 1px solid var(--beui-border);
}

.message-row :deep(.be-shared-bg-pill) {
    border-radius: 10px;
}

.message-row-button {
    display: flex;
    width: 100%;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 12px;
    border-radius: 10px;
    text-align: left;
}

.message-row-button:focus-visible {
    outline: 2px solid var(--beui-foreground);
    outline-offset: -2px;
}

.message-avatar {
    display: flex;
    width: 40px;
    height: 40px;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
}

.message-system-avatar {
    background: color-mix(in srgb, var(--beui-accent) 16%, var(--beui-background));
    color: var(--beui-primary);
}

.message-user-avatar {
    @apply text-sm font-medium;
    background: var(--beui-muted);
    color: var(--beui-muted-foreground);
}

.message-unread-dot {
    @apply absolute -right-0.5 -top-0.5 h-2.5 w-2.5 rounded-full border-2;
    border-color: var(--beui-background);
    background: var(--beui-destructive);
}
</style>
