<template>
  <section class="comment-section" aria-labelledby="commentTitle">
    <div class="comment-heading">
      <div><h2 id="commentTitle">评论</h2><span>{{ displayCount }} 条讨论</span></div>
    </div>
    <div class="comment-composer">
      <img v-if="userStore.userInfo.avatar" :src="userStore.userInfo.avatar" alt="头像" class="comment-avatar">
      <span v-else class="comment-avatar comment-avatar-fallback">{{ userInitial }}</span>
      <div class="composer-main">
        <div v-if="replyTarget" class="reply-target">回复 {{ replyTarget.nickname }}<button type="button" @click="cancelReply">取消</button></div>
        <textarea v-model="draft" :readonly="!userStore.isLoggedIn" maxlength="1000" :placeholder="userStore.isLoggedIn ? '写下你的看法' : '登录后参与讨论'" @click="ensureLogin"></textarea>
        <div class="composer-actions">
          <span>{{ draft.length }}/1000</span>
          <button type="button" :disabled="submitting || !draft.trim()" @click="submitComment">{{ submitting ? '发表中' : replyTarget ? '回复' : '发表评论' }}</button>
        </div>
      </div>
    </div>
    <div v-if="loading" class="comment-state">正在加载评论</div>
    <div v-else-if="!comments.length" class="comment-state">暂时没有评论</div>
    <div v-else class="comment-list">
      <article v-for="comment in comments" :key="comment.id" class="comment-item">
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
            <div v-for="reply in replyState[comment.id].items" :key="reply.id" class="comment-row reply-row">
              <img v-if="reply.avatar" :src="reply.avatar" alt="头像" class="comment-avatar small">
              <span v-else class="comment-avatar comment-avatar-fallback small">{{ initial(reply.nickname) }}</span>
              <div class="comment-content">
                <div class="comment-meta"><strong>{{ reply.nickname }}</strong><span v-if="reply.replyNickname">回复 {{ reply.replyNickname }}</span><time>{{ formatTime(reply.createTime) }}</time></div>
                <p>{{ reply.content }}</p>
                <div class="comment-tools">
                  <button type="button" @click="startReply(reply)">回复</button>
                  <button v-if="reply.isMine" type="button" @click="removeComment(reply, comment)">删除</button>
                </div>
              </div>
            </div>
            <button v-if="replyState[comment.id].items.length < replyState[comment.id].total" type="button" class="reply-toggle" @click="loadReplies(comment, true)">加载更多回复</button>
            <button type="button" class="reply-toggle muted" @click="replyState[comment.id].open = false">收起回复</button>
          </template>
        </div>
      </article>
    </div>
    <div v-if="total > size" class="comment-pagination">
      <el-pagination v-model:current-page="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchComments" />
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { useFrontendUserStore } from '@/stores/frontend-user'
import { addComment, deleteComment, getCommentPageList, getCommentReplyPageList } from '@/api/frontend/comment'
import { showMessage } from '@/composables/util'

const props = defineProps({ articleId: { type: [String, Number], required: true }, commentCount: { type: Number, default: 0 } })
const emit = defineEmits(['count-change'])
const userStore = useFrontendUserStore()
const comments = ref([])
const loading = ref(false)
const submitting = ref(false)
const draft = ref('')
const replyTarget = ref(null)
const current = ref(1)
const size = ref(10)
const total = ref(0)
const replyState = reactive({})
const displayCount = computed(() => props.commentCount ?? total.value)
const userInitial = computed(() => initial(userStore.userInfo.nickname || '访'))

async function fetchComments() {
  loading.value = true
  try {
    const res = await getCommentPageList({ articleId: Number(props.articleId), current: current.value, size: size.value })
    comments.value = res.data || []
    total.value = res.total || 0
  } finally { loading.value = false }
}

async function loadReplies(root, append = false) {
  const state = replyState[root.id] || { open: true, current: 0, total: 0, items: [] }
  state.open = true
  const nextPage = append ? state.current + 1 : 1
  const res = await getCommentReplyPageList({ rootId: root.id, current: nextPage, size: 10 })
  state.current = nextPage
  state.total = res.total || 0
  state.items = append ? [...state.items, ...(res.data || [])] : (res.data || [])
  replyState[root.id] = state
}

function ensureLogin() {
  if (!userStore.isLoggedIn) window.dispatchEvent(new CustomEvent('open-login-dialog'))
}

function startReply(comment) {
  if (!userStore.isLoggedIn) return ensureLogin()
  replyTarget.value = comment
  document.querySelector('.comment-composer textarea')?.focus()
}

function cancelReply() { replyTarget.value = null }

