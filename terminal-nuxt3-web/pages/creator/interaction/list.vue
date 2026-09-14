<template><InteractionManagement scope="creator" /></template>

<script setup lang="ts">
import InteractionManagement from '~/components/InteractionManagement.vue'

definePageMeta({ layout: 'creator', middleware: 'creator-auth' })
useSeoMeta({ title: '互动管理', robots: 'noindex, nofollow' })
</script>
