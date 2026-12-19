<template>
    <main class="changelog-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="changelog-toolbar">
            <div class="changelog-heading">
                <h1 class="text-2xl font-semibold">更新日志</h1>
                <span v-if="current" class="changelog-count"><AnimatedNumber :value="total" /> 个版本</span>
            </div>
        </div>

        <section :aria-busy="loading" aria-label="更新日志列表">
            <div class="changelog-list">
                <Card v-for="entry in entries" :key="entry.id" size="compact">
                    <CardHeader>
                        <div class="changelog-card-header">
                            <div class="changelog-meta">
                                <span class="changelog-tag changelog-tag--version changelog-code">
                                    {{ entry.version }}
                                </span>
                                <span v-if="entry.isMilestone" class="changelog-tag changelog-tag--milestone">
                                    重要更新
                                </span>
                                <span v-for="scope in entry.scopes" :key="scope" class="changelog-tag">
                                    {{ scope }}
                                </span>
                            </div>
                            <time class="changelog-date changelog-code" :datetime="entry.releaseDate">
                                {{ entry.releaseDate }}
                            </time>
                        </div>
                        <CardTitle as="h2" class="changelog-title">{{ entry.title }}</CardTitle>
                    </CardHeader>
                    <CardContent class="changelog-content">
                        <MdPreview :id="`changelog-${entry.id}`" :model-value="entry.content"
                                   :theme="isDark ? 'dark' : 'light'" preview-theme="github" />
                    </CardContent>
                </Card>
            </div>

            <div v-if="loading" class="changelog-state">
                <Loader variant="comet" :size="24" label="正在加载更新日志" />
            </div>
            <div v-else-if="failedPage" class="changelog-state" role="status">
                <span>更新日志加载失败</span>
                <ButtonBase variant="outline" size="sm" @click="loadPage(failedPage)">重试</ButtonBase>
            </div>
            <div v-else-if="!entries.length" class="changelog-state">暂无更新日志</div>
            <div v-else-if="current < pages" class="changelog-state">
                <ButtonBase variant="outline" size="sm" @click="loadPage(current + 1)">加载更多</ButtonBase>
            </div>
        </section>
    </main>
    <Footer />
</template>

<script setup>
import { defineAsyncComponent, onScopeDispose, ref } from 'vue'
import { useDark } from '@vueuse/core'
import { AnimatedNumber, ButtonBase, Card, CardContent, CardHeader, CardTitle, Loader } from 'beui-vue'
import 'md-editor-v3/lib/preview.css'
import '@/assets/changelog.css'
import { getChangelogPageList } from '@/api/frontend/changelog'
import Footer from '@/layouts/frontend/components/Footer.vue'

const MdPreview = defineAsyncComponent(() => import('md-editor-v3').then(module => module.MdPreview))
const isDark = useDark()
const entries = ref([])
const total = ref(0)
const pages = ref(0)
const current = ref(0)
const loading = ref(false)
const failedPage = ref(0)
let requestSequence = 0

onScopeDispose(() => { requestSequence++ })

/**
 * 按发布日期倒序追加一页更新日志，离开页面时丢弃尚未完成的请求。
 */
async function loadPage(page) {
    const sequence = ++requestSequence
    loading.value = true
    failedPage.value = 0
    try {
        const res = await getChangelogPageList({ current: page, size: 10 }, {
            notifyError: () => {}
        })
        if (sequence !== requestSequence) return
        if (!res.success) throw new Error('更新日志加载失败')

        const merged = new Map(entries.value.map(entry => [entry.id, entry]))
        for (const entry of res.data) merged.set(entry.id, entry)
        entries.value = [...merged.values()]
        current.value = res.current
        total.value = res.total
        pages.value = res.pages
    } catch {
        if (sequence === requestSequence) failedPage.value = page
    } finally {
        if (sequence === requestSequence) loading.value = false
    }
}

loadPage(1)
</script>

<style scoped>
.changelog-page {
    color: var(--beui-foreground);
}

.changelog-toolbar,
.changelog-heading,
.changelog-card-header {
    display: flex;
    align-items: center;
    gap: 12px;
}

.changelog-toolbar,
.changelog-card-header {
    justify-content: space-between;
    flex-wrap: wrap;
}

.changelog-toolbar {
    margin-bottom: 20px;
}

.changelog-count,
.changelog-date {
    color: var(--beui-muted-foreground);
    font-size: 13px;
    white-space: nowrap;
}

.changelog-list {
    display: grid;
    gap: 16px;
}

.changelog-title {
    margin-top: 12px;
    overflow-wrap: anywhere;
}

.changelog-state {
    display: grid;
    justify-items: center;
    gap: 12px;
    padding: 32px 12px;
    color: var(--beui-muted-foreground);
    font-size: 14px;
}

.changelog-content {
    min-width: 0;
    isolation: isolate;
}

.changelog-content :deep(.md-editor) {
    --md-color: var(--beui-foreground);
    --md-bk-color: transparent;
    background: transparent;
}

.changelog-content :deep(.md-editor-preview) {
    --md-theme-color: var(--beui-foreground);
    --md-theme-link-color: var(--beui-accent-text);
    overflow-wrap: anywhere;
}

.changelog-content :deep(.md-editor-preview-wrapper) {
    padding: 0;
}
</style>
