<template>
    <component :is="usesBeui ? CreatorDialog : ElDialog" v-model="visible" class="article-editor-dialog" :fullscreen="true"
               :title="isEditing ? '编辑文章' : '写文章'"
               :show-close="false" :close-on-press-escape="false">
        <component :is="usesBeui ? 'form' : ElForm" ref="formRef" class="article-editor-form"
                   v-bind="usesBeui ? { novalidate: true } : { model: form, rules, labelPosition: 'top' }"
                   @submit.prevent>
            <div class="article-editor-workspace" :class="{ 'show-settings': settingsOpen }">
                <div class="article-mobile-toolbar">
                    <ButtonBase v-if="usesBeui" variant="ghost" class="article-editor-back"
                                :disabled="submitting || uploadingCover" @click="visible = false">
                        <LucideArrowLeft :size="16" aria-hidden="true" />返回
                    </ButtonBase>
                    <el-button v-else text class="article-editor-back" :disabled="submitting || uploadingCover"
                               @click="visible = false">
                        <el-icon><ArrowLeft /></el-icon>返回
                    </el-button>
                    <ButtonBase v-if="usesBeui" variant="outline" :aria-controls="`${scope}-article-settings`"
                                @click="settingsOpen = !settingsOpen">
                        {{ settingsOpen ? '返回正文' : '文章设置' }}
                    </ButtonBase>
                    <el-button v-else :aria-controls="`${scope}-article-settings`"
                               @click="settingsOpen = !settingsOpen">
                        {{ settingsOpen ? '返回正文' : '文章设置' }}
                    </el-button>
                </div>
                <div class="article-editor-main">
                    <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { prop: 'title' }"
                               class="article-title-field">
                        <Input v-if="usesBeui" v-model="form.title" aria-label="文章标题"
                               placeholder="请输入文章标题" maxlength="40" :error="beuiErrors.title" class="w-full"
                               @update:model-value="beuiErrors.title = ''" />
                        <el-input v-else v-model="form.title" aria-label="文章标题" placeholder="请输入文章标题"
                                  maxlength="40" show-word-limit />
                    </component>
                    <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { prop: 'content' }"
                               class="article-content-field">
                        <MarkdownEditorWithGallery v-if="visible" v-model="form.content" :beui="usesBeui"
                                  :editor-id="`${scope}ArticleEditor`"
                                  class="article-editor-content" :theme="isDark ? 'dark' : 'light'"
                                  @update:model-value="beuiErrors.content = ''"
                                  @onUploadImg="uploadImages" />
                        <p v-if="usesBeui && beuiErrors.content" class="creator-field-error" role="alert">
                            {{ beuiErrors.content }}
                        </p>
                    </component>
                </div>
                <aside :id="`${scope}-article-settings`" class="article-editor-settings" aria-label="文章设置">
                    <div class="article-settings-header">
                        <h5 class="article-settings-title">文章设置</h5>
                        <ButtonBase v-if="usesBeui" variant="ghost" class="article-editor-back"
                                    :disabled="submitting || uploadingCover" @click="visible = false">
                            <LucideArrowLeft :size="16" aria-hidden="true" />返回
                        </ButtonBase>
                        <el-tooltip v-else content="返回" placement="bottom">
                            <el-button text class="article-editor-back" aria-label="返回" :disabled="submitting"
                                       @click="visible = false">
                                <el-icon><ArrowLeft /></el-icon>返回
                            </el-button>
                        </el-tooltip>
                    </div>
                    <div class="article-settings-content">
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '封面', prop: 'cover' }"
                                   class="article-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">封面</span>
                            <CreatorCoverPicker v-if="usesBeui && scope === 'creator'" :cover="form.cover"
                                                label="文章封面" :disabled="submitting" :uploading="uploadingCover"
                                                @select="uploadSelectedCover" />
                            <label v-else-if="usesBeui" class="creator-image-picker">
                                <img v-if="form.cover" :src="form.cover" alt="文章封面" />
                                <span v-else>上传封面</span>
                                <input type="file" accept="image/*" aria-label="上传文章封面"
                                       :disabled="submitting || uploadingCover" @change="selectCover" />
                            </label>
                            <el-upload v-else action="#" :on-change="uploadCover" :auto-upload="false" :show-file-list="false">
                                <img v-if="form.cover" :src="form.cover" class="article-cover-preview" alt="文章封面" />
                                <el-icon v-else class="article-cover-picker">
                                    <Plus />
                                </el-icon>
                            </el-upload>
                        </component>
                        <div class="article-summary-heading">
                            <span>摘要</span>
                            <div class="article-summary-switch">
                                <span>自动生成</span>
                                <Switch v-if="usesBeui" v-model:checked="autoSummary" aria-label="自动生成摘要"
                                        @checked-change="beuiErrors.summary = ''" />
                                <el-switch v-else v-model="autoSummary" aria-label="自动生成摘要"
                                           @change="formRef?.clearValidate('summary')" />
                            </div>
                        </div>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { prop: 'summary' }"
                                   class="article-setting-item article-summary-field">
                            <p v-if="autoSummary" class="article-summary-hint">由 AI 生成摘要</p>
                            <textarea v-else-if="usesBeui" v-model="form.summary" class="creator-textarea" rows="4"
                                      maxlength="250" placeholder="请输入文章摘要"
                                      @input="beuiErrors.summary = ''" />
                            <el-input v-else v-model="form.summary" :rows="5" type="textarea"
                                      maxlength="250" show-word-limit placeholder="请输入文章摘要" />
                            <p v-if="usesBeui && beuiErrors.summary" class="creator-field-error" role="alert">
                                {{ beuiErrors.summary }}
                            </p>
                        </component>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '文章类型', prop: 'sourceType' }"
                                   class="article-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">文章类型</span>
                            <Tabs v-if="usesBeui" :model-value="String(form.sourceType ?? '')" variant="pill"
                                  @update:model-value="selectArticleSource">
                                <TabsList aria-label="文章类型">
                                    <TabsTrigger v-for="option in ARTICLE_SOURCE_OPTIONS" :key="option.value"
                                                 :value="String(option.value)">
                                        {{ option.label }}
                                    </TabsTrigger>
                                </TabsList>
                            </Tabs>
                            <el-radio-group v-else v-model="form.sourceType" @change="formRef?.clearValidate('sourceUrl')">
                                <el-radio v-for="option in ARTICLE_SOURCE_OPTIONS" :key="option.value"
                                          :value="option.value">{{ option.label }}</el-radio>
                            </el-radio-group>
                            <p v-if="usesBeui && beuiErrors.sourceType" class="creator-field-error" role="alert">
                                {{ beuiErrors.sourceType }}
                            </p>
                        </component>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-if="form.sourceType === 2"
                                   v-bind="usesBeui ? {} : { label: '原文链接', prop: 'sourceUrl' }"
                                   class="article-setting-item">
                            <Input v-if="usesBeui" v-model="form.sourceUrl" label="原文链接" maxlength="2048"
                                   :error="beuiErrors.sourceUrl" class="w-full" placeholder="请输入原文链接"
                                   @update:model-value="beuiErrors.sourceUrl = ''" />
                            <el-input v-else v-model="form.sourceUrl" maxlength="2048"
                                      placeholder="请输入 HTTP 或 HTTPS 原文地址" />
                            <p class="article-source-hint">发布转载文章时必填，保存草稿可暂不填写</p>
                        </component>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '分类', prop: 'categoryId' }"
                                   class="article-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">分类</span>
                            <CreatorSelect v-if="usesBeui" v-model="form.categoryId" :options="categoryOptions"
                                           label="分类" placeholder="请选择分类" class="w-full"
                                           @update:model-value="beuiErrors.categoryId = ''" />
                            <el-select v-else v-model="form.categoryId" clearable placeholder="请选择分类" class="w-full">
                                <el-option v-for="item in categories" :key="item.value"
                                           :label="item.label" :value="item.value" />
                            </el-select>
                            <p v-if="usesBeui && beuiErrors.categoryId" class="creator-field-error" role="alert">
                                {{ beuiErrors.categoryId }}
                            </p>
                        </component>
                        <component :is="usesBeui ? 'div' : ElFormItem" v-bind="usesBeui ? {} : { label: '标签', prop: 'tags' }"
                                   class="article-setting-item">
                            <span v-if="usesBeui" class="creator-field-label">标签</span>
                            <MultiSelect v-if="usesBeui" :model-value="form.tags.map(String)" v-model:query="tagQuery"
                                         :options="tagChoices" :filter="() => true" class="article-tags-select w-full"
                                         placeholder="搜索或输入新标签" :labels="{ empty: '暂无标签', remove: '移除 {label}' }"
                                         @update:query="searchTagOptions" @update:model-value="updateSelectedTags" />
                            <el-select v-else v-model="form.tags" multiple filterable remote reserve-keyword
                                       placeholder="请输入文章标签" :remote-method="searchTagOptions"
                                       :loading="tagLoading" class="w-full" allow-create default-first-option>
                                <el-option v-for="item in tags" :key="item.value" :label="item.label" :value="item.value" />
                            </el-select>
                            <p v-if="usesBeui && beuiErrors.tags" class="creator-field-error" role="alert">
                                {{ beuiErrors.tags }}
                            </p>
                        </component>
                    </div>
                    <div class="article-settings-footer">
                        <ButtonBase v-if="usesBeui" variant="outline" :disabled="submitting || uploadingCover"
                                    @click="submit(0)">{{ submitting && submitStatus === 0 ? '保存中' : '保存草稿' }}</ButtonBase>
                        <el-button v-else :loading="submitting && submitStatus === 0" :disabled="submitting && submitStatus !== 0"
                                   @click="submit(0)">保存草稿</el-button>
                        <ButtonBase v-if="usesBeui" :disabled="submitting || uploadingCover" @click="submit(1)">
                            {{ submitting && submitStatus === 1 ? '保存中' : isEditing ? '保存' : '发布' }}
                        </ButtonBase>
                        <el-button v-else type="primary" :loading="submitting && submitStatus === 1"
                                   :disabled="submitting && submitStatus !== 1" @click="submit(1)">
                            {{ isEditing ? '保存' : '发布' }}
                        </el-button>
                    </div>
                </aside>
            </div>
        </component>
    </component>
