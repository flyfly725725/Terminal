<template>
    <el-dialog v-model="visible" class="memory-workspace-dialog" :fullscreen="true"
               :show-close="false" :close-on-press-escape="false">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="memory-workspace-form">
            <div class="memory-workspace">
                <div class="memory-workspace-main">
                    <el-form-item prop="title" class="memory-title-field">
                        <el-input v-model="form.title" aria-label="碎记标题" placeholder="请输入碎记标题"
                                  maxlength="100" show-word-limit />
                    </el-form-item>
                    <el-form-item prop="content" class="memory-content-field">
                        <MarkdownEditorWithGallery v-if="visible" v-model="form.content"
                                  :editor-id="`${scope}MemoryEditor`"
                                  class="memory-markdown-editor" :theme="isDark ? 'dark' : 'light'"
                                  @onUploadImg="uploadImages" />
                    </el-form-item>
                </div>
                <aside class="memory-workspace-settings">
                    <div class="memory-settings-header">
                        <h5>{{ isEditing ? '编辑碎记' : '写碎记' }}</h5>
                        <el-tooltip content="返回" placement="bottom">
                            <el-button text circle aria-label="返回" :disabled="submitting" @click="visible = false">
                                <el-icon><ArrowLeft /></el-icon>返回
                            </el-button>
                        </el-tooltip>
                    </div>
                    <div class="memory-settings-content">
                        <el-form-item label="类型" prop="type">
                            <el-select v-model="form.type" placeholder="请选择类型" class="w-full">
                                <el-option label="人间碎记" :value="1" />
                                <el-option label="厨神记" :value="2" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="记录时间" prop="recordTime">
                            <el-date-picker v-model="form.recordTime" type="date" value-format="YYYY-MM-DD"
                                            placeholder="请选择记录时间" class="!w-full" />
                        </el-form-item>
                    </div>
                    <div class="memory-settings-footer">
                        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
                    </div>
                </aside>
            </div>
        </el-form>
    </el-dialog>
</template>

<script setup>
import { defineAsyncComponent, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { ArrowLeft } from '@element-plus/icons-vue'
import { uploadFile } from '@/api/admin/file'
import { showMessage } from '@/composables/util'
import { addMemory, getMemoryDetail, updateMemory } from '@/api/admin/memory'
import { addCreatorMemory, getCreatorMemoryDetail, updateCreatorMemory } from '@/api/creator/memory'

const MarkdownEditorWithGallery = defineAsyncComponent(() => import('@/components/MarkdownEditorWithGallery.vue'))
const isDark = useDark()
const props = defineProps({
    scope: { type: String, required: true, validator: value => ['admin', 'creator'].includes(value) }
})
const emit = defineEmits(['saved'])
const api = props.scope === 'admin'
    ? { detail: getMemoryDetail, add: addMemory, update: updateMemory }
    : { detail: getCreatorMemoryDetail, add: addCreatorMemory, update: updateCreatorMemory }
const visible = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, title: '', content: '', type: 1, recordTime: '' })
const rules = {
    title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
    content: [{ required: true, message: '内容不能为空', trigger: 'blur' }],
    type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
    recordTime: [{ required: true, message: '记录时间不能为空', trigger: 'change' }]
}

/**
 * 根据当前筛选类型初始化新的碎记，记录日期默认为今天。
 */
function openCreate(type = 1) {
    const today = new Date()
    const recordTime = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
    isEditing.value = false
    Object.assign(form, { id: null, title: '', content: '', type: type || 1, recordTime })
    formRef.value?.clearValidate()
    visible.value = true
}

/**
 * 从当前权限范围读取碎记详情并进入编辑状态。
 */
async function openEdit(id) {
    const result = await api.detail(id)
    if (!result.success) return
    isEditing.value = true
    Object.assign(form, {
        id: result.data.id,
        title: result.data.title || '',
        content: result.data.content || '',
        type: result.data.type || 1,
        recordTime: result.data.recordTime || ''
    })
    formRef.value?.clearValidate()
    visible.value = true
}

/**
 * 将 Markdown 编辑器中的图片上传并回填可访问地址。
 */
async function uploadImages(files, callback) {
    const results = await Promise.all(files.map(file => {
        const data = new FormData()
        data.append('file', file)
        return uploadFile(data)
    }))
    const urls = results.filter(result => result.success).map(result => result.data.url)
    if (urls.length) callback(urls)
}

