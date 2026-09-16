<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useAuthStore } from '@/stores/auth'

const blogSettingsStore = useBlogSettingsStore()
const authStore = useAuthStore()

onLaunch(() => {
  if (!uni.getStorageSync('currentTab')) uni.setStorageSync('currentTab', '/pages/index/index')
  if (!uni.getStorageSync('previousTab')) uni.setStorageSync('previousTab', '/pages/index/index')
  blogSettingsStore.getBlogSettings()
  authStore.restoreSession()
})
</script>

<style lang="scss">
page {
  min-height: 100%;
  background: $bg;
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
  background: $bg;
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
  border: 4rpx solid $border;
  border-top-color: $primary;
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
