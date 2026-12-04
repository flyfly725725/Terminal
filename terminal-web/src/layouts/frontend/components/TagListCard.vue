<template>
    <Card v-if="tags.length" size="compact">
        <CardHeader>
            <CardTitle as="h3">标签</CardTitle>
        </CardHeader>
        <CardContent>
            <ul class="flex flex-wrap gap-2">
                <li v-for="tag in tags" :key="tag.id" class="min-w-0 max-w-full">
                    <RouterLink
                        :to="{ path: '/tag/article/list', query: { id: tag.id, name: tag.name } }"
                        class="sidebar-tag"
                    >
                        {{ tag.name }}
                    </RouterLink>
                </li>
            </ul>
        </CardContent>
    </Card>
</template>

<script setup>
import { ref } from 'vue'
import { Card, CardContent, CardHeader, CardTitle } from 'beui-vue'
import { getTagList } from '@/api/frontend/tag'

const tags = ref([])
getTagList().then((res) => {
    if (res.success) tags.value = res.data || []
}).catch(() => {
    // 请求失败由拦截器提示。
})
</script>

<style scoped>
.sidebar-tag {
    display: block;
    padding: 5px 10px;
    overflow-wrap: anywhere;
    border: 1px solid var(--beui-border);
    border-radius: 999px;
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
    font-size: 13px;
    transition: color 150ms ease, border-color 150ms ease;
}

.sidebar-tag:is(:hover, :focus-visible) {
    border-color: var(--beui-border-strong);
    color: var(--beui-foreground);
}

.sidebar-tag:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: 2px;
}
</style>
