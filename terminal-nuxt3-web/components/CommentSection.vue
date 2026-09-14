<template>
  <section class="comment-section" aria-labelledby="commentTitle">
    <div class="mb-5 flex items-end justify-between">
      <div>
        <h2 id="commentTitle" class="text-xl font-bold text-gray-900 dark:text-white">评论</h2>
        <span class="text-xs text-gray-400">{{ displayCount }} 条讨论</span>
      </div>
    </div>

    <div class="mb-8 flex items-start gap-3">
      <img v-if="userStore.userInfo.avatar" :src="userStore.userInfo.avatar" alt="用户头像" class="comment-avatar">
      <span v-else class="comment-avatar comment-avatar-fallback">{{ initial(userStore.userInfo.nickname) }}</span>
      <div class="min-w-0 flex-1 overflow-visible rounded-lg border border-gray-200 bg-white dark:border-gray-700 dark:bg-gray-900">
        <p v-if="replyTarget" class="px-3 pt-3 text-xs text-gray-500">
          回复 {{ replyTarget.nickname }}
          <button type="button" class="ml-2 text-accent" @click="replyTarget = null">取消</button>
        </p>
        <textarea
          v-model="draft"
          :readonly="!userStore.isLoggedIn"
          :placeholder="userStore.isLoggedIn ? '写下你的看法' : '登录后参与讨论'"
          maxlength="1000"
          class="block min-h-24 w-full resize-y bg-transparent px-3 py-3 text-sm leading-7 text-gray-800 outline-none dark:text-gray-200"
          @click="ensureLogin"
        ></textarea>
        <div class="flex items-center justify-between border-t border-gray-100 px-3 py-2 dark:border-gray-800">
          <span class="text-xs text-gray-400">{{ draft.length }}/1000</span>
          <button type="button" class="comment-submit" :disabled="submitting || !draft.trim()" @click="submitComment">
            {{ submitting ? '发表中' : replyTarget ? '回复' : '发表评论' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="loading && !comments.length" class="py-10 text-center text-sm text-gray-400">正在加载评论...</div>
    <div v-else-if="!comments.length" class="py-10 text-center text-sm text-gray-400">暂时没有评论</div>
    <div v-else>
      <article v-for="comment in comments" :key="comment.id" class="border-b border-gray-100 py-5 dark:border-gray-800">
        <div class="flex items-start gap-3">
          <img v-if="comment.avatar" :src="comment.avatar" alt="评论者头像" class="comment-avatar">
          <span v-else class="comment-avatar comment-avatar-fallback">{{ initial(comment.nickname) }}</span>
          <div class="min-w-0 flex-1">
            <div class="flex flex-wrap items-center gap-2 text-xs text-gray-400">
              <strong class="text-gray-800 dark:text-gray-200">{{ comment.nickname || '匿名用户' }}</strong>
              <time :datetime="String(comment.createTime || '')">{{ formatTime(comment.createTime) }}</time>
            </div>
            <p class="my-2 whitespace-pre-wrap break-words text-sm leading-7 text-gray-600 dark:text-gray-300">
              {{ comment.isDeleted ? '该评论已删除' : comment.content }}
            </p>
            <div v-if="!comment.isDeleted" class="flex gap-3 text-xs text-gray-400">
              <button type="button" class="hover:text-accent" @click="startReply(comment)">回复</button>
              <button v-if="comment.isMine" type="button" class="hover:text-red-500" @click="removeComment(comment)">删除</button>
            </div>
          </div>
        </div>

        <div v-if="comment.replyNum" class="ml-11 mt-3 border-l-2 border-gray-100 pl-4 dark:border-gray-800">
          <button v-if="!replyState[comment.id]?.open" type="button" class="text-xs text-accent hover:underline" @click="loadReplies(comment)">
            查看 {{ comment.replyNum }} 条回复
          </button>
          <template v-else>
            <div v-for="reply in replyState[comment.id].items" :key="reply.id" class="border-b border-gray-100 py-3 last:border-0 dark:border-gray-800">
              <div class="flex items-center gap-2 text-xs text-gray-400">
                <strong class="text-gray-700 dark:text-gray-200">{{ reply.nickname || '匿名用户' }}</strong>
                <time>{{ formatTime(reply.createTime) }}</time>
              </div>
              <p class="mt-1 whitespace-pre-wrap break-words text-sm leading-6 text-gray-600 dark:text-gray-300">{{ reply.content }}</p>
              <div class="mt-1 flex gap-3 text-xs text-gray-400">
                <button type="button" class="hover:text-accent" @click="startReply(reply)">回复</button>
                <button v-if="reply.isMine" type="button" class="hover:text-red-500" @click="removeComment(reply, comment)">删除</button>
              </div>
            </div>
            <button v-if="replyState[comment.id].items.length < replyState[comment.id].total" type="button" class="mr-3 mt-2 text-xs text-accent hover:underline" @click="loadReplies(comment, true)">
              加载更多回复
            </button>
            <button type="button" class="mt-2 text-xs text-gray-400 hover:text-accent" @click="replyState[comment.id].open = false">收起</button>
          </template>
        </div>
      </article>
    </div>

    <div v-if="total > size" class="flex justify-center pt-6">
      <el-pagination v-model:current-page="current" :page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchComments" />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { addComment, deleteComment, getCommentPageList, getCommentReplyPageList } from '~/composables/useFrontendInteraction'
import { useFrontendUserStore } from '~/stores/frontend-user'
import { showMessage } from '~/composables/useUtil'

const props = defineProps<{
  articleId: number | string
  commentCount?: number
}>()
const emit = defineEmits<{
  (event: 'count-change', delta: number): void
}>()

type CommentPage = { items: any[]; total: number; current: number; size: number }
const emptyPage = (): CommentPage => ({ items: [], total: 0, current: 1, size: 10 })
const userStore = useFrontendUserStore()
const draft = ref('')
const comments = ref<any[]>([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const submitting = ref(false)
const replyTarget = ref<any>(null)
const replyState = reactive<Record<string, { open: boolean; loading: boolean; page: number; total: number; items: any[] }>>({})

const { data: initialComments } = await useAsyncData<CommentPage>('article-comments-' + String(props.articleId), async () => {
  try {
    const res: any = await getCommentPageList({ articleId: Number(props.articleId), current: 1, size: 10 })
    return res?.success
      ? { items: res.data || [], total: Number(res.total || 0), current: Number(res.current || 1), size: Number(res.size || 10) }
      : emptyPage()
  } catch {
    return emptyPage()
  }
}, {
  default: emptyPage
})

comments.value = initialComments.value?.items || []
current.value = initialComments.value?.current || 1
size.value = initialComments.value?.size || 10
total.value = initialComments.value?.total || 0

const displayCount = computed(() => props.commentCount ?? total.value)

const initial = (name: string) => String(name || '匿').slice(0, 1).toUpperCase()
const formatTime = (value: string) => value ? String(value).replace('T', ' ').slice(0, 16) : ''

const ensureLogin = () => {
  if (userStore.isLoggedIn) return true
  if (import.meta.client) window.dispatchEvent(new CustomEvent('open-login-dialog'))
  return false
}

const fetchComments = async (page = current.value) => {
  loading.value = true
  try {
    const res: any = await getCommentPageList({ articleId: Number(props.articleId), current: page, size: size.value })
    if (res?.success) {
      comments.value = res.data || []
      current.value = Number(res.current || page)
      size.value = Number(res.size || size.value)
      total.value = Number(res.total || 0)
    }
  } finally {
    loading.value = false
  }
}

const loadReplies = async (comment: any, append = false) => {
  const state = replyState[comment.id] || (replyState[comment.id] = { open: false, loading: false, page: 1, total: Number(comment.replyNum || 0), items: [] })
  if (state.loading) return
  state.loading = true
  const page = append ? state.page + 1 : 1
  try {
    const res: any = await getCommentReplyPageList({ rootId: comment.rootId || comment.id, current: page, size: 10 })
    if (res?.success) {
      state.items = append ? [...state.items, ...(res.data || [])] : (res.data || [])
      state.page = Number(res.current || page)
      state.total = Number(res.total || state.total)
      state.open = true
    }
  } finally {
    state.loading = false
  }
}

const startReply = (comment: any) => {
  if (!ensureLogin()) return
  replyTarget.value = comment
}

const submitComment = async () => {
  if (!ensureLogin() || submitting.value) return
  const content = draft.value.trim()
  if (!content) return
  submitting.value = true
  try {
    const res: any = await addComment(Number(props.articleId), content, replyTarget.value?.id || null)
    if (!res?.success) {
      showMessage(res?.message || '评论发表失败', 'error')
      return
    }
    draft.value = ''
    const root = replyTarget.value
    replyTarget.value = null
    emit('count-change', 1)
    await fetchComments(1)
    if (root) {
      const rootComment = comments.value.find(item => item.id === (root.rootId || root.id))
      if (rootComment) await loadReplies(rootComment)
    }
    showMessage('评论发表成功')
  } finally {
    submitting.value = false
  }
}

const removeComment = async (comment: any, root: any = null) => {
  try {
    await ElMessageBox.confirm('删除后评论内容将不再展示，确定继续吗？', '删除评论', { type: 'warning' })
    const res: any = await deleteComment(comment.id)
    if (!res?.success) {
      showMessage(res?.message || '删除失败', 'error')
      return
    }
    emit('count-change', -1)
    await fetchComments(current.value)
    if (root) {
      const rootComment = comments.value.find(item => item.id === root.id)
      if (rootComment) await loadReplies(rootComment)
    }
    showMessage('评论已删除')
  } catch {
    // 用户取消删除。
  }
}

watch(() => props.articleId, () => {
  replyTarget.value = null
  Object.keys(replyState).forEach(key => delete replyState[key])
  fetchComments(1)
})

onMounted(() => {
  if (!initialComments.value?.items?.length && initialComments.value?.total) fetchComments(1)
})
</script>

<style scoped>
.comment-section {
  margin-top: 52px;
  padding-top: 32px;
  border-top: 1px solid #f0f0f0;
}

.dark .comment-section {
  border-top-color: #222;
}

.comment-avatar {
  width: 38px;
  height: 38px;
  flex: 0 0 38px;
  border-radius: 50%;
  object-fit: cover;
}

.comment-avatar-fallback {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #047857;
  background: #d1fae5;
  font-size: 13px;
  font-weight: 700;
}

.comment-submit {
  min-width: 80px;
  height: 30px;
  color: #fff;
  background: #10b981;
  border: 0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
}

.comment-submit:disabled {
  cursor: not-allowed;
  opacity: .45;
}

@media (max-width: 640px) {
  .comment-avatar {
    width: 32px;
    height: 32px;
    flex-basis: 32px;
  }
}
</style>
