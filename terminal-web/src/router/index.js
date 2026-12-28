import { createRouter, createWebHistory } from 'vue-router'

// 统一在这里声明所有路由
const routes = [
    {
        path: '/',
        component: () => import('@/layouts/frontend/message-layout.vue'),
        children: [
            {
                path: '',
                component: () => import('@/pages/frontend/index.vue'),
                meta: { title: '首页', monitorPageType: 'HOME' }
            },
            {
                path: 'user/message',
                component: () => import('@/pages/frontend/user-message.vue'),
                meta: { title: '消息中心', monitorPageType: 'USER_MESSAGE' }
            },
            {
                path: 'archive/list', // 归档页
                component: () => import('@/pages/frontend/archive-list.vue'),
                meta: { // meta 信息
                    title: '归档',
                    monitorPageType: 'ARCHIVE'
                }
            },
            {
                path: 'category/list', // 分类页
                component: () => import('@/pages/frontend/category-list.vue'),
                meta: { // meta 信息
                    title: '分类',
                    monitorPageType: 'CATEGORY'
                }
            },
            {
                path: 'category/article/list', // 分类文章页
                component: () => import('@/pages/frontend/category-article-list.vue'),
                meta: { // meta 信息
                    title: '分类文章',
                    monitorPageType: 'CATEGORY',
                    monitorContentQuery: 'id'
                }
            },
            {
                path: 'tag/list', // 标签列表页
                component: () => import('@/pages/frontend/tag-list.vue'),
                meta: { // meta 信息
                    title: '标签列表',
                    monitorPageType: 'TAG'
                }
            },
            {
                path: 'tag/article/list', // 标签列表页
                component: () => import('@/pages/frontend/tag-article-list.vue'),
                meta: { // meta 信息
                    title: '标签文章',
                    monitorPageType: 'TAG',
                    monitorContentQuery: 'id'
                }
            },
            {
                path: 'friend/list', // 友链页
                component: () => import('@/pages/frontend/friend-list.vue'),
                meta: { // meta 信息
                    title: '友链',
                    monitorPageType: 'FRIEND_LINK'
                }
            },
            {
                path: 'memory/list', // 碎记页
                component: () => import('@/pages/frontend/memory-list.vue'),
                meta: {
                    title: '碎记',
                    monitorPageType: 'MEMORY_LIST'
                }
            },
            {
                path: 'changelog',
                component: () => import('@/pages/frontend/changelog-list.vue'),
                meta: { title: '更新日志', monitorPageType: 'CHANGELOG' }
            },
            {
                path: 'article/:articleId', // 文章详情页
                component: () => import('@/pages/frontend/article-detail.vue'),
                meta: { // meta 信息
                    title: '详情',
                    hidePageLoading: true,
                    monitorPageType: 'ARTICLE',
                    monitorContentParam: 'articleId'
                }
            },
            {
                path: 'wiki/list', // 知识库
                component: () => import('@/pages/frontend/wiki-list.vue'),
                meta: {
                    title: '知识库',
                    monitorPageType: 'WIKI_LIST'
                }
            },
            {
                path: 'wiki/:wikiId', // 知识库详情页
                component: () => import('@/pages/frontend/wiki-detail.vue'),
                meta: {
                    title: '知识库详情',
                    monitorPageType: 'WIKI',
                    monitorContentParam: 'wikiId'
                }
            },
            {
                path: ':pathMatch(.*)*',
                name: 'NotFound',
                component: () => import('@/pages/frontend/404.vue'),
                meta: {
                    title: '404 页',
                    monitorPageType: 'NOT_FOUND'
                }
            }
        ]
    },
    {
        path: '/login', // 登录页
        component: () => import('@/pages/admin/login.vue'),
        meta: {
            title: '登录',
            monitorPageType: 'LOGIN'
        }
    },
    {
        path: "/admin", // 后台首页
        redirect: '/admin/index',
        component: () => import('@/layouts/admin/admin.vue'),
        meta: {
            monitorPageType: 'ADMIN'
        },
        // 使用到 admin.vue 布局的，都需要放置在其子路由下面
        children: [
            {
                path: "/admin/index",
                name: 'AdminIndex',
                component: () => import('@/pages/admin/index.vue'),
                meta: {
                    title: '仪表盘',
                    keepAlive: true,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/article/list",
                name: 'AdminArticleList',
                component: () => import('@/pages/admin/article-list.vue'),
                meta: {
                    title: '文章管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/category/list",
                name: 'AdminCategoryList',
                component: () => import('@/pages/admin/category-list.vue'),
                meta: {
                    title: '分类管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/tag/list",
                name: 'AdminTagList',
                component: () => import('@/pages/admin/tag-list.vue'),
                meta: {
                    title: '标签管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/blog/setting",
                name: 'AdminBlogSetting',
                component: () => import('@/pages/admin/blog-setting.vue'),
                meta: {
                    title: '博客设置',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/wiki/list",
                name: 'AdminWikiList',
                component: () => import('@/pages/admin/wiki-list.vue'),
                meta: {
                    title: '知识库管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/friend-link/list",
                name: 'AdminFriendLinkList',
                component: () => import('@/pages/admin/friend-link-list.vue'),
                meta: {
                    title: '友链管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/memory/list",
                name: 'AdminMemoryList',
                component: () => import('@/pages/admin/memory-list.vue'),
                meta: {
                    title: '碎记管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: '/admin/changelog/list',
                name: 'AdminChangelogList',
                component: () => import('@/pages/admin/changelog-list.vue'),
                meta: { title: '更新日志', keepAlive: false, transition: 'admin-fade' }
            },
            {
                path: "/admin/user/list",
                name: 'AdminUserList',
                component: () => import('@/pages/admin/user-list.vue'),
                meta: {
                    title: '用户管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: '/admin/session/list',
                name: 'AdminSessionList',
                component: () => import('@/pages/admin/session-list.vue'),
                meta: { title: '在线会话', keepAlive: false, transition: 'admin-fade' }
            },
            {
                path: "/admin/role/list",
                name: 'AdminRoleList',
                component: () => import('@/pages/admin/role-list.vue'),
                meta: {
                    title: '角色管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/interaction/list",
                name: 'AdminInteractionList',
                component: () => import('@/pages/admin/interaction-list.vue'),
                meta: {
                    title: '互动管理',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/index",
                redirect: '/admin/monitor/traffic'
            },
            {
                path: "/admin/monitor/traffic",
                name: 'AdminMonitorTraffic',
                component: () => import('@/pages/admin/monitor/index.vue'),
                meta: {
                    title: '流量分析',
                    monitorSection: 'traffic',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/feedback/list",
                name: 'AdminFeedbackList',
                component: () => import('@/pages/admin/feedback-list.vue'),
                meta: {
                    title: '反馈中心',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/performance",
                name: 'AdminMonitorPerformance',
                component: () => import('@/pages/admin/monitor/index.vue'),
                meta: {
                    title: '性能指标',
                    monitorSection: 'performance',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/errors",
                name: 'AdminMonitorErrors',
                component: () => import('@/pages/admin/monitor/index.vue'),
                meta: {
                    title: '错误日志',
                    monitorSection: 'errors',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/visits",
                name: 'AdminMonitorVisits',
                component: () => import('@/pages/admin/monitor/index.vue'),
                meta: {
                    title: '访问明细',
                    monitorSection: 'visits',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/blacklist",
                name: 'AdminMonitorBlacklist',
                component: () => import('@/pages/admin/monitor/blacklist.vue'),
                meta: {
                    title: 'IP 黑名单',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
            {
                path: "/admin/monitor/uptime",
                name: 'AdminMonitorUptime',
                component: () => import('@/pages/admin/monitor/index.vue'),
                meta: {
                    title: '可用性',
                    monitorSection: 'uptime',
                    keepAlive: false,
                    transition: 'admin-fade'
                }
            },
        ]

    },
    {
        path: "/creator", // 创作者后台
        component: () => import('@/layouts/creator/creator.vue'),
        meta: {
            monitorPageType: 'CREATOR'
        },
        // 使用到 creator.vue 布局的，都需要放置在其子路由下面
        children: [
            {
                path: "/creator/index",
                component: () => import('@/pages/creator/index.vue'),
                meta: {
                    title: '数据看板'
                }
            },
            {
                path: "/creator/profile",
                component: () => import('@/pages/creator/profile.vue'),
                meta: {
                    title: '个人信息'
                }
            },
            {
                path: "/creator/article/list",
                component: () => import('@/pages/creator/article-list.vue'),
                meta: {
                    title: '文章管理'
                }
            },
            {
                path: "/creator/wiki/list",
                component: () => import('@/pages/creator/wiki-list.vue'),
                meta: {
                    title: '知识库管理'
                }
            },
            {
                path: "/creator/memory/list",
                component: () => import('@/pages/creator/memory-list.vue'),
                meta: {
                    title: '碎记管理'
                }
            },
            {
                path: "/creator/interaction/list",
                component: () => import('@/pages/creator/interaction-list.vue'),
                meta: {
                    title: '互动中心'
                }
            },
            {
                path: "/creator/feedback/list",
                component: () => import('@/pages/creator/feedback-list.vue'),
                meta: {
                    title: '反馈中心'
                }
            },
        ]
    }
]

// 创建路由
const router = createRouter({
    // 指定路由的历史管理方式，使用 HTML5 History 模式
    history: createWebHistory(import.meta.env.BASE_URL),
    // routes: routes 的缩写
    routes,
    // 每次切换路由后，页面滚动到顶部
    scrollBehavior() {
        return { top: 0 }
    }
})

const routePreloadCache = new Map()

/**
 * 提前加载菜单对应的异步路由组件，避免首次点击时才开始下载页面资源。
 */
export function preloadRoute(path) {
    if (!path || routePreloadCache.has(path)) {
        return routePreloadCache.get(path) || Promise.resolve()
    }

    const matchedRoute = router.resolve(path).matched.at(-1)
    const componentLoader = matchedRoute?.components?.default
    if (typeof componentLoader !== 'function') {
        return Promise.resolve()
    }

    const preloadPromise = Promise.resolve()
        .then(() => componentLoader())
        .catch(() => {
            routePreloadCache.delete(path)
        })
    routePreloadCache.set(path, preloadPromise)
    return preloadPromise
}

/**
 * 浏览器空闲时顺序预加载后台菜单，避免并发下载占满网络。
 */
export function preloadRoutes(paths) {
    if (typeof window === 'undefined' || navigator.connection?.saveData) {
        return
    }

    const pendingPaths = [...new Set(paths)].filter(path => path !== router.currentRoute.value.path)
    const schedule = window.requestIdleCallback
        ? callback => window.requestIdleCallback(callback, {timeout: 1500})
        : callback => window.setTimeout(callback, 200)

    const preloadNext = () => {
        const path = pendingPaths.shift()
        if (!path) return
        preloadRoute(path).finally(() => schedule(preloadNext))
    }

    schedule(preloadNext)
}

// 暴露出去
export default router

