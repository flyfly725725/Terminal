// 菜单来源：terminal-web/src/layouts/admin/components/AdminMenu.vue。
// 响应结构来源：src/api/admin、管理页面及对应图表组件；所有值均为虚构示例。
const ADMIN_MENUS = [
    { label: '仪表盘', key: 'dashboard', path: '/admin/index', icon: 'grid' },
    { label: '博客管理', key: 'blog', icon: 'book', children: [
        { label: '文章管理', key: 'article', path: '/admin/article/list' },
        { label: '分类管理', key: 'category', path: '/admin/category/list' },
        { label: '标签管理', key: 'tag', path: '/admin/tag/list' },
        { label: '知识库管理', key: 'wiki', path: '/admin/wiki/list' }
    ] },
    { label: '站点管理', key: 'site', icon: 'globe', children: [
        { label: '碎记管理', key: 'memory', path: '/admin/memory/list' },
        { label: '友链管理', key: 'friend', path: '/admin/friend-link/list' },
        { label: '互动管理', key: 'interaction', path: '/admin/interaction/list' },
        { label: '反馈中心', key: 'feedback', path: '/admin/feedback/list' },
        { label: '博客设置', key: 'settings', path: '/admin/blog/setting' }
    ] },
    { label: '系统管理', key: 'system', icon: 'settings', children: [
        { label: '用户管理', key: 'user', path: '/admin/user/list' },
        { label: '角色管理', key: 'role', path: '/admin/role/list' }
    ] },
    { label: '系统监控', key: 'monitor', icon: 'activity', children: [
        { label: '流量分析', key: 'traffic', path: '/admin/monitor/traffic' },
        { label: '性能指标', key: 'performance', path: '/admin/monitor/performance' },
        { label: '错误日志', key: 'errors', path: '/admin/monitor/errors' },
        { label: '访问明细', key: 'visits', path: '/admin/monitor/visits' },
        { label: '可用性', key: 'uptime', path: '/admin/monitor/uptime' }
    ] }
];

/**
 * 将模拟值包装为现有普通接口使用的标准响应。
 */
function success(data) {
    return { success: true, data, message: null };
}

/**
 * 按现有顶层分页字段生成模拟列表响应。
 */
function pageResult(rows, current = 1, size = 10) {
    return { success: true, data: rows.slice((current - 1) * size, current * size), message: null,
        current, size, total: rows.length, pages: Math.ceil(rows.length / size) };
}

