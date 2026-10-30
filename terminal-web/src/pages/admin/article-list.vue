<template>
    <div class="admin-articles">
        <section class="admin-panel article-filter-panel" aria-label="文章筛选与操作">
            <div class="article-status-tabs" role="group" aria-label="文章发布状态">
                <button v-for="item in statusOptions" :key="String(item.value)" type="button"
                        :class="{ active: articleStatus === item.value }" :aria-pressed="articleStatus === item.value"
                        @click="changeStatus(item.value)">{{ item.label }}</button>
                <span class="article-result-count">共 {{ total }} 篇文章</span>
            </div>
            <el-form class="article-filters admin-filter-bar" @submit.prevent="searchTableData">
                <el-input v-model="searchArticleTitle" placeholder="搜索文章标题" aria-label="文章标题">
                    <template #prefix><el-icon><Search /></el-icon></template>
                </el-input>
                <el-select v-model="articleSourceType" placeholder="全部文章来源" clearable aria-label="文章来源"
                           @change="searchTableData">
                    <el-option v-for="option in ARTICLE_SOURCE_OPTIONS" :key="option.value"
                               :label="option.label" :value="option.value" />
                </el-select>
                <el-date-picker v-model="pickDate" type="daterange" value-format="YYYY-MM-DD" :shortcuts="shortcuts"
                                range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
                <el-button type="primary" native-type="submit">查询</el-button>
                <el-button @click="reset">重置</el-button>
                <div class="article-create-action">
                    <el-button type="primary" :icon="EditPen" @click="articleEditorRef?.openCreate()">写文章</el-button>
                </div>
            </el-form>
        </section>
        <section class="admin-panel article-panel" aria-label="文章列表">
            <el-table :data="tableData" v-loading="tableLoading" class="article-table">
                <el-table-column prop="id" label="ID" width="78" />
                <el-table-column label="文章" min-width="300">
                    <template #default="{ row }">
                        <div class="article-identity">
                            <el-image v-if="row.cover" :src="row.cover" :preview-src-list="[row.cover]"
                                      preview-teleported fit="cover" class="article-cover" />
                            <span v-else class="article-cover article-placeholder"><el-icon><Document /></el-icon></span>
                            <router-link :to="{ path: '/article/' + row.id, query: { preview: '1' } }"
                                         class="article-title">{{ row.title }}</router-link>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column label="来源" width="90"><template #default="{ row }">
                    <ArticleSourceInfo v-if="row.sourceType" :source-type="row.sourceType" />
                    <span v-else>未标注</span>
                </template></el-table-column>
                <el-table-column label="状态" width="106"><template #default="{ row }">
                    <el-tag :type="row.isPublish ? 'success' : 'warning'" size="small">
                        {{ row.isPublish ? '已发布' : '草稿' }}</el-tag>
                </template></el-table-column>
                <el-table-column label="置顶" width="88" align="center"><template #default="{ row }">
                    <el-switch v-model="row.isTop" :loading="pendingTopIds.has(row.id)"
                               :aria-label="'置顶文章：' + row.title" @change="handleIsTopChange(row)" />
                </template></el-table-column>
                <el-table-column label="创建人" min-width="120" show-overflow-tooltip>
                    <template #default="{ row }">{{ row.creatorNickName || '—' }}</template>
                </el-table-column>
                <el-table-column prop="createTime" label="创建时间" width="174" />
                <el-table-column label="操作" width="130" fixed="right"><template #default="{ row }">
                    <el-button type="primary" link @click="articleEditorRef?.openEdit(row.id)">编辑</el-button>
                    <el-button type="danger" link @click="deleteArticleSubmit(row)">删除</el-button>
                </template></el-table-column>
            </el-table>
            <div class="article-pagination">
                <el-pagination v-model:current-page="current" v-model:page-size="size" :page-sizes="[10, 20, 50]"
                               :total="total" layout="total, sizes, prev, pager, next"
                               @size-change="handleSizeChange" @current-change="getTableData" />
            </div>
        </section>
        <ArticleEditorDialog ref="articleEditorRef" scope="admin" @saved="getTableData" />
    </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { Document, EditPen, Search } from '@element-plus/icons-vue'
