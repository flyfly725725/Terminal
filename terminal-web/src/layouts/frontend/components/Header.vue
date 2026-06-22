<template>
  <header class="sticky top-0 z-100"
          :style="{ zIndex: 999 }">
    <nav class="bg-white border-gray-200 border-b dark:bg-gray-900 dark:border-gray-700">
      <div class="max-w-screen-xl flex flex-wrap items-center justify-between mx-auto p-4">
        <!-- 博客 LOGO 、博客名称 -->
        <a href="/blog/" class="flex items-center">
          <img :src="blogSettingsStore.blogSettings.logo" class="h-8 mr-3 rounded-full" alt="Flowbite Logo"/>
          <span class="self-center text-2xl font-semibold whitespace-nowrap dark:text-white">{{
              blogSettingsStore.blogSettings.name
            }}</span>
        </a>
        <div class="flex items-center md:order-2">
          <button type="button" data-collapse-toggle="navbar-search" aria-controls="navbar-search"
                  aria-expanded="false"
                  class="md:hidden text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700 focus:outline-none focus:ring-4 focus:ring-gray-200 dark:focus:ring-gray-700 rounded-lg text-sm p-2.5 mr-1">
            <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
                 viewBox="0 0 20 20">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
            </svg>
            <span class="sr-only">Search</span>
          </button>
          <div class="ml-1 mr-4" aria-label="切换深色模式">
            <label for="switch" class="switch ml-auto mt-4 mr-4">
              <input id="switch" type="checkbox" v-model="isLight" @click="toggleDark()"/>
              <span class="slider"></span>
              <span class="decoration"></span>
            </label>
          </div>
          <div class="relative hidden mr-2 md:block">
            <!-- 搜索框 -->
            <button type="button" @click="clickSearchBtn"
                    class="mr-2 hidden outline-none md:flex items-center text-sm leading-6 text-slate-400 rounded-md ring-1 ring-slate-900/10 shadow-sm py-1.5 pl-2 pr-3 hover:ring-slate-300 dark:bg-slate-800 dark:highlight-white/5 dark:hover:bg-slate-700">
              <svg class="w-3.5 h-3.5 mr-2 text-gray-500 dark:text-gray-400" aria-hidden="true"
                   xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
              </svg>
              <span class="mr-3">搜索文章 ...</span>
              <span class="px-2 py-[1px] flex-none text-xs border text-gray-400 rounded">Ctrl K</span>
            </button>
          </div>

          <!-- 登录 -->
          <div class="text-gray-900 ml-1 mr-1 hover:text-blue-700 dark:text-white cursor-pointer" v-if="!isLogined"
               @click="$router.push('/login')">登录
          </div>
          <!-- 已经登录，展示用户头像 -->
          <button id="dropdownDefaultButton" data-dropdown-toggle="dropdown" v-else
                  class="text-white ml-2 focus:ring-4 focus:ring-blue-300 font-medium rounded-full text-sm text-center inline-flex items-center dark:bg-blue-600 dark:hover:bg-blue-700 dark:focus:ring-blue-800"
                  type="button">
            <!-- 用户登录头像 -->
            <img class="w-8 h-8 rounded-full" :src="blogSettingsStore.blogSettings.avatar" alt="user photo">
          </button>

          <!-- Dropdown menu -->
          <div id="dropdown"
               class="z-10 hidden bg-white divide-y divide-gray-100 rounded-lg shadow dark:bg-gray-700">
            <ul class="py-2 text-sm text-gray-700 dark:text-gray-200" aria-labelledby="dropdownDefaultButton">
              <li>
                <a @click="router.push('/admin/index')"
                   class="block px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-600 dark:hover:text-white cursor-pointer">
                  <svg class="inline w-3 h-3 mb-[2px] mr-1 text-gray-700 dark:text-white"
                       aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
                       viewBox="0 0 20 20">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                          stroke-width="2"
                          d="M10 14v4m-4 1h8M1 10h18M2 1h16a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1Z"/>
                  </svg>
                  进入后台
                </a>
              </li>
              <li>
                <a data-modal-target="popup-modal" data-modal-toggle="popup-modal"
                   class="block px-4 py-2 hover:bg-gray-100 dark:hover:bg-gray-600 dark:hover:text-white cursor-pointer">
                  <svg class="inline w-3 h-3 mb-[2px] mr-1 text-gray-700 dark:text-white"
                       aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
                       viewBox="0 0 16 16">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                          stroke-width="2"
                          d="M4 8h11m0 0-4-4m4 4-4 4m-5 3H3a2 2 0 0 1-2-2V3a2 2 0 0 1 2-2h3"/>
                  </svg>
                  退出登录
                </a>
              </li>
            </ul>
          </div>


          <button data-collapse-toggle="navbar-search" type="button"
                  class="inline-flex items-center p-2 w-10 h-10 justify-center text-sm text-gray-500 rounded-lg md:hidden hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-200 dark:text-gray-400 dark:hover:bg-gray-700 dark:focus:ring-gray-600"
                  aria-controls="navbar-search" aria-expanded="false">
            <span class="sr-only">Open main menu</span>
            <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
                 viewBox="0 0 17 14">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M1 1h15M1 7h15M1 13h15"/>
            </svg>
          </button>
        </div>
        <div class="items-center justify-between hidden w-full md:flex md:w-auto md:order-1" id="navbar-search">
          <!-- 移动端搜索框 -->
          <button type="button" @click="clickSearchBtn"
                  class="relative mt-3 flex w-full md:hidden items-center text-sm leading-6 text-slate-400 rounded-md
                         ring-1 ring-slate-900/10 shadow-sm py-1.5 pl-2 pr-3 hover:ring-slate-300 dark:bg-slate-800
                         dark:highlight-white/5 dark:hover:bg-slate-700 dark:hover:ring-slate-700">
            <svg class="w-3.5 h-3.5 mr-2 text-gray-500 dark:text-gray-400" aria-hidden="true"
                 xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z" />
            </svg>
            <span class="mr-3 grow text-left">搜索文章 ...</span>
            <span class="px-2 py-[1px] flex-none text-xs border text-gray-400 rounded dark:border-gray-600">Ctrl K</span>
          </button>


          <ul
              class="flex flex-col p-4 md:p-0 mt-4 font-medium border border-gray-100 rounded-lg bg-gray-50 md:flex-row md:space-x-8 md:mt-0 md:border-0 md:bg-white dark:bg-gray-800 md:dark:bg-gray-900 dark:border-gray-700">
            <li>
              <a @click="router.push('/')" :class="[currPath == '/' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:bg-transparent md:p-0 md:dark:text-sky-500 cursor-pointer"
                 aria-current="page">首页</a>
            </li>
            <li>
              <a @click="router.push('/category/list')"
                 :class="[currPath.startsWith('/category') ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:text-white dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">分类</a>
            </li>
            <li>
              <a @click="router.push('/tag/list')"
                 :class="[currPath.startsWith('/tag') ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 dark:text-white md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">标签</a>
            </li>
            <li>
              <a @click="router.push('/archive/list')"
                 :class="[currPath == '/archive/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900']"
                 class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 dark:text-white md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">归档</a>
            </li>
            <li>
              <a @click="router.push('/wiki/list')"
                :class="[currPath == '/wiki/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">知识库</a>
            </li>
            <li>
              <a @click="router.push('/friend/list')"
                :class="[currPath == '/friend/list' ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                class="block py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">友链</a>
            </li>
            <li class="relative group hidden md:block">
              <a :class="[isMoreActive ? 'text-sky-600 md:border-b-2 md:border-sky-600 dark:text-sky-500 dark:md:border-sky-600' : 'text-gray-900 dark:text-white']"
                 class="flex items-center py-2 pl-3 pr-4 rounded md:rounded-none hover:bg-gray-100 md:hover:bg-transparent md:hover:text-sky-600 md:p-0 md:dark:hover:text-sky-500 dark:hover:bg-gray-700 dark:hover:text-white md:dark:hover:bg-transparent dark:border-gray-700 cursor-pointer">
                更多
                <svg class="w-3 h-3 ml-1" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 10 6">
                  <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m1 1 4 4 4-4" />
                </svg>
              </a>
              <div class="absolute left-0 top-full hidden min-w-[140px] pt-3 group-hover:block">
                <div class="overflow-hidden rounded-lg border border-gray-100 bg-white shadow-lg dark:border-gray-700 dark:bg-gray-800">
                  <a @click="router.push('/memory/list')"
                     class="block px-4 py-3 text-sm text-gray-700 hover:bg-gray-50 hover:text-sky-600 dark:text-gray-200 dark:hover:bg-gray-700 cursor-pointer">
                    人间碎记
                  </a>
                  <a @click="router.push('/memory-food/list')"
                     class="block px-4 py-3 text-sm text-gray-700 hover:bg-gray-50 hover:text-sky-600 dark:text-gray-200 dark:hover:bg-gray-700 cursor-pointer">
                    厨神记
                  </a>
                </div>
              </div>
            </li>
            <li class="md:hidden">
              <a @click="router.push('/memory/list')"
                 :class="[currPath == '/memory/list' ? 'text-sky-600 dark:text-sky-500' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer">人间碎记</a>
            </li>
            <li class="md:hidden">
              <a @click="router.push('/memory-food/list')"
                 :class="[currPath == '/memory-food/list' ? 'text-sky-600 dark:text-sky-500' : 'text-gray-900 dark:text-white']"
                 class="block py-2 pl-3 pr-4 rounded hover:bg-gray-100 dark:hover:bg-gray-700 cursor-pointer">厨神记</a>
            </li>
          </ul>

        </div>
      </div>
    </nav>
  </header>

  <!-- 退出登录 -->
  <div id="popup-modal" tabindex="-1"
       class="fixed top-0 left-0 right-0 z-50 hidden p-4 overflow-x-hidden overflow-y-auto md:inset-0 h-[calc(100%-1rem)] max-h-full">
    <div class="relative w-full max-w-md max-h-full">
      <div class="relative bg-white rounded-lg shadow dark:bg-gray-700">
        <button type="button"
                class="absolute top-3 right-2.5 text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ml-auto inline-flex justify-center items-center dark:hover:bg-gray-600 dark:hover:text-white"
                data-modal-hide="popup-modal">
          <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
               viewBox="0 0 14 14">
            <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
          </svg>
          <span class="sr-only">Close modal</span>
        </button>
        <div class="p-6 text-center">
          <svg class="mx-auto mb-4 text-gray-400 w-12 h-12 dark:text-gray-200" aria-hidden="true"
               xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
            <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M10 11V6m0 8h.01M19 10a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z"/>
          </svg>
          <h3 class="mb-5 text-lg font-normal text-gray-500 dark:text-gray-400">是否确定退出登录?
          </h3>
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

  <!-- 站内搜索 -->
  <div id="search-modal" tabindex="-1" aria-hidden="true"
       class="hidden overflow-y-auto overflow-x-hidden fixed top-0 right-0 left-0 z-50 justify-center items-center w-full md:inset-0 h-[calc(100%-1rem)] max-h-full">
    <div class="relative p-4 w-full max-w-2xl max-h-full">
      <!-- Modal content -->
      <div class="relative bg-white rounded-lg shadow dark:bg-gray-700">
        <!-- Modal header -->
        <div class="flex items-center justify-between p-4 md:p-5 border-b rounded-t dark:border-gray-600">
          <form class="w-full mr-2">
            <label for="search" class="mb-2 text-sm font-medium text-gray-900 sr-only dark:text-white">Search</label>
            <div class="relative">
              <div class="absolute inset-y-0 start-0 flex items-center ps-3 pointer-events-none">
                <svg class="w-4 h-4 text-gray-500 dark:text-gray-400" aria-hidden="true"
                     xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                  <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="m19 19-4-4m0-7A7 7 0 1 1 1 8a7 7 0 0 1 14 0Z"/>
                </svg>
              </div>
              <input type="search" ref="searchInputRef" id="search-input" v-model="searchWord"
                     class="block w-full py-3 ps-10 text-sm text-gray-900 border border-gray-300 rounded-lg bg-gray-50 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white dark:focus:ring-blue-500 dark:focus:border-blue-500"
                     placeholder="请输入关键词搜索..." required>
            </div>
          </form>

          <button type="button" @click="searchModal.hide()"
                  class="text-gray-400 bg-transparent hover:bg-gray-200 hover:text-gray-900 rounded-lg text-sm w-8 h-8 ms-auto inline-flex justify-center items-center dark:hover:bg-gray-600 dark:hover:text-white">
            <svg class="w-3 h-3" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none"
                 viewBox="0 0 14 14">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="m1 1 6 6m0 0 6 6M7 7l6-6M7 7l-6 6"/>
            </svg>
            <span class="sr-only">Close modal</span>
          </button>
        </div>
        <!-- Modal body -->
        <div class="p-4 md:p-5 space-y-4">
          <div v-if="searchArticles && searchArticles.length > 0" >
            <p class="text-base leading-relaxed text-gray-500 dark:text-gray-400">
              共搜索到 {{ total }} 篇相关文章
            </p>
            <ol class="mt-3 divide-y divider-gray-200 dark:divide-gray-700">
              <li v-for="(article, index) in searchArticles" :key="index">
              <a  @click="jumpToArticleDetailPage(article.id)"
                  class="items-center block p-3 sm:flex hover:bg-gray-100 hover:rounded-lg dark:hover:bg-gray-700 cursor-pointer">
                <img
                  class="w-24 h-12 mb-3 mr-3 rounded-lg sm:mb-0"
                  :src="article.cover || defaultImage">
                <div class="text-gray-600 dark:text-gray-400">
                  <h2 class="text-base font-normal text-gray-900 dark:text-white" v-html="article.title"></h2><span
                    class="inline-flex items-center text-xs font-normal text-gray-500 dark:text-gray-400"><svg
                    class="inline w-2.5 h-2.5 mr-2 text-gray-400 dark:text-white" aria-hidden="true"
                    xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                                            <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                                                  stroke-width="2"
                                                  d="M5 1v3m5-3v3m5-3v3M1 7h18M5 11h10M2 3h16a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z">
                                            </path>
                                        </svg>{{ article.createDate }}</span>
                </div>
              </a></li>
            </ol>

            <!-- 分页 -->
            <div class="flex mt-7">
              <a v-if="current > 1" @click="prePage"
                 class="flex items-center justify-center px-3 h-8 me-3 text-xs font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white">
                <svg class="w-3 h-3 rtl:rotate-180" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                  <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 5H1m0 0 4 4M1 5l4-4"/>
                </svg>
              </a>

              <a v-if="current < pages" @click="nextPage" class="flex ml-auto items-center justify-center px-3 h-8 text-xs font-medium text-gray-500 bg-white border border-gray-300 rounded-lg hover:bg-gray-100 hover:text-gray-700 dark:bg-gray-800 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white">
                <svg class="w-3 h-3 rtl:rotate-180" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 14 10">
                  <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M1 5h12m0 0L9 1m4 4L9 9"/>
                </svg>
              </a>
            </div>
          </div>
          <!-- 未搜索到结果提示 -->
          <div v-else class="flex items-center justify-center flex-col mb-10">
            <svg class="w-50 h-50" height="200" node-id="1" sillyvg="true" template-height="1000" template-width="1287"
                 version="1.1" viewBox="0 0 1024 1024" width="1024" xmlns="http://www.w3.org/2000/svg"
                 xmlns:xlink="http://www.w3.org/1999/xlink">
              <defs node-id="113">
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-2" node-id="8" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0" stop-color="#72a0e8"/>
                  <stop offset="0.9939955" stop-color="#3981f7"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-3" node-id="11" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0.0127618965" stop-color="#b7d2ff"/>
                  <stop offset="1" stop-color="#93bbff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-4" node-id="14" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0" stop-color="#72a0e8"/>
                  <stop offset="0.9939955" stop-color="#3981f7"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-5" node-id="17" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0.0127618965" stop-color="#b7d2ff"/>
                  <stop offset="1" stop-color="#93bbff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-6" node-id="20" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0" stop-color="#72a0e8"/>
                  <stop offset="0.9939955" stop-color="#3981f7"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-7" node-id="23" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0.0127618965" stop-color="#b7d2ff"/>
                  <stop offset="1" stop-color="#93bbff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-8" node-id="26" spreadMethod="pad"
                                x1="0.885747" x2="0.23795347" y1="0.08083513" y2="1">
                  <stop offset="0" stop-color="#5b98fc"/>
                  <stop offset="1" stop-color="#3f78d6"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-9" node-id="29" spreadMethod="pad"
                                x1="0.6515587" x2="0.098014124" y1="0.039272975" y2="0.8769299">
                  <stop offset="0" stop-color="#e4edff"/>
                  <stop offset="0.12015133" stop-color="#afcdff"/>
                  <stop offset="1" stop-color="#4185f5"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-10" node-id="33" spreadMethod="pad"
                                x1="0.66344416" x2="0.3207079" y1="0.2440261" y2="0.9221393">
                  <stop offset="0" stop-color="#e7f1ff"/>
                  <stop offset="1" stop-color="#80b0ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-11" node-id="36" spreadMethod="pad"
                                x1="1" x2="0" y1="0.5" y2="0.0021087301">
                  <stop offset="0" stop-color="#b5d0fc"/>
                  <stop offset="1" stop-color="#ffffff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-12" node-id="39" spreadMethod="pad"
                                x1="1" x2="0.0035152836" y1="0.5" y2="0.003858959">
                  <stop offset="0" stop-color="#bacfff"/>
                  <stop offset="1" stop-color="#f8faff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-13" node-id="42" spreadMethod="pad"
                                x1="1" x2="0" y1="0.5" y2="0.0021087301">
                  <stop offset="0.009151005" stop-color="#deeaff"/>
                  <stop offset="1" stop-color="#e6faff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-14" node-id="45" spreadMethod="pad"
                                x1="1" x2="0" y1="0.5" y2="0.0021087301">
                  <stop offset="0" stop-color="#e3ebff"/>
                  <stop offset="1" stop-color="#ecf4ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-15" node-id="48" spreadMethod="pad"
                                x1="1" x2="0" y1="0.5" y2="0.0021087301">
                  <stop offset="0" stop-color="#d2e3ff"/>
                  <stop offset="1" stop-color="#eaf2ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-16" node-id="51" spreadMethod="pad"
                                x1="0.9947409" x2="0.20429292" y1="0.40105098" y2="0.5">
                  <stop offset="0" stop-color="#a3c5ff" stop-opacity="0"/>
                  <stop offset="1" stop-color="#b5d1ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-17" node-id="54" spreadMethod="pad"
                                x1="0.39554292" x2="0.68231016" y1="0.52372897" y2="0.6610033">
                  <stop offset="0" stop-color="#afcdff"/>
                  <stop offset="1" stop-color="#6da4ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-18" node-id="57" spreadMethod="pad"
                                x1="0.37670922" x2="0.6129694" y1="0.52541095" y2="0.63841015">
                  <stop offset="0" stop-color="#9fc3ff"/>
                  <stop offset="1" stop-color="#498eff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-19" node-id="60" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0" stop-color="#dfebff"/>
                  <stop offset="0.9898093" stop-color="#9fc3ff"/>
                </linearGradient>
                <linearGradient gradientUnits="objectBoundingBox" id="linearGradient-20" node-id="63" spreadMethod="pad"
                                x1="0.5" x2="0.5" y1="0" y2="1">
                  <stop offset="0" stop-color="#f2f5fe"/>
                  <stop offset="1" stop-color="#e5efff"/>
                </linearGradient>
                <radialGradient cx="0.5" cy="0.024677966" fx="0.5" fy="0.024677966" gradientUnits="objectBoundingBox"
                                id="radialGradient-1" node-id="5" r="0.70727026" rev="3" spreadMethod="pad">
                  <stop offset="0" stop-color="#0052d9" stop-opacity="0.15156181"/>
                  <stop offset="1" stop-color="#0052d9" stop-opacity="0"/>
                </radialGradient>
                <radialGradient cx="0.24042307" cy="0.5" fx="0.24042307" fy="0.5" gradientUnits="objectBoundingBox"
                                id="radialGradient1" node-id="237" r="0.66169447" rev="2" spreadMethod="pad">
                  <stop offset="0" stop-color="#f2f7ff"/>
                  <stop offset="1" stop-color="#99c0ff"/>
                </radialGradient>
                <radialGradient cx="0.24042307" cy="0.5" fx="0.24042307" fy="0.5" gradientUnits="objectBoundingBox"
                                id="radialGradient-21" node-id="66" r="0.66169447" rev="1" spreadMethod="pad">
                  <stop offset="0" stop-color="#f2f7ff"/>
                  <stop offset="1" stop-color="#99c0ff"/>
                </radialGradient>
              </defs>
              <g node-id="318">
                <path
                    d="M 932.63 719.00 C 932.63 793.00 888.32 863.96 809.43 916.28 C 730.55 968.61 623.56 998.00 512.00 998.00 C 400.44 998.00 293.45 968.61 214.57 916.28 C 135.68 863.96 91.37 793.00 91.37 719.00 C 91.37 645.00 135.68 574.04 214.57 521.72 C 293.45 469.39 400.44 440.00 512.00 440.00 C 623.56 440.00 730.55 469.39 809.43 521.72 C 888.32 574.04 932.63 645.00 932.63 719.00 Z"
                    fill="url(#radialGradient-1)" fill-rule="nonzero" group-id="1" id="椭圆形" node-id="71"
                    stroke="none" target-height="558" target-width="841.2661" target-x="91.366974" target-y="440"/>
                <g node-id="319">
                  <path
                      d="M 229.77 537.00 C 229.77 537.00 229.77 537.00 229.77 537.00 L 240.15 537.00 C 240.15 537.00 240.15 537.00 240.15 537.00 L 240.15 591.67 C 240.15 594.61 237.83 597.00 234.96 597.00 L 234.96 597.00 C 232.09 597.00 229.77 594.61 229.77 591.67 L 229.77 537.00 Z"
                      fill="#3f78d6" fill-rule="nonzero" group-id="1,2" node-id="255" stroke="none" target-height="60"
                      target-width="10.384613" target-x="229.76923" target-y="537"/>
                  <path d="M 229.77 507.00 L 254.00 570.33 L 229.77 587.00 Z" fill="url(#linearGradient-2)"
                        fill-rule="evenodd" group-id="1,2" node-id="257" stroke="none" target-height="80"
                        target-width="24.230774" target-x="229.76923" target-y="507"/>
                  <g node-id="323">
                    <path d="M 229.77 507.00 L 209.00 577.00 L 229.77 587.00 Z" fill="url(#linearGradient-3)"
                          fill-rule="evenodd" group-id="1,2,6" node-id="261" stroke="none" target-height="80"
                          target-width="20.769226" target-x="209" target-y="507"/>
                  </g>
                </g>
                <g node-id="320">
                  <path
                      d="M 807.00 495.00 C 807.00 495.00 807.00 495.00 807.00 495.00 L 815.00 495.00 C 815.00 495.00 815.00 495.00 815.00 495.00 L 815.00 537.82 C 815.00 540.13 813.21 542.00 811.00 542.00 L 811.00 542.00 C 808.79 542.00 807.00 540.13 807.00 537.82 L 807.00 495.00 Z"
                      fill="#3f78d6" fill-rule="nonzero" group-id="1,3" id="路径" node-id="78" stroke="none"
                      target-height="47" target-width="8" target-x="807.0001" target-y="495"/>
                  <path d="M 807.00 472.00 L 826.00 521.08 L 807.00 534.00 Z" fill="url(#linearGradient-4)"
                        fill-rule="evenodd" group-id="1,3" id="路径" node-id="79" stroke="none" target-height="62"
                        target-width="19" target-x="807.0001" target-y="472"/>
                  <g node-id="324">
                    <path d="M 807.00 472.00 L 791.00 526.25 L 807.00 534.00 Z" fill="url(#linearGradient-5)"
                          fill-rule="evenodd" group-id="1,3,7" id="路径" node-id="81" stroke="none" target-height="62"
                          target-width="16" target-x="791.0001" target-y="472"/>
                  </g>
                </g>
                <g node-id="321">
                  <path
                      d="M 281.00 463.00 C 281.00 463.00 281.00 463.00 281.00 463.00 L 289.00 463.00 C 289.00 463.00 289.00 463.00 289.00 463.00 L 289.00 504.00 C 289.00 506.21 287.21 508.00 285.00 508.00 L 285.00 508.00 C 282.79 508.00 281.00 506.21 281.00 504.00 L 281.00 463.00 Z"
                      fill="#3f78d6" fill-rule="nonzero" group-id="1,4" id="路径" node-id="83" stroke="none"
                      target-height="45" target-width="8" target-x="281" target-y="463"/>
                  <path d="M 281.00 440.00 L 299.00 487.50 L 281.00 500.00 Z" fill="url(#linearGradient-6)"
                        fill-rule="evenodd" group-id="1,4" id="路径" node-id="84" stroke="none" target-height="60"
                        target-width="18" target-x="281" target-y="440"/>
                  <g node-id="325">
                    <path d="M 281.00 440.00 L 265.00 492.50 L 281.00 500.00 Z" fill="url(#linearGradient-7)"
                          fill-rule="evenodd" group-id="1,4,8" id="路径" node-id="86" stroke="none" target-height="60"
                          target-width="16" target-x="265" target-y="440"/>
                  </g>
                </g>
                <g node-id="322">
                  <g node-id="326">
                    <path
                        d="M 687.19 418.52 C 712.18 434.59 713.53 454.64 691.24 478.66 C 657.81 514.70 625.15 572.17 613.48 592.59 C 605.69 606.21 595.55 603.29 583.05 583.84 L 657.16 425.87 L 687.19 418.52 Z"
                        fill="url(#linearGradient-8)" fill-rule="evenodd" group-id="1,5,9" node-id="282" stroke="none"
                        target-height="187.6872" target-width="130.4729" target-x="583.05273" target-y="418.51813"/>
                    <path
                        d="M 628.03 402.22 C 661.45 409.95 681.17 415.38 687.19 418.52 C 687.19 418.52 655.92 427.16 643.68 478.82 C 631.43 530.48 608.86 597.76 576.02 592.28 C 543.19 586.79 532.89 537.02 578.59 465.79 C 594.96 440.27 611.44 419.08 628.03 402.22 Z"
                        fill="url(#linearGradient-9)" fill-rule="evenodd" group-id="1,5,9" node-id="284" stroke="none"
                        target-height="195.53775" target-width="154.30658" target-x="532.88556" target-y="402.223"/>
                    <path
                        d="M 517.97 276.00 C 517.97 276.00 643.49 337.44 679.69 328.12 C 693.61 324.53 658.96 366.30 602.30 432.68 C 545.65 499.07 535.31 577.30 569.83 590.51 C 569.83 590.51 495.49 569.95 465.68 562.50 C 435.87 555.06 383.42 547.09 393.20 492.58 C 402.98 438.07 443.05 365.13 471.56 335.81 C 500.08 306.49 514.04 292.13 517.97 276.00 Z"
                        fill="url(#linearGradient-10)" fill-rule="evenodd" group-id="1,5,9" node-id="286" stroke="none"
                        target-height="314.50647" target-width="310.1976" target-x="383.4152" target-y="276"/>
                    <path d="M 508.35 322.65 L 628.20 362.71 L 625.82 369.79 L 505.97 329.74 Z"
                          fill="url(#linearGradient-11)" fill-rule="nonzero" group-id="1,5,9" node-id="288"
                          stroke="none" target-height="47.141327" target-width="122.22449" target-x="505.97052"
                          target-y="322.65366"/>
                    <path d="M 484.41 377.90 L 587.97 414.22 L 585.49 421.27 L 481.92 384.94 Z"
                          fill="url(#linearGradient-12)" fill-rule="nonzero" group-id="1,5,9" node-id="290"
                          stroke="none" target-height="43.3721" target-width="106.04315" target-x="481.92474"
                          target-y="377.8981"/>
                    <path d="M 471.17 414.20 L 566.11 445.12 L 563.79 452.22 L 468.85 421.30 Z"
                          fill="url(#linearGradient-13)" fill-rule="nonzero" group-id="1,5,9" node-id="292"
                          stroke="none" target-height="38.01996" target-width="97.26468" target-x="468.84628"
                          target-y="414.19745"/>
                    <path d="M 453.57 452.36 L 546.19 479.62 L 544.07 486.79 L 451.46 459.52 Z"
                          fill="url(#linearGradient-14)" fill-rule="nonzero" group-id="1,5,9" node-id="294"
                          stroke="none" target-height="34.430084" target-width="94.73169" target-x="451.45648"
                          target-y="452.35568"/>
                    <path d="M 435.48 498.14 L 536.02 528.06 L 533.88 535.22 L 433.34 505.30 Z"
                          fill="url(#linearGradient-15)" fill-rule="nonzero" group-id="1,5,9" node-id="296"
                          stroke="none" target-height="37.079834" target-width="102.67569" target-x="433.34036"
                          target-y="498.14087"/>
                  </g>
                  <g node-id="327">
                    <g node-id="328">
                      <path
                          d="M 548.99 509.16 C 511.90 537.10 463.81 535.83 441.58 506.32 C 419.34 476.81 431.37 430.23 468.46 402.29 C 505.54 374.34 553.63 375.61 575.87 405.12 C 598.11 434.63 586.07 481.21 548.99 509.16 Z"
                          fill="url(#linearGradient-16)" fill-opacity="0.20296223" fill-rule="nonzero"
                          group-id="1,5,10,11" node-id="302" stroke="none" target-height="162.76016"
                          target-width="178.77182" target-x="419.33694" target-y="374.34128"/>
                    </g>
                    <g node-id="329">
                      <path
                          d="M 506.63 478.53 C 464.60 510.21 412.50 511.96 390.26 482.45 C 368.02 452.93 384.07 403.34 426.10 371.67 C 468.13 339.99 520.23 338.24 542.46 367.75 C 564.70 397.27 548.66 446.86 506.63 478.53 Z"
                          fill="#4487f4" fill-rule="nonzero" group-id="1,5,10,12" node-id="306" stroke="none"
                          target-height="173.71436" target-width="196.67786" target-x="368.0243" target-y="338.2428"/>
                    </g>
                    <path
                        d="M 412.79 478.56 C 415.43 474.14 421.14 472.70 425.54 475.36 C 429.76 477.90 431.24 483.28 429.04 487.62 L 428.73 488.18 L 410.68 518.40 C 408.04 522.82 402.33 524.26 397.93 521.60 C 393.72 519.06 392.23 513.68 394.44 509.34 L 394.75 508.79 L 412.79 478.56 Z"
                        fill="url(#linearGradient-17)" fill-rule="nonzero" group-id="1,5,10" id="路径" node-id="102"
                        stroke="none" target-height="51.55475" target-width="39.01474" target-x="392.2302"
                        target-y="472.7033"/>
                    <path
                        d="M 383.19 510.48 C 388.52 501.66 399.96 498.86 408.73 504.22 C 417.25 509.43 420.12 520.44 415.38 529.15 L 414.95 529.89 L 375.56 595.02 C 370.22 603.84 358.79 606.64 350.02 601.28 C 341.49 596.07 338.62 585.06 343.37 576.35 L 343.80 575.61 L 383.19 510.48 Z"
                        fill="url(#linearGradient-18)" fill-rule="nonzero" group-id="1,5,10" id="路径" node-id="103"
                        stroke="none" target-height="107.7818" target-width="81.50198" target-x="338.62167"
                        target-y="498.85693"/>
                    <g node-id="330">
                      <path
                          d="M 495.48 467.32 C 453.45 499.00 401.35 500.75 379.11 471.24 C 356.87 441.72 372.92 392.13 414.95 360.45 C 456.98 328.78 509.07 327.03 531.31 356.54 C 553.55 386.05 537.51 435.65 495.48 467.32 Z"
                          fill="url(#linearGradient-19)" fill-rule="nonzero" group-id="1,5,10,13" node-id="312"
                          stroke="none" target-height="173.71436" target-width="196.67789" target-x="356.87302"
                          target-y="327.0324"/>
                    </g>
                    <g node-id="331">
                      <path
                          d="M 483.90 452.94 C 448.46 479.64 406.22 483.34 389.54 461.21 C 372.86 439.08 388.06 399.49 423.50 372.78 C 458.94 346.08 501.18 342.38 517.86 364.51 C 534.54 386.64 519.34 426.23 483.90 452.94 Z"
                          fill="url(#linearGradient-20)" fill-rule="nonzero" group-id="1,5,10,14" node-id="316"
                          stroke="none" target-height="140.96786" target-width="161.68399" target-x="372.85776"
                          target-y="342.37552"/>
                    </g>
                    <path
                        d="M 423.50 372.57 C 458.75 345.87 500.85 342.26 517.52 364.51 C 520.46 368.42 522.41 372.87 523.44 377.69 C 504.30 361.80 466.65 367.01 434.65 391.25 C 405.60 413.26 390.27 444.09 395.11 466.70 C 393.16 465.09 391.41 463.26 389.87 461.21 C 373.20 438.96 388.25 399.27 423.50 372.57 Z"
                        fill="#9fc3ff" fill-rule="evenodd" group-id="1,5,10" id="路径" node-id="108" stroke="none"
                        target-height="124.443054" target-width="150.24512" target-x="373.1961" target-y="342.25818"/>
                    <path
                        d="M 517.52 364.51 L 517.97 365.12 C 498.34 350.92 461.98 356.52 430.93 380.04 C 397.73 405.20 382.44 441.88 394.73 464.65 C 394.84 465.34 394.96 466.03 395.11 466.70 C 393.16 465.09 391.41 463.26 389.87 461.21 C 373.20 438.96 388.25 399.27 423.50 372.57 C 458.75 345.87 500.85 342.26 517.52 364.51 Z"
                        fill="#7fafff" fill-rule="evenodd" group-id="1,5,10" id="路径" node-id="109" stroke="none"
                        target-height="124.443054" target-width="144.7702" target-x="373.1961" target-y="342.25818"/>
                  </g>
                  <path
                      d="M 707.00 303.50 C 707.00 325.87 688.87 344.00 666.50 344.00 C 644.13 344.00 626.00 325.87 626.00 303.50 C 626.00 281.13 644.13 263.00 666.50 263.00 C 688.87 263.00 707.00 281.13 707.00 303.50 Z"
                      fill="url(#radialGradient1)" fill-rule="nonzero" group-id="1,5" id="椭圆形" node-id="110"
                      stroke="none" target-height="81" target-width="81" target-x="626" target-y="263"/>
                  <path
                      d="M 755.00 401.50 C 755.00 412.82 745.82 422.00 734.50 422.00 C 723.18 422.00 714.00 412.82 714.00 401.50 C 714.00 390.18 723.18 381.00 734.50 381.00 C 745.82 381.00 755.00 390.18 755.00 401.50 Z"
                      fill="url(#radialGradient-21)" fill-rule="nonzero" group-id="1,5" id="椭圆形备份" node-id="111"
                      stroke="none" target-height="41" target-width="41" target-x="714" target-y="381"/>
                </g>
              </g>
            </svg>
            <p class="text-gray-600 text-sm">未查询到结果, 换个姿势搜索吧~</p>
          </div>
        </div>


        <!-- Modal footer -->
        <div class="p-4 md:p-5 border-t text-xs flex items-center text-gray-400">
          <!-- Esc 退出提示 -->
          <span class="px-2 py-[1px] flex-none border rounded">Esc</span>
          <span class="text-gray-400 ml-2">关闭</span>

          <!-- 底层技术介绍 -->
          <span class="ml-auto">基于 <a href="https://lucene.apache.org/" target="_blank" class="underline">Apache Lucene</a> 全文检索引擎开发</span>
        </div>

      </div>
    </div>
  </div>

