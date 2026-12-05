<template>
    <CreatorDialog
        v-model="visible"
        class="creator-catalog-dialog"
        width="1120px"
        :title="wikiTitle || '目录管理'"
        :close-on-click-modal="false"
        :close-on-press-escape="!saving"
        :show-close="!saving"
        :before-close="beforeClose"
        @closed="invalidateRequests"
    >
        <div v-if="loadError" class="catalog-load-error">
            <p>目录加载失败，请重试后继续整理。</p>
            <ButtonBase variant="outline" class="catalog-button" @click="loadCatalogs">重新加载</ButtonBase>
        </div>
        <fieldset v-else class="catalog-workspace" :disabled="loading || saving">
            <section class="catalog-source" aria-label="我的可选文章">
                <div class="catalog-panel-heading">
                    <h3>{{ props.scope === 'admin' ? '可选文章' : '我的文章' }} <span>{{ articleTotal }}</span></h3>
                </div>
                <form class="catalog-search" @submit.prevent="searchArticles">
                    <Input v-model="searchTitle" placeholder="搜索文章标题" aria-label="搜索文章标题">
                        <template #leftIcon><Search :size="16" aria-hidden="true" /></template>
                    </Input>
                    <ButtonBase type="submit" variant="outline" class="catalog-button" :disabled="articlesLoading">搜索</ButtonBase>
                </form>
                <div class="catalog-article-list" :aria-busy="articlesLoading">
                    <div v-if="loading || articlesLoading" class="creator-list-loader">
                        <Loader variant="comet" />
                    </div>
                    <div v-else-if="articlesError" class="catalog-empty">
                        <p>文章加载失败</p>
                        <button class="catalog-text-button" @click="loadArticles">重新加载</button>
                    </div>
                    <div v-else-if="!availableArticles.length" class="catalog-empty">
                        <FileText :size="18" aria-hidden="true" />
                        <p>{{ queryTitle ? '没有找到匹配的文章' : '暂无可添加的文章' }}</p>
                    </div>
                    <SharedLayoutBg v-else as="ul" :inset="0" class="catalog-candidates">
                        <li v-for="article in availableArticles" :key="article.id">
                            <button type="button" class="catalog-source-article" :disabled="!activeCatalog"
                                    :title="article.title" @click="addArticle(article)">
                                <span class="catalog-article-title">{{ article.title }}</span>
                            </button>
                        </li>
                    </SharedLayoutBg>
                </div>
                <CreatorPagination :current="articlePage" :size="10" :total="articleTotal" unit="篇"
                                   :size-options="[]" :loading="articlesLoading || loading || saving"
                                   @page-change="changeArticlePage" />
            </section>
            <section class="catalog-destination" aria-label="知识库目录">
                <div class="catalog-panel-heading catalog-destination-heading">
                    <div>
                        <h3>知识库目录 <span>{{ selectedIds.size }} 篇</span></h3>
                    </div>
                    <button type="button" class="catalog-text-button" @click="addCatalog">
                        <Plus :size="15" aria-hidden="true" />新建目录
                    </button>
                </div>
                <div class="catalog-tree">
                    <div v-if="loading" class="creator-list-loader" role="status" aria-label="正在加载目录">
                        <Loader variant="comet" />
                    </div>
                    <div v-else-if="!catalogs.length" class="catalog-empty">
                        <FolderOpen :size="16" aria-hidden="true" />
                        <p>暂无目录</p>
                    </div>
                    <SortableList v-else v-model:items="catalogs" :get-item-label="catalog => catalog.title || '未命名目录'"
                                  label="目录排序" :disabled="saving" :labels="sortLabels" v-slot="{ items }">
                        <SortableListGroup>
                            <SortableListItem v-for="(catalog, catalogIndex) in items" :key="catalog.id" :id="catalog.id"
                                              class="catalog-group" :class="{ 'is-active': activeKey === catalog.id }"
                                              :data-catalog-id="catalog.id">
                                <div class="catalog-group-heading">
                                    <SortableListHandle />
                                    <span class="catalog-sort-number" aria-hidden="true">{{ catalogIndex + 1 }}</span>
                                    <button type="button" class="catalog-select"
                                            :aria-expanded="activeKey === catalog.id"
                                            :aria-label="'选择目录：' + (catalog.title || '未命名目录')"
                                            @click="activeKey = activeKey === catalog.id ? null : catalog.id">
                                        <FolderOpen v-if="activeKey === catalog.id" :size="16" aria-hidden="true" />
                                        <FolderClosed v-else :size="16" aria-hidden="true" />
                                    </button>
                                    <Input v-model="catalog.title" class="catalog-title-input"
                                           placeholder="输入目录标题" maxlength="50" aria-label="目录标题"
                                           @focus="activeKey = catalog.id" />
                                    <span class="catalog-group-count">{{ catalog.children.length }}</span>
                                    <button type="button" class="catalog-icon-button is-danger" aria-label="删除目录"
                                            @click="removeCatalog(catalog)">
                                        <Trash2 :size="16" aria-hidden="true" />
                                    </button>
                                </div>
                                <SortableList v-if="activeKey === catalog.id && catalog.children.length"
                                              v-model:items="catalog.children" :get-item-label="article => article.title"
                                              :label="(catalog.title || '未命名目录') + '的文章'"
                                              :disabled="saving" :labels="sortLabels" v-slot="{ items: entries }">
                                    <SortableListGroup>
                                        <SortableListItem v-for="(article, index) in entries" :key="article.id"
                                                          :id="article.id" class="catalog-selected-article"
                                                          :data-catalog-article-id="article.id">
                                            <SortableListHandle
                                                @pointerdown="trackArticleDrag($event, catalog, article)" />
                                            <span class="catalog-sort-number" aria-hidden="true">{{ index + 1 }}</span>
                                            <SortableListItemContent>
                                                <span class="catalog-article-title">{{ article.title }}</span>
                                            </SortableListItemContent>
                                            <button type="button" class="catalog-icon-button is-danger"
                                                    aria-label="移回可选文章" @click="removeArticle(catalog, index)">
                                                <X :size="16" aria-hidden="true" />
                                            </button>
                                        </SortableListItem>
                                    </SortableListGroup>
                                </SortableList>
                                <p v-else-if="activeKey === catalog.id" class="catalog-group-empty">暂无文章</p>
                            </SortableListItem>
                        </SortableListGroup>
                    </SortableList>
                </div>
            </section>
        </fieldset>
        <template #footer>
            <div class="catalog-footer">
                <span>{{ dirty ? '有未保存的修改' : '目录已同步' }}</span>
                <div>
                    <ButtonBase variant="outline" class="catalog-button" :disabled="saving" @click="requestClose">取消</ButtonBase>
                    <ButtonBase class="catalog-button catalog-save" :disabled="loading || loadError || saving"
                            @click="saveCatalogs">{{ saving ? '正在保存…' : '保存目录' }}</ButtonBase>
                </div>
            </div>
        </template>
    </CreatorDialog>
