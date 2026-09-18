<template>
    <span class="site-brand">
        <BrandMark />
        <span class="site-brand-copy">
            <span class="site-brand-name">{{ name }}</span>
            <span class="site-brand-subtitle">{{ subtitle }}</span>
        </span>
    </span>
</template>

<script setup>
import BrandMark from '@/components/BrandMark.vue'

defineProps({
    name: {
        type: String,
        default: '终端旁的碎语'
    },
    subtitle: {
        type: String,
        default: 'TERMINAL NOTES'
    }
})
</script>

<style scoped>
.site-brand {
    min-width: 0;
    display: flex;
    align-items: center;
    gap: 10px;
}

.site-brand-copy {
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 2px;
}

.site-brand-name {
    overflow: hidden;
    color: inherit;
    font-size: 15px;
    font-weight: 700;
    line-height: 1.2;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.site-brand-subtitle {
    color: #7f8984;
    font-family: "SF Mono", "Fira Code", Consolas, monospace;
    font-size: 7px;
    font-weight: 600;
    line-height: 1.2;
}

</style>
