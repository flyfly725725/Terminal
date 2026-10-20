const ICONS = {
    grid: '<rect x="3" y="3" width="7" height="7" rx="2"/>'
        + '<rect x="14" y="3" width="7" height="7" rx="2"/>'
        + '<rect x="3" y="14" width="7" height="7" rx="2"/>'
        + '<rect x="14" y="14" width="7" height="7" rx="2"/>',
    book: '<path d="M12 5C9 3 5 3 2 4v15c3-1 7-1 10 1 3-2 7-2 10-1V4c-3-1-7-1-10 1Zm0 0v15"/>',
    globe: '<circle cx="12" cy="12" r="9"/><ellipse cx="12" cy="12" rx="4" ry="9"/>'
        + '<path d="M3 12h18"/>',
    settings: '<path d="m9 4 1-2h4l1 2 3 2 3 1v4l-2 1-1 4v3l-4 2-2-2-4-1-3-1v-4l2-2 1-4Z"/>'
        + '<circle cx="12" cy="12" r="3"/>',
    activity: '<path d="M3 12h4l3-8 4 16 3-8h4"/>',
    file: '<path d="M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9Z"/>'
        + '<path d="M14 3v6h6M8 13h8M8 17h5"/>',
    folder: '<path d="M3 7V5a2 2 0 0 1 2-2h5l2 3h7a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z"/>',
    tag: '<path d="m3 3 9 0 9 9-9 9-9-9Z"/><circle cx="8" cy="8" r="1"/>',
    eye: '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Z"/>'
        + '<circle cx="12" cy="12" r="3"/>',
    plus: '<path d="M5 12h14M12 5v14"/>',
    arrow: '<path d="M5 12h14m-6-6 6 6-6 6"/>',
    chevron: '<path d="m9 5 7 7-7 7"/>',
    search: '<circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 5 5"/>',
    menu: '<path d="M4 6h16M4 12h16M4 18h16"/>',
    sun: '<circle cx="12" cy="12" r="4"/>'
        + '<path d="M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.5 1.5M17.5 17.5 19 19'
        + 'M5 19l1.5-1.5M17.5 6.5 19 5"/>',
    moon: '<path d="M20.5 13A9 9 0 0 1 11 3.5 9 9 0 1 0 20.5 13Z"/>',
    close: '<path d="m6 6 12 12M6 18 18 6"/>',
    edit: '<path d="m15 4 5 5M4 20l5-1L21 7a2 2 0 0 0-5-5L4 14Z"/>',
    check: '<path d="m5 12 4 4L19 6"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/>'
        + '<path d="M7 3v4M17 3v4M3 11h18"/>',
    pin: '<path d="m8 3 8 0-1 6 4 4v2H5v-2l4-4Zm4 12v6"/>',
    refresh: '<path d="M20 8a8 8 0 1 0 0 8M20 3v5h-5"/>',
    user: '<circle cx="12" cy="7" r="4"/><path d="M4 21v-2a8 8 0 0 1 16 0v2"/>',
    image: '<rect x="3" y="3" width="18" height="18" rx="3"/>'
        + '<circle cx="8" cy="8" r="1"/><path d="m3 17 6-6 4 4 3-3 5 5"/>'
};
const pages = ADMIN_MENUS.flatMap(group => group.children || [group]);
const state = {
    page: 'dashboard', title: '', status: '', startDate: '', endDate: '', current: 1, size: 10,
    interactionTab: 'comment', editorId: null
};
const columns = {
    category: [['name', '分类名称'], ['createTime', '创建时间']],
    tag: [['name', '标签名称'], ['createTime', '创建时间']],
    wiki: [['title', '知识库'], ['cover', '封面'], ['isTop', '置顶'],
        ['isPublish', '发布状态'], ['createTime', '发布时间']],
    memory: [['title', '标题'], ['type', '类型'], ['content', '内容'],
        ['recordTime', '记录时间'], ['createTime', '创建时间']],
    friend: [['name', '友链名称'], ['url', '友链地址'], ['logo', 'Logo'], ['description', '描述'],
        ['email', '站长邮箱'], ['status', '状态'], ['reason', '拒绝理由'], ['createTime', '创建时间']],
    feedback: [['title', '反馈标题'], ['submitterNickname', '提交人'], ['status', '处理状态'],
        ['handlerNickname', '处理人'], ['createTime', '提交时间'], ['handleTime', '处理时间']],
    user: [['username', '用户名'], ['nickname', '昵称'], ['email', '邮箱'], ['gender', '性别'],
        ['source', '来源'], ['loginIp', '登录 IP'], ['roles', '角色'], ['state', '状态'],
        ['createTime', '创建时间']],
    role: [['roleKey', '角色标识'], ['roleName', '角色名称'], ['description', '描述'],
        ['sortOrder', '排序'], ['createTime', '创建时间']],
    comment: [['articleTitle', '文章'], ['nickname', '用户'], ['content', '评论内容'],
        ['ipAddress', 'IP'], ['status', '状态'], ['createTime', '时间']],
    like: [['articleTitle', '文章'], ['nickname', '用户'], ['email', '邮箱'], ['createTime', '时间']],
    favorite: [['articleTitle', '文章'], ['nickname', '用户'], ['email', '邮箱'], ['createTime', '时间']],
    errors: [['errorType', '错误类型'], ['message', '错误信息'], ['pagePath', '页面'],
        ['httpStatus', 'HTTP 状态'], ['releaseVersion', '版本'], ['reportTime', '时间']],
    visits: [['ipAddress', '访问 IP'], ['location', '归属地'], ['reportTime', '访问时间'],
        ['browserType', '浏览器类型']]
};

