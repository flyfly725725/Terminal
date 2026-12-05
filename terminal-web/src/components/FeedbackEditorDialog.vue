<template>
    <component :is="admin ? ElDialog : CreatorDialog" v-model="visible" :title="admin ? undefined : '提交反馈'"
               :width="admin ? undefined : '920px'" :close-on-press-escape="admin || !submitting" class="feedback-editor-dialog" :show-close="false"
               :close-on-click-modal="false" destroy-on-close @closed="resetForm">
        <template #header>
            <div class="feedback-dialog-header">
                <div>
                    <h3>提交反馈</h3>
                    <p v-if="admin">告诉我们你的问题、建议或使用体验</p>
                </div>
                <ButtonBase v-if="!admin" variant="ghost" size="icon" aria-label="关闭反馈编辑器"
                            :disabled="submitting" @click="close"><X :size="18" /></ButtonBase>
                <el-button v-else text circle aria-label="关闭反馈编辑器" :disabled="submitting" @click="close">
                    <el-icon><Close /></el-icon>
                </el-button>
            </div>
        </template>

        <form v-if="!admin" novalidate class="creator-feedback-form" @submit.prevent="submit">
            <div class="creator-feedback-field">
                <Input v-model="form.title" label="标题" maxlength="120" placeholder="请输入反馈标题"
                       :disabled="submitting" :error="creatorErrors.title" class="w-full"
                       @update:model-value="creatorErrors.title = ''" />
            </div>
            <div class="creator-feedback-field">
                <span class="creator-field-label">内容</span>
                <MdEditor v-if="visible" v-model="form.content" editor-id="creatorFeedbackEditor"
                          class="feedback-editor-content" :theme="isDark ? 'dark' : 'light'"
                          @update:model-value="creatorErrors.content = ''" />
                <p v-if="creatorErrors.content" class="creator-feedback-error" role="alert">
                    {{ creatorErrors.content }}
                </p>
            </div>
        </form>
        <el-form v-else ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item label="标题" prop="title">
                <el-input v-model="form.title" maxlength="120" show-word-limit clearable
                          placeholder="请简要描述反馈主题" />
            </el-form-item>
            <el-form-item label="内容" prop="content" class="feedback-content-field">
                <MdEditor v-if="visible" v-model="form.content" editor-id="creatorFeedbackEditor"
                          class="feedback-editor-content" :theme="isDark ? 'dark' : 'light'" />
            </el-form-item>
        </el-form>

        <template #footer>
            <div class="feedback-dialog-footer">
                <ButtonBase v-if="!admin" variant="outline" :disabled="submitting" @click="close">取消</ButtonBase>
                <el-button v-else :disabled="submitting" @click="close">取消</el-button>
                <ButtonBase v-if="!admin" :disabled="submitting" @click="submit">
                    {{ submitting ? '提交中' : '提交反馈' }}
                </ButtonBase>
                <el-button v-else type="primary" :loading="submitting" @click="submit">提交反馈</el-button>
            </div>
        </template>
    </component>
</template>

<script setup>
import { defineAsyncComponent, inject, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { Close } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { addCreatorFeedback } from '@/api/creator/feedback'
import { addAdminFeedback } from '@/api/admin/feedback'
import { showMessage as elementMessage } from '@/composables/util'
import { ButtonBase, Input } from 'beui-vue'
import { ElDialog } from 'element-plus'
import { X } from 'lucide-vue-next'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
const isDark = useDark()
const props = defineProps({ admin: { type: Boolean, default: false } })
const emit = defineEmits(['saved'])
const showMessage = props.admin ? elementMessage : inject('showFrontendToast', elementMessage)
const visible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ title: '', content: '' })
const creatorErrors = reactive({ title: '', content: '' })
const rules = {
    title: [
        { required: true, message: '请输入反馈标题', trigger: 'blur' },
        { max: 120, message: '反馈标题不能超过120个字符', trigger: 'blur' }
    ],
    content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

/**
 * 清理上一次反馈编辑内容，保证每次打开都是新的提交。
 */
function resetForm() {
    Object.assign(form, { title: '', content: '' })
    Object.assign(creatorErrors, { title: '', content: '' })
    formRef.value?.clearValidate()
}

/**
 * 在创作者 BeUI 表单中校验反馈标题与正文内容。
 */
function validateCreatorForm() {
    const title = form.title.trim()
    if (!title) {
        creatorErrors.title = '请输入反馈标题'
    } else if (title.length > 120) {
        creatorErrors.title = '反馈标题不能超过120个字符'
    } else {
        creatorErrors.title = ''
    }
    creatorErrors.content = form.content.trim() ? '' : '请输入反馈内容'
    return !creatorErrors.title && !creatorErrors.content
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
    if (submitting.value) return
    const valid = props.admin
        ? await formRef.value?.validate().catch(() => false)
        : validateCreatorForm()
    if (!valid) return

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
:global(.feedback-editor-dialog) {
    width: min(920px, calc(100vw - 32px));
    margin-top: 6vh;
}
:global(.feedback-editor-dialog .el-dialog__header) { padding: 18px 22px 14px; margin-right: 0; }
:global(.feedback-editor-dialog .el-dialog__body) { padding: 4px 22px 10px; }
:global(.feedback-editor-dialog .el-dialog__footer) { padding: 12px 22px 18px; }
.feedback-dialog-header { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; }
.feedback-dialog-header h3 { margin: 0; color: var(--el-text-color-primary); font-size: 18px; font-weight: 600; }
.feedback-dialog-header p { margin: 5px 0 0; color: var(--el-text-color-secondary); font-size: 12px; }
.feedback-content-field :deep(.el-form-item__content) { display: block; line-height: normal; }
.feedback-editor-content { width: 100%; height: 52vh; min-height: 360px; border: 1px solid var(--el-border-color); }
.feedback-editor-content:focus-within { border-color: var(--el-color-primary); }
.feedback-dialog-footer { display: flex; justify-content: flex-end; gap: 8px; }
.feedback-dialog-footer :deep(.el-button + .el-button) { margin-left: 0; }
@media (max-width: 640px) {
    :global(.feedback-editor-dialog) { width: calc(100vw - 20px); margin-top: 5vh; }
    :global(.feedback-editor-dialog .el-dialog__header),
    :global(.feedback-editor-dialog .el-dialog__body),
    :global(.feedback-editor-dialog .el-dialog__footer) { padding-left: 14px; padding-right: 14px; }
    .feedback-editor-content { height: 56vh; min-height: 320px; }
}
.creator-dialog-content .feedback-dialog-header { margin-bottom: 16px; }
.creator-dialog-content .feedback-editor-content { border-color: var(--beui-border); border-radius: 10px; overflow: hidden; }
.creator-feedback-form { display: grid; gap: 16px; }
.creator-feedback-field { min-width: 0; }
.creator-feedback-error { margin: 6px 0 0; color: var(--beui-destructive); font-size: 12px; line-height: 1.5; }
.creator-dialog-content .feedback-dialog-footer { margin-top: 16px; }
</style>
