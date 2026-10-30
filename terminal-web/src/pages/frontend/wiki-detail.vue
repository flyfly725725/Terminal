<template>
  <div class="main min-h-screen flex flex-col" :class="{ 'wiki-dark': isDark }">
    <Header></Header>
    <main
      class="flex-1 container max-w-screen-3xl mx-auto px-4 sm:px-6 md:px-8 py-4"
    >
      <!-- 左边栏 -->
      <div
        class="hidden lg:block fixed z-20 inset-0 top-[5.5rem] left-[max(0px,calc(50%-45rem))] right-auto w-[19rem] pb-10 pl-8 pr-6 overflow-y-auto"
      >
        <div
          id="accordion-flush"
          data-accordion="collapse"
          data-active-classes="bg-white dark:bg-[#0d1117] dark:text-gray-300"
          data-inactive-classes=""
          class="last:pb-[170px]"
        >
          <div v-for="catalog in catalogs" :key="catalog.id">
            <h2 :id="'accordion-flush-heading-' + catalog.id">
              <button
                type="button"
                class="hover:bg-gray-100 flex items-center justify-between w-full py-3 px-3 rounded-lg font-medium rtl:text-right text-gray-500 dark:text-gray-400 gap-3 dark:hover:bg-gray-800"
                :data-accordion-target="'#accordion-flush-body-' + catalog.id"
                :aria-expanded="[
                  Array.isArray(catalog.children) &&
                  catalog.children.some(
                    (item) => item.articleId == route.query.articleId,
                  )
                    ? true
                    : false,
                ]"
                :aria-controls="'accordion-flush-body-' + catalog.id"
              >
                <!-- 一级目录标题 -->
                <span class="flex items-center" v-html="catalog.title"></span>
                <!-- 箭头 -->
                <svg
                  data-accordion-icon
                  class="w-3 h-3 rotate-90 transition-all shrink-0"
                  aria-hidden="true"
                  xmlns="http://www.w3.org/2000/svg"
                  fill="none"
                  viewBox="0 0 10 6"
                >
                  <path
                    stroke="currentColor"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M9 5 5 1 1 5"
                  />
                </svg>
              </button>
            </h2>
            <!-- 二级目录 -->
            <ul
              :id="'accordion-flush-body-' + catalog.id"
              class="hidden"
              :aria-labelledby="'accordion-flush-heading-' + catalog.id"
            >
              <!-- 二级目录标题 -->
              <li
                v-for="childCatalog in catalog.children"
                :key="childCatalog.id || childCatalog.articleId"
                class="flex items-center ps-10 py-2 pe-3 rounded-lg cursor-pointer dark:text-gray-400"
                :class="[
                  childCatalog.articleId == route.query.articleId
                    ? 'bg-gray-50 text-accent dark:bg-gray-800 dark:text-accent'
                    : 'hover:bg-gray-100 dark:hover:bg-gray-800',
                ]"
                @click="goWikiArticleDetailPage(childCatalog.articleId)"
                v-html="childCatalog.title"
              ></li>
            </ul>
          </div>
        </div>
      </div>

      <!-- 中间栏 -->
      <!-- 中间栏 -->
      <div class="lg:pl-[22.5rem]">
        <div
          class="max-w-3xl mx-auto xl:max-w-none xl:ml-0 xl:mr-[15.5rem] xl:pr-16"
        >
          <!-- 文章 -->
          <article>
            <!-- 文章标题、Meta 信息 -->
            <div class="mt-5">
              <h1
                class="font-bold text-3xl md:text-4xl mb-5 dark:text-gray-400"
              >
                {{ article.title }}
              </h1>
              <div
                class="flex flex-wrap gap-3 md:gap-6 text-gray-400 items-center text-sm pb-3 border-b
                       border-gray-100 dark:border-gray-800"
              >
                <ArticleSourceInfo :source-type="article.sourceType" />
                <!-- 字数 -->
                <div
                  class="flex items-center"
                  data-tooltip-target="word-tooltip-bottom"
                  data-tooltip-placement="bottom"
                >
                  <svg
                    t="1701512226243"
                    class="w-4 h-4 mr-1 icon"
                    viewBox="0 0 1024 1024"
                    version="1.1"
                    xmlns="http://www.w3.org/2000/svg"
                    p-id="28617"
                    width="48"
                    height="48"
                  >
                    <path
                      d="M682.666667 85.333333l213.333333 213.333334v597.674666a42.368 42.368 0 0 1-42.368 42.325334H170.368A42.666667 42.666667 0 0 1 128 896.341333V127.658667C128 104.277333 146.986667 85.333333 170.368 85.333333H682.666667z m-85.333334 256v212.864L512 469.333333l-84.906667 85.333334L426.666667 341.333333H341.333333v341.333334h85.333334l85.333333-85.333334 85.333333 85.333334h85.333334V341.333333h-85.333334z"
                      p-id="28618"
                      fill="#8a8a8a"
                    ></path>
                  </svg>
                  {{ article.totalWords }}
                </div>
                <div
                  id="word-tooltip-bottom"
                  role="tooltip"
                  class="absolute z-10 invisible inline-block px-3 py-2 text-xs font-medium text-white bg-gray-900 rounded shadow-sm opacity-0 tooltip dark:bg-gray-700"
                >
                  总字数
                  <div class="tooltip-arrow" data-popper-arrow></div>
                </div>

                <!-- 阅读时长 -->
                <div class="hidden md:block">
                  <div
                    class="flex items-center"
                    data-tooltip-target="read-time-tooltip-bottom"
                    data-tooltip-placement="bottom"
                  >
                    <svg
                      t="1701512553358"
                      class="w-4 h-4 mr-1.5 icon"
                      viewBox="0 0 1024 1024"
                      version="1.1"
                      xmlns="http://www.w3.org/2000/svg"
                      p-id="37812"
                      width="48"
                      height="48"
                    >
                      <path
                        d="M513 33.22c-265.1 0-480 214.9-480 480s214.9 480 480 480 480-214.9 480-480-214.9-480-480-480z m208.9 652.59c-11.05 19.13-35.51 25.69-54.64 14.64L474.1 588.93c-13.06-7.54-20.26-21.34-19.99-35.42 0-0.17-0.01-0.34-0.01-0.51V329.95c0-22.09 17.91-40 40-40s40 17.91 40 40v201.23l173.17 99.98c19.12 11.05 25.68 35.51 14.63 54.65z"
                        fill="#8a8a8a"
                        p-id="37813"
                      ></path>
                    </svg>
                    {{ article.readTime }}
                  </div>
                  <div
                    id="read-time-tooltip-bottom"
                    role="tooltip"
                    class="absolute z-10 invisible inline-block px-3 py-2 text-xs font-medium text-white bg-gray-900 rounded shadow-sm opacity-0 tooltip dark:bg-gray-700"
                  >
                    阅读时长
                    <div class="tooltip-arrow" data-popper-arrow></div>
                  </div>
                </div>

                <!-- 发布时间 -->
                <div
                  class="flex items-center"
                  data-tooltip-target="publish-time-tooltip-bottom"
                  data-tooltip-placement="bottom"
                >
                  <svg
                    t="1701513012543"
                    class="w-[18px] h-[18px] mr-1 icon"
                    viewBox="0 0 1024 1024"
                    version="1.1"
                    xmlns="http://www.w3.org/2000/svg"
                    p-id="41600"
                    width="48"
                    height="48"
                  >
                    <path
                      d="M725.333333 170.666667h74.709334C864.853333 170.666667 917.333333 223.189333 917.333333 288.096V799.893333C917.333333 864.757333 864.832 917.333333 800.042667 917.333333H223.957333C159.146667 917.333333 106.666667 864.810667 106.666667 799.904V288.106667C106.666667 223.242667 159.168 170.666667 223.957333 170.666667H298.666667v-32a32 32 0 0 1 64 0v32h298.666666v-32a32 32 0 0 1 64 0v32z m0 64v32a32 32 0 0 1-64 0v-32H362.666667v32a32 32 0 0 1-64 0v-32h-74.709334A53.354667 53.354667 0 0 0 170.666667 288.096V799.893333A53.301333 53.301333 0 0 0 223.957333 853.333333h576.085334A53.354667 53.354667 0 0 0 853.333333 799.904V288.106667A53.301333 53.301333 0 0 0 800.042667 234.666667H725.333333z m-10.666666 224a32 32 0 0 1 0 64H309.333333a32 32 0 0 1 0-64h405.333334zM586.666667 618.666667a32 32 0 0 1 0 64H309.333333a32 32 0 0 1 0-64h277.333334z"
                      fill="#8a8a8a"
                      p-id="41601"
                    ></path>
                  </svg>
                  {{ article.createTime }}
                </div>
                <div
                  id="publish-time-tooltip-bottom"
                  role="tooltip"
                  class="absolute z-10 invisible inline-block px-3 py-2 text-xs font-medium text-white bg-gray-900 rounded shadow-sm opacity-0 tooltip dark:bg-gray-700"
                >
                  发布时间
                  <div class="tooltip-arrow" data-popper-arrow></div>
                </div>

                <!-- 分类 -->
                <div
                  class="flex items-center"
                  data-tooltip-target="category-tooltip-bottom"
                  data-tooltip-placement="bottom"
                >
                  <svg
                    t="1701513357854"
                    class="w-4 h-4 mr-1.5 icon"
                    viewBox="0 0 1024 1024"
                    version="1.1"
                    xmlns="http://www.w3.org/2000/svg"
                    p-id="50560"
                    width="48"
                    height="48"
                  >
                    <path
                      d="M476.7232 112.503467L121.634133 279.825067a68.266667 68.266667 0 0 0 1.6896 124.279466l355.089067 155.648a68.266667 68.266667 0 0 0 54.818133 0l355.089067-155.6992a68.266667 68.266667 0 0 0 1.672533-124.279466l-355.089066-167.253334a68.266667 68.266667 0 0 0-58.197334 0zM150.7328 341.572267l355.089067-167.304534 355.072 167.253334-355.089067 155.6992-355.072-155.648zM860.842667 685.346133a34.133333 34.133333 0 0 1 28.962133 61.781334l-2.4064 1.1264-368.810667 155.682133a34.133333 34.133333 0 0 1-23.671466 1.0752l-2.8672-1.0752-368.7936-155.648a34.133333 34.133333 0 0 1 24.064-63.829333l2.491733 0.938666 355.498667 150.050134 355.5328-150.101334z"
                      fill="#444444"
                      p-id="50561"
                    ></path>
                    <path
                      d="M853.333333 512l-341.486933 153.634133L170.666667 512.341333v55.210667c0 13.4656 7.748267 25.6512 19.712 30.9248l286.190933 126.976a78.7968 78.7968 0 0 0 35.2768 8.3968c12.049067 0 24.081067-2.798933 35.293867-8.3968l286.498133-127.249067A33.7408 33.7408 0 0 0 853.333333 567.278933V512z"
                      fill="#00B386"
                      p-id="50562"
                    ></path>
                  </svg>
                  <a
                    @click="
                      goCategoryArticleListPage(
                        article.categoryId,
                        article.categoryName,
                      )
                    "
                    class="cursor-pointer mr-1 hover:underline"
                    >{{ article.categoryName }}</a
                  >
                </div>
                <div
                  id="category-tooltip-bottom"
                  role="tooltip"
                  class="absolute z-10 invisible inline-block px-3 py-2 text-xs font-medium text-white bg-gray-900 rounded shadow-sm opacity-0 tooltip dark:bg-gray-700"
                >
                  分类
                  <div class="tooltip-arrow" data-popper-arrow></div>
                </div>

                <!-- 阅读量 -->
                <div
                  class="flex items-center"
                  data-tooltip-target="read-num-tooltip-bottom"
                  data-tooltip-placement="bottom"
                >
                  <svg
                    t="1701513523793"
                    class="w-[18px] h-[18px] mr-1 icon"
                    viewBox="0 0 1024 1024"
                    version="1.1"
                    xmlns="http://www.w3.org/2000/svg"
                    p-id="56112"
                    width="48"
                    height="48"
                  >
                    <path
                      d="M512 87.806c-234.721 0-424.194 189.474-424.194 424.194s189.474 424.194 424.194 424.194 424.194-189.474 424.194-424.194-189.474-424.194-424.194-424.194zM594.010 825.904c-18.382 12.725-25.452 8.484-12.725-4.242 11.312-12.725 83.425-103.22-29.694-168.263-36.763-21.21-49.49-72.113-49.49-83.425 0-12.725 2.829-18.382-7.069-14.141-8.484 2.829-195.13 91.908-41.007 265.828 9.899 11.312 5.655 14.141-12.725 5.655-419.953-224.822 137.155-579.732 145.639-583.974 8.484-5.655 5.655 2.829-1.414 16.967-12.725 25.452-45.248 164.022 41.007 220.582 87.668 56.56 213.509 172.507-32.522 345.012z"
                      p-id="56113"
                      fill="#8a8a8a"
                    ></path>
                  </svg>
                  {{ article.readNum }}
                </div>
                <div
                  id="read-num-tooltip-bottom"
                  role="tooltip"
                  class="absolute z-10 invisible inline-block px-3 py-2 text-xs font-medium text-white bg-gray-900 rounded shadow-sm opacity-0 tooltip dark:bg-gray-700"
                >
                  阅读量
                  <div class="tooltip-arrow" data-popper-arrow></div>
                </div>
              </div>
            </div>

            <!-- 正文 -->
            <ArticleSourceInfo :source-type="article.sourceType" :source-url="article.sourceUrl" details />
            <div :class="{ dark: isDark }">
              <div
                class="article-content"
                v-viewer
                v-html="article.content"
              ></div>

              <!-- 上下篇 -->
              <nav class="flex flex-row mt-7" v-if="preNext">
                <!-- basis-1/2 用于占用 flex 布局的一半空间 -->
                <div class="basis-1/2">
                  <!-- h-full 指定高度占满 -->
                  <a
                    v-if="preNext.preArticle"
                    @click="
                      goWikiArticleDetailPage(preNext.preArticle.articleId)
                    "
                    class="nav-article cursor-pointer"
                  >
                    <div>
                      <svg
                        class="inline w-3.5 h-3.5 mr-2 mb-1"
                        aria-hidden="true"
                        xmlns="http://www.w3.org/2000/svg"
                        fill="none"
                        viewBox="0 0 14 10"
                      >
                        <path
                          stroke="currentColor"
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          stroke-width="2"
                          d="M13 5H1m0 0 4 4M1 5l4-4"
                        ></path>
                      </svg>
                      上一篇
                    </div>
                    <div v-html="preNext.preArticle.articleTitle"></div>
                  </a>
                </div>

                <div class="basis-1/2">
                  <!-- text-right 指定文字居右显示 -->
                  <a
                    v-if="preNext.nextArticle"
                    @click="
                      goWikiArticleDetailPage(preNext.nextArticle.articleId)
                    "
                    class="nav-article cursor-pointer text-right"
                  >
                    <div>
                      下一篇
                      <svg
                        class="inline w-3.5 h-3.5 ml-2 mb-1"
                        aria-hidden="true"
                        xmlns="http://www.w3.org/2000/svg"
                        fill="none"
                        viewBox="0 0 14 10"
                      >
                        <path
                          stroke="currentColor"
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          stroke-width="2"
                          d="M1 5h12m0 0L9 1m4 4L9 9"
                        ></path>
                      </svg>
                    </div>
                    <div v-html="preNext.nextArticle.articleTitle"></div>
                  </a>
                </div>
              </nav>
            </div>
          </article>
        </div>
      </div>
      <!-- 右边栏 -->
      <div
        class="fixed top-[3.8125rem] bottom-0 right-[max(0px,calc(50%-50rem))] w-[19.5rem] py-10 overflow-y-auto hidden xl:block"
      >
        <Toc></Toc>
      </div>
    </main>
    <Footer></Footer>
  </div>
  <!-- 返回顶部 -->
  <ScrollToTopButton></ScrollToTopButton>