</template>

<script setup>
import { computed, defineAsyncComponent, inject, reactive, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { ArrowLeft, Plus } from '@element-plus/icons-vue'
import { ArrowLeft as LucideArrowLeft } from 'lucide-vue-next'
import { showMessage as elementMessage } from '@/composables/util'
import { ButtonBase, Input, MultiSelect, Switch, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { ElDialog, ElForm, ElFormItem } from 'element-plus'
import CreatorCoverPicker from '@/layouts/creator/components/CreatorCoverPicker.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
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
    scope: { type: String, required: true, validator: (value) => ['admin', 'creator'].includes(value) },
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
    ? { detail: getArticleDetail, publish: publishArticle, update: updateArticle,
        categories: getAdminCategories, tags: getAdminTags, searchTags: searchAdminTags }
    : { detail: getCreatorArticleDetail, publish: publishCreatorArticle, update: updateCreatorArticle,
        categories: getCreatorCategories, tags: getCreatorTags, searchTags: searchCreatorTags }))
const visible = ref(false)
const settingsOpen = ref(false)
const isEditing = ref(false)
const submitting = ref(false)
const submitStatus = ref(null)
const autoSummary = ref(true)
const formRef = ref(null)
const form = reactive({
    id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [], sourceType: 1, sourceUrl: ''
})
const beuiErrors = reactive({
    title: '', content: '', summary: '', sourceType: '', sourceUrl: '', categoryId: '', tags: ''
})
const categories = ref([])
const tags = ref([])
const tagLoading = ref(false)
const tagQuery = ref('')
const uploadingCover = ref(false)
const knownTags = new Map()
const categoryOptions = computed(() => [{ label: '请选择分类', value: null }, ...categories.value])
const tagChoices = computed(() => {
    const selected = form.tags.map(value => ({ value, label: knownTags.get(String(value))?.label || String(value) }))
    const query = tagQuery.value.trim()
    const options = new Map([...selected, ...tags.value].map(item => [
        String(item.value), { ...item, value: String(item.value) }
    ]))
    if (query && ![...options.values()].some(item => item.label === query)) {
        options.set(query, { value: query, label: query })
    }
    return [...options.values()]
})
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
    const [categoryRequest, tagRequest] = await Promise.allSettled([api.value.categories(), api.value.tags()])
    if (categoryRequest.status === 'fulfilled' && categoryRequest.value.success) {
        categories.value = categoryRequest.value.data || []
    }
    if (tagRequest.status === 'fulfilled' && tagRequest.value.success) {
        tags.value = tagRequest.value.data || []
        rememberTags(tags.value)
    }
}

