<template>
  <!-- 固定组件，通过设置 offset 属性来改变吸顶距离，默认值为 0。 -->
  <el-affix :offset="0">
    <!-- 设置背景色为白色、高度为 64px，padding-right 为 4， border-bottom 为 slate 100 -->
    <div class="bg-white h-[64px] flex pr-4 border-b border-slate-100 dark:bg-gray-900 dark:border-gray-700">
      <!-- 左边栏收缩、展开 -->
      <div class="w-[42px] h-[64px] cursor-pointer flex items-center justify-center text-gray-700 hover:bg-gray-200"
           @click="handleMenuWidth">
        <el-icon>
          <Fold v-if="menuStore.menuWidth == '250px'"/>
          <Expand v-else/>
        </el-icon>
      </div>

      <!-- 右边容器 -->
      <div class="ml-auto flex">

        <!-- 点击全屏展示 -->
        <el-tooltip class="box-item" effect="dark" content="全屏" placement="bottom">
           <label for="switch" class="switch ml-auto mt-4 mr-4">
                <input id="switch" type="checkbox" v-model="isLight" @click="toggleDark()"/>
                <span class="slider"></span>
                <span class="decoration"></span>
          </label>
        </el-tooltip>

        <!-- 点击刷新页面 -->
        <el-tooltip class="box-item" effect="dark" content="刷新" placement="bottom">
          <div class="w-[42px] h-[64px] cursor-pointer flex items-center justify-center dark:text-white text-gray-700 hover:bg-gray-200"
               @click="handleRefresh">
            <el-icon>
              <Refresh/>
            </el-icon>
          </div>
        </el-tooltip>

        <!-- 点击全屏展示 -->
        <el-tooltip class="box-item" effect="dark" content="全屏" placement="bottom">
          <div
              class="w-[42px] h-[64px] cursor-pointer flex items-center justify-center dark:text-white text-gray-700 mr-2 hover:bg-gray-200"
              @click="toggle">
            <el-icon>
              <FullScreen v-if="!isFullscreen"/>
              <Aim v-else/>
            </el-icon>
          </div>
        </el-tooltip>

        <!-- 点击跳转前台首页 -->
        <el-tooltip class="box-item" effect="dark" content="跳转前台" placement="bottom">
          <div class="w-[42px] h-[64px] cursor-pointer flex items-center justify-center dark:text-white text-gray-700 hover:bg-gray-200"
               @click="router.push('/')">
            <el-icon>
              <Monitor />
            </el-icon>
          </div>
        </el-tooltip>
        <!-- 登录用户头像 -->
        <el-dropdown class="flex items-center justify-center" @command="handleCommand">
                <span class="el-dropdown-link flex items-center justify-center text-gray-700 text-xs">
                    <!-- 头像 Avatar -->
                    <el-avatar class="mr-2" :size="25"
                               src="http://117.72.172.146:9000/blog/f96ef69a0b6e4580b648108979164233.jpg"/>
                      <span class="dark:text-white">
                        {{ userStore.userInfo.username }}
                      </span>
                    <el-icon class="el-icon--right">
                        <arrow-down/>
                    </el-icon>
                </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="updatePassword">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 修改密码 -->
    <el-dialog v-model="dialogVisible" title="修改密码" width="40%" :draggable="true" :close-on-click-modal="false"
               :close-on-press-escape="false">
      <el-form ref="formRef" :rules="rules" :model="form">
        <el-form-item label="用户名" prop="username" label-width="120px">
          <!-- 输入框组件 -->
          <el-input size="large" v-model="form.username" placeholder="请输入用户名" clearable disabled/>
        </el-form-item>
        <el-form-item label="新密码" prop="password" label-width="120px">
          <el-input size="large" type="password" v-model="form.password" placeholder="请输入新密码"
                    clearable show-password/>
        </el-form-item>
        <el-form-item label="确认新密码" prop="rePassword" label-width="120px">
          <el-input size="large" type="password" v-model="form.rePassword" placeholder="请确认新密码"
                    clearable show-password/>
        </el-form-item>
      </el-form>
      <template #footer>
            <span class="dialog-footer">
                <el-button @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" @click="onSubmit">
                    提交
                </el-button>
            </span>
      </template>
    </el-dialog>

  </el-affix>
