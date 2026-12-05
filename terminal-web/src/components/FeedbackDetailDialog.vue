<template>
    <component :is="beui ? CreatorDialog : ElDialog" v-model="visible" :title="beui ? '反馈详情' : undefined"
               :width="beui ? '760px' : undefined" class="feedback-detail-dialog" :show-close="false"
               :close-on-click-modal="false" destroy-on-close>
        <template #header>
            <div class="feedback-detail-header">
                <div class="feedback-detail-heading">
                    <span v-if="!beui" class="feedback-detail-kicker">反馈详情</span>
                    <h3>{{ feedback?.title || '反馈详情' }}</h3>
                </div>
                <div class="feedback-detail-header-actions">
                    <span v-if="feedback && beui" class="creator-feedback-status" :data-status="statusType(feedback.status)">
                        {{ statusText(feedback.status) }}
                    </span>
                    <el-tag v-else-if="feedback" :type="statusType(feedback.status)" size="small">
                        {{ statusText(feedback.status) }}
                    </el-tag>
                    <ButtonBase v-if="beui" variant="ghost" size="icon" aria-label="关闭反馈详情"
                                @click="visible = false"><X :size="18" /></ButtonBase>
                    <el-button v-else text circle aria-label="关闭反馈详情" @click="visible = false">
                        <el-icon><Close /></el-icon>
                    </el-button>
                </div>
            </div>
        </template>

        <div v-loading="loading && !beui" class="feedback-detail-body" :aria-busy="loading">
            <template v-if="feedback">
                <div class="feedback-detail-meta">
                    <span>提交人：{{ feedback.submitterNickname || '用户已删除' }}</span>
                    <span>提交时间：{{ formatTime(feedback.createTime) }}</span>
                    <span v-if="feedback.handlerNickname && feedback.handlerNickname !== '用户已删除'">
                        处理人：{{ feedback.handlerNickname }}
                    </span>
                </div>
                <div class="feedback-detail-divider" aria-hidden="true"></div>
                <div class="feedback-markdown">
                    <MdPreview :model-value="feedback.content || ''" :theme="isDark ? 'dark' : 'light'"
                               preview-theme="github" />
                </div>
            </template>
            <div v-else class="feedback-detail-empty">
                <Loader v-if="beui && loading" variant="comet" aria-label="正在加载反馈内容" />
                <span v-else>{{ loading ? '正在加载反馈内容' : '暂无反馈内容' }}</span>
            </div>
        </div>

        <template #footer>
            <div class="feedback-detail-footer">
                <ButtonBase v-if="beui && feedback?.canDelete" variant="outline" class="creator-danger"
                            @click="$emit('delete', feedback)">删除反馈</ButtonBase>
                <el-button v-else-if="feedback?.canDelete" type="danger" plain @click="$emit('delete', feedback)">
                    删除反馈
                </el-button>
                <ButtonBase v-if="beui" variant="outline" @click="visible = false">关闭</ButtonBase>
                <el-button v-else @click="visible = false">关闭</el-button>
            </div>
        </template>
    </component>
</template>

<script setup>
import { computed, defineAsyncComponent } from 'vue'
import { Close } from '@element-plus/icons-vue'
import { ButtonBase, Loader } from 'beui-vue'
import { ElDialog } from 'element-plus'
import { X } from 'lucide-vue-next'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import { useDark } from '@vueuse/core'
import 'md-editor-v3/lib/style.css'

const MdPreview = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdPreview))
const props = defineProps({
    beui: Boolean,
    modelValue: { type: Boolean, default: false },
    feedback: { type: Object, default: null },
    loading: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'delete'])
const isDark = useDark()
const visible = computed({
    get: () => props.modelValue,
    set: (value) => emit('update:modelValue', value)
})

/**
 * 将对话框日期格式化为列表可读的时间文本。
 */
function formatTime(value) {
    return value ? String(value).replace('T', ' ').slice(0, 16) : '-'
}

/**
 * 获取反馈状态显示名称。
 */
function statusText(status) {
    return ({ 1: '待处理', 2: '处理中', 3: '已完成', 4: '已关闭' })[status] || '未知状态'
}

/**
 * 获取 Element Plus 反馈状态标签样式。
 */
function statusType(status) {
    return ({ 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' })[status] || 'info'
}
</script>

<style scoped>
:global(.feedback-detail-dialog) { width: min(760px, calc(100vw - 32px)); }
:global(.feedback-detail-dialog .el-dialog__header) { padding: 18px 22px 14px; margin-right: 0; }
:global(.feedback-detail-dialog .el-dialog__body) { padding: 0 22px; }
:global(.feedback-detail-dialog .el-dialog__footer) { padding: 12px 22px 18px; }
.feedback-detail-header { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; }
.feedback-detail-heading { min-width: 0; }
.feedback-detail-kicker { display: block; margin-bottom: 5px; color: #059669; font-size: 11px; letter-spacing: .08em; }
:global(.dark .feedback-detail-kicker) { color: #6ee7b7; }
.feedback-detail-heading h3 {
    margin: 0;
    overflow: hidden;
    color: var(--el-text-color-primary);
    font-size: 18px;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
}
.feedback-detail-header-actions { display: flex; flex: 0 0 auto; align-items: center; gap: 8px; }
.feedback-detail-body {
    min-height: 280px;
    max-height: min(62vh, 620px);
    overflow-y: auto;
}
.feedback-detail-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 8px 18px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
    line-height: 1.7;
}
.feedback-detail-divider { height: 1px; margin: 14px 0 18px; background: var(--el-border-color-lighter); }
.feedback-markdown { min-height: 160px; overflow-wrap: anywhere; }
.feedback-markdown :deep(.md-editor-preview) { padding: 0; background: transparent; }
.feedback-detail-empty {
    display: flex;
    min-height: 280px;
    align-items: center;
    justify-content: center;
    color: var(--el-text-color-secondary);
    font-size: 13px;
}
.feedback-detail-footer { display: flex; justify-content: flex-end; gap: 8px; }
.feedback-detail-footer :deep(.el-button + .el-button) { margin-left: 0; }
@media (max-width: 640px) {
    :global(.feedback-detail-dialog) { width: calc(100vw - 20px); }
    :global(.feedback-detail-dialog .el-dialog__header),
    :global(.feedback-detail-dialog .el-dialog__body),
    :global(.feedback-detail-dialog .el-dialog__footer) { padding-left: 14px; padding-right: 14px; }
    .feedback-detail-body { max-height: 64vh; }
    .feedback-detail-heading h3 { max-width: 55vw; }
}
.creator-feedback-status { border-radius: 999px; padding: 4px 8px; background: var(--beui-card); color: var(--beui-muted-foreground); font-size: 12px; }
.creator-feedback-status[data-status="success"] { color: var(--beui-success); }
.creator-feedback-status[data-status="warning"] { color: var(--beui-warning-text); }
.creator-dialog-content .feedback-detail-header { margin-bottom: 12px; }
.creator-dialog-content .feedback-detail-footer { margin-top: 12px; }
.creator-dialog-content .feedback-markdown { isolation: isolate; }
</style>
