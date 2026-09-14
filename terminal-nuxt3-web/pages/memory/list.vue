<template>
  <div class="memory-page flex min-h-screen flex-col">
    <Header />

    <main class="mx-auto w-full max-w-5xl flex-1 px-5 py-10">
      <section class="card mb-6 p-5">
        <div class="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 class="text-2xl font-semibold text-gray-900 dark:text-white">碎记</h1>
            <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">记录日常生活中的细碎片段，留住此刻的温度。</p>
          </div>
          <span class="inline-flex items-center rounded-full bg-blue-50 px-3 py-1 text-sm text-blue-600 dark:bg-blue-500/15 dark:text-blue-300">
            共 {{ displayTotal }} 条记录
          </span>
        </div>

        <div class="mt-4 flex flex-wrap gap-2" aria-label="碎记类型">
          <NuxtLink
            v-for="type in typeOptions"
            :key="String(type.id)"
            :to="typeLink(type.id)"
            class="rounded-full border px-3 py-1.5 text-sm transition-all duration-200"
            :class="selectedType === type.id
              ? 'border-accent bg-accent text-white'
              : 'border-gray-200 bg-white text-gray-600 hover:border-accent hover:text-accent dark:border-gray-600 dark:bg-gray-700 dark:text-gray-300 dark:hover:border-accent'"
          >
            {{ type.name }}
          </NuxtLink>
        </div>
      </section>

      <div class="grid grid-cols-1 gap-4 md:grid-cols-4 md:h-[calc(100vh-13rem)]">
        <div class="min-h-0 md:col-span-1">
          <div
            v-if="pending && !memoryGroups.length"
            class="flex h-full min-h-64 items-center justify-center rounded-lg border border-gray-100 bg-white text-sm text-gray-400 dark:border-gray-800 dark:bg-gray-900"
          >
            正在加载...
          </div>

          <div
            v-else-if="memoryGroups.length"
            ref="timelineRef"
            class="timeline-scroll h-full overflow-y-auto rounded-lg border border-gray-100 bg-white px-4 pb-4 dark:border-gray-800 dark:bg-gray-900"
            @scroll="onTimelineScroll"
          >
            <template v-for="(group, index) in memoryGroups" :key="group.recordTime">
              <div
                v-if="index === 0 || getYear(group.recordTime) !== getYear(memoryGroups[index - 1].recordTime)"
                class="sticky top-0 z-10 -mx-4 border-b border-gray-100 bg-white/95 px-4 pb-2 pt-4 backdrop-blur-sm dark:border-gray-800/50 dark:bg-gray-900/95"
              >
                <span class="select-none font-mono text-[14px] font-bold tracking-[0.2em] text-gray-400 dark:text-gray-500">
                  {{ getYear(group.recordTime) }}
                </span>
              </div>

              <div class="mb-5 mt-2 last:mb-0">
                <div class="mb-2 flex items-baseline justify-between border-b border-gray-100 pb-2 dark:border-gray-800">
                  <span class="text-lg font-bold text-gray-800 dark:text-gray-200">{{ getMonthNumber(group.recordTime) }}</span>
                  <span class="text-[12px] text-gray-500 dark:text-gray-600">{{ group.list?.length || 0 }}篇</span>
                </div>

                <NuxtLink
                  v-for="item in group.list || []"
                  :key="item.id"
                  :to="memoryLink(item.id)"
                  class="mb-1 block rounded-lg transition-all duration-200 last:mb-0"
                  :class="String(selectedMemoryId) === String(item.id)
                    ? 'bg-gray-50 dark:bg-gray-800'
                    : 'hover:bg-gray-50/60 dark:hover:bg-gray-800/50'"
                >
                  <div
                    class="border-l-[3px] px-3 py-2.5 transition-colors duration-200"
                    :class="String(selectedMemoryId) === String(item.id) ? 'border-accent' : 'border-transparent'"
                  >
                    <div
                      class="truncate text-[13px] leading-snug transition-colors duration-200"
                      :class="String(selectedMemoryId) === String(item.id)
                        ? 'font-semibold text-accent'
                        : 'text-gray-700 dark:text-gray-300'"
                    >
                      {{ item.title || '无标题' }}
                    </div>
                    <div class="mt-0.5 select-none font-mono text-[11px] text-gray-400 dark:text-gray-500">
                      {{ formatDateShort(item.recordTime) }}
                    </div>
                  </div>
                </NuxtLink>
              </div>
            </template>

            <div class="mt-4 pb-2">
              <div v-if="loadingMore" class="flex items-center justify-center gap-1.5 py-2" aria-label="正在加载更多">
                <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-gray-300 dark:bg-gray-600"></span>
                <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-gray-300 dark:bg-gray-600 [animation-delay:150ms]"></span>
                <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-gray-300 dark:bg-gray-600 [animation-delay:300ms]"></span>
              </div>
              <p v-else-if="noMore" class="py-2 text-center text-[11px] text-gray-300 dark:text-gray-600">— 没有更多了 —</p>
            </div>
          </div>

          <div
            v-else
            class="flex h-full min-h-64 flex-col items-center justify-center rounded-lg border border-gray-100 bg-white dark:border-gray-800 dark:bg-gray-900"
          >
            <svg class="h-20 w-20 text-gray-300 dark:text-gray-600" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M8 7V6a4 4 0 1 1 8 0v1m-9 4h10m-9 4h6M6 21h12a1 1 0 0 0 1-1V8a1 1 0 0 0-1-1H6a1 1 0 0 0-1 1v12a1 1 0 0 0 1 1Z" />
            </svg>
            <p class="mt-4 text-gray-400">这里暂时还没有内容哟~</p>
          </div>
        </div>

        <aside class="min-h-0 md:col-span-3">
          <div
            v-if="selectedMemory"
            class="flex h-full flex-col overflow-hidden rounded-lg border border-gray-100 bg-white dark:border-gray-800 dark:bg-gray-900"
          >
            <header class="flex-shrink-0 border-b border-gray-100 px-6 py-5 dark:border-gray-800">
              <div class="flex items-start justify-between gap-3">
                <h2 class="text-xl font-semibold text-gray-900 dark:text-white">{{ selectedMemory.title || '无标题' }}</h2>
                <button
                  type="button"
                  class="flex-shrink-0 rounded-md p-1.5 text-gray-400 transition-colors hover:bg-gray-100 hover:text-accent dark:hover:bg-gray-800"
                  title="分享链接"
                  aria-label="分享链接"
                  @click="shareMemory"
                >
                  <el-icon><Share /></el-icon>
                </button>
              </div>
              <time class="mt-2 block font-mono text-sm text-gray-500 dark:text-gray-400" :datetime="String(selectedMemory.recordTime || '')">
                {{ formatFullDate(selectedMemory.recordTime) }}
              </time>
            </header>
            <div class="content-scroll-area flex-1 overflow-y-auto p-6">
              <MdPreview
                editor-id="memory-preview"
                :model-value="selectedMemory.content || ''"
                :theme="isDark ? 'dark' : 'light'"
                preview-theme="github"
              />
            </div>
          </div>

          <div
            v-else
            class="flex h-full min-h-64 items-center justify-center rounded-lg border border-gray-100 bg-white dark:border-gray-800 dark:bg-gray-900"
          >
            <div class="p-12 text-center">
              <svg class="mx-auto mb-4 h-16 w-16 text-gray-300 dark:text-gray-600" aria-hidden="true" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M19.5 14.25v-2.625a3.375 3.375 0 0 0-3.375-3.375h-1.5A1.125 1.125 0 0 1 13.5 7.125v-1.5a3.375 3.375 0 0 0-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 0 0-9-9Z" />
              </svg>
              <p class="text-gray-400 dark:text-gray-500">请在左侧选择一条记录查看详情</p>
            </div>
          </div>
        </aside>
      </div>
    </main>

    <Footer />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { Share } from '@element-plus/icons-vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import { getMemoryDetail, getMemoryPageList, getMemoryTypeList } from '~/composables/useMemory'
