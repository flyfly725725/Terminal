<template>
  <header class="sticky top-0 z-50" :style="{ zIndex: 999 }">
    <nav class="bg-white border-gray-200 border-b dark:bg-gray-900">
      <div class="max-w-screen-xl flex flex-wrap items-center justify-between mx-auto p-4">
        <a href="/" class="flex items-center">
          <img :src="blogSettingsStore.blogSettings.logo || '/logo.png'" class="h-8 mr-3 rounded-full" alt="Logo"/>
          <span class="self-center text-2xl font-semibold whitespace-nowrap dark:text-white">
            {{ blogSettingsStore.blogSettings.name || 'Terminal' }}
          </span>
        </a>
        <div class="flex items-center md:order-2">
          <div class="mr-2 hidden md:block">
            <button type="button" @click="clickSearchBtn"
                    class="flex items-center text-sm leading-6 text-slate-400 rounded-md ring-1 ring-slate-900/10 shadow-sm py-1.5 pl-2 pr-3 hover:ring-slate-300 dark:bg-slate-800 dark:highlight-white/5 dark:hover:bg-slate-700">
              <svg class="w-3.5 h-3.5 mr-2 text-gray-500 dark:text-gray-400" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
              </svg>
              <span class="mr-3">搜索文章 ...</span>
              <span class="px-2 py-[1px] flex-none text-xs border text-gray-400 rounded">Ctrl K</span>
            </button>
          </div>

          <div v-if="!isLogined" class="text-gray-900 ml-1 mr-1 hover:text-blue-700 dark:text-white cursor-pointer" @click="router.push('/login')">
            登录
          </div>
          <button v-else id="dropdownDefaultButton" data-dropdown-toggle="dropdown"
                  class="text-white ml-2 focus:ring-4 focus:ring-blue-300 font-medium rounded-full text-sm text-center inline-flex items-center dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800"
                  type="button">
            <img class="w-8 h-8 rounded-full" :src="blogSettingsStore.blogSettings.avatar || '/avatar.png'" alt="user photo">
          </button>

          <div id="dropdown" class="z-10 hidden bg-white divide-y divide-gray-100 rounded-lg shadow dark:bg-gray-700">
            <ul class="py-2 text-sm text-gray-700 dark:text-gray-200" aria-labelledby="dropdownDefaultButton">
              <li>
                <a @click="router.push('/admin')" class="block px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-600 dark:hover:text-white cursor-pointer">
                  进入后台
                </a>
              </li>
              <li>
                <a data-modal-target="popup-modal" data-modal-toggle="popup-modal"
                   class="block px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-600 dark:hover:text-white cursor-pointer">
                  退出登录
                </a>
              </li>
            </ul>
          </div>

          <button data-collapse-toggle="navbar-search" type="button"
                  class="inline-flex items-center p-2 w-10 h-10 justify-center text-sm text-gray-500 rounded-lg md:hidden hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-200 dark:text-gray-400 dark:hover:bg-gray-700 dark:focus:ring-gray-600"
                  aria-controls="navbar-search" aria-expanded="false">
            <span class="sr-only">Open main menu</span>
            <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 17 14">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 1h15M1 7h15M1 13h15"/>
            </svg>
          </button>
        </div>
        <div class="items-center justify-between hidden w-full md:flex md:w-auto md:order-1" id="navbar-search">
          <ul class="flex flex-col p-4 md:p-0 mt-4 font-medium border border-gray-100 rounded-lg bg-gray-50 md:flex-row md:space-x-8 md:mt-0 md:border-0 md:bg-white dark:bg-gray-800 md:dark:bg-gray-900 dark:border-gray-700">
            <li>
              <a @click="router.push('/')" :class="[currPath == '/' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer"
                 aria-current="page">首页</a>
            </li>
            <li>
              <a @click="router.push('/category/list')"
                 :class="[currPath.startsWith('/category') ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer">分类</a>
            </li>
            <li>
              <a @click="router.push('/tag/list')"
                 :class="[currPath.startsWith('/tag') ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 dark:text-white md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer">标签</a>
            </li>
            <li>
              <a @click="router.push('/archive/list')"
                 :class="[currPath == '/archive/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 dark:text-white md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer">归档</a>
            </li>
            <li>
              <a @click="router.push('/wiki/list')"
                 :class="[currPath == '/wiki/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer">知识库</a>
            </li>
            <li>
              <a @click="router.push('/friend/list')"
                 :class="[currPath == '/friend/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent cursor-pointer">友链</a>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <div id="popup-modal" tabindex="-1"
         class="fixed top-0 left-0 right-0 z-50 hidden p-4 overflow-x-hidden overflow-y-auto md:inset-0 h-[calc(100%-1rem)] max-h-full">
      <div class="relative w-full max-w-md max-h-full">
        <div class="relative bg-white rounded-lg shadow dark:bg-gray-700">
          <button type="button" class="absolute top-3 right-2.5 text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ml-auto inline-flex justify-center items-center dark:hover:bg-gray-600 dark:hover:text-white"
                  data-modal-hide="popup-modal">
            <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
            </svg>
          </button>
          <div class="p-6 text-center">
            <svg class="mx-auto mb-4 text-gray-400 w-12 h-12 dark:text-gray-200" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 11V6m0 8h.01M19 10a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z"/>
            </svg>
            <h3 class="mb-5 text-lg font-normal text-gray-500 dark:text-gray-400">是否确定退出登录?</h3>
            <button @click="logout" data-modal-hide="popup-modal" type="button"
                    class="text-white bg-red-600 hover:bg-red-800 focus:ring-4 focus:outline-none focus:ring-red-300 dark:focus:ring-red-800 font-medium rounded-lg text-sm inline-flex items-center px-5 py-2.5 text-center mr-2">
              确定
            </button>
            <button data-modal-hide="popup-modal" type="button"
                    class="text-gray-500 bg-white hover:bg-gray-100 focus:ring-4 focus:outline-none focus:ring-gray-200 rounded-lg border border-gray-200 text-sm font-medium px-5 py-2.5 hover:text-gray-900 focus:z-10 dark:bg-gray-700 dark:text-gray-300 dark:border-gray-500 dark:hover:text-white dark:hover:bg-gray-600 dark:focus:ring-gray-600">
              取消
            </button>
          </div>
        </div>
      </div>
    </div>

    <div id="search-modal" tabindex="-1" aria-hidden="true"
         class="hidden overflow-y-auto overflow-x-hidden fixed top-0 right-0 left-0 z-50 justify-center items-center w-full md:inset-0 h-[calc(100%-1rem)] max-h-full">
      <div class="relative p-4 w-full max-w-2xl max-h-full">
        <div class="relative bg-white rounded-lg shadow dark:bg-gray-700">
          <div class="flex items-center justify-between p-4 md:p-5 border-b rounded-t dark:border-gray-600">
            <div class="w-full mr-2">
              <label for="search" class="mb-2 text-sm font-medium text-gray-900 sr-only dark:text-white">Search</label>
              <div class="relative">
                <div class="absolute inset-y-0 start-0 flex items-center ps-3 pointer-events-none">
                  <svg class="w-4 h-4 text-gray-500 dark:text-gray-400" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
                  </svg>
                </div>
                <input type="search" id="search-input" v-model="searchWord"
                       class="block w-full py-3 ps-10 text-sm text-gray-900 border border-gray-300 rounded-lg bg-gray-50 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-blue-500 dark:focus:border-blue-500"
                       placeholder="请输入关键词搜索..." required>
              </div>
            </div>
            <button type="button" @click="closeSearchModal"
                    class="text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ms-auto inline-flex justify-center items-center dark:hover:bg-gray-600 dark:hover:text-white">
              <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 14">
                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
              </svg>
            </button>
          </div>
          <div class="p-4 md:p-5 space-y-4">
            <div v-if="searchArticles && searchArticles.length > 0">
              <p class="text-base leading-relaxed text-gray-500 dark:text-gray-400">
                共搜索到 {{ total }} 篇相关文章
              </p>
              <ol class="mt-3 divide-y divider-gray-200 dark:divide-gray-700">
                <li v-for="(article, index) in searchArticles" :key="index">
                  <a @click="jumpToArticleDetailPage(article.id)"
                     class="items-center block p-3 sm:flex hover:bg-gray-100 hover:rounded-lg dark:hover:bg-gray-700 cursor-pointer">
                    <img :src="article.cover || '/no-image.png'" class="w-24 h-12 mb-3 mr-3 rounded-lg sm:mb-0">
                    <div class="text-gray-600 dark:text-gray-400">
                      <h2 class="text-base font-normal text-gray-900 dark:text-white" v-html="article.title"></h2>
                      <span class="inline-flex items-center text-xs font-normal text-gray-500 dark:text-gray-400">{{ article.createDate }}</span>
                    </div>
                  </a>
                </li>
              </ol>
              <div class="flex mt-7">
                <a v-if="current > 1" @click="prePage"
                   class="flex items-center justify-center px-3 h-8 me-3 text-xs font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white cursor-pointer">
                  <svg class="w-3 h-3 rtl:rotate-180" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 5H1m0 0 4 4M1 5l4-4"/>
                  </svg>
                </a>
                <a v-if="current < pages" @click="nextPage"
                   class="flex ml-auto items-center justify-center px-3 h-8 text-xs font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white cursor-pointer">
                  <svg class="w-3 h-3 rtl:rotate-180" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 5h12m0 0L9 1m4 4L9 9"/>
                  </svg>
                </a>
              </div>
            </div>
            <div v-else-if="searchWord && searchLoading" class="flex items-center justify-center mb-10">
              <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
            </div>
            <div v-else class="flex items-center justify-center flex-col mb-10">
              <p class="text-gray-600 text-sm">未查询到结果, 换个姿势搜索吧~</p>
            </div>
          </div>
          <div class="p-4 md:p-5 border-t text-xs flex items-center text-gray-400">
            <span class="px-2 py-[1px] flex-none border rounded">Esc</span>
            <span class="text-gray-400 ml-2">关闭</span>
            <span class="ml-auto">基于 Apache Lucene 全文检索引擎开发</span>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useBlogSettingsStore } from '~/stores/blogsettings'
