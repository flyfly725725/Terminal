<template>
    <component :is="usesBeui ? CreatorDialog : ElDialog" v-model="visible" class="memory-workspace-dialog"
               :fullscreen="true" :title="isEditing ? '编辑碎记' : '写碎记'"
               :show-close="false" :close-on-press-escape="false">
        <component :is="usesBeui ? 'form' : ElForm" ref="formRef" class="memory-workspace-form"
                   v-bind="usesBeui ? { novalidate: true } : { model: form, rules, labelPosition: 'top' }"
                   @submit.prevent>
            <div class="memory-workspace" :class="{ 'show-settings': settingsOpen }">
                <div class="memory-mobile-toolbar">
                    <ButtonBase v-if="usesBeui" variant="ghost" class="memory-editor-back" :disabled="submitting"
                                @click="visible = false">
                        <LucideArrowLeft :size="16" aria-hidden="true" />返回
                    </ButtonBase>
                    <el-button v-else text class="memory-editor-back" :disabled="submitting" @click="visible = false">
                        <el-icon><ArrowLeft /></el-icon>返回
                    </el-button>
                    <ButtonBase v-if="usesBeui" variant="outline" :aria-controls="`${scope}-memory-settings`"
                                @click="settingsOpen = !settingsOpen">
                        {{ settingsOpen ? '返回正文' : '碎记设置' }}
                    </ButtonBase>
                    <el-button v-else :aria-controls="`${scope}-memory-settings`"
                               @click="settingsOpen = !settingsOpen">
                        {{ settingsOpen ? '返回正文' : '碎记设置' }}
                    </el-button>
                </div>
                <div class="memory-workspace-main">
                    <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { prop: 'title' }"
                               class="memory-title-field">
                        <Input v-if="usesBeui" v-model="form.title" aria-label="碎记标题"
                               placeholder="请输入碎记标题" maxlength="100" :error="beuiErrors.title" class="w-full"
                               @update:model-value="beuiErrors.title = ''" />
                        <el-input v-else v-model="form.title" aria-label="碎记标题" placeholder="请输入碎记标题"
                                  maxlength="100" show-word-limit />
                    </component>
                    <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { prop: 'content' }"
                               class="memory-content-field">
                        <MarkdownEditorWithGallery v-if="visible" v-model="form.content" :beui="usesBeui"
                                  :editor-id="`${scope}MemoryEditor`"
                                  class="memory-markdown-editor" :theme="isDark ? 'dark' : 'light'"
                                  @update:model-value="beuiErrors.content = ''"
                                  @onUploadImg="uploadImages" />
                        <p v-if="usesBeui && beuiErrors.content" class="creator-field-error" role="alert">
                            {{ beuiErrors.content }}
                        </p>
                    </component>
                </div>
                <aside :id="`${scope}-memory-settings`" class="memory-workspace-settings" aria-label="碎记设置">
                    <div class="memory-settings-header">
                        <h5>{{ isEditing ? '编辑碎记' : '写碎记' }}</h5>
                        <ButtonBase v-if="usesBeui" variant="ghost" class="memory-editor-back"
                                    :disabled="submitting" @click="visible = false">
                            <LucideArrowLeft :size="16" aria-hidden="true" />返回
                        </ButtonBase>
                        <el-tooltip v-else content="返回" placement="bottom">
                            <el-button text class="memory-editor-back" aria-label="返回" :disabled="submitting"
                                       @click="visible = false">
                                <el-icon><ArrowLeft /></el-icon>返回
                            </el-button>
                        </el-tooltip>
                    </div>
                    <div class="memory-settings-content">
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '类型', prop: 'type' }"
                                   class="memory-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">类型</span>
                            <Tabs v-if="usesBeui" :model-value="String(form.type)" variant="pill"
                                  @update:model-value="value => { form.type = Number(value); beuiErrors.type = '' }">
                                <TabsList aria-label="碎记类型">
                                    <TabsTrigger v-for="option in memoryTypes" :key="option.value"
                                                 :value="String(option.value)">
                                        {{ option.label }}
                                    </TabsTrigger>
                                </TabsList>
                            </Tabs>
                            <el-select v-else v-model="form.type" placeholder="请选择类型" class="w-full">
                                <el-option v-for="option in memoryTypes" :key="option.value"
                                           :label="option.label" :value="option.value" />
                            </el-select>
                            <p v-if="usesBeui && beuiErrors.type" class="creator-field-error" role="alert">
                                {{ beuiErrors.type }}
                            </p>
                        </component>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '记录时间', prop: 'recordTime' }"
                                   class="memory-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">记录时间</span>
                            <CreatorDatePicker v-if="usesBeui" v-model="form.recordTime" mode="single" label="记录时间"
                                               class="w-full" @update:model-value="beuiErrors.recordTime = ''" />
                            <el-date-picker v-else v-model="form.recordTime" type="date" value-format="YYYY-MM-DD"
                                            placeholder="请选择记录时间" class="!w-full" />
                            <p v-if="usesBeui && beuiErrors.recordTime" class="creator-field-error" role="alert">
                                {{ beuiErrors.recordTime }}
                            </p>
                        </component>
                    </div>
                    <div class="memory-settings-footer">
                        <ButtonBase v-if="usesBeui" :disabled="submitting" @click="submit">
                            {{ submitting ? '保存中' : '保存' }}
                        </ButtonBase>
                        <el-button v-else type="primary" :loading="submitting" @click="submit">保存</el-button>
                    </div>
                </aside>
            </div>
        </component>
    </component>
