<template>
    <el-dialog v-model="visible" class="article-editor-dialog" :fullscreen="true"
               :show-close="false" :close-on-press-escape="false">
        <template #header>
            <div class="flex items-center justify-between gap-3">
                <h4 class="text-lg font-medium">{{ isEditing ? '编辑文章' : '写文章' }}</h4>
                <div class="flex gap-2">
                    <el-button :disabled="submitting" @click="visible = false">取消</el-button>
                    <el-button :loading="submitting && submitStatus === 0" :disabled="submitting && submitStatus !== 0"
                               @click="submit(0)">草稿</el-button>
                    <el-button type="primary" :loading="submitting && submitStatus === 1"
                               :disabled="submitting && submitStatus !== 1" @click="submit(1)">
                        {{ isEditing ? '保存' : '发布' }}
                    </el-button>
                </div>
            </div>
        </template>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item label="标题" prop="title">
                <el-input v-model="form.title" placeholder="请输入文章标题" maxlength="40" show-word-limit clearable />
            </el-form-item>
            <el-form-item label="内容" prop="content">
                <MdEditor v-if="visible" v-model="form.content" :editor-id="`${scope}ArticleEditor`"
                          class="article-editor-content" @onUploadImg="uploadImages" />
            </el-form-item>
            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
                <el-form-item label="封面" prop="cover">
                    <el-upload action="#" :on-change="uploadCover" :auto-upload="false" :show-file-list="false">
                        <img v-if="form.cover" :src="form.cover" class="h-20 w-32 rounded object-cover" alt="文章封面" />
                        <el-icon v-else class="article-cover-picker">
                            <Plus />
                        </el-icon>
                    </el-upload>
                </el-form-item>
                <el-form-item label="摘要" prop="summary">
                    <el-input v-model="form.summary" :rows="3" type="textarea" placeholder="请输入文章摘要，不输入则自动生成" />
                </el-form-item>
            </div>
            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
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
        </el-form>
    </el-dialog>
</template>

<script setup>
import { defineAsyncComponent, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import 'md-editor-v3/lib/style.css'
import { showMessage } from '@/composables/util'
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

const MdEditor = defineAsyncComponent(() => import('md-editor-v3').then((module) => module.MdEditor))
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
const formRef = ref(null)
const form = reactive({ id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [] })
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
    Object.assign(form, { id: null, title: '', content: '', cover: '', summary: '', categoryId: null, tags: [] })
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
        tags: result.data.tagIds || []
    })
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
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return
    submitting.value = true
    submitStatus.value = status
    try {
        const save = isEditing.value ? api.update : api.publish
        const result = await save({ ...form, status })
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
:global(.article-editor-dialog .el-form-item__content) { line-height: normal; }
:global(.article-editor-dialog .el-dialog__body) { padding-top: 20px; }
.article-editor-content { height: 60vh; }
.article-cover-picker {
    display: flex;
    width: 128px;
    height: 80px;
    align-items: center;
    justify-content: center;
    border: 2px dashed #d1d5db;
    border-radius: 4px;
    color: #9ca3af;
    cursor: pointer;
}
.article-cover-picker:hover { border-color: #10b981; }
:global(.dark) .article-cover-picker { border-color: #4b5563; }
:global(.dark) .article-cover-picker:hover { border-color: #34d399; }
@media (max-width: 640px) {
    .article-editor-content { height: 52vh; }
}
</style>
