<template>
    <div class="creator-wiki-page">
        <form class="creator-list-filters" @submit.prevent="searchWikis">
            <Input v-model="searchTitle" class="creator-filter-search" placeholder="搜索知识库标题" aria-label="搜索知识库标题">
                <template #leftIcon><Search :size="16" aria-hidden="true" /></template>
            </Input>
            <CreatorDatePicker v-model="pickDate" :presets="datePresets" class="creator-filter-date" />
            <div class="creator-list-actions">
                <ButtonBase type="submit" variant="outline" :disabled="tableLoading">查询</ButtonBase>
                <ButtonBase variant="ghost" @click="resetSearch">重置</ButtonBase>
                <ButtonBase @click="showAddDialog"><Plus :size="16" aria-hidden="true" />新建知识库</ButtonBase>
            </div>
        </form>

        <Table class="creator-wiki-table" :data="tableData" :columns="columns" :get-row-id="row => String(row.id)"
               :loading="tableLoading" label="知识库列表" :labels="{ empty: '暂无知识库' }">
            <template #cell-number="{ index }">
                <span class="beui-table-number">{{ (current - 1) * size + index + 1 }}</span>
            </template>
            <template #cell-title="{ row }"><span class="wiki-ellipsis" :title="row.title">{{ row.title }}</span></template>
            <template #cell-cover="{ row }">
                <button v-if="row.cover" class="wiki-cover-button" type="button" aria-label="查看知识库封面"
                        @click="coverPreview = row.cover">
                    <img :src="row.cover" alt="" loading="lazy" />
                </button>
                <span v-else>—</span>
            </template>
            <template #cell-summary="{ row }"><span class="wiki-ellipsis" :title="row.summary">{{ row.summary }}</span></template>
            <template #cell-publish="{ row }">
                <Switch :checked="row.isPublish" :disabled="publishPending.has(row.id)" aria-label="发布状态"
                        @update:checked="updatePublishStatus(row, $event)" />
            </template>
            <template #cell-actions="{ row }">
                <div class="creator-table-actions">
                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                        <ButtonBase variant="ghost" size="icon" aria-label="编辑知识库" title="编辑知识库"
                                    @click="showUpdateDialog(row)">
                            <Pencil :size="16" aria-hidden="true" />
                        </ButtonBase>
                    </ClickBurst>
                    <ButtonBase variant="ghost" size="icon" aria-label="目录管理" title="目录管理"
                                @click="showCatalogDialog(row)">
                        <ListTree :size="16" aria-hidden="true" />
                    </ButtonBase>
                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                  :on-delete="() => handleDelete(row)" />
                </div>
            </template>
        </Table>

        <div class="creator-wiki-compact" :aria-busy="tableLoading">
            <div v-if="tableLoading" class="creator-list-loader" role="status" aria-label="加载中"><Loader variant="comet" /></div>
            <article v-for="(item, index) in tableData" :key="item.id" class="wiki-compact-item">
                <div class="wiki-compact-title">
                    <button v-if="item.cover" class="wiki-cover-button" type="button" aria-label="查看知识库封面"
                            @click="coverPreview = item.cover"><img :src="item.cover" alt="" loading="lazy" /></button>
                    <h2>{{ item.title }}</h2>
                </div>
                <p v-if="item.summary">{{ item.summary }}</p>
                <p class="wiki-compact-meta">#{{ (current - 1) * size + index + 1 }} · {{ item.createTime }}</p>
                <div class="wiki-compact-footer">
                    <Switch :checked="item.isPublish" :disabled="publishPending.has(item.id)" label="发布"
                            @update:checked="updatePublishStatus(item, $event)" />
                    <div class="creator-table-actions">
                        <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                            <ButtonBase variant="ghost" size="icon" aria-label="编辑知识库" title="编辑知识库"
                                        @click="showUpdateDialog(item)">
                                <Pencil :size="16" aria-hidden="true" />
                            </ButtonBase>
                        </ClickBurst>
                        <ButtonBase variant="ghost" size="icon" aria-label="目录管理" title="目录管理"
                                    @click="showCatalogDialog(item)">
                            <ListTree :size="16" aria-hidden="true" />
                        </ButtonBase>
                        <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                      :on-delete="() => handleDelete(item)" />
                    </div>
                </div>
            </article>
            <div v-if="!tableLoading && !tableData.length" class="creator-list-loader">暂无知识库</div>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading"
                           @page-change="goToPage" @size-change="handleSizeChange" />

        <CreatorDialog v-model="editorOpen" :title="isEditing ? '编辑知识库' : '新建知识库'"
                       :show-close="!saving && !uploading" :close-on-press-escape="!saving && !uploading">
            <form class="wiki-editor-form" @submit.prevent="handleSubmit">
                <Input v-model="wikiForm.title" label="标题" maxlength="50" :disabled="saving"
                       :error="titleError" @update:model-value="titleError = ''" />
                <div>
                    <span class="creator-field-label">封面</span>
                    <label class="creator-image-picker">
                        <img v-if="wikiForm.cover" :src="wikiForm.cover" alt="知识库封面" />
                        <span v-else>{{ uploading ? '上传中' : '上传封面' }}</span>
                        <input type="file" accept="image/*" aria-label="上传知识库封面"
                               :disabled="saving || uploading" @change="handleCoverChange" />
                    </label>
                </div>
                <label class="creator-editor-label">
                    <span>简介</span>
                    <textarea v-model="wikiForm.summary" class="creator-textarea" rows="3" maxlength="250" :disabled="saving" />
                </label>
                <div class="creator-dialog-actions">
                    <ButtonBase variant="outline" :disabled="saving || uploading" @click="editorOpen = false">取消</ButtonBase>
                    <ButtonBase type="submit" :disabled="saving || uploading">{{ saving ? '保存中' : '保存' }}</ButtonBase>
                </div>
            </form>
        </CreatorDialog>
        <CreatorDialog :model-value="Boolean(coverPreview)" title="知识库封面" width="720px"
                       @update:model-value="value => { if (!value) coverPreview = '' }">
            <img :src="coverPreview" class="wiki-cover-preview" alt="知识库封面" />
        </CreatorDialog>
        <CreatorWikiCatalogDialog ref="catalogDialogRef" @saved="loadWikis" />
    </div>