import { useDarkMode } from '~/composables/useDarkMode'
import { usePageSeo } from '~/composables/usePageSeo'
import { showMessage } from '~/composables/useUtil'

type MemoryItem = {
  id?: string | number
  title?: string
  content?: string
  type?: number
  recordTime?: string
}

type MemoryGroup = {
  recordTime: string
  list: MemoryItem[]
}

type MemoryPage = {
  groups: MemoryGroup[]
  current: number
  pages: number
  total: number
}

type MemoryType = { id: number | null; name: string }

const route = useRoute()
const { isDark } = useDarkMode()
const emptyPage = (): MemoryPage => ({ groups: [], current: 1, pages: 1, total: 0 })

const selectedType = computed<number | null>(() => {
  if (route.query.type === undefined || route.query.type === '') return null
  const value = Number(route.query.type)
  return Number.isFinite(value) ? value : null
})
const selectedIdFromQuery = computed(() => String(route.query.id || ''))

const normalizePage = (res: any, pageNumber: number): MemoryPage => ({
  groups: Array.isArray(res?.data) ? res.data : [],
  current: Number(res?.current || pageNumber),
  pages: Number(res?.pages || 1),
  total: Number(res?.total || 0)
})

const loadPage = async (pageNumber: number, type: number | null) => {
  const params: Record<string, any> = { current: pageNumber, size: 20 }
  if (type !== null) params.type = type
  try {
    return normalizePage(await getMemoryPageList(params), pageNumber)
  } catch {
    return emptyPage()
  }
}

