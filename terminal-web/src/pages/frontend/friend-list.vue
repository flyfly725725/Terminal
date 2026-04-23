<template>
  <div class="flex flex-col min-h-screen">
    <Header></Header>

    <!-- 主内容区域 -->
    <main class="container max-w-5xl mx-auto px-4 py-8 flex-grow">
      <!-- 页面标题 -->
      <div class="text-center mb-10">
        <h1 class="text-4xl font-bold mb-3 bg-gradient-to-r from-purple-600 to-blue-500 bg-clip-text text-transparent">Friends</h1>
        <p class="text-gray-500 dark:text-gray-400">交换一个链接，连接一个世界</p>
      </div>

      <!-- 站长信息卡片 -->
      <div class="max-w-2xl mx-auto mb-10">
        <div class="bg-white rounded-xl border border-gray-200 p-6 flex items-center space-x-4 dark:bg-gray-800 dark:border-gray-700">
          <img :src="ownerInfo.logo || defaultLogo" class="w-20 h-20 rounded-full" alt="Blogger">
          <div>
            <h3 class="text-xl font-bold text-gray-900 dark:text-white">{{ ownerInfo.name }}</h3>
            <p class="text-gray-500 mt-1 dark:text-gray-400">{{ ownerInfo.description || '热爱技术，分享经验' }}</p>
            <div class="flex items-center space-x-4 mt-3">
              <a v-if="ownerInfo.url" :href="ownerInfo.url" target="_blank" class="text-gray-400 hover:text-blue-600">
                <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
              </a>
              <a v-if="ownerInfo.email" :href="'mailto:' + ownerInfo.email" class="text-gray-400 hover:text-blue-600">
                <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 24 24"><path d="M20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/></svg>
              </a>
            </div>
          </div>
        </div>
      </div>

      <!-- 友链列表 -->
      <div class="mb-10">
        <h2 class="text-xl font-bold text-gray-900 mb-6 flex items-center dark:text-white">
          <svg class="w-6 h-6 mr-2 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"></path>
          </svg>
          友链列表
        </h2>
        <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          <div v-for="(friend, index) in friendLinkList" :key="index"
               class="bg-white border border-gray-200 rounded-xl p-6 transition-all duration-300 cursor-pointer hover:-translate-y-1 hover:shadow-lg hover:border-blue-500 dark:bg-gray-800 dark:border-gray-700"
               @click="openLink(friend.url)">
            <div class="flex flex-col items-center text-center">
              <img :src="friend.logo || defaultLogo" class="w-[72px] h-[72px] rounded-full object-cover border-2 border-gray-100 mb-4 transition-colors hover:border-blue-500" alt="">
              <h3 class="text-lg font-semibold text-gray-900 dark:text-white mb-2">{{ friend.name }}</h3>
              <p class="text-sm text-gray-500 dark:text-gray-400 line-clamp-2">{{ friend.description }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 申请友链说明 -->
      <div class="max-w-3xl mx-auto bg-gradient-to-r from-gray-50 to-gray-100 rounded-lg p-6 border-l-4 border-blue-500 dark:from-gray-800 dark:to-gray-700">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold text-gray-900 dark:text-white flex items-center">
            <svg class="w-6 h-6 mr-2 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            申请友链
          </h2>
          <button @click="openModal" class="px-4 py-2 bg-blue-500 hover:bg-blue-600 text-white text-sm font-medium rounded-lg transition-colors flex items-center">
            <svg class="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"></path>
            </svg>
            提交站点信息
          </button>
        </div>
        <div class="text-gray-600 dark:text-gray-300 space-y-3">
          <p class="flex items-start">
            <span class="text-green-500 mr-2">✓</span>
            <span>网站必须合法合规，内容积极向上</span>
          </p>
          <p class="flex items-start">
            <span class="text-green-500 mr-2">✓</span>
            <span>得有一定的文章内容（文章数目≥10），稳定运行一段时间（运行3个月）。</span>
          </p>
          <p class="flex items-start">
            <span class="text-green-500 mr-2">✓</span>
            <span>请先在您的网站上添加本站友链</span>
          </p>
          <p class="flex items-start">
            <span class="text-green-500 mr-2">✓</span>
            <span>网站有自己的专属域名（非免费子域名）</span>
          </p>
          <div class="mt-4 pt-4 border-t border-gray-300 dark:border-gray-600">
            <p class="text-gray-500 dark:text-gray-400">
              <span class="font-medium">📧 联系邮箱：</span>
              <a :href="'mailto:' + ownerInfo.email" class="text-blue-500 hover:underline">{{ ownerInfo.email || 'example@email.com' }}</a>
            </p>
          </div>
        </div>
      </div>
      <div class="max-w-3xl mx-auto bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg p-6 mt-6">
        <div class="flex items-start mb-4">
          <span class="text-green-500 mr-2 font-bold">✓</span>
          <span class="font-semibold text-gray-800 dark:text-gray-100Email">本站友链信息：</span>
        </div>
        <div class="grid grid-cols-1 gap-2 ml-6 text-gray-600 dark:text-gray-300">
          <p><span class="font-medium">站点名称：</span>终端旁的碎语</p>
          <p><span class="font-medium">Email：</span>flyfly725725@gmail.com</p>
          <p><span class="font-medium">站点链接：</span><a href="https://byfly.top" target="_blank" class="text-blue-500 hover:underline">https://byfly.top</a></p>
          <p><span class="font-medium">站点Logo：</span><a href="https://minio.byfly.top/blog/avatar.jpg" target="_blank" class="text-blue-500 hover:underline">https://minio.byfly.top/blog/avatar.jpg</a></p>
          <p><span class="font-medium">描述：</span>终端敲出逻辑，碎语写下心得。这里是技术人的自留地。</p>
        </div>
      </div>
    </main>

    <Footer></Footer>

    <!-- 提交友链弹窗 -->
    <div v-if="showModal" class="fixed inset-0 z-50 overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
      <div class="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
        <div class="fixed inset-0 bg-gray-900 bg-opacity-50 transition-opacity" aria-hidden="true" @click="closeModal"></div>
        <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
        <div class="inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
          <div class="bg-white dark:bg-gray-800 px-4 pt-5 pb-4 sm:p-6 sm:pb-4">
            <div class="sm:flex sm:items-start">
              <div class="mt-3 text-center sm:mt-0 sm:text-left w-full">
                <h3 class="text-lg leading-6 font-medium text-gray-900 dark:text-white mb-4" id="modal-title">
                  提交站点信息
                </h3>
                <div class="space-y-4">
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站名称 <span class="text-red-500">*</span></label>
                    <input v-model="form.name" @blur="validateField('name')" type="text" placeholder="请输入网站名称"
                           :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white', errors.name ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
                    <p v-if="errors.name" class="mt-1 text-sm text-red-500">{{ errors.name }}</p>
                  </div>
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站地址 <span class="text-red-500">*</span></label>
                    <input v-model="form.url" @blur="validateField('url')" type="url" placeholder="https://example.com"
                           :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white', errors.url ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
                    <p v-if="errors.url" class="mt-1 text-sm text-red-500">{{ errors.url }}</p>
                  </div>
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站Logo <span class="text-red-500">*</span></label>
                    <input v-model="form.logo" @blur="validateField('logo')" type="url" placeholder="https://example.com/logo.png"
                           :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white', errors.logo ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']">
                    <p v-if="errors.logo" class="mt-1 text-sm text-red-500">{{ errors.logo }}</p>
                  </div>
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">网站简介 <span class="text-gray-400 text-xs">({{ form.description.length }}/200)</span></label>
                    <textarea v-model="form.description" @blur="validateField('description')" rows="3" placeholder="请输入网站简介，最多200字"
                              :class="['w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white resize-none', errors.description ? 'border-red-500' : 'border-gray-300 dark:border-gray-600']"></textarea>
                    <p v-if="errors.description" class="mt-1 text-sm text-red-500">{{ errors.description }}</p>
                  </div>
                  <div>
                    <label class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">联系邮箱</label>
                    <input v-model="form.email" type="email" placeholder="your@email.com"
                           class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white">
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="bg-gray-50 dark:bg-gray-700 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
            <button @click="submitForm" type="button" class="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-blue-600 text-base font-medium text-white hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:ml-3 sm:w-auto sm:text-sm">
              提交
            </button>
            <button @click="closeModal" type="button" class="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 dark:border-gray-600 shadow-sm px-4 py-2 bg-white dark:bg-gray-800 text-base font-medium text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:mt-0 sm:ml-3 sm:w-auto sm:text-sm">
              取消
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import Header from '@/layouts/frontend/components/Header.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import { ref, onMounted, reactive } from 'vue'
import { getFriendLinkList, addFriendLink } from '@/api/frontend/friendlink'
import { ElMessage } from 'element-plus'

const defaultLogo = 'https://via.placeholder.com/72'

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
  logo: '',
  description: ''
})

const validateField = (field) => {
  if (field === 'name') {
    errors.name = form.value.name ? '' : '请输入网站名称'
  } else if (field === 'url') {
    errors.url = form.value.url ? '' : '请输入网站地址'
  } else if (field === 'logo') {
    errors.logo = form.value.logo ? '' : '请输入网站Logo'
  } else if (field === 'description') {
    if (!form.value.description) {
      errors.description = ''
    } else if (form.value.description.length > 200) {
      errors.description = '网站简介不能超过200字'
    } else {
      errors.description = ''
    }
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
  validateField('description')

  if (errors.name || errors.url || errors.logo || errors.description) {
    return
  }

  addFriendLink(form.value).then((res) => {
    if (res.success) {
      ElMessage.success('提交成功，请等待审核！')
      closeModal()
      form.value = {
        name: '',
        url: '',
        logo: '',
        description: '',
        email: ''
      }
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  })
}
</script>