</template>

<script setup>
import { computed, inject, ref, shallowRef } from 'vue'
import { useEventListener } from '@vueuse/core'
import { FileText, FolderClosed, FolderOpen, Plus, Search, Trash2, X } from 'lucide-vue-next'
import { getCreatorWikiArticlePageList, getCreatorWikiCatalogList, updateCreatorWikiCatalog } from '@/api/creator/wiki'
import { getWikiCatalogs, updateWikiCatalogs } from '@/api/admin/wiki'
import { getArticlePageList } from '@/api/admin/article'
import {
    ButtonBase, Input, Loader, SharedLayoutBg,
    SortableList, SortableListGroup, SortableListHandle, SortableListItem, SortableListItemContent
} from 'beui-vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import CreatorPagination from '@/layouts/creator/components/CreatorPagination.vue'

const props = defineProps({
    scope: { type: String, default: 'creator' }
})
const showMessage = inject('showFrontendToast')
const showModel = inject('confirmCreatorAction')

const emit = defineEmits(['saved'])
const sortLabels = {
    instructions: '拖动手柄排序，或按方向键调整顺序。空格键抓取，Escape 键取消。',
    reorder: '排序 {item}',
    moved: '{item} 已移至第 {position} 项，共 {total} 项',
    restored: '已恢复原顺序'
}
const visible = ref(false)
const wikiId = ref(null)
const wikiTitle = ref('')
const loading = ref(false)
const loadError = ref(false)
const saving = ref(false)
const catalogs = ref([])
const activeKey = ref(null)
const original = shallowRef([])
const articles = ref([])
const articlePage = ref(1)
const articleTotal = ref(0)
const searchTitle = ref('')
const queryTitle = ref('')
const articlesLoading = ref(false)
const articlesError = ref(false)
let keySequence = 0
let session = 0
let articleRequest = 0
let articleDrag = null