</template>

<script setup>
import {computed, onBeforeUnmount, onMounted, ref, watch} from 'vue'
import {initCollapses, initDropdowns, initModals, Modal} from 'flowbite'
import {useBlogSettingsStore} from '@/stores/blogsettings'
import {useUserStore} from '@/stores/user'
import {useRoute, useRouter} from 'vue-router'
import {showMessage} from '@/composables/util'
import {getArticleSearchPageList} from "@/api/frontend/search";
import { useDark, useToggle } from '@vueuse/core'
// 导入默认图片
import defaultImage from '@/assets/no-image.png';
const router = useRouter()
const route = useRoute()
// 当前路由地址
const currPath = ref(route.path)
const isMoreActive = computed(() => currPath.value === '/memory/list' || currPath.value === '/memory-food/list')
// 搜索输入框引用
const searchInputRef = ref(null)
const searchModal = ref(null)
let searchTimer = null

const modalOptions = {
  placement: 'top-center', // 弹框位置
  backdrop: 'dynamic',
  backdropClasses:
      'bg-gray-900/50 dark:bg-gray-900/80 fixed inset-0 z-40',
  closable: true,
  onHide: () => {
  },
  onShow: () => {
  },
  onToggle: () => {
    console.log('modal has been toggled');
  },
};

