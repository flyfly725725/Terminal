<template>
  <div class="flex flex-col min-h-screen">
    <Header></Header>

    <main class="container max-w-screen-xl mx-auto p-4 px-6 flex-grow">
      <!-- 页面标题卡片 -->
      <div class="p-5 mb-4 border border-gray-200 rounded-lg bg-white dark:bg-gray-800 dark:border-gray-700">
        <div class="flex items-center justify-between gap-4 flex-wrap">
          <div>
            <h1 class="text-2xl font-semibold text-gray-900 dark:text-white">{{ pageTitle }}</h1>
            <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">记录日常生活中的细碎片段，留住此刻的温度。</p>
          </div>
          <span class="inline-flex items-center px-3 py-1 text-sm rounded-full" :class="accentClasses.countBadge">
            共 {{ displayTotal }} 条记录
          </span>
        </div>
        <!-- 类型选择器 -->
        <div class="flex flex-wrap gap-2 mt-4">
          <button
            v-for="type in typeOptions"
            :key="type.id"
            @click="changeType(type.id)"
            class="px-3 py-1.5 text-sm rounded-full border transition-all duration-200 cursor-pointer"
            :class="selectedType === type.id
              ? accentClasses.typeActive
              : 'bg-white text-gray-600 border-gray-200 hover:border-gray-300 dark:bg-gray-700 dark:text-gray-300 dark:border-gray-600 dark:hover:border-gray-500'"
          >
            {{ type.name }}
          </button>
        </div>
      </div>

      <!-- 主内容区域：时间轴 + 内容面板（固定高度，各自内部滚动） -->
      <div class="grid grid-cols-1 md:grid-cols-4 gap-3 md:h-[calc(100vh-13rem)]">
        <!-- 左侧：时间轴（占 1/4） -->
        <div class="md:col-span-1 min-h-0">
          <div v-if="memoryList && memoryList.length > 0" ref="timelineRef"
               class="timeline-scroll h-full overflow-y-auto rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 px-4 pb-4"
               @scroll="onTimelineScroll">
            <template v-for="(group, index) in memoryList" :key="group.recordTime">
              <!-- 年份指示器 -->
              <div v-if="index === 0 || getYear(group.recordTime) !== getYear(memoryList[index - 1].recordTime)"
                   class="sticky top-0 z-10 -mx-4 px-4 pt-4 pb-2 bg-white/95 dark:bg-gray-800/95 backdrop-blur-sm border-b border-gray-100 dark:border-gray-700/50">
                <span class="text-[14px] font-bold text-gray-400 dark:text-gray-500 tracking-[0.2em] select-none">
                  {{ getYear(group.recordTime) }}
                </span>
              </div>

              <!-- 月份组 -->
              <div class="mb-5 mt-2 last:mb-0">
                <!-- 月份标题行 -->
                <div class="flex items-baseline justify-between pb-2 mb-2 border-b border-gray-100 dark:border-gray-800">
                  <div class="flex items-baseline gap-2">
                    <span class="text-lg font-bold text-gray-800 dark:text-gray-200">
                      {{ getMonthNumber(group.recordTime) }}
                    </span>
                  </div>
                  <span class="text-[12px] text-gray-500 dark:text-gray-600">
                    {{ group.list.length }}篇
                  </span>
                </div>

                <!-- 条目卡片 -->
                <div v-for="item in group.list" :key="item.id"
                     class="mb-1 last:mb-0 rounded-lg border transition-all duration-200 cursor-pointer overflow-hidden"
                     :class="selectedMemoryId === item.id
                       ? accentClasses.entryCard
                       : 'border-transparent hover:bg-gray-50/60 dark:hover:bg-gray-700/20'"
                     @click="selectItem(item)">
                  <div class="py-2.5 px-3"
                       :class="selectedMemoryId === item.id ? 'border-l-[3px] ' + accentClasses.entryBorder : 'border-l-[3px] border-transparent'">
                    <div class="text-[13px] transition-colors duration-200 truncate leading-snug"
                         :class="selectedMemoryId === item.id
                           ? accentClasses.titleActive + ' font-semibold'
                           : 'text-gray-700 dark:text-gray-300 group-hover:text-gray-900 dark:group-hover:text-white'">
                      {{ item.title }}
                    </div>
                    <div class="text-[11px] text-gray-400 dark:text-gray-500 font-mono select-none mt-0.5">
                      {{ formatDateShort(item.recordTime) }}
                    </div>
                  </div>
                </div>
              </div>
            </template>

            <!-- 加载状态 -->
            <div class="mt-4 pb-2">
              <div v-if="loading" class="flex items-center justify-center gap-1.5 py-2">
                <span class="w-1.5 h-1.5 rounded-full bg-gray-300 dark:bg-gray-600 animate-bounce" style="animation-delay: 0ms"></span>
                <span class="w-1.5 h-1.5 rounded-full bg-gray-300 dark:bg-gray-600 animate-bounce" style="animation-delay: 150ms"></span>
                <span class="w-1.5 h-1.5 rounded-full bg-gray-300 dark:bg-gray-600 animate-bounce" style="animation-delay: 300ms"></span>
              </div>
              <p v-else-if="noMore" class="text-center text-[11px] text-gray-300 dark:text-gray-600 py-2">— 没有更多了 —</p>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else
               class="h-full flex items-center justify-center flex-col rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800">
            <svg class="w-20 h-20 text-gray-300 dark:text-gray-600" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V6a4 4 0 1 1 8 0v1m-9 4h10m-9 4h6M6 21h12a1 1 0 0 0 1-1V8a1 1 0 0 0-1-1H6a1 1 0 0 0-1 1v12a1 1 0 0 0 1 1Z" />
            </svg>
            <p class="mt-4 text-gray-400">这里暂时还没有内容哟~</p>
          </div>
        </div>

        <!-- 右侧：Markdown 内容面板（占 3/4） -->
        <aside class="md:col-span-3 min-h-0">
          <!-- 有选中内容时渲染 Markdown -->
          <div v-if="selectedMemory"
               class="h-full border border-gray-200 rounded-lg bg-white dark:bg-gray-800 dark:border-gray-700 overflow-hidden flex flex-col">
            <div class="px-6 py-5 border-b border-gray-200 dark:border-gray-700 flex-shrink-0">
              <div class="flex items-start justify-between gap-3">
                <h3 class="text-xl font-semibold text-gray-900 dark:text-white">
                  {{ selectedMemory.title }}
                </h3>
                <button @click="shareMemory"
                        class="flex-shrink-0 p-1.5 rounded-md text-gray-400 hover:text-gray-600 hover:bg-gray-100 dark:hover:text-gray-300 dark:hover:bg-gray-700 transition-colors"
                        title="分享链接">
                  <svg class="w-5 h-5" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                    <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 12v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8M16 6l-4-4-4 4M12 2v13" />
                  </svg>
                </button>
              </div>
              <div class="flex items-center gap-2 mt-2 text-sm text-gray-500 dark:text-gray-400">
                <svg class="w-4 h-4" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 20 20">
                  <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M5 1v3m5-3v3m5-3v3M1 7h18M5 11h10M2 3h16a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H2a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z" />
                </svg>
                {{ formatFullDate(selectedMemory.recordTime) }}
              </div>
            </div>
            <div class="p-6 content-scroll-area overflow-y-auto flex-1">
              <MdPreview v-if="selectedMemory"
                         :modelValue="selectedMemory.content || ''"
                         :theme="isDark ? 'dark' : 'light'"
                         preview-theme="github" />
            </div>
          </div>

          <!-- 未选中时的占位 -->
          <div v-else
               class="h-full flex items-center justify-center rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800">
            <div class="text-center p-12">
              <svg class="w-16 h-16 mx-auto text-gray-300 dark:text-gray-600 mb-4" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M19.5 14.25v-2.625a3.375 3.375 0 0 0-3.375-3.375h-1.5A1.125 1.125 0 0 1 13.5 7.125v-1.5a3.375 3.375 0 0 0-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 0 0-9-9Z" />
              </svg>
              <p class="text-gray-400 dark:text-gray-500">请在左侧选择一条记录查看详情</p>
            </div>
          </div>
        </aside>
      </div>
    </main>

    <Footer></Footer>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useDark } from '@vueuse/core'

