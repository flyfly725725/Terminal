<template>
    <view id="comment-section" class="comment-section" :class="themeStore.themeClass">
        <view class="section-heading">
            <text class="section-title">评论</text>
            <text class="section-count">{{ commentCount || 0 }} 条讨论</text>
        </view>

        <view id="comment-composer" class="composer">
            <view v-if="!isLoggedIn" class="login-prompt" @click="requireLogin('评论')">
                <text>登录后参与评论</text>
                <text class="prompt-arrow">›</text>
            </view>
            <template v-else>
                <view v-if="replyTarget" class="reply-target">
                    <text>回复 {{ replyTarget.nickname }}</text>
                    <text class="cancel-reply" @click="cancelReply">取消</text>
                </view>
                <textarea
                    v-model="draft"
                    class="comment-input"
                    placeholder-style="color: var(--beui-muted-foreground)"
                    :focus="composerFocused"
                    :cursor="composerCursor"
                    :maxlength="MAX_COMMENT_LENGTH"
                    :placeholder="replyTarget ? '写下你的回复' : '写下你的看法'"
                    @input="rememberCursor"
                    @focus="emojiPickerOpen = false; rememberCursor($event)"
                    @blur="composerFocused = false; rememberCursor($event)"
                />
                <view class="composer-footer">
                    <view class="composer-tools">
                        <button class="emoji-trigger" :class="{ active: emojiPickerOpen }" type="button"
                            :aria-label="emojiPickerOpen ? '收起表情' : '添加表情'" :aria-expanded="emojiPickerOpen"
                            @click="toggleEmojiPicker">☺</button>
                        <text class="input-count">{{ draft.length }}/{{ MAX_COMMENT_LENGTH }}</text>
                    </view>
                    <button
                            class="submit-button"
                            type="button"
                            :disabled="submitting || !draft.trim()"
                            @click="submitComment"
                    >
                        {{ submitting ? '发表中' : replyTarget ? '发表回复' : '发表评论' }}
                    </button>
                </view>
                <scroll-view v-if="emojiPickerOpen" scroll-y class="emoji-picker" aria-label="选择表情">
                    <view class="emoji-grid">
                        <button v-for="item in emojiOptions" :key="item.value" class="emoji-option" type="button"
                            :aria-label="item.label" @click="insertEmoji(item.value)">{{ item.value }}</button>
                    </view>
                </scroll-view>
            </template>
        </view>

        <view v-if="loading && !hasLoaded" class="comment-state">正在加载评论</view>
        <view v-else-if="loadError && !comments.length" class="comment-state" @click="refresh">
            加载失败，点击重试
        </view>
        <view v-else-if="!comments.length" class="comment-state">暂时没有评论</view>
        <view v-else class="comment-list">
            <view v-for="comment in comments" :key="comment.id" class="comment-item">
                <view class="comment-row">
                    <image class="avatar" :src="comment.avatar || defaultAvatar" mode="aspectFill" />
                    <view class="comment-main">
                        <view class="comment-meta">
                            <text class="comment-author">{{ comment.nickname || '匿名用户' }}</text>
                            <text class="comment-time">{{ formatTime(comment.createTime) }}</text>
                        </view>
                        <text class="comment-text" :class="{ deleted: comment.isDeleted }">
                            {{ comment.isDeleted ? '该评论已删除' : comment.content }}
                        </text>
                        <view v-if="!comment.isDeleted" class="comment-actions">
                            <button @click="startReply(comment)">回复</button>
                            <button v-if="comment.isMine" class="delete-action" @click="removeComment(comment)">删除</button>
                        </view>
                    </view>
                </view>

                <view v-if="comment.replyNum > 0" class="reply-area">
                    <text v-if="!replyState[comment.id]?.open" class="reply-toggle" @click="loadReplies(comment)">
                        查看 {{ comment.replyNum }} 条回复
                    </text>
                    <template v-else>
                        <view
                                v-for="reply in replyState[comment.id].items"
                                :key="reply.id"
                                class="comment-row reply-row"
                        >
                            <image class="avatar small" :src="reply.avatar || defaultAvatar" mode="aspectFill" />
                            <view class="comment-main">
                                <view class="comment-meta">
                                    <text class="comment-author">{{ reply.nickname || '匿名用户' }}</text>
                                    <text class="comment-time">{{ formatTime(reply.createTime) }}</text>
                                </view>
                                <text v-if="reply.replyNickname && !reply.isDeleted" class="reply-context">
                                    回复 {{ reply.replyNickname }}
                                </text>
                                <text class="comment-text" :class="{ deleted: reply.isDeleted }">
                                    {{ reply.isDeleted ? '该评论已删除' : reply.content }}
                                </text>
                                <view v-if="!reply.isDeleted" class="comment-actions">
                                    <button @click="startReply(reply)">回复</button>
                                    <button
                                            v-if="reply.isMine"
                                            class="delete-action"
                                            @click="removeComment(reply, comment)"
                                    >删除</button>
                                </view>
                            </view>
                        </view>
                        <text v-if="replyState[comment.id].loading" class="reply-toggle muted">正在加载回复</text>
                        <text
                            v-else-if="replyState[comment.id].items.length < replyState[comment.id].total"
                            class="reply-toggle"
                            @click="loadReplies(comment, true)"
                        >加载更多回复</text>
                        <text class="reply-toggle muted" @click="replyState[comment.id].open = false">收起回复</text>
                    </template>
                </view>
            </view>
            <LoadMore
                v-if="comments.length < total && !loadError"
                :loading="loading"
                :finished="false"
                @load="fetchComments(current + 1)"
            />
            <text v-if="loadError" class="retry-more" @click="fetchComments(failedPage)">加载失败，点击重试</text>
        </view>
    </view>
