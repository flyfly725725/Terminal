<template>
  <Header></Header>

  <!-- 主内容区域 -->
  <main class="flex-1 max-w-4xl mx-auto w-full px-5 py-10">
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-10">

      <!-- 左侧：友链列表 -->
      <div class="lg:col-span-2">
        <!-- 加载状态 -->
        <div v-if="loading" class="flex flex-col items-center justify-center py-20">
          <div class="w-8 h-8 border-2 border-gray-300 border-t-accent rounded-full animate-spin"></div>
        </div>

        <!-- 内容区域 -->
        <template v-else>
          <!-- 友链卡片网格 -->
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div v-for="(friend, index) in friendLinkList" :key="index" class="fade-in">
              <div @click="openLink(friend.url)" class="friend-card cursor-pointer">
                <div class="flex items-start gap-3">
                  <img :src="friend.logo || defaultLogo" class="friend-avatar" alt="">
                  <div class="flex-1 min-w-0">
                    <div class="friend-name">{{ friend.name }}</div>
                    <div class="friend-url">{{ friend.url }}</div>
                    <div v-if="friend.description" class="friend-desc mt-1">{{ friend.description }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-if="friendLinkList.length === 0" class="flex flex-col items-center justify-center py-20">
            <svg class="w-20 h-20 text-gray-300 dark:text-gray-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z"/></svg>
            <p class="text-gray-400">暂无友链</p>
          </div>

          <!-- 申请友链说明 -->
          <div class="card p-5 mt-8 fade-in" style="animation-delay: 0.3s">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">申请友链</h3>
            <div class="text-sm text-gray-500 dark:text-gray-400 space-y-2">
              <p>网站必须合法合规，内容积极向上</p>
              <p>得有一定的文章内容（文章数目≥10），稳定运行一段时间（运行3个月）</p>
              <p>请先在您的网站上添加本站友链</p>
              <p>网站有自己的专属域名（非免费子域名）</p>
            </div>
            <div class="mt-4 pt-4 border-t border-gray-100 dark:border-gray-800">
              <div class="flex items-center justify-between">
                <span class="text-xs text-gray-400">
                  联系邮箱：<a :href="'mailto:' + ownerInfo.email" class="text-accent hover:underline">{{ ownerInfo.email || 'example@email.com' }}</a>
                </span>
                <button @click="openModal" class="px-4 py-2 text-sm text-accent border border-accent rounded-lg hover:bg-accent hover:text-white transition-colors">
                  提交站点信息
                </button>
              </div>
            </div>
          </div>

          <!-- 本站友链信息 -->
          <div class="card p-5 mt-4 fade-in" style="animation-delay: 0.35s">
            <h3 class="text-sm font-semibold text-gray-900 dark:text-white mb-3">本站友链信息</h3>
            <div class="text-xs text-gray-500 dark:text-gray-400 space-y-1 font-mono">
              <p>name: {{ ownerInfo.name }}</p>
              <p>url: {{ ownerInfo.url }}</p>
              <p>logo: {{ ownerInfo.logo }}</p>
              <p>desc: {{ ownerInfo.description }}</p>
            </div>
          </div>
        </template>
      </div>

      <!-- 右侧边栏 -->
      <aside class="space-y-6">
        <UserInfoCard></UserInfoCard>
        <CategoryListCard></CategoryListCard>
        <TagListCard></TagListCard>
      </aside>
    </div>
  </main>

  <Footer></Footer>

  <!-- 提交友链弹窗 -->
  <div v-if="showModal" class="fixed inset-0 z-50 overflow-y-auto">
    <div class="flex items-center justify-center min-h-screen px-4">
      <div class="fixed inset-0 bg-gray-900 bg-opacity-50 backdrop-blur-sm" @click="closeModal"></div>
      <div class="relative bg-white dark:bg-gray-800 rounded-xl shadow-xl max-w-md w-full p-6">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-white mb-4">提交站点信息</h3>
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站名称 <span class="text-red-500">*</span></label>
            <input v-model="form.name" @blur="validateField('name')" type="text" placeholder="请输入网站名称"
                   :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-accent dark:bg-gray-700 dark:text-white', errors.name ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
            <p v-if="errors.name" class="mt-1 text-sm text-red-500">{{ errors.name }}</p>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站地址 <span class="text-red-500">*</span></label>
            <input v-model="form.url" @blur="validateField('url')" type="url" placeholder="https://example.com"
                   :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-accent dark:bg-gray-700 dark:text-white', errors.url ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
            <p v-if="errors.url" class="mt-1 text-sm text-red-500">{{ errors.url }}</p>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站Logo <span class="text-red-500">*</span></label>
            <input v-model="form.logo" @blur="validateField('logo')" type="url" placeholder="https://example.com/logo.png"
                   :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-accent dark:bg-gray-700 dark:text-white', errors.logo ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
            <p v-if="errors.logo" class="mt-1 text-sm text-red-500">{{ errors.logo }}</p>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站简介</label>
            <textarea v-model="form.description" rows="3" placeholder="请输入网站简介"
                      class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent dark:bg-gray-700 dark:text-white resize-none"></textarea>
          </div>
          <div>
            <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">联系邮箱</label>
            <input v-model="form.email" type="email" placeholder="your@email.com"
                   class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:outline-none focus:ring-2 focus:ring-accent dark:bg-gray-700 dark:text-white">
          </div>
        </div>
        <div class="flex justify-end gap-3 mt-6">
          <button @click="closeModal" class="px-4 py-2 text-sm text-gray-500 border border-gray-300 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors">取消</button>
          <button @click="submitForm" class="px-4 py-2 text-sm text-white bg-accent rounded-lg hover:bg-accent/90 transition-colors">提交</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import { ref, onMounted, reactive } from 'vue'
import { getFriendLinkList, addFriendLink } from '@/api/frontend/friendlink'
import { ElMessage } from 'element-plus'

const defaultLogo = 'https://via.placeholder.com/72'
const loading = ref(true)

const ownerInfo = ref({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const friendLinkList = ref([])
const showModal = ref(false)
const form = ref({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const errors = reactive({
  name: '',
  url: '',
  logo: ''
})

const validateField = (field) => {
  if (field === 'name') {
    errors.name = form.value.name ? '' : '请输入网站名称'
  } else if (field === 'url') {
    errors.url = form.value.url ? '' : '请输入网站地址'
  } else if (field === 'logo') {
    errors.logo = form.value.logo ? '' : '请输入网站Logo'
  }
}

const openModal = () => {
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  Object.keys(errors).forEach(key => errors[key] = '')
}

onMounted(() => {
  getFriendLinkList().then((res) => {
    if (res.success) {
      const data = res.data
      ownerInfo.value = {
        name: data.name || '',
        url: data.url || '',
        logo: data.logo || defaultLogo,
        description: data.description || '',
        email: data.email || ''
      }
      friendLinkList.value = data.friendLinkList || []
    }
  }).finally(() => {
    loading.value = false
  })
})

const openLink = (url) => {
  if (url) {
    window.open(url, '_blank')
  }
}

const submitForm = () => {
  validateField('name')
  validateField('url')
  validateField('logo')

  if (errors.name || errors.url || errors.logo) {
    return
  }

  addFriendLink(form.value).then((res) => {
    if (res.success) {
      ElMessage.success('提交成功，请等待审核！')
      closeModal()
      form.value = { name: '', url: '', logo: '', description: '', email: '' }
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  })
}
</script>
