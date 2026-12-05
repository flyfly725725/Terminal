<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card admin-surface-card--flush" aria-label="文章筛选与操作">
            <div class="article-tabs-bar">
                <Tabs :model-value="String(articleStatus ?? 'all')" variant="underline"
                      @update:model-value="changeStatus($event === 'all' ? null : Number($event))">
                    <TabsList aria-label="文章发布状态">
                        <TabsTrigger v-for="item in statusOptions" :key="item.label"
                                     :value="String(item.value ?? 'all')">
                            {{ item.label }}
                        </TabsTrigger>
                    </TabsList>
                </Tabs>
                <span class="article-result-count">共 {{ total }} 篇文章</span>
            </div>

            <form class="admin-toolbar article-filters" @submit.prevent="searchTableData">
                <Input v-model="searchArticleTitle" class="admin-toolbar-input"
                       placeholder="搜索文章标题" aria-label="文章标题">
                    <template #leftIcon>
                        <Search :size="15" aria-hidden="true" />
                    </template>
                </Input>

                <CreatorSelect class="admin-toolbar-select" :model-value="articleSourceType"
                               :options="sourceOptions" label="文章来源"
                               @update:model-value="handleSourceChange" />

                <CreatorDatePicker v-model="pickDate" class="admin-toolbar-date" label="选择创建日期" />

                <div class="admin-toolbar-actions">
                    <ButtonBase type="submit" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase type="button" variant="outline" @click="reset">重置</ButtonBase>
                </div>

                <div class="admin-toolbar-spacer">
                    <ButtonBase type="button" @click="articleEditorRef?.openCreate()">
                        <PenLine :size="15" aria-hidden="true" />
                        写文章
                    </ButtonBase>
                </div>
            </form>
        </section>

        <section class="admin-surface-card admin-surface-card--table" aria-label="文章列表">
            <div class="admin-table-shell">
                <div v-if="tableLoading" class="admin-table-loading" role="status" aria-label="加载中">
                    <Loader variant="comet" :size="22" />
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th style="width: 72px;">ID</th>
                            <th style="min-width: 280px;">文章</th>
                            <th style="width: 96px;">来源</th>
                            <th style="width: 96px;">状态</th>
                            <th class="is-center" style="width: 84px;">置顶</th>
                            <th style="min-width: 110px;">创建人</th>
                            <th style="width: 172px;">创建时间</th>
                            <th class="is-right" style="width: 168px;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="row in tableData" :key="row.id">
                            <td class="admin-cell-num">{{ row.id }}</td>
                            <td>
                                <div class="article-identity">
                                    <button v-if="row.cover" type="button"
                                            class="admin-thumb admin-thumb--cover admin-thumb-button"
                                            :aria-label="'预览封面：' + row.title"
                                            @click="previewImage = row.cover">
                                        <img :src="row.cover" :alt="row.title" loading="lazy" />
                                    </button>
                                    <span v-else class="admin-thumb admin-thumb--cover article-placeholder">
                                        <FileText :size="18" aria-hidden="true" />
                                    </span>
                                    <router-link :to="{ path: '/article/' + row.id, query: { preview: '1' } }"
                                                 class="article-title">
                                        {{ row.title }}
                                    </router-link>
                                </div>
                            </td>
                            <td>
                                <ArticleSourceInfo v-if="row.sourceType" :source-type="row.sourceType" />
                                <span v-else class="article-muted">未标注</span>
                            </td>
                            <td>
                                <span class="admin-badge"
                                      :class="row.isPublish ? 'admin-badge--success' : 'admin-badge--warning'">
                                    {{ row.isPublish ? '已发布' : '草稿' }}
                                </span>
                            </td>
                            <td class="is-center">
                                <Switch :checked="Boolean(row.isTop)" :disabled="pendingTopIds.has(row.id)"
                                        :aria-label="'置顶文章：' + row.title"
                                        @update:checked="val => handleIsTopChange(row, val)" />
                            </td>
                            <td>
                                <span class="admin-cell-truncate" :title="row.creatorNickName || '—'">
                                    {{ row.creatorNickName || '—' }}
                                </span>
                            </td>
                            <td class="admin-cell-num">{{ row.createTime || '—' }}</td>
                            <td class="is-right">
                                <div class="admin-row-actions">
                                    <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                                        <ButtonBase variant="ghost" size="icon" aria-label="编辑文章" title="编辑文章"
                                                    @click="articleEditorRef?.openEdit(row.id)">
                                            <Pencil :size="16" aria-hidden="true" />
                                        </ButtonBase>
                                    </ClickBurst>
                                    <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                                  :on-delete="() => deleteArticleSubmit(row)" />
                                </div>
                            </td>
                        </tr>
                        <tr v-if="!tableLoading && !tableData.length">
                            <td colspan="8" class="admin-table-empty">暂无符合条件的文章</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="篇"
                               @page-change="handlePageChange" @size-change="handleSizeChange" />
        </section>

        <ArticleEditorDialog ref="articleEditorRef" scope="admin" beui @saved="getTableData" />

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
import { ButtonBase, ClickBurst, DeleteButton, Input, Loader, Switch, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { FileText, PenLine, Pencil, Search, X } from 'lucide-vue-next'
import CreatorDatePicker from '@/layouts/creator/components/CreatorDatePicker.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import { deleteArticle, getArticlePageList, updateArticleIsTop } from '@/api/admin/article'
import { showMessage } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { ARTICLE_SOURCE_OPTIONS } from '@/composables/articleSource'

const deleteLabels = { delete: '删除文章', confirm: '确认删除', cancel: '取消', deleting: '删除中', deleted: '已删除' }
const searchArticleTitle = ref('')
const articleStatus = ref(null)
const articleSourceType = ref(null)
const pickDate = ref([])
const articleEditorRef = ref(null)
const previewImage = ref('')
const pendingTopIds = reactive(new Set())

const sourceOptions = [{ label: '全部文章来源', value: null }, ...ARTICLE_SOURCE_OPTIONS]
const statusOptions = [
    { label: '全部文章', value: null },
    { label: '已发布', value: 1 },
    { label: '草稿', value: 0 }
]

const {
    tableData, tableLoading, current, size, total,
    getTableData, searchTableData, handleSizeChange
} = useCrudTable({
    fetchApi: getArticlePageList,
    searchParams: () => ({
        title: searchArticleTitle.value,
        status: articleStatus.value,
        sourceType: articleSourceType.value ?? null,
        startDate: pickDate.value?.[0] || null,
        endDate: pickDate.value?.[1] || null
    })
})

/**
 * 切换文章发布状态筛选并重新查询第一页数据。
 */
function changeStatus(status) {
    articleStatus.value = status
    searchTableData()
}

/**
 * 切换文章来源筛选后立即刷新列表。
 */
function handleSourceChange(value) {
    articleSourceType.value = value
    searchTableData()
}

/**
 * 切换分页页码并拉取目标页文章数据。
 */
function handlePageChange(page) {
    current.value = page
    getTableData()
}

/**
 * 清空全部文章筛选条件并恢复第一页。
 */
function reset() {
    searchArticleTitle.value = ''
    articleStatus.value = null
    articleSourceType.value = null
    pickDate.value = []
    searchTableData()
}

/**
 * 行内二次确认后删除文章并刷新列表，删除当前页末条时自动回退上一页。
 */
async function deleteArticleSubmit(row) {
    const res = await deleteArticle(row.id)
    if (!res.success) throw new Error(res.message || '删除文章失败')
    showMessage('删除成功')
    if (tableData.value.length === 1 && current.value > 1) current.value--
    await getTableData()
}

/**
 * 保存文章置顶状态，防止重复提交，并在失败时回滚开关状态。
 */
async function handleIsTopChange(row, nextVal) {
    const prevVal = Boolean(row.isTop)
    row.isTop = nextVal
    pendingTopIds.add(row.id)
    try {
        const res = await updateArticleIsTop({ id: row.id, isTop: nextVal })
        if (res.success) {
            showMessage(nextVal ? '置顶成功' : '已取消置顶')
        } else {
            row.isTop = prevVal
        }
    } catch {
        row.isTop = prevVal
    } finally {
        pendingTopIds.delete(row.id)
    }
}

getTableData()
</script>

<style scoped>
.article-tabs-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 8px 20px 0;
    border-bottom: 1px solid var(--admin-border);
}

.article-result-count {
    margin-bottom: 8px;
    color: var(--admin-secondary);
    font-size: 12px;
    white-space: nowrap;
}

.article-filters {
    padding: 16px 20px;
}

.article-identity {
    display: flex;
    align-items: center;
    gap: 12px;
}

.article-placeholder {
    background: var(--admin-accent-soft);
    color: var(--admin-accent);
}

.article-title {
    color: var(--admin-text);
    font-size: 14px;
    font-weight: 500;
    text-decoration: none;
}

.article-title:hover {
    color: var(--admin-accent);
}

.article-muted {
    color: var(--admin-muted);
    font-size: 12px;
}

@media (max-width: 767px) {
    .article-tabs-bar {
        padding: 8px 14px 0;
    }

    .article-result-count {
        display: none;
    }

    .article-filters {
        padding: 14px;
    }
}
</style>
