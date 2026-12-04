<template>
    <main class="memory-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <Tabs v-model="selectedType" variant="underline" :labels="{ list: '碎记类型' }">
            <div class="memory-toolbar">
                <div class="memory-heading">
                    <h1 class="text-2xl font-semibold">碎记</h1>
                    <span v-if="total"><AnimatedNumber :value="total" /> 条</span>
                </div>
                <div class="memory-tab-scroll">
                    <TabsList>
                        <TabsTrigger v-for="type in types" :key="type.id" :value="type.id">
                            {{ type.name }}
                        </TabsTrigger>
                    </TabsList>
                </div>
            </div>

            <TabsContent :value="selectedType">
                <div class="memory-layout">
                    <Card size="compact" class="memory-timeline">
                        <CardContent ref="timelineCard" class="memory-timeline-scroll" @scroll.passive="onTimelineScroll">
                            <section v-for="group in groups" :key="group.recordTime" class="memory-month">
                                <h2 class="memory-month-heading">
                                    <time :datetime="group.recordTime">{{ formatMonth(group.recordTime) }}</time>
                                    <span><AnimatedNumber :value="group.list.length" /> 篇</span>
                                </h2>
                                <SharedLayoutBg :key="group.list.length" as="ul" :inset="0">
                                    <li v-for="item in group.list" :key="item.id">
                                        <ButtonBase
                                            class="memory-entry"
                                            variant="ghost"
                                            :aria-pressed="selectedMemory?.id === item.id"
                                            @click="selectMemory(item)"
                                        >
                                            <span>{{ item.title }}</span>
                                            <time v-if="item.recordTime" :datetime="item.recordTime">
                                                {{ item.recordTime.slice(5, 10) }}
                                            </time>
                                        </ButtonBase>
                                    </li>
                                </SharedLayoutBg>
                            </section>
                            <div v-if="loading" class="memory-state">
                                <Loader variant="comet" :size="22" label="正在加载碎记" />
                            </div>
                            <div v-else-if="failedPage" class="memory-state" role="status">
                                <span>碎记加载失败</span>
                                <ButtonBase size="sm" variant="outline" @click="loadPage(failedPage)">重试</ButtonBase>
                            </div>
                            <div v-else-if="!groups.length" class="memory-state">暂无碎记</div>
                            <div v-else-if="current < pages" class="memory-state">
                                <ButtonBase size="sm" variant="ghost" @click="loadPage(current + 1)">加载更多</ButtonBase>
                            </div>
                        </CardContent>
                    </Card>

                    <section ref="readingSection" class="memory-reading" aria-label="碎记正文">
                        <Card size="compact" class="memory-reading-card">
                            <template v-if="selectedMemory">
                                <CardHeader class="memory-article-header">
                                    <CardTitle as="h2" class="break-words">{{ selectedMemory.title }}</CardTitle>
                                    <CardDescription>
                                        <time :datetime="selectedMemory.recordTime">
                                            {{ formatFullDate(selectedMemory.recordTime) }}
                                        </time>
                                    </CardDescription>
                                    <CardAction>
                                        <CopyButton
                                            :key="selectedMemory.id"
                                            :value="shareUrl"
                                            :labels="{ copy: '复制碎记链接', copied: '已复制' }"
                                        />
                                    </CardAction>
                                </CardHeader>
                                <CardContent :key="selectedMemory.id" class="memory-article-body">
                                    <MdPreview :model-value="selectedMemory.content || ''"
                                               :theme="isDark ? 'dark' : 'light'" preview-theme="github" />
                                </CardContent>
                            </template>
                            <CardContent v-else class="memory-state">
                                <Loader v-if="loading" variant="comet" :size="22" label="正在加载碎记正文" />
                                <span v-else>暂无内容</span>
                            </CardContent>
                        </Card>
                    </section>
                </div>
            </TabsContent>
        </Tabs>
    </main>
    <Footer />
</template>