</template>

<script setup>
import {reactive, ref, watch} from 'vue'
import {useMenuStore} from '@/stores/menu'
import {useUserStore} from '@/stores/user'
import {useFullscreen} from '@vueuse/core'
import {updateAdminPassword} from '@/api/admin/user'
import {showMessage, showModel} from '@/composables/util'
import {useRouter} from 'vue-router'
import { useDark, useToggle } from '@vueuse/core'

const router = useRouter()

// isFullscreen 表示当前是否处于全屏；toggle 用于动态切换全屏、非全屏
const {isFullscreen, toggle} = useFullscreen()

// 引入了菜单 Store
const menuStore = useMenuStore()
// 引入了用户 Store
const userStore = useUserStore()

// icon 点击事件
const handleMenuWidth = () => {
  menuStore.handleMenuWidth()
}

// 刷新页面
const handleRefresh = () => location.reload()

// 对话框是否显示
const dialogVisible = ref(false)

// 下拉菜单事件处理
const handleCommand = (command) => {
  // 更新密码
  if (command == 'updatePassword') {
    // 显示修改密码对话框
    dialogVisible.value = true
  } else if (command == 'logout') { // 退出登录
    logout()
  }
}

// 退出登录
function logout() {
  showModel('是否确认要退出登录？').then(() => {
    userStore.logout()
    showMessage('退出登录成功！')
    // 跳转登录页
    router.push('/login')
  })
}

// 表单引用
const formRef = ref(null)

// 修改用户密码表单对象
const form = reactive({
  username: userStore.userInfo.username || '',
  password: '',
  rePassword: ''
})

// 监听Pinia store中的某个值的变化
watch(() => userStore.userInfo.username, (newValue, oldValue) => {
  // 在这里处理变化后的值
  console.log('新值:', newValue);
  console.log('旧值:', oldValue);

  // 可以在这里执行任何你需要的逻辑
  // 重新将新的值，设置会 form 对象中
  form.username = newValue
});

// 规则校验
const rules = {
  username: [
    {
      required: true,
      message: '用户名不能为空',
      trigger: 'blur'
    }
  ],
  password: [
    {
      required: true,
      message: '密码不能为空',
      trigger: 'blur',
    },
  ],
  rePassword: [
    {
      required: true,
      message: '确认密码不能为空',
      trigger: 'blur',
    },
  ]
}

const onSubmit = () => {
  // 先验证 form 表单字段
  formRef.value.validate((valid) => {
    if (!valid) {
      console.log('表单验证不通过')
      return false
    }

    if (form.password != form.rePassword) {
      showMessage('两次密码输入不一致，请检查！', 'warning')
      return
    }

    // 调用修改用户密码接口
    updateAdminPassword(form).then((res) => {
      console.log(res)
      // 判断是否成功
      if (res.success == true) {
        showMessage('密码重置成功，请重新登录！')
        // 退出登录
        userStore.logout()

        // 隐藏对话框
        dialogVisible.value = false

        // 跳转登录页
        router.push('/login')
      } else {
        // 获取服务端返回的错误消息
        let message = res.message
        // 提示消息
        showMessage(message, 'error')
      }
    })
  })
}

// 切换模式
const isLight = ref(true)
const isDark = useDark({
  onChanged(dark) {
    // update the dom, call the API or something
    console.log('onchange:' + dark)
    if (dark) {
      // 给 body 添加 class="dark"
      document.documentElement.classList.add('dark');
      // 设置 switch 的值
      isLight.value = false
    } else {
      // 移除 body 中添加 class="dark"
      document.documentElement.classList.remove('dark');
      isLight.value = true
    }
  },
})
const toggleDark = useToggle(isDark)
</script>

<style scoped>
/* The switch - the box around the slider */
.switch {
  font-size: 10px;
  position: relative;
  display: inline-block;
  width: 3.5em;
  height: 2em;
  cursor: pointer;
  margin-top: max(2.1em, 0.2vw);
  margin-right: 3px;
}

/* Hide default HTML checkbox */
.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

/* The slider */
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


