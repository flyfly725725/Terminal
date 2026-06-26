<template>
  <view class="markdown-body">
    <mp-html :content="htmlContent" />
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import mpHtml from '@/components/mp-html/mp-html.vue'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

const htmlContent = computed(() => {
  if (!props.content) return ''

  // 将 Markdown 转换为 HTML
  let html = marked.parse(props.content, {
    breaks: true,
    gfm: true
  })

  // 后处理 HTML，添加小程序兼容的样式
  html = html
    // 代码块样式
    .replace(/<pre><code/g, '<pre style="background:#1e1e1e;padding:20rpx;border-radius:12rpx;overflow-x:auto;margin:24rpx 0;"><code style="color:#d4d4d4;font-family:monospace;font-size:24rpx;line-height:1.6;white-space:pre-wrap;word-break:break-all;"')
    // 行内代码样式
    .replace(/<code(?![^>]*style)/g, '<code style="background:#f5f5f5;padding:4rpx 12rpx;border-radius:6rpx;font-size:24rpx;color:#10b981;font-family:monospace;"')
    // 标题样式
    .replace(/<h1>/g, '<h1 style="font-size:40rpx;font-weight:700;margin:32rpx 0 16rpx;color:#1a1a1a;line-height:1.4;">')
    .replace(/<h2>/g, '<h2 style="font-size:36rpx;font-weight:700;margin:28rpx 0 12rpx;color:#1a1a1a;line-height:1.4;">')
    .replace(/<h3>/g, '<h3 style="font-size:32rpx;font-weight:600;margin:24rpx 0 12rpx;color:#1a1a1a;line-height:1.4;">')
    .replace(/<h4>/g, '<h4 style="font-size:30rpx;font-weight:600;margin:20rpx 0 8rpx;color:#1a1a1a;">')
    // 段落样式
    .replace(/<p>/g, '<p style="margin:16rpx 0;line-height:1.8;color:#333;font-size:28rpx;">')
    // 链接样式
    .replace(/<a /g, '<a style="color:#10b981;text-decoration:none;" ')
    // 图片样式
    .replace(/<img /g, '<img style="max-width:100%;height:auto;border-radius:8rpx;margin:16rpx 0;" ')
    // 引用块样式
    .replace(/<blockquote>/g, '<blockquote style="border-left:6rpx solid #10b981;padding:16rpx 20rpx;margin:16rpx 0;background:#f0fdf4;color:#555;">')
    // 列表样式
    .replace(/<ul>/g, '<ul style="margin:16rpx 0;padding-left:40rpx;">')
    .replace(/<ol>/g, '<ol style="margin:16rpx 0;padding-left:40rpx;">')
    .replace(/<li>/g, '<li style="margin:8rpx 0;line-height:1.6;">')
    // 表格样式
    .replace(/<table>/g, '<table style="width:100%;border-collapse:collapse;margin:24rpx 0;font-size:24rpx;">')
    .replace(/<th>/g, '<th style="padding:12rpx 16rpx;border:1rpx solid #e8e8e8;background:#f6f8fa;font-weight:bold;text-align:left;">')
    .replace(/<td>/g, '<td style="padding:12rpx 16rpx;border:1rpx solid #e8e8e8;">')
    // 分割线样式
    .replace(/<hr>/g, '<hr style="border:none;border-top:1rpx solid #eee;margin:32rpx 0;">')

  return html
})
</script>

<style scoped>
.markdown-body {
  font-size: 28rpx;
  line-height: 1.8;
  color: #333;
  word-break: break-all;
}
</style>