<script setup>
import { computed, inject, onBeforeUnmount, ref, watch } from 'vue'
import { useDark, useMediaQuery } from '@vueuse/core'
import { useRoute, useRouter } from 'vue-router'
import {
    AnimatedNumber, ButtonBase, Card, CardAction, CardContent, CardDescription, CardHeader, CardTitle,
    CopyButton, Loader, SharedLayoutBg, Tabs, TabsContent, TabsList, TabsTrigger, useReducedMotion
} from 'beui-vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { getMemoryDetail, getMemoryPageList, getMemoryTypeList } from '@/api/frontend/memory'

const route = useRoute()
const router = useRouter()
const isDark = useDark()
const isNarrow = useMediaQuery('(max-width: 767px)')
const reduceMotion = useReducedMotion()
const requestOptions = { notifyError: inject('showFrontendToast') }
const types = ref([{ id: 'all', name: '全部' }])
const selectedType = ref('all')
const groups = ref([])
const current = ref(0)
const pages = ref(0)
const total = ref(0)
const loading = ref(false)
const failedPage = ref(0)
const selectedMemory = ref(null)
const timelineCard = ref(null)
const readingSection = ref(null)
let requestSequence = 0
let selectionSequence = 0

const shareUrl = computed(() => {
    const href = router.resolve({ path: '/memory/list', query: { id: selectedMemory.value?.id } }).href
    return new URL(href, window.location.origin).href
})

watch(selectedType, () => {
    ++requestSequence
    ++selectionSequence
    groups.value = []
    selectedMemory.value = null
    current.value = 0
    pages.value = 0
    total.value = 0
    loading.value = false
    timelineCard.value?.$el?.scrollTo({ top: 0 })
    loadPage(1)
}, { immediate: true })

watch(() => route.query.id, (id) => {
    if (current.value) selectLinkedMemory(id)
})

onBeforeUnmount(() => {
    ++requestSequence
    ++selectionSequence
})

/**
 * 读取一页碎记并按月份追加，切换分类时忽略旧请求。
 */
async function loadPage(page) {
    if (loading.value || (page > 1 && page > pages.value)) return

    const sequence = ++requestSequence
    const params = { current: page, size: 20 }
    if (selectedType.value !== 'all') params.type = Number(selectedType.value)

    loading.value = true
    failedPage.value = 0
    try {
        const res = await getMemoryPageList(params, requestOptions)
        if (sequence !== requestSequence) return
        if (!res?.success) throw new Error('碎记加载失败')

        groups.value = page === 1 ? res.data || [] : mergeGroups(groups.value, res.data || [])
        current.value = res.current || page
        pages.value = res.pages || 0
        total.value = res.total || 0
        if (page === 1) await selectLinkedMemory(selectedType.value === 'all' ? route.query.id : null)
    } catch {
        if (sequence === requestSequence) failedPage.value = page
    } finally {
        if (sequence === requestSequence) loading.value = false
    }
}

/**
 * 将跨页的同一个月份合并，保持时间线按月倒序。
 */
function mergeGroups(existing, incoming) {
    const byMonth = new Map(existing.map(group => [group.recordTime, [...group.list]]))
    for (const group of incoming) {
        const entries = byMonth.get(group.recordTime) || []
        byMonth.set(group.recordTime, [...entries, ...group.list])
    }

    return Array.from(byMonth.entries())
        .sort(([before], [after]) => after.localeCompare(before))
        .map(([recordTime, list]) => ({ recordTime, list }))
}

/**
 * 打开分享链接指定的碎记，目标不在首屏时通过详情接口读取。
 */
async function selectLinkedMemory(id) {
    const sequence = ++selectionSequence
    const records = groups.value.flatMap(group => group.list)
    const matched = id && records.find(item => String(item.id) === String(id))
    selectedMemory.value = matched || records[0] || null
    if (typeof id !== 'string' || !id || matched) return

    try {
        const res = await getMemoryDetail(id, requestOptions)
        if (sequence === selectionSequence && res?.success && res.data) selectedMemory.value = res.data
    } catch {
        // 请求失败时保留时间线默认选中的记录。
    }
}

/**
 * 选择时间线中的碎记，手机端将阅读区带入视口。
 */
function selectMemory(item) {
    ++selectionSequence
    selectedMemory.value = item
    if (isNarrow.value) {
        readingSection.value?.scrollIntoView({ behavior: reduceMotion.value ? 'instant' : 'smooth' })
    }
}