import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { getMemoryPageList, getMemoryTypeList } from '@/api/frontend/memory'
import { showMessage } from '@/composables/util'

import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

const route = useRoute()

// 暗色模式检测
const isDark = useDark()

// 分页状态
const memoryList = ref([])
const current = ref(1)
const PAGE_SIZE = 20
const total = ref(0)
const pages = ref(0)

// 无限滚动状态
const loading = ref(false)
const noMore = ref(false)
const timelineRef = ref(null)

// 选中状态
const selectedMemory = ref(null)
const selectedMemoryId = ref('')

// 页面标题
const pageTitle = '碎记'

// 类型筛选状态
const typeOptions = ref([{ id: null, name: '全部' }])
const selectedType = ref(null)

// 计算当前页所有分组中的记录总数
const displayTotal = computed(() => {
  if (!memoryList.value || memoryList.value.length === 0) return 0
  return memoryList.value.reduce((sum, group) => sum + (group.list?.length || 0), 0)
})

// 主题色方案
const accentClasses = {
  titleActive: 'text-blue-600 dark:text-blue-300',
  entryCard: 'bg-blue-50/80 dark:bg-blue-500/10 border-blue-200 dark:border-blue-500/30',
  entryBorder: 'border-blue-400 dark:border-blue-400',
  countBadge: 'bg-blue-50 text-blue-600 dark:bg-blue-500/15 dark:text-blue-300',
  typeActive: 'bg-blue-50 text-blue-600 dark:bg-blue-500/15 dark:text-blue-300 border-blue-200 dark:border-blue-500/30',
}

