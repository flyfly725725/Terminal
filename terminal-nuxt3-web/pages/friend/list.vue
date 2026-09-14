<template>
  <div class="page-shell">
  <Header />

  <main class="mx-auto w-full max-w-4xl flex-1 px-5 py-10">
    <h1 class="sr-only">友情链接</h1>
    <div class="grid grid-cols-1 gap-10 lg:grid-cols-3">
      <section class="lg:col-span-2" aria-label="友情链接">
        <div v-if="pending" class="flex flex-col items-center justify-center py-20">
          <div class="h-8 w-8 animate-spin rounded-full border-2 border-gray-300 border-t-accent"></div>
        </div>

        <template v-else>
          <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <a
              v-for="friend in friendLinks"
              :key="friend.id || friend.url"
              :href="friend.url"
              target="_blank"
              rel="noopener noreferrer"
              class="friend-card"
            >
              <div class="flex items-start gap-3">
                <img
                  :src="friend.logo || defaultLogo"
                  :alt="String(friend.name || '') + 'Logo'"
                  width="44"
                  height="44"
                  class="friend-avatar object-cover"
                  loading="lazy"
                >
                <div class="min-w-0 flex-1">
                  <h2 class="friend-name truncate">{{ friend.name }}</h2>
                  <p class="friend-url truncate">{{ friend.url }}</p>
                  <p v-if="friend.description" class="friend-desc mt-1">{{ friend.description }}</p>
                </div>
              </div>
            </a>
          </div>

          <div v-if="!friendLinks.length" class="flex flex-col items-center justify-center py-20">
            <svg class="mb-4 h-20 w-20 text-gray-300 dark:text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24" aria-hidden="true"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z"/></svg>
            <p class="text-gray-400">暂无友链</p>
          </div>

          <section class="card mt-8 p-5">
            <div class="flex items-center justify-between gap-4">
              <h2 class="text-sm font-semibold text-gray-900 dark:text-white">申请友链</h2>
              <button type="button" class="px-4 py-2 text-sm text-accent transition-colors hover:underline" @click="showModal = true">提交站点信息</button>
            </div>
            <div class="space-y-2 text-sm text-gray-500 dark:text-gray-400">
              <p>网站必须合法合规，内容积极向上</p>
              <p>得有一定的文章内容（文章数≥10），稳定运行一段时间（运行3个月）</p>
              <p>请先在您的网站上添加本站友链</p>
              <p>网站有自己的专属域名（非免费子域名）</p>
            </div>
            <div class="mt-4 border-t border-gray-100 pt-4 dark:border-gray-800">
              <div class="flex items-center">
                <span class="text-xs text-gray-400">
                  联系邮箱：<a :href="'mailto:' + (ownerInfo.email || '')" class="text-accent hover:underline">{{ ownerInfo.email || 'example@email.com' }}</a>
                </span>
              </div>
            </div>
          </section>

          <section class="card mt-4 p-5">
            <h2 class="mb-3 text-sm font-semibold text-gray-900 dark:text-white">本站友链信息</h2>
            <div class="space-y-1 break-all font-mono text-xs text-gray-500 dark:text-gray-400">
              <p>name: {{ ownerInfo.name }}</p>
              <p>url: {{ ownerInfo.url }}</p>
              <p>logo: {{ ownerInfo.logo }}</p>
              <p>desc: {{ ownerInfo.description }}</p>
            </div>
          </section>
        </template>
      </section>

      <aside class="space-y-6">
        <UserInfoCard />
        <CategoryListCard />
        <TagListCard />
      </aside>
    </div>
  </main>

  <Footer />

  <div v-if="showModal" class="fixed inset-0 z-[100] overflow-y-auto">
    <div class="flex min-h-screen items-center justify-center px-4">
      <div class="fixed inset-0 bg-gray-900 bg-opacity-50 backdrop-blur-sm" @click="closeModal"></div>
      <form class="relative w-full max-w-md rounded-xl bg-white p-6 shadow-xl dark:bg-gray-800" @submit.prevent="submitForm">
        <div class="flex items-center justify-between">
          <h2 class="text-lg font-semibold text-gray-900 dark:text-white">提交站点信息</h2>
          <button type="button" class="text-xl text-gray-400 hover:text-gray-900 dark:hover:text-white" aria-label="关闭弹窗" @click="closeModal">×</button>
        </div>
        <div class="mt-5 space-y-4">
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300">
            网站名称 <span class="text-red-500">*</span>
            <input v-model.trim="form.name" required maxlength="60" class="friend-form-input" placeholder="请输入网站名称">
          </label>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300">
            网站地址 <span class="text-red-500">*</span>
            <input v-model.trim="form.url" required type="url" class="friend-form-input" placeholder="https://example.com">
          </label>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300">
            网站Logo <span class="text-red-500">*</span>
            <input v-model.trim="form.logo" required type="url" class="friend-form-input" placeholder="https://example.com/logo.png">
          </label>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300">
            网站简介
            <textarea v-model.trim="form.description" maxlength="200" rows="3" class="friend-form-input resize-none" placeholder="请输入网站简介"></textarea>
          </label>
          <label class="block text-sm font-medium text-gray-700 dark:text-gray-300">
            联系邮箱
            <input v-model.trim="form.email" type="email" class="friend-form-input" placeholder="your@email.com">
          </label>
        </div>
        <div class="mt-6 flex justify-end gap-3">
          <button type="button" class="rounded-lg border border-gray-300 px-4 py-2 text-sm text-gray-500 transition-colors hover:bg-gray-50 dark:border-gray-600 dark:hover:bg-gray-700" @click="closeModal">取消</button>
          <button type="submit" class="rounded-lg bg-accent px-4 py-2 text-sm text-white transition-colors hover:bg-emerald-600" :disabled="submitting">{{ submitting ? '提交中...' : '提交' }}</button>
        </div>
      </form>
    </div>
  </div>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import CategoryListCard from '~/components/CategoryListCard.vue'