</template>

<script setup>
import { computed, defineAsyncComponent, inject, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ArrowLeft as LucideArrowLeft } from 'lucide-vue-next'
import { uploadFile } from '@/api/admin/file'
import { showMessage as elementMessage } from '@/composables/util'
import { ButtonBase, Input, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { ElDialog, ElForm, ElFormItem } from 'element-plus'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import { addMemory, getMemoryDetail, updateMemory } from '@/api/admin/memory'
import { addCreatorMemory, getCreatorMemoryDetail, updateCreatorMemory } from '@/api/creator/memory'

const MarkdownEditorWithGallery = defineAsyncComponent(() => import('@/components/MarkdownEditorWithGallery.vue'))
const isDark = useDark()
const props = defineProps({
    scope: { type: String, required: true, validator: value => ['admin', 'creator'].includes(value) },
    beui: { type: Boolean, default: undefined }
})
const emit = defineEmits(['saved'])
const usesBeui = computed(() => props.beui ?? props.scope === 'creator')
const showFrontendToast = inject('showFrontendToast', elementMessage)

/**
 * 按当前弹窗样式体系选择 BeUI 轻提示或 Element Plus 消息提示。
 */
function showMessage(...args) {
    return (usesBeui.value ? showFrontendToast : elementMessage)(...args)
}

const api = computed(() => (props.scope === 'admin'
    ? { detail: getMemoryDetail, add: addMemory, update: updateMemory }
    : { detail: getCreatorMemoryDetail, add: addCreatorMemory, update: updateCreatorMemory }))
const memoryTypes = [{ label: '人间碎记', value: 1 }, { label: '厨神记', value: 2 }]
const visible = ref(false)
const settingsOpen = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, title: '', content: '', type: 1, recordTime: '' })
const beuiErrors = reactive({ title: '', content: '', type: '', recordTime: '' })
const rules = {
    title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
    content: [{ required: true, message: '内容不能为空', trigger: 'blur' }],
    type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
    recordTime: [{ required: true, message: '记录时间不能为空', trigger: 'change' }]
}

/**
 * 清空 BeUI 碎记表单的校验提示。
 */
function clearBeuiErrors() {
    Object.assign(beuiErrors, { title: '', content: '', type: '', recordTime: '' })
}

/**
 * 在 BeUI 模式下校验碎记标题、正文、类型与记录日期。
 */
function validateBeuiForm() {
    clearBeuiErrors()
    if (!form.title?.trim()) beuiErrors.title = '标题不能为空'
    if (!form.content?.trim()) beuiErrors.content = '内容不能为空'
    if (!form.type) beuiErrors.type = '类型不能为空'
    if (!form.recordTime) beuiErrors.recordTime = '记录时间不能为空'

    if (beuiErrors.title || beuiErrors.content) settingsOpen.value = false
    else if (beuiErrors.type || beuiErrors.recordTime) settingsOpen.value = true
    return !Object.values(beuiErrors).some(Boolean)
}

/**
 * 根据当前筛选类型初始化新的碎记，记录日期默认为今天。
 */
function openCreate(type = 1) {
    const today = new Date()
    const recordTime = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
    settingsOpen.value = false
    isEditing.value = false
    Object.assign(form, { id: null, title: '', content: '', type: type || 1, recordTime })
    clearBeuiErrors()
    if (!usesBeui.value) formRef.value?.clearValidate?.()
    visible.value = true
}

/**
 * 从当前权限范围读取碎记详情并进入编辑状态。
 */