const articleTitles = [
    '基于 Redis + Lua 实现接口限流', 'Vue 3 组合式 API 的实践与思考',
    '从零搭建个人博客的搜索能力', 'Spring Boot 项目的异常处理实践',
    '聊聊前端性能监控中的 Web Vitals', 'MyBatis-Plus 分页查询与条件构造',
    'Nuxt 3 服务端渲染的踩坑记录', '用 Markdown 整理自己的知识体系',
    'uni-app 小程序登录态管理', '设计一个更清晰的后台工作台',
    '记录周末的一次短途徒步', '让日常开发中的日志更有价值'
];
const articleRows = articleTitles.map((title, index) => ({
    id: 128 - index, title, cover: '', isTop: index === 0, isPublish: index % 4 !== 2,
    createTime: `2026-10-${String(20 - index).padStart(2, '0')} 14:30:00`
}));
// 列表与详情分开维护，避免向列表行编造分类、阅读量等接口未使用的字段。
const articleDetails = new Map(articleRows.map((row, index) => [row.id, {
    id: row.id, title: row.title, cover: row.cover,
    content: `## ${row.title}\n\n记录项目开发中的思考、实现过程与实践经验。`,
    summary: '整理开发过程中的关键思路与实现经验。',
    categoryId: index % 4 + 1, tagIds: [index % 4 + 1]
}]));
const mockRows = {
    article: articleRows,
    category: ['后端开发', '前端开发', '工程实践', '生活随笔'].map((name, index) => ({
        id: index + 1, name, createTime: '2026-09-08 10:00:00'
    })),
    tag: ['Java', 'Vue', 'Spring Boot', 'Redis', 'MySQL', 'Nuxt', 'uni-app', '设计'].map((name, index) => ({
        id: index + 1, name, createTime: '2026-09-08 10:00:00'
    })),
    wiki: ['Java 开发手册', '前端工程笔记', '个人博客搭建指南'].map((title, index) => ({
        id: index + 1, title, cover: '', isTop: index === 0, isPublish: index !== 2,
        createTime: '2026-10-15 10:20:00'
    })),
    memory: [
        { id: 1, title: '秋日散步', type: 1, content: '天气转凉，适合出门走走。',
            recordTime: '2026-10-20', createTime: '2026-10-20 09:20:00' },
        { id: 2, title: '第一次尝试做番茄炖牛腩', type: 2, content: '小火慢炖，味道刚刚好。',
            recordTime: '2026-10-19', createTime: '2026-10-19 18:20:00' }
    ],
    friend: [
        { id: 1, name: '山海之间', url: 'https://example.com', logo: '', description: '记录技术与生活',
            email: 'hello@example.com', status: 1, reason: '', createTime: '2026-10-18 12:00:00' },
        { id: 2, name: '代码小屋', url: 'https://example.org', logo: '', description: '分享开发中的点滴',
            email: 'hello@example.org', status: 0, reason: '', createTime: '2026-10-20 10:10:00' }
    ],
    feedback: [
        { id: 1, title: '希望增加文章目录定位', submitterNickname: '林间来信', status: 1,
            handlerNickname: null, createTime: '2026-10-20 11:30:00', handleTime: null },
        { id: 2, title: '移动端图片预览体验建议', submitterNickname: '山海之间', status: 2,
            handlerNickname: '管理员', createTime: '2026-10-19 15:20:00', handleTime: '2026-10-20 09:10:00' },
        { id: 3, title: '搜索结果显示问题', submitterNickname: '写代码的猫', status: 3,
            handlerNickname: '管理员', createTime: '2026-10-18 10:00:00', handleTime: '2026-10-19 14:00:00' }
    ],
    user: [
        { uuid: 'demo-admin', username: 'admin', nickname: '管理员', avatar: '', email: 'admin@example.com',
            gender: '保密', source: 'WEB', loginIp: '192.0.2.10', roles: ['ADMIN'], state: 0,
            createTime: '2026-09-01 10:00:00' },
        { uuid: 'demo-creator', username: 'creator', nickname: '写代码的猫', avatar: '',
            email: 'creator@example.com', gender: '保密', source: 'WEB', loginIp: '192.0.2.12',
            roles: ['CREATOR'], state: 0, createTime: '2026-10-10 13:00:00' },
        { uuid: 'demo-reader', username: 'reader', nickname: '林间来信', avatar: '',
            email: 'reader@example.com', gender: '保密', source: 'WEB', loginIp: '192.0.2.18',
            roles: ['READER'], state: 1, createTime: '2026-10-19 09:00:00' }
    ],
    role: [
        { id: 1, roleKey: 'ADMIN', roleName: '管理员', description: '管理站点内容与系统',
            sortOrder: 1, createTime: '2026-09-01 10:00:00' },
        { id: 2, roleKey: 'CREATOR', roleName: '创作者', description: '创作与管理个人内容',
            sortOrder: 2, createTime: '2026-09-01 10:00:00' },
        { id: 3, roleKey: 'READER', roleName: '读者', description: '阅读与参与内容互动',
            sortOrder: 3, createTime: '2026-09-01 10:00:00' }
    ],
    comment: [
        { id: 1, articleId: 128, articleTitle: articleTitles[0], nickname: '林间来信', avatar: '',
            email: 'reader@example.com', content: '实现思路很清晰，感谢分享。', ipAddress: '192.0.2.18',
            status: 0, isDeleted: false, createTime: '2026-10-20 13:20:00' },
        { id: 2, articleId: 127, articleTitle: articleTitles[1], nickname: '山海之间', avatar: '',
            email: 'hello@example.org', content: '期待后续的实践案例。', ipAddress: '192.0.2.25',
            status: 2, isDeleted: false, createTime: '2026-10-20 12:15:00' }
    ],
    like: [{ id: 1, articleId: 128, articleTitle: articleTitles[0], nickname: '林间来信',
        avatar: '', email: 'reader@example.com', createTime: '2026-10-20 13:20:00' }],
    favorite: [{ id: 1, articleId: 127, articleTitle: articleTitles[1], nickname: '山海之间',
        avatar: '', email: 'hello@example.org', createTime: '2026-10-20 12:15:00' }],
    errors: [{ id: 1, errorType: 'JS', message: 'TypeError: Failed to fetch',
        pagePath: '/article/128', httpStatus: null, releaseVersion: 'demo', reportTime: '2026-10-20 11:08:20' }],
    visits: [
        { ipAddress: '192.0.2.18', location: '中国 · 浙江', reportTime: '2026-10-20 14:32:08',
            browserType: 'Chrome' },
        { ipAddress: '192.0.2.25', location: '中国 · 广东', reportTime: '2026-10-20 14:31:45',
            browserType: 'Safari' }
    ]
};
const mockResponses = {
    base: success({ articleTotalCount: 12, categoryTotalCount: 4, tagTotalCount: 8, pvTotalCount: 24806 }),
    pv: success({ pvDates: ['2026-10-14', '2026-10-15', '2026-10-16', '2026-10-17',
        '2026-10-18', '2026-10-19', '2026-10-20'], pvCounts: [860, 1284, 1068, 1624, 1432, 1890, 2484] }),
    publish: success(Object.fromEntries(articleRows.filter(row => row.isPublish)
        .map(row => [row.createTime.slice(0, 10), 1]))),
    category: success([{ name: '后端开发', value: 4 }, { name: '前端开发', value: 4 },
        { name: '工程实践', value: 3 }, { name: '生活随笔', value: 1 }]),
    tag: success({ name: ['Java', 'Vue', 'Spring Boot', 'Redis', 'MySQL', 'Nuxt', 'uni-app', '设计'],
        count: [5, 4, 4, 3, 3, 2, 2, 1] }),
    overview: success({ pvCount: 10642, uvCount: 4820, loginUserCount: 186, sessionCount: 5960,
        errorRate: 0.12, uptimeRate: 100 }),
    traffic: success({
        trends: [860, 1284, 1068, 1624, 1432, 1890, 2484].map((pvCount, index) => ({
            date: `2026-10-${14 + index}`, pvCount, uvCount: [400, 590, 480, 730, 650, 850, 1120][index],
            errorCount: index % 3
        })),
        topRoutes: [
            { pageTitle: '首页', pagePath: '/', pvCount: 4260, uvCount: 2180, errorCount: 0 },
            { pageTitle: articleTitles[0], pagePath: '/article/128', pvCount: 2484, uvCount: 1120, errorCount: 1 }
        ]
    }),
    performance: success({ fcpP75: 860, lcpP75: 1680, inpP75: 124, clsP75: 0.04, ttfbP75: 210,
        slowRoutes: [{ pageTitle: '知识库', pagePath: '/wiki', lcpP75: 2780, inpP75: 185, clsP75: 0.06 }] }),
    uptime: success({ uptimeRate: 100, sslExpireTime: '2027-06-20 00:00:00',
        targets: [{ targetCode: 'TERMINAL_WEB', uptimeRate: 100 }],
        dailyStatus: Array.from({ length: 30 }, (_, index) => ({
            date: new Date(Date.UTC(2026, 8, 21 + index)).toISOString().slice(0, 10), status: 'up'
        })),
        responseTrend: [95, 110, 86, 125, 98, 103, 90].map((averageResponseTime, index) => ({
            time: `2026-10-20 ${String(8 + index).padStart(2, '0')}:00:00`, averageResponseTime
        })), failureRecords: []
    }),
    interaction: success({ commentTotal: 2, likeTotal: 1, favoriteTotal: 1 }),
    settings: success({ name: 'Terminal', author: 'Terminal', logo: '', avatar: '',
        introduction: '记录技术，分享思考，保持对生活的好奇。', aboutId: 128,
        githubHomepage: '', giteeHomepage: '', zhihuHomepage: '', csdnHomepage: '' })
};

// 保留已核对的接口路径，作为维护映射；原型不发送网络请求。
const API_PATHS = {
    base: '/admin/dashboard/statistics', pv: '/admin/dashboard/pv/statistics',
    publish: '/admin/dashboard/publishArticle/statistics', categoryChart: '/admin/dashboard/category',
    tagChart: '/admin/dashboard/tag', article: '/admin/article/list', category: '/admin/category/list',
    tag: '/admin/tag/list', wiki: '/admin/wiki/list', memory: '/admin/memory/list',
    friend: '/admin/Link/list', feedback: '/admin/feedback/list', user: '/admin/user/list',
    role: '/admin/role/list', comment: '/admin/interaction/comment/list',
    like: '/admin/interaction/like/list', favorite: '/admin/interaction/favorite/list',
    overview: '/admin/monitor/overview', traffic: '/admin/monitor/traffic',
    performance: '/admin/monitor/performance', errors: '/admin/monitor/error/page/list',
    visits: '/admin/monitor/visit/page/list', uptime: '/admin/monitor/uptime/dashboard',
    settings: '/admin/blog/settings/detail'
};