import { useUserStore } from '~/stores/user'
import { getArticleSearchPageList } from '~/composables/useSearch'
import { showMessage } from '~/composables/useUtil'

const router = useRouter()
const route = useRoute()
const currPath = ref(route.path)

const blogSettingsStore = useBlogSettingsStore()
const userStore = useUserStore()

const isLogined = computed(() => {
  return Object.keys(userStore.userInfo).length > 0
})

const searchArticles = ref<any[]>([])
const current = ref(1)
const total = ref(0)
const size = ref(10)
const pages = ref(0)
const searchWord = ref('')
const searchLoading = ref(false)
const searchModal = ref<HTMLDivElement | null>(null)

let searchTimeout: ReturnType<typeof setTimeout> | null = null

watch(searchWord, (newText) => {
  if (searchTimeout) clearTimeout(searchTimeout)
  if (newText && newText.length > 0) {
    searchLoading.value = true
    searchTimeout = setTimeout(() => {
      renderSearchArticles({ current: 1, size: size.value, word: newText })
    }, 300)
  } else {
    searchArticles.value = []
    total.value = 0
  }
})

onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  searchModal.value = document.getElementById('search-modal') as HTMLDivElement
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyDown)
})

const handleKeyDown = (event: KeyboardEvent) => {
  if (event.ctrlKey && event.key === 'k') {
    event.preventDefault()
    showSearchModal()
  }
  if (event.key === 'Escape') {
    closeSearchModal()
  }
}

const showSearchModal = () => {
  if (searchModal.value) {
    searchModal.value.classList.remove('hidden')
    searchModal.value.classList.add('flex')
  }
}

const closeSearchModal = () => {
  if (searchModal.value) {
    searchModal.value.classList.add('hidden')
    searchModal.value.classList.remove('flex')
  }
  searchWord.value = ''
}

const clickSearchBtn = () => {
  showSearchModal()
  nextTick(() => {
    const input = document.getElementById('search-input') as HTMLInputElement
    input?.focus()
  })
}

const logout = () => {
  userStore.logout()
  showMessage('退出登录成功')
  closeSearchModal()
}

const renderSearchArticles = (data: any) => {
  getArticleSearchPageList(data).then((res: any) => {
    if (res.success) {
      searchArticles.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  }).finally(() => {
    searchLoading.value = false
  })
}

const nextPage = () => {
  renderSearchArticles({ current: current.value + 1, size: size.value, word: searchWord.value })
}

const prePage = () => {
  renderSearchArticles({ current: current.value - 1, size: size.value, word: searchWord.value })
}

const jumpToArticleDetailPage = (articleId: number) => {
  closeSearchModal()
  router.push('/article/' + articleId)
}
</script>