const { data: pageData, pending } = await useAsyncData<MemoryPage>(
  'memory-page',
  () => loadPage(1, selectedType.value),
  {
    default: emptyPage,
    watch: [selectedType]
  }
)

const { data: queriedMemory } = await useAsyncData<MemoryItem | null>(
  'memory-detail',
  async () => {
    if (!selectedIdFromQuery.value) return {}
    try {
      const res: any = await getMemoryDetail(selectedIdFromQuery.value)
      return res?.success ? res.data || {} : {}
    } catch {
      return {}
    }
  },
  {
    default: () => ({}),
    watch: [selectedIdFromQuery]
  }
)

const { data: typeData } = await useAsyncData<MemoryType[]>(
  'memory-types',
  async () => {
    try {
      const res: any = await getMemoryTypeList()
      const source = res?.success ? res.data : null
      if (!source) return []
      if (Array.isArray(source)) {
        return source.flatMap((item: any) => {
          if (item && typeof item === 'object' && 'id' in item && 'name' in item) {
            return [{ id: Number(item.id), name: String(item.name) }]
          }
          return item && typeof item === 'object'
            ? Object.entries(item).map(([id, name]) => ({ id: Number(id), name: String(name) }))
            : []
        }).filter((item: MemoryType) => Number.isFinite(item.id as number))
      }
      return typeof source === 'object'
        ? Object.entries(source).map(([id, name]) => ({ id: Number(id), name: String(name) }))
        : []
    } catch {
      return []
    }
  },
  { default: () => [] }
)

const memoryGroups = ref<MemoryGroup[]>([])
const currentPage = ref(1)
const totalPages = ref(1)
const total = ref(0)
const loadingMore = ref(false)
const timelineRef = ref<HTMLElement | null>(null)

watch(pageData, (value) => {
  const page = value || emptyPage()
  memoryGroups.value = page.groups || []
  currentPage.value = page.current || 1
  totalPages.value = page.pages || 1
  total.value = page.total || 0
}, { immediate: true })

const typeOptions = computed<MemoryType[]>(() => [{ id: null, name: '全部' }, ...(typeData.value || [])])
const selectedMemoryId = computed(() => selectedIdFromQuery.value || String(memoryGroups.value[0]?.list?.[0]?.id || ''))
const selectedMemory = computed<MemoryItem | null>(() => {
  if (queriedMemory.value?.id !== undefined && selectedIdFromQuery.value) return queriedMemory.value
  for (const group of memoryGroups.value) {
    const item = (group.list || []).find(entry => String(entry.id) === selectedMemoryId.value)
    if (item) return item
  }
  return null
})
const displayTotal = computed(() => {
  const loaded = memoryGroups.value.reduce((sum, group) => sum + (group.list?.length || 0), 0)
  return loaded || total.value || 0
})
const noMore = computed(() => currentPage.value >= totalPages.value)

const queryForType = (type: number | null) => type === null ? {} : { type: String(type) }
const typeLink = (type: number | null) => ({ path: '/memory/list', query: queryForType(type) })
const memoryLink = (id: string | number) => ({
  path: '/memory/list',
  query: { ...queryForType(selectedType.value), id: String(id) }
})

