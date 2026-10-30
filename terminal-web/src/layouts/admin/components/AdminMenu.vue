<template>
    <div class="admin-nav-shell" :class="{ 'is-collapsed': isCollapse }">
        <router-link to="/admin/index" class="admin-brand" aria-label="Terminal 管理后台">Terminal</router-link>
        <nav class="admin-menu" aria-label="管理后台导航" @pointerover="schedulePreload"
             @pointerout="leavePreload" @focusin="schedulePreload" @focusout="leavePreload">
            <router-link to="/admin/index" class="admin-nav-link" :class="{ 'is-active': route.path === '/admin/index' }"
                         data-menu-path="/admin/index" :title="isCollapse ? '仪表盘' : undefined" @click="handleNavigation">
                <Monitor class="admin-nav-icon" /><span class="admin-nav-label">仪表盘</span>
            </router-link>
            <section v-for="group in menuGroups" :key="group.id" class="admin-nav-group">
                <el-popover v-if="isCollapse" v-model:visible="visiblePopovers[group.id]" placement="right-start"
                            :trigger="['hover', 'focus']" :show-after="120" :hide-after="100" :width="196" :show-arrow="false"
                            popper-class="admin-nav-popper">
                    <template #reference>
                        <button type="button" class="admin-group-toggle" :class="{ 'is-current': activeGroup === group.id }"
                                :aria-label="group.label" :aria-expanded="Boolean(visiblePopovers[group.id])"
                                :aria-controls="'admin-flyout-' + group.id">
                            <component :is="group.icon" class="admin-nav-icon" />
                        </button>
                    </template>
                    <nav :id="'admin-flyout-' + group.id" :aria-label="group.label" @pointerover="schedulePreload"
                         @pointerout="leavePreload" @focusin="schedulePreload" @focusout="leavePreload">
                        <div class="admin-flyout-title">{{ group.label }}</div>
                        <router-link v-for="item in group.items" :key="item.path" :to="item.path"
                                     class="admin-nav-link admin-child-link" :class="{ 'is-active': route.path === item.path }"
                                     :data-menu-path="item.path" @click="handleNavigation">
                            <component :is="item.icon" class="admin-nav-icon" /><span>{{ item.label }}</span>
                        </router-link>
                    </nav>
                </el-popover>
                <template v-else>
                    <button type="button" class="admin-group-toggle" :class="{ 'is-current': activeGroup === group.id }"
                            :aria-expanded="openGroups[group.id]" :aria-controls="'admin-group-' + group.id"
                            @click="toggleGroup(group.id)">
                        <component :is="group.icon" class="admin-nav-icon" />
                        <span class="admin-nav-label">{{ group.label }}</span>
                        <ArrowDown class="admin-group-arrow" :class="{ 'is-open': openGroups[group.id] }" />
                    </button>
                    <div v-show="openGroups[group.id]" :id="'admin-group-' + group.id" class="admin-group-items">
                        <router-link v-for="item in group.items" :key="item.path" :to="item.path"
                                     class="admin-nav-link admin-child-link" :class="{ 'is-active': route.path === item.path }"
                                     :data-menu-path="item.path" @click="handleNavigation">
                            <component :is="item.icon" class="admin-nav-icon" /><span>{{ item.label }}</span>
                        </router-link>
                    </div>
                </template>
            </section>
        </nav>
        <el-dropdown class="admin-sidebar-dropdown" trigger="click" placement="top"
                     :show-arrow="false" popper-class="admin-account-popper"
                     :popper-options="{ modifiers: [{ name: 'offset', options: { offset: [0, -4] } }] }"
                     @command="emit('account-command', $event)">
            <button type="button" class="admin-sidebar-account" :class="{ 'is-collapsed': isCollapse }"
                    :aria-label="accountName + '，账户菜单'">
                <el-avatar :size="34" :src="userStore.userInfo.avatar" class="admin-account-avatar">
                    {{ accountName.slice(0, 1).toUpperCase() }}
                </el-avatar>
                <span v-if="!isCollapse" class="admin-account-name">{{ accountName }}</span>
                <el-icon v-if="!isCollapse" class="admin-account-arrow"><ArrowUp /></el-icon>
            </button>
            <template #dropdown>
                <el-dropdown-menu>
                    <el-dropdown-item command="updatePassword" :icon="Lock">修改密码</el-dropdown-item>
                    <el-dropdown-item command="logout" :icon="SwitchButton" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
            </template>
        </el-dropdown>
    </div>
</template>

<script setup>
import { computed, onBeforeUnmount, reactive, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowDown, ArrowUp, ChatDotRound, Collection, DataLine, Document, DocumentCopy,
    FolderOpened, Link, Lock, Monitor, Notebook, PriceTag, Setting, Stopwatch, SwitchButton,
    Tickets, TrendCharts, User, UserFilled, Warning } from '@element-plus/icons-vue'
