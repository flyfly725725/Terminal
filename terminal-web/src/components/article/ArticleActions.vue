<template>
    <div class="article-action-buttons">
        <LikeButton
            class="article-action-with-count"
            :class="{ 'article-like-initial': !hasChangedLike }"
            :liked="liked"
            :count="likeCountWithoutViewer"
            :disabled="loading"
            :labels="{ like: liked ? '取消点赞' : '点赞' }"
            @click="$emit('like-click', $event)"
            @update:liked="$emit('like')"
        />
        <BookmarkButton
            class="article-action-with-count"
            :saved="saved"
            :disabled="loading"
            :aria-label="saved ? '取消收藏' : '收藏'"
            :labels="{ save: favoriteLabel, saved: favoriteLabel }"
            @update:saved="$emit('favorite')"
        />
        <ButtonBase
            v-if="!hideComment"
            class="article-action-with-count"
            size="sm"
            variant="ghost"
            aria-label="查看评论"
            @click="$emit('comment')"
        >
            <AgentIcon name="MessageSquareText" :size="16" aria-hidden="true" />
            <span>{{ commentCount.toLocaleString('zh-CN') }}</span>
        </ButtonBase>
        <CopyButton
            v-if="hasClipboard"
            :key="copyButtonKey"
            :value="shareValue"
            :labels="{ copy: '复制分享内容', copied: '链接复制成功' }"
            :timeout="copyTimeout"
            :show-label="false"
            @click="handleCopyClick"
            @copy="handleCopyComplete"
            @pointerleave="resetCopyOnLeave"
        />
        <ButtonBase v-else size="sm" variant="ghost" aria-label="复制分享内容"
                    @click="copyWithSelection" @pointerleave="resetCopyOnLeave">
            <Transition name="article-copy-icon" mode="out-in">
                <AgentIcon :key="legacyCopied" :name="legacyCopied ? 'Check' : 'Copy'" :size="16" aria-hidden="true" />
            </Transition>
            <span class="sr-only" aria-live="polite">{{ legacyCopied ? '链接复制成功' : '' }}</span>
        </ButtonBase>
        <ButtonBase
            v-if="canEdit"
            size="sm"
            variant="ghost"
            aria-label="编辑文章"
            title="编辑文章"
            :disabled="editLoading"
            @click="$emit('edit')"
        >
            <AgentIcon name="SquarePen" :size="16" aria-hidden="true" />
        </ButtonBase>
    </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { AgentIcon, BookmarkButton, ButtonBase, CopyButton, LikeButton } from 'beui-vue'

const props = defineProps({
    liked: Boolean,
    saved: Boolean,
    loading: Boolean,
    hideComment: Boolean,
    canEdit: Boolean,
    editLoading: Boolean,
    likeCount: { type: Number, default: 0 },
    favoriteCount: { type: Number, default: 0 },
    commentCount: { type: Number, default: 0 },
    shareValue: { type: Function, required: true }
})

const emit = defineEmits(['like-click', 'like', 'favorite', 'comment', 'copy-error', 'edit'])
const hasChangedLike = ref(false)
const copyButtonKey = ref(0)
const copyTimeout = ref(1600)
const legacyCopied = ref(false)
const hasClipboard = typeof navigator !== 'undefined' && typeof navigator.clipboard?.writeText === 'function'
let mouseCopyButton = null
let legacyCopyTimer

const likeCountWithoutViewer = computed(() => Math.max(0, props.likeCount - Number(props.liked)))
const favoriteLabel = computed(() => props.favoriteCount.toLocaleString('zh-CN'))

watch(() => props.liked, () => {
    hasChangedLike.value = true
})

onBeforeUnmount(() => clearTimeout(legacyCopyTimer))

/**
 * 缺少 Clipboard API 时沿用选区复制，并通过勾号反馈成功。
 */
function copyWithSelection(event) {
    const textarea = document.createElement('textarea')
    textarea.value = props.shareValue()
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    try {
        textarea.select()
        if (!document.execCommand('copy')) throw new Error('复制失败')
        clearTimeout(legacyCopyTimer)
        legacyCopied.value = true
        if (event.pointerType !== 'mouse') {
            legacyCopyTimer = setTimeout(() => { legacyCopied.value = false }, 1600)
        }
    } catch {
        emit('copy-error')
    } finally {
        textarea.remove()
        event.currentTarget?.focus({ preventScroll: true })
    }
}

/**
 * 鼠标复制的反馈由移出按钮收起，触屏和键盘沿用组件默认时长。
 */
function handleCopyClick(event) {
    mouseCopyButton = event.pointerType === 'mouse' ? event.currentTarget : null
    copyTimeout.value = mouseCopyButton ? 2_147_483_647 : 1600
}

/**
 * 复制完成前鼠标已移出时，丢弃这次鼠标操作的按钮反馈。
 */
function handleCopyComplete() {
    if (mouseCopyButton && !mouseCopyButton.matches(':hover')) copyButtonKey.value++
}

/**
 * 鼠标移出后将复制按钮恢复成图标状态。
 */
function resetCopyOnLeave(event) {
    if (event.pointerType !== 'mouse') return
    if (event.currentTarget.hasAttribute('data-copied')) copyButtonKey.value++
    legacyCopied.value = false
}
</script>

<style scoped>
.article-action-buttons {
    --article-action-icon-size: 1.25rem;
}

.article-action-buttons :deep(button) {
    min-width: 2.75rem;
    min-height: 2.75rem;
    flex-shrink: 0;
    justify-content: center;
    padding-inline: 4px;
    white-space: nowrap;
}

.article-action-buttons :deep(button.article-action-with-count) {
    height: auto;
    flex-direction: column;
    gap: 3px;
    padding-block: 3px;
    font-size: 0.75rem;
    line-height: 1rem;
    font-variant-numeric: tabular-nums;
}

.article-action-buttons :deep(button svg),
.article-action-buttons :deep(.be-like-icon),
.article-action-buttons :deep(.be-like-heart),
.article-action-buttons :deep(.be-copy-button-icon) {
    width: var(--article-action-icon-size);
    height: var(--article-action-icon-size);
    flex-shrink: 0;
}

.article-action-buttons :deep(.article-like-initial .be-like-heart) {
    transform: none !important;
}

.article-action-buttons :deep(.be-bookmark-button) {
    border: 0;
    background: transparent;
}

.article-action-buttons :deep(.be-bookmark-button-label) {
    padding: 0;
}

.article-action-buttons :deep(.be-copy-button) {
    border: 0;
}

@media (prefers-reduced-motion: no-preference) {
    .article-copy-icon-enter-active,
    .article-copy-icon-leave-active {
        transition: opacity 120ms ease, transform 120ms ease;
    }

    .article-copy-icon-enter-from,
    .article-copy-icon-leave-to {
        opacity: 0;
        transform: scale(0.8);
    }
}
</style>