const activeCatalog = computed(() => catalogs.value.find(item => item.id === activeKey.value))
const selectedIds = computed(previous => {
    const ids = new Set(catalogs.value.flatMap(item => item.children.map(child => child.articleId)))
    if (previous?.size === ids.size && [...ids].every(id => previous.has(id))) return previous
    return ids
})
const availableArticles = computed(() => articles.value.filter(item => !selectedIds.value.has(item.id)))
const payload = computed(() => catalogs.value.map((item, index) => ({
    title: item.title.trim(),
    level: 1,
    sort: index + 1,
    children: item.children.map((child, childIndex) => ({
        articleId: child.articleId,
        title: child.title,
        level: 2,
        sort: childIndex + 1
    }))
})))
const dirty = computed(() => catalogs.value.length !== original.value.length ||
    catalogs.value.some((catalog, index) => {
        const saved = original.value[index]
        return catalog.title.trim() !== saved.title || catalog.children.length !== saved.children.length ||
            catalog.children.some((article, childIndex) => {
                const savedArticle = saved.children[childIndex]
                return article.articleId !== savedArticle.articleId || article.title !== savedArticle.title
            })
    }))

useEventListener('pointerup', moveArticleOnDrop, { capture: true })
useEventListener('pointercancel', event => {
    if (articleDrag?.pointerId === event.pointerId) articleDrag = null
}, { capture: true })

/**
 * 打开独立的目录编辑会话，清空上一个知识库的候选文章与未保存内容。
 */
function open(wiki) {
    session += 1
    articleRequest += 1
    wikiId.value = wiki.id
    wikiTitle.value = wiki.title
    catalogs.value = []
    articles.value = []
    articlePage.value = 1
    articleTotal.value = 0
    searchTitle.value = ''
    queryTitle.value = ''
    activeKey.value = null
    original.value = []
    visible.value = true
    loadCatalogs()
}

/**
 * 加载已有目录并保留文章关联，失败时禁止保存以免清空远端内容。
 */
async function loadCatalogs() {
    const currentSession = session
    loading.value = true
    loadError.value = false
    try {
        const res = props.scope === 'admin'
            ? await getWikiCatalogs(wikiId.value)
            : await getCreatorWikiCatalogList(wikiId.value)
        if (currentSession !== session || !visible.value) return
        if (!res.success) throw new Error(res.message || '目录加载失败')
        catalogs.value = (res.data || []).map(item => ({
            id: `catalog-${++keySequence}`,
            title: item.title || '',
            children: (item.children || []).map(child => ({
                id: `article-${++keySequence}`, articleId: child.articleId, title: child.title
            }))
        }))
        activeKey.value = catalogs.value[0]?.id || null
        original.value = payload.value
        loadArticles()
    } catch {
        if (currentSession === session) loadError.value = true
    } finally {
        if (currentSession === session) loading.value = false
    }
}

/**
 * 请求排除已选文章后的真实分页，仅允许最新一次请求更新候选列表。
 */