async function submitComment() {
  if (!userStore.isLoggedIn) return ensureLogin()
  const content = draft.value.trim()
  if (!content || submitting.value) return
  submitting.value = true
  try {
    await addComment(Number(props.articleId), content, replyTarget.value?.id)
    const rootId = replyTarget.value ? (replyTarget.value.rootId || replyTarget.value.id) : null
    draft.value = ''
    replyTarget.value = null
    emit('count-change', 1)
    showMessage('评论发表成功')
    await fetchComments()
    const root = comments.value.find(item => item.id === rootId)
    if (root) await loadReplies(root)
  } finally { submitting.value = false }
}

async function removeComment(comment, root = null) {
  await ElMessageBox.confirm('删除后评论内容将不再展示，确定继续吗？', '删除评论', { type: 'warning' })
  await deleteComment(comment.id)
  emit('count-change', -1)
  showMessage('评论已删除')
  await fetchComments()
  if (root && comments.value.some(item => item.id === root.id)) await loadReplies(root)
}

function initial(name) { return String(name || '匿').slice(0, 1).toUpperCase() }
function formatTime(value) { return value ? String(value).replace('T', ' ').slice(0, 16) : '' }

watch(() => props.articleId, () => {
  current.value = 1
  Object.keys(replyState).forEach(key => delete replyState[key])
  fetchComments()
})
onMounted(fetchComments)
</script>

<style scoped>
.comment-section { margin-top: 52px; padding-top: 32px; border-top: 1px solid var(--detail-line); }
.comment-heading { display: flex; align-items: end; justify-content: space-between; margin-bottom: 22px; }
.comment-heading h2 { margin: 0; color: var(--detail-ink); font-size: 22px; font-weight: 700; }
.comment-heading span { color: var(--detail-subtle); font-size: 12px; }
.comment-composer, .comment-row { display: flex; align-items: flex-start; gap: 12px; }
.comment-composer { margin-bottom: 30px; }
.comment-avatar { width: 38px; height: 38px; flex: 0 0 38px; border-radius: 50%; object-fit: cover; }
.comment-avatar.small { width: 30px; height: 30px; flex-basis: 30px; font-size: 12px; }
.comment-avatar-fallback { display: inline-flex; align-items: center; justify-content: center; color: #047857; background: #d1fae5; font-weight: 700; }
.composer-main, .comment-content { min-width: 0; flex: 1; }
.composer-main { overflow: hidden; border: 1px solid var(--detail-line); border-radius: 8px; background: var(--detail-surface); }
.composer-main:focus-within { border-color: var(--detail-accent); }
.composer-main textarea { display: block; width: 100%; min-height: 96px; resize: vertical; padding: 13px 14px; color: var(--detail-ink); background: transparent; border: 0; outline: 0; font-size: 14px; line-height: 1.7; }
.composer-actions { display: flex; align-items: center; justify-content: space-between; padding: 8px 10px; border-top: 1px solid var(--detail-line); }
.composer-actions span { color: var(--detail-subtle); font-size: 11px; }
.composer-actions button { min-width: 82px; height: 32px; color: white; background: var(--detail-accent); border: 0; border-radius: 6px; font-size: 12px; cursor: pointer; }
.composer-actions button:disabled { opacity: .45; cursor: not-allowed; }
.reply-target { padding: 8px 13px 0; color: var(--detail-muted); font-size: 12px; }
.reply-target button { margin-left: 8px; color: var(--detail-accent); background: none; border: 0; cursor: pointer; }
.comment-item { padding: 22px 0; border-bottom: 1px solid var(--detail-line); }
.comment-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; color: var(--detail-subtle); font-size: 12px; }
.comment-meta strong { color: var(--detail-ink); font-size: 13px; }
.comment-meta time { margin-left: auto; }
.comment-content p { margin: 8px 0 9px; color: var(--detail-muted); font-size: 14px; line-height: 1.75; white-space: pre-wrap; overflow-wrap: anywhere; }
.comment-content p.deleted { color: var(--detail-subtle); font-style: italic; }
.comment-tools { display: flex; gap: 12px; }
.comment-tools button, .reply-toggle { padding: 0; color: var(--detail-subtle); background: none; border: 0; font-size: 12px; cursor: pointer; }
.comment-tools button:hover, .reply-toggle:hover { color: var(--detail-accent); }
.reply-area { margin: 16px 0 0 50px; padding-left: 16px; border-left: 2px solid var(--detail-line); }
.reply-row { padding: 12px 0; }
.reply-toggle { margin-top: 8px; color: var(--detail-accent); }
.reply-toggle.muted { margin-left: 14px; color: var(--detail-subtle); }
.comment-state { padding: 42px 0; color: var(--detail-subtle); text-align: center; font-size: 13px; }
.comment-pagination { display: flex; justify-content: center; padding-top: 24px; }
@media (max-width: 640px) { .comment-section { margin-top: 38px; } .comment-avatar { width: 32px; height: 32px; flex-basis: 32px; } .reply-area { margin-left: 16px; padding-left: 12px; } .comment-meta time { width: 100%; margin-left: 0; } }
</style>
