import router from '@/router/index'
import {getToken, removeToken} from '@/composables/cookie'
import {showMessage} from '@/composables/util'
import {showPageLoading, hidePageLoading} from '@/composables/util'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useCreatorStore } from '@/stores/creator'
import { getUserInfo } from '@/api/admin/user'
import { getUserInfo as getCreatorUserInfo } from '@/api/creator/auth'

// 全局路由前置守卫
router.beforeEach((to, from, next) => {
    //console.log('==> 全局路由前置守卫')

    // 展示页面加载 Loading
    showPageLoading()

    let token = getToken()

    if (!token && to.path.startsWith('/admin')) {
        // 若用户想访问后台（以 /admin 为前缀的路由）
        // 未登录，则强制跳转登录页
        showMessage('请先登录', 'warning')
        next({path: '/login'})
    } else if (!token && to.path.startsWith('/creator')) {
        // 若用户想访问创作者后台（以 /creator 为前缀的路由）
        // 未登录，则强制跳转首页
        showMessage('请先登录', 'warning')
        next({path: '/'})
    } else if (token && to.path == '/login') {
        // 若用户已经登录，且重复访问登录页
        showMessage('请勿重复登录', 'warning')
        // 跳转后台首页
        next({path: '/admin/index'})
    } else if (token && (to.path.startsWith('/admin') || to.path.startsWith('/creator'))) {
        // 访问需要认证的路由，验证 token 是否有效
        // 根据路由类型选择不同的接口
        const fetchUserInfo = to.path.startsWith('/creator') ? getCreatorUserInfo : getUserInfo

        fetchUserInfo().then(res => {
            if (res.success) {
                // token 有效，更新用户信息
                const creatorStore = useCreatorStore()
                creatorStore.creatorInfo = res.data
                creatorStore.isLogined = true
                next()
            } else {
                // token 无效，清除登录状态和 token
                const creatorStore = useCreatorStore()
                creatorStore.creatorInfo = {}
                creatorStore.isLogined = false
                removeToken()
                showMessage('登录已过期，请重新登录', 'warning')
                // 创作者后台跳转到首页，管理员后台跳转到登录页
                if (to.path.startsWith('/creator')) {
                    next({path: '/'})
                } else {
                    next({path: '/login'})
                }
            }
        }).catch(() => {
            // 请求失败，清除登录状态和 token
            const creatorStore = useCreatorStore()
            creatorStore.creatorInfo = {}
            creatorStore.isLogined = false
            removeToken()
            showMessage('登录已过期，请重新登录', 'warning')
            // 创作者后台跳转到首页，管理员后台跳转到登录页
            if (to.path.startsWith('/creator')) {
                next({path: '/'})
            } else {
                next({path: '/login'})
            }
        })
    } else if (!to.path.startsWith('/admin') && !to.path.startsWith('/creator')) {
        // 如果访问的非 /admin 和 /creator 前缀路由
        // 引入博客设置 store
        let blogSettingsStore = useBlogSettingsStore()
        // 获取博客设置信息并保存到全局状态中
        blogSettingsStore.getBlogSettings().finally(() => {
            next()
        })
    } else {
        next()
    }
})

// 全局路由后置守卫
router.afterEach((to, from) => {
    // 动态设置页面 Titile
    let title = (to.meta.title ? to.meta.title : '') + ' - 终端旁的碎语'
    document.title = title

    // 隐藏页面加载 Loading
    hidePageLoading()
})
