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
  content: { type: String, default: '' }
})

const htmlContent = computed(() => {
  if (!props.content) return ''

  let html = marked.parse(props.content, { breaks: true, gfm: true })
  html = html
    .replace(/<pre><code/g, '<pre style="background:#17201c;padding:28rpx;border-radius:10rpx;overflow-x:auto;margin:34rpx 0;"><code style="color:#d5e2dc;font-family:monospace;font-size:23rpx;line-height:1.75;white-space:pre-wrap;word-break:break-all;"')
    .replace(/<code(?![^>]*style)/g, '<code style="background:#e6f6ef;padding:4rpx 10rpx;border-radius:5rpx;font-size:24rpx;color:#087451;font-family:monospace;"')
    .replace(/<h1>/g, '<h1 style="font-size:42rpx;font-weight:700;margin:58rpx 0 22rpx;color:#17201c;line-height:1.45;">')
    .replace(/<h2>/g, '<h2 style="font-size:38rpx;font-weight:700;margin:54rpx 0 20rpx;color:#17201c;line-height:1.45;">')
    .replace(/<h3>/g, '<h3 style="font-size:34rpx;font-weight:650;margin:46rpx 0 18rpx;color:#17201c;line-height:1.5;">')
    .replace(/<h4>/g, '<h4 style="font-size:30rpx;font-weight:650;margin:40rpx 0 16rpx;color:#17201c;">')
    .replace(/<p>/g, '<p style="margin:0 0 30rpx;line-height:1.95;color:#26312c;font-size:29rpx;">')
    .replace(/<a /g, '<a style="color:#087451;text-decoration:none;border-bottom:1rpx solid #9bd5bd;" ')
    .replace(/<img /g, '<img style="max-width:100%;height:auto;border-radius:10rpx;margin:24rpx 0;" ')
    .replace(/<blockquote>/g, '<blockquote style="border-left:6rpx solid #0b9b6d;padding:24rpx 28rpx;margin:38rpx 0;background:#e6f6ef;color:#305243;font-size:29rpx;line-height:1.8;">')
    .replace(/<ul>/g, '<ul style="margin:24rpx 0 34rpx;padding-left:42rpx;">')
    .replace(/<ol>/g, '<ol style="margin:24rpx 0 34rpx;padding-left:42rpx;">')
    .replace(/<li>/g, '<li style="margin:12rpx 0;line-height:1.8;color:#26312c;font-size:28rpx;">')
    .replace(/<table>/g, '<table style="width:100%;border-collapse:collapse;margin:34rpx 0;font-size:23rpx;">')
    .replace(/<th>/g, '<th style="padding:14rpx 16rpx;border:1rpx solid #dfe4e0;background:#eef2ee;font-weight:bold;text-align:left;">')
    .replace(/<td>/g, '<td style="padding:14rpx 16rpx;border:1rpx solid #dfe4e0;">')
    .replace(/<hr>/g, '<hr style="border:none;border-top:1rpx solid #dfe4e0;margin:52rpx 0;">')

  return html
})
</script>

<style scoped>
.markdown-body {
  color: #26312c;
  font-family: Georgia, "Songti SC", serif;
  font-size: 29rpx;
  line-height: 1.95;
  word-break: break-word;
}
</style>