import { deleteArticle, getArticlePageList, updateArticleIsTop } from '@/api/admin/article'
import { showMessage, showModel } from '@/composables/util'
import { useCrudTable } from '@/composables/useCrudTable'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { ARTICLE_SOURCE_OPTIONS } from '@/composables/articleSource'

const searchArticleTitle = ref('')
const articleStatus = ref(null)
const articleSourceType = ref(null)
const pickDate = ref(null)
const articleEditorRef = ref(null)
const pendingTopIds = reactive(new Set())
const shortcuts = [
    { text: '最近一周', days: 7 }, { text: '最近一个月', days: 30 }, { text: '最近三个月', days: 90 }
].map(item => ({
    text: item.text,
    value: () => {
        const end = new Date()
        const start = new Date()
        start.setDate(start.getDate() - item.days)
        return [start, end]
    }
}))
const statusOptions = [{ label: '全部文章', value: null }, { label: '已发布', value: 1 }, { label: '草稿', value: 0 }]
const { tableData, tableLoading, current, size, total, getTableData, searchTableData, handleSizeChange } = useCrudTable({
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
 * 切换发布状态时保留标题及日期条件，从第一页查询匹配文章。
 */
function changeStatus(status) {
    articleStatus.value = status
    searchTableData()
}

/**
 * 清空全部文章筛选条件并恢复第一页。
 */
function reset() {
    searchArticleTitle.value = ''
    articleStatus.value = null
    articleSourceType.value = null
    pickDate.value = null
    searchTableData()
}

/**
 * 管理员确认删除后刷新列表，删除末条记录时回到上一页。
 */
async function deleteArticleSubmit(row) {
    try {
        await showModel('是否确定要删除该文章？')
        const res = await deleteArticle(row.id)
        if (!res.success) return
        showMessage('删除成功')
        if (tableData.value.length === 1 && current.value > 1) current.value--
        await getTableData()
    } catch {
        // 用户取消操作或请求失败时保留列表，请求错误由统一拦截器提示。
    }
}

/**
 * 保存文章置顶状态，防止重复提交，并在失败时还原当前开关。
 */
async function handleIsTopChange(row) {
    pendingTopIds.add(row.id)
    try {
        const res = await updateArticleIsTop({ id: row.id, isTop: row.isTop })
        if (res.success) showMessage(row.isTop ? '置顶成功' : '已取消置顶')
        else row.isTop = !row.isTop
    } catch {
        row.isTop = !row.isTop
    } finally {
        pendingTopIds.delete(row.id)
    }
}

getTableData()
</script>

<style scoped>
.admin-articles { display: flex; flex-direction: column; gap: 16px; min-width: 0; }
.article-panel { padding: 0; overflow: hidden; }
.article-status-tabs { display: flex; align-items: center; gap: 26px; padding: 0 24px;
    border-bottom: 1px solid var(--admin-border); }
.article-status-tabs button { position: relative; min-height: 55px; border: 0; background: transparent;
    color: var(--admin-secondary); font-size: 14px; cursor: pointer; }
.article-status-tabs button.active { color: var(--admin-accent); font-weight: 600; }
.article-status-tabs button.active::after { position: absolute; right: 0; bottom: 0; left: 0;
    height: 2px; background: var(--admin-accent); content: ''; }
.article-result-count { margin-left: auto; color: var(--admin-secondary); font-size: 12px; }
.article-filters { padding: 22px 24px; }
.article-create-action { margin-left: auto; }
.article-identity { display: flex; align-items: center; gap: 14px; padding: 6px 0; }
.article-cover { width: 64px; height: 44px; flex: none; border-radius: 6px; }
.article-placeholder { display: grid; place-items: center; background: var(--admin-accent-soft);
    color: var(--admin-accent); font-size: 20px; }
.article-title { color: var(--admin-text); font-size: 14px; font-weight: 500; }
.article-title:hover { color: var(--admin-accent); }
.article-pagination { display: flex; justify-content: flex-end; padding: 20px 24px; overflow-x: auto; }
@media (max-width: 767px) {
    .article-status-tabs { padding: 0 16px; gap: 20px; }
    .article-result-count { display: none; }
    .article-filters { padding: 16px; }
    .article-pagination { justify-content: flex-start; padding: 16px; }
}
</style>
