<template>
  <main class="flex min-h-screen items-stretch bg-white dark:bg-gray-950">
    <section class="hidden w-1/2 flex-col justify-center bg-[#17201c] px-12 text-white md:flex lg:px-20">
      <BrandMark size="large" />
      <p class="mt-8 font-mono text-xs font-semibold tracking-[0.24em] text-emerald-300">TERMINAL NOTES</p>
      <h1 class="mt-3 text-4xl font-bold">后台登录</h1>
      <p class="mt-4 max-w-sm text-sm leading-7 text-emerald-100/70">管理文章、知识库和站点内容。</p>
    </section>

    <section class="flex w-full flex-col justify-center px-6 py-10 sm:px-12 md:w-1/2 lg:px-20">
      <div class="mx-auto w-full max-w-sm">
        <div class="mb-10 flex items-center justify-between">
          <NuxtLink to="/" class="text-sm text-gray-500 hover:text-accent">返回博客</NuxtLink>
          <button type="button" class="theme-btn" aria-label="切换主题" title="切换主题" @click="toggleDark">
            <el-icon><Moon v-if="!isDark" /><Sunny v-else /></el-icon>
          </button>
        </div>

        <h2 class="text-3xl font-bold text-gray-900 dark:text-white">欢迎回来</h2>
        <p class="mt-2 text-sm text-gray-500 dark:text-gray-400">使用管理员账号登录控制台。</p>

        <el-form ref="formRef" :model="form" :rules="rules" class="mt-8" label-position="top" @submit.prevent>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" clearable placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" size="large" type="password" show-password clearable placeholder="请输入密码" @keyup.enter="submit" />
          </el-form-item>
          <el-button class="mt-2 w-full" size="large" type="primary" :loading="loading" @click="submit">
            登录
          </el-button>
        </el-form>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Moon, Sunny } from '@element-plus/icons-vue'
import BrandMark from '~/components/BrandMark.vue'
import { adminLogin } from '~/composables/useAdminAuth'
import { setToken } from '~/composables/useCookie'
import { useDarkMode } from '~/composables/useDarkMode'
import { showMessage } from '~/composables/useUtil'
import { useUserStore } from '~/stores/user'
import { usePageSeo } from '~/composables/usePageSeo'

definePageMeta({
  layout: false,
  middleware: 'auth'
})

const { isDark, toggle: toggleDark } = useDarkMode()
const userStore = useUserStore()
const formRef = ref<any>(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const submit = async () => {
  if (loading.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res: any = await adminLogin(form.username, form.password)
    if (!res?.success) {
      showMessage(res?.message || '登录失败', 'error')
      return
    }
    setToken(res.data?.token || '')
    await userStore.setUserInfo()
    showMessage('登录成功')
    await navigateTo('/admin')
  } catch {
    showMessage('登录失败，请稍后重试', 'error')
  } finally {
    loading.value = false
  }
}

usePageSeo({
  title: '后台登录',
  description: '终端旁的碎语后台登录。',
  canonicalPath: '/login',
  noindex: true
})
</script>

<style scoped>
:deep(.el-button--primary) {
  border: 0;
  background: #10b981;
}

:deep(.el-button--primary:hover) {
  background: #059669;
}
</style>