async function loadArticles() {
    const request = ++articleRequest
    const currentSession = session
    articlesLoading.value = true
    articlesError.value = false
    try {
        const res = props.scope === 'admin'
            ? await getArticlePageList({
                current: articlePage.value, size: 10, title: queryTitle.value, type: 1
            })
            : await getCreatorWikiArticlePageList({
                id: wikiId.value, current: articlePage.value, size: 10,
                title: queryTitle.value, excludedArticleIds: [...selectedIds.value]
            })
        if (request !== articleRequest || currentSession !== session || !visible.value) return
        if (!res.success) throw new Error(res.message || '文章加载失败')
        articleTotal.value = Number(res.total || 0)
        const lastPage = Math.max(1, Math.ceil(articleTotal.value / 10))
        if (articlePage.value > lastPage) {
            articlePage.value = lastPage
            return await loadArticles()
        }
        articles.value = res.data || []
    } catch {
        if (request === articleRequest && currentSession === session) {
            articles.value = []
            articlesError.value = true
        }
    } finally {
        if (request === articleRequest && currentSession === session) articlesLoading.value = false
    }
}

/**
 * 以提交的标题条件从第一页查询，保留尚未保存的目录整理结果。
 */
function searchArticles() {
    queryTitle.value = searchTitle.value.trim()
    articlePage.value = 1
    loadArticles()
}

/**
 * 切换候选文章页码，并保持右侧已选文章不变。
 */
function changeArticlePage(page) {
    articlePage.value = page
    loadArticles()
}

/**
 * 创建待填写标题的目录，并将其设为文章加入的目标目录。
 */
function addCatalog() {
    const id = `catalog-${++keySequence}`
    catalogs.value.push({ id, title: '', children: [] })
    activeKey.value = id
}

/**
 * 将文章加入选中目录，立即从左侧移除并补齐当前分页。
 */
function addArticle(article) {
    if (!activeCatalog.value || selectedIds.value.has(article.id)) return
    activeCatalog.value.children.push({
        id: `article-${++keySequence}`, articleId: article.id, title: article.title
    })
    loadArticles()
}

/**
 * 移出文章后重新查询可选列表，使其能够再次选择。
 */
function removeArticle(catalog, index) {
    catalog.children.splice(index, 1)
    loadArticles()
}

/**
 * 记录从排序手柄发起的文章拖动，供跨目录落点判断使用。
 */
function trackArticleDrag(event, source, article) {
    if (event.button !== 0 || saving.value) return
    articleDrag = { pointerId: event.pointerId, source, article }
}

/**
 * BeUI 负责目录内排序。放到另一个目录时，按目标行的上下半区插入。
 */
function moveArticleOnDrop(event) {
    if (articleDrag?.pointerId !== event.pointerId) return
    const { source, article } = articleDrag
    articleDrag = null
    if (!visible.value || saving.value) return

    const hit = document.elementsFromPoint(event.clientX, event.clientY)
    const targetElement = hit.find(element =>
        element.dataset.catalogId && element.dataset.catalogId !== source.id)
    if (!targetElement) return

    const target = catalogs.value.find(catalog => catalog.id === targetElement.dataset.catalogId)
    const sourceIndex = source.children.findIndex(item => item.id === article.id)
    if (!target || sourceIndex < 0) return

    const targetRow = hit.find(element => element.dataset.catalogArticleId && targetElement.contains(element))
    let targetIndex = target.children.length
    if (targetRow) {
        const index = target.children.findIndex(item => item.id === targetRow.dataset.catalogArticleId)
        const bounds = targetRow.getBoundingClientRect()
        if (index >= 0) targetIndex = index + Number(event.clientY > bounds.top + bounds.height / 2)
    }

    source.children.splice(sourceIndex, 1)
    target.children.splice(targetIndex, 0, article)
    activeKey.value = target.id
}

/**
 * 删除目录前确认归还其中文章，保留文章本身。
 */
