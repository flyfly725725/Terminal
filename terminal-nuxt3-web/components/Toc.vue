<template>
  <aside v-if="titles.length" class="wiki-toc" aria-label="文章目录">
    <h2 class="flex items-center gap-2">文章目录</h2>
    <div class="wiki-toc-list border-l-2 border-gray-200 dark:border-gray-700">
      <ul>
        <li v-for="title in titles" :key="title.id" :class="{ active: title.index === activeHeadingIndex }">
          <a
            :href="`#${title.id}`"
            :class="{ active: title.index === activeHeadingIndex }"
            :aria-current="title.index === activeHeadingIndex ? 'location' : undefined"
            @click.prevent="scrollToView(title.offsetTop)"
          >
            {{ title.text }}
          </a>
          <ul v-if="title.children.length">
            <li v-for="child in title.children" :key="child.id" :class="{ active: child.index === activeHeadingIndex }">
              <a
                :href="`#${child.id}`"
                :class="{ active: child.index === activeHeadingIndex }"
                :aria-current="child.index === activeHeadingIndex ? 'location' : undefined"
                @click.prevent="scrollToView(child.offsetTop)"
              >
                {{ child.text }}
              </a>
            </li>
          </ul>
        </li>
      </ul>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

type TocHeading = {
  id: string
  index: number
  text: string
  offsetTop: number
  children: TocHeading[]
}

const titles = ref<TocHeading[]>([])
const activeHeadingIndex = ref(-1)
let observer: MutationObserver | null = null
let retryTimer: ReturnType<typeof window.setTimeout> | null = null
const imageHandlers = new Map<HTMLImageElement, () => void>()

const getContainer = () => document.querySelector<HTMLElement>('.article-content, .article-body')

const updateOffsets = (container: HTMLElement) => {
  const allHeadings = container.querySelectorAll<HTMLElement>('h2, h3')
  allHeadings.forEach((heading) => {
    const id = heading.id || ''
    const item = titles.value.flatMap(title => [title, ...title.children]).find(title => title.id === id)
    if (item) item.offsetTop = heading.getBoundingClientRect().top + window.scrollY - 95
  })
}

const initTocData = (container: HTMLElement) => {
  const headings = Array.from(container.querySelectorAll<HTMLElement>('h2, h3'))
  const nextTitles: TocHeading[] = []
  let index = 1
  let parent: TocHeading | null = null

  for (const heading of headings) {
    if (!heading.id) heading.id = `toc-section-${index}`
    const item = {
      id: heading.id,
      index,
      text: heading.textContent?.trim() || '未命名章节',
      offsetTop: heading.getBoundingClientRect().top + window.scrollY - 95,
      children: [] as TocHeading[]
    }
    if (heading.tagName === 'H2' || !parent) {
      nextTitles.push(item)
      parent = item
    } else {
      parent.children.push(item)
    }
    index += 1
  }

  titles.value = nextTitles
  updateActiveHeading()
}

const updateActiveHeading = () => {
  const flattened = titles.value.flatMap(title => [title, ...title.children])
  const visible = flattened.filter(item => window.scrollY >= item.offsetTop)
  activeHeadingIndex.value = visible.at(-1)?.index || flattened[0]?.index || -1
}

const attachImageHandlers = (container: HTMLElement) => {
  for (const [image, handler] of imageHandlers) image.removeEventListener('load', handler)
  imageHandlers.clear()
  container.querySelectorAll<HTMLImageElement>('img').forEach((image) => {
    const handler = () => initTocData(container)
    image.addEventListener('load', handler)
    imageHandlers.set(image, handler)
  })
}

const refresh = async () => {
  await nextTick()
  const container = getContainer()
  if (!container) return
  initTocData(container)
  attachImageHandlers(container)
}

const startObserver = () => {
  const container = getContainer()
  if (!container) {
    retryTimer = window.setTimeout(startObserver, 100)
    return
  }

  observer = new MutationObserver(() => refresh())
  observer.observe(container, { childList: true, subtree: true })
  refresh()
}

const scrollToView = (offsetTop: number) => {
  window.scrollTo({ top: Math.max(0, offsetTop), behavior: 'smooth' })
}

onMounted(() => {
  window.addEventListener('scroll', updateActiveHeading, { passive: true })
  startObserver()
})

onBeforeUnmount(() => {
  window.removeEventListener('scroll', updateActiveHeading)
  if (retryTimer) window.clearTimeout(retryTimer)
  observer?.disconnect()
  for (const [image, handler] of imageHandlers) image.removeEventListener('load', handler)
  imageHandlers.clear()
})
</script>

<style scoped>
.wiki-toc {
  position: sticky;
  top: 5.5rem;
  width: 100%;
  min-width: 16rem;
  margin-bottom: .75rem;
  color: #6b7280;
  font-size: 14px;
  line-height: 30px;
}

.wiki-toc h2 {
  margin: 0 0 .5rem;
  color: #1f2937;
  font-weight: 700;
}

.wiki-toc-list ul {
  margin: 0;
  padding: 0;
  list-style: none;
}

.wiki-toc-list li {
  min-width: 0;
}

.wiki-toc-list a {
  display: block;
  padding: 0 1.25rem;
  overflow-wrap: anywhere;
  color: #6b7280;
  text-decoration: none;
  transition: color .2s, background-color .2s, border-color .2s;
}

.wiki-toc-list > ul > li > a {
  border-left: 2px solid transparent;
}

.wiki-toc-list ul ul a {
  padding-left: 2.25rem;
  border-left: 2px solid transparent;
  font-size: 13px;
}

.wiki-toc-list a:hover,
.wiki-toc-list a.active {
  color: #0284c7;
  background: #f8fafc;
  border-left-color: #0284c7;
  font-weight: 700;
}

:global(.dark) .wiki-toc h2 {
  color: #e5e7eb;
}

:global(.dark) .wiki-toc-list a {
  color: #9ca3af;
}

:global(.dark) .wiki-toc-list a:hover,
:global(.dark) .wiki-toc-list a.active {
  color: #38bdf8;
  background: #1f2937;
  border-left-color: #38bdf8;
}
</style>
