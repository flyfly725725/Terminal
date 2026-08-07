import { ref } from 'vue'
import { useMenuStore } from '@/stores/menu'
import { useRoute, useRouter, onBeforeRouteUpdate } from 'vue-router'
import { setTabList, getTabList } from '@/composables/cookie'

const HOME_PATH = '/admin/index'

export function useTabList() {
    const menuStore = useMenuStore()
    const route = useRoute()
    const router = useRouter()
    const activeTab = ref(route.path)
    const tabList = ref([])

    function isValidAdminPath(path) {
        return path.startsWith('/admin/') && router.getRoutes().some(item => item.path === path)
    }

    function normalizeTabs(tabs = []) {
        const validTabs = tabs.filter(tab =>
            tab && typeof tab.path === 'string' && isValidAdminPath(tab.path)
        )
        const homeTab = {
            title: '仪表盘',
            path: HOME_PATH
        }
        const result = [homeTab]

        validTabs.forEach(tab => {
            if (result.every(item => item.path !== tab.path)) {
                result.push({
                    title: tab.title || '未命名页面',
                    path: tab.path
                })
            }
        })

        return result
    }

    function saveTabs() {
        setTabList(tabList.value)
    }

    function addTab(tab) {
        if (!tab || !isValidAdminPath(tab.path)) return

        if (tabList.value.every(item => item.path !== tab.path)) {
            tabList.value.push({
                title: tab.title || '未命名页面',
                path: tab.path
            })
            saveTabs()
        }
    }

    function initTabList() {
        tabList.value = normalizeTabs(getTabList())
        addTab({
            title: route.meta.title,
            path: route.path
        })
        saveTabs()
    }

    initTabList()

    onBeforeRouteUpdate((to) => {
        activeTab.value = to.path
        addTab({
            title: to.meta.title,
            path: to.path
        })
    })

    function tabChange(path) {
        if (path !== route.path) {
            router.push(path)
        }
    }

    async function removeTab(path) {
        if (path === HOME_PATH) return

        const currentPath = route.path
        const index = tabList.value.findIndex(tab => tab.path === path)
        if (index === -1) return

        const nextTabs = tabList.value.filter(tab => tab.path !== path)
        tabList.value = normalizeTabs(nextTabs)
        saveTabs()

        if (currentPath === path) {
            const nextTab = nextTabs[index] || nextTabs[index - 1] || tabList.value[0]
            activeTab.value = nextTab.path
            await router.push(nextTab.path)
        }
    }

    async function handleCloseTab(command) {
        if (command === 'closeOthers') {
            tabList.value = normalizeTabs([
                tabList.value.find(tab => tab.path === route.path)
            ])
            activeTab.value = route.path
            saveTabs()
            return
        }

        if (command === 'closeAll') {
            tabList.value = normalizeTabs([])
            activeTab.value = HOME_PATH
            saveTabs()
            if (route.path !== HOME_PATH) {
                await router.push(HOME_PATH)
            }
        }
    }

    return {
        menuStore,
        activeTab,
        tabList,
        tabChange,
        removeTab,
        handleCloseTab
    }
}