// instance options object
const instanceOptions = {
  id: 'searchModalEl',
  override: true
};

function initSearchModal() {
  if (searchModal.value) {
    return searchModal.value
  }

  const $modalElement = document.querySelector('#search-modal')
  if (!$modalElement) {
    return null
  }

  searchModal.value = new Modal($modalElement, modalOptions, instanceOptions)
  return searchModal.value
}

// 初始化 flowbit 相关组件
onMounted(() => {
  initCollapses()
  initDropdowns()
  initModals()
  initSearchModal()

  // 注册键盘事件监听器
  window.addEventListener('keydown', handleKeyDown)
})

onBeforeUnmount(() => {
  // 在组件销毁前移除事件监听器，防止内存泄漏
  window.removeEventListener('keydown', handleKeyDown)
  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }
})

watch(() => route.path, (newPath) => {
  currPath.value = newPath
})

// 键盘监听
const handleKeyDown = (event) => {
  // 检查是否按下了 Ctrl 键和 K 键
  if (event.ctrlKey && event.key === 'k') {
    // 阻止激活浏览器本身的搜索框
    event.preventDefault()
    console.log('ctrl k 被按了')

    initSearchModal()?.show()

    // 激活搜索框
    searchInputRef.value?.focus()
  }
}

// 引入博客设置信息 store
const blogSettingsStore = useBlogSettingsStore()

