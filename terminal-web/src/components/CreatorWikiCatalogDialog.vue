<template>
    <el-dialog
        v-model="visible"
        class="creator-catalog-dialog"
        width="1120px"
        top="6vh"
        append-to-body
        :close-on-click-modal="false"
        :close-on-press-escape="!saving"
        :show-close="!saving"
        :before-close="beforeClose"
        @closed="invalidateRequests"
    >
        <template #header>
            <div class="catalog-heading">
                <span class="catalog-eyebrow">知识库 · 目录管理</span>
                <h2>{{ wikiTitle }}</h2>
            </div>
        </template>
        <div v-if="loadError" class="catalog-load-error">
            <p>目录加载失败，请重试后继续整理。</p>
            <button class="catalog-button" @click="loadCatalogs">重新加载</button>
        </div>
        <fieldset v-else v-loading="loading" class="catalog-workspace" :disabled="loading || saving">
            <section class="catalog-source" aria-label="我的可选文章">
                <div class="catalog-panel-heading">
                    <h3>我的文章 <span>{{ articleTotal }}</span></h3>
                </div>
                <form class="catalog-search" @submit.prevent="searchArticles">
                    <el-input v-model="searchTitle" placeholder="搜索文章标题" aria-label="搜索文章标题">
                        <template #prefix><el-icon><Search /></el-icon></template>
                    </el-input>
                    <button class="catalog-button" :disabled="articlesLoading">搜索</button>
                </form>
                <div v-loading="articlesLoading" class="catalog-article-list">
                    <div v-if="articlesError" class="catalog-empty">
                        <p>文章加载失败</p>
                        <button class="catalog-text-button" @click="loadArticles">重新加载</button>
                    </div>
                    <div v-else-if="!availableArticles.length && !articlesLoading" class="catalog-empty">
                        <el-icon><Document /></el-icon>
                        <p>{{ queryTitle ? '没有找到匹配的文章' : '暂无可添加的文章' }}</p>
                        <small>已收录到其他知识库的文章不会在这里显示。</small>
                    </div>
                    <button
                        v-for="article in availableArticles"
                        :key="article.id"
                        type="button"
                        class="catalog-source-article"
                        :disabled="!activeCatalog || articlesLoading"
                        :title="activeCatalog ? `添加至「${activeCatalog.title || '未命名目录'}」` : '请先创建或选择右侧目录'"
                        @click="addArticle(article)"
                    >
                        <span class="catalog-article-title">{{ article.title }}</span>
                    </button>
                </div>
                <div class="catalog-pagination">
                    <span>共 {{ articleTotal }} 篇可选</span>
                    <el-pagination
                        :current-page="articlePage"
                        :page-size="10"
                        :total="articleTotal"
                        :pager-count="5"
                        :disabled="articlesLoading || loading || saving"
                        layout="prev, pager, next"
                        small
                        @current-change="changeArticlePage"
                    />
                </div>
            </section>
            <section class="catalog-destination" aria-label="知识库目录">
                <div class="catalog-panel-heading catalog-destination-heading">
                    <div>
                        <h3>知识库目录 <span>{{ selectedIds.length }} 篇</span></h3>
                    </div>
                    <button type="button" class="catalog-text-button" @click="addCatalog">
                        <el-icon><Plus /></el-icon>新建目录
                    </button>
                </div>
                <VueDraggable
                    v-model="catalogs"
                    class="catalog-tree"
                    handle=".catalog-group-drag"
                    draggable=".catalog-group"
                    :animation="180"
                    :force-fallback="true"
                    :disabled="loading || saving"
                    ghost-class="catalog-drag-ghost"
                >
                    <div v-if="!catalogs.length" class="catalog-empty">
                        <el-icon><FolderOpened /></el-icon>
                        <p>从一个目录开始</p>
                        <small>手动填写目录标题，再从左侧选择文章。</small>
                        <button type="button" class="catalog-button" @click="addCatalog">新建第一个目录</button>
                    </div>
                    <section
                        v-for="catalog in catalogs"
                        :key="catalog.key"
                        class="catalog-group"
                        :class="{ 'is-active': activeKey === catalog.key }"
                    >
                        <div class="catalog-group-heading">
                            <button type="button" class="catalog-icon-button catalog-group-drag"
                                    aria-label="拖拽目录排序"><GripVertical :size="16" /></button>
                            <button
                                type="button"
                                class="catalog-select"
                                :aria-pressed="activeKey === catalog.key"
                                :aria-label="`选择目录：${catalog.title || '未命名目录'}`"
                                @click="activeKey = catalog.key"
                            ><el-icon><FolderOpened /></el-icon></button>
                            <el-input
                                v-model="catalog.title"
                                placeholder="输入目录标题"
                                maxlength="50"
                                aria-label="目录标题"
                                @focus="activeKey = catalog.key"
                            />
                            <span class="catalog-group-count">{{ catalog.children.length }}</span>
                            <button type="button" class="catalog-icon-button is-danger" aria-label="删除目录"
                                    @click="removeCatalog(catalog)"><el-icon><Delete /></el-icon></button>
                        </div>
                        <VueDraggable
                            v-model="catalog.children"
                            class="catalog-group-articles"
                            group="creator-wiki-articles"
                            handle=".catalog-article-drag"
                            draggable=".catalog-selected-article"
                            :animation="180"
                            :force-fallback="true"
                            :disabled="loading || saving"
                            :empty-insert-threshold="24"
                            ghost-class="catalog-drag-ghost"
                            @add="activeKey = catalog.key"
                        >
                            <p v-if="!catalog.children.length" class="catalog-group-empty">
                                <button type="button" class="catalog-text-button" @click="activeKey = catalog.key">
                                    {{ activeKey === catalog.key ? '点击左侧文章，添加到这里' : '选择此目录以添加文章' }}
                                </button>
                            </p>
                            <div v-for="(article, articleIndex) in catalog.children" :key="article.key"
                                 class="catalog-selected-article">
                                <button type="button" class="catalog-icon-button catalog-article-drag"
                                        aria-label="拖拽文章排序或移动目录"><Move :size="16" aria-hidden="true" /></button>
                                <span class="catalog-article-title">{{ article.title }}</span>
                                <button type="button" class="catalog-icon-button is-danger" aria-label="移回可选文章"
                                        @click="removeArticle(catalog, articleIndex)"><el-icon><Close /></el-icon></button>
                            </div>
                        </VueDraggable>
                    </section>
                </VueDraggable>
            </section>
        </fieldset>
        <template #footer>
            <div class="catalog-footer">
                <span>{{ dirty ? '有未保存的修改' : '目录已同步' }}</span>
                <div>
                    <button class="catalog-button" :disabled="saving" @click="requestClose">取消</button>
                    <button class="catalog-button catalog-save" :disabled="loading || loadError || saving"
                            @click="saveCatalogs">{{ saving ? '正在保存…' : '保存目录' }}</button>
                </div>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Close, Delete, Document, FolderOpened, Plus, Search } from '@element-plus/icons-vue'
