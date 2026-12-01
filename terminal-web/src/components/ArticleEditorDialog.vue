<template>
    <el-dialog v-model="visible" class="article-editor-dialog" :fullscreen="true"
               :title="isEditing ? '编辑文章' : '写文章'"
               :show-close="false" :close-on-press-escape="false">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="article-editor-form">
            <div class="article-editor-workspace">
                <div class="article-editor-main">
                    <el-form-item prop="title" class="article-title-field">
                        <el-input v-model="form.title" aria-label="文章标题" placeholder="请输入文章标题"
                                  maxlength="40" show-word-limit />
                    </el-form-item>
                    <el-form-item prop="content" class="article-content-field">
                        <MarkdownEditorWithGallery v-if="visible" v-model="form.content"
                                  :editor-id="`${scope}ArticleEditor`"
                                  class="article-editor-content" :theme="isDark ? 'dark' : 'light'"
                                  @onUploadImg="uploadImages" />
                    </el-form-item>
                </div>
                <aside class="article-editor-settings">
                    <div class="article-settings-header">
                        <h5 class="article-settings-title">文章设置</h5>
                        <el-tooltip content="返回" placement="bottom">
                            <el-button text circle aria-label="返回" :disabled="submitting" @click="visible = false">
                                <el-icon><ArrowLeft /></el-icon>返回
                            </el-button>
                        </el-tooltip>
                    </div>
                    <div class="article-settings-content">
                        <el-form-item label="封面" prop="cover">
                            <el-upload action="#" :on-change="uploadCover" :auto-upload="false" :show-file-list="false">
                                <img v-if="form.cover" :src="form.cover" class="article-cover-preview" alt="文章封面" />
                                <el-icon v-else class="article-cover-picker">
                                    <Plus />
                                </el-icon>
                            </el-upload>
                        </el-form-item>
                        <div class="article-summary-heading">
                            <span>摘要</span>
                            <div class="article-summary-switch">
                                <span>自动生成</span>
                                <el-switch v-model="autoSummary" aria-label="自动生成摘要"
                                           @change="formRef?.clearValidate('summary')" />
                            </div>
                        </div>
                        <el-form-item prop="summary" class="article-summary-field">
                            <p v-if="autoSummary" class="article-summary-hint">由 AI 生成摘要</p>
                            <el-input v-else v-model="form.summary" :rows="5" type="textarea"
                                      maxlength="250" show-word-limit placeholder="请输入文章摘要" />
                        </el-form-item>
                        <el-form-item label="文章类型" prop="sourceType">
                            <el-radio-group v-model="form.sourceType" @change="formRef?.clearValidate('sourceUrl')">
                                <el-radio v-for="option in ARTICLE_SOURCE_OPTIONS" :key="option.value"
                                          :value="option.value">{{ option.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item v-if="form.sourceType === 2" label="原文链接" prop="sourceUrl">
                            <el-input v-model="form.sourceUrl" maxlength="2048"
                                      placeholder="请输入 HTTP 或 HTTPS 原文地址" />
                            <p class="article-source-hint">发布转载文章时必填，保存草稿可暂不填写</p>
                        </el-form-item>
                        <el-form-item label="分类" prop="categoryId">
                            <el-select v-model="form.categoryId" clearable placeholder="请选择分类" class="w-full">
                                <el-option v-for="item in categories" :key="item.value"
                                           :label="item.label" :value="item.value" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="标签" prop="tags">
                            <el-select v-model="form.tags" multiple filterable remote reserve-keyword
                                       placeholder="请输入文章标签" :remote-method="searchTagOptions"
                                       :loading="tagLoading" class="w-full" allow-create default-first-option>
                                <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value" />
                            </el-select>
                        </el-form-item>
                    </div>
                    <div class="article-settings-footer">
                        <el-button :loading="submitting && submitStatus === 0" :disabled="submitting && submitStatus !== 0"
                                   @click="submit(0)">保存草稿</el-button>
                        <el-button type="primary" :loading="submitting && submitStatus === 1"
                                   :disabled="submitting && submitStatus !== 1" @click="submit(1)">
                            {{ isEditing ? '保存' : '发布' }}
                        </el-button>
                    </div>
                </aside>
            </div>
        </el-form>
    </el-dialog>
</template>

<script setup>
import { defineAsyncComponent, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { showMessage } from '@/composables/util'
import { ARTICLE_SOURCE_OPTIONS, isValidArticleSourceUrl } from '@/composables/articleSource'
import { uploadFile } from '@/api/admin/file'
import {
    getArticleDetail, publishArticle, updateArticle
} from '@/api/admin/article'
import { getCategorySelectList as getAdminCategories } from '@/api/admin/category'
import { getTagSelectList as getAdminTags, searchTags as searchAdminTags } from '@/api/admin/tag'
import {
    getCreatorArticleDetail, publishCreatorArticle, updateCreatorArticle,
    getCategorySelectList as getCreatorCategories,
    getTagSelectList as getCreatorTags, searchTags as searchCreatorTags
} from '@/api/creator/article'

const MarkdownEditorWithGallery = defineAsyncComponent(() => import('@/components/MarkdownEditorWithGallery.vue'))
const isDark = useDark()
const props = defineProps({
    scope: { type: String, required: true, validator: (value) => ['admin', 'creator'].includes(value) }
})
const emit = defineEmits(['saved'])

const api = props.scope === 'admin'
    ? { detail: getArticleDetail, publish: publishArticle, update: updateArticle,
        categories: getAdminCategories, tags: getAdminTags, searchTags: searchAdminTags }
    : { detail: getCreatorArticleDetail, publish: publishCreatorArticle, update: updateCreatorArticle,
        categories: getCreatorCategories, tags: getCreatorTags, searchTags: searchCreatorTags }
const visible = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const submitStatus = ref(null)
const autoSummary = ref(true)
const formRef = ref(null)
const form = reactive({
    id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [], sourceType: 1, sourceUrl: ''
})
const categories = ref([])
const tags = ref([])
const tagLoading = ref(false)
let tagRequestId = 0

const rules = {
    title: [
        { required: true, message: '请输入文章标题', trigger: 'blur' },
        { min: 1, max: 40, message: '文章标题要求大于1个字符，小于40个字符', trigger: 'blur' }
    ],
    content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }],
    sourceType: [{ required: true, message: '请选择原创或转载', trigger: 'change' }],
    sourceUrl: [{
        validator: (_, value, callback) => {
            if (form.sourceType !== 2) return callback()
            if (!value?.trim()) {
                return callback(submitStatus.value === 1 ? new Error('发布转载文章必须填写原文链接') : undefined)
            }
            callback(isValidArticleSourceUrl(value) ? undefined : new Error('请输入有效且不含账号密码的 HTTP 或 HTTPS 地址'))
        },
        trigger: 'blur'
    }],
    summary: [{
        validator: (_, value, callback) => {
            if (!autoSummary.value && !value?.trim()) callback(new Error('请输入文章摘要'))
            else callback()
        },
        trigger: 'blur'
    }],
    categoryId: [{ required: true, message: '请选择文章分类', trigger: 'change' }],
    tags: [{ required: true, message: '请选择文章标签', trigger: 'change' }]
}

/**
 * 打开编辑器时加载当前权限范围内可选的分类和标签。
 */
async function loadOptions() {
    const [categoryRequest, tagRequest] = await Promise.allSettled([api.categories(), api.tags()])
    if (categoryRequest.status === 'fulfilled' && categoryRequest.value.success) {
        categories.value = categoryRequest.value.data || []
    }
    if (tagRequest.status === 'fulfilled' && tagRequest.value.success) {
        tags.value = tagRequest.value.data || []
    }
}

/**
 * 清空上一次编辑内容并打开新文章表单。
 */
function openCreate() {
    isEditing.value = false
    autoSummary.value = true
    Object.assign(form, {
        id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [],
        sourceType: 1, sourceUrl: ''
    })
    formRef.value?.clearValidate()
    visible.value = true
    loadOptions()
}

/**
 * 读取指定文章详情并打开编辑表单。
 */
async function openEdit(articleId) {
    const result = await api.detail(articleId)
    if (!result.success) return
    isEditing.value = true
    Object.assign(form, {
        id: result.data.id,
        title: result.data.title || '',
        content: result.data.content || '',
        cover: result.data.cover || '',
        summary: result.data.summary || '',
        categoryId: result.data.categoryId ?? null,
        tags: result.data.tagIds || [],
        sourceType: result.data.sourceType ?? null,
        sourceUrl: result.data.sourceUrl || ''
    })
    autoSummary.value = !form.summary.trim()
    formRef.value?.clearValidate()
    visible.value = true
    loadOptions()
}

/**
 * 根据输入内容搜索当前权限范围内的文章标签。
 */
async function searchTagOptions(query) {
    if (!query) return
    const requestId = ++tagRequestId
    tagLoading.value = true
    try {
        const result = await api.searchTags(query)
        if (requestId === tagRequestId && result.success) tags.value = result.data || []
    } finally {
        if (requestId === tagRequestId) tagLoading.value = false
    }
}

/**
 * 上传文章封面并更新当前表单预览。
 */
async function uploadCover(file) {
    const data = new FormData()
    data.append('file', file.raw)
    const result = await uploadFile(data)
    if (result.success) {
        form.cover = result.data.url
        showMessage('上传成功')
    }
}

/**
 * 将正文编辑器选中的图片上传后一次性回填到文章内容。
 */
async function uploadImages(files, callback) {
    const results = await Promise.all(files.map((file) => {
        const data = new FormData()
        data.append('file', file)
        return uploadFile(data)
    }))
    const urls = results.filter((result) => result.success).map((result) => result.data.url)
    if (urls.length) callback(urls)
}

/**
 * 验证并按当前入口权限保存草稿或发布文章。
 */
async function submit(status) {
    if (submitting.value) return
    submitting.value = true
    submitStatus.value = status
    try {
        const valid = await formRef.value?.validate().catch(() => false)
        if (!valid) return
        const save = isEditing.value ? api.update : api.publish
        const result = await save({
            ...form,
            sourceUrl: form.sourceType === 2 ? form.sourceUrl.trim() : null,
            summary: autoSummary.value ? '' : form.summary,
            status
        })
        if (!result.success) return
        showMessage(status === 0 ? '已保存为草稿' : (isEditing.value ? '保存成功' : '发布成功'))
        visible.value = false
        emit('saved')
    } finally {
        submitting.value = false
        submitStatus.value = null
    }
}

defineExpose({ openCreate, openEdit })
</script>

<style scoped>
:global(.article-editor-dialog) {
    display: flex;
    flex-direction: column;
    overflow: hidden;
}
:global(.article-editor-dialog .el-dialog__header) {
    display: none;
}
:global(.article-editor-dialog .el-dialog__body) {
    flex: 1;
    min-height: 0;
    padding: 0;
}
:global(.article-editor-dialog .el-form-item__content) { line-height: normal; }
.article-editor-form,
.article-editor-workspace,
.article-editor-main { height: 100%; min-height: 0; }
.article-editor-workspace {
    display: grid;
    grid-template-columns: minmax(0, 1fr) clamp(320px, 28vw, 400px);
}
.article-editor-main {
    display: flex;
    min-width: 0;
    flex-direction: column;
    padding: 18px 20px 20px;
}
.article-title-field {
    flex: none;
    margin-bottom: 0;
    padding: 8px 16px;
    border: 1px solid var(--el-border-color);
    border-bottom: 0;
    border-radius: 4px 4px 0 0;
    background: var(--el-bg-color);
}
.article-title-field:focus-within { border-color: var(--el-color-primary-light-5); }
.article-title-field :deep(.el-input__wrapper) { box-shadow: none; padding: 0; }
.article-title-field :deep(.el-input__inner) { height: 40px; font-size: 19px; font-weight: 500; }
.article-title-field :deep(.el-form-item__error) { position: static; padding-top: 4px; }
.article-content-field { display: flex; flex: 1; min-height: 0; margin-bottom: 0; }
.article-content-field :deep(.el-form-item__content) {
    align-items: stretch;
    flex-wrap: nowrap;
    min-height: 0;
}
.article-editor-content {
    width: 100%;
    height: 100%;
    min-height: 0;
    border: 1px solid var(--el-border-color);
    border-radius: 0 0 4px 4px;
}
.article-editor-settings {
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 0;
    border-left: 1px solid var(--el-border-color-light);
    background: var(--el-fill-color-light);
}
.article-settings-header {
    display: flex;
    flex: none;
    align-items: center;
    justify-content: space-between;
    padding: 16px 24px;
    border-bottom: 1px solid var(--el-border-color-light);
}
.article-settings-title {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--el-text-color-primary);
}
.article-settings-content {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: 24px;
}
.article-settings-footer {
    display: flex;
    flex: none;
    gap: 12px;
    padding: 16px 24px;
    border-top: 1px solid var(--el-border-color-light);
    background: var(--el-bg-color);
}
.article-settings-footer :deep(.el-button) { flex: 1; margin-left: 0; }
.article-editor-settings :deep(.el-form-item) { margin-bottom: 24px; }
.article-editor-settings :deep(.el-form-item__label) { font-weight: 500; }
.article-summary-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 500;
    color: var(--el-text-color-regular);
}
.article-summary-switch {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    font-weight: 400;
    color: var(--el-text-color-secondary);
}
.article-summary-hint {
    width: 100%;
    margin: 0;
    padding: 12px;
    border: 1px solid var(--el-border-color-light);
    border-radius: 4px;
    color: var(--el-text-color-secondary);
    background: var(--el-bg-color);
    font-size: 13px;
}
.article-source-hint { margin: 6px 0 0; color: var(--el-text-color-secondary); font-size: 12px; line-height: 1.6; }
.article-cover-preview,
.article-cover-picker {
    display: flex;
    width: 180px;
    height: 102px;
    border-radius: 4px;
}
.article-cover-preview { object-fit: cover; }
.article-cover-picker {
    align-items: center;
    justify-content: center;
    border: 1px dashed var(--el-border-color-darker);
    color: var(--el-text-color-placeholder);
    cursor: pointer;
}
.article-cover-picker:hover { border-color: var(--el-color-primary); color: var(--el-color-primary); }
@media (max-width: 900px) {
    :global(.article-editor-dialog .el-dialog__body) { overflow-y: auto; }
    .article-editor-form,
    .article-editor-workspace,
    .article-editor-main { height: auto; }
    .article-editor-workspace { display: flex; flex-direction: column; }
    .article-editor-main { min-height: 0; padding: 16px; }
    .article-title-field :deep(.el-input__inner) { font-size: 18px; }
    .article-content-field { flex: none; }
    .article-content-field :deep(.el-form-item__content) { height: 55vh; min-height: 320px; }
    .article-editor-settings { overflow: visible; border-left: 0;
        border-top: 1px solid var(--el-border-color-light); }
    .article-settings-content { overflow: visible; padding: 20px 16px; }
    .article-settings-header,
    .article-settings-footer { padding: 12px 16px; }
}
@media (max-width: 480px) {
    .article-editor-main { padding: 12px; }
    .article-settings-content { padding: 20px 12px; }
    .article-settings-header,
    .article-settings-footer { padding: 12px; }
}
</style>