/**
 * 清空 BeUI 表单校验提示。
 */
function clearBeuiErrors() {
    Object.assign(beuiErrors, {
        title: '', content: '', summary: '', sourceType: '', sourceUrl: '', categoryId: '', tags: ''
    })
}

/**
 * 在 BeUI 模式下执行与管理端一致的文章字段校验。
 */
function validateBeuiForm(status) {
    clearBeuiErrors()
    const trimmedTitle = form.title.trim()
    if (!trimmedTitle) beuiErrors.title = '请输入文章标题'
    else if (trimmedTitle.length > 40) beuiErrors.title = '文章标题要求大于1个字符，小于40个字符'

    if (!form.content?.trim()) beuiErrors.content = '请输入文章内容'
    if (!autoSummary.value && !form.summary?.trim()) beuiErrors.summary = '请输入文章摘要'
    if (!form.sourceType) beuiErrors.sourceType = '请选择原创或转载'
    if (form.sourceType === 2) {
        if (!form.sourceUrl?.trim()) {
            if (status === 1) beuiErrors.sourceUrl = '发布转载文章必须填写原文链接'
        } else if (!isValidArticleSourceUrl(form.sourceUrl)) {
            beuiErrors.sourceUrl = '请输入有效且不含账号密码的 HTTP 或 HTTPS 地址'
        }
    }
    if (!form.categoryId) beuiErrors.categoryId = '请选择文章分类'
    if (!form.tags?.length) beuiErrors.tags = '请选择文章标签'

    if (beuiErrors.title || beuiErrors.content) {
        settingsOpen.value = false
    } else if (beuiErrors.summary || beuiErrors.sourceType || beuiErrors.sourceUrl
        || beuiErrors.categoryId || beuiErrors.tags) {
        settingsOpen.value = true
    }
    return !Object.values(beuiErrors).some(Boolean)
}

