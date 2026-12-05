<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="知识库筛选">
            <form class="admin-toolbar" @submit.prevent="searchTableData">
                <Input v-model="searchWikiTitle" class="admin-toolbar-input"
                       placeholder="搜索知识库标题" aria-label="知识库标题">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorDatePicker v-model="pickDate" class="admin-toolbar-date" label="选择创建日期" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="知识库列表">
            <div class="admin-section-bar">
                <ButtonBase type="button" @click="addWikiBtnClick">
                    <Plus :size="15" aria-hidden="true" />
                    新增知识库
                </ButtonBase>
            </div>

            <div class="admin-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="width: 64px;">序号</th>
                            <th style="min-width: 180px;">标题</th>
                            <th class="is-center" style="width: 100px;">封面</th>
                            <th class="is-center" style="width: 96px;">是否置顶</th>
                            <th style="width: 176px;">发布时间</th>
                            <th class="is-center" style="width: 96px;">是否发布</th>
                            <th class="is-right" style="width: 196px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="(row, index) in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ (current - 1) * size + index + 1 }}</td>
                            <td>
                                <span class="wiki-title-text">{{ row.title }}</span>
                            </td>
                            <td class="is-center">
                                <button v-if="row.cover" type="button"
                                        class="admin-thumb admin-thumb--cover admin-thumb-button"
                                        :aria-label="'预览封面：' + row.title"
                                        @click="previewImage = row.cover">
                                    <img :src="row.cover" :alt="row.title" loading="lazy" />
                                </button>
                                <span v-else class="admin-thumb admin-thumb--cover">
                                    <BookOpen :size="16" aria-hidden="true" />
                                </span>
                            </td>
                            <td class="is-center">
                                <Switch :checked="Boolean(row.isTop)" :aria-label="'置顶知识库：' + row.title"
                                        @update:checked="val => handleIsTopChange(row, val)" />
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-center">
                                <Switch :checked="Boolean(row.isPublish)" :aria-label="'发布知识库：' + row.title"
                                        @update:checked="val => handleIsPublishChange(row, val)" />
                            </td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑知识库" title="编辑知识库"
                                                    @click="showEditWikiDialog(row)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-accent)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="目录管理" title="目录管理"
                                                    @click="showEditWikiCatalogDialog(row)">
                                            <ListTree :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteWikiSubmit(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="7" class="admin-table-empty">暂无知识库数据</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="条"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <!-- 新增/编辑知识库弹窗 -->
        <FormDialog ref="wikiDialogRef" :title="isEditMode ? '编辑知识库' : '新增知识库'"
                    width="480px" destroy-on-close @submit="onWikiSubmit" @closed="resetWikiForm">
            <form class="admin-form-grid" novalidate @submit.prevent="onWikiSubmit">
                <label class="admin-form-field">
                    <span class="admin-form-label">标题 <span class="admin-form-required">*</span></span>
                    <Input v-model="wikiForm.title" placeholder="请输入知识库标题（1-20字）" maxlength="20"
                           @update:model-value="wikiErrors.title = ''" />
                    <p v-if="wikiErrors.title" class="admin-form-error">{{ wikiErrors.title }}</p>
                </label>

                <div class="admin-form-field">
                    <span class="admin-form-label">封面 <span class="admin-form-required">*</span></span>
                    <label class="admin-upload-box">
                        <img v-if="wikiForm.cover" :src="wikiForm.cover" alt="知识库封面" />
                        <span v-else class="admin-upload-placeholder">
                            <Upload :size="18" aria-hidden="true" />
                            <span>上传封面</span>
                        </span>
                        <input type="file" accept="image/*" @change="handleCoverFileChange" />
                    </label>
                    <p v-if="wikiErrors.cover" class="admin-form-error">{{ wikiErrors.cover }}</p>
                </div>

                <label class="admin-form-field">
                    <span class="admin-form-label">摘要 <span class="admin-form-required">*</span></span>
                    <textarea v-model="wikiForm.summary" class="admin-textarea" rows="3" maxlength="30"
                              placeholder="请输入知识库摘要（1-30字）" @input="wikiErrors.summary = ''" />
                    <div class="wiki-field-meta">
                        <p v-if="wikiErrors.summary" class="admin-form-error">{{ wikiErrors.summary }}</p>
                        <span class="wiki-char-count">{{ wikiForm.summary.length }} / 30</span>
                    </div>
                </label>
            </form>
        </FormDialog>

        <!-- 目录编辑（复用 BeUI SortableList 目录弹窗） -->
        <CreatorWikiCatalogDialog ref="editCatalogDialogRef" scope="admin" @saved="getTableData" />

        <Teleport to="body">
            <div v-if="previewImage" class="admin-lightbox-backdrop" @click="previewImage = ''">
                <button type="button" class="admin-lightbox-close" aria-label="关闭预览"
                        @click.stop="previewImage = ''">
                    <X :size="20" aria-hidden="true" />
                </button>
                <img :src="previewImage" alt="封面预览" class="admin-lightbox-img" @click.stop />
            </div>
        </Teleport>
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader, Switch } from 'beui-vue'
import { BookOpen, ListTree, Pencil, Plus, Search, Upload, X } from 'lucide-vue-next'
import FormDialog from '@/components/FormDialog.vue'
import CreatorWikiCatalogDialog from '@/components/CreatorWikiCatalogDialog.vue'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import {
    addWiki, deleteWiki, getWikiPageList, updateWiki, updateWikiIsPublish, updateWikiIsTop
} from '@/api/admin/wiki'
import { uploadFile } from '@/api/admin/file'
import { showMessage } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'

