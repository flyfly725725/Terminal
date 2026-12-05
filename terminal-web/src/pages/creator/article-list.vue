<template>
    <div class="creator-data-table-page">
        <div class="creator-page-filters">
            <form class="creator-list-filters" @submit.prevent="searchArticles">
                <Input v-model="searchTitle" class="creator-filter-search" aria-label="搜索文章标题"
                       placeholder="搜索文章标题">
                    <template #leftIcon><Search :size="16" aria-hidden="true" /></template>
                </Input>
                <CreatorSelect class="creator-filter-select" :model-value="articleSourceType" :options="sourceOptions"
                               label="文章来源" @update:model-value="selectSourceType" />
                <div class="creator-list-actions">
                    <ButtonBase type="submit" variant="outline" :disabled="tableLoading">查询</ButtonBase>
                    <ButtonBase variant="ghost" @click="resetSearch">重置</ButtonBase>
                    <ButtonBase @click="showPublishDialog"><PlusIcon :size="16" />写文章</ButtonBase>
                </div>
            </form>
            <Tabs :model-value="String(articleStatus ?? 'all')" class="creator-panel-tabs" variant="underline"
                  @update:model-value="selectStatus($event === 'all' ? null : Number($event))">
                <TabsList aria-label="文章状态">
                    <TabsTrigger v-for="option in statusOptions" :key="option.label" :value="String(option.value ?? 'all')">
                        {{ option.label }}
                    </TabsTrigger>
                </TabsList>
            </Tabs>
        </div>

        <div ref="articleListRef" class="creator-data-table-area">
            <Table :data="tableData" :columns="columns" :get-row-id="row => String(row.id)"
                   :height="Math.max(48, tableHeight - 2)" :row-height="72"
                   :min-column-width="220" :loading="tableLoading" label="文章列表">
                <template #empty>暂无符合条件的文章</template>
                <template #cell-number="{ index }">
                    <span class="beui-table-number">{{ (current - 1) * size + index + 1 }}</span>
                </template>
                <template #cell-title="{ row }">
                    <button type="button" class="creator-table-title creator-article-title" :title="row.title"
                            @click="goArticleDetail(row.id)">
                        {{ row.title }}
                    </button>
                </template>
                <template #cell-cover="{ row }">
                    <img v-if="row.cover" class="creator-table-cover" :src="row.cover"
                         :alt="row.title + '封面'" loading="lazy" />
                    <div v-else class="creator-table-cover creator-table-cover-default" role="img" aria-label="暂无封面">
                        <img :src="defaultCover" alt="" />
                    </div>
                </template>
                <template #cell-sourceType="{ row }">
                    <ArticleSourceInfo :source-type="row.sourceType" />
                </template>
                <template #cell-isPublish="{ row }">
                    <span class="creator-publish-badge" :data-status="row.isPublish ? 'active' : 'suspended'">
                        {{ row.isPublish ? '已发布' : '草稿' }}
                    </span>
                    <span v-if="row.isTop" class="creator-table-pinned">置顶</span>
                </template>
                <template #cell-createTime="{ row }">
                    {{ row.createTime ? formatDate(row.createTime) : '—' }}
                </template>
                <template #cell-stats="{ row }">
                    <div class="creator-table-stats">
                        <span :title="'阅读 ' + (row.readNum ?? 0)">
                            <Eye :size="14" aria-hidden="true" />
                            <span class="sr-only">阅读</span>{{ row.readNum ?? 0 }}
                        </span>
                        <span :title="'点赞 ' + (row.likeNum ?? 0)">
                            <Heart :size="14" aria-hidden="true" />
                            <span class="sr-only">点赞</span>{{ row.likeNum ?? 0 }}
                        </span>
                        <span :title="'评论 ' + (row.commentNum ?? 0)">
                            <MessageCircle :size="14" aria-hidden="true" />
                            <span class="sr-only">评论</span>{{ row.commentNum ?? 0 }}
                        </span>
                    </div>
                </template>
                <template #cell-actions="{ row }">
                    <div class="creator-table-actions">
                        <ClickBurst origin="center" :count="4" :spread="12" :colors="['var(--beui-primary)']">
                            <ButtonBase variant="ghost" size="icon" aria-label="编辑文章" title="编辑文章"
                                        @click="showUpdateDialog(row)">
                                <Pencil :size="16" aria-hidden="true" />
                            </ButtonBase>
                        </ClickBurst>
                        <DeleteButton :labels="deleteLabels" :disabled="tableLoading"
                                      :on-delete="() => handleDelete(row)" />
                    </div>
                </template>
            </Table>
        </div>

        <CreatorPagination :current="current" :size="size" :total="total" :loading="tableLoading" unit="篇"
                           @page-change="goToPage" @size-change="handleSizeChange" />

        <ArticleEditorDialog ref="articleEditorRef" scope="creator" @saved="loadArticles" />
    </div>
</template>