</template>

<script setup>
import { nextTick, ref, watch } from 'vue'
import { addComment, deleteComment, getCommentPageList, getCommentReplyPageList } from '@/api/comment'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import LoadMore from '@/components/LoadMore.vue'

const props = defineProps({
    articleId: { type: Number, required: true },
    commentCount: { type: Number, default: 0 },
    isLoggedIn: { type: Boolean, default: false }
})
const emit = defineEmits(['count-change', 'login-required'])
const MAX_COMMENT_LENGTH = 1000
const emojiOptions = [
    { value: '😀', label: '开心' }, { value: '😄', label: '大笑' },
    { value: '😂', label: '笑哭' }, { value: '🤣', label: '笑到打滚' },
    { value: '😊', label: '害羞' }, { value: '😉', label: '眨眼' },
    { value: '😍', label: '喜欢' }, { value: '🥰', label: '爱心笑脸' },
    { value: '😘', label: '飞吻' }, { value: '😎', label: '酷' },
    { value: '🤩', label: '崇拜' }, { value: '🥳', label: '庆祝' },
    { value: '🤔', label: '思考' }, { value: '🤗', label: '拥抱' },
    { value: '🤭', label: '捂嘴笑' }, { value: '🙄', label: '白眼' },
    { value: '😮', label: '惊讶' }, { value: '😢', label: '难过' },
    { value: '😭', label: '大哭' }, { value: '😡', label: '生气' },
    { value: '🥺', label: '可怜' }, { value: '😴', label: '睡觉' },
    { value: '👍', label: '点赞' }, { value: '👏', label: '鼓掌' },
    { value: '🙌', label: '欢呼' }, { value: '🙏', label: '感谢' },
    { value: '💪', label: '加油' }, { value: '❤️', label: '红心' },
    { value: '✨', label: '闪耀' }, { value: '🔥', label: '火焰' },
    { value: '🎉', label: '派对' }, { value: '🚀', label: '火箭' }
]
const authStore = useAuthStore()
const themeStore = useThemeStore()
const defaultAvatar = '/static/images/default-avatar.png'
const comments = ref([])
const current = ref(1)
const total = ref(0)
const loading = ref(false)
const hasLoaded = ref(false)
const loadError = ref(false)
const failedPage = ref(1)
const replyState = ref({})
const replyTarget = ref(null)
const draft = ref('')
const composerFocused = ref(false)
const composerCursor = ref(-1)
const emojiPickerOpen = ref(false)
const submitting = ref(false)

/**
 * 加载文章的根评论，并在翻页时追加列表。
 */
async function fetchComments(page = 1) {
    if (loading.value) return
    loading.value = true
    loadError.value = false
    try {
        const res = await getCommentPageList({ articleId: props.articleId, current: page, size: 10 })
        comments.value = page === 1 ? (res.data || []) : [...comments.value, ...(res.data || [])]
        current.value = page
        total.value = Number(res.total || 0)
        if (page === 1) replyState.value = {}
    } catch (error) {
        loadError.value = true
        failedPage.value = page
        console.error('加载评论失败:', error)
    } finally {
        hasLoaded.value = true
        loading.value = false
    }
}

/**
 * 刷新文章评论及登录后的评论归属状态。
 */
function refresh() {
    return fetchComments(1)
}

/**
 * 按需展开根评论下的回复，避免一次加载整篇文章的讨论。
 */
async function loadReplies(root, append = false) {
    if (!replyState.value[root.id]) {
        replyState.value[root.id] = { open: true, current: 0, total: 0, items: [], loading: false }
    }
    const state = replyState.value[root.id]
    if (state.loading) return
    state.open = true
    state.loading = true
    try {
        const page = append ? state.current + 1 : 1
        const res = await getCommentReplyPageList({ rootId: root.id, current: page, size: 10 })
        state.items = append ? [...state.items, ...(res.data || [])] : (res.data || [])
        state.current = page
        state.total = Number(res.total || 0)
    } catch (error) {
        console.error('加载回复失败:', error)
    } finally {
        state.loading = false
    }
}