// 是否登录，通过 userStore 中的 userInfo 对象是否有数据来判断
const userStore = useUserStore()
// 获取 userInfo 对象所有属性名称的数组
const keys = Object.keys(userStore.userInfo)
// 若大于零，则表示用户已登录
const isLogined = ref(keys.length > 0)

// 退出登录
const logout = () => {
  userStore.logout()
  // 标记为未登录
  isLogined.value = false
  showMessage('退出登录成功')
}

// 点击搜索框
const clickSearchBtn = () => {
  initSearchModal()?.show()
  // 激活搜索框
  searchInputRef.value?.focus()
}


// 文章搜索结果
const searchArticles = ref([])
// 当前页码，给了一个默认值 1
const current = ref(1)
// 总数据量，给了个默认值 0
const total = ref(0)
// 每页显示的数据量，给了个默认值 10
const size = ref(10)
// 总共多少页
const pages = ref(0)
// 搜索关键词
const searchWord = ref('')

// 侦听属性，监听 searchWord 变量变化
watch(searchWord, (newText, oldText) => {
  console.log(`新值: ${newText}, 老值: ${oldText}`)

  if (searchTimer) {
    clearTimeout(searchTimer)
    searchTimer = null
  }

  if (newText && newText !== oldText) { // 若搜索关键词不为空，且和之前的值不相同
    searchTimer = setTimeout(() => {
      current.value = 1
      renderSearchArticles({current: current.value, size: size.value, word: newText})
    }, 300)
  } else if (newText == '') { // 搜索词为空
    // 置空
    searchArticles.value = []
  }
})