</template>

<script setup>
import Toc from "@/layouts/frontend/components/Toc.vue";
import ArticleSourceInfo from '@/components/ArticleSourceInfo.vue'
import Header from "@/layouts/frontend/components/Header.vue";
import Footer from "@/layouts/frontend/components/Footer.vue";
import ScrollToTopButton from "@/layouts/frontend/components/ScrollToTopButton.vue";
import { ref, watch, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getArticleDetail } from "@/api/frontend/article";
import { useDark } from "@vueuse/core";
import hljs from "highlight.js/lib/common";
import "highlight.js/styles/tokyo-night-dark.css";
import { getWikiArticlePreNext, getWikiCatalogs } from "@/api/frontend/wiki";
import { onMounted } from "vue";

const route = useRoute();
const router = useRouter();

import { initAccordions } from "flowbite";

onMounted(() => {
  initAccordions();
});

// 上下页
const preNext = ref(null);
// 是否为暗黑模式
const isDark = useDark();

// 文章数据
const article = ref({});

// 跳转文章详情页
const goWikiArticleDetailPage = (articleId) => {
  router.push({ path: "/wiki/" + route.params.wikiId, query: { articleId } });
};

// 监听路由
watch(route, (newRoute, oldRoute) => {
  // 重新渲染文章详情
  refreshArticleDetail(newRoute.query.articleId);
});
// 获取文章详情
function refreshArticleDetail(articleId) {
  if (!articleId) {
    // 该知识库下暂未添加文章
    return;
  }

  // 文章详情
  getArticleDetail(articleId).then((res) => {
    // 该文章不存在(错误码为 20010)
    if (!res.success && res.errorCode == "20010") {
      // 手动跳转 404 页面
      router.push({ name: "NotFound" });
      return;
    }

    article.value = res.data;

    nextTick(() => {
      // 获取所有 pre code 节点
      let highlight = document.querySelectorAll("pre code");
      // 循环高亮
      highlight.forEach((block) => {
        hljs.highlightElement(block);
      });

      let preElements = document.querySelectorAll("pre");
      preElements.forEach((preElement) => {
        // 找到第一个 code 元素
        let firstCode = preElement.querySelector("code");
        if (firstCode) {
          let copyCodeBtn =
            '<button class="hidden copy-code-btn flex items-center justify-center"><div class="copy-icon"></div></button>';
          firstCode.insertAdjacentHTML("beforebegin", copyCodeBtn);

          // 获取刚插入的按钮
          let copyBtn = firstCode.previousSibling;
          copyBtn.addEventListener("click", () => {
            // 添加 copied 样式
            copyBtn.classList.add("copied");
            copyToClipboard(preElement.textContent);
            // 3秒后移除 copied 样式
            setTimeout(() => {
              copyBtn.classList.remove("copied");
            }, 1500);
          });
        }

        // 添加事件监听器
        preElement.addEventListener("mouseenter", handleMouseEnter);
        preElement.addEventListener("mouseleave", handleMouseLeave);
      });
    });
  });

  // 上下页
  getWikiArticlePreNext({ id: route.params.wikiId, articleId: articleId }).then(
    (res) => {
      if (res.success) {
        preNext.value = res.data;
      }
    },
  );
}
refreshArticleDetail(route.query.articleId);

