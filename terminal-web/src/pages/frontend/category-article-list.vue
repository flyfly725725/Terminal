<template>
    <main class="taxonomy-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="taxonomy-title" :aria-busy="loading">
                <h1 id="taxonomy-title" class="mb-5 break-words text-2xl font-semibold">{{ title }}</h1>
                <div v-if="loading && !articles.length" class="taxonomy-state">
                    <Loader variant="comet" :size="24" label="正在加载文章" />
                </div>
                <div v-else-if="!articles.length && !failedPage" class="taxonomy-state">暂无文章</div>
                <Card v-if="articles.length" size="compact">
                    <CardContent>
                        <SharedLayoutBg :key="current" as="ul" :inset="0">
                            <li v-for="article in articles" :key="article.id">
                                <RouterLink :to="'/article/' + article.id" class="taxonomy-article">
                                    <time v-if="article.createDate" :datetime="article.createDate">
                                        {{ article.createDate }}
                                    </time>
                                    <span class="taxonomy-article-title">{{ article.title }}</span>
                                    <ArticleSourceInfo :source-type="article.sourceType" />
                                    <AgentIcon name="ChevronRight" :size="14" aria-hidden="true" />
                                </RouterLink>
                            </li>
                        </SharedLayoutBg>
                    </CardContent>
                </Card>
                <div v-if="failedPage" class="taxonomy-state" role="status">
                    <span>文章加载失败</span>
                    <ButtonBase size="sm" variant="outline" @click="loadArticles(failedPage)">重试</ButtonBase>
                </div>
                <div v-if="pages > 1" class="taxonomy-pagination">
                    <Pagination
                        :page="current"
                        :total-pages="pages"
                        :siblings="0"
                        :disabled="loading"
                        :labels="paginationLabels"
                        @change="loadArticles"
                    />
                </div>
            </section>
            <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
                <UserInfoCard />
                <CategoryListCard />
                <TagListCard />
            </aside>
        </div>
    </main>
    <Footer />
</template>

<script setup>
import { computed, inject, onBeforeUnmount, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { AgentIcon, ButtonBase, Card, CardContent, Loader, Pagination, SharedLayoutBg } from 'beui-vue'
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import { getCategoryArticlePageList } from '@/api/frontend/category'
import { getTagArticlePageList } from '@/api/frontend/tag'

const props = defineProps({ tag: Boolean })
const route = useRoute()
const notifyError = inject('showFrontendToast')
const articles = ref([])
const current = ref(1)
const pages = ref(0)
const loading = ref(false)
const failedPage = ref(0)
let requestSequence = 0

const filterId = computed(() => typeof route.query.id === 'string' ? route.query.id : '')
const title = computed(() => {
    const name = route.query.name
    if (typeof name !== 'string' || !name) return props.tag ? '标签' : '分类'
    return props.tag ? '# ' + name : name
})
const paginationLabels = {
    label: '文章分页', previous: '上一页', next: '下一页',
    back: '向前跳过 {count} 页', forward: '向后跳过 {count} 页', page: '第 {page} 页'
}

watch(filterId, () => {
    ++requestSequence
    articles.value = []
    current.value = 1
    pages.value = 0
    loading.value = false
    failedPage.value = 0
    if (filterId.value) loadArticles(1)
}, { immediate: true })

onBeforeUnmount(() => { ++requestSequence })

/**
 * 加载当前分类或标签下的指定页，忽略切换筛选条件前的响应。
 */
async function loadArticles(page) {
    if (loading.value || !filterId.value || page < 1 || (pages.value && page > pages.value)) return
    const sequence = ++requestSequence
    loading.value = true
    failedPage.value = 0
    try {
        const fetchPage = props.tag ? getTagArticlePageList : getCategoryArticlePageList
        const res = await fetchPage({ current: page, size: 10, id: filterId.value }, { notifyError })
        if (sequence !== requestSequence) return
        if (!res?.success) throw new Error('文章加载失败')
        articles.value = res.data || []
        current.value = res.current || page
        pages.value = res.pages || 0
    } catch {
        if (sequence === requestSequence) failedPage.value = page
    } finally {
        if (sequence === requestSequence) loading.value = false
    }
}
</script>

<style scoped>
.taxonomy-page { color: var(--beui-foreground); }

.taxonomy-state {
    display: grid;
    justify-items: center;
    gap: 10px;
    padding: 42px 12px;
    color: var(--beui-muted-foreground);
}

.taxonomy-article {
    display: flex;
    min-height: 48px;
    align-items: center;
    flex-wrap: wrap;
    gap: 5px 12px;
    padding: 8px;
    border-radius: 8px;
    color: var(--beui-muted-foreground);
}

.taxonomy-article:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: -2px;
}

.taxonomy-article time { font-size: 12px; font-variant-numeric: tabular-nums; }
.taxonomy-article svg { flex: none; }

.taxonomy-article-title {
    min-width: 6rem;
    flex: 1;
    overflow-wrap: anywhere;
    color: var(--beui-foreground);
}

.taxonomy-pagination {
    display: flex;
    justify-content: safe center;
    padding-block: 24px 4px;
    overflow-x: auto;
}
</style>
