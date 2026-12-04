<template>
    <main class="taxonomy-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="taxonomy-title" :aria-busy="loading">
                <h1 id="taxonomy-title" class="mb-5 text-2xl font-semibold">分类</h1>
                <div v-if="loading" class="taxonomy-state">
                    <Loader variant="comet" :size="24" label="正在加载分类" />
                </div>
                <div v-else-if="failed" class="taxonomy-state" role="status">
                    <span>分类加载失败</span>
                    <ButtonBase size="sm" variant="outline" @click="loadItems">重试</ButtonBase>
                </div>
                <div v-else-if="!categories.length" class="taxonomy-state">暂无分类</div>
                <ul v-else class="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <li v-for="category in categories" :key="category.id" class="min-w-0">
                        <Card size="compact" interactive class="h-full">
                            <CardHeader>
                                <div class="category-heading">
                                    <span v-if="category.icon" aria-hidden="true">{{ category.icon }}</span>
                                    <AgentIcon v-else name="Folder" :size="18" aria-hidden="true" />
                                    <CardTitle as="h2">
                                        <RouterLink
                                            :to="{ path: '/category/article/list',
                                                query: { id: category.id, name: category.name } }"
                                            :class="CARD_TARGET_CLASS"
                                        >{{ category.name }}</RouterLink>
                                    </CardTitle>
                                </div>
                                <CardDescription v-if="category.description" class="break-words">
                                    {{ category.description }}
                                </CardDescription>
                            </CardHeader>
                            <CardFooter class="taxonomy-count">
                                <span><AnimatedNumber :value="Number(category.count) || 0" /> 篇</span>
                            </CardFooter>
                        </Card>
                    </li>
                </ul>
            </section>
            <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
                <UserInfoCard />
                <TagListCard />
            </aside>
        </div>
    </main>
    <Footer />
</template>

<script setup>
import { inject, ref } from 'vue'
import {
    AgentIcon, AnimatedNumber, ButtonBase, Card, CARD_TARGET_CLASS, CardDescription, CardFooter, CardHeader,
    CardTitle, Loader
} from 'beui-vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import { getCategoryList } from '@/api/frontend/category'

const notifyError = inject('showFrontendToast')
const categories = ref([])
const loading = ref(false)
const failed = ref(false)

/**
 * 加载前台分类及文章数量，失败时显示重试入口。
 */
async function loadItems() {
    loading.value = true
    failed.value = false
    try {
        const res = await getCategoryList(undefined, { notifyError })
        if (!res?.success) throw new Error('分类加载失败')
        categories.value = res.data || []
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

.category-heading {
    display: flex;
    align-items: center;
    gap: 8px;
    overflow-wrap: anywhere;
}

.category-heading svg { flex: none; }
.taxonomy-count { margin-top: auto; }
</style>