const handleMouseEnter = (event) => {
  // 鼠标移入，显示按钮
  let copyBtn = event.target.querySelector("button");
  if (copyBtn) {
    copyBtn.classList.remove("hidden");
    copyBtn.classList.add("block");
  }
};

const handleMouseLeave = (event) => {
  // 鼠标移出，隐藏按钮
  let copyBtn = event.target.querySelector("button");
  if (copyBtn) {
    copyBtn.classList.add("hidden");
  }
};

function copyToClipboard(text) {
  const textarea = document.createElement("textarea");
  textarea.value = text;
  document.body.appendChild(textarea);
  textarea.select();
  document.execCommand("copy");
  document.body.removeChild(textarea);
}

const catalogs = ref([]);

// 获取当前知识库的目录数据
getWikiCatalogs(route.params.wikiId).then(res => {
    if (res.success) {
        catalogs.value = res.data
        // 获取数据成功后，初始化 Accordions 组件
        nextTick(() => initAccordions())
    }
})
</script>

<style scoped>
/* 背景色 */
.main {
  background-color: #fafafa;
}

.main.wiki-dark {
  background-color: #0a0a0a;
}

/* 文章正文样式 - 与 article-detail 保持一致 */
::v-deep(.article-content h2) {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a1a;
  margin-top: 36px;
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.wiki-dark ::v-deep(.article-content h2) {
  color: #e5e5e5;
  border-bottom-color: #222;
}

::v-deep(.article-content h3) {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-top: 28px;
  margin-bottom: 12px;
}
.wiki-dark ::v-deep(.article-content h3) { color: #e5e5e5; }

::v-deep(.article-content h4) {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-top: 24px;
  margin-bottom: 10px;
}
.wiki-dark ::v-deep(.article-content h4) { color: #e5e5e5; }

::v-deep(.article-content p) {
  font-size: 15px;
  line-height: 1.85;
  color: #555;
  margin-bottom: 16px;
}
.wiki-dark ::v-deep(.article-content p) { color: #aaa; }

::v-deep(.article-content a) {
  color: #10b981;
  text-decoration: none;
  border-bottom: 1px solid transparent;
  transition: border-color 0.2s;
}
::v-deep(.article-content a:hover) {
  border-bottom-color: #10b981;
}

::v-deep(.article-content code:not(pre code)) {
  font-family: 'SF Mono', 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
  color: #10b981;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
}
.wiki-dark ::v-deep(.article-content code:not(pre code)) {
  background: #1a1a1a;
}

::v-deep(.article-content blockquote) {
  border-left: 3px solid #10b981;
  background: #f0fdf4;
  padding: 12px 16px;
  border-radius: 0 8px 8px 0;
  margin: 16px 0;
  font-style: italic;
  color: #555;
}
.wiki-dark ::v-deep(.article-content blockquote) {
  background: rgba(16,185,129,0.05);
  color: #aaa;
}

::v-deep(.article-content ul) {
  padding-left: 2rem;
  margin-bottom: 16px;
}

::v-deep(.article-content ul li) {
  list-style-type: disc;
  padding: 4px 0;
  font-size: 15px;
  color: #555;
}
.wiki-dark ::v-deep(.article-content ul li) { color: #aaa; }

::v-deep(.article-content ol) {
  list-style-type: decimal;
  padding-left: 2rem;
  margin-bottom: 16px;
}

::v-deep(.article-content ol li) {
  padding: 4px 0;
  font-size: 15px;
  color: #555;
}
.wiki-dark ::v-deep(.article-content ol li) { color: #aaa; }

::v-deep(.article-content img) {
  max-width: 100%;
  border-radius: 8px;
  margin: 16px 0;
}

::v-deep(.article-content table) {
  width: 100%;
  margin-bottom: 16px;
  border-collapse: collapse;
}

::v-deep(.article-content table th),
::v-deep(.article-content table td) {
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
}
.wiki-dark ::v-deep(.article-content table th),
.wiki-dark ::v-deep(.article-content table td) {
  border-color: #333;
}

::v-deep(.article-content table th) {
  background: #f9fafb;
  font-weight: 600;
}
.wiki-dark ::v-deep(.article-content table th) {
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

.rotate-180 {
  --tw-rotate: 180deg;
  transform: translate(var(--tw-translate-x), var(--tw-translate-y))
    rotate(var(--tw-rotate)) skewX(var(--tw-skew-x)) skewY(var(--tw-skew-y))
    scaleX(var(--tw-scale-x)) scaleY(var(--tw-scale-y));
}
</style>
