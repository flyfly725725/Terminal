<script setup>
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useAuthStore } from '@/stores/auth'
import { useThemeStore } from '@/stores/theme'
import { DEFAULT_TAB } from '@/constants/tabbar'
import { hideNativeTabBar } from '@/utils/tab'

const blogSettingsStore = useBlogSettingsStore()
const authStore = useAuthStore()
const themeStore = useThemeStore()

onLaunch(() => {
    themeStore.initTheme()
    if (!uni.getStorageSync('currentTab')) uni.setStorageSync('currentTab', DEFAULT_TAB)
    if (!uni.getStorageSync('previousTab')) uni.setStorageSync('previousTab', DEFAULT_TAB)
    blogSettingsStore.getBlogSettings()
    authStore.restoreSession()
})

onShow(() => {
    hideNativeTabBar()
    themeStore.syncSystemTheme()
})
</script>

<style lang="scss">
page,
.theme-light {
    --page-bg: #fafafa;
    --beui-background: #fcfcfc;
    --beui-foreground: #0b0b0b;
    --beui-card: #f5f5f5;
    --beui-muted: #f5f5f5;
    --beui-muted-foreground: #636363;
    --beui-border: rgba(11, 11, 11, 0.06);
    --beui-border-strong: rgba(11, 11, 11, 0.12);
    --beui-ring: rgba(11, 11, 11, 0.12);
    --beui-primary: #171717;
    --beui-primary-foreground: #fafafa;
    --beui-primary-soft: rgba(23, 23, 23, 0.08);
    --beui-primary-border: rgba(23, 23, 23, 0.24);
    --beui-accent: #00bcbc;
    --beui-accent-text: #006161;
    --beui-accent-soft: #e1f6f5;
    --beui-success: #009669;
    --beui-success-soft: rgba(0, 150, 105, 0.1);
    --beui-warning-text: #934a00;
    --beui-warning-soft: rgba(147, 74, 0, 0.1);
    --beui-destructive: #ee343b;
    --beui-destructive-foreground: #ffffff;
    --beui-destructive-soft: rgba(238, 52, 59, 0.12);
    --beui-destructive-ring: rgba(238, 52, 59, 0.18);
    --beui-like-rose: #ff2357;
    --beui-like-soft: rgba(255, 35, 87, 0.1);
    --beui-article-background: #fcfcfc;
    --beui-article-cover: #f5f5f5;
    --beui-article-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.025);
    --beui-overlay-shadow: 0 8rpx 28rpx rgba(0, 0, 0, 0.10);
    --beui-modal-backdrop: rgba(0, 0, 0, 0.24);
    --beui-header-bg: rgba(250, 250, 250, 0.86);
    --beui-tabbar-bg: rgba(252, 252, 252, 0.90);
    --beui-tabbar-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.08);
    --beui-input-focus: rgba(11, 11, 11, 0.30);
}

.theme-dark {
    --page-bg: #141414;
    --beui-background: #151515;
    --beui-foreground: #f2f2f2;
    --beui-card: #1c1c1c;
    --beui-muted: #1c1c1c;
    --beui-muted-foreground: #868686;
    --beui-border: rgba(255, 255, 255, 0.06);
    --beui-border-strong: rgba(255, 255, 255, 0.12);
    --beui-ring: rgba(255, 255, 255, 0.12);
    --beui-primary: #f5f5f5;
    --beui-primary-foreground: #151515;
    --beui-primary-soft: rgba(245, 245, 245, 0.10);
    --beui-primary-border: rgba(245, 245, 245, 0.28);
    --beui-accent: #00d8d9;
    --beui-accent-text: #87eae9;
    --beui-accent-soft: #192929;
    --beui-success: #00d294;
    --beui-success-soft: rgba(0, 210, 148, 0.12);
    --beui-warning-text: #fac053;
    --beui-warning-soft: rgba(250, 192, 83, 0.12);
    --beui-destructive: #ee343b;
    --beui-destructive-foreground: #ffffff;
    --beui-destructive-soft: rgba(238, 52, 59, 0.16);
    --beui-destructive-ring: rgba(238, 52, 59, 0.24);
    --beui-like-rose: #ff2357;
    --beui-like-soft: rgba(255, 35, 87, 0.16);
    --beui-article-background: #1c1c1c;
    --beui-article-cover: #292929;
    --beui-article-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.18);
    --beui-overlay-shadow: 0 8rpx 28rpx rgba(0, 0, 0, 0.38);
    --beui-modal-backdrop: rgba(0, 0, 0, 0.52);
    --beui-header-bg: rgba(20, 20, 20, 0.86);
    --beui-tabbar-bg: rgba(28, 28, 28, 0.90);
    --beui-tabbar-shadow: 0 12rpx 36rpx rgba(0, 0, 0, 0.42);
    --beui-input-focus: rgba(242, 242, 242, 0.34);
}

