<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-4 gap-10">

      <!-- 左侧：文章内容 -->
      <div class="lg:col-span-3">
        <!-- 文章标题区 -->
        <div class="mb-8">
          <!-- 标签 -->
          <div v-if="article.tags && article.tags.length > 0" class="mb-3">
            <span v-for="(tag, index) in article.tags" :key="index" @click="goTagArticleListPage(tag.id, tag.name)"
                  class="mini-tag mr-2 cursor-pointer"># {{ tag.name }}</span>
          </div>

          <!-- 标题 -->
          <h1 class="text-3xl lg:text-4xl font-bold text-gray-900 dark:text-white mb-4">{{ article.title }}</h1>

          <!-- Meta 信息 -->
          <div class="flex flex-wrap items-center gap-4 text-sm text-gray-400">
            <!-- 发布时间 -->
            <span v-if="article.createTime" class="flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"/></svg>
              {{ article.createTime }}
            </span>
            <!-- 字数 -->
            <span v-if="article.totalWords" class="flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/></svg>
              {{ article.totalWords }} 字
            </span>
            <!-- 阅读时长 -->
            <span v-if="article.readTime" class="flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>
              {{ article.readTime }}
            </span>
            <!-- 分类 -->
            <a v-if="article.categoryName" @click="goCategoryArticleListPage(article.categoryId, article.categoryName)" class="flex items-center gap-1 text-accent hover:underline cursor-pointer">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 7v10a2 2 0 002 2h14a2 2 0 002-2V9a2 2 0 00-2-2h-6l-2-2H5a2 2 0 00-2 2z"/></svg>
              {{ article.categoryName }}
            </a>
            <!-- 阅读量 -->
            <span v-if="article.readNum" class="flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/></svg>
              {{ article.readNum }} 阅读
            </span>
          </div>
        </div>

        <!-- AI 总结 -->
        <div v-if="article.summary" class="card p-5 mb-6">
          <span class="text-accent font-medium text-sm">AI 总结</span>
          <div class="mt-2 text-sm text-gray-600 dark:text-gray-400">{{ article.summary }}</div>
        </div>

        <!-- 文章正文 -->
        <div class="card p-6">
          <div ref="articleContentRef" class="article-body" v-viewer v-html="article.content"></div>

          <!-- 标签 -->
          <div v-if="article.tags && article.tags.length > 0" class="mt-8 pt-6 border-t border-gray-100 dark:border-gray-800">
            <span v-for="(tag, index) in article.tags" :key="index" @click="goTagArticleListPage(tag.id, tag.name)"
                  class="mini-tag mr-2 cursor-pointer"># {{ tag.name }}</span>
          </div>

          <!-- 上下篇导航 -->
          <div class="grid grid-cols-2 gap-4 mt-8 pt-6 border-t border-gray-100 dark:border-gray-800">
            <a v-if="article.preArticle" @click="router.push('/article/' + article.preArticle.articleId)" class="nav-article cursor-pointer">
              <div class="text-xs text-gray-400 mb-1">← 上一篇</div>
              <div class="nav-article-title">{{ article.preArticle.articleTitle }}</div>
            </a>
            <a v-if="article.nextArticle" @click="router.push('/article/' + article.nextArticle.articleId)" class="nav-article cursor-pointer text-right">
              <div class="text-xs text-gray-400 mb-1">下一篇 →</div>
              <div class="nav-article-title">{{ article.nextArticle.articleTitle }}</div>
            </a>
          </div>
        </div>
      </div>

      <!-- 右侧：TOC 目录 -->
      <aside class="hidden lg:block">
        <div class="sticky top-20">
          <Toc></Toc>
        </div>
      </aside>
    </div>
  </main>

  <!-- 返回顶部 -->
  <ScrollToTopButton></ScrollToTopButton>

  <Footer></Footer>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import ScrollToTopButton from '@/layouts/frontend/components/ScrollToTopButton.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import Toc from '@/layouts/frontend/components/Toc.vue'
