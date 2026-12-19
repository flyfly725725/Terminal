import router from '@/router/index'
import {getToken} from '@/composables/cookie'
import { showAdaptiveMessage } from '@/composables/frontendToast'
import { showPageLoading, hidePageLoading } from '@/composables/util'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useUserStore } from '@/stores/user'
import { getUserInfo as getCreatorInfo } from '@/api/creator/auth'
import { useCreatorStore } from '@/stores/creator'
import { useFrontendUserStore } from '@/stores/frontend-user'

// 全局路由前置守卫
router.beforeEach((to, from, next) => {
    // 文章详情使用页面内的加载状态。
    if (to.meta.hidePageLoading) {
        hidePageLoading()
    } else {
        showPageLoading()
    }

    const token = getToken()
    const userStore = useUserStore()

    // 未登录访问受保护页面时回到公开首页
    if (!token && (to.path.startsWith('/admin') || to.path.startsWith('/creator')
        || to.path === '/user/message')) {
        showAdaptiveMessage('请先登录', 'warning', from.path || '/')
        next({path: '/'})
        return
    }

    // 已登录访问登录页 → 跳转后台首页
    if (token && to.path === '/login') {
        showAdaptiveMessage('请勿重复登录', 'warning', from.path || '/admin/index')
        next({path: '/admin/index'})
        return
    }

    // 访问后台路由且已登录
    if (token && to.path.startsWith('/admin')) {
        // 当前 Token 已在本次运行中验证过时直接放行，不重复请求用户资料。
        if (userStore.isSessionVerified()) {
            next()
            return
        }

        // 首次访问或刷新页面，需要验证 token
        userStore.setUserInfo().then(res => {
            if (token !== getToken()) {
                next(false)
                return
            }
            if (res.success) {
                next()
            } else {
                // token 无效
                userStore.clearSession()
                showAdaptiveMessage('登录已过期，请重新登录', 'warning', to.path)
                next({path: '/'})
            }
        }).catch(() => {
            if (token !== getToken()) {
                next(false)
                return
            }
            userStore.clearSession()
            showAdaptiveMessage('登录已过期，请重新登录', 'warning', to.path)
            next({path: '/'})
        })
        return
    }

    if (token && to.path.startsWith('/creator')) {
        const creatorStore = useCreatorStore()
        const frontendUserStore = useFrontendUserStore()
        const allowedReaderPaths = ['/creator/index', '/creator/profile', '/creator/interaction/list', '/creator/feedback/list']
        const userInfoPromise = frontendUserStore.userInfo?.uuid
            ? Promise.resolve(frontendUserStore.userInfo)
            : frontendUserStore.fetchUserInfo({ skipAuthRedirect: true })

        userInfoPromise.then(userInfo => {
            const roles = userInfo?.roles || []
            const isCreator = roles.includes('CREATOR')
            const isReader = roles.includes('READER')

            if (!isCreator && !isReader) {
                creatorStore.creatorInfo = {}
                creatorStore.isLogined = false
                next({path: '/'})
                return
            }

            if (!isCreator && !allowedReaderPaths.includes(to.path)) {
                next({path: '/creator/index'})
                return
            }

            if (to.path === '/creator') {
                next({path: '/creator/index'})
                return
            }

            if (creatorStore.isLogined && creatorStore.creatorInfo?.nickName) {
                next()
                return
            }

            getCreatorInfo().then(res => {
                if (res.success) {
                    creatorStore.creatorInfo = res.data
                    creatorStore.isLogined = true
                    next()
                } else {
                    creatorStore.clearSession()
                    next({path: '/'})
                }
            }).catch(() => {
                creatorStore.clearSession()
                next({path: '/'})
            })
        }).catch(() => {
            creatorStore.clearSession()
            next({path: '/'})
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

    try {
        sessionStorage.removeItem('route-chunk-reload')
    } catch {
        // 浏览器禁用会话存储时仍可完成页面导航。
    }
})

// 部署后旧页面可能仍引用已失效的哈希资源，只自动刷新一次以获取最新入口文件
router.onError((error) => {
    hidePageLoading()

    const isChunkLoadError = /dynamically imported module|module script failed|Loading chunk/i.test(error?.message || '')
    if (isChunkLoadError && !sessionStorage.getItem('route-chunk-reload')) {
        sessionStorage.setItem('route-chunk-reload', '1')
        window.location.reload()
        return
    }

    showAdaptiveMessage('页面资源加载失败，请刷新后重试', 'error', router.currentRoute.value.path)
})