import { Globe } from 'lucide-vue-next'
import { useMenuStore } from '@/stores/menu'
import { useUserStore } from '@/stores/user'
import { preloadRoute } from '@/router'

const props = defineProps({ isMobile: Boolean })
const emit = defineEmits(['navigate', 'account-command'])
const menuStore = useMenuStore()
const userStore = useUserStore()
const route = useRoute()
const menuGroups = [
    { id: 'blog', label: '博客管理', icon: Notebook, items: [
        { label: '文章管理', icon: Document, path: '/admin/article/list' },
        { label: '分类管理', icon: FolderOpened, path: '/admin/category/list' },
        { label: '标签管理', icon: PriceTag, path: '/admin/tag/list' },
        { label: '知识库管理', icon: Collection, path: '/admin/wiki/list' }
    ] },
    { id: 'site', label: '站点管理', icon: Globe, items: [
        { label: '碎记管理', icon: DocumentCopy, path: '/admin/memory/list' },
        { label: '友链管理', icon: Link, path: '/admin/friend-link/list' },
        { label: '互动管理', icon: ChatDotRound, path: '/admin/interaction/list' },
        { label: '反馈中心', icon: ChatDotRound, path: '/admin/feedback/list' },
        { label: '博客设置', icon: Setting, path: '/admin/blog/setting' }
    ] },
    { id: 'system', label: '系统管理', icon: Setting, items: [
        { label: '用户管理', icon: User, path: '/admin/user/list' },
        { label: '角色管理', icon: UserFilled, path: '/admin/role/list' }
    ] },
    { id: 'monitor', label: '系统监控', icon: Monitor, items: [
        { label: '流量分析', icon: TrendCharts, path: '/admin/monitor/traffic' },
        { label: '性能指标', icon: Stopwatch, path: '/admin/monitor/performance' },
        { label: '错误日志', icon: Warning, path: '/admin/monitor/errors' },
        { label: '访问明细', icon: Tickets, path: '/admin/monitor/visits' },
        { label: '可用性', icon: DataLine, path: '/admin/monitor/uptime' }
    ] }
]
const openGroups = reactive({ blog: false, site: false, system: false, monitor: false })
const visiblePopovers = reactive({})
const isCollapse = computed(() => menuStore.isCollapsed && !props.isMobile)
const accountName = computed(() => userStore.userInfo.nickName || userStore.userInfo.username || '管理员')
const activeGroup = computed(() => menuGroups.find(group => group.items.some(item => item.path === route.path))?.id)
let preloadTimer = null
let preloadPath = ''

watch(() => route.path, () => {
    if (activeGroup.value) openGroups[activeGroup.value] = true
    closePopovers()
    cancelPreload()
}, { immediate: true })
watch(isCollapse, () => {
    closePopovers()
    cancelPreload()
})
onBeforeUnmount(cancelPreload)

/**
 * 直接切换分组可见状态，避免测量高度与逐帧布局动画。
 */
function toggleGroup(id) {
    openGroups[id] = !openGroups[id]
}

/**
 * 用户持续悬停或聚焦时预加载目标页面，同时只保留一个待执行任务。
 */
function schedulePreload(event) {
    const path = event.target.closest('[data-menu-path]')?.dataset.menuPath
    if (path === preloadPath) return
    cancelPreload()
    if (!path || path === route.path || navigator.connection?.saveData) return
    preloadPath = path
    preloadTimer = window.setTimeout(() => {
        preloadTimer = null
        preloadRoute(path)
    }, 320)
}

/**
 * 离开链接时取消预加载，链接内部的指针移动不重新计时。
 */
function leavePreload(event) {
    const target = event.target.closest('[data-menu-path]')
    if (target?.contains(event.relatedTarget)) return
    cancelPreload()
}

/**
 * 清理尚未执行的预加载，防止离开页面后继续加载旧目标。
 */
function cancelPreload() {
    if (preloadTimer !== null) window.clearTimeout(preloadTimer)
    preloadTimer = null
    preloadPath = ''
}

/**
 * 普通导航时收起浮层与移动端菜单，保留修饰键打开链接的行为。
 */
