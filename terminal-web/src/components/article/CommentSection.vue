<template>
  <section class="comment-section" aria-labelledby="commentTitle">
    <div class="comment-heading">
      <div><h2 id="commentTitle">评论</h2><span>{{ displayCount }} 条讨论</span></div>
    </div>
    <div class="comment-composer">
      <img v-if="userStore.userInfo.avatar" :src="userStore.userInfo.avatar" alt="头像" class="comment-avatar">
      <span v-else class="comment-avatar composer-avatar-placeholder" aria-hidden="true">
          <AgentIcon name="User" :size="19" />
      </span>
      <div class="composer-main">
        <div v-if="replyTarget" class="reply-target">回复 {{ replyTarget.nickname }}<button type="button" @click="cancelReply">取消</button></div>
        <div
            ref="composerEditorRef"
            class="composer-editor"
            @click="handleTextareaClick"
            @focusin="handleComposerFocus"
            @focusout="emit('focus-change', false)"
            @input="rememberSelection"
            @select="rememberSelection"
            @keyup="rememberSelection"
            @keydown.capture="handleComposerKeydown"
        >
            <PromptInput
                v-model="draft"
                aria-label="评论内容"
                :placeholder="userStore.isLoggedIn ? '写下你的看法' : '登录后参与讨论'"
                :min-rows="1"
            />
        </div>
        <div class="composer-actions">
          <div class="composer-action-tools">
            <span>{{ draft.length }}/{{ MAX_COMMENT_LENGTH }}</span>
            <div ref="emojiControlRef" class="emoji-control">
              <button
                type="button"
                class="emoji-trigger"
                aria-label="添加表情"
                title="添加表情"
                :aria-expanded="emojiPickerOpen"
                @mousedown.prevent="rememberSelection"
                @click="toggleEmojiPicker"
              >
                <Smile :size="18" :stroke-width="1.8" aria-hidden="true" />
              </button>
              <div v-if="emojiPickerOpen" class="emoji-picker" role="dialog" aria-label="选择表情">
                <button
                  v-for="item in emojiOptions"
                  :key="item.value"
                  type="button"
                  class="emoji-option"
                  :aria-label="`插入${item.label}`"
                  :title="item.label"
                  @mousedown.prevent
                  @click="insertEmoji(item.value)"
                >{{ item.value }}</button>
              </div>
            </div>
          </div>
          <SendButton
            class="composer-submit"
            :disabled="submitting || !draft.trim()"
            :labels="{ send: replyTarget ? '回复' : '发表评论', sending: '发表中', sent: '已发表' }"
            :on-send="submitComment"
          />
        </div>
      </div>
    </div>
    <div v-if="loading" class="comment-state">正在加载评论</div>
    <div v-else-if="!comments.length" class="comment-state">暂时没有评论</div>
    <div v-else class="comment-list">
      <article v-for="comment in comments" :id="`comment-${comment.id}`" :key="comment.id" class="comment-item">
        <div class="comment-row">
          <img v-if="comment.avatar" :src="comment.avatar" alt="头像" class="comment-avatar">
          <span v-else class="comment-avatar comment-avatar-fallback">{{ initial(comment.nickname) }}</span>
          <div class="comment-content">
            <div class="comment-meta"><strong>{{ comment.nickname }}</strong><time>{{ formatTime(comment.createTime) }}</time></div>
            <p :class="{ deleted: comment.isDeleted }">{{ comment.isDeleted ? '该评论已删除' : comment.content }}</p>
            <div v-if="!comment.isDeleted" class="comment-tools">
              <button type="button" @click="startReply(comment)">回复</button>
              <button v-if="comment.isMine" type="button" @click="removeComment(comment)">删除</button>
            </div>
          </div>
        </div>
        <div v-if="comment.replyNum > 0" class="reply-area">
          <button v-if="!replyState[comment.id]?.open" type="button" class="reply-toggle" @click="loadReplies(comment)">查看 {{ comment.replyNum }} 条回复</button>
          <template v-else>
            <div v-for="reply in replyState[comment.id].items" :id="`comment-${reply.id}`"
                 :key="reply.id" class="comment-row reply-row">
              <img v-if="reply.avatar" :src="reply.avatar" alt="头像" class="comment-avatar small">
              <span v-else class="comment-avatar comment-avatar-fallback small">{{ initial(reply.nickname) }}</span>
              <div class="comment-content">
                <div class="comment-meta"><strong>{{ reply.nickname }}</strong><span v-if="reply.replyNickname">回复 {{ reply.replyNickname }}</span><time>{{ formatTime(reply.createTime) }}</time></div>
                <p :class="{ deleted: reply.isDeleted }">{{ reply.isDeleted ? '该评论已删除' : reply.content }}</p>
                <div v-if="!reply.isDeleted" class="comment-tools">
                  <button type="button" @click="startReply(reply)">回复</button>
                  <button v-if="reply.isMine" type="button" @click="removeComment(reply, comment)">删除</button>
                </div>
              </div>
            </div>
            <button v-if="replyState[comment.id].current > 1 && replyState[comment.id].items.length <= 10"
                    type="button" class="reply-toggle" @click="loadReplies(comment)">查看前面的回复</button>
            <button v-if="replyState[comment.id].loading" type="button" class="reply-toggle" disabled>正在加载回复</button>
            <button v-else-if="replyState[comment.id].current * 10 < replyState[comment.id].total" type="button"
                    class="reply-toggle" @click="loadReplies(comment, true)">加载更多回复</button>
            <button type="button" class="reply-toggle muted" @click="replyState[comment.id].open = false">收起回复</button>
          </template>
        </div>
      </article>
    </div>
    <div v-if="total > size" class="comment-pagination">
      <Pagination
        :page="current"
        :total-pages="Math.ceil(total / size)"
        :siblings="0"
        :disabled="loading"
        :labels="paginationLabels"
        @change="changeCommentPage"
      />
    </div>
    <Teleport to="body">
      <MorphingModal v-model:view-id="deleteDialogView" label="删除评论" :labels="{ close: '关闭' }">
        <template #default="{ close }">
          <div class="comment-delete-dialog">
            <h2>删除评论</h2>
            <p>删除后评论内容将不再展示，确定继续吗？</p>
            <div class="comment-delete-actions">
              <ButtonBase variant="outline" :disabled="deleting" @click="close">取消</ButtonBase>
              <ButtonBase class="comment-delete-confirm" :disabled="deleting" @click="confirmDeleteComment">
                {{ deleting ? '删除中' : '确认删除' }}
              </ButtonBase>
            </div>
          </div>
        </template>
      </MorphingModal>
    </Teleport>
  </section>
