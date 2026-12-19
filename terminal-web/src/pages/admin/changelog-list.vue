<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card" aria-label="更新日志筛选">
            <form class="admin-toolbar admin-filter-bar" @submit.prevent="applyFilters">
                <Input v-model="filters.keyword" class="admin-toolbar-input" maxlength="120"
                       aria-label="搜索版本号或标题" placeholder="搜索版本号或标题">
                    <template #leftIcon><Search :size="15" aria-hidden="true" /></template>
                </Input>
                <CreatorSelect v-model="filters.status" class="admin-toolbar-select"
                               :options="statusFilterOptions" label="发布状态" />
                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="busy">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" :disabled="busy" @click="resetFilters">重置</ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="更新日志列表">
            <div class="admin-section-bar">
                <ButtonBase :disabled="busy" @click="openEditor()">
                    <Plus :size="15" aria-hidden="true" />
                    新增日志
                </ButtonBase>
            </div>

            <Table class="changelog-table" :data="tableData" :columns="columns" :get-row-id="row => row.id"
                   :height="tableHeight" :row-height="52" :min-column-width="100"
                   :loading="tableLoading" label="更新日志列表">
                <template #empty>暂无符合条件的更新日志</template>
                <template #cell-version="{ row }">
                    <span class="changelog-code changelog-truncate" :title="row.version">{{ row.version }}</span>
                </template>
                <template #cell-title="{ row }">
                    <div class="changelog-cell-title">
                        <span class="changelog-truncate" :title="row.title">{{ row.title }}</span>
                        <span v-if="row.isMilestone" class="changelog-tag changelog-tag--milestone">重要更新</span>
                    </div>
                </template>
                <template #cell-scopes="{ row }">
                    <div v-if="row.scopes.length" class="changelog-scope-cell" :title="row.scopes.join('、')">
                        <span v-for="scope in row.scopes" :key="scope" class="changelog-tag">{{ scope }}</span>
                    </div>
                    <span v-else>—</span>
                </template>
                <template #cell-releaseDate="{ row }">
                    <time class="changelog-code" :datetime="row.releaseDate">{{ row.releaseDate }}</time>
                </template>
                <template #cell-status="{ row }">
                    <span class="admin-badge" :class="row.status === 1 ? 'admin-badge--success' : ''">
                        {{ row.status === 1 ? '已发布' : '草稿' }}
                    </span>
                </template>
                <template #cell-updateTime="{ row }">
                    <span class="changelog-code">{{ row.updateTime }}</span>
                </template>
                <template #cell-actions="{ row }">
                    <div class="admin-row-actions">
                        <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                            <ButtonBase variant="ghost" size="icon" aria-label="编辑日志" title="编辑日志"
                                        :disabled="busy" @click="openEditor(row)">
                                <Pencil :size="16" aria-hidden="true" />
                            </ButtonBase>
                        </ClickBurst>
                        <ClickBurst origin="center" :count="4" :spread="12"
                                    :colors="[row.status === 1 ? 'var(--beui-warning-text)' : 'var(--beui-success)']">
                            <ButtonBase variant="ghost" size="icon"
                                        :aria-label="row.status === 1 ? '转为草稿' : '发布日志'"
                                        :title="row.status === 1 ? '转为草稿' : '发布日志'"
                                        :disabled="busy" @click="toggleStatus(row)">
                                <EyeOff v-if="row.status === 1" :size="16" aria-hidden="true" />
                                <Send v-else :size="16" aria-hidden="true" />
                            </ButtonBase>
                        </ClickBurst>
                        <DeleteButton :labels="deleteLabels" :disabled="busy" :on-delete="() => deleteLog(row)" />
                    </div>
                </template>
            </Table>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="busy" unit="条"
                               @page-change="goToPage" @size-change="handleSizeChange" />
        </section>

        <CreatorDialog v-model="editorOpen" :title="form.id == null ? '新增日志' : '编辑日志'"
                       width="680px" :before-close="closeEditor">
            <form class="changelog-form" @submit.prevent="saveLog">
                <fieldset class="changelog-fields" :disabled="saving">
                    <Input v-model="form.version" label="版本号" placeholder="如 v2.4.0" maxlength="32" required />
                    <Input v-model="form.title" label="标题" maxlength="120" required />
                    <div class="creator-editor-label">
                        <span>发布日期</span>
                        <CreatorDatePicker v-model="form.releaseDate" mode="single" label="选择发布日期" />
                    </div>
                    <div class="creator-editor-label">
                        <span>发布状态</span>
                        <CreatorSelect v-model="form.status" :options="statusOptions" label="发布状态" />
                    </div>
                    <Input v-model="form.scope" class="changelog-field-wide" label="影响范围"
                           placeholder="如 PC端,管理后台,后端" maxlength="120" />
                    <div class="changelog-field-wide">
                        <Switch :checked="form.isMilestone === 1" label="重要更新"
                                @update:checked="form.isMilestone = $event ? 1 : 0" />
                    </div>
                    <label class="creator-editor-label changelog-field-wide">
                        <span>更新明细（Markdown）</span>
                        <textarea v-model="form.content" class="creator-textarea changelog-code" rows="7" required />
                    </label>
                </fieldset>

                <p v-if="formError" class="creator-field-error" role="alert">{{ formError }}</p>
                <div class="changelog-dialog-actions">
                    <ButtonBase type="button" variant="outline" :disabled="saving" @click="editorOpen = false">
                        取消
                    </ButtonBase>
                    <ButtonBase type="submit" :disabled="saving">{{ saving ? '保存中' : '保存' }}</ButtonBase>
                </div>
            </form>
        </CreatorDialog>
    </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ButtonBase, ClickBurst, DeleteButton, Input, Switch, Table } from 'beui-vue'