/**
 * 转义展示内容，避免原型表单输入被解释为 HTML。
 */
function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, character => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    })[character]);
}

/**
 * 为管理导航与操作提供一致的本地图标。
 */
function icon(name) {
    return `<svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"
        stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        ${ICONS[name] || ICONS.file}</svg>`;
}

/**
 * 根据实际后台分组建立可折叠菜单，保留真实路由作为原型锚点。
 */
function renderNavigation() {
    return ADMIN_MENUS.map(group => {
        if (!group.children) {
            return `<a class="nav-item" href="#${group.path}" data-page="${group.key}">
                ${icon(group.icon)}<span>${group.label}</span><i class="active-dot"></i></a>`;
        }
        return `<details class="nav-group" data-group="${group.key}"
                ${['blog', 'site'].includes(group.key) ? 'open' : ''}>
            <summary>${icon(group.icon)}<span>${group.label}</span>${icon('chevron')}</summary>
            <div class="nav-children">${group.children.map(item => `
                <a class="nav-item" href="#${item.path}" data-page="${item.key}">
                    <span>${item.label}</span><i class="active-dot"></i></a>`).join('')}</div></details>`;
    }).join('');
}

/**
 * 构建独立原型外壳，所有管理内容在本地模拟，不访问真实后台。
 */
function renderShell() {
    document.querySelector('#app').innerHTML = `
        <aside class="sidebar"><a href="#/admin/index" class="brand">Terminal</a>
            <div class="workspace"><span class="workspace-mark">${icon('globe')}</span>
                <span>博客管理后台<small>ADMIN WORKSPACE</small></span></div>
            <nav aria-label="后台管理菜单">${renderNavigation()}</nav>
            <div class="sidebar-bottom"><span class="avatar">A</span>
                <span>管理员<small>ADMIN</small></span><span class="profile-label">管理空间</span></div>
        </aside><div class="sidebar-scrim" data-action="menu"></div>
        <div class="main-shell"><header class="topbar">
            <div class="breadcrumb"><button class="icon-button" data-action="menu"
                aria-label="切换侧栏">${icon('menu')}</button><span>管理后台</span><i>/</i>
                <b id="breadcrumb-title">仪表盘</b></div>
            <div class="topbar-actions"><span class="preview-badge">设计预览</span>
                <span class="topbar-date">${icon('calendar')}2026 年 10 月 20 日</span>
                <button class="icon-button theme-toggle" data-action="theme" type="button"
                    aria-label="切换到黑夜模式" title="切换到黑夜模式" aria-pressed="false">
                    ${icon('moon')}</button>
                <span class="avatar small">A</span></div></header>
            <main id="content"></main><footer class="app-footer">
                <span>© 2026 Terminal · 内容与生活的记录空间</span>
                <span><i></i>极简浅色 / 模拟数据</span></footer></div>
        <dialog id="editor"><form id="article-form">
            <div class="dialog-heading"><div><span class="eyebrow">CONTENT EDITOR</span>
                <h2 id="editor-title">写文章</h2></div><button type="button" class="icon-button"
                    data-action="close" aria-label="关闭">${icon('close')}</button></div>
            <div class="editor-grid"><div class="editor-main">
                <label>文章标题<input name="title" required maxlength="40" placeholder="请输入文章标题"></label>
                <label>正文 <small>Markdown</small><textarea name="content" rows="15" required
                    placeholder="记录你的思考…"></textarea></label></div>
                <aside class="editor-options"><label>封面地址<input name="cover" type="url"
                    placeholder="https://…（可选）"></label>
                    <label>摘要<textarea name="summary" rows="4" maxlength="250"
                        placeholder="文章摘要（可选）"></textarea></label>
                    <label>分类<select name="categoryId" required>${mockRows.category.map(row =>
                        `<option value="${row.id}">${esc(row.name)}</option>`).join('')}</select></label>
                    <label>标签<select name="tags" multiple required size="5">${mockRows.tag.map(row =>
                        `<option value="${row.id}">${esc(row.name)}</option>`).join('')}</select>
                        <small>按住 Ctrl / Command 可多选</small></label></aside></div>
            <div class="dialog-footer"><small>仅保存到当前演示会话，刷新后恢复</small>
                <div><button class="secondary" type="submit" name="status" value="0">保存草稿</button>
                    <button class="primary" type="submit" name="status" value="1">保存并发布</button></div>
            </div></form></dialog>
        <dialog id="detail"><div class="dialog-heading"><h2 id="detail-title">详情</h2>
            <button class="icon-button" data-action="close" aria-label="关闭">${icon('close')}</button></div>
            <div id="detail-content"></div></dialog><div id="toast" role="status"></div>`;
    restoreColorScheme();
    navigateFromHash();
}

/**
 * 立即切换整体配色与按钮提示，并在浏览器允许时记住用户选择。
 */
