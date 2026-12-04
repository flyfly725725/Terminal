<template>
    <main class="collection-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="wiki-title" :aria-busy="loading">
                <h1 id="wiki-title" class="mb-5 text-2xl font-semibold">知识库</h1>
                <div v-if="loading" class="collection-state">
                    <Loader variant="comet" :size="24" label="正在加载知识库" />
                </div>
                <div v-else-if="failed" class="collection-state" role="status">
                    <span>知识库加载失败</span>
                    <ButtonBase variant="outline" size="sm" @click="loadWikis">重试</ButtonBase>
                </div>
                <div v-else-if="!wikis.length" class="collection-state">
                    <AgentIcon name="BookOpenText" :size="28" aria-hidden="true" />
                    <span>暂无知识库</span>
                </div>
                <ul v-else class="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <li v-for="wiki in wikis" :key="wiki.id" class="min-w-0">
                        <Card interactive size="compact" class="wiki-book">
                            <img v-if="wiki.cover" :src="wiki.cover" class="wiki-cover" alt="" loading="lazy">
                            <div v-else class="wiki-cover wiki-cover-fallback">
                                <AgentIcon name="BookOpenText" :size="30" aria-hidden="true" />
                            </div>
                            <CardHeader>
                                <CardTitle as="h2" class="break-words">
                                    <RouterLink
                                        :to="{ path: '/wiki/' + wiki.id, query: { articleId: wiki.firstArticleId || undefined } }"
                                        :class="CARD_TARGET_CLASS"
                                    >{{ wiki.title }}</RouterLink>
                                </CardTitle>
                                <CardDescription v-if="wiki.summary" class="wiki-summary">{{ wiki.summary }}</CardDescription>
                            </CardHeader>
                            <CardFooter class="wiki-book-meta">
                                <span><AnimatedNumber :value="Number(wiki.articleCount) || 0" /> 篇文章</span>
                                <time v-if="wiki.updateTime" :datetime="wiki.updateTime.replace(' ', 'T')">
                                    {{ wiki.updateTime.slice(0, 10) }}
                                </time>
                            </CardFooter>
                        </Card>
                    </li>
                </ul>
            </section>

            <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
                <UserInfoCard />
            </aside>
        </div>
    </main>
    <Footer />
</template>

<script setup>
import { inject, ref } from 'vue'
import {
    AgentIcon, AnimatedNumber, ButtonBase, Card, CARD_TARGET_CLASS, CardDescription, CardFooter, CardHeader, CardTitle,
    Loader
} from 'beui-vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import { getWikiList } from '@/api/frontend/wiki'

const notifyError = inject('showFrontendToast')
const wikis = ref([])
const loading = ref(false)
const failed = ref(false)

/**
 * 读取可公开访问的知识库列表，并为加载失败提供重试入口。
 */
async function loadWikis() {
    loading.value = true
    failed.value = false
    try {
        const res = await getWikiList({ notifyError })
        if (!res?.success) throw new Error('知识库加载失败')
        wikis.value = res.data || []
    } catch {
        failed.value = true
    } finally {
        loading.value = false
    }
}

loadWikis()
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

.wiki-book {
    height: 100%;
    padding-top: 0;
}

.wiki-cover {
    display: block;
    width: 100%;
    aspect-ratio: 16 / 8;
    border-radius: calc(1rem - 1px) calc(1rem - 1px) 0 0;
    object-fit: cover;
    background: var(--beui-card);
}

.wiki-cover-fallback {
    display: grid;
    place-items: center;
    color: var(--beui-muted-foreground);
}

.wiki-summary {
    display: -webkit-box;
    overflow: hidden;
    overflow-wrap: anywhere;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
}

.wiki-book-meta {
    justify-content: space-between;
    flex-wrap: wrap;
    margin-top: auto;
    color: var(--beui-muted-foreground);
    font-size: 12px;
}
</style>