const deleteLabels = { delete: '删除知识库', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const searchWikiTitle = ref('')
const pickDate = ref([])
const previewImage = ref('')
const wikiDialogRef = ref(null)
const editCatalogDialogRef = ref(null)
const isEditMode = ref(false)

const wikiForm = reactive({ id: null, title: '', cover: '', summary: '' })
const wikiErrors = reactive({ title: '', cover: '', summary: '' })

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getWikiPageList,
    searchParams: () => ({
        title: searchWikiTitle.value,
        startDate: pickDate.value?.[0] || null,
        endDate: pickDate.value?.[1] || null
    })
})

/**
 * 切换知识库分页页码并加载对应页数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 重置筛选条件并回到第一页。
 */
function reset() {
    pickDate.value = []
    searchWikiTitle.value = ''
    searchTableData()
}

/**
 * 清理知识库新增/编辑表单与校验错误状态。
 */
function resetWikiForm() {
    Object.assign(wikiForm, { id: null, title: '', cover: '', summary: '' })
    Object.assign(wikiErrors, { title: '', cover: '', summary: '' })
}

/**
 * 打开新增知识库弹窗。
 */
function addWikiBtnClick() {
    isEditMode.value = false
    resetWikiForm()
    wikiDialogRef.value?.open()
}

/**
 * 打开编辑知识库弹窗并回填当前记录。
 */
function showEditWikiDialog(row) {
    isEditMode.value = true
    Object.assign(wikiForm, {
        id: row.id,
        title: row.title || '',
        cover: row.cover || '',
        summary: row.summary || ''
    })
    Object.assign(wikiErrors, { title: '', cover: '', summary: '' })
    wikiDialogRef.value?.open()
}

/**
 * 上传知识库封面图片并回填封面 URL。
 */
async function handleCoverFileChange(event) {
    const file = event.target.files?.[0]
    event.target.value = ''
    if (!file) return
    const formData = new FormData()
    formData.append('file', file)
    try {
        const res = await uploadFile(formData)
        if (!res.success) {
            showMessage(res.message || '上传失败', 'error')
            return
        }
        wikiForm.cover = res.data.url
        wikiErrors.cover = ''
        showMessage('上传成功')
    } catch {
        // 错误由拦截器统一提示
    }
}

/**
 * 校验知识库表单必填项与字数限制。
 */
function validateWikiForm() {
    const title = wikiForm.title.trim()
    const summary = wikiForm.summary.trim()
    wikiErrors.title = !title ? '请输入标题' : (title.length > 20 ? '标题不能超过 20 个字符' : '')
    wikiErrors.cover = wikiForm.cover ? '' : '请上传封面'
    wikiErrors.summary = !summary ? '请输入摘要' : (summary.length > 30 ? '摘要不能超过 30 个字符' : '')
    return !wikiErrors.title && !wikiErrors.cover && !wikiErrors.summary
}

/**
 * 提交新增或编辑知识库请求。
 */
async function onWikiSubmit() {
    if (!validateWikiForm()) return
    wikiDialogRef.value?.showBtnLoading()
    try {
        const payload = {
            id: wikiForm.id,
            title: wikiForm.title.trim(),
            cover: wikiForm.cover,
            summary: wikiForm.summary.trim()
        }
        const res = isEditMode.value ? await updateWiki(payload) : await addWiki(payload)
        if (!res.success) {
            showMessage(res.message, 'error')
            return
        }
        showMessage(isEditMode.value ? '更新成功' : '添加成功')
        wikiDialogRef.value?.close()
        getTableData()
    } finally {
        wikiDialogRef.value?.closeBtnLoading()
    }
}

/**
 * 打开知识库目录整理弹窗。
 */
function showEditWikiCatalogDialog(row) {
    editCatalogDialogRef.value?.open(row)
}

/**
 * 切换知识库置顶状态，失败时回滚当前行状态。
 */
async function handleIsTopChange(row, nextVal) {
    const prevVal = Boolean(row.isTop)
    row.isTop = nextVal
    try {
        const res = await updateWikiIsTop({ id: row.id, isTop: nextVal })
        if (res.success === false) {
            row.isTop = prevVal
            showMessage(res.message, 'error')
            return
        }
        showMessage(nextVal ? '置顶成功' : '已取消置顶')
    } catch {
        row.isTop = prevVal
    }
}

/**
 * 切换知识库发布状态并刷新列表。
 */
async function handleIsPublishChange(row, nextVal) {
    const prevVal = Boolean(row.isPublish)
    row.isPublish = nextVal
    try {
        const res = await updateWikiIsPublish({ id: row.id, isPublish: nextVal })
        if (res.success === false) {
            row.isPublish = prevVal
            showMessage(res.message, 'error')
            return
        }
        showMessage(nextVal ? '发布成功' : '已取消发布')
        getTableData()
    } catch {
        row.isPublish = prevVal
    }
}

/**
 * 行内二次确认后删除知识库并刷新当前列表。
 */
async function deleteWikiSubmit(row) {
    const res = await deleteWiki(row.id)
    if (res.success === false) {
        showMessage(res.message, 'error')
        throw new Error(res.message || '删除知识库失败')
    }
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

getTableData()
</script>

<style scoped>
.wiki-title-text {
    font-weight: 500;
    color: var(--admin-text);
}

.wiki-field-meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
}

.wiki-char-count {
    margin-left: auto;
    font-size: 12px;
    color: var(--admin-muted);
    font-variant-numeric: tabular-nums;
}
</style>