import { getArticleDetail } from '@/api/frontend/article'
import { nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import hljs from 'highlight.js'
import 'highlight.js/styles/tokyo-night-dark.css'

const route = useRoute()
const router = useRouter()

const article = ref({})

const handleMouseEnter = (event) => {
  let copyBtn = event.target.querySelector('button')
  if (copyBtn) {
    copyBtn.classList.remove('hidden')
    copyBtn.classList.add('block')
  }
}

const handleMouseLeave = (event) => {
  let copyBtn = event.target.querySelector('button')
  if (copyBtn) {
    copyBtn.classList.add('hidden')
  }
}

// 获取文章详情
function refreshArticleDetail(articleId) {
  getArticleDetail(route.params.articleId).then((res) => {
    if (!res.success && res.errorCode == '20010') {
      router.push({ name: 'NotFound' })
      return
    }

    article.value = res.data

    nextTick(() => {
      let highlight = document.querySelectorAll('pre code')
      highlight.forEach((block) => {
        hljs.highlightElement(block)
      })

      let preElements = document.querySelectorAll('pre')
      preElements.forEach(preElement => {
        let firstCode = preElement.querySelector('code')
        if (firstCode) {
          let copyCodeBtn = '<button class="hidden copy-code-btn flex items-center justify-center"><div class="copy-icon"></div></button>'
          firstCode.insertAdjacentHTML('beforebegin', copyCodeBtn)

          let copyBtn = firstCode.previousSibling
          copyBtn.addEventListener('click', () => {
            copyBtn.classList.add('copied')
            copyToClipboard(preElement.textContent)
            setTimeout(() => {
              copyBtn.classList.remove('copied')
            }, 1500)
          })
        }

        preElement.addEventListener('mouseenter', handleMouseEnter)
        preElement.addEventListener('mouseleave', handleMouseLeave)
      })
    })
  })
}

function copyToClipboard(text) {
  const textarea = document.createElement('textarea')
  textarea.value = text
  document.body.appendChild(textarea)
  textarea.select()
  document.execCommand('copy')
  document.body.removeChild(textarea)
}

refreshArticleDetail(route.params.articleId)

const goCategoryArticleListPage = (id, name) => {
  router.push({ path: '/category/article/list', query: { id, name } })
}

const goTagArticleListPage = (id, name) => {
  router.push({ path: '/tag/article/list', query: { id, name } })
}

watch(route, (newRoute) => {
  refreshArticleDetail(newRoute.params.articleId)
})
</script>

<style scoped>
/* 文章正文样式 */
::v-deep(.article-body h2) {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin-top: 36px;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.dark ::v-deep(.article-body h2) {
  color: #e5e5e5;
  border-bottom-color: #222;
}

::v-deep(.article-body h3) {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-top: 28px;
  margin-bottom: 12px;
}
.dark ::v-deep(.article-body h3) { color: #e5e5e5; }

::v-deep(.article-body p) {
  font-size: 15px;
  line-height: 1.85;
  color: #555;
  margin-bottom: 16px;
}
.dark ::v-deep(.article-body p) { color: #aaa; }

::v-deep(.article-body a) {
  color: #10b981;
  text-decoration: none;
  border-bottom: 1px solid transparent;
  transition: border-color 0.2s;
}
::v-deep(.article-body a:hover) {
  border-bottom-color: #10b981;
}

::v-deep(.article-body code:not(pre code)) {
  font-family: 'SF Mono', 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  color: #10b981;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
}
.dark ::v-deep(.article-body code:not(pre code)) {
  background: #1a1a1a;
}

::v-deep(.article-body blockquote) {
  border-left: 3px solid #10b981;
  background: #f0fdf4;
  padding: 12px 16px;
  border-radius: 0 8px 8px 0;
  margin: 16px 0;
  font-style: italic;
  color: #555;
}
.dark ::v-deep(.article-body blockquote) {
  background: rgba(16,185,129,0.05);
  color: #aaa;
}

::v-deep(.article-body ul) {
  padding-left: 2rem;
  margin-bottom: 16px;
}

::v-deep(.article-body ul li) {
  list-style-type: disc;
  padding: 4px 0;
  font-size: 15px;
  color: #555;
}
.dark ::v-deep(.article-body ul li) { color: #aaa; }

::v-deep(.article-body ol) {
  list-style-type: decimal;
  padding-left: 2rem;
  margin-bottom: 16px;
}

::v-deep(.article-body ol li) {
  padding: 4px 0;
  font-size: 15px;
  color: #555;
}
.dark ::v-deep(.article-body ol li) { color: #aaa; }

::v-deep(.article-body img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 16px 0;
}

::v-deep(.article-body table) {
  width: 100%;
  margin-bottom: 16px;
  border-collapse: collapse;
}

::v-deep(.article-body table th),
::v-deep(.article-body table td) {
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
}
.dark ::v-deep(.article-body table th),
.dark ::v-deep(.article-body table td) {
  border-color: #333;
}

::v-deep(.article-body table th) {
  background: #f9fafb;
  font-weight: 600;
}
.dark ::v-deep(.article-body table th) {
  background: #1a1a1a;
}

/* 代码块样式 */
::v-deep(pre) {
  margin: 16px 0;
  background: #1e1e1e;
  border-radius: 10px;
  overflow: hidden;
  position: relative;
}

::v-deep(pre:before) {
  background: #fc625d;
  border-radius: 50%;
  box-shadow: 20px 0 #fdbc40, 40px 0 #35cd4b;
  content: ' ';
  height: 10px;
  margin-top: -19px;
  margin-left: 10px;
  position: absolute;
  width: 10px;
}

::v-deep(pre code.hljs) {
  padding: 14px;
  font-family: 'SF Mono', 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  color: #d4d4d4;
  line-height: 1.6;
}

::v-deep(.copy-code-btn) {
  border-width: 0;
  cursor: pointer;
  position: absolute;
  top: 0.5em;
  right: 0.5em;
  z-index: 5;
  width: 2.5rem;
  height: 2.5rem;
  padding: 0;
  border-radius: 0.5rem;
  opacity: 0;
  transition: opacity .4s;
}

::v-deep(pre:hover .copy-code-btn) {
  opacity: 1;
}

::v-deep(.copy-code-btn:hover) {
  background: #2f3542;
}

::v-deep(.copy-icon) {
  --copy-icon: url("data:image/svg+xml;utf8,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' height='20' width='20' stroke='rgba(128,128,128,1)' stroke-width='2'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2'/%3E%3C/svg%3E");
  background: currentcolor;
  -webkit-mask-image: var(--copy-icon);
  mask-image: var(--copy-icon);
  -webkit-mask-position: 50%;
  mask-position: 50%;
  -webkit-mask-repeat: no-repeat;
  mask-repeat: no-repeat;
  -webkit-mask-size: 1em;
  mask-size: 1em;
  width: 1.25rem;
  height: 1.25rem;
  padding: 0.625rem;
  color: #9e9e9e;
  font-size: 1.25rem;
}

::v-deep(.copied) {
  display: flex;
  background: #2f3542;
}

::v-deep(.copied:after) {
  content: "已复制";
  position: absolute;
  top: 0;
  right: calc(100% + .25rem);
  display: block;
  height: 2.5rem;
  padding: .625rem;
  border-radius: .5rem;
  background: #2f3542;
  color: #9e9e9e;
  font-weight: 500;
  line-height: 1.25rem;
  white-space: nowrap;
  font-size: 14px;
}

::v-deep(.copied .copy-icon) {
  --copied-icon: url("data:image/svg+xml;utf8,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' height='20' width='20' stroke='rgba(128,128,128,1)' stroke-width='2'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2m-6 9 2 2 4-4'/%3E%3C/svg%3E");
  -webkit-mask-image: var(--copied-icon);
  mask-image: var(--copied-icon);
}
</style>