function applyColorScheme(scheme, persist = false) {
    const dark = scheme === 'dark';
    document.documentElement.dataset.colorScheme = dark ? 'dark' : 'light';
    const button = document.querySelector('.theme-toggle');
    const label = dark ? '切换到白天模式' : '切换到黑夜模式';
    button.innerHTML = icon(dark ? 'sun' : 'moon');
    button.setAttribute('aria-label', label);
    button.setAttribute('title', label);
    button.setAttribute('aria-pressed', String(dark));
    if (!persist) return;
    try {
        window.localStorage.setItem('terminal-admin-demo-color-scheme', dark ? 'dark' : 'light');
    } catch {
        // 直接打开本地 HTML 或禁用存储时，当前页面仍可正常切换。
    }
}

/**
 * 优先恢复已选主题，首次访问时依据系统的明暗偏好初始化。
 */
function restoreColorScheme() {
    let saved;
    try {
        saved = window.localStorage.getItem('terminal-admin-demo-color-scheme');
    } catch {
        // 本地存储不可用时回退系统偏好，不影响页面初始化。
    }
    const scheme = ['light', 'dark'].includes(saved) ? saved
        : (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
    applyColorScheme(scheme);
}

/**
 * 为各模块展示统一的页面标题和主要操作。
 */
function heading(title, description, action = '') {
    return `<div class="page-heading"><div><div class="eyebrow">TERMINAL / ADMIN WORKSPACE</div>
        <h1>${title}</h1><p>${description}</p></div>${action}</div>`;
}

/**
 * 展示仪表盘真实统计口径；碎记数量来自其分页响应的 total。
 */
function renderMetrics() {
    const base = mockResponses.base.data;
    const metrics = [
        ['文章总数', base.articleTotalCount, 'file', 'article', '篇文章'],
        ['分类', base.categoryTotalCount, 'folder', 'category', '个内容分类'],
        ['标签', base.tagTotalCount, 'tag', 'tag', '个内容标签'],
        ['碎记', pageResult(mockRows.memory).total, 'book', 'memory', '条日常记录'],
        ['总浏览量', base.pvTotalCount, 'eye', '', '累计文章浏览']
    ];
    return `<section class="metrics" aria-label="站点统计">
        ${metrics.map(([label, value, symbol, key, note]) =>
        `<article class="metric"><div class="metric-label">${label}<span>${icon(symbol)}</span></div>
            <strong>${Number(value).toLocaleString('en-US')}</strong><div class="metric-footer">
            <span>${note}</span>${key ? `<button data-page="${key}" aria-label="进入${label}">
                ${icon('arrow')}</button>` : '<span class="metric-pv">PV</span>'}</div></article>`)
            .join('')}</section>`;
}

/**
 * 将接口序列转换为 SVG 坐标，确保曲线来自模拟响应中的数值。
 */
function chartPath(values, maximum) {
    return values.map((value, index) => `${index ? 'L' : 'M'}${index * 700 / (values.length - 1)} `
        + `${180 - value / maximum * 160}`).join(' ');
}

/**
 * 根据现有图表响应绘制 PV 趋势；监控页额外展示独立访客序列。
 */
function renderTrend(monitor = false) {
    const pv = mockResponses.pv.data;
    const values = monitor ? mockResponses.traffic.data.trends.map(row => row.pvCount) : pv.pvCounts;
    const dates = monitor ? mockResponses.traffic.data.trends.map(row => row.date) : pv.pvDates;
    const maximum = Math.ceil(Math.max(...values) / 1000) * 1000;
    const path = chartPath(values, maximum);
    const total = values.reduce((sum, value) => sum + value, 0);
    const uv = mockResponses.traffic.data.trends.map(row => row.uvCount);
    return `<section class="panel trend-panel"><div class="panel-heading"><div>
            <h2>${monitor ? '流量趋势' : '文章浏览趋势'}</h2>
            <p>${monitor ? '页面访问量与独立访客' : '最近一周的文章 PV 访问量'}</p></div>
            <span class="period-chip">10.14 — 10.20</span></div>
        <div class="chart-summary"><strong>${total.toLocaleString('en-US')}</strong>
            <span>近一周${monitor ? '页面访问' : '文章浏览'}</span><div class="chart-legend">
                <i></i> PV ${monitor ? '<i class="uv-dot"></i> UV' : ''}</div></div>
        <div class="chart-wrap"><div class="y-labels">${[maximum, maximum * 2 / 3, maximum / 3, 0]
            .map(value => `<span>${Math.round(value).toLocaleString('en-US')}</span>`).join('')}</div>
            <svg class="traffic-chart" viewBox="0 0 700 190" preserveAspectRatio="none"
                role="img" aria-label="最近一周访问趋势">
                <defs><linearGradient id="chart-fill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="var(--blue)" stop-opacity=".17"/>
                    <stop offset="100%" stop-color="var(--blue)" stop-opacity="0"/>
                </linearGradient></defs><g class="chart-grid"><path d="M0 20H700M0 73H700M0 126H700M0 180H700"/>
                </g><path d="${path}V190H0Z" fill="url(#chart-fill)"/>
                ${monitor ? `<path class="uv-line" d="${chartPath(uv, maximum)}"/>` : ''}
                <path class="primary-line" d="${path}"/>${values.map((value, index) =>
                    `<circle cx="${index * 700 / 6}" cy="${180 - value / maximum * 160}" r="4">
                        <title>${dates[index]}：${value.toLocaleString('en-US')} PV</title></circle>`).join('')}
            </svg></div><div class="x-labels">${dates.map(date => `<span>${date.slice(5)}</span>`).join('')}
        </div></section>`;
}

/**
 * 将分类分布响应转换为环形图与图例。
 */
function renderCategories() {
    const rows = mockResponses.category.data;
    const total = rows.reduce((sum, row) => sum + row.value, 0);
    let offset = 0;
    const slices = rows.map((row, index) => {
        const start = offset;
        offset += row.value / total * 100;
        return `var(--chart-${index}) ${start}% ${offset}%`;
    }).join(',');
    return `<section class="panel category-panel"><div class="panel-heading"><div><h2>分类分布</h2>
        <p>内容的不同切面</p></div><button class="icon-button" data-page="category"
            aria-label="进入分类管理">${icon('arrow')}</button></div>
        <div class="donut" style="background:conic-gradient(${slices})" role="img"
            aria-label="${rows.map(row => `${row.name} ${row.value} 篇`).join('，')}">
            <div><strong>${total}</strong><span>文章</span></div></div>
        <div class="category-legend">${rows.map((row, index) => `<div>
            <i style="background:var(--chart-${index})"></i><span>${row.name}</span><b>${row.value}</b>
            <small>${Math.round(row.value / total * 100)}%</small></div>`).join('')}</div></section>`;
}

/**
 * 按日发布映射绘制创作日历，保留原仪表盘发布热点能力。
 */
function renderCalendar() {
    const published = mockResponses.publish.data;
    const days = Array.from({ length: 112 }, (_, index) => {
        const date = new Date(Date.UTC(2026, 6, 1 + index)).toISOString().slice(0, 10);
        const count = published[date] || 0;
        return `<span class="heat-cell ${count ? 'has-value' : ''}" title="${date}：${count} 篇"></span>`;
    }).join('');
    return `<section class="panel calendar-panel"><div class="panel-heading"><div><h2>创作日历</h2>
        <p>文章发布热点 · 2026.07 — 2026.10</p></div><span class="period-chip">近四个月</span></div>
        <div class="calendar-body"><div class="calendar-labels"><span>七月</span><span>八月</span>
            <span>九月</span><span>十月</span></div><div class="heatmap">${days}</div>
            <div class="calendar-footer"><span>持续记录，让想法慢慢生长。</span>
                <span>未发布 <i></i><i class="has-value"></i> 已发布</span></div></div></section>`;
}

/**
 * 依据标签名称和数量数组展示标签分布，不添加接口没有的增长指标。
 */
function renderTags() {
    const { name, count } = mockResponses.tag.data;
    const max = Math.max(...count);
    return `<section class="panel tags-panel"><div class="panel-heading"><div><h2>标签分布</h2>
        <p>记录内容中的关键词</p></div><button class="icon-button" data-page="tag"
            aria-label="进入标签管理">${icon('arrow')}</button></div>
        <div class="tag-bars">${name.map((label, index) => `<div class="tag-bar"><span>${label}</span>
            <div><i style="width:${count[index] / max * 100}%"></i></div><b>${count[index]}</b></div>`).join('')}
        </div></section>`;
}

/**
 * 组合真实仪表盘的统计、趋势、发布热点、分类与标签分布。
 */
function renderDashboard() {
    return heading('仪表盘', '内容全貌，一目了然。欢迎回到你的管理空间。',
        `<button class="primary" data-action="create">${icon('plus')}写文章</button>`)
        + renderMetrics()
        + `<div class="dashboard-grid"><div class="dashboard-main">${renderTrend()}
            ${renderCalendar()}</div><aside class="dashboard-aside">${renderCategories()}
            ${renderTags()}</aside></div>`
        + `<section class="panel recent-panel"><div class="panel-heading"><div><h2>最近的文章</h2>
            <p>管理已经发布的内容，或继续打磨草稿</p></div>
            <button class="text-button" data-page="article">全部文章 ${icon('arrow')}</button></div>
            ${articleTable(mockRows.article.slice(0, 4))}</section>`;
}

/**
 * 通过发布布尔值生成与现有列表一致的状态标签。
 */
function publishBadge(value) {
    return `<span class="badge ${value ? 'green' : 'amber'}"><i></i>${value ? '已发布' : '草稿'}</span>`;
}

/**
 * 使用文章列表已有字段生成内容行，封面为空时显示明确占位。
 */
function articleTable(rows) {
    return `<div class="table-scroll"><table class="article-table"><thead><tr>
        <th class="id-column">ID</th><th>文章</th><th>置顶</th><th>发布状态</th><th>发布时间</th><th>操作</th>
        </tr></thead><tbody>${rows.map(row => `<tr><td class="id-cell">${row.id}</td>
            <td><div class="article-cell"><span class="article-cover">${icon('image')}</span>
                <button class="article-title" data-preview="${row.id}">${esc(row.title)}</button></div></td>
            <td><button class="switch ${row.isTop ? 'on' : ''}" data-pin="${row.id}" role="switch"
                aria-checked="${row.isTop}" aria-label="置顶：${esc(row.title)}"><span></span></button></td>
            <td>${publishBadge(row.isPublish)}</td><td class="date-cell">${row.createTime}</td>
            <td><div class="row-actions"><button data-edit="${row.id}">编辑</button>
                <button data-preview="${row.id}">预览</button>
                <button class="danger" data-delete="${row.id}">删除</button></div></td></tr>`).join('')
        || '<tr><td colspan="6" class="empty-state">没有找到匹配的文章</td></tr>'}</tbody></table></div>`;
}

/**
 * 按现有文章请求参数筛选，并返回标准顶层分页响应。
 */
function queryArticles() {
    const request = { current: state.current, size: state.size, title: state.title,
        status: state.status === '' ? null : Number(state.status),
        startDate: state.startDate || null, endDate: state.endDate || null };
    const rows = mockRows.article.filter(row => row.title.toLowerCase().includes(request.title.toLowerCase())
        && (request.status === null || Number(row.isPublish) === request.status)
        && (!request.startDate || row.createTime.slice(0, 10) >= request.startDate)
        && (!request.endDate || row.createTime.slice(0, 10) <= request.endDate));
    return pageResult(rows, request.current, request.size);
}

/**
 * 按真实分页字段提供总数、页大小与翻页操作。
 */
function pagination(response) {
    return `<div class="pagination"><span>共 <b>${response.total}</b> 条</span><label>
        <select id="page-size" aria-label="每页条数">${[10, 20, 50].map(size =>
            `<option value="${size}" ${size === state.size ? 'selected' : ''}>${size} 条 / 页</option>`)
            .join('')}</select></label><div class="page-buttons">
        <button data-turn="${response.current - 1}" ${response.current <= 1 ? 'disabled' : ''}
            aria-label="上一页">‹</button><span>${response.current} / ${Math.max(response.pages, 1)}</span>
        <button data-turn="${response.current + 1}"
            ${response.current >= response.pages ? 'disabled' : ''} aria-label="下一页">›</button></div></div>`;
}

/**
 * 提供标题、数字状态、日期范围与分页组合的文章管理体验。
 */
function renderArticles() {
    const response = queryArticles();
    return heading('文章管理', '每一篇内容，都值得认真管理。',
        `<button class="primary" data-action="create">${icon('plus')}写文章</button>`)
        + `<section class="panel article-manager"><div class="article-filters"><div class="status-tabs">
            ${[['', '全部文章'], ['1', '已发布'], ['0', '草稿']].map(([value, label]) =>
                `<button data-status="${value}" class="${state.status === value ? 'active' : ''}">
                    ${label}<span>${mockRows.article.filter(row => value === ''
                        || Number(row.isPublish) === Number(value)).length}</span></button>`).join('')}</div>
            <span class="list-caption">CONTENT LIBRARY</span></div>
            <form id="article-search" class="search-toolbar"><label class="search-box">${icon('search')}
                <input name="title" placeholder="搜索文章标题" value="${esc(state.title)}"
                    aria-label="搜索文章标题"></label><div class="date-range">${icon('calendar')}
                <input type="date" name="startDate" value="${esc(state.startDate)}" aria-label="开始日期">
                <span>至</span><input type="date" name="endDate" value="${esc(state.endDate)}" aria-label="结束日期">
                </div><button class="primary" type="submit">查询</button>
                <button class="secondary" type="button" data-action="reset">重置</button></form>
            <div id="article-list">${articleTable(response.data)}${pagination(response)}</div></section>`;
}

/**
 * 为不同模块的枚举字段展示各自业务含义，避免共用错误状态语义。
 */
function cellValue(key, field, value) {
    const enums = {
        'feedback.status': { 1: '待处理', 2: '处理中', 3: '已完成', 4: '已关闭' },
        'friend.status': { 0: '待审核', 1: '审核通过', 2: '审核未通过' },
        'comment.status': { 0: '正常', 1: '已隐藏', 2: '待审核' },
        'user.state': { 0: '正常', 1: '冻结', 2: '已删除' },
        'memory.type': { 1: '人间碎记', 2: '厨神记' }
    };
    if (field === 'isPublish') return publishBadge(value);
    if (field === 'isTop') return value ? '<span class="badge blue">已置顶</span>' : '<span class="muted">—</span>';
    const mapping = enums[`${key}.${field}`];
    if (mapping) return `<span class="badge neutral">${esc(mapping[value] ?? value)}</span>`;
    if (['cover', 'logo'].includes(field)) return `<span class="mini-cover">${icon('image')}</span>`;
    if (Array.isArray(value)) return value.map(item => `<span class="badge blue">${esc(item)}</span>`).join(' ');
    return esc(value ?? '—') || '—';
}

/**
 * 按已核对的模块字段生成通用只读管理列表。
 */
function dataTable(key, rows, schema = columns[key], detail = true) {
    return `<div class="table-scroll"><table><thead><tr>${schema.map(([, label]) =>
        `<th>${label}</th>`).join('')}${detail ? '<th>操作</th>' : ''}</tr></thead><tbody>${rows.map((row, index) =>
        `<tr>${schema.map(([field]) => `<td>${cellValue(key, field, row[field])}</td>`).join('')}
            ${detail ? `<td><button class="text-button" data-detail="${index}" data-source="${key}">
                查看 ${icon('arrow')}</button></td>` : ''}</tr>`).join('')
        || `<tr><td colspan="${schema.length + Number(detail)}" class="empty-state">暂无数据</td></tr>`}
        </tbody></table></div>`;
}

/**
 * 为管理菜单各模块呈现真实字段，不虚构当前接口不存在的统计卡片。
 */
function renderCollection() {
    const page = pages.find(item => item.key === state.page);
    const key = state.page === 'interaction' ? state.interactionTab : state.page;
    const response = pageResult(mockRows[key], state.current, state.size);
    const descriptions = {
        category: '用清晰的分类，组织内容的脉络。', tag: '用关键词，连接彼此相关的内容。',
        wiki: '将零散的文章，整理成有序的知识。', memory: '记录生活中值得留下的片刻。',
        friend: '管理友邻站点与友链申请。', feedback: '收集读者的声音，跟进每一条反馈。',
        user: '管理用户信息、角色与账号状态。', role: '明确角色分工，保持权限边界。',
        interaction: '统一查看评论、点赞与收藏。', errors: '追踪页面异常，定位使用体验中的问题。',
        visits: '查看访问来源、时间与浏览器信息。'
    };
    let tabs = '';
    if (state.page === 'interaction') {
        const summary = mockResponses.interaction.data;
        tabs = `<div class="status-tabs collection-tabs">${[
            ['comment', '评论', summary.commentTotal], ['like', '点赞', summary.likeTotal],
            ['favorite', '收藏', summary.favoriteTotal]
        ].map(([value, label, total]) => `<button data-tab="${value}"
            class="${key === value ? 'active' : ''}">${label}<span>${total}</span></button>`).join('')}</div>`;
    }
    return heading(page.label, descriptions[state.page])
        + `<section class="panel collection-panel">${tabs}<div class="panel-heading"><div>
            <h2>${page.label === '互动管理' ? '互动记录' : page.label}</h2><p>共 ${response.total} 条记录</p>
            </div><span class="period-chip">字段预览</span></div>
            ${dataTable(key, response.data)}${pagination(response)}</section>`;
}

/**
 * 使用监控接口已有概览字段，区别于仪表盘的文章浏览口径。
 */
function renderMonitorOverview() {
    const data = mockResponses.overview.data;
    return `<section class="monitor-metrics">${[
        ['页面访问量', data.pvCount, 'PV'], ['独立访客', data.uvCount, 'UV'],
        ['登录用户', data.loginUserCount, '人'], ['会话数', data.sessionCount, '次'],
        ['错误率', data.errorRate, '%'], ['可用率', data.uptimeRate, '%']
    ].map(([label, value, unit]) => `<article class="panel"><span>${label}</span>
        <strong>${value.toLocaleString('en-US')}<small>${unit}</small></strong></article>`).join('')}</section>`;
}

/**
 * 渲染系统监控的现有性能、流量和可用性数据结构。
 */
function renderMonitor() {
    const page = pages.find(item => item.key === state.page);
    let content = '';
    if (state.page === 'traffic') {
        content = renderMonitorOverview() + renderTrend(true)
            + `<section class="panel monitor-table"><div class="panel-heading"><h2>热门页面</h2></div>
                ${dataTable('traffic', mockResponses.traffic.data.topRoutes, [
                    ['pageTitle', '页面'], ['pagePath', '路径'], ['pvCount', 'PV'], ['uvCount', 'UV'],
                    ['errorCount', '错误数']
                ], false)}</section>`;
    } else if (state.page === 'performance') {
        const data = mockResponses.performance.data;
        content = `<div class="performance-grid">${[
            ['FCP', '首次内容绘制', data.fcpP75, 'ms'], ['LCP', '最大内容绘制', data.lcpP75, 'ms'],
            ['INP', '交互响应', data.inpP75, 'ms'], ['CLS', '累积布局偏移', data.clsP75, ''],
            ['TTFB', '首字节时间', data.ttfbP75, 'ms']
        ].map(([code, label, value, unit]) => `<article class="panel performance-card">
            <div><b>${code}</b><span class="badge green">良好</span></div><p>${label}</p>
            <strong>${value}<small>${unit}</small></strong><span class="muted">第 75 百分位 / P75</span>
            </article>`).join('')}</div><section class="panel"><div class="panel-heading">
            <div><h2>慢页面</h2><p>关注页面中的关键体验指标</p></div></div>
            ${dataTable('performance', data.slowRoutes, [['pageTitle', '页面'], ['pagePath', '路径'],
                ['lcpP75', 'LCP P75 / ms'], ['inpP75', 'INP P75 / ms'], ['clsP75', 'CLS P75']], false)}</section>`;
    } else {
        const data = mockResponses.uptime.data;
        content = `<div class="uptime-banner"><div><span class="status-dot"></span>运行状态正常</div>
            <p>当前范围内，所有模拟检查均通过。</p></div><div class="uptime-metrics">
            ${[['当前范围可用率', `${data.uptimeRate}%`], ['监控目标', data.targets.length],
                ['故障记录', data.failureRecords.length], ['SSL 证书到期', data.sslExpireTime.slice(0, 10)]]
                .map(([label, value]) => `<article class="panel"><span>${label}</span>
                    <strong>${value}</strong></article>`).join('')}</div>
            <section class="panel uptime-panel"><div class="panel-heading"><div><h2>可用性状态</h2>
                <p>按检查日期展示运行状态</p></div><span class="badge green">正常</span></div>
                <div class="uptime-timeline">${data.dailyStatus.map(row =>
                    `<i title="${row.date}：正常"></i>`).join('')}</div><div class="timeline-labels">
                    <span>${data.dailyStatus[0].date}</span><span>${data.dailyStatus.at(-1).date}</span></div>
            </section><section class="panel monitor-table"><div class="panel-heading"><h2>响应时间趋势</h2>
                <span class="muted">平均响应时间 / ms</span></div><div class="response-bars">
                ${data.responseTrend.map(row => `<div><span>${row.averageResponseTime} ms</span>
                    <i style="height:${row.averageResponseTime}px"></i><small>${row.time.slice(11, 16)}</small>
                    </div>`).join('')}</div></section>`;
    }
    return heading(page.label, '系统监控 · TERMINAL_WEB · 2026.10.14 — 2026.10.20') + content;
}

/**
 * 使用博客设置真实字段提供基础设置表单。
 */
function renderSettings() {
    const data = mockResponses.settings.data;
    return heading('博客设置', '让站点拥有自己的名字与表达。')
        + `<form id="settings-form" class="settings-layout"><section class="panel settings-panel">
            <div class="settings-heading"><h2>基本信息</h2><p>站点的名称、作者与对外介绍</p></div>
            ${[['name', '博客名称'], ['author', '作者名'], ['logo', '博客 LOGO 地址'],
                ['avatar', '作者头像地址']].map(([field, label]) => `<label>${label}
                <input name="${field}" value="${esc(data[field])}" ${['name', 'author'].includes(field)
                    ? 'required' : ''} ${['logo', 'avatar'].includes(field) ? 'type="url"' : ''}></label>`)
                .join('')}<label>介绍语<textarea name="introduction" rows="4" required>
                ${esc(data.introduction)}</textarea></label><label>关于我关联文章<select name="aboutId">
                <option value="">不关联</option>${mockRows.article.map(row => `<option value="${row.id}"
                    ${row.id === data.aboutId ? 'selected' : ''}>${esc(row.title)}</option>`).join('')}</select>
                </label><div class="settings-save"><button class="primary" type="submit">保存设置</button>
                <small>原型演示 · 修改仅在当前会话中生效</small></div></section>
            <aside class="panel social-panel"><div class="settings-heading"><h2>第三方平台</h2>
                <p>展示你的其他创作空间</p></div>${[['githubHomepage', 'GitHub'], ['giteeHomepage', 'Gitee'],
                ['zhihuHomepage', '知乎'], ['csdnHomepage', 'CSDN']].map(([field, label]) =>
                `<label>${label}<input type="url" name="${field}" value="${esc(data[field])}"
                    placeholder="https://…"></label>`).join('')}</aside></form>`;
}

/**
 * 切换管理视图，同时同步真实菜单分组、面包屑和当前激活状态。
 */
function renderPage() {
    const page = pages.find(item => item.key === state.page);
    document.querySelector('#breadcrumb-title').textContent = page.label;
    document.title = `${page.label} · Terminal 设计预览`;
    document.querySelectorAll('[data-page]').forEach(item => {
        if (item.matches('a')) {
            item.classList.toggle('active', item.dataset.page === state.page);
            if (item.dataset.page === state.page) item.setAttribute('aria-current', 'page');
            else item.removeAttribute('aria-current');
        }
    });
    const group = ADMIN_MENUS.find(item => item.children?.some(child => child.key === state.page));
    if (group) document.querySelector(`[data-group="${group.key}"]`).open = true;
    const content = document.querySelector('#content');
    if (state.page === 'dashboard') content.innerHTML = renderDashboard();
    else if (state.page === 'article') content.innerHTML = renderArticles();
    else if (state.page === 'settings') content.innerHTML = renderSettings();
    else if (['traffic', 'performance', 'uptime'].includes(state.page)) content.innerHTML = renderMonitor();
    else content.innerHTML = renderCollection();
}

/**
 * 让 HTML 原型通过锚点保留真实路由，并支持浏览器前进后退。
 */
function navigateFromHash() {
    const page = pages.find(item => `#${item.path}` === window.location.hash) || pages[0];
    state.page = page.key;
    Object.assign(state, { title: '', status: '', startDate: '', endDate: '', current: 1 });
    document.body.classList.remove('menu-open');
    renderPage();
}

/**
 * 打开与实际文章表单字段一致的本地编辑器。
 */
function openEditor(id) {
    const detail = articleDetails.get(Number(id));
    state.editorId = detail?.id || null;
    const form = document.querySelector('#article-form');
    form.reset();
    for (const field of ['title', 'content', 'cover', 'summary']) form.elements[field].value = detail?.[field] || '';
    form.elements.categoryId.value = detail?.categoryId || 1;
    for (const option of form.elements.tags.options) {
        option.selected = (detail?.tagIds || [1]).includes(Number(option.value));
    }
    document.querySelector('#editor-title').textContent = detail ? '编辑文章' : '写文章';
    document.querySelector('#editor').showModal();
}

/**
 * 用只读详情呈现列表内容，避免将原型按钮误当成真实业务请求。
 */
function showDetail(title, content) {
    document.querySelector('#detail-title').textContent = title;
    document.querySelector('#detail-content').innerHTML = content;
    document.querySelector('#detail').showModal();
}

/**
 * 展示轻量操作反馈，不打断管理页面的浏览节奏。
 */
function toast(message) {
    const element = document.querySelector('#toast');
    element.textContent = message;
    element.classList.add('visible');
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => element.classList.remove('visible'), 2800);
}

