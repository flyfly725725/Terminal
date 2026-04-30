<template>
  <div class="grid grid-cols-2 h-screen">
    <div class="col-span-2 order-2 p-10 md:col-span-1 md:order-1 bg-slate-900">
      <div class="flex justify-center items-center h-full flex-col animate__animated animate__bounceInLeft animate__fast">
        <h2 class="font-bold text-4xl mb-7 text-white">blog 博客登录</h2>
        <p class="text-white">主人，您来啦~请登录</p>
        <img src="~/assets/developer.png" class="w-1/2">
      </div>
    </div>
    <div class="col-span-2 order-1 md:col-span-1 md:order-2 bg-white">
      <div class="flex flex-col col-span-2 order-1 md:col-span-1 md:order-2 bg-white dark:bg-gray-800">
        <button type="button" class="switch ml-auto mt-4 mr-4" @click="toggleDark">
          <input id="switch" type="checkbox" v-model="isDark" />
          <span class="slider"></span>
          <span class="decoration"></span>
        </button>
      </div>
      <div class="flex justify-center items-center h-full flex-col animate__animated animate__bounceInRight animate__fast dark:bg-gray-800">
        <h1 class="font-bold text-4xl mb-5 dark:text-white">欢迎回来</h1>
        <div class="flex items-center justify-center mb-7 text-gray-400 space-x-2 dark:text-gray-500">
          <span class="h-[1px] w-16 bg-gray-200 dark:bg-gray-700"></span>
          <span>账号密码登录</span>
          <span class="h-[1px] w-16 bg-gray-200 dark:bg-gray-700"></span>
        </div>
        <el-form class="w-5/6 md:w-2/5" ref="formRef" :rules="rules" :model="form">
          <el-form-item prop="username">
            <el-input size="large" v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input size="large" type="password" v-model="form.password" placeholder="请输入密码"
                :prefix-icon="Lock" clearable show-password />
          </el-form-item>
          <el-form-item>
            <el-button class="w-full mt-2" size="large" :loading="loading" type="primary" @click="onSubmit">登录</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '~/composables/useArticle'
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { showMessage } from '~/composables/useUtil'
import { setToken } from '~/composables/useCookie'
import { useUserStore } from '~/stores/user'
import { useDark, useToggle } from '@vueuse/core'

definePageMeta({
  layout: false,
  middleware: 'auth'
})

useSeoMeta({ title: '登录' })

const userStore = useUserStore()
const isDark = useDark()
const toggleDark = useToggle(isDark)

const form = reactive({
  username: '',
  password: ''
})

const router = useRouter()
const loading = ref(false)
const formRef = ref(null)

const rules = {
  username: [
    { required: true, message: '用户名不能为空', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' }
  ]
}

const onSubmit = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (!valid) return false
    loading.value = true

    login(form.username, form.password).then(async (res: any) => {
      if (res.success) {
        showMessage('登录成功')
        const token = res.data.token
        setToken(token)
        await new Promise(resolve => setTimeout(resolve, 100))
        await userStore.setUserInfo()
        await navigateTo('/admin/index')
      } else {
        showMessage(res.message, 'error')
      }
    }).finally(() => {
      loading.value = false
    })
  })
}

const onKeyUp = (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    onSubmit()
  }
}

onMounted(() => {
  document.addEventListener('keyup', onKeyUp)
})

onBeforeUnmount(() => {
  document.removeEventListener('keyup', onKeyUp)
})
</script>

<style scoped>
.switch {
  font-size: 17px;
  position: relative;
  display: inline-block;
  width: 3.5em;
  height: 2em;
  cursor: pointer;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  --background: #20262c;
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--background);
  transition: 0.5s;
  border-radius: 30px;
}

.slider:before {
  position: absolute;
  content: "";
  height: 1.4em;
  width: 1.4em;
  border-radius: 50%;
  left: 10%;
  bottom: 15%;
  box-shadow: inset 8px -4px 0px 0px #ececd9, -4px 1px 4px 0px #dadada;
  background: var(--background);
  transition: 0.5s;
}

.decoration {
  position: absolute;
  content: "";
  height: 2px;
  width: 2px;
  border-radius: 50%;
  right: 20%;
  top: 15%;
  background: #e5f041e6;
  backdrop-filter: blur(10px);
  transition: all 0.5s;
  box-shadow: -7px 10px 0 #e5f041e6, 8px 15px 0 #e5f041e6, -17px 1px 0 #e5f041e6,
  -20px 10px 0 #e5f041e6, -7px 23px 0 #e5f041e6, -15px 25px 0 #e5f041e6;
}

input:checked ~ .decoration {
  transform: translateX(-20px);
  width: 10px;
  height: 10px;
  background: white;
  box-shadow: -12px 0 0 white, -6px 0 0 1.6px white, 5px 15px 0 1px white,
  1px 17px 0 white, 10px 17px 0 white;
}

input:checked + .slider {
  background-color: #5494de;
}

input:checked + .slider:before {
  transform: translateX(100%);
  box-shadow: inset 15px -4px 0px 15px #efdf2b, 0 0 10px 0px #efdf2b;
}
</style>