/**
 * 将未登录的评论或回复操作交给文章页提示登录。
 */
function requireLogin(action) {
    emit('login-required', action)
}

/**
 * 选定回复对象并定位到评论输入区。
 */
function startReply(comment) {
    if (!props.isLoggedIn) return requireLogin('回复')
    replyTarget.value = comment
    emojiPickerOpen.value = false
    composerCursor.value = draft.value.length
    composerFocused.value = true
    uni.pageScrollTo({ selector: '#comment-composer', duration: 250 })
}

/**
 * 取消针对某条评论的回复，恢复普通评论输入。
 */
function cancelReply() {
    replyTarget.value = null
}

/**
 * 记录评论输入光标位置，以便表情插入到正在编辑的位置。
 */
function rememberCursor(event) {
    const cursor = event.detail?.cursor
    if (Number.isInteger(cursor) && cursor >= 0) composerCursor.value = cursor
}

/**
 * 切换评论和回复共用的表情面板。
 */
function toggleEmojiPicker() {
    if (!props.isLoggedIn) return requireLogin('评论')
    emojiPickerOpen.value = !emojiPickerOpen.value
    if (emojiPickerOpen.value) {
        composerFocused.value = false
        nextTick(() => uni.pageScrollTo({ selector: '#comment-composer', duration: 250 }))
    }
}

/**
 * 在光标处插入表情，并维持评论的字数上限。
 */
function insertEmoji(emoji) {
    if (!props.isLoggedIn) return requireLogin('评论')
    if (draft.value.length + emoji.length > MAX_COMMENT_LENGTH) {
        uni.showToast({ title: '评论已达字数上限', icon: 'none' })
        return
    }

    const position = composerCursor.value < 0
        ? draft.value.length
        : Math.min(composerCursor.value, draft.value.length)
    draft.value = draft.value.slice(0, position) + emoji + draft.value.slice(position)
    composerCursor.value = position + emoji.length
}

/**
 * 发表评论后重新读取服务端分页与回复计数。
 */
async function submitComment() {
    if (!props.isLoggedIn) return requireLogin('评论')
    const content = draft.value.trim()
    if (!content || submitting.value) return
    submitting.value = true
    const target = replyTarget.value
    try {
        await addComment(props.articleId, content, target?.id || null)
        draft.value = ''
        composerCursor.value = -1
        emojiPickerOpen.value = false
        replyTarget.value = null
        emit('count-change', 1)
        uni.showToast({ title: '评论发表成功', icon: 'none' })
        await refresh()
        const rootId = target ? (target.rootId || target.id) : null
        const root = comments.value.find(item => item.id === rootId)
        if (root) await loadReplies(root)
    } catch (error) {
        if (!uni.getStorageSync('token')) authStore.clearSession()
        console.error('发表评论失败:', error)
    } finally {
        submitting.value = false
    }
}

/**
 * 经用户确认后删除自己的评论并同步讨论计数。
 */
function removeComment(comment, root = null) {
    uni.showModal({
        title: '删除评论',
        content: '删除后评论内容将不再展示，确定继续吗？',
        confirmText: '删除',
        success: async ({ confirm }) => {
            if (!confirm) return
            try {
                await deleteComment(comment.id)
                emit('count-change', -1)
                uni.showToast({ title: '评论已删除', icon: 'none' })
                await refresh()
                const updatedRoot = root && comments.value.find(item => item.id === root.id)
                if (updatedRoot?.replyNum > 0) await loadReplies(updatedRoot)
            } catch (error) {
                if (!uni.getStorageSync('token')) authStore.clearSession()
                console.error('删除评论失败:', error)
            }
        }
    })
}

/**
 * 以紧凑的本地时间展示评论发布时间。
 */
function formatTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 16) : ''
}

watch(() => props.articleId, refresh, { immediate: true })
watch(() => props.isLoggedIn, (loggedIn) => {
    if (!loggedIn) {
        emojiPickerOpen.value = false
        composerFocused.value = false
    }
})
defineExpose({ refresh })
</script>

