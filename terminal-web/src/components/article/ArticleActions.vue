<template>
    <div class="article-action-buttons">
        <LikeButton
            :class="{ 'article-like-initial': !hasChangedLike }"
            :liked="liked"
            :count="likeCountWithoutViewer"
            :disabled="loading"
            :labels="{ like: liked ? '取消点赞' : '点赞' }"
            @click="$emit('like-click', $event)"
            @update:liked="$emit('like')"
        />
        <BookmarkButton
            :saved="saved"
            :disabled="loading"
            :aria-label="saved ? '取消收藏' : '收藏'"
            :labels="{ save: favoriteLabel, saved: favoriteLabel }"
            @update:saved="$emit('favorite')"
        />
        <ButtonBase
            v-if="!hideComment"
            size="sm"
            variant="ghost"
            aria-label="查看评论"
            @click="$emit('comment')"
        >
            <AgentIcon name="MessageSquareText" :size="16" aria-hidden="true" />
            <span>{{ commentCount.toLocaleString('zh-CN') }}</span>
        </ButtonBase>
        <CopyButton
            :key="copyButtonKey"
            :value="shareValue"
            :labels="{ copy: '', copied: '已复制' }"
            :timeout="copyTimeout"
            aria-label="复制分享内容"
            show-label
            @click="handleCopyClick"
            @copy="handleCopyComplete"
            @pointerleave="resetCopyOnLeave"
        />
    </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { AgentIcon, BookmarkButton, ButtonBase, CopyButton, LikeButton } from 'beui-vue'

const props = defineProps({
    liked: Boolean,
    saved: Boolean,
    loading: Boolean,
    hideComment: Boolean,
    likeCount: { type: Number, default: 0 },
    favoriteCount: { type: Number, default: 0 },
    commentCount: { type: Number, default: 0 },
    shareValue: { type: Function, required: true }
})

const emit = defineEmits(['like-click', 'like', 'favorite', 'comment', 'copy-click'])
const hasChangedLike = ref(false)
const copyButtonKey = ref(0)
const copyTimeout = ref(1600)
let mouseCopyButton = null

const likeCountWithoutViewer = computed(() => Math.max(0, props.likeCount - Number(props.liked)))
const favoriteLabel = computed(() => props.favoriteCount.toLocaleString('zh-CN'))

watch(() => props.liked, () => {
    hasChangedLike.value = true
})

/**
 * 鼠标复制的反馈由移出按钮收起，触屏和键盘沿用组件默认时长。
 */
function handleCopyClick(event) {
    mouseCopyButton = event.pointerType === 'mouse' ? event.currentTarget : null
    copyTimeout.value = mouseCopyButton ? 2_147_483_647 : 1600
    emit('copy-click', event)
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
    if (event.pointerType === 'mouse' && event.currentTarget.hasAttribute('data-copied')) {
        copyButtonKey.value++
    }
}
</script>

<style scoped>
.article-action-buttons :deep(.article-like-initial .be-like-heart) {
    transform: none !important;
}

.article-action-buttons :deep(.be-bookmark-button) {
    border: 0;
    background: transparent;
}

.article-action-buttons :deep(.be-copy-button) {
    border: 0;
}

.article-action-buttons :deep(.be-copy-button:not([data-copied]) .be-copy-button-label) {
    display: none;
}
</style>
