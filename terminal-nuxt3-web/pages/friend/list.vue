<template>
  <div>
    <Header></Header>
    <main class="max-w-4xl mx-auto px-4 py-6">
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold mb-2 text-gray-900 dark:text-white">Friends</h1>
        <p class="text-sm text-gray-500 dark:text-gray-400">交换一个链接，连接一个世界</p>
      </div>

      <div class="mb-8">
        <div class="bg-white dark:bg-gray-800 rounded-lg p-5 flex items-center gap-4">
          <img :src="ownerInfo.logo || defaultLogo" class="w-16 h-16 rounded-full" alt="Blogger">
          <div class="flex-1 min-w-0">
            <h3 class="text-base font-medium text-gray-900 dark:text-white">{{ ownerInfo.name }}</h3>
            <p class="text-sm text-gray-500 dark:text-gray-400 truncate">{{ ownerInfo.description || '热爱技术，分享经验' }}</p>
          </div>
        </div>
      </div>

      <div class="mb-8">
        <h2 class="text-base font-medium text-gray-900 dark:text-white mb-4">友链列表</h2>
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          <div v-for="(friend, index) in friendLinkList" :key="index"
               @click="openLink(friend.url)"
               class="bg-white dark:bg-gray-800 rounded-lg p-4 cursor-pointer hover:shadow-md transition-shadow">
            <div class="flex flex-col items-center text-center">
              <img :src="friend.logo || defaultLogo" class="w-14 h-14 rounded-full object-cover mb-3" alt="">
              <h3 class="text-sm font-medium text-gray-900 dark:text-white truncate w-full">{{ friend.name }}</h3>
              <p class="text-xs text-gray-400 mt-1 line-clamp-2">{{ friend.description }}</p>
            </div>
          </div>
        </div>
      </div>

      <div class="bg-white dark:bg-gray-800 rounded-lg p-5">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-base font-medium text-gray-900 dark:text-white">申请友链</h2>
          <button @click="openModal" class="px-3 py-1.5 bg-blue-500 hover:bg-blue-600 text-white text-xs rounded cursor-pointer">
            提交申请
          </button>
        </div>
        <div class="space-y-2 text-sm text-gray-600 dark:text-gray-300">
          <p>• 网站必须合法合规，内容积极向上</p>
          <p>• 有一定的文章内容（文章数目≥10）</p>
          <p>• 请先在您的网站上添加本站友链</p>
          <p>• 网站有自己的专属域名（非免费子域名）</p>
          <p>📧 联系邮箱：<a :href="'mailto:' + ownerInfo.email" class="text-blue-500 hover:underline">{{ ownerInfo.email || 'example@email.com' }}</a></p>
        </div>
      </div>

      <div class="bg-gray-50 dark:bg-gray-800/50 rounded-lg p-4 mt-4">
        <h3 class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">本站友链信息</h3>
        <div class="text-xs text-gray-500 dark:text-gray-400 space-y-1">
          <p><span class="font-medium">站点名称：</span>{{ ownerInfo.name }}</p>
          <p><span class="font-medium">站点链接：</span>{{ ownerInfo.url }}</p>
          <p><span class="font-medium">站点Logo：</span>https://minio.byfly.top/blog/avatar.jpg</p>
          <p><span class="font-medium">描述：</span>{{ ownerInfo.description }}</p>
        </div>
      </div>
    </main>
    <Footer></Footer>

    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
      <div class="bg-white dark:bg-gray-800 rounded-lg w-full max-w-md mx-4">
        <div class="p-5">
          <h3 class="text-base font-medium text-gray-900 dark:text-white mb-4">提交站点信息</h3>
          <div class="space-y-4">
            <div>
              <label class="block text-sm text-gray-700 dark:text-gray-300 mb-1">网站名称 *</label>
              <input v-model="form.name" type="text" placeholder="请输入网站名称"
                     class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 dark:text-white">
            </div>
            <div>
              <label class="block text-sm text-gray-700 dark:text-gray-300 mb-1">网站地址 *</label>
              <input v-model="form.url" type="url" placeholder="https://example.com"
                     class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 dark:text-white">
            </div>
            <div>
              <label class="block text-sm text-gray-700 dark:text-gray-300 mb-1">网站Logo *</label>
              <input v-model="form.logo" type="url" placeholder="https://example.com/logo.png"
                     class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 dark:text-white">
            </div>
            <div>
              <label class="block text-sm text-gray-700 dark:text-gray-300 mb-1">网站简介</label>
              <textarea v-model="form.description" rows="3" placeholder="请输入网站简介"
                        class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 dark:text-white resize-none"></textarea>
            </div>
            <div>
              <label class="block text-sm text-gray-700 dark:text-gray-300 mb-1">联系邮箱</label>
              <input v-model="form.email" type="email" placeholder="your@email.com"
                     class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 dark:text-white">
            </div>
          </div>
        </div>
        <div class="flex gap-3 p-4 border-t border-gray-200 dark:border-gray-700">
          <button @click="submitForm" class="flex-1 px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600 cursor-pointer">提交</button>
          <button @click="closeModal" class="flex-1 px-4 py-2 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-lg hover:bg-gray-200 dark:hover:bg-gray-600 cursor-pointer">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import Header from '~/components/Header.vue'
import Footer from '~/components/Footer.vue'
import { getFriendLinkList, addFriendLink } from '~/composables/useFriendLink'
import { ElMessage } from 'element-plus'

const defaultLogo = 'https://minio.byfly.top/blog/avatar.jpg'

const ownerInfo = ref<any>({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const friendLinkList = ref<any[]>([])
const showModal = ref(false)
const form = ref({
  name: '',
  url: '',
  logo: '',
  description: '',
  email: ''
})

const openModal = () => {
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  form.value = { name: '', url: '', logo: '', description: '', email: '' }
}

onMounted(() => {
  getFriendLinkList().then((res: any) => {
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

const openLink = (url: string) => {
  if (url) window.open(url, '_blank')
}

const submitForm = () => {
  if (!form.value.name || !form.value.url || !form.value.logo) {
    ElMessage.error('请填写必填项')
    return
  }
  addFriendLink(form.value).then((res: any) => {
    if (res.success) {
      ElMessage.success('提交成功，请等待审核！')
      closeModal()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  })
}
</script>