async function removeCatalog(catalog) {
    if (catalog.children.length) {
        try {
            await showModel('删除此目录后，其中的文章会移回左侧可选列表，是否继续？')
        } catch {
            return
        }
    }
    catalogs.value = catalogs.value.filter(item => item.id !== catalog.id)
    if (activeKey.value === catalog.id) activeKey.value = catalogs.value[0]?.id || null
    loadArticles()
}

/**
 * 校验手动目录标题，统一提交文章关联和排序，失败时保留编辑内容。
 */
async function saveCatalogs() {
    if (saving.value || loading.value || loadError.value) return
    if (catalogs.value.some(item => !item.title.trim())) {
        showMessage('请填写所有目录的标题', 'warning')
        return
    }
    saving.value = true
    try {
        const res = props.scope === 'admin'
            ? await updateWikiCatalogs({ id: wikiId.value, catalogs: payload.value })
            : await updateCreatorWikiCatalog(wikiId.value, payload.value)
        if (!res.success) {
            showMessage(res.message || '目录保存失败', 'error')
            return
        }
        original.value = payload.value
        showMessage('目录保存成功')
        emit('saved')
        visible.value = false
    } catch {
        // 请求失败保留编辑内容，用户可重试保存。
    } finally {
        saving.value = false
    }
}

/**
 * 关闭前提示尚未保存的修改，保存请求执行中禁止丢弃会话。
 */
async function beforeClose(done) {
    if (saving.value) return
    if (dirty.value) {
        try {
            await showModel('目录有未保存的修改，确定放弃本次整理吗？')
        } catch {
            return
        }
    }
    done()
}

/**
 * 让取消按钮与关闭图标复用相同的未保存修改检查。
 */
function requestClose() {
    beforeClose(() => { visible.value = false })
}

/**
 * 关闭后使未完成的异步响应失效，防止污染下次打开的数据。
 */
function invalidateRequests() {
    session += 1
    articleRequest += 1
    articleDrag = null
}

defineExpose({ open })
</script>

