<template>
    <div v-if="total > 0" class="creator-list-pagination">
        <span>共 {{ total }} {{ unit }}</span>
        <CreatorSelect v-if="sizeOptions.length" class="creator-page-size-select" :model-value="size"
                       :options="sizeOptions" label="每页条数" :disabled="loading"
                       @update:model-value="$emit('size-change', $event)" />
        <Pagination :page="current" :total-pages="Math.max(1, Math.ceil(total / size))" :siblings="0"
                    :labels="labels" :disabled="loading" @change="$emit('page-change', $event)" />
    </div>
</template>

<script setup>
import { Pagination } from 'beui-vue'
import CreatorSelect from './CreatorSelect.vue'

defineProps({
    total: { type: Number, required: true },
    current: { type: Number, required: true },
    size: { type: Number, required: true },
    unit: { type: String, default: '条' },
    loading: Boolean,
    sizeOptions: { type: Array, default: () => [10, 20, 50].map(value => ({ value, label: `${value} 条/页` })) }
})
defineEmits(['page-change', 'size-change'])
const labels = { label: '分页', previous: '上一页', next: '下一页', back: '向前 {count} 页', forward: '向后 {count} 页', page: '第 {page} 页' }
</script>

<style scoped>
.creator-list-pagination {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-end;
    gap: 8px 12px;
    padding: 12px 0 0;
    border-top: 1px solid var(--beui-border);
    color: var(--beui-muted-foreground);
    font-size: 13px;
}
.creator-list-pagination > span:first-child { margin-right: auto; }
.creator-page-size-select { width: 124px; }
</style>
