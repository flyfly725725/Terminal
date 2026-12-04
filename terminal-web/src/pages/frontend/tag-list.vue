<template>
    <main class="taxonomy-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="taxonomy-title" :aria-busy="loading">
                <h1 id="taxonomy-title" class="mb-5 text-2xl font-semibold">标签</h1>
                <div v-if="loading" class="taxonomy-state">
                    <Loader variant="comet" :size="24" label="正在加载标签" />
                </div>
                <div v-else-if="failed" class="taxonomy-state" role="status">
                    <span>标签加载失败</span>
                    <ButtonBase size="sm" variant="outline" @click="loadItems">重试</ButtonBase>
                </div>
                <div v-else-if="!tags.length" class="taxonomy-state">暂无标签</div>
                <Card v-else size="compact">
                    <CardContent>
                        <ul class="flex flex-wrap gap-2">
                            <li v-for="tag in tags" :key="tag.id" class="min-w-0 max-w-full">
                                <RouterLink
                                    :to="{ path: '/tag/article/list', query: { id: tag.id, name: tag.name } }"
                                    class="tag-link"
                                >
                                    <span>{{ tag.name }}</span>
                                    <AnimatedNumber :value="Number(tag.count) || 0" class="taxonomy-count" />
                                </RouterLink>
                            </li>
                        </ul>
                    </CardContent>
                </Card>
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
import { AnimatedNumber, ButtonBase, Card, CardContent, Loader } from 'beui-vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import { getTagList } from '@/api/frontend/tag'

const notifyError = inject('showFrontendToast')
const tags = ref([])
const loading = ref(false)
const failed = ref(false)

/**
 * 加载前台标签及文章数量，失败时显示重试入口。
 */
async function loadItems() {
    loading.value = true
    failed.value = false
    try {
        const res = await getTagList(undefined, { notifyError })
        if (!res?.success) throw new Error('标签加载失败')
        tags.value = res.data || []
    } catch {
        failed.value = true
    } finally {
        loading.value = false
    }
}

loadItems()
</script>

<style scoped>
.taxonomy-page { color: var(--beui-foreground); }

.taxonomy-state {
    display: grid;
    justify-items: center;
    gap: 10px;
    padding: 48px 12px;
    color: var(--beui-muted-foreground);
    font-size: 14px;
}

.taxonomy-count {
    color: var(--beui-muted-foreground);
    font-size: 13px;
}

.tag-link {
    display: inline-flex;
    min-height: 38px;
    max-width: 100%;
    align-items: center;
    gap: 8px;
    padding: 4px 12px;
    overflow-wrap: anywhere;
    border: 1px solid var(--beui-border);
    border-radius: 999px;
    color: var(--beui-foreground);
    background: var(--beui-card);
    transition: border-color 150ms ease, background-color 150ms ease;
}

.tag-link:is(:hover, :focus-visible) {
    border-color: var(--beui-border-strong);
    background: var(--beui-background);
}

.tag-link:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: 2px;
}
</style>