// 请求后台检索接口
function renderSearchArticles(data) {
  getArticleSearchPageList(data).then(res => {
    console.log(res)
    if (res.success) {
      searchArticles.value = res.data
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
    }
  })
}

// 渲染下一页搜索结果
const nextPage = () => {
  renderSearchArticles({ current: current.value + 1, size: size.value, word: searchWord.value })
}

// 渲染上一页搜索结果
const prePage = () => {
  renderSearchArticles({ current: current.value - 1, size: size.value, word: searchWord.value })
}

// 点击搜索结果，跳转文章详情页
const jumpToArticleDetailPage = (articleId) => {
  // 隐藏搜索对话框
  searchModal.value?.hide()
  // 路由跳转
  router.push('/article/' + articleId)
}
const isLight = ref(true)
const isDark = useDark({
  onChanged(dark) {
    // update the dom, call the API or something
    console.log('onchange:' + dark)
    if (dark) {
      // 给 body 添加 class="dark"
      document.documentElement.classList.add('dark');
      // 设置 switch 的值
      isLight.value = false
    } else {
      // 移除 body 中添加 class="dark"
      document.documentElement.classList.remove('dark');
      isLight.value = true
    }
  },
})
const toggleDark = useToggle(isDark)
</script>

<style scoped>
/* The switch - the box around the slider */
.switch {
  font-size: 17px;
  position: relative;
  display: inline-block;
  width: 3.5em;
  height: 2em;
  cursor: pointer;
  margin-top: max(0.2em, 0.2vw);
}