/**
 * 清空上一次编辑内容并打开新文章表单。
 */
function openCreate() {
    settingsOpen.value = false
    isEditing.value = false
    autoSummary.value = true
    Object.assign(form, {
        id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [],
        sourceType: 1, sourceUrl: ''
    })
    clearBeuiErrors()
    if (usesBeui.value) {
        tagRequestId += 1
        tagLoading.value = false
        tagQuery.value = ''
    } else {
        formRef.value?.clearValidate?.()
    }
    visible.value = true
    loadOptions()
}

/**
 * 读取指定文章详情并打开编辑表单。
 */
async function openEdit(articleId) {
    const result = await api.value.detail(articleId)
    if (!result.success) return
    settingsOpen.value = false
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
    clearBeuiErrors()
    if (usesBeui.value) {
        tagRequestId += 1
        tagLoading.value = false
        tagQuery.value = ''
    } else {
        formRef.value?.clearValidate?.()
    }
    visible.value = true
    loadOptions()
}

/**
 * 将文章类型选项转换为接口需要的数值，并清除先前的原文地址校验。
 */
function selectArticleSource(value) {
    form.sourceType = ARTICLE_SOURCE_OPTIONS.find(option => String(option.value) === value)?.value ?? null
    beuiErrors.sourceType = ''
    beuiErrors.sourceUrl = ''
    formRef.value?.clearValidate?.('sourceUrl')
}

/**
 * 根据输入内容搜索当前权限范围内的文章标签。
 */
async function searchTagOptions(query) {
    if (!query && !usesBeui.value) return
    const requestId = ++tagRequestId
    tagLoading.value = true
    try {
        const result = await (query ? api.value.searchTags(query) : api.value.tags())
        if (requestId === tagRequestId && result.success) {
            tags.value = result.data || []
            rememberTags(tags.value)
        }
    } catch {
        // 搜索失败时保留已加载的标签。
    } finally {
        if (requestId === tagRequestId) tagLoading.value = false
    }
}

/**
 * 记录已加载的标签，使远程结果更新后仍保留所选标签的名称。
 */
function rememberTags(items) {
    if (!usesBeui.value) return
    for (const item of items) knownTags.set(String(item.value), item)
}

/**
 * 按已有标签标识或新建标签文本组装提交值。
 */
function updateSelectedTags(values) {
    form.tags = values.map(value => knownTags.get(value)?.value ?? form.tags.find(tag => String(tag) === value) ?? value)
    beuiErrors.tags = ''
}

/**
 * 接收管理员文章表单的文件选择，并清空输入以便重选同一张图片。
 */
function selectCover(event) {
    const file = event.target.files[0]
    event.target.value = ''
    if (file) uploadSelectedCover(file)
}

/**
 * 在封面上传结束前锁定文章保存操作，并保留上传前已显示的封面。
 */
