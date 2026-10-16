<template>
    <el-dialog v-model="visible" class="feedback-editor-dialog" :show-close="false"
               :close-on-click-modal="false" destroy-on-close @closed="resetForm">
        <template #header>
            <div class="feedback-dialog-header">
                <div>
                    <h3>提交反馈</h3>
                    <p>告诉我们你的问题、建议或使用体验</p>
                </div>
                <el-button text circle aria-label="关闭反馈编辑器" :disabled="submitting" @click="close">
                    <el-icon><Close /></el-icon>
                </el-button>
            </div>
        </template>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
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
                <el-button :disabled="submitting" @click="close">取消</el-button>
                <el-button type="primary" :loading="submitting" @click="submit">提交反馈</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
import { defineAsyncComponent, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { Close } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { addCreatorFeedback } from '@/api/creator/feedback'
import { addAdminFeedback } from '@/api/admin/feedback'
import { showMessage } from '@/composables/util'

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
const isDark = useDark()
const props = defineProps({ admin: { type: Boolean, default: false } })
const emit = defineEmits(['saved'])
const visible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ title: '', content: '' })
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
    formRef.value?.clearValidate()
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
    const valid = await formRef.value?.validate().catch(() => false)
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
</style>
