<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="container max-w-screen-xl mx-auto p-4">
    <!-- grid 表格布局，分为 4 列 -->
    <div class="grid grid-cols-4 gap-7">
      <!-- 左边栏，占用 3 列 -->
      <div class="col-span-4 md:col-span-3 mb-3">
        <!-- 文章列表，使用 masonry 瀑布流布局 -->
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:grid-flow-dense masonry-grid">
          <div v-for="(article, index) in articles" :key="index" class="md:col-span-1 animate__animated animate__fadeInUp">
            <div class="relative bg-white hover:scale-[1.03] border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700">
              <!-- 文章封面 -->
              <a @click="goArticleDetailPage(article.id)" class="cursor-pointer">
                <img class="rounded-t-lg h-48 w-full"
                     :src="article.cover || defaultImage " />
              </a>
              <div class="p-5">
                <!-- 标签 -->
                <div class="mb-3">
                  <span v-for="(tag, tagIndex) in article.tags" :key="tagIndex"
                        class="cursor-pointer bg-green-100 text-green-800 text-xs font-medium mr-2 px-2.5 py-0.5 rounded hover:bg-green-200 hover:text-green-900 dark:bg-green-900 dark:text-green-300">
                      {{ tag.name }}
                  </span>
                </div>
                <!-- 文章标题 -->
                <a @click="goArticleDetailPage(article.id)" class="cursor-pointer">
                  <span class="mb-2 text-xl font-bold tracking-tight text-gray-900 dark:text-white block whitespace-nowrap overflow-hidden text-ellipsis">
                    <span class="hover:border-gray-600 hover:border-b-2">{{ article.title }}</span></span>
                </a>
                <!-- 文章摘要 -->
                <p v-if="article.summary" class="mb-3 font-normal text-gray-500 text-xs dark:text-gray-400 line-clamp-2">{{ article.summary }}</p>
                <!-- 文章发布时间、所属分类 -->
                <p class="flex items-center font-normal text-gray-400 text-xs dark:text-gray-400">
                  <!-- 发布时间 -->
                  <svg class="inline w-3 h-3 mr-2 text-gray-400 dark:text-white" aria-hidden="true"
                       xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                          stroke-width="2"
                          d="M5 1v3m5-3v3m5-3v3M1 7h18M5 11h10M2 3h16a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" />
                  </svg>
                  {{ article.createTime }}

                  <!-- 所属分类 -->
                  <svg class="inline w-3 h-3 ml-5 mr-2 text-gray-400 dark:text-white" aria-hidden="true"
                       xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 18 18">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                          stroke-width="2"
                          d="M1 5v11a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1V6a1 1 0 0 0-1-1H1Zm0 0V2a1 1 0 0 1 1-1h5.443a1 1 0 0 1 .8.4l2.7 3.6H1Z" />
                  </svg>
                  <a href="#" class="text-gray-400 hover:underline">{{ article.category?.name || '未分类' }}</a>
                </p>
              </div>
              <!-- 是否置顶 -->
              <div v-if="article.isTop" class="absolute inline-flex items-center justify-center w-14 h-7 text-xs font-bold text-white bg-red-500 border-2 border-white rounded-full -top-2 -end-2 dark:border-gray-900">
                置顶
              </div>
            </div>
          </div>
        </div>
        <!-- 加载指示器 -->
        <div v-if="loading" class="flex justify-center items-center py-8">
          <div class="w-8 h-8 border-4 border-gray-300 border-t-blue-600 rounded-full animate-spin"></div>
        </div>
        <div v-if="finished" class="flex justify-center items-center py-8 text-gray-500">
          已经到底了，Baby，别再拉了~(～￣▽￣)～
        </div>
      </div>


      <!-- 右边侧边栏，占用一列 -->
      <aside class="col-span-4 md:col-span-1 animate__animated animate__fadeInUp">
        <div class="sticky top-20">
          <!-- 博主信息 -->
          <UserInfoCard></UserInfoCard>
          <!-- 分类 -->
          <CategoryListCard></CategoryListCard>
          <!-- 标签 -->
          <TagListCard></TagListCard>
          <!-- 版权信息 -->
          <div class="mt-6 bg-white border border-gray-200 rounded-lg dark:bg-gray-800 dark:border-gray-700 p-5">
            <div class="text-center">
              <p class="text-sm text-gray-500 dark:text-gray-400 mb-3">© 2026 <a href="#" class="hover:underline">ByFly</a>. All Rights Reserved.</p>
              <div class="flex flex-col items-center space-y-2">
                <div class="flex items-center text-xs text-gray-500 dark:text-gray-400">
                  备案号：<a href="https://beian.miit.gov.cn" class="hover:underline ml-1">蜀ICP备2026002273号-1</a>
                </div>
                <div class="flex items-center text-xs text-gray-500 dark:text-gray-400">
                  <img :src="Filingicon" alt="公安备案" width="13" height="13" class="mr-1">
                  <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598" rel="noreferrer" target="_blank">川公网安备51012402001598号</a>
                </div>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </div>

  </main>

</template>


<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import {onMounted, onUnmounted, ref} from 'vue'
import {getArticlePageList} from '@/api/frontend/article'
import {initTooltips} from "flowbite";
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from "@/layouts/frontend/components/CategoryListCard.vue";
import TagListCard from "@/layouts/frontend/components/TagListCard.vue";
import router from "@/router";
// 导入默认图片
import defaultImage from '@/assets/no-image.png';
import Filingicon from '@/assets/filingicon.png';

// initialize components based on data attribute selectors
onMounted(() => {
  initTooltips();
})

// 初始化加载状态
const loading = ref(false)
const finished = ref(false)

// 文章集合
const articles = ref([])
// 当前页码
const current = ref(1)
// 每页显示的文章数
const size = ref(10)
// 总文章数
const total = ref(0)
// 总共多少页
const pages = ref(0)


function getArticles(currentNo) {
  // 上下页是否能点击判断，当要跳转上一页且页码小于 1 时，则不允许跳转；当要跳转下一页且页码大于总页数时，则不允许跳转
  if (currentNo < 1 || (pages.value > 0 && currentNo > pages.value) || loading.value) return
  
  loading.value = true
  // 调用分页接口渲染数据
  getArticlePageList({current: currentNo, size: size.value}).then((res) => {
    if (res.success) {
      if (currentNo === 1) {
        articles.value = res.data
      } else {
        // 追加新数据而不是替换
        articles.value = [...articles.value, ...res.data]
      }
      current.value = res.current
      size.value = res.size
      total.value = res.total
      pages.value = res.pages
      
      // 检查是否加载完毕
      if (current.value >= pages.value) {
        finished.value = true
      }
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}
getArticles(current.value)

// 滚动监听，实现无限加载
function handleScroll() {
  if (loading.value || finished.value) return
  
  const scrollTop = document.documentElement.scrollTop || document.body.scrollTop
  const scrollHeight = document.documentElement.scrollHeight || document.body.scrollHeight
  const clientHeight = document.documentElement.clientHeight
  
  // 当滚动到距离底部 200px 时加载下一页
  if (scrollTop + clientHeight >= scrollHeight - 200) {
    getArticles(current.value + 1)
  }
}

// 初始化滚动监听
onMounted(() => {
  initTooltips();
  window.addEventListener('scroll', handleScroll)
})

// 清理滚动监听
onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

// 跳转文章详情页
const goArticleDetailPage = (articleId) => {
  router.push('/article/' + articleId)
}
</script>