<template>
  <div>
    <div class="bg-white dark:bg-gray-900">
      <div class="max-w-screen-xl flex flex-col flex-wrap mx-auto px-4 md:px-4 pb-4 pt-2">
        <div v-if="article.tags && article.tags.length > 0" class="mb-2">
          <span @click="goTagArticleListPage(tag.id, tag.name)" v-for="(tag, index) in article.tags" :key="index"
                class="inline-block mb-1 cursor-pointer bg-green-100 text-green-800 text-sm font-medium me-2
              px-2.5 py-0.5 rounded-md hover:bg-green-200 hover:text-green-900
              dark:bg-green-900 dark:hover:bg-green-950 dark:text-green-300">
              # {{ tag.name }}
          </span>
        </div>

        <h1 class="font-bold text-4xl md:text-5xl mb-4 text-gray-900 dark:text-white">{{ article.title }}</h1>

        <div class="flex gap-3 md:gap-6 text-gray-400 items-center text-sm">
          <div class="flex items-center">
            <svg class="w-4 h-4 mr-1 icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
              <path d="M682.666667 85.333333l213.333333 213.333334v597.674666a42.368 42.368 0 0 1-42.368 42.325334H170.368A42.666667 42.666667 0 0 1 128 896.341333V127.658667C128 104.277333 146.986667 85.333333 170.368 85.333333H682.666667z" fill="#8a8a8a"></path>
            </svg>
            {{ article.totalWords }}
          </div>

          <div class="hidden md:flex items-center">
            <svg class="w-4 h-4 mr-1.5 icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
              <path d="M513 33.22c-265.1 0-480 214.9-480 480s214.9 480 480 480 480-214.9 480-480-214.9-480-480-480z" fill="#8a8a8a"></path>
            </svg>
            {{ article.readTime }}
          </div>

          <div class="flex items-center">
            <svg class="w-[18px] h-[18px] mr-1 icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
              <path d="M725.333333 170.666667h74.709334C864.853333 170.666667 917.333333 223.189333 917.333333 288.096V799.893333C917.333333 864.757333 864.832 917.333333 800.042667 917.333333H223.957333C159.146667 917.333333 106.666667 864.810667 106.666667 799.904V288.106667C106.666667 223.242667 159.168 170.666667 223.957333 170.666667H298.666667v-32a32 32 0 0 1 64 0v32h298.666666v-32a32 32 0 0 1 64 0v32z" fill="#8a8a8a"></path>
            </svg>
            {{ article.createTime }}
          </div>

          <div class="flex items-center">
            <svg class="w-4 h-4 mr-1.5 icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg">
              <path d="M512 87.806c-234.721 0-424.194 189.474-424.194 424.194s189.474 424.194 424.194 424.194 424.194-189.474 424.194-424.194-189.474-424.194-424.194-424.194z" fill="#8a8a8a"></path>
            </svg>
            {{ article.readNum }}
          </div>
        </div>
      </div>
    </div>

    <main class="container max-w-screen-xl mx-auto p-4 px-6">
      <div class="grid grid-cols-4 gap-7">
        <div class="col-span-4 md:col-span-3 mb-3">
          <div class="w-full p-5 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
            <span class="text-red-700 font-medium">AI总结：</span>
            <div class="mt-2 text-gray-700 dark:text-gray-300 text-sm">
              {{ article.summary }}
            </div>
          </div>

          <div class="w-full p-5 mb-3 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
            <div ref="articleContentRef" class="mt-5 article-content" v-viewer v-html="article.content"></div>

            <div v-if="article.tags && article.tags.length > 0" class="mb-5">
              <span @click="goTagArticleListPage(tag.id, tag.name)" v-for="(tag, index) in article.tags" :key="index"
                    class="inline-block mb-1 cursor-pointer bg-green-100 text-green-800 text-sm font-medium me-2
                  px-2.5 py-0.5 rounded-md hover:bg-green-200 hover:text-green-900
                  dark:bg-green-900 dark:hover:bg-green-950 dark:text-green-300">
                  # {{ tag.name }}
              </span>
            </div>

            <nav class="flex flex-row mt-7">
              <div class="basis-1/2">
                <a v-if="article.preArticle" @click="router.push('/article/' + article.preArticle.articleId)"
                   class="cursor-pointer flex flex-col h-full p-4 mr-3 text-base font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:border-blue-500 hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white">
                  <div>
                    <svg class="inline w-3.5 h-3.5 mr-2 mb-1" aria-hidden="true"
                         xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                      <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                            stroke-width="2" d="M13 5H1m0 0 4 4M1 5l4-4"></path>
                    </svg>
                    上一篇
                  </div>
                  <div>{{ article.preArticle.articleTitle }}</div>
                </a>
              </div>

              <div class="basis-1/2">
                <a v-if="article.nextArticle" @click="router.push('/article/' + article.nextArticle.articleId)"
                   class="cursor-pointer flex flex-col h-full text-right p-4 text-base font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:border-blue-500 hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white">
                  <div>
                    下一篇
                    <svg class="inline w-3.5 h-3.5 ml-2 mb-1" aria-hidden="true"
                         xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                      <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                            stroke-width="2" d="M1 5h12m0 0L9 1m4 4L9 9"></path>
                    </svg>
                  </div>
                  <div>{{ article.nextArticle.articleTitle }}</div>
                </a>
              </div>
            </nav>
          </div>
        </div>

        <aside class="col-span-4 md:col-span-1">
          <div>
            <UserInfoCard></UserInfoCard>
            <CategoryListCard></CategoryListCard>
            <TagListCard></TagListCard>
          </div>
          <Toc></Toc>
        </aside>
      </div>
    </main>

    <ScrollToTopButton></ScrollToTopButton>
  </div>
