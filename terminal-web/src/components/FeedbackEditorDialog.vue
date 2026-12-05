<template>
    <CreatorDialog v-model="visible" title="提交反馈" width="min(920px, calc(100vw - 32px))"
                   :close-on-press-escape="!submitting" :show-close="false"
                   :close-on-click-modal="false" @closed="resetForm">
        <template #header>
            <div class="feedback-dialog-header">
                <div>
                    <h3>提交反馈</h3>
                    <p v-if="admin">告诉我们你的问题、建议或使用体验</p>
                </div>
                <ButtonBase variant="ghost" size="icon" aria-label="关闭反馈编辑器"
                            :disabled="submitting" @click="close">
                    <X :size="18" aria-hidden="true" />
                </ButtonBase>
            </div>
        </template>

        <form novalidate class="creator-feedback-form" @submit.prevent="submit">
            <div class="creator-feedback-field">
                <Input v-model="form.title" label="标题" maxlength="120" placeholder="请输入反馈标题"
                       :disabled="submitting" :error="errors.title" class="w-full"
                       @update:model-value="errors.title = ''" />
            </div>
            <div class="creator-feedback-field">
                <span class="feedback-field-label">内容</span>
                <MdEditor v-if="visible" v-model="form.content" editor-id="creatorFeedbackEditor"
                          class="feedback-editor-content" :theme="isDark ? 'dark' : 'light'"
                          @update:model-value="errors.content = ''" />
                <p v-if="errors.content" class="creator-feedback-error" role="alert">
                    {{ errors.content }}
                </p>
            </div>
        </form>

        <template #footer>
            <div class="feedback-dialog-footer">
                <ButtonBase type="button" variant="outline" :disabled="submitting" @click="close">取消</ButtonBase>
                <ButtonBase type="button" :disabled="submitting" @click="submit">
                    {{ submitting ? '提交中...' : '提交反馈' }}
                </ButtonBase>
            </div>
        </template>
    </CreatorDialog>
</template>

<script setup>
import { defineAsyncComponent, inject, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { ButtonBase, Input } from 'beui-vue'
import { X } from 'lucide-vue-next'
import 'md-editor-v3/lib/style.css'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import { addCreatorFeedback } from '@/api/creator/feedback'
import { addAdminFeedback } from '@/api/admin/feedback'
import { showMessage as defaultShowMessage } from '@/composables/util'

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
const isDark = useDark()
const props = defineProps({ admin: { type: Boolean, default: false } })
const emit = defineEmits(['saved'])
const showMessage = inject('showFrontendToast', defaultShowMessage)

const visible = ref(false)
const submitting = ref(false)
const form = reactive({ title: '', content: '' })
const errors = reactive({ title: '', content: '' })

/**
 * 清理上一次反馈编辑内容，保证每次打开都是新的提交。
 */
function resetForm() {
    Object.assign(form, { title: '', content: '' })
    Object.assign(errors, { title: '', content: '' })
}

/**
 * 校验反馈标题与正文内容是否满足提交要求。
 */
function validateForm() {
    const title = form.title.trim()
    if (!title) {
        errors.title = '请输入反馈标题'
    } else if (title.length > 120) {
        errors.title = '反馈标题不能超过 120 个字符'
    } else {
        errors.title = ''
    }
    errors.content = form.content.trim() ? '' : '请输入反馈内容'
    return !errors.title && !errors.content
}

/**
 * 打开反馈编辑器并清空旧内容。
 */
function open() {
    resetForm()
    visible.value = true
}

/**
 * 关闭反馈编辑器。
 */
function close() {
    if (!submitting.value) visible.value = false
}

/**
 * 校验并提交 Markdown 反馈。
 */
async function submit() {
    if (submitting.value || !validateForm()) return
    submitting.value = true
    try {
        const result = await (props.admin ? addAdminFeedback({ ...form }) : addCreatorFeedback({ ...form }))
        if (!result.success) return
        showMessage('反馈提交成功')
        visible.value = false
        emit('saved')
    } finally {
        submitting.value = false
    }
}

defineExpose({ open })
</script>

<style scoped>
.feedback-dialog-header {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 16px;
}

.feedback-dialog-header h3 {
    margin: 0;
    color: var(--beui-foreground);
    font-size: 18px;
    font-weight: 600;
}

.feedback-dialog-header p {
    margin: 4px 0 0;
    color: var(--beui-muted-foreground);
    font-size: 12px;
}

.creator-feedback-form {
    display: grid;
    gap: 16px;
}

.creator-feedback-field {
    min-width: 0;
}

.feedback-field-label {
    display: block;
    margin: 0 0 6px;
    font-size: 13px;
    font-weight: 600;
    color: var(--beui-foreground);
}

.feedback-editor-content {
    width: 100%;
    height: 52vh;
    min-height: 360px;
    border: 1px solid var(--beui-border);
    border-radius: 10px;
    overflow: hidden;
}

.feedback-editor-content:focus-within {
    border-color: var(--beui-ring);
}

.creator-feedback-error {
    margin: 6px 0 0;
    color: var(--beui-destructive);
    font-size: 12px;
    line-height: 1.5;
}

.feedback-dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 16px;
}

@media (max-width: 640px) {
    .feedback-editor-content {
        height: 56vh;
        min-height: 320px;
    }
}
</style>
