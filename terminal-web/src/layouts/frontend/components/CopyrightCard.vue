<template>
    <Card size="compact">
        <CardHeader>
            <CardTitle as="h3">关于</CardTitle>
        </CardHeader>
        <CardContent class="site-meta">
            <div class="site-meta-row">
                <AgentIcon name="ShieldCheck" :size="16" aria-hidden="true" />
                <span>© 2026 ByFly · 终端旁的碎语</span>
            </div>
            <div class="site-meta-row">
                <AgentIcon name="Clock3" :size="16" aria-hidden="true" />
                <span>本站已运行 <AnimatedNumber :value="runtime.days" /> 天
                    <AnimatedNumber :value="runtime.hours" /> 小时</span>
            </div>
            <div class="site-filings">
                <a href="https://beian.miit.gov.cn" target="_blank" rel="noreferrer" class="site-meta-row">
                    <AgentIcon name="Globe2" :size="16" aria-hidden="true" />
                    <span>蜀ICP备2026002273号-1</span>
                </a>
                <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598"
                   target="_blank" rel="noreferrer" class="site-meta-row">
                    <img :src="Filingicon" alt="" width="16" height="16">
                    <span>川公网安备51012402001598号</span>
                </a>
            </div>
        </CardContent>
    </Card>
    <img :src="WxImage" alt="微信搜一搜终端旁的碎语" class="wechat-image">
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { AgentIcon, AnimatedNumber, Card, CardContent, CardHeader, CardTitle } from 'beui-vue'
import Filingicon from '@/assets/filingicon.png'
import WxImage from '@/assets/wx.png'

const runtime = ref({days: 0, hours: 0})
const siteLaunchTime = new Date('2025-06-09T00:00:00+08:00').getTime()
let runtimeTimer = null

onMounted(() => {
  updateRuntime()
  runtimeTimer = setInterval(updateRuntime, 60 * 1000)
})

onUnmounted(() => {
  clearInterval(runtimeTimer)
})

/**
 * 根据本站上线时间更新已运行的整天数和剩余小时数。
 */
function updateRuntime() {
  const elapsedHours = Math.floor(Math.max(0, Date.now() - siteLaunchTime) / (60 * 60 * 1000))
  runtime.value = {
    days: Math.floor(elapsedHours / 24),
    hours: elapsedHours % 24
  }
}
</script>

<style scoped>
.site-meta,
.site-filings {
    display: grid;
    gap: 8px;
}

.site-meta {
    color: var(--beui-muted-foreground);
    font-size: 13px;
    overflow-wrap: anywhere;
}

.site-meta-row {
    display: flex;
    align-items: center;
    gap: 8px;
}

.site-meta-row > :is(svg, img) {
    flex: none;
}

a.site-meta-row:is(:hover, :focus-visible) {
    color: var(--beui-foreground);
}

.site-filings {
    border-top: 1px solid var(--beui-border);
    padding-top: 10px;
}

.wechat-image {
    display: block;
    width: auto;
    max-width: 100%;
    height: auto;
    margin-inline: auto;
    border: 1px solid var(--beui-border);
    border-radius: 1rem;
}
</style>
