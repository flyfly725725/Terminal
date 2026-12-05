<template>
    <AnimatedSidebarProvider v-model:open="sidebarOpen" v-model:open-mobile="mobileMenuOpen"
                             class="creator-shell" :labels="sidebarLabels">
        <CreatorHeader />
        <div class="creator-workspace">
            <CreatorSidebar />
            <main class="creator-main" :class="{ 'creator-list-main': listPagePaths.includes(route.path) }">
                <router-view v-slot="{ Component, route: page }">
                    <KeepAlive include="CreatorDashboard">
                        <component :is="Component" v-if="Component" :key="page.path" class="creator-page-enter" />
                    </KeepAlive>
                </router-view>
            </main>
        </div>
        <CreatorConfirm ref="confirmDialog" />
    </AnimatedSidebarProvider>
</template>

<script setup>
import { provide, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { AnimatedSidebarProvider } from 'beui-vue'
import CreatorHeader from './components/CreatorHeader.vue'
import CreatorSidebar from './components/CreatorSidebar.vue'
import CreatorConfirm from './components/CreatorConfirm.vue'
import './creator.css'

const route = useRoute()
const sidebarOpen = ref(true)
const mobileMenuOpen = ref(false)
const confirmDialog = ref(null)
const sidebarLabels = { label: '创作者导航', toggle: '切换导航栏', close: '关闭导航' }
const listPagePaths = [
    '/creator/article/list', '/creator/memory/list', '/creator/feedback/list', '/creator/interaction/list'
]

watch(() => route.path, () => { mobileMenuOpen.value = false })

provide('confirmCreatorAction', (message, title) => confirmDialog.value.open(message, title))
</script>
