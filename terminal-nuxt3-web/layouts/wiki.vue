<template>
  <div class="min-h-screen bg-[#fafafa] dark:bg-[#0a0a0a]">
    <WikiHeader></WikiHeader>
    <slot />
    <WikiFooter></WikiFooter>
  </div>
</template>

<script setup lang="ts">
import WikiHeader from '~/components/WikiHeader.vue'
import WikiFooter from '~/components/WikiFooter.vue'
</script>