<script setup>
import { ButtonBase, ClickBurst, DeleteButton, Input, Table, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { useElementSize } from '@vueuse/core'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import { inject, computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Eye,
  Heart, MessageCircle, Pencil, Plus as PlusIcon, Search
} from 'lucide-vue-next'
import defaultCover from '@/assets/noimage.png'
import ArticleEditorDialog from '@/components/ArticleEditorDialog.vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import { ARTICLE_SOURCE_OPTIONS } from '@/composables/articleSource'
import {
  getCreatorArticlePageList,
  deleteCreatorArticle
} from '@/api/creator/article'

const showMessage = inject('showFrontendToast')

const router = useRouter()
const articleEditorRef = ref(null)

// 搜索相关
const searchTitle = ref('')
const articleStatus = ref(null)
const articleSourceType = ref(null)
const sourceOptions = [{ label: '全部来源', value: null }, ...ARTICLE_SOURCE_OPTIONS]
const statusOptions = [
  { label: '全部', value: null },
  { label: '已发布', value: 1 },
  { label: '草稿', value: 0 }
]

// 表格相关
const tableLoading = ref(false)
const tableData = ref([])
const deleteLabels = {
    delete: '删除文章',
    confirm: '确认删除',
    cancel: '取消删除',
    deleting: '删除中',
    deleted: '已删除'
}
const columns = [
    { key: 'number', header: 'ID', width: '48px', align: 'center' },
    { key: 'title', header: '文章' },
    { key: 'cover', header: '封面', width: '52px', align: 'center' },
    { key: 'sourceType', header: '来源', width: '80px' },
    { key: 'isPublish', header: '发布状态', width: '120px' },
    { key: 'createTime', header: '创建日期', width: '116px' },
    { key: 'stats', header: '互动数据', width: '164px' },
    { key: 'actions', header: '操作', width: '148px', align: 'right' }
]
const articleListRef = ref(null)
const { height: tableHeight } = useElementSize(articleListRef)
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size.value)))
let listRequestId = 0

/**
 * 将文章创建时间转换为与前台列表一致的日期格式。
 */
function formatDate(value) {
  return String(value).slice(0, 10).replaceAll('-', '/')
}

// 加载文章列表
function loadArticles() {
  const requestId = ++listRequestId
  articleListRef.value?.querySelector('.table-scroll')?.scrollTo({ top: 0 })
  tableLoading.value = true
  getCreatorArticlePageList({
    current: current.value,
    size: size.value,
    title: searchTitle.value,
    status: articleStatus.value,
    sourceType: articleSourceType.value
  }).then((res) => {
    if (requestId !== listRequestId) return
    if (res.success) {
      tableData.value = res.data || []
      current.value = res.current
      size.value = res.size
      total.value = res.total
      if (total.value > 0 && current.value > pageCount.value) {
        goToPage(pageCount.value)
      }
    }
  }).finally(() => {
    if (requestId === listRequestId) tableLoading.value = false
  })
}

function searchArticles() {
  current.value = 1
  loadArticles()
}

/**
 * 切换文章状态时保留已输入的标题条件并重新查询。
 */
function selectStatus(status) {
  articleStatus.value = status
  searchArticles()
}

/**
 * 切换文章来源时保留标题和发布状态条件，从第一页重新查询。
 */
function selectSourceType(sourceType) {
    articleSourceType.value = sourceType ?? null
    searchArticles()
}

// 重置搜索
const resetSearch = () => {
  searchTitle.value = ''
  articleStatus.value = null
  articleSourceType.value = null
  current.value = 1
  loadArticles()
}

/**
 * 在文章分页中切换到指定页并刷新列表。
 */
function goToPage(page) {
  if (page < 1 || page > pageCount.value || page === current.value) return
  current.value = page
  loadArticles()
}

// 分页大小变化
const handleSizeChange = (chooseSize) => {
  size.value = chooseSize
  current.value = 1
  loadArticles()
}

/**
 * 从文章管理打开共享的新文章编辑器。
 */
const showPublishDialog = () => {
  articleEditorRef.value?.openCreate()
}

/**
 * 从文章管理打开共享的文章编辑器并加载详情。
 */
const showUpdateDialog = (row) => {
  articleEditorRef.value?.openEdit(row.id)
}

/**
 * 行内确认后删除文章并刷新分页列表。
 */
async function handleDelete(row) {
    const result = await deleteCreatorArticle(row.id)
    if (!result.success) throw new Error('删除文章失败')
    showMessage('删除成功')
    loadArticles()
}

// 预览文章
const goArticleDetail = (articleId) => {
  router.push({ path: '/article/' + articleId, query: { preview: '1' } })
}

// 初始加载
loadArticles()
</script>

<style scoped>
.creator-data-table-area :deep(th[data-key='cover'] .plain),
.creator-data-table-area :deep(td.cell:has(> .creator-table-cover)) { padding-inline: 8px; }
.creator-table-cover {
    display: block;
    width: 28px;
    height: 28px;
    margin-inline: auto;
    border-radius: 5px;
    object-fit: cover;
}
.creator-table-cover-default { display: grid; place-items: center; background: var(--beui-article-cover); }
.creator-table-cover-default img { width: 20px; height: 20px; object-fit: contain; }
.creator-table-pinned { margin-left: 6px; font-size: 12px; color: var(--beui-muted-foreground); }
.creator-table-stats { display: flex; align-items: center; gap: 6px 8px; flex-wrap: wrap; }
.creator-table-stats > span { display: inline-flex; align-items: center; gap: 4px; font-variant-numeric: tabular-nums; }
.creator-article-title { min-width: 0; max-width: 280px; }
.creator-table-stats > span { flex: 0 0 auto; }
.creator-table-stats svg { flex: 0 0 14px; }
.creator-publish-badge { padding: 2px 8px; border-radius: 999px; font-size: 12px; font-weight: 500; }
.creator-publish-badge[data-status='active'] {
    background: color-mix(in srgb, var(--beui-success) 12%, transparent);
    color: var(--beui-success);
}
.creator-publish-badge[data-status='suspended'] {
    background: color-mix(in srgb, var(--beui-destructive) 12%, transparent);
    color: color-mix(in oklch, var(--beui-destructive) 80%, var(--beui-foreground));
}
</style>