async function uploadSelectedCover(file) {
    if (submitting.value || uploadingCover.value) return
    uploadingCover.value = true
    try {
        await uploadCover({ raw: file })
    } catch {
        // 上传失败由请求层提示。
    } finally {
        uploadingCover.value = false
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
    if (submitting.value || uploadingCover.value) return
    submitting.value = true
    submitStatus.value = status
    try {
        const valid = usesBeui.value
            ? validateBeuiForm(status)
            : await formRef.value?.validate().catch(fields => {
                if (fields?.title || fields?.content) settingsOpen.value = false
                return false
            })
        if (!valid) return
        const save = isEditing.value ? api.value.update : api.value.publish
        const result = await save({
            ...form,
            sourceUrl: form.sourceType === 2 ? form.sourceUrl.trim() : null,
            summary: autoSummary.value ? '' : form.summary,
            status
        })
        if (!result.success) return
        showMessage(status === 0 ? '已保存为草稿' : (isEditing.value ? '保存成功' : '发布成功'))
        visible.value = false
        emit('saved', status)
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
}
:global(.el-dialog.is-fullscreen.article-editor-dialog),
:global(.creator-dialog-fullscreen .article-editor-dialog) {
    height: 100dvh;
    overflow: hidden;
}
:global(.el-dialog.is-fullscreen.article-editor-dialog) { padding: 0; border: 0; }
:global(.creator-dialog-fullscreen .be-mm-panel:has(.article-editor-dialog)) { overflow: hidden; }
:global(.article-editor-dialog .el-dialog__header) {
    display: none;
}
:global(.article-editor-dialog .el-dialog__body) {
    flex: 1;
    min-height: 0;
    padding: 0;
    overflow: hidden;
}
:global(.article-editor-dialog .el-form-item__content) { line-height: normal; }
.article-editor-form,
.article-editor-workspace,
.article-editor-main { height: 100%; min-height: 0; }
.article-editor-workspace {
    display: grid;
    grid-template-columns: minmax(0, 1fr) clamp(320px, 28vw, 400px);
    grid-template-rows: minmax(0, 1fr);
}
.article-mobile-toolbar { display: none; }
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
    flex-direction: column;
    flex-wrap: nowrap;
    min-height: 0;
}
.article-content-field :deep(.el-form-item__error) { position: static; flex: none; }
.article-content-field .article-editor-content {
    flex: 1 1 0%;
    width: 100%;
    height: auto;
    min-height: 0;
    border: 1px solid var(--el-border-color);
    border-radius: 0 0 4px 4px;
}
.article-editor-content :deep(.cm-scroller),
.article-editor-content :deep(.md-editor-preview-wrapper) { overscroll-behavior: contain; }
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
.article-editor-back { flex: none; white-space: nowrap; }
.article-settings-content {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    overscroll-behavior: contain;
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
.article-editor-settings :deep(.el-form-item),
.creator-dialog-content .article-setting-item { margin-bottom: 24px; }
.creator-dialog-content .article-content-field { flex-direction: column; }
.article-editor-settings :deep(.el-form-item__label) { font-weight: 500; }
/* 将标签触发器的内部层级限制在自身控件内。 */
.article-tags-select { isolation: isolate; }
.article-tags-select :deep(.be-combo-trigger) { background-color: var(--beui-background); }
.article-tags-select :deep(.be-combo-input) { background-color: transparent; }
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
    .article-editor-workspace {
        grid-template-columns: minmax(0, 1fr);
        grid-template-rows: auto minmax(0, 1fr);
    }
    .article-mobile-toolbar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 8px 16px;
        border-bottom: 1px solid var(--el-border-color-light);
    }
    .article-editor-main { padding: 16px; }
    .article-title-field :deep(.el-input__inner) { font-size: 18px; }
    .article-editor-settings { display: none; border-left: 0; }
    .show-settings .article-editor-main { display: none; }
    .show-settings .article-editor-settings { display: flex; }
    .article-settings-header { display: none; }
    .article-settings-content { padding: 20px 16px; }
    .article-settings-footer { padding: 12px 16px; }
}
@media (max-width: 480px) {
    .article-editor-main { padding: 12px; }
    .article-mobile-toolbar { padding-inline: 12px; }
    .article-settings-content { padding: 20px 12px; }
    .article-settings-footer { padding: 12px; }
}
.creator-dialog-content .article-title-field { padding: 0; border: 0; }
.creator-dialog-content .article-settings-footer :deep(.be-button) { flex: 1; }
</style>
