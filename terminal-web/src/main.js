import '@/assets/main.css'
import '@/assets/markdown-gallery.css'
import 'animate.css';

import { createApp } from 'vue'
import { config as configureMarkdownEditor } from 'md-editor-v3/lib/es/config.mjs'
import { markdownGalleryPlugin } from '@/composables/markdownGallery'
// 引入全局状态管理 Pinia
import pinia from '@/stores'
import { useFrontendUserStore } from '@/stores/frontend-user'
import App from '@/App.vue'
// 导入路由
import router from '@/router'
import { initializeMonitor } from '@/monitor'
// 导入全局路由守卫
import '@/permission'
// 导入项目实际使用的 Element Plus 图标
import {
    ArrowDown,
    Bottom,
    Collection,
    ChatDotRound,
    Crop,
    Document,
    DocumentCopy,
    DocumentRemove,
    Edit,
    EditPen,
    Expand,
    Fold,
    FolderOpened,
    FullScreen,
    Link,
    Lock,
    Monitor,
    Moon,
    Notebook,
    Plus,
    PriceTag,
    Refresh,
    Search,
    Setting,
    Sunny,
    Top,
    User,
    UserFilled,
    View,
} from '@element-plus/icons-vue'
// 导入 element-plus 暗黑 css
import 'element-plus/theme-chalk/dark/css-vars.css'

// 图片点击放大
import 'viewerjs/dist/viewer.css'
import VueViewer from 'v-viewer'

const app = createApp(App)

configureMarkdownEditor({
    markdownItConfig: (markdown) => markdown.use(markdownGalleryPlugin)
})

// 应用 Pinia
app.use(pinia)
// 应用路由（路由守卫会读取 Pinia，必须在 Pinia 安装后执行）
app.use(router)

app.use(VueViewer)

const elementPlusIcons = {
    ArrowDown,
    Bottom,
    Collection,
    ChatDotRound,
    Crop,
    Document,
    DocumentCopy,
    DocumentRemove,
    Edit,
    EditPen,
    Expand,
    Fold,
    FolderOpened,
    FullScreen,
    Link,
    Lock,
    Monitor,
    Moon,
    Notebook,
    Plus,
    PriceTag,
    Refresh,
    Search,
    Setting,
    Sunny,
    Top,
    User,
    UserFilled,
    View,
}

for (const [key, component] of Object.entries(elementPlusIcons)) {
    app.component(key, component)
}

// 等待首屏路由和登录态恢复完成后再挂载，避免已登录用户首屏显示为未登录
router.isReady()
    .then(() => useFrontendUserStore().restoreSession())
    .catch(() => {})
    .finally(() => {
        initializeMonitor({ app, router })
        app.mount('#app')
    })