import { GripVertical, Move } from 'lucide-vue-next'
import { VueDraggable } from 'vue-draggable-plus'
import { getCreatorWikiArticlePageList, getCreatorWikiCatalogList, updateCreatorWikiCatalog } from '@/api/creator/wiki'
import { showMessage, showModel } from '@/composables/util'

const emit = defineEmits(['saved'])
const visible = ref(false)
const wikiId = ref(null)
const wikiTitle = ref('')
const loading = ref(false)
const loadError = ref(false)
const saving = ref(false)
const catalogs = ref([])
const activeKey = ref(null)
const original = ref('[]')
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

const activeCatalog = computed(() => catalogs.value.find(item => item.key === activeKey.value))
const selectedIds = computed(() => catalogs.value.flatMap(item => item.children.map(child => child.articleId)))
const availableArticles = computed(() => articles.value.filter(item => !selectedIds.value.includes(item.id)))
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
const dirty = computed(() => JSON.stringify(payload.value) !== original.value)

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
    original.value = '[]'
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
        const res = await getCreatorWikiCatalogList(wikiId.value)
        if (currentSession !== session || !visible.value) return
        if (!res.success) throw new Error(res.message || '目录加载失败')
        catalogs.value = (res.data || []).map(item => ({
            key: `catalog-${++keySequence}`,
            title: item.title || '',
            children: (item.children || []).map(child => ({
                key: `article-${++keySequence}`, articleId: child.articleId, title: child.title
            }))
        }))
        activeKey.value = catalogs.value[0]?.key || null
        original.value = JSON.stringify(payload.value)
        await loadArticles()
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
        const res = await getCreatorWikiArticlePageList({
            id: wikiId.value, current: articlePage.value, size: 10,
            title: queryTitle.value, excludedArticleIds: selectedIds.value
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
    const key = `catalog-${++keySequence}`
    catalogs.value.push({ key, title: '', children: [] })
    activeKey.value = key
}

/**
 * 将文章加入选中目录，立即从左侧移除并补齐当前分页。
 */
function addArticle(article) {
    if (!activeCatalog.value || selectedIds.value.includes(article.id)) return
    activeCatalog.value.children.push({
        key: `article-${++keySequence}`, articleId: article.id, title: article.title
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
    catalogs.value = catalogs.value.filter(item => item.key !== catalog.key)
    if (activeKey.value === catalog.key) activeKey.value = catalogs.value[0]?.key || null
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
        const res = await updateCreatorWikiCatalog(wikiId.value, payload.value)
        if (!res.success) {
            showMessage(res.message || '目录保存失败', 'error')
            return
        }
        original.value = JSON.stringify(payload.value)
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
}

defineExpose({ open })
</script>

<style scoped>
:global(.creator-catalog-dialog) {
    max-width: calc(100vw - 32px);
    padding: 24px;
    border-radius: 20px;
    --catalog-muted: #6b7280;
    --catalog-border: #e5e7eb;
    --catalog-surface: #f8faf9;
    --catalog-accent: #059669;
    --catalog-selected: #ecfdf5;
}
:global(.dark .creator-catalog-dialog) {
    --catalog-muted: #9ca3af;
    --catalog-border: #374151;
    --catalog-surface: #242927;
    --catalog-accent: #34d399;
    --catalog-selected: #17392f;
}
.catalog-heading h2 { margin: 6px 0; font-size: 22px; color: var(--el-text-color-primary); }
.catalog-eyebrow { color: var(--catalog-accent); font-size: 12px; }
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
    background: var(--el-bg-color);
}
.catalog-source { border-right: 1px solid var(--catalog-border); }
.catalog-panel-heading { padding: 18px 18px 14px; }
.catalog-panel-heading h3 { font-size: 15px; font-weight: 600; margin: 0; color: var(--el-text-color-primary); }
.catalog-panel-heading h3 span { font-size: 12px; font-weight: 400; color: var(--catalog-muted); margin-left: 6px; }
.catalog-destination-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 8px; }
.catalog-search { display: flex; gap: 8px; padding: 0 18px 12px; }
.catalog-article-list, .catalog-tree { flex: 1; min-height: 0; overflow-y: auto; }
.catalog-tree { padding: 0 14px 14px; }
.catalog-source-article {
    width: 100%; display: flex; align-items: center; padding: 10px 18px;
    border-bottom: 1px solid var(--catalog-border); text-align: left;
}
.catalog-source-article:hover:not(:disabled) { background: var(--catalog-selected); }
.catalog-source-article:disabled { cursor: default; }
.catalog-article-title {
    color: var(--el-text-color-primary);
    overflow-wrap: anywhere;
    font-size: 14px;
    text-align: left;

}
.catalog-pagination {
    display: flex; align-items: center; justify-content: space-between; gap: 4px;
    padding: 12px; border-top: 1px solid var(--catalog-border); font-size: 12px; color: var(--catalog-muted);
}
.catalog-group {
    border: 1px solid var(--catalog-border);
    background: var(--el-bg-color);
    border-radius: 10px;
    margin-bottom: 12px;

}
.catalog-group.is-active { border-color: var(--catalog-accent); }
.catalog-group-heading { display: flex; align-items: center; gap: 2px; padding: 10px 6px; }
.catalog-group-heading :deep(.el-input) { flex: 1; min-width: 0; }
.catalog-group-heading :deep(.el-input__wrapper) { box-shadow: none; background: transparent; }
.catalog-group-heading :deep(.el-input__wrapper.is-focus) { box-shadow: 0 0 0 1px var(--catalog-accent) inset; }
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
.catalog-icon-button.is-danger:hover { color: #ef4444; }
.catalog-icon-button:disabled { opacity: 0.3; cursor: default; }
.catalog-group-empty { margin: 0; padding: 8px 16px 16px 36px; }
.catalog-group-empty button { font-size: 12px; }
.catalog-selected-article {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 10px 6px 10px 16px;
    border-top: 1px solid var(--catalog-border);

}
.catalog-selected-article > .catalog-article-title { flex: 1; min-width: 0; padding: 0 4px; }
.catalog-group-articles { min-height: 44px; }
.catalog-group-drag, .catalog-article-drag { cursor: grab; touch-action: none; }
.catalog-group-drag:active, .catalog-article-drag:active { cursor: grabbing; }
.catalog-drag-ghost { opacity: 0.35; }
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
.catalog-empty > .el-icon { font-size: 30px; opacity: 0.6; }
.catalog-empty p { margin: 0; }
.catalog-empty small { line-height: 1.7; }
.catalog-button {
    padding: 8px 14px;
    border: 1px solid var(--catalog-border);
    border-radius: 8px;
    font-size: 13px;
    white-space: nowrap;
    color: var(--el-text-color-primary);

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
.catalog-save, .catalog-save:hover:not(:disabled) { background: #059669; color: white; border-color: #059669; }
@media (max-width: 760px) {
    :global(.creator-catalog-dialog) { max-width: calc(100vw - 16px); padding: 16px; margin-top: 2vh; }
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
</style>
