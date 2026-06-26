<script setup>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useBlogSettingsStore } from '@/stores/blogsettings'

const blogSettingsStore = useBlogSettingsStore()

onLaunch(() => {
  console.log('App Launch')
  // 获取博客设置信息
  blogSettingsStore.getBlogSettings()
})

onShow(() => {
  console.log('App Show')
})

onHide(() => {
  console.log('App Hide')
})
</script>

<style >

/* 全局样式 */
page {
  background-color: $bg;
  font-size: 28rpx;
  color: $text;
  font-family: $font-family;
  line-height: 1.6;
}

/* 通用工具类 */
.container {
  padding: $page-padding;
}

.card {
  background: $card-bg;
  border: 1rpx solid $card-border;
  border-radius: $radius-md;
  padding: 32rpx;
  margin-bottom: $spacing-lg;
}

.text-primary {
  color: $primary;
}

.text-secondary {
  color: $text-secondary;
}

.text-muted {
  color: $text-muted;
}

.flex {
  display: flex;
}

.flex-wrap {
  flex-wrap: wrap;
}

.items-center {
  align-items: center;
}

.justify-between {
  justify-content: space-between;
}

.gap-sm {
  gap: $spacing-sm;
}

.gap-md {
  gap: $spacing-md;
}

.gap-lg {
  gap: $spacing-lg;
}
</style>
