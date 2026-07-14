import { createRouter, createWebHistory } from 'vue-router'

// 统一在这里声明所有路由
const routes = [
    {
        path: '/', // 路由地址，首页
        component: () => import('@/pages/frontend/index.vue'), // 对应组件
        meta: { // meta 信息
            title: 'blog首页' // 页面标题
        }
    },
    {
        path: '/login', // 登录页
        component: () => import('@/pages/admin/login.vue'),
        meta: {
            title: 'blog登录页'
        }
    },
    {
        path: '/archive/list', // 归档页
        component: () => import('@/pages/frontend/archive-list.vue'),
        meta: { // meta 信息
            title: 'blog归档页'
        }
    },
    {
        path: '/category/list', // 分类页
        component: () => import('@/pages/frontend/category-list.vue'),
        meta: { // meta 信息
            title: 'blog分类页'
        }
    },
    {
        path: '/category/article/list', // 分类文章页
        component: () => import('@/pages/frontend/category-article-list.vue'),
        meta: { // meta 信息
            title: 'blog分类文章页'
        }
    },
    {
        path: '/tag/list', // 标签列表页
        component: () => import('@/pages/frontend/tag-list.vue'),
        meta: { // meta 信息
            title: 'blog标签列表页'
        }
    },
    {
        path: '/tag/article/list', // 标签列表页
        component: () => import('@/pages/frontend/tag-article-list.vue'),
        meta: { // meta 信息
            title: 'blog 标签文章页'
        }
    },
    {
        path: '/friend/list', // 友链页
        component: () => import('@/pages/frontend/friend-list.vue'),
        meta: { // meta 信息
            title: '友链'
        }
    },
    {
        path: '/memory/list', // 碎记页
        component: () => import('@/pages/frontend/memory-list.vue'),
        meta: {
            title: '碎记'
        }
    },
    {
        path: '/article/:articleId', // 文章详情页
        component: () => import('@/pages/frontend/article-detail.vue'),
        meta: { // meta 信息
            title: 'blog 详情页'
        }
    },
     {
        path: '/wiki/list', // 知识库
         component: () => import('@/pages/frontend/wiki-list.vue'),
        meta: {
            title: '知识库'
        }
    },
    {
        path: '/wiki/:wikiId', // 知识库详情页
        component: () => import('@/pages/frontend/wiki-detail.vue'),
        meta: {
            title: '知识库详情'
        }
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: () => import('@/pages/frontend/404.vue'),
        meta: {
            title: '404 页'
        }
    },
    {
        path: "/admin", // 后台首页
        component: () => import('@/layouts/admin/admin.vue'),
        // 使用到 admin.vue 布局的，都需要放置在其子路由下面
        children: [
            {
                path: "/admin/index",
                component: () => import('@/pages/admin/index.vue'),
                meta: {
                    title: '仪表盘'
                }
            },
            {
                path: "/admin/article/list",
                component: () => import('@/pages/admin/article-list.vue'),
                meta: {
                    title: '文章管理'
                }
            },
            {
                path: "/admin/category/list",
                component: () => import('@/pages/admin/category-list.vue'),
                meta: {
                    title: '分类管理'
                }
            },
            {
                path: "/admin/tag/list",
                component: () => import('@/pages/admin/tag-list.vue'),
                meta: {
                    title: '标签管理'
                }
            },
            {
                path: "/admin/blog/setting",
                component: () => import('@/pages/admin/blog-setting.vue'),
                meta: {
                    title: '博客设置'
                }
            },
            {
                path: "/admin/wiki/list",
                component: () => import('@/pages/admin/wiki-list.vue'),
                meta: {
                    title: '知识库管理'
                }
            },
            {
                path: "/admin/friend-link/list",
                component: () => import('@/pages/admin/friend-link-list.vue'),
                meta: {
                    title: '友链管理'
                }
            },
            {
                path: "/admin/memory/list",
                component: () => import('@/pages/admin/memory-list.vue'),
                meta: {
                    title: '碎记管理'
                }
            },
            {
                path: "/admin/user/list",
                component: () => import('@/pages/admin/user-list.vue'),
                meta: {
                    title: '用户管理'
                }
            },
            {
                path: "/admin/role/list",
                component: () => import('@/pages/admin/role-list.vue'),
                meta: {
                    title: '角色管理'
                }
            },
        ]

    },
    {
        path: "/creator", // 创作者后台
        component: () => import('@/layouts/creator/creator.vue'),
        // 使用到 creator.vue 布局的，都需要放置在其子路由下面
        children: [
            {
                path: "/creator/index",
                component: () => import('@/pages/creator/index.vue'),
                meta: {
                    title: '创作者中心'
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
        ]
    }
]

// 创建路由
const router = createRouter({
    // 指定路由的历史管理方式，使用 HTML5 History 模式
    history: createWebHistory('/blog/'),
    // routes: routes 的缩写
    routes,
    // 每次切换路由后，页面滚动到顶部
    scrollBehavior() {
        return { top: 0 }
    }
})

// 暴露出去
export default router