</template>

<script setup lang="ts">
import UserInfoCard from '~/components/UserInfoCard.vue'
import TagListCard from '~/components/TagListCard.vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import ScrollToTopButton from '~/components/ScrollToTopButton.vue'
import Toc from '~/components/Toc.vue'
import { getArticleDetail } from '~/composables/useArticle'
import hljs from 'highlight.js'
import 'highlight.js/styles/tokyo-night-dark.css'

const route = useRoute()
const router = useRouter()

const article = ref<any>({})
const articleContentRef = ref<HTMLElement | null>(null)

const refreshArticleDetail = (articleId: number) => {
  getArticleDetail(articleId).then((res: any) => {
    if (!res.success && res.errorCode == '20010') {
      router.push({ name: 'NotFound' })
      return
    }

    article.value = res.data

    nextTick(() => {
      const highlight = document.querySelectorAll('pre code')
      highlight.forEach((block) => {
        hljs.highlightElement(block as HTMLElement)
      })

      const preElements = document.querySelectorAll('pre')
      preElements.forEach(preElement => {
        const firstCode = preElement.querySelector('code')
        if (firstCode) {
          const copyCodeBtn = '<button class="hidden copy-code-btn flex items-center justify-center"><div class="copy-icon"></div></button>'
          firstCode.insertAdjacentHTML('beforebegin', copyCodeBtn)

          const copyBtn = firstCode.previousSibling
          if (copyBtn && copyBtn instanceof HTMLElement) {
            copyBtn.addEventListener('click', () => {
              copyBtn.classList.add('copied')
              copyToClipboard(preElement.textContent || '')
              setTimeout(() => {
                copyBtn.classList.remove('copied')
              }, 1500)
            })
          }
        }

        preElement.addEventListener('mouseenter', handleMouseEnter)
        preElement.addEventListener('mouseleave', handleMouseLeave)
      })
    })
  })
}

const handleMouseEnter = (event: Event) => {
  const target = event.target as HTMLElement
  const copyBtn = target.querySelector('button')
  if (copyBtn) {
    copyBtn.classList.remove('hidden')
    copyBtn.classList.add('block')
  }
}

const handleMouseLeave = (event: Event) => {
  const target = event.target as HTMLElement
  const copyBtn = target.querySelector('button')
  if (copyBtn) {
    copyBtn.classList.add('hidden')
  }
}

const copyToClipboard = (text: string) => {
  const textarea = document.createElement('textarea')
  textarea.value = text
  document.body.appendChild(textarea)
  textarea.select()
  document.execCommand('copy')
  document.body.removeChild(textarea)
}

const goCategoryArticleListPage = (id: number, name: string) => {
  router.push({ path: '/category/article/list', query: { id: String(id), name } })
}

const goTagArticleListPage = (id: number, name: string) => {
  router.push({ path: '/tag/article/list', query: { id: String(id), name } })
}

watch(() => route.params.articleId, (newId) => {
  if (newId) {
    refreshArticleDetail(Number(newId))
  }
}, { immediate: true })

useSeoMeta({
  title: () => article.value.title,
  description: () => article.value.summary,
  ogTitle: () => article.value.title,
  ogDescription: () => article.value.summary,
  ogImage: () => article.value.cover
})
</script>

<style scoped>
.article-content h1,
.article-content h2,
.article-content h3,
.article-content h4,
.article-content h5,
.article-content h6 {
  color: #292525;
  line-height: 150%;
  font-family: PingFang SC, Helvetica Neue, Helvetica, Hiragino Sans GB, Microsoft YaHei, Arial, sans-serif;
}

:deep(.article-content h2) {
  line-height: 1.5;
  font-weight: 700;
  font-size: 24px;
  margin-top: 40px;
  margin-bottom: 26px;
  line-height: 140%;
  border-bottom: 1px solid rgb(241 245 249);
  padding-bottom: 15px;
}

:deep(.article-content h3) {
  font-size: 20px;
  margin-top: 40px;
  margin-bottom: 16px;
  font-weight: 600;
}

:deep(.article-content p) {
  letter-spacing: .3px;
  margin: 0 0 20px;
  line-height: 30px;
  color: #4c4e4d;
  font-weight: 400;
  word-break: normal;
  word-wrap: break-word;
  font-family: -apple-system, BlinkMacSystemFont, PingFang SC, Hiragino Sans GB, Microsoft yahei, Arial, sans-serif;
}

:deep(.article-content blockquote) {
  border-left: 2.3px solid rgb(52, 152, 219);
  quotes: none;
  background: rgb(236, 240, 241);
  color: #777;
  font-size: 16px;
  margin-bottom: 20px;
  padding: 24px;
}

:deep(.article-content blockquote p:last-child) {
  margin-bottom: 0;
}

:deep(.article-content a) {
  color: #167bc2;
}

:deep(.article-content a:hover) {
  text-decoration: underline;
}

:deep(.article-content ul) {
  padding-left: 2rem;
  margin-bottom: 20px;
}

:deep(.article-content ul li) {
  list-style-type: disc;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 16px;
  color: #4c4e4d;
}

:deep(.article-content img) {
  max-width: 100%;
  overflow: hidden;
  display: block;
  margin: 0 auto;
  border-radius: 8px;
}

:deep(.article-content img:hover) {
  box-shadow: 2px 2px 10px 0 rgba(0, 0, 0, .15);
}

:deep(.article-content pre) {
  margin-bottom: 20px;
  padding-top: 30px;
  background: #21252b;
  border-radius: 6px;
  position: relative;
}

:deep(.copy-code-btn) {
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
  opacity: 1
}

:deep(.copied) {
  display: flex;
  background: #2f3542;
}
</style>