function handleNavigation(event) {
    if (event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return
    cancelPreload()
    closePopovers()
    emit('navigate')
}

/**
 * 路由或折叠状态变化时关闭所有二级浮层。
 */
function closePopovers() {
    menuGroups.forEach(group => { visiblePopovers[group.id] = false })
}
</script>

<style scoped>
.admin-nav-shell { display: flex; flex-direction: column; height: 100%; min-height: 0;
    background: var(--admin-surface); }
.admin-brand { display: flex; align-items: center; flex: none; height: var(--admin-header-height);
    width: 250px; padding: 0 32px; color: var(--admin-accent); font-size: 29px; font-weight: 700;
    font-style: italic; letter-spacing: -1.7px; white-space: nowrap; }
.is-collapsed .admin-brand { width: 64px; justify-content: center; padding: 0; font-size: 17px; letter-spacing: -1px; }
.admin-menu { flex: 1; min-height: 0; width: 250px; padding: 8px 16px 16px;
    overflow-y: auto; overflow-x: hidden; scrollbar-width: thin; overflow-anchor: none; }
.is-collapsed .admin-menu { width: 64px; padding-right: 6px; padding-left: 6px; }
.admin-nav-link, .admin-group-toggle { display: flex; position: relative; align-items: center; gap: 12px;
    width: 100%; min-height: 46px; margin: 3px 0; padding: 0 18px; border: 0; border-radius: 7px;
    background: transparent; color: var(--admin-body); font-size: 15px; text-align: left;
    white-space: nowrap; cursor: pointer; text-decoration: none; }
.admin-nav-icon { width: 18px; height: 18px; flex: none; }
.admin-nav-label { flex: 1; }
.admin-nav-link:hover, .admin-group-toggle:hover { background: var(--admin-soft); color: var(--admin-text); }
.admin-nav-link:focus-visible, .admin-group-toggle:focus-visible { outline: 2px solid var(--admin-accent);
    outline-offset: -2px; }
.admin-nav-link.is-active { background: var(--admin-accent-soft); color: var(--admin-accent); font-weight: 600; }
.admin-nav-link.is-active::after { content: ''; position: absolute; right: 12px; width: 5px; height: 5px;
    border-radius: 50%; background: currentColor; }
.admin-group-toggle.is-current { color: var(--admin-text); font-weight: 600; }
.admin-group-arrow { width: 13px; height: 13px; margin-left: auto; transition: transform 140ms ease; }
.admin-group-arrow.is-open { transform: rotate(180deg); }
.admin-child-link { min-height: 42px; padding-left: 30px; padding-right: 24px; font-size: 14px; }
.is-collapsed .admin-nav-link, .is-collapsed .admin-group-toggle { justify-content: center; padding: 0; }
.is-collapsed .admin-nav-label { display: none; }
.is-collapsed .admin-group-toggle.is-current { background: var(--admin-accent-soft); color: var(--admin-accent); }
.admin-sidebar-dropdown { display: block; flex-shrink: 0; border-top: 1px solid var(--admin-border); }
.admin-sidebar-account { display: flex; align-items: center; gap: 12px; padding: 16px 22px 16px 30px;
    width: 100%; border: 0; background: transparent; color: var(--admin-body); font-size: 13px;
    text-align: left; cursor: pointer; }
.admin-sidebar-account:hover { background: var(--admin-soft); }
.admin-sidebar-account:focus-visible { outline: 2px solid var(--admin-accent); outline-offset: -3px; }
.admin-sidebar-account.is-collapsed { padding: 16px 0; justify-content: center; }
.admin-account-name { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
    font-size: 15px; line-height: 22px; font-weight: 500; }
.admin-account-arrow { flex-shrink: 0; margin-left: auto; }
.admin-account-avatar { display: grid; width: 34px; height: 34px; flex: none; place-items: center;
    color: var(--admin-accent); background: var(--admin-accent-soft); border-radius: 50%; font-weight: 600; }

:global(.admin-account-popper.el-popper) {
    overflow: hidden;
    min-width: 184px;
    border: 1px solid var(--admin-border);
    border-radius: 12px;
    background: var(--admin-surface);
    box-shadow: 0 8px 28px rgb(15 23 42 / 12%);
}
:global(.admin-account-popper .el-dropdown-menu) {
    padding: 6px;
    background: var(--admin-surface);
}
:global(.admin-account-popper .el-dropdown-menu__item) {
    min-height: 38px;
    padding: 0 14px;
    border-radius: 7px;
    color: var(--admin-body);
    font-size: 14px;
}
:global(.admin-account-popper .el-dropdown-menu__item:not(.is-disabled):focus),
:global(.admin-account-popper .el-dropdown-menu__item:not(.is-disabled):hover) {
    background: var(--admin-accent-soft);
    color: var(--admin-accent);
}
:global(.admin-account-popper .el-dropdown-menu__item--divided) {
    margin: 5px 0 0;
    border-color: var(--admin-border);
}

:global(.admin-nav-popper.el-popper) { padding: 8px; border: 1px solid var(--admin-border);
    border-radius: 10px; background: var(--admin-surface); box-shadow: 0 8px 28px rgb(15 23 42 / 12%); }
:global(.admin-nav-popper .admin-flyout-title) { padding: 8px 12px; color: var(--admin-secondary);
    font-size: 12px; font-weight: 600; }
:global(.admin-nav-popper .admin-child-link) { padding-left: 12px; }
@media (max-width: 767px) {
    .admin-menu, .admin-brand { width: 100%; }
}
@media (prefers-reduced-motion: reduce) {
    .admin-group-arrow { transition: none; }
}
</style>