</template>

<script setup>
import { computed, inject, nextTick, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { AgentIcon, ButtonBase, MorphingModal, Pagination, PromptInput, SendButton } from 'beui-vue'
import { Smile } from 'lucide-vue-next'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { addComment, deleteComment, getCommentLocation, getCommentPageList, getCommentReplyPageList } from '@/api/frontend/comment'

const props = defineProps({
  articleId: { type: [String, Number], required: true },
  commentCount: { type: Number, default: 0 },
  targetCommentId: { type: [String, Number], default: null }
})
const emit = defineEmits(['count-change', 'focus-change'])
const MAX_COMMENT_LENGTH = 1000
const emojiOptions = [
  { value: '😀', label: '开心' },
  { value: '😃', label: '微笑' },
  { value: '😄', label: '大笑' },
  { value: '😁', label: '露齿笑' },
  { value: '😆', label: '眯眼笑' },
  { value: '😂', label: '笑哭' },
  { value: '🤣', label: '笑到打滚' },
  { value: '😊', label: '害羞' },
  { value: '🙂', label: '微微一笑' },
  { value: '😉', label: '眨眼' },
  { value: '😍', label: '喜欢' },
  { value: '🥰', label: '爱心笑脸' },
  { value: '😘', label: '飞吻' },
  { value: '😎', label: '酷' },
  { value: '🤩', label: '崇拜' },
  { value: '🥳', label: '庆祝' },
  { value: '😏', label: '得意' },
  { value: '🤔', label: '思考' },
  { value: '🧐', label: '观察' },
  { value: '🤗', label: '拥抱' },
  { value: '🤭', label: '捂嘴笑' },
  { value: '🤫', label: '嘘' },
  { value: '🙄', label: '白眼' },
  { value: '😮', label: '惊讶' },
  { value: '😢', label: '难过' },
  { value: '😭', label: '大哭' },
  { value: '😤', label: '生气' },
  { value: '😡', label: '愤怒' },
  { value: '😱', label: '害怕' },
  { value: '🥺', label: '可怜' },
  { value: '😴', label: '睡觉' },
  { value: '🤓', label: '书呆子' },
  { value: '👍', label: '点赞' },
  { value: '👎', label: '踩' },
  { value: '👏', label: '鼓掌' },
  { value: '🙌', label: '欢呼' },
  { value: '🤝', label: '握手' },
  { value: '🙏', label: '感谢' },
  { value: '💪', label: '加油' },
  { value: '❤️', label: '红心' },
  { value: '💔', label: '心碎' },
  { value: '💯', label: '满分' },
  { value: '✨', label: '闪耀' },
  { value: '🔥', label: '火焰' },
  { value: '🎉', label: '派对' },
  { value: '🚀', label: '火箭' },
  { value: '☕', label: '咖啡' }
]
const userStore = useFrontendUserStore()
const showMessage = inject('showFrontendToast')
const requestOptions = { notifyError: showMessage }
const paginationLabels = {
  label: '评论分页', previous: '上一页', next: '下一页',
  back: '向前跳过 {count} 页', forward: '向后跳过 {count} 页', page: '第 {page} 页'
}
const comments = ref([])
const loading = ref(false)
const submitting = ref(false)
const deleting = ref(false)
const deleteTarget = ref(null)
const deleteDialogView = ref(null)
const draft = ref('')
const replyTarget = ref(null)
const composerEditorRef = ref(null)
const emojiControlRef = ref(null)
const emojiPickerOpen = ref(false)
const selection = reactive({ start: 0, end: 0 })
const current = ref(1)
const size = ref(10)
const total = ref(0)
const replyState = reactive({})
let commentRequestSequence = 0
const displayCount = computed(() => props.commentCount ?? total.value)
const textareaRef = computed(() => composerEditorRef.value?.querySelector('textarea'))

/**
 * 加载当前评论分页，登录时可原位同步评论的操作权限。
 */
async function fetchComments(showLoading = true) {
  const sequence = ++commentRequestSequence
  const isLoggedIn = userStore.isLoggedIn
  if (showLoading) loading.value = true
  try {
    const query = { articleId: Number(props.articleId), current: current.value, size: size.value }
    const res = await getCommentPageList(query, requestOptions)
    if (sequence !== commentRequestSequence) return false
    if (isLoggedIn !== userStore.isLoggedIn) return fetchComments(showLoading)
    if (!res.success) {
      showMessage('评论加载失败', 'error')
      return false
    }
    comments.value = res.data || []
    total.value = res.total || 0
    return true
  } catch {
    return false
  } finally {
    if (sequence === commentRequestSequence) loading.value = false
  }
}

async function loadReplies(root, append = false) {
  if (!replyState[root.id]) {
    replyState[root.id] = { open: true, firstPage: 1, current: 0, total: 0, items: [], loading: false }
  }
  const state = replyState[root.id]
  if (state.loading) return
  state.open = true
  state.loading = true
  try {
    const nextPage = append ? state.current + 1 : 1
    const res = await getCommentReplyPageList({ rootId: root.id, current: nextPage, size: 10 }, requestOptions)
    if (!res.success) {
      showMessage('回复加载失败', 'error')
      if (!state.items.length) state.open = false
      return
    }
    if (!append) state.firstPage = nextPage
    state.current = nextPage
    state.total = res.total || 0
    state.items = append ? [...state.items, ...(res.data || [])] : (res.data || [])
  } catch {
    if (!state.items.length) state.open = false
  } finally {
    state.loading = false
  }
}

function rememberSelection() {
  const textarea = textareaRef.value
  if (!textarea) return
  selection.start = textarea.selectionStart ?? draft.value.length
  selection.end = textarea.selectionEnd ?? selection.start
}

/**
 * 通知文章页在手机键盘输入期间收起固定互动栏。
 */
function handleComposerFocus() {
  emit('focus-change', true)
  rememberSelection()
}

/**
 * 切换评论页并定位到讨论区，请求失败时回到原页码。
 */
async function changeCommentPage(page) {
  if (loading.value || page < 1 || page > Math.ceil(total.value / size.value)) return
  const previousPage = current.value
  current.value = page
  if (!await fetchComments()) {
    current.value = previousPage
    return
  }
  document.getElementById('commentTitle')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

function handleTextareaClick() {
  ensureLogin('评论')
  rememberSelection()
}

/**
 * 保留多行评论的原生换行和输入法行为，游客可用回车打开登录。
 */
function handleComposerKeydown(event) {
    if (event.key !== 'Enter') return
    event.stopPropagation()
    if (userStore.isLoggedIn || event.isComposing || event.keyCode === 229) return
    event.preventDefault()
    ensureLogin('评论')
}

function ensureLogin(action) {
  if (!userStore.isLoggedIn) {
    window.dispatchEvent(new CustomEvent('open-login-dialog', { detail: { action } }))
  }
}

function toggleEmojiPicker() {
  if (!userStore.isLoggedIn) return ensureLogin('评论')
  rememberSelection()
  emojiPickerOpen.value = !emojiPickerOpen.value
}

function insertEmoji(emoji) {
  if (!userStore.isLoggedIn) {
    emojiPickerOpen.value = false
    return ensureLogin('评论')
  }

  const content = draft.value
  const start = Math.max(0, Math.min(selection.start, content.length))
  const end = Math.max(start, Math.min(selection.end, content.length))
  const availableLength = MAX_COMMENT_LENGTH - (content.length - (end - start))
  if (emoji.length > availableLength) return

  draft.value = content.slice(0, start) + emoji + content.slice(end)
  emojiPickerOpen.value = false
  nextTick(() => {
    const textarea = textareaRef.value
    if (!textarea) return
    const cursorPosition = start + emoji.length
    textarea.focus()
    textarea.setSelectionRange(cursorPosition, cursorPosition)
    selection.start = cursorPosition
    selection.end = cursorPosition
  })
}

function handleDocumentPointerDown(event) {
  if (emojiPickerOpen.value && emojiControlRef.value && !emojiControlRef.value.contains(event.target)) {
    emojiPickerOpen.value = false
  }
}

function handleDocumentKeyDown(event) {
  if (event.key === 'Escape') emojiPickerOpen.value = false
}

function startReply(comment) {
  if (!userStore.isLoggedIn) return ensureLogin('回复')
  replyTarget.value = comment
  textareaRef.value?.focus()
}

function cancelReply() { replyTarget.value = null }

async function submitComment() {
  if (!userStore.isLoggedIn) {
    ensureLogin('评论')
    throw new Error('请先登录')
  }
  const content = draft.value.trim()
  if (!content || submitting.value) throw new Error('暂时无法发表评论')
  submitting.value = true
  try {
    const result = await addComment(Number(props.articleId), content, replyTarget.value?.id, requestOptions)
    if (!result.success) {
      showMessage('评论发表失败', 'error')
      throw new Error('评论发表失败')
    }
    const rootId = replyTarget.value ? (replyTarget.value.rootId || replyTarget.value.id) : null
    draft.value = ''
    replyTarget.value = null
    if (!rootId) current.value = 1
    emit('count-change', 1)
    await fetchComments()
    const root = comments.value.find(item => item.id === rootId)
    if (root) await loadReplies(root)
  } finally { submitting.value = false }
}

/**
 * 记录要删除的评论，等待用户通过 BeUI 弹窗确认。
 */
function removeComment(comment, root = null) {
  if (deleting.value) return
  deleteTarget.value = { id: comment.id, root }
  deleteDialogView.value = 'confirm'
}

/**
 * 删除已确认的评论或回复，成功后更新评论数量及所在列表。
 */
async function confirmDeleteComment() {
  if (deleting.value || !deleteTarget.value) return
  const { id, root } = deleteTarget.value
  deleting.value = true
  try {
    const result = await deleteComment(id, requestOptions)
    if (!result.success) {
      showMessage('评论删除失败', 'error')
      return
    }
    deleteDialogView.value = null
    deleteTarget.value = null
    emit('count-change', -1)
    showMessage('评论已删除')
    await fetchComments()
    if (root && comments.value.some(item => item.id === root.id)) await loadReplies(root)
  } catch {
    // 请求失败提示已由拦截器处理。
  } finally {
    deleting.value = false
  }
}

function initial(name) { return String(name || '匿').slice(0, 1).toUpperCase() }
function formatTime(value) { return value ? String(value).replace('T', ' ').slice(0, 16) : '' }

/**
 * 从消息通知定位到评论所在页，回复直接加载其所在页并滚动到目标。
 */
async function loadInitialComments() {
  current.value = 1
  Object.keys(replyState).forEach(key => delete replyState[key])
  if (!props.targetCommentId) return fetchComments()
  try {
    const result = await getCommentLocation(Number(props.articleId), Number(props.targetCommentId), requestOptions)
    if (!result.success) throw new Error('评论不可用')
    const location = result.data
    current.value = location.rootPage
    if (!await fetchComments()) return
    if (location.replyPage) {
      const root = comments.value.find(item => item.id === location.rootCommentId)
      if (root) {
        const query = { rootId: root.id, current: location.replyPage, size: 10 }
        const replies = await getCommentReplyPageList(query, requestOptions)
        if (!replies.success) throw new Error('评论不可用')
        replyState[root.id] = { open: true, firstPage: location.replyPage, current: location.replyPage,
          total: replies.total || 0, items: replies.data || [], loading: false }
      }
    }
    await nextTick()
    document.getElementById(`comment-${props.targetCommentId}`)?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  } catch {
    showMessage('评论已不可用', 'warning')
    current.value = 1
    await fetchComments()
  }
}

watch(() => [props.articleId, props.targetCommentId], loadInitialComments)
watch([textareaRef, () => userStore.isLoggedIn], ([textarea, isLoggedIn]) => {
    if (!textarea) return
    textarea.maxLength = MAX_COMMENT_LENGTH
    textarea.readOnly = !isLoggedIn
}, { flush: 'post' })

watch(() => userStore.isLoggedIn, (isLoggedIn) => {
    if (!isLoggedIn) return
    if (!loading.value) fetchComments(false)

    for (const [rootId, state] of Object.entries(replyState)) {
        const items = state.items
        if (!items.length) continue
        const pages = Array.from({ length: state.current - state.firstPage + 1 }, (_, i) => state.firstPage + i)
        const requests = pages.map(current => getCommentReplyPageList({ rootId, current, size: 10 }, requestOptions))
        Promise.allSettled(requests)
            .then(results => {
                if (replyState[rootId]?.items !== items || !userStore.isLoggedIn) return
                const ownership = new Map()
                for (const result of results) {
                    if (result.status !== 'fulfilled' || !result.value?.success) continue
                    for (const reply of result.value.data || []) ownership.set(reply.id, reply.isMine)
                }
                items.forEach(reply => {
                    if (ownership.has(reply.id)) reply.isMine = ownership.get(reply.id)
                })
            })
    }
})

onMounted(() => {
  loadInitialComments()
  document.addEventListener('pointerdown', handleDocumentPointerDown)
  document.addEventListener('keydown', handleDocumentKeyDown)
})
onUnmounted(() => {
  document.removeEventListener('pointerdown', handleDocumentPointerDown)
  document.removeEventListener('keydown', handleDocumentKeyDown)
})
</script>

<style scoped>
.comment-section { margin-top: 52px; padding-top: 32px; border-top: 1px solid var(--beui-border-strong); }
.comment-heading { display: flex; align-items: end; justify-content: space-between; margin-bottom: 22px; }
.comment-heading h2 { margin: 0; color: var(--beui-foreground); font-size: 22px; font-weight: 700; }
.comment-heading span { color: var(--beui-muted-foreground); font-size: 12px; }
.comment-composer, .comment-row { display: flex; align-items: flex-start; gap: 12px; }
.comment-composer { margin-bottom: 30px; }
.comment-avatar { width: 38px; height: 38px; flex: 0 0 38px; border-radius: 50%; object-fit: cover; }
.comment-avatar.small { width: 30px; height: 30px; flex-basis: 30px; font-size: 12px; }
.comment-avatar-fallback { display: inline-flex; align-items: center; justify-content: center; color: var(--beui-accent-text); background: var(--beui-accent-soft); font-weight: 700; }
.composer-avatar-placeholder {
    display: grid;
    place-items: center;
    border: 1px solid var(--beui-border-strong);
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
}

.composer-main, .comment-content { min-width: 0; flex: 1; }
.composer-main {
    border: 1px solid var(--beui-border-strong);
    border-radius: 16px;
    background: var(--beui-card);
    transition: border-color 150ms ease;
}

.composer-main:focus-within {
    border-color: color-mix(in srgb, var(--beui-foreground) 30%, transparent);
}

.composer-editor :deep(.be-pi) {
    padding: 10px 8px 4px;
    border: 0;
    background: transparent;
}

.composer-editor :deep(.be-pi-bar) {
    display: none;
}

.composer-editor :deep(.be-pi-field) {
    padding-block: 0;
    border: 0;
    box-shadow: none;
}

.composer-editor :deep(.be-pi-field::placeholder) {
    color: var(--beui-muted-foreground);
}

.composer-actions {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 4px 12px 10px;
}
.composer-action-tools { display: flex; align-items: center; gap: 8px; }
.composer-action-tools > span { color: var(--beui-muted-foreground); font-size: 11px; }
.emoji-control { display: flex; align-items: center; }
.emoji-trigger { display: inline-flex; align-items: center; justify-content: center; width: 30px; height: 30px; padding: 0; color: var(--beui-muted-foreground); background: transparent; border: 0; border-radius: 6px; cursor: pointer; }
.emoji-trigger:hover, .emoji-trigger[aria-expanded='true'] { color: var(--beui-accent-text); background: var(--beui-border-strong); }
.emoji-picker { position: absolute; z-index: 20; bottom: calc(100% + 8px); left: 0; display: grid; grid-template-columns: repeat(auto-fit, minmax(32px, 1fr)); gap: 4px; width: min(300px, calc(100vw - 32px)); max-height: 224px; overflow-y: auto; padding: 8px; border: 1px solid var(--beui-border-strong); border-radius: 8px; background: var(--beui-background); box-shadow: var(--beui-overlay-shadow); }
.emoji-option { display: flex; align-items: center; justify-content: center; width: 100%; min-width: 32px; height: 32px; padding: 0; color: inherit; background: transparent; border: 0; border-radius: 6px; font-size: 20px; line-height: 1; cursor: pointer; }
.emoji-option:hover, .emoji-option:focus-visible { background: var(--beui-border-strong); }
.reply-target { padding: 8px 13px 0; color: var(--beui-muted-foreground); font-size: 12px; }
.reply-target button { margin-left: 8px; color: var(--beui-accent-text); background: none; border: 0; cursor: pointer; }
.comment-item { padding: 22px 0; border-bottom: 1px solid var(--beui-border-strong); }
.comment-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; color: var(--beui-muted-foreground); font-size: 12px; }
.comment-meta strong { color: var(--beui-foreground); font-size: 13px; }
.comment-meta time { margin-left: auto; }
.comment-content p { margin: 8px 0 9px; color: var(--beui-muted-foreground); font-size: 14px; line-height: 1.75; white-space: pre-wrap; overflow-wrap: anywhere; }
.comment-content p.deleted { color: var(--beui-muted-foreground); font-style: italic; }
.comment-tools { display: flex; gap: 12px; }
.comment-tools button, .reply-toggle { padding: 0; color: var(--beui-muted-foreground); background: none; border: 0; font-size: 12px; cursor: pointer; }
.comment-tools button:hover, .reply-toggle:hover { color: var(--beui-accent-text); }
.reply-area { margin: 16px 0 0 50px; padding-left: 16px; border-left: 2px solid var(--beui-border-strong); }
.reply-row { padding: 12px 0; }
.reply-toggle { margin-top: 8px; color: var(--beui-accent-text); }
.reply-toggle.muted { margin-left: 14px; color: var(--beui-muted-foreground); }
.comment-state { padding: 42px 0; color: var(--beui-muted-foreground); text-align: center; font-size: 13px; }
.comment-pagination { display: flex; justify-content: safe center; padding: 24px 4px 4px; overflow-x: auto; }
.comment-delete-dialog h2 { margin: 0 0 8px; font-size: 18px; font-weight: 600; }
.comment-delete-dialog p { margin: 0; color: var(--beui-muted-foreground); font-size: 14px; }
.comment-delete-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 20px; }
.comment-delete-confirm.be-button {
  --beui-primary: var(--beui-destructive);
  --beui-primary-foreground: var(--beui-destructive-foreground);
}