<style scoped>
:global(.creator-dialog-shell:has(.creator-catalog-dialog) .be-mm-backdrop) {
    -webkit-backdrop-filter: none;
    backdrop-filter: none;
}
:global(.creator-catalog-dialog) {
    --catalog-text: var(--beui-foreground);
    --catalog-muted: var(--beui-muted-foreground);
    --catalog-border: var(--beui-border-strong);
    --catalog-surface: var(--beui-card);
    --catalog-accent: var(--beui-accent-text);
    --catalog-panel: var(--beui-background);
}
.catalog-workspace {
    display: grid;
    grid-template-columns: minmax(0, 0.85fr) minmax(0, 1.15fr);
    height: min(590px, 64vh);
    min-height: 340px;
    border: 1px solid var(--catalog-border);
    border-radius: 14px;
    overflow: hidden;
    padding: 0;
    margin: 8px 0 0;
    min-width: 0;
}
.catalog-source, .catalog-destination {
    min-width: 0;
    min-height: 0;
    display: flex;
    flex-direction: column;
    background: var(--catalog-panel);
}
.catalog-source { border-right: 1px solid var(--catalog-border); }
.catalog-panel-heading { padding: 18px 18px 14px; }
.catalog-panel-heading h3 { font-size: 15px; font-weight: 600; margin: 0; color: var(--catalog-text); }
.catalog-panel-heading h3 span { font-size: 12px; font-weight: 400; color: var(--catalog-muted); margin-left: 6px; }
.catalog-destination-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 8px; }
.catalog-search { display: flex; gap: 8px; padding: 0 18px 12px; }
.catalog-article-list, .catalog-tree { flex: 1; min-height: 0; overflow-y: auto; }
.catalog-tree { padding: 0 14px 14px; }
.catalog-tree :deep(.be-sortable-list) { max-width: none; }
.catalog-candidates { margin: 0; padding: 0 8px; list-style: none; }
.catalog-source-article {
    width: 100%; display: flex; align-items: center; padding: 10px 18px;
    border-radius: 8px; text-align: left;
}
.catalog-source-article:disabled { cursor: default; }
.catalog-article-title {
    color: var(--catalog-text);
    overflow-wrap: anywhere;
    font-size: 14px;
    text-align: left;

}
.catalog-tree .catalog-group {
    display: block;
    padding: 0;
    border: 1px solid var(--catalog-border);
    background: var(--catalog-panel);
    border-radius: 10px;
    margin-bottom: 12px;

}
.catalog-tree .catalog-group.is-active { border-color: var(--catalog-accent); }
.catalog-group-heading { display: flex; align-items: center; gap: 2px; padding: 10px 6px; }
.catalog-sort-number {
    flex: none;
    min-width: 3ch;
    color: var(--catalog-muted);
    font-size: 12px;
    font-variant-numeric: tabular-nums;
    text-align: center;
}
.catalog-title-input { flex: 1; min-width: 0; }
.catalog-tree :deep(.be-sortable-list-handle) { width: 30px; height: 32px; }
.catalog-group-count { font-size: 12px; color: var(--catalog-muted); padding: 0 4px; }
.catalog-select, .catalog-icon-button {
    display: inline-flex;
    justify-content: center;
    align-items: center;
    width: 28px;
    height: 32px;
    flex-shrink: 0;
    border-radius: 6px;
    color: var(--catalog-muted);

}
.catalog-select { color: var(--catalog-accent); }
.catalog-select:hover, .catalog-icon-button:hover:not(:disabled) {
    background: var(--catalog-surface);
    color: var(--catalog-accent);

}
.catalog-icon-button.is-danger:hover { color: var(--beui-destructive); }
.catalog-icon-button:disabled { opacity: 0.3; cursor: default; }
.catalog-group-empty { margin: 0; padding: 8px 16px 16px; color: var(--catalog-muted); font-size: 12px; }
.catalog-tree .catalog-selected-article {
    display: flex;
    align-items: center;
    gap: 4px;
    margin: 0;
    padding: 5px 6px 5px 16px;
    border: 0;
    border-top: 1px solid var(--catalog-border);
    border-radius: 0;
    background: var(--catalog-panel);

}
.catalog-empty, .catalog-load-error {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    padding: 38px 20px;
    color: var(--catalog-muted);
    text-align: center;

}
.catalog-empty p { margin: 0; }
.catalog-empty small { line-height: 1.7; }
.catalog-button {
    padding: 8px 14px;
    border: 1px solid var(--catalog-border);
    border-radius: 8px;
    font-size: 13px;
    white-space: nowrap;
    color: var(--catalog-text);

}
.catalog-button:hover:not(:disabled) { background: var(--catalog-surface); }
.catalog-button:disabled { opacity: 0.5; cursor: not-allowed; }
.catalog-text-button {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    color: var(--catalog-accent);
    font-size: 13px;
    white-space: nowrap;

}
.catalog-footer { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.catalog-footer > span { font-size: 12px; color: var(--catalog-muted); }
.catalog-footer > div { display: flex; gap: 10px; }
.catalog-save, .catalog-save:hover:not(:disabled) { background: var(--beui-success); color: white; border-color: var(--beui-success); }
@media (max-width: 760px) {
    .catalog-workspace {
        grid-template-columns: minmax(0, 1fr);
        height: 68vh;
        min-height: 400px;
        grid-template-rows: 1fr 1.2fr;

    }
    .catalog-source { border-right: 0; border-bottom: 1px solid var(--catalog-border); }
    .catalog-panel-heading { padding: 12px; }
    .catalog-search { padding: 0 12px 8px; }
    .catalog-source-article { padding: 10px 12px; }
    .catalog-select, .catalog-icon-button { min-width: 30px; height: 36px; }
}
.catalog-search > :first-child { flex: 1; min-width: 0; }
.catalog-source > :deep(.creator-list-pagination) { margin: 0 16px 14px; }
</style>