/* #ifdef H5 */
.uni-tabbar-bottom {
    display: none !important;
}
/* #endif */

page {
    min-height: 100%;
    background: transparent;
    color: $text;
    font-family: $font-family;
    font-size: $font-base;
    line-height: 1.6;
}

view,
text,
image,
button,
input {
    box-sizing: border-box;
}

button::after {
    border: none;
}

.page-shell {
    min-height: 100vh;
    background: transparent;
    color: var(--beui-foreground);
}

.page-shell.theme-light,
.page-shell.theme-dark {
    background: var(--page-bg);
}

.tab-page-content {
    opacity: 1;
    transform: none;
}

.tab-page-content.is-entering-a,
.tab-page-content.is-entering-b {
    animation-duration: 0.48s;
    animation-timing-function: cubic-bezier(0.2, 0.65, 0.3, 1);
    animation-fill-mode: both;
}

.tab-page-content.is-entering-a {
    animation-name: tab-content-enter-a;
}

.tab-page-content.is-entering-b {
    animation-name: tab-content-enter-b;
}

.tab-page-content.from-right,
.tab-page-content.is-prepared-right {
    --tab-content-offset: 16rpx;
}

.tab-page-content.from-left,
.tab-page-content.is-prepared-left {
    --tab-content-offset: -16rpx;
}

.tab-page-content.is-prepared-right,
.tab-page-content.is-prepared-left {
    opacity: 0.88;
    transform: translateX(var(--tab-content-offset));
}

.tab-page-content.is-leaving-left,
.tab-page-content.is-leaving-right {
    animation: tab-content-leave 0.14s ease-in both;
}

.tab-page-content.is-leaving-left { --tab-content-exit: -8rpx; }
.tab-page-content.is-leaving-right { --tab-content-exit: 8rpx; }

@keyframes tab-content-leave {
    from { opacity: 1; transform: none; }
    to { opacity: 0.88; transform: translateX(var(--tab-content-exit)); }
}

@keyframes tab-content-enter-a {
    from { opacity: 0.88; transform: translateX(var(--tab-content-offset)); }
    to { opacity: 1; transform: none; }
}

@keyframes tab-content-enter-b {
    from { opacity: 0.88; transform: translateX(var(--tab-content-offset)); }
    to { opacity: 1; transform: none; }
}

@media (prefers-reduced-motion: reduce) {
    .tab-page-content.is-entering-a,
    .tab-page-content.is-entering-b,
    .tab-page-content.is-leaving-left,
    .tab-page-content.is-leaving-right {
        animation: none;
    }
    .tab-page-content.is-prepared-right,
    .tab-page-content.is-prepared-left {
        opacity: 1;
        transform: none;
    }
}

.be-card {
    background: var(--beui-background);
    border: 1rpx solid var(--beui-border);
    border-radius: 32rpx;
    padding: 28rpx;
}

.tabular-nums {
    font-variant-numeric: tabular-nums;
}

.page-intro {
    padding: 64rpx $page-padding 48rpx;
    border-bottom: 1rpx solid $border;
    background: $bg;
}

.page-intro.compact {
    padding-top: 44rpx;
    padding-bottom: 36rpx;
}

.eyebrow,
.section-kicker {
    display: block;
    color: $primary-dark;
    font-family: $font-mono;
    font-size: $font-xs;
    font-weight: 700;
    line-height: 1.3;
}

.page-title {
    display: block;
    margin-top: 16rpx;
    color: $text;
    font-size: 56rpx;
    font-weight: 750;
    line-height: 1.3;
}

.page-subtitle {
    display: block;
    margin-top: 16rpx;
    color: $text-secondary;
    font-size: 26rpx;
    line-height: 1.7;
}

.section-head {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 24rpx;
    margin-bottom: 28rpx;
}

.section-title {
    display: block;
    margin-top: 8rpx;
    color: $text;
    font-size: 38rpx;
    font-weight: 700;
    line-height: 1.35;
}

.section-action {
    display: flex;
    align-items: center;
    gap: 8rpx;
    padding: 8rpx 0;
    color: $text-muted;
    font-size: $font-sm;
}

.section-arrow {
    font-size: 30rpx;
    line-height: 1;
}

.mono {
    font-family: $font-mono;
}

.loading-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 160rpx 0;
}

.loading-spinner {
    width: 44rpx;
    height: 44rpx;
    border: 4rpx solid var(--beui-border-strong);
    border-top-color: var(--beui-primary);
    border-radius: 50%;
    animation: app-spin 0.8s linear infinite;
}

.loading-label {
    margin-top: 20rpx;
    color: $text-muted;
    font-size: $font-sm;
}

@keyframes app-spin {
    to {
    transform: rotate(360deg);
    }
}
</style>