async function openEdit(id) {
    const result = await api.value.detail(id)
    if (!result.success) return
    settingsOpen.value = false
    isEditing.value = true
    Object.assign(form, {
        id: result.data.id,
        title: result.data.title || '',
        content: result.data.content || '',
        type: result.data.type || 1,
        recordTime: result.data.recordTime || ''
    })
    clearBeuiErrors()
    if (!usesBeui.value) formRef.value?.clearValidate?.()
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
    const valid = usesBeui.value
        ? validateBeuiForm()
        : await formRef.value?.validate().catch(fields => {
            if (fields?.title || fields?.content) settingsOpen.value = false
            return false
        })
    if (!valid) return
    submitting.value = true
    try {
        const result = await (isEditing.value ? api.value.update(form) : api.value.add(form))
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
:global(.memory-workspace-dialog) { display: flex; flex-direction: column; }
:global(.el-dialog.is-fullscreen.memory-workspace-dialog),
:global(.creator-dialog-fullscreen .memory-workspace-dialog) {
    height: 100dvh;
    overflow: hidden;
}
:global(.el-dialog.is-fullscreen.memory-workspace-dialog) { padding: 0; border: 0; }
:global(.creator-dialog-fullscreen .be-mm-panel:has(.memory-workspace-dialog)) { overflow: hidden; }
:global(.memory-workspace-dialog .el-dialog__header) { display: none; }
:global(.memory-workspace-dialog .el-dialog__body) { flex: 1; min-height: 0; padding: 0; overflow: hidden; }
.memory-workspace-form, .memory-workspace, .memory-workspace-main { height: 100%; min-height: 0; }
.memory-workspace {
    display: grid;
    grid-template-columns: minmax(0, 1fr) clamp(320px, 28vw, 400px);
    grid-template-rows: minmax(0, 1fr);
}
.memory-mobile-toolbar { display: none; }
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
    flex-direction: column;
    flex-wrap: nowrap;
    min-height: 0;
    line-height: normal;
}
.memory-content-field :deep(.el-form-item__error) { position: static; flex: none; }
.memory-content-field .memory-markdown-editor {
    flex: 1 1 0%;
    width: 100%;
    height: auto;
    min-height: 0;
    border: 1px solid var(--el-border-color);
    border-radius: 0 0 4px 4px;
}
.memory-markdown-editor :deep(.cm-scroller),
.memory-markdown-editor :deep(.md-editor-preview-wrapper) { overscroll-behavior: contain; }
.memory-workspace-settings { display: flex; min-width: 0; min-height: 0; flex-direction: column;
    border-left: 1px solid var(--el-border-color-light); background: var(--el-fill-color-light); }
.memory-settings-header { display: flex; flex: none; align-items: center; justify-content: space-between;
    padding: 16px 24px; border-bottom: 1px solid var(--el-border-color-light); }
.memory-settings-header h5 { margin: 0; color: var(--el-text-color-primary); font-size: 15px; font-weight: 600; }
.memory-editor-back { flex: none; white-space: nowrap; }
.memory-settings-content { flex: 1; min-height: 0; overflow-y: auto; overscroll-behavior: contain; padding: 24px; }
.memory-settings-content :deep(.el-form-item),
.creator-dialog-content .memory-setting-item { margin-bottom: 24px; }
.creator-dialog-content .memory-content-field { flex-direction: column; }
.memory-settings-content :deep(.el-form-item__label) { font-weight: 500; }
.memory-settings-footer { display: flex; flex: none; padding: 16px 24px; border-top: 1px solid var(--el-border-color-light);
    background: var(--el-bg-color); }
.memory-settings-footer :deep(.el-button) { width: 100%; }
@media (max-width: 900px) {
    .memory-workspace {
        grid-template-columns: minmax(0, 1fr);
        grid-template-rows: auto minmax(0, 1fr);
    }
    .memory-mobile-toolbar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 8px 16px;
        border-bottom: 1px solid var(--el-border-color-light);
    }
    .memory-workspace-main { padding: 16px; }
    .memory-workspace-settings { display: none; border-left: 0; }
    .show-settings .memory-workspace-main { display: none; }
    .show-settings .memory-workspace-settings { display: flex; }
    .memory-settings-header { display: none; }
    .memory-settings-content { padding: 20px 16px; }
    .memory-settings-footer { padding: 12px 16px; }
}
@media (max-width: 480px) {
    .memory-workspace-main { padding: 12px; }
    .memory-mobile-toolbar { padding-inline: 12px; }
    .memory-settings-content { padding: 20px 12px; }
    .memory-settings-footer { padding: 12px; }
}
.creator-dialog-content .memory-title-field { padding: 0; border: 0; }
.creator-dialog-content .memory-settings-footer :deep(.be-button) { flex: 1; }
</style>