/**
 * 接近时间线底部时加载下一页，失败后交给重试按钮。
 */
function onTimelineScroll(event) {
    const { scrollTop, clientHeight, scrollHeight } = event.currentTarget
    if (!failedPage.value && scrollTop + clientHeight >= scrollHeight - 100) loadPage(current.value + 1)
}

/**
 * 将月份分组显示为中文年月。
 */
function formatMonth(value) {
    const [year, month] = value.split('-')
    return month ? `${year} 年 ${Number(month)} 月` : value
}

/**
 * 将记录日期显示为中文年月日。
 */
function formatFullDate(value) {
    if (!value) return ''
    const [year, month, day] = value.slice(0, 10).split('-')
    return month && day ? `${year} 年 ${Number(month)} 月 ${Number(day)} 日` : value
}

getMemoryTypeList(requestOptions).then(res => {
    if (!res?.success || !Array.isArray(res.data)) return
    types.value = [
        ...types.value,
        ...res.data.flatMap(item => Object.entries(item).map(([id, name]) => ({ id, name })))
    ]
}).catch(() => {
    // 类型加载失败时仍可浏览全部碎记。
})
</script>

<style scoped>
.memory-page { color: var(--beui-foreground); }

.memory-toolbar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 18px;
}

.memory-heading,
.memory-month-heading {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 10px;
}

.memory-heading > span,
.memory-month-heading > span {
    color: var(--beui-muted-foreground);
    font-size: 13px;
}

.memory-tab-scroll { min-width: 0; max-width: 100%; overflow-x: auto; }
.memory-tab-scroll :deep([role='tablist']) { width: max-content; }

.memory-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 16px;
}

.memory-timeline,
.memory-reading,
.memory-reading-card { min-width: 0; min-height: 0; }
.memory-reading { scroll-margin-top: 80px; }

.memory-timeline-scroll {
    max-height: 46vh;
    overflow-y: auto;
    scrollbar-width: thin;
    scrollbar-color: var(--beui-border-strong) transparent;
}

.memory-month + .memory-month { margin-top: 12px; }

.memory-month-heading {
    padding: 4px 6px 8px;
    color: var(--beui-foreground);
    font-size: 13px;
    font-weight: 550;
}

.memory-timeline .memory-entry {
    width: 100%;
    min-height: 44px;
    height: auto;
    justify-content: space-between;
    gap: 8px;
    padding: 6px 8px;
    border-radius: 8px;
    text-align: start;
    white-space: normal;
}

.memory-timeline .memory-entry:hover { background: transparent; }
.memory-timeline .memory-entry[aria-pressed='true'] {
    color: var(--beui-foreground);
    background: var(--beui-card);
}

.memory-entry span { overflow-wrap: anywhere; }
.memory-entry time { flex: none; font-size: 12px; font-variant-numeric: tabular-nums; }

.memory-state {
    display: grid;
    justify-items: center;
    gap: 8px;
    padding: 12px;
    color: var(--beui-muted-foreground);
    font-size: 13px;
}

.memory-article-header { padding-bottom: 12px; border-bottom: 1px solid var(--beui-border); }
.memory-article-header :deep(.be-card-title) { font-size: 20px; }
.memory-article-body { min-height: 0; overflow-y: auto; }

.memory-article-body :deep(.md-editor) {
    background: transparent;
    --md-bk-color: transparent;
    --md-color: var(--beui-foreground);
    --md-border-color: var(--beui-border);
}

.memory-article-body :deep(.md-editor-preview) {
    --md-theme-color: var(--beui-foreground);
    --md-theme-bg-color: var(--beui-background);
    --md-theme-border-color: var(--beui-border);
    --md-theme-link-color: var(--beui-accent-text);
}

.memory-article-body :deep(.md-editor-preview-wrapper) { padding: 0; }

@media (min-width: 768px) {
    .memory-layout {
        height: max(420px, calc(100dvh - 13rem));
        grid-template-columns: minmax(12rem, 23%) minmax(0, 1fr);
    }

    .memory-timeline-scroll { max-height: none; }
    .memory-reading-card { height: 100%; }
}
</style>