@media (max-width: 820px) {
  .comment-section { margin-top: 38px; }
  .comment-heading { margin-bottom: 18px; }
  .comment-heading h2 { scroll-margin-top: 88px; }
  .comment-composer { margin-bottom: 24px; }
  .comment-composer > .comment-avatar { display: none; }
  .composer-editor :deep(:is(.be-pi-field, .be-pi-measure)) { font-size: 16px; }
  .composer-actions { min-height: 56px; }
  .composer-action-tools > span { font-size: 12px; }
  .emoji-trigger { width: 44px; height: 44px; }
  .emoji-picker {
    grid-template-columns: repeat(6, minmax(0, 1fr));
    width: min(328px, calc(100vw - 48px));
    max-height: 40vh;
  }
  .emoji-option { min-width: 0; height: 44px; }
  .composer-submit.be-send-button { min-height: 44px; }
  .reply-target {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 14px 0;
    font-size: 13px;
  }
  .reply-target button { min-width: 44px; min-height: 44px; margin-left: 0; font-size: 13px; }
  .comment-avatar { width: 34px; height: 34px; flex-basis: 34px; }
  .comment-row { gap: 10px; }
  .comment-meta { gap: 4px 8px; }
  .comment-meta strong { font-size: 14px; }
  .comment-meta time { width: 100%; margin-left: 0; }
  .comment-content p { font-size: 15px; }
  .comment-tools { gap: 8px; }
  .comment-tools button, .reply-toggle {
    display: inline-flex;
    min-height: 44px;
    align-items: center;
    padding: 8px 10px;
    font-size: 13px;
  }
  .comment-tools button:first-child, .reply-toggle:first-child { margin-left: -10px; }
  .reply-area { margin-left: 8px; padding-left: 12px; }
  .reply-toggle.muted { margin-left: 4px; }
  .comment-pagination { padding-top: 20px; }
}
</style>
