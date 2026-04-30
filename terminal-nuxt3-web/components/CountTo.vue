<template>
  <span>{{ value || 0 }}</span>
</template>

<script setup lang="ts">
const props = defineProps<{
  value: number
  customClass?: string
}>()
</script>
