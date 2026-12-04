<template>
    <main class="collection-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="archive-title" :aria-busy="loading">
                <h1 id="archive-title" class="mb-5 text-2xl font-semibold">归档</h1>
                <div v-if="loading && !archives.length" class="collection-state">
                    <Loader variant="comet" :size="24" label="正在加载归档" />
                </div>
                <div v-else-if="!archives.length && !failed" class="collection-state">
                    <AgentIcon name="Folder" :size="28" aria-hidden="true" />
                    <span>暂无归档</span>
                </div>
                <div v-else class="grid gap-4">
                    <Card v-for="archive in archives" :key="archive.month" size="compact">
                        <CardHeader>
                            <div class="archive-month">
                                <CardTitle as="h2">{{ archive.month }}</CardTitle>
                                <span><AnimatedNumber :value="archive.articles.length" /> 篇</span>
                            </div>
                        </CardHeader>
                        <CardContent>
                            <SharedLayoutBg as="ul" :inset="0">
                                <li v-for="article in archive.articles" :key="article.id">
                                    <RouterLink :to="'/article/' + article.id" class="archive-link">
                                        <time :datetime="article.createDate">{{ formatDay(article.createDate) }}</time>
                                        <span class="archive-title">{{ article.title }}</span>
                                        <img v-if="article.cover" :src="article.cover" alt="" loading="lazy">
                                        <AgentIcon name="ChevronRight" :size="14" aria-hidden="true" />
                                    </RouterLink>
                                </li>
                            </SharedLayoutBg>
                        </CardContent>
                    </Card>
                </div>
                <div v-if="failed" class="collection-state" role="status">
                    <span>归档加载失败</span>
                    <ButtonBase variant="outline" size="sm" @click="getArchives(failedPage)">重试</ButtonBase>
                </div>
                <div v-if="pages > 1" class="archive-pagination">
                    <Pagination
                        :page="current"
                        :total-pages="pages"
                        :siblings="0"
                        :disabled="loading"
                        :labels="paginationLabels"
                        @change="getArchives"
                    />
                </div>
            </section>

            <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
                <UserInfoCard />
                <CategoryListCard />
            </aside>
        </div>
    </main>
    <Footer />
</template>

<script setup>
import { inject, ref } from 'vue'
import {
    AgentIcon, AnimatedNumber, ButtonBase, Card, CardContent, CardHeader, CardTitle, Loader, Pagination, SharedLayoutBg
} from 'beui-vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import { getArchivePageList } from '@/api/frontend/archive'

const notifyError = inject('showFrontendToast')
const archives = ref([])
const current = ref(1)
const size = ref(10)
const pages = ref(0)
const loading = ref(false)
const failed = ref(false)
const failedPage = ref(1)
const paginationLabels = {
    label: '归档分页', previous: '上一页', next: '下一页',
    back: '向前跳过 {count} 页', forward: '向后跳过 {count} 页', page: '第 {page} 页'
}

/**
 * 从归档日期提取日，保留接口提供的完整日期作为时间语义。
 */
function formatDay(date) {
    return String(date || '').match(/^\d{4}[-/]\d{1,2}[-/](\d{1,2})/)?.[1].padStart(2, '0') ?? date
}

/**
 * 更新归档分页，失败时保留上一页并允许重试。
 */
async function getArchives(page) {
    if (loading.value || page < 1 || (pages.value > 0 && page > pages.value)) return
    loading.value = true
    failed.value = false
    try {
        const res = await getArchivePageList({ current: page, size: size.value }, { notifyError })
        if (!res?.success) throw new Error('归档加载失败')
        archives.value = res.data || []
        current.value = res.current
        size.value = res.size
        pages.value = res.pages
    } catch {
        failedPage.value = page
        failed.value = true
    } finally {
        loading.value = false
    }
}

getArchives(1)
</script>

<style scoped>
.collection-page { color: var(--beui-foreground); }

.collection-state {
    display: grid;
    justify-items: center;
    gap: 12px;
    padding: 48px 12px;
    color: var(--beui-muted-foreground);
    font-size: 14px;
}

.archive-month,
.archive-link {
    display: flex;
    align-items: center;
    gap: 12px;
}

.archive-month {
    justify-content: space-between;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}

.archive-link {
    min-height: 48px;
    padding: 6px 8px;
    border-radius: 8px;
    color: var(--beui-muted-foreground);
}

.archive-link:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: -2px;
}

.archive-link time {
    flex: 0 0 2ch;
    font-variant-numeric: tabular-nums;
}

.archive-title {
    min-width: 0;
    flex: 1;
    color: var(--beui-foreground);
    overflow-wrap: anywhere;
}

.archive-link img {
    width: 44px;
    height: 32px;
    flex: none;
    border-radius: 6px;
    object-fit: cover;
}

.archive-link svg { flex: none; }

.archive-pagination {
    display: flex;
    justify-content: safe center;
    padding-block: 24px 4px;
    overflow-x: auto;
}
</style>
