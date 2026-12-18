<template>
    <view class="page-shell page-auth" :class="themeStore.themeClass">
        <AuthPanel :initial-mode="initialMode" :origin="authOrigin" :back-url="returnTab" />
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import AuthPanel from '@/components/auth-panel.vue'
import { DEFAULT_TAB, TAB_PATHS } from '@/constants/tabbar'
import { useThemeStore } from '@/stores/theme'

const themeStore = useThemeStore()
const initialMode = ref('login')
const authOrigin = ref('about')
const returnTab = ref(DEFAULT_TAB)

onLoad((options = {}) => {
    if (options.mode === 'register') initialMode.value = 'register'
    if (['my', 'about', 'article'].includes(options.from)) authOrigin.value = options.from
    if (options.back) {
        try {
            const candidate = decodeURIComponent(options.back)
            if (TAB_PATHS.has(candidate)) returnTab.value = candidate
        } catch {
            // 无效的来源编码继续使用默认首页，不中断登录流程。
        }
    }
})

onShow(() => {
    themeStore.applySystemTheme(themeStore.mode)
})
</script>

<style lang="scss" scoped>
.page-auth {
    padding-bottom: env(safe-area-inset-bottom);
}
</style>