/**
 * 校验并按管理员或创作者接口保存当前碎记。
 */
async function submit() {
    if (submitting.value) return
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return
    submitting.value = true
    try {
        const result = await (isEditing.value ? api.update(form) : api.add(form))
        if (!result.success) return
        showMessage(isEditing.value ? '更新成功' : '新增成功')
        visible.value = false
        emit('saved')
    } finally {
        submitting.value = false
    }
}

defineExpose({ openCreate, openEdit })
</script>

<style scoped>
:global(.memory-workspace-dialog) { display: flex; flex-direction: column; overflow: hidden; }
:global(.memory-workspace-dialog .el-dialog__header) { display: none; }
:global(.memory-workspace-dialog .el-dialog__body) { flex: 1; min-height: 0; padding: 0; }
.memory-workspace-form, .memory-workspace, .memory-workspace-main { height: 100%; min-height: 0; }
.memory-workspace { display: grid; grid-template-columns: minmax(0, 1fr) clamp(320px, 28vw, 400px); }
.memory-workspace-main { display: flex; min-width: 0; flex-direction: column; padding: 18px 20px 20px; }
.memory-title-field { flex: none; margin-bottom: 0; padding: 8px 16px; border: 1px solid var(--el-border-color);
    border-bottom: 0; border-radius: 4px 4px 0 0; background: var(--el-bg-color); }
.memory-title-field:focus-within { border-color: var(--el-color-primary-light-5); }
.memory-title-field :deep(.el-input__wrapper) { padding: 0; box-shadow: none; }
.memory-title-field :deep(.el-input__inner) { height: 40px; font-size: 19px; font-weight: 500; }
.memory-title-field :deep(.el-form-item__error) { position: static; padding-top: 4px; }
.memory-content-field { display: flex; flex: 1; min-height: 0; margin-bottom: 0; }
.memory-content-field :deep(.el-form-item__content) {
    align-items: stretch;
    flex-wrap: nowrap;
    min-height: 0;
    line-height: normal;
}
.memory-markdown-editor {
    width: 100%;
    height: 100%;
    min-height: 0;
    border: 1px solid var(--el-border-color);
    border-radius: 0 0 4px 4px;
}
.memory-workspace-settings { display: flex; min-width: 0; min-height: 0; flex-direction: column;
    border-left: 1px solid var(--el-border-color-light); background: var(--el-fill-color-light); }
.memory-settings-header { display: flex; flex: none; align-items: center; justify-content: space-between;
    padding: 16px 24px; border-bottom: 1px solid var(--el-border-color-light); }
.memory-settings-header h5 { margin: 0; color: var(--el-text-color-primary); font-size: 15px; font-weight: 600; }
.memory-settings-content { flex: 1; min-height: 0; overflow-y: auto; padding: 24px; }
.memory-settings-content :deep(.el-form-item) { margin-bottom: 24px; }
.memory-settings-content :deep(.el-form-item__label) { font-weight: 500; }
.memory-settings-footer { display: flex; flex: none; padding: 16px 24px; border-top: 1px solid var(--el-border-color-light);
    background: var(--el-bg-color); }
.memory-settings-footer :deep(.el-button) { width: 100%; }
@media (max-width: 900px) {
    :global(.memory-workspace-dialog .el-dialog__body) { overflow-y: auto; }
    .memory-workspace-form, .memory-workspace, .memory-workspace-main { height: auto; }
    .memory-workspace { display: flex; flex-direction: column; }
    .memory-workspace-main { padding: 16px; }
    .memory-content-field { flex: none; }
    .memory-content-field :deep(.el-form-item__content) { height: 55vh; min-height: 320px; }
    .memory-workspace-settings { border-left: 0; border-top: 1px solid var(--el-border-color-light); }
    .memory-settings-content { overflow: visible; padding: 20px 16px; }
    .memory-settings-header, .memory-settings-footer { padding: 12px 16px; }
}
@media (max-width: 480px) {
    .memory-workspace-main { padding: 12px; }
    .memory-settings-content { padding: 20px 12px; }
    .memory-settings-header, .memory-settings-footer { padding: 12px; }
}
</style>
