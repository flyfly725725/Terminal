<template>
  <div class="min-h-screen bg-gray-100 dark:bg-gray-900">
    <WikiHeader></WikiHeader>
    <slot />
    <WikiFooter></WikiFooter>
  </div>
</template>

<script setup lang="ts">
import WikiHeader from '~/components/WikiHeader.vue'
import WikiFooter from '~/components/WikiFooter.vue'
</script>