<style lang="scss" scoped>
.comment-section {
    margin: 0 40rpx 48rpx;
    padding-top: 42rpx;
    border-top: 1rpx solid var(--beui-border);
    color: var(--beui-foreground);
}
.section-heading, .comment-meta, .composer-footer, .reply-target {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16rpx;
}
.section-heading {
    margin-bottom: 26rpx;
}
.section-title {
    color: var(--beui-foreground);
    font-size: 34rpx;
    font-weight: 600;
}
.section-count {
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
    font-variant-numeric: tabular-nums;
}
.composer {
    padding: 24rpx;
    border: 1rpx solid var(--beui-border-strong);
    border-radius: 32rpx;
    background: var(--beui-card);
}
.login-prompt {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 44px;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
}
.prompt-arrow {
    color: var(--beui-accent-text);
    font-size: 34rpx;
}
.reply-target {
    flex-wrap: wrap;
    padding-bottom: 16rpx;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
}
.cancel-reply {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: 44px;
    color: var(--beui-accent-text);
}
.comment-input {
    width: 100%;
    height: 160rpx;
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.6;
}
.composer-footer {
    flex-wrap: wrap;
    padding-top: 12rpx;
}
.composer-tools {
    display: flex;
    align-items: center;
    gap: 12rpx;
}
.emoji-trigger {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-background);
    color: var(--beui-muted-foreground);
    font-size: 42rpx;
    line-height: 1;
}
.emoji-trigger.active {
    border-color: var(--beui-border-strong);
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
}
.emoji-picker {
    height: 360rpx;
    max-height: 40vh;
    margin-top: 16rpx;
    border-top: 1rpx solid var(--beui-border);
}
.emoji-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(44px, 1fr));
    gap: 8rpx;
    padding-top: 12rpx;
}
.emoji-option {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    min-width: 44px;
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 16rpx;
    background: transparent;
    color: var(--beui-foreground);
    font-size: 40rpx;
    line-height: 1;
}
.emoji-option:active {
    background: var(--beui-primary-soft);
}
.input-count {
    color: var(--beui-muted-foreground);
    font-size: 20rpx;
    font-variant-numeric: tabular-nums;
}
.submit-button {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-height: max(88rpx, 44px);
    margin: 0 0 0 auto;
    padding: 0 24rpx;
    border: 0;
    border-radius: 9999rpx;
    background: var(--beui-primary);
    color: var(--beui-primary-foreground);
    font-size: 24rpx;
    line-height: 1.4;
}
.submit-button[disabled] {
    background: var(--beui-primary-soft);
    color: var(--beui-muted-foreground);
}
.comment-state {
    min-height: 44px;
    padding: 62rpx 0;
    color: var(--beui-muted-foreground);
    font-size: 24rpx;
    text-align: center;
}
.comment-list {
    margin-top: 16rpx;
}
.comment-item {
    padding: 28rpx 0;
    border-bottom: 1rpx solid var(--beui-border);
}
.comment-row {
    display: flex;
    align-items: flex-start;
    gap: 16rpx;
}
.avatar {
    width: 72rpx;
    height: 72rpx;
    flex: 0 0 72rpx;
    border-radius: 50%;
    background: var(--beui-card);
}
.avatar.small {
    width: 56rpx;
    height: 56rpx;
    flex-basis: 56rpx;
}
.comment-main {
    min-width: 0;
    flex: 1;
}
.comment-meta {
    min-height: 36rpx;
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 4rpx 16rpx;
}
.comment-author {
    min-width: 0;
    overflow: hidden;
    color: var(--beui-foreground);
    font-size: 24rpx;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.comment-time {
    flex: 0 0 auto;
    color: var(--beui-muted-foreground);
    font-size: 20rpx;
    font-variant-numeric: tabular-nums;
}
.comment-text {
    display: block;
    margin-top: 8rpx;
    color: var(--beui-foreground);
    font-size: 26rpx;
    line-height: 1.65;
    overflow-wrap: anywhere;
}
.comment-text.deleted {
    color: var(--beui-muted-foreground);
}
.comment-actions {
    display: flex;
    gap: 16rpx;
    margin-top: 8rpx;
}
.comment-actions button {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 44px;
    min-height: 44px;
    margin: 0;
    padding: 0 8rpx;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-accent-text);
    font-size: 22rpx;
    line-height: 1.4;
}
.comment-actions .delete-action {
    color: var(--beui-destructive);
}
.comment-actions button:active {
    background: var(--beui-card);
}
.reply-area {
    margin: 20rpx 0 0 36rpx;
    padding-left: 20rpx;
    border-left: 4rpx solid var(--beui-border-strong);
}
.reply-row {
    padding: 16rpx 0;
}
.reply-context {
    display: block;
    color: var(--beui-muted-foreground);
    font-size: 22rpx;
}
.reply-toggle {
    display: flex;
    align-items: center;
    min-height: 44px;
    padding: 12rpx 0;
    color: var(--beui-accent-text);
    font-size: 22rpx;
}
.reply-toggle.muted {
    color: var(--beui-muted-foreground);
}
.retry-more {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 44px;
    padding: 16rpx 0;
    color: var(--beui-accent-text);
    font-size: 22rpx;
    text-align: center;
}
</style>
