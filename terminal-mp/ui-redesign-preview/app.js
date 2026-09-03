(() => {
    const app = document.querySelector('#app');
    const pages = [...document.querySelectorAll('[data-page]')];
    const tabs = [...document.querySelectorAll('.tab-item')];
    const appHeader = document.querySelector('.app-header');
    const tabBar = document.querySelector('.tab-bar');
    const brandButton = document.querySelector('.brand-button');
    const backButton = document.querySelector('.back-button');
    const searchButton = document.querySelector('.search-button');
    const shareButton = document.querySelector('.share-button');
    const detailHeaderTitle = document.querySelector('.detail-header-title');
    const searchSheet = document.querySelector('.search-sheet');
    const globalSearch = document.querySelector('#global-search');
    const searchDefault = document.querySelector('.search-default');
    const searchResults = document.querySelector('.search-results');
    const tagFilter = document.querySelector('#tag-filter');
    const tagGroups = [...document.querySelectorAll('[data-tag-group]')];
    const tagResultCount = document.querySelector('.tag-result-count');
    const toast = document.querySelector('.toast');
    let currentPage = 'home';
    let previousPage = 'home';
    let toastTimer;

    const resultData = [
        { topic: '架构笔记', title: '从一次慢查询，重新理解系统的边界' },
        { topic: '后端开发', title: 'Redis + Lua：把接口限流做成一件确定的事' },
        { topic: '工程实践', title: 'Spring Security 权限模型的三次调整' }
    ];

    function refreshIcons() {
        if (window.lucide) {
            window.lucide.createIcons({ attrs: { 'aria-hidden': 'true' } });
        } else {
            document.querySelectorAll('.icon-fallback').forEach((node) => {
                node.style.display = 'inline';
            });
        }
    }

    function showToast(message) {
        window.clearTimeout(toastTimer);
        toast.textContent = message;
        toast.classList.add('is-visible');
        toastTimer = window.setTimeout(() => toast.classList.remove('is-visible'), 1700);
    }

    function setPage(pageName, options = {}) {
        const target = pages.find((page) => page.dataset.page === pageName);
        if (!target) return;

        if (pageName === 'detail' && currentPage !== 'detail') {
            previousPage = currentPage;
        }

        currentPage = pageName;
        pages.forEach((page) => {
            page.classList.toggle('is-active', page === target);
            page.classList.remove('no-entry-animation');
        });
        if (options.skipAnimation) target.classList.add('no-entry-animation');
        target.scrollTop = 0;

        const isDetail = pageName === 'detail';
        appHeader.classList.toggle('is-detail', isDetail);
        tabBar.classList.toggle('is-hidden', isDetail);
        brandButton.classList.toggle('is-hidden', isDetail);
        backButton.classList.toggle('is-hidden', !isDetail);
        searchButton.classList.toggle('is-hidden', isDetail);
        shareButton.classList.toggle('is-hidden', !isDetail);
        detailHeaderTitle.style.display = isDetail ? 'inline' : 'none';

        tabs.forEach((tab) => {
            tab.classList.toggle('is-active', tab.dataset.pageTarget === pageName);
        });

        if (!options.silent && pageName !== 'detail') {
            const pageLabel = tabs.find((tab) => tab.dataset.pageTarget === pageName)?.textContent.trim();
            if (pageLabel) document.title = `${pageLabel} - 终端旁的碎语`;
        }
    }

    function openSearch() {
        searchSheet.classList.add('is-open');
        searchSheet.setAttribute('aria-hidden', 'false');
        window.setTimeout(() => globalSearch.focus(), 220);
    }

    function closeSearch() {
        searchSheet.classList.remove('is-open');
        searchSheet.setAttribute('aria-hidden', 'true');
        globalSearch.value = '';
        searchDefault.style.display = 'block';
        searchResults.classList.remove('is-visible');
        searchResults.innerHTML = '';
    }

    function renderSearchResults(keyword) {
        const normalized = keyword.trim().toLowerCase();
        if (!normalized) {
            searchDefault.style.display = 'block';
            searchResults.classList.remove('is-visible');
            searchResults.innerHTML = '';
            return;
        }

        const matched = resultData.filter((item) =>
            `${item.topic}${item.title}`.toLowerCase().includes(normalized)
        );
        const items = matched.length ? matched : resultData.slice(0, 2);
        searchDefault.style.display = 'none';
        searchResults.classList.add('is-visible');
        searchResults.innerHTML = `
            <p class="search-label">找到 ${items.length} 篇相关内容</p>
            ${items.map((item, index) => `
                <button class="search-result-item" type="button" data-result-index="${index}">
                    <small>${item.topic}</small>
                    <strong>${item.title}</strong>
                </button>
            `).join('')}
        `;
    }

    function filterTags(value) {
        const keyword = value.trim().toLowerCase();
        let count = 0;
        tagGroups.forEach((group) => {
            const buttons = [...group.querySelectorAll('button')];
            buttons.forEach((button) => {
                const visible = !keyword || button.dataset.tag.toLowerCase().includes(keyword);
                button.style.display = visible ? '' : 'none';
                if (visible) count += 1;
            });
            group.style.display = buttons.some((button) => button.style.display !== 'none') ? 'grid' : 'none';
        });
        tagResultCount.textContent = `显示 ${count} 个`;
    }

    document.querySelectorAll('[data-page-target]').forEach((button) => {
        button.addEventListener('click', () => setPage(button.dataset.pageTarget));
    });

    document.querySelectorAll('.article-link').forEach((button) => {
        button.addEventListener('click', () => {
            setPage('detail');
            document.title = '文章阅读 - 终端旁的碎语';
        });
    });

    document.querySelectorAll('[data-toast]').forEach((button) => {
        button.addEventListener('click', () => showToast(button.dataset.toast));
    });

    document.querySelectorAll('[data-tag]').forEach((button) => {
        button.addEventListener('click', () => showToast(`正在浏览「${button.dataset.tag}」标签`));
    });

    document.querySelectorAll('[data-close-search]').forEach((button) => {
        button.addEventListener('click', closeSearch);
    });

    document.querySelectorAll('.recent-searches button').forEach((button) => {
        button.addEventListener('click', () => {
            globalSearch.value = button.textContent.trim();
            renderSearchResults(globalSearch.value);
        });
    });

    document.querySelector('[data-open-article]').addEventListener('click', () => {
        closeSearch();
        setPage('detail');
    });

    searchResults.addEventListener('click', (event) => {
        if (event.target.closest('.search-result-item')) {
            closeSearch();
            setPage('detail');
        }
    });

    document.querySelector('[data-follow]').addEventListener('click', (event) => {
        const button = event.currentTarget;
        const following = button.classList.toggle('is-following');
        button.querySelector('span').textContent = following ? '已订阅' : '订阅更新';
        showToast(following ? '已订阅博客更新' : '已取消订阅');
    });

    searchButton.addEventListener('click', openSearch);
    backButton.addEventListener('click', () => setPage(previousPage));
    shareButton.addEventListener('click', () => showToast('已生成文章分享卡片'));
    globalSearch.addEventListener('input', (event) => renderSearchResults(event.target.value));
    tagFilter.addEventListener('input', (event) => filterTags(event.target.value));

    document.querySelector('.page-detail').addEventListener('scroll', (event) => {
        const page = event.currentTarget;
        const scrollable = page.scrollHeight - page.clientHeight;
        const progress = scrollable > 0 ? Math.min(100, Math.max(4, (page.scrollTop / scrollable) * 100)) : 100;
        document.querySelector('.reading-progress span').style.width = `${progress}%`;
    });

    document.addEventListener('keydown', (event) => {
        if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
            event.preventDefault();
            if (currentPage === 'tags') {
                tagFilter.focus();
            } else {
                openSearch();
            }
        }
        if (event.key === 'Escape' && searchSheet.classList.contains('is-open')) {
            closeSearch();
        }
    });

    const requestedPage = new URLSearchParams(window.location.search).get('page');
    const initialPage = ['home', 'category', 'tags', 'about', 'detail'].includes(requestedPage)
        ? requestedPage
        : 'home';
    setPage(initialPage, { silent: true, skipAnimation: true });
    refreshIcons();
    window.setTimeout(refreshIcons, 900);
})();