const mergeGroups = (existing: MemoryGroup[], incoming: MemoryGroup[]) => {
  const groupMap = new Map<string, MemoryItem[]>()
  for (const group of existing) groupMap.set(group.recordTime, [...(group.list || [])])
  for (const group of incoming) {
    const list = groupMap.get(group.recordTime) || []
    groupMap.set(group.recordTime, [...list, ...(group.list || [])])
  }
  return Array.from(groupMap.entries())
    .sort(([a], [b]) => b.localeCompare(a))
    .map(([recordTime, list]) => ({ recordTime, list }))
}

const loadNextPage = async () => {
  if (loadingMore.value || noMore.value || !import.meta.client) return
  loadingMore.value = true
  try {
    const nextPage = currentPage.value + 1
    const page = await loadPage(nextPage, selectedType.value)
    memoryGroups.value = mergeGroups(memoryGroups.value, page.groups)
    currentPage.value = page.current || nextPage
    totalPages.value = page.pages || totalPages.value
    total.value = page.total || total.value
  } finally {
    loadingMore.value = false
  }
}

const onTimelineScroll = () => {
  const element = timelineRef.value
  if (element && element.scrollTop + element.clientHeight >= element.scrollHeight - 100) loadNextPage()
}

const getYear = (value?: string) => value ? String(value).split('-')[0] : ''
const getMonthNumber = (value?: string) => {
  if (!value) return ''
  const month = String(value).split('-')[1]
  return month ? `${Number(month)}月` : String(value)
}
const formatDateShort = (value?: string) => value ? String(value).slice(5) : ''
const formatFullDate = (value?: string) => {
  if (!value) return ''
  const [year, month, day] = String(value).split('-')
  return year && month && day ? `${year}年${Number(month)}月${Number(day)}日` : String(value)
}

const toPlainText = (value: unknown, maxLength = 160) => {
  const text = String(value || '')
    .replace(/<[^>]*>/g, ' ')
    .replace(/!\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/\[([^\]]+)\]\([^)]*\)/g, '$1')
    .replace(/[\\`*_>#~|=-]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()

  return text.length > maxLength ? `${text.slice(0, maxLength - 3)}...` : text
}

const copyText = async (value: string) => {
  if (navigator.clipboard && window.isSecureContext) {
    await navigator.clipboard.writeText(value)
    return
  }
  const textarea = document.createElement('textarea')
  textarea.value = value
  textarea.style.position = 'fixed'
  textarea.style.opacity = '0'
  document.body.append(textarea)
  textarea.select()
  const copied = document.execCommand('copy')
  textarea.remove()
  if (!copied) throw new Error('复制失败')
}

const shareMemory = async () => {
  if (!selectedMemory.value || !import.meta.client) return
  try {
    const url = new URL('/memory/list', window.location.origin)
    url.searchParams.set('id', String(selectedMemory.value.id))
    await copyText(url.toString())
    showMessage('链接已复制，快去分享吧~')
  } catch {
    showMessage('复制失败，请手动复制', 'error')
  }
}

usePageSeo({
  title: computed(() => selectedMemory.value?.title ? `碎记：${selectedMemory.value.title}` : '碎记'),
  description: computed(() => toPlainText(selectedMemory.value?.content) || '记录日常生活中的细碎片段，留住此刻的温度。'),
  canonicalPath: computed(() => route.fullPath)
})
</script>

<style scoped>
.memory-page {
  background: #fafafa;
}

.dark .memory-page {
  background: #0a0a0a;
}

.timeline-scroll::-webkit-scrollbar,
.content-scroll-area::-webkit-scrollbar {
  width: 4px;
}

.timeline-scroll::-webkit-scrollbar-track,
.content-scroll-area::-webkit-scrollbar-track {
  background: transparent;
}

.timeline-scroll::-webkit-scrollbar-thumb,
.content-scroll-area::-webkit-scrollbar-thumb {
  background-color: #d1d5db;
  border-radius: 4px;
}

.dark .timeline-scroll::-webkit-scrollbar-thumb,
.dark .content-scroll-area::-webkit-scrollbar-thumb {
  background-color: #4b5563;
}

.content-scroll-area :deep(.md-editor-previewOnly) {
  min-height: 100%;
  background: transparent;
}

.content-scroll-area :deep(.md-editor-preview-wrapper) {
  background: transparent;
}

@media (max-width: 767px) {
  .content-scroll-area {
    min-height: 28rem;
  }
}
</style>
