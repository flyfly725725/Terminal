<template>
    <Card v-if="categories.length" size="compact">
        <CardHeader>
            <CardTitle as="h3">分类</CardTitle>
        </CardHeader>
        <CardContent>
            <SharedLayoutBg as="ul" :inset="0">
                <li v-for="category in categories" :key="category.id">
                    <RouterLink
                        :to="{ path: '/category/article/list', query: { id: category.id, name: category.name } }"
                        class="category-link"
                    >
                        <span class="min-w-0 break-words">{{ category.name }}</span>
                        <AnimatedNumber :value="Number(category.count) || 0" class="category-count" />
                    </RouterLink>
                </li>
            </SharedLayoutBg>
        </CardContent>
    </Card>
</template>

<script setup>
import { ref } from 'vue'
import { AnimatedNumber, Card, CardContent, CardHeader, CardTitle, SharedLayoutBg } from 'beui-vue'
import { getCategoryList } from '@/api/frontend/category'

const categories = ref([])
getCategoryList().then((res) => {
    if (res.success) categories.value = res.data || []
}).catch(() => {
    // 请求失败由拦截器提示。
})
</script>

<style scoped>
.category-link {
    display: flex;
    min-height: 40px;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 6px 10px;
    border-radius: 8px;
    color: var(--beui-foreground);
}

.category-link:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: -2px;
}

.category-count {
    flex: none;
    color: var(--beui-muted-foreground);
}
</style>