// 类型变化时重置并重新加载
watch(selectedType, () => {
  current.value = 1
  noMore.value = false
  memoryList.value = []
  selectedMemory.value = null
  selectedMemoryId.value = ''
  loadFirstPage()
})

// 首次加载（替换数据）
function loadFirstPage() {
  const params = {
    current: 1,
    size: PAGE_SIZE
  }
  // 如果选中了特定类型，则传递 type 参数
  if (selectedType.value !== null) {
    params.type = selectedType.value
  }
  getMemoryPageList(params).then((res) => {
    if (res.success) {
      memoryList.value = res.data || []
      current.value = res.current || 1
      total.value = res.total || 0
      pages.value = res.pages || 1
      noMore.value = current.value >= pages.value
      // 优先根据 URL 中的 id 参数定位，否则默认选中第一条
      if (!selectedMemory.value) {
        const targetId = route.query.id
        if (targetId) {
          selectItemById(targetId)
        } else {
          selectFirstItem()
        }
      }
    }
  })
}

// 加载下一页（追加数据）
function loadNextPage() {
  if (loading.value || noMore.value) return
  const nextPage = current.value + 1
  if (nextPage > pages.value) {
    noMore.value = true
    return
  }
  loading.value = true
  const params = {
    current: nextPage,
    size: PAGE_SIZE
  }
  // 如果选中了特定类型，则传递 type 参数
  if (selectedType.value !== null) {
    params.type = selectedType.value
  }
  getMemoryPageList(params).then((res) => {
    if (res.success) {
      const newGroups = res.data || []
      memoryList.value = mergeGroups(memoryList.value, newGroups)
      current.value = res.current || nextPage
      total.value = res.total || 0
      pages.value = res.pages || 1
      noMore.value = current.value >= pages.value
    }
  }).finally(() => {
    loading.value = false
  })
}

