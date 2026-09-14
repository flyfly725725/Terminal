<template><InteractionManagement scope="admin" /></template>

<script setup lang="ts">
import InteractionManagement from '~/components/InteractionManagement.vue'

definePageMeta({ layout: 'admin', middleware: 'auth' })
useSeoMeta({ title: '互动管理', robots: 'noindex, nofollow' })
</script>