import { EyeOff, Pencil, Plus, Search, Send } from 'lucide-vue-next'
import '@/assets/changelog.css'
import {
    addAdminChangelog, deleteAdminChangelog, getAdminChangelogPageList,
    updateAdminChangelog, updateAdminChangelogStatus
} from '@/api/admin/changelog'
import { showAdaptiveMessage } from '@/composables/frontendToast'
import { useCrudTable } from '@/composables/useCrudTable'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'

const emptyFilters = { keyword: '', status: null }
const filters = reactive({ ...emptyFilters })
const appliedFilters = ref({ ...emptyFilters })
const statusOptions = [{ value: 1, label: '已发布' }, { value: 0, label: '草稿' }]
const statusFilterOptions = [{ value: null, label: '全部状态' }, ...statusOptions]
const deleteLabels = { delete: '删除日志', confirm: '确认删除', cancel: '取消删除', deleting: '删除中', deleted: '已删除' }
const columns = [
    { key: 'version', header: '版本号', width: '130px' },
    { key: 'title', header: '标题', width: '290px' },
    { key: 'scopes', header: '影响范围', width: '220px' },
    { key: 'releaseDate', header: '发布日期', width: '124px' },
    { key: 'status', header: '状态', width: '100px' },
    { key: 'updateTime', header: '更新时间', width: '184px' },
    { key: 'actions', header: '操作', width: '148px', align: 'right' }
]
const emptyForm = {
    id: null, version: '', title: '', content: '', scope: '', isMilestone: 0, status: 1, releaseDate: ''
}
const editorOpen = ref(false)
const saving = ref(false)
const rowAction = ref(false)
const formError = ref('')
const form = ref({ ...emptyForm })
const {
    tableData, tableLoading, current, size, total, getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getAdminChangelogPageList,
    searchParams: () => appliedFilters.value
})
const busy = computed(() => tableLoading.value || rowAction.value || saving.value)
const tableHeight = computed(() => Math.min(480, 42 + Math.max(2, tableData.value.length) * 52))

/**
 * 将编辑中的筛选条件应用到列表，并从第一页开始查询。
 */
function applyFilters() {
    appliedFilters.value = { ...filters, keyword: filters.keyword.trim() }
    return searchTableData()
}

/**
 * 清空查询条件并重新读取第一页日志。
 */
function resetFilters() {
    Object.assign(filters, emptyFilters)
    return applyFilters()
}

/**
 * 使用已应用的筛选条件加载指定页。
 */