// 合并分组数据：同 recordTime 的 list 合并，保持月份倒序
function mergeGroups(existing, incoming) {
  const groupMap = new Map()
  // 先放入已有分组
  for (const group of existing) {
    groupMap.set(group.recordTime, [...group.list])
  }
  // 合并新数据
  for (const group of incoming) {
    if (groupMap.has(group.recordTime)) {
      groupMap.get(group.recordTime).push(...group.list)
    } else {
      groupMap.set(group.recordTime, [...group.list])
    }
  }
  // 按 recordTime 倒序排列
  return Array.from(groupMap.entries())
    .sort(([a], [b]) => b.localeCompare(a))
    .map(([recordTime, list]) => ({ recordTime, list }))
}

// 选中某条记录
function selectItem(item) {
  selectedMemory.value = item
  selectedMemoryId.value = item.id
}

// 自动选中第一个分组的第一条记录
function selectFirstItem() {
  const firstGroup = memoryList.value?.[0]
  if (firstGroup?.list?.length > 0) {
    selectItem(firstGroup.list[0])
  } else {
    selectedMemory.value = null
    selectedMemoryId.value = ''
  }
}

// 根据 ID 从所有分组中查找并选中对应记录
function selectItemById(id) {
  for (const group of memoryList.value) {
    const found = group.list?.find(item => item.id === id)
    if (found) {
      selectItem(found)
      return
    }
  }
  // 未找到时回退选中第一条
  selectFirstItem()
}

// 时间轴滚动监听：接近底部时加载下一页
function onTimelineScroll() {
  if (loading.value || noMore.value) return
  const el = timelineRef.value
  if (!el) return
  // 距离底部小于 100px 时触发加载
  if (el.scrollTop + el.clientHeight >= el.scrollHeight - 100) {
    loadNextPage()
  }
}

// 日期格式化：从 YYYY-MM 提取年份
function getYear(monthStr) {
  if (!monthStr) return ''
  return monthStr.split('-')[0]
}

// 日期格式化：从 YYYY-MM 提取月份数字
function getMonthNumber(monthStr) {
  if (!monthStr) return ''
  const parts = monthStr.split('-')
  return parts[1] ? `${parseInt(parts[1], 10)}月` : monthStr
}

// 日期格式化：YYYY-MM-DD → MM-DD
function formatDateShort(dateStr) {
  if (!dateStr) return ''
  return dateStr.slice(5)
}

// 日期格式化：YYYY-MM-DD → YYYY年MM月DD日
function formatFullDate(dateStr) {
  if (!dateStr) return ''
  const [year, month, day] = dateStr.split('-')
  return `${year}年${parseInt(month, 10)}月${parseInt(day, 10)}日`
}

// 分享链接：复制当前记录的链接到剪贴板
function shareMemory() {
  if (!selectedMemory.value) return
  const url = `${window.location.origin}/blog/memory/list?id=${selectedMemory.value.id}`
  navigator.clipboard.writeText(url).then(() => {
    showMessage('链接已复制，快去分享吧~')
  }).catch(() => {
    showMessage('复制失败，请手动复制', 'error')
  })
}

// 切换类型
function changeType(typeId) {
  selectedType.value = typeId
}

// 加载类型列表
function loadTypeList() {
  getMemoryTypeList().then((res) => {
    if (res.success && res.data) {
      const types = res.data.map(item => {
        const key = Object.keys(item)[0]
        return { id: Number(key), name: item[key] }
      })
      typeOptions.value = [{ id: null, name: '全部' }, ...types]
    }
  })
}

// 初始加载
loadTypeList()
loadFirstPage()
</script>

<style scoped>
/* 时间轴 & 内容面板滚动条 */
.timeline-scroll::-webkit-scrollbar,
.content-scroll-area::-webkit-scrollbar {
  width: 4px;
}

.timeline-scroll::-webkit-scrollbar-track {
  background: transparent;
}

.timeline-scroll::-webkit-scrollbar-thumb,
.content-scroll-area::-webkit-scrollbar-thumb {
  background-color: #d1d5db;
  border-radius: 4px;
}
</style>