import Footer from '~/components/Footer.vue'
import Header from '~/components/Header.vue'
import TagListCard from '~/components/TagListCard.vue'
import UserInfoCard from '~/components/UserInfoCard.vue'
import { getFriendLinkList, submitFriendLink } from '~/composables/useFriendLink'
import { usePageSeo } from '~/composables/usePageSeo'
import { showMessage } from '~/composables/useUtil'

const defaultLogo = '/favicon.svg'
const emptyOwner = { name: '', url: '', logo: '', description: '', email: '' }
const { data: friendData, pending } = await useAsyncData<{ owner: any; links: any[] }>('friend-links', async () => {
  try {
    const res: any = await getFriendLinkList()
    const data = res?.success ? (res.data || {}) : {}
    return { owner: { ...emptyOwner, ...data }, links: data.friendLinkList || [] }
  } catch {
    return { owner: emptyOwner, links: [] }
  }
}, {
  default: () => ({ owner: emptyOwner, links: [] })
})

const ownerInfo = computed(() => friendData.value?.owner || emptyOwner)
const friendLinks = computed(() => friendData.value?.links || [])
const showModal = ref(false)
const submitting = ref(false)
const form = reactive({ name: '', url: '', logo: '', description: '', email: '' })

const closeModal = () => {
  showModal.value = false
  Object.assign(form, { name: '', url: '', logo: '', description: '', email: '' })
}

const submitForm = async () => {
  submitting.value = true
  try {
    const res: any = await submitFriendLink(form)
    if (!res?.success) {
      showMessage(res?.message || '提交失败', 'error')
      return
    }
    showMessage('提交成功，请等待审核')
    closeModal()
  } finally {
    submitting.value = false
  }
}

usePageSeo({
  title: '友情链接',
  description: '终端旁的碎语友情链接与友链申请。',
  canonicalPath: '/friend/list'
})
</script>

<style scoped>
.friend-form-input {
  display: block;
  width: 100%;
  margin-top: 4px;
  padding: 8px 12px;
  color: #1f2937;
  background: #fff;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  outline: none;
  font-size: 14px;
}

.friend-form-input:focus {
  border-color: #10b981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, .12);
}

.dark .friend-form-input {
  color: #e5e7eb;
  background: #1f2937;
  border-color: #4b5563;
}
</style>
