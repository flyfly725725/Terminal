<template>
    <view class="markdown-body" :class="themeStore.themeClass">
        <mp-html :content="htmlContent" :container-style="containerStyle" :scroll-table="true" :use-anchor="true" />
    </view>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import mpHtml from '@/components/mp-html/mp-html.vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    content: { type: String, default: '' }
})
const themeStore = useThemeStore()
const systemFont = '-apple-system,BlinkMacSystemFont,Segoe UI,Helvetica Neue,PingFang SC,Microsoft YaHei,sans-serif'
// 富文本节点需要具体色值；配色与全局 BeUI 令牌一致，并随主题重新生成 HTML。
const palette = computed(() => themeStore.isDark ? {
    foreground: '#f2f2f2',
    muted: '#868686',
    card: '#1c1c1c',
    border: 'rgba(255,255,255,0.12)',
    accent: '#00d8d9',
    accentText: '#87eae9',
    accentSoft: '#192929'
} : {
    foreground: '#0b0b0b',
    muted: '#636363',
    card: '#f5f5f5',
    border: 'rgba(11,11,11,0.12)',
    accent: '#00bcbc',
    accentText: '#006161',
    accentSoft: '#e1f6f5'
})
const containerStyle = computed(() =>
        'font-family:' + systemFont + ';font-size:29rpx;line-height:1.85;color:' + palette.value.foreground + ';')
const htmlContent = computed(() => {
    if (!props.content) return ''
    const html = marked.parse(props.content, { breaks: true, gfm: true })
    const colors = palette.value
    const styles = {
        p: 'margin:0 0 30rpx;line-height:1.85;font-size:29rpx;',
        a: 'color:' + colors.accentText + ';text-decoration:underline;',
        img: 'max-width:100%;height:auto;border-radius:16rpx;margin:24rpx 0;',
        blockquote: 'border-left:6rpx solid ' + colors.accent + ';padding:24rpx 28rpx;margin:32rpx 0;'
                + 'background:' + colors.accentSoft + ';border-radius:16rpx;line-height:1.85;',
        pre: 'background:' + colors.card + ';color:' + colors.foreground + ';border:1rpx solid ' + colors.border
                + ';padding:28rpx;border-radius:16rpx;overflow-x:auto;max-width:100%;margin:32rpx 0;'
                + 'white-space:pre;word-break:normal;overflow-wrap:normal;font-family:monospace;line-height:1.75;',
        ul: 'margin:24rpx 0 32rpx;padding-left:42rpx;',
        ol: 'margin:24rpx 0 32rpx;padding-left:42rpx;',
        li: 'margin:12rpx 0;line-height:1.85;font-size:28rpx;',
        table: 'width:100%;border-collapse:collapse;margin:32rpx 0;font-size:24rpx;color:' + colors.foreground + ';',
        th: 'padding:14rpx 16rpx;border:1rpx solid ' + colors.border + ';background:' + colors.card
                + ';font-weight:600;',
        td: 'padding:14rpx 16rpx;border:1rpx solid ' + colors.border + ';',
        hr: 'border:0;border-top:1rpx solid ' + colors.border + ';margin:48rpx 0;'
    }
    // 一次扫描标签，兼容带引号的属性；代码文本已由 marked 转义，不参与标签样式注入。
    const tagPattern = /<!--[\s\S]*?-->|<\/?([a-z][a-z0-9]*)\b((?:[^"'<>]|"[^"]*"|'[^']*')*)>/gi
    const usedIds = new Set()
    for (const match of html.matchAll(tagPattern)) {
        if (match[1] && !match[0].startsWith('</')) {
            const id = readAttribute(match[2], 'id')
            if (id) usedIds.add(id)
        }
    }
    let headingIndex = 0
    let preDepth = 0
    return html.replace(tagPattern, (tag, rawName, attributes) => {
        if (!rawName) return tag
        const name = rawName.toLowerCase()
        const closing = tag.startsWith('</')
        if (name === 'pre') preDepth = Math.max(0, preDepth + (closing ? -1 : 1))
        if (closing) return tag
        let style = styles[name] || ''
        let attrs = attributes
        if (/^h[1-6]$/.test(name)) {
            headingIndex++
            if (!readAttribute(attrs, 'id')) {
                let id = 'article-section-' + headingIndex
                while (usedIds.has(id)) id += '-next'
                usedIds.add(id)
                attrs = attrs.replace(/\sid\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, '') + ' id="' + id + '"'
            }
            const size = [42, 38, 34, 30, 28, 26][Number(name[1]) - 1]
            style = 'font-size:' + size + 'rpx;font-weight:600;margin:44rpx 0 20rpx;line-height:1.4;'
                    + 'color:' + colors.foreground + ';'
        }
        if (name === 'code') {
            style = preDepth > 0
                    ? 'background:transparent;color:inherit;padding:0;font-family:monospace;font-size:25rpx;'
                            + 'white-space:pre;word-break:normal;overflow-wrap:normal;'
                    : 'background:' + colors.card + ';color:' + colors.accentText
                            + ';padding:4rpx 10rpx;border-radius:8rpx;font-family:monospace;font-size:25rpx;'
        }
        return style ? '<' + rawName + mergeTagStyle(attrs, style) + '>' : tag
    })
})

/**
 * 读取富文本标签的已有属性，兼容单双引号和未加引号的合法写法。
 */
function readAttribute(attributes, name) {
    const pattern = new RegExp('\\s' + name + '\\s*=\\s*(?:"([^"]*)"|\\x27([^\\x27]*)\\x27|([^\\s>]+))', 'i')
    const match = attributes.match(pattern)
    return match ? (match[1] ?? match[2] ?? match[3] ?? '') : ''
}

/**
 * 合并原始标签样式与主题样式，保留表格对齐等属性并避免生成重复 style。
 */
function mergeTagStyle(attributes, style) {
    const existing = readAttribute(attributes, 'style')
    const selfClosing = /\/\s*$/.test(attributes)
    const attrs = attributes.replace(/\sstyle\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, '').replace(/\/\s*$/, '')
    const merged = (existing + ';' + style).replace(/"/g, '&quot;')
    return attrs + ' style="' + merged + '"' + (selfClosing ? ' /' : '')
}
</script>

<style lang="scss" scoped>
.markdown-body {
    min-width: 0;
    color: var(--beui-foreground);
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Helvetica Neue", "PingFang SC", "Microsoft YaHei", sans-serif;
    font-size: 29rpx;
    line-height: 1.85;
    overflow-wrap: break-word;
}
</style>