/* Hide default HTML checkbox */
.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

/* The slider */
.slider {
  --background: #20262c;
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--background);
  transition: 0.5s;
  border-radius: 30px;
}

.slider:before {
  position: absolute;
  content: "";
  height: 1.4em;
  width: 1.4em;
  border-radius: 50%;
  left: 10%;
  bottom: 15%;
  box-shadow: inset 8px -4px 0px 0px #ececd9, -4px 1px 4px 0px #dadada;
  background: var(--background);
  transition: 0.5s;
}

.decoration {
  position: absolute;
  content: "";
  height: 2px;
  width: 2px;
  border-radius: 50%;
  right: 20%;
  top: 15%;
  background: #e5f041e6;
  backdrop-filter: blur(10px);
  transition: all 0.5s;
  box-shadow: -7px 10px 0 #e5f041e6, 8px 15px 0 #e5f041e6, -17px 1px 0 #e5f041e6,
  -20px 10px 0 #e5f041e6, -7px 23px 0 #e5f041e6, -15px 25px 0 #e5f041e6;
}

input:checked ~ .decoration {
  transform: translateX(-20px);
  width: 10px;
  height: 10px;
  background: white;
  box-shadow: -12px 0 0 white, -6px 0 0 1.6px white, 5px 15px 0 1px white,
  1px 17px 0 white, 10px 17px 0 white;
}

input:checked + .slider {
  background-color: #5494de;
}

input:checked + .slider:before {
  transform: translateX(100%);
  box-shadow: inset 15px -4px 0px 15px #efdf2b, 0 0 10px 0px #efdf2b;
}
</style>