function goToPage(page) {
    current.value = page
    return getTableData()
}

/**
 * 刷新操作后的列表，当前页因日志移出而消失时返回最后一页。
 */
async function refreshList() {
    await getTableData()
    const lastPage = Math.max(1, Math.ceil(total.value / size.value))
    if (current.value > lastPage) await goToPage(lastPage)
}

/**
 * 为新增初始化表单，编辑时从当前行恢复正文和发布设置。
 */
function openEditor(row) {
    if (busy.value) return
    formError.value = ''
    form.value = row ? {
        id: row.id,
        version: row.version,
        title: row.title,
        content: row.content,
        scope: row.scopes.join(','),
        isMilestone: row.isMilestone,
        status: row.status,
        releaseDate: row.releaseDate
    } : { ...emptyForm }
    editorOpen.value = true
}

/**
 * 等待正在提交的修改完成，防止重开弹窗时丢失表单反馈。
 */
function closeEditor(done) {
    if (!saving.value) done()
}

/**
 * 校验必填信息并保留 Markdown 原文，按表单是否包含日志 ID 选择新增或编辑。
 */
async function saveLog() {
    if (saving.value) return

    const { id, ...data } = form.value
    data.version = data.version.trim()
    data.title = data.title.trim()
    formError.value = ''
    if (!data.version || !data.title || !data.releaseDate || !data.content.trim()) {
        formError.value = '请填写版本号、标题、发布日期和更新明细'
        return
    }
    if (new TextEncoder().encode(data.content).length > 65535) {
        formError.value = '更新明细最多支持 65,535 字节'
        return
    }

    saving.value = true
    try {
        const res = id == null ? await addAdminChangelog(data) : await updateAdminChangelog({ ...data, id })
        if (!res.success) {
            formError.value = res.message || '更新日志保存失败'
            return
        }
        editorOpen.value = false
        showAdaptiveMessage(id == null ? '已新增更新日志' : '已保存更新日志')
        await refreshList()
    } catch (error) {
        formError.value = error?.response?.data?.message || error?.message || '更新日志保存失败'
    } finally {
        saving.value = false
    }
}

/**
 * 仅切换当前行的公开状态，刷新列表以应用当前状态筛选。
 */
async function toggleStatus(row) {
    if (busy.value) return
    const status = row.status === 1 ? 0 : 1
    rowAction.value = true
    try {
        const res = await updateAdminChangelogStatus(row.id, status)
        if (res.success) {
            showAdaptiveMessage(status === 1 ? '已发布更新日志' : '已转为草稿')
            await refreshList()
        }
    } catch {
        // 请求拦截器统一提示失败原因。
    } finally {
        rowAction.value = false
    }
}

/**
 * 在行内二次确认后逻辑删除日志，并刷新尚可管理的记录。
 */
async function deleteLog(row) {
    if (busy.value) return
    rowAction.value = true
    try {
        const res = await deleteAdminChangelog(row.id)
        if (!res.success) throw new Error(res.message || '删除更新日志失败')
        showAdaptiveMessage('已删除更新日志')
        await refreshList()
    } finally {
        rowAction.value = false
    }
}

getTableData()
</script>

<style scoped>
.changelog-table {
    min-width: 0;
    margin-bottom: 14px;
}

.changelog-cell-title,
.changelog-scope-cell {
    display: flex;
    align-items: center;
    gap: 6px;
    min-width: 0;
    overflow: hidden;
}

.changelog-cell-title .changelog-tag {
    flex-shrink: 0;
}

.changelog-scope-cell .changelog-tag {
    flex: 0 0 auto;
}

.changelog-truncate {
    display: block;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.changelog-fields {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    align-items: start;
    gap: 14px;
    min-width: 0;
}

.changelog-field-wide {
    grid-column: 1 / -1;
    min-width: 0;
}

.changelog-dialog-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 16px;
}

@media (max-width: 580px) {
    .admin-filter-bar .admin-toolbar-input,
    .admin-filter-bar .admin-toolbar-select {
        width: 100%;
    }

    .changelog-fields {
        grid-template-columns: minmax(0, 1fr);
    }
}
</style>