</template>

<script setup>
import { inject, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { format, subDays } from 'date-fns'
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader, Switch, Table } from 'beui-vue'
import { ListTree, Pencil, Plus, Search } from 'lucide-vue-next'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorWikiCatalogDialog from '@/components/CreatorWikiCatalogDialog.vue'
import { uploadFile } from '@/api/admin/file'
import {
    getCreatorWikiPageList, addCreatorWiki, updateCreatorWiki, deleteCreatorWiki, updateCreatorWikiPublishStatus
} from '@/api/creator/wiki'

const showMessage = inject('showFrontendToast')
const route = useRoute()
const router = useRouter()
const searchTitle = ref('')
const pickDate = ref([])
const today = new Date()
const datePresets = [[7, '最近一周'], [30, '最近一个月'], [90, '最近三个月']].map(([days, label]) => ({
    label,
    value: { from: format(subDays(today, days), 'yyyy-MM-dd'), to: format(today, 'yyyy-MM-dd') }
}))
const tableLoading = ref(false)
const tableData = ref([])
const current = ref(1)
const total = ref(0)
const size = ref(10)
const deleteLabels = {
    delete: '删除知识库',
    confirm: '确认删除',
    cancel: '取消删除',
    deleting: '删除中',
    deleted: '已删除'
}
const columns = [
    { key: 'number', header: 'ID', width: '48px', align: 'center' },
    { key: 'title', header: '标题', width: '120px' },
    { key: 'cover', header: '封面', width: '52px' },
    { key: 'summary', header: '简介' },
    { key: 'publish', header: '发布', width: '70px', align: 'center' },
    { key: 'createTime', header: '创建时间', width: '150px' },
    { key: 'actions', header: '操作', width: '190px', align: 'right' }
]
const coverPreview = ref('')
const catalogDialogRef = ref(null)
const editorOpen = ref(false)
const isEditing = ref(false)
const saving = ref(false)
const uploading = ref(false)
const publishPending = reactive(new Set())
const titleError = ref('')
const wikiForm = reactive({ id: null, title: '', cover: '', summary: '' })
let listRequest = 0

/**
 * 根据标题和完整日期范围加载当前页，在删除最后一条后回到有效页。
 */
async function loadWikis() {
    const request = ++listRequest
    tableLoading.value = true
    try {
        const res = await getCreatorWikiPageList({
            current: current.value, size: size.value, title: searchTitle.value,
            startDate: pickDate.value[0] || null, endDate: pickDate.value[1] || null
        })
        if (request !== listRequest || !res.success) return
        tableData.value = res.data || []
        total.value = res.total
        size.value = res.size
        const lastPage = Math.max(1, Math.ceil(total.value / size.value))
        current.value = Math.min(res.current, lastPage)
        if (res.current > lastPage) await loadWikis()
    } catch {
        // 请求失败时保留已显示的列表。
    } finally {
        if (request === listRequest) tableLoading.value = false
    }
}

/**
 * 从第一页查询当前筛选条件下的知识库。
 */
function searchWikis() {
    current.value = 1
    loadWikis()
}

