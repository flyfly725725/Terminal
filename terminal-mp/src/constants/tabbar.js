export const TAB_ITEMS = [
    { path: '/pages/category/list', label: '分类', key: 'category' },
    { path: '/pages/tag/list', label: '标签', key: 'tag' },
    { path: '/pages/index/index', label: '首页', key: 'home' },
    { path: '/pages/about/index', label: '关于', key: 'about' },
    { path: '/pages/profile/index', label: '我的', key: 'profile' }
]

export const TAB_PATHS = new Set(TAB_ITEMS.map(item => item.path))

export const DEFAULT_TAB = '/pages/index/index'
