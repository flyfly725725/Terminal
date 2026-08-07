import router from '@/router/index'
import {getToken, removeToken} from '@/composables/cookie'
import {showMessage} from '@/composables/util'
import {showPageLoading, hidePageLoading} from '@/composables/util'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { getUserInfo } from '@/api/admin/user'

// 全局路由前置守卫
router.beforeEach((to, from, next) => {
    // 展示页面加载 Loading
    showPageLoading()

    const token = getToken()
    const userStore = useUserStore()

    // 未登录访问后台 → 跳转登录页
    if (!token && (to.path.startsWith('/admin') || to.path.startsWith('/creator'))) {
        showMessage('请先登录', 'warning')
        next({path: '/login'})
        return
    }

    // 已登录访问登录页 → 跳转后台首页
    if (token && to.path === '/login') {
        showMessage('请勿重复登录', 'warning')
        next({path: '/admin/index'})
        return
    }

    // 访问后台路由且已登录
    if (token && to.path.startsWith('/admin')) {
        // 如果用户信息已存在，直接放行（不阻塞）
        if (userStore.userInfo && userStore.userInfo.username) {
            next()
            return
        }

        // 首次访问或刷新页面，需要验证 token
        getUserInfo().then(res => {
            if (res.success) {
                userStore.userInfo = res.data
                next()
            } else {
                // token 无效
                userStore.logout()
                showMessage('登录已过期，请重新登录', 'warning')
                next({path: '/login'})
            }
        }).catch(() => {
            userStore.logout()
            showMessage('登录已过期，请重新登录', 'warning')
            next({path: '/login'})
        })
        return
    }

    // 前台路由 - 直接放行，后台异步获取设置
    if (!to.path.startsWith('/admin') && !to.path.startsWith('/creator')) {
        const blogSettingsStore = useBlogSettingsStore()
        // 异步获取，不阻塞路由
        if (!blogSettingsStore.blogSettings || !blogSettingsStore.blogSettings.name) {
            blogSettingsStore.getBlogSettings()
        }
        next()
        return
    }

    // 其他情况直接放行
    next()
})

// 全局路由后置守卫
router.afterEach((to) => {
    // 动态设置页面 Title
    let title = (to.meta.title ? to.meta.title : '') + ' - 终端旁的碎语'
    document.title = title

    // 隐藏页面加载 Loading
    hidePageLoading()
})

// 路由组件懒加载或守卫异常时，确保加载条不会一直显示
router.onError(() => {
    hidePageLoading()
})