/**
 * 清除标题和日期范围，恢复知识库列表。
 */
function resetSearch() {
    searchTitle.value = ''
    pickDate.value = []
    searchWikis()
}

/**
 * 应用每页条数并回到第一页。
 */
function handleSizeChange(value) {
    size.value = value
    searchWikis()
}

/**
 * 加载分页控件选中的知识库列表页。
 */
function goToPage(page) {
    current.value = page
    loadWikis()
}

/**
 * 打开干净的知识库新建表单。
 */
function showAddDialog() {
    showUpdateDialog(null)
}

/**
 * 用所选知识库填充表单，未选择记录时进入新建流程。
 */
function showUpdateDialog(row) {
    isEditing.value = Boolean(row)
    Object.assign(wikiForm, { id: row?.id ?? null, title: row?.title || '', cover: row?.cover || '', summary: row?.summary || '' })
    titleError.value = ''
    editorOpen.value = true
}

/**
 * 上传选中的知识库封面并显示最新预览。
 */
async function handleCoverChange(event) {
    const file = event.target.files[0]
    event.target.value = ''
    if (!file || uploading.value) return
    uploading.value = true
    try {
        const data = new FormData()
        data.append('file', file)
        const result = await uploadFile(data)
        if (result.success) {
            wikiForm.cover = result.data.url
            showMessage('封面上传成功')
        }
    } catch {
        // 上传失败由请求层提示。
    } finally {
        uploading.value = false
    }
}

/**
 * 校验知识库标题，并按编辑或新建状态提交表单。
 */
async function handleSubmit() {
    if (saving.value || uploading.value) return
    if (!wikiForm.title.trim()) {
        titleError.value = '请输入知识库标题'
        return
    }
    saving.value = true
    try {
        const submit = isEditing.value ? updateCreatorWiki : addCreatorWiki
        const result = await submit(wikiForm)
        if (!result.success) return
        showMessage(isEditing.value ? '更新成功' : '创建成功')
        editorOpen.value = false
        await loadWikis()
    } catch {
        // 保留已输入的内容，允许再次提交。
    } finally {
        saving.value = false
    }
}

/**
 * 在行内确认后删除知识库，并重新加载当前页。
 */
async function handleDelete(row) {
    const result = await deleteCreatorWiki(row.id)
    if (!result.success) throw new Error('删除知识库失败')
    showMessage('删除成功')
    await loadWikis()
}

/**
 * 在服务端确认后更新发布开关，防止短时间发出重复请求。
 */
async function updatePublishStatus(row, value) {
    if (publishPending.has(row.id)) return
    publishPending.add(row.id)
    try {
        const result = await updateCreatorWikiPublishStatus(row.id, value)
        if (result.success) {
            const currentRow = tableData.value.find(item => item.id === row.id)
            if (currentRow) currentRow.isPublish = value
            showMessage(value ? '已发布' : '已取消发布')
        }
    } catch {
        // 请求失败时开关保留原状态。
    } finally {
        publishPending.delete(row.id)
    }
}

/**
 * 打开保留拖拽整理能力的目录弹窗。
 */
function showCatalogDialog(row) {
    catalogDialogRef.value?.open(row)
}

loadWikis()

watch(() => route.query.action, action => {
    if (action !== 'create') return
    showAddDialog()
    const nextQuery = { ...route.query }
    delete nextQuery.action
    router.replace({ query: nextQuery })
}, { immediate: true, flush: 'post' })
</script>

<style scoped>
.creator-wiki-page { display: grid; gap: 20px; min-width: 0; container-type: inline-size; }
.creator-wiki-table { min-width: 0; }
.creator-wiki-compact { display: none; }
.wiki-ellipsis { display: block; max-width: 140px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.wiki-cover-button { display: inline-flex; }
.wiki-cover-button img { width: 28px; height: 28px; border-radius: 5px; object-fit: cover; }
.wiki-compact-item { display: grid; gap: 8px; padding: 16px 0; border-bottom: 1px solid var(--beui-border); }
.wiki-compact-title, .wiki-compact-footer { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.wiki-compact-title h2 { font-size: 15px; font-weight: 650; overflow-wrap: anywhere; }
.wiki-compact-item p { color: var(--beui-muted-foreground); overflow-wrap: anywhere; }
.wiki-compact-meta { font-size: 12px; }
.wiki-compact-footer { justify-content: space-between; }
.wiki-editor-form { display: grid; gap: 16px; }
.wiki-cover-preview { width: 100%; max-height: 70dvh; object-fit: contain; }
@container (max-width: 760px) {
    .creator-wiki-table { display: none; }
    .creator-wiki-compact { display: block; }
}
</style>