renderShell();
window.addEventListener('hashchange', navigateFromHash);
document.addEventListener('click', event => {
    const target = event.target.closest('button, [data-action]');
    if (!target || target.disabled) return;
    if (target.dataset.page) {
        window.location.hash = pages.find(page => page.key === target.dataset.page).path;
    } else if (target.dataset.action === 'theme') {
        applyColorScheme(document.documentElement.dataset.colorScheme === 'dark' ? 'light' : 'dark', true);
    } else if (target.dataset.action === 'menu') {
        document.body.classList.toggle(window.matchMedia('(max-width: 760px)').matches
            ? 'menu-open' : 'sidebar-collapsed');
    } else if (target.dataset.action === 'close') {
        target.closest('dialog').close();
    } else if (target.dataset.action === 'create') {
        openEditor();
    } else if (target.dataset.action === 'reset') {
        Object.assign(state, { title: '', status: '', startDate: '', endDate: '', current: 1 });
        renderPage();
    } else if (target.dataset.status !== undefined) {
        state.status = target.dataset.status;
        state.current = 1;
        renderPage();
    } else if (target.dataset.turn) {
        state.current = Number(target.dataset.turn);
        renderPage();
    } else if (target.dataset.pin) {
        const row = mockRows.article.find(item => item.id === Number(target.dataset.pin));
        row.isTop = !row.isTop;
        renderPage();
        toast(row.isTop ? '已在演示中置顶' : '已在演示中取消置顶');
    } else if (target.dataset.edit) {
        openEditor(target.dataset.edit);
    } else if (target.dataset.preview) {
        const row = mockRows.article.find(item => item.id === Number(target.dataset.preview));
        const detail = articleDetails.get(row.id);
        showDetail(row.title, `<div class="preview-meta">${publishBadge(row.isPublish)}
            <span>${row.createTime}</span></div><p class="preview-summary">${esc(detail.summary)}</p>
            <pre class="content-preview">${esc(detail.content)}</pre>`);
    } else if (target.dataset.delete) {
        const id = Number(target.dataset.delete);
        showDetail('删除演示文章', `<p class="delete-note">仅从当前演示会话移除，刷新页面后恢复。</p>
            <div class="confirm-actions"><button class="secondary" data-action="close">取消</button>
                <button class="primary danger-button" data-confirm-delete="${id}">确认删除</button></div>`);
    } else if (target.dataset.confirmDelete) {
        const id = Number(target.dataset.confirmDelete);
        mockRows.article.splice(mockRows.article.findIndex(row => row.id === id), 1);
        articleDetails.delete(id);
        mockResponses.base.data.articleTotalCount = mockRows.article.length;
        state.current = 1;
        document.querySelector('#detail').close();
        renderPage();
        toast('已从当前演示中删除');
    } else if (target.dataset.tab) {
        state.interactionTab = target.dataset.tab;
        state.current = 1;
        renderPage();
    } else if (target.dataset.detail !== undefined) {
        const key = target.dataset.source;
        const row = mockRows[key][(state.current - 1) * state.size + Number(target.dataset.detail)];
        showDetail('记录详情', `<dl class="record-detail">${columns[key].map(([field, label]) =>
            `<div><dt>${label}</dt><dd>${cellValue(key, field, row[field])}</dd></div>`).join('')}</dl>`);
    }
});
document.addEventListener('change', event => {
    if (event.target.id !== 'page-size') return;
    state.size = Number(event.target.value);
    state.current = 1;
    renderPage();
});
document.addEventListener('submit', event => {
    event.preventDefault();
    const form = event.target;
    const values = new FormData(form);
    if (form.id === 'article-search') {
        if (values.get('startDate') && values.get('endDate') && values.get('startDate') > values.get('endDate')) {
            toast('开始日期不能晚于结束日期');
            return;
        }
        Object.assign(state, { title: String(values.get('title')).trim(),
            startDate: values.get('startDate'), endDate: values.get('endDate'), current: 1 });
        renderPage();
    } else if (form.id === 'settings-form') {
        Object.assign(mockResponses.settings.data, Object.fromEntries(values));
        mockResponses.settings.data.aboutId = values.get('aboutId') ? Number(values.get('aboutId')) : null;
        toast('设置已保存到当前演示会话');
    } else if (form.id === 'article-form') {
        const title = String(values.get('title')).trim();
        const content = String(values.get('content')).trim();
        if (!title || !content) {
            toast('请填写文章标题和正文');
            return;
        }
        const id = state.editorId || Math.max(0, ...mockRows.article.map(row => row.id)) + 1;
        const status = Number(event.submitter?.value || 0);
        const payload = { id, title, content, cover: values.get('cover'), summary: values.get('summary'),
            categoryId: Number(values.get('categoryId')), tags: values.getAll('tags').map(Number), status };
        articleDetails.set(id, { id, title, content, cover: payload.cover, summary: payload.summary,
            categoryId: payload.categoryId, tagIds: payload.tags });
        const row = mockRows.article.find(item => item.id === id);
        if (row) Object.assign(row, { title, cover: payload.cover, isPublish: status === 1 });
        else mockRows.article.unshift({ id, title, cover: payload.cover, isTop: false,
            isPublish: status === 1, createTime: '2026-10-20 14:32:00' });
        mockResponses.base.data.articleTotalCount = mockRows.article.length;
        state.current = 1;
        document.querySelector('#editor').close();
        renderPage();
        toast(status === 1 ? '文章已在演示中发布' : '草稿已保存到当前演示会话');
    }
});
