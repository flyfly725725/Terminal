import '@/assets/main.css'
import 'animate.css';
import 'nprogress/nprogress.css'

import { createApp } from 'vue'
// 引入全局状态管理 Pinia
import pinia from '@/stores'
import App from '@/App.vue'
// 导入路由
import router from '@/router'
// 导入全局路由守卫
import '@/permission'
// 导入 Element Plus 图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// 导入 element-plus 暗黑 css
import 'element-plus/theme-chalk/dark/css-vars.css'

// 图片点击放大
import 'viewerjs/dist/viewer.css'
import VueViewer from 'v-viewer'

// 导入 token 检查相关
import { getToken } from '@/composables/cookie'
import { getUserInfo } from '@/api/admin/user'
import { useCreatorStore } from '@/stores/creator'

const app = createApp(App)

// 应用路由
app.use(router)
// 应用 Pinia
app.use(pinia)

app.use(VueViewer)

// 引入图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 应用初始化后验证登录状态
app.mount('#app')

// 在应用挂载后检查 token 有效性
const token = getToken()
if (token) {
    const creatorStore = useCreatorStore()
    getUserInfo().then(res => {
        if (res.success) {
            creatorStore.creatorInfo = res.data
            creatorStore.isLogined = true
        } else {
            // token 无效，清除状态
            creatorStore.creatorInfo = {}
            creatorStore.isLogined = false
        }
    }).catch(() => {
        // 请求失败，清除状态
        creatorStore.creatorInfo = {}
        creatorStore.isLogined = false
    })
}
