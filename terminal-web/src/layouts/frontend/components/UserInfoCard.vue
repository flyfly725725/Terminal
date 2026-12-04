<template>
  <Card size="compact" class="profile-card">
    <CardHeader v-if="profile.name || profile.avatar || profile.description" class="profile-header">
        <span class="profile-avatar">
            <img v-if="profile.avatar" :src="profile.avatar" alt="" width="44" height="44">
            <span v-else aria-hidden="true">{{ profile.name?.slice(0, 1) }}</span>
        </span>
        <div class="min-w-0 break-words">
            <CardTitle v-if="profile.name" as="h3">{{ profile.name }}</CardTitle>
            <CardDescription v-if="profile.description">{{ profile.description }}</CardDescription>
        </div>
    </CardHeader>

    <CardContent>
        <nav class="profile-stats" aria-label="本站数据">
            <RouterLink v-for="stat in statistics" :key="stat.field" :to="stat.to" class="profile-stat-link">
                <AnimatedNumber :value="Number(statisticsInfo[stat.field]) || 0" class="profile-stat-value" />
                <span>{{ stat.label }}</span>
            </RouterLink>
        </nav>
    </CardContent>

    <!-- 社交平台链接 -->
    <CardFooter v-if="hasSocialLinks" class="profile-socials">
      <!-- GitHub -->
      <ButtonLink v-if="blogSettings.githubHomepage" :href="blogSettings.githubHomepage" variant="ghost" size="icon"
                  target="_blank" rel="noopener noreferrer" aria-label="GitHub" title="GitHub">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/></svg>
      </ButtonLink>
      <!-- Gitee -->
      <ButtonLink v-if="blogSettings.giteeHomepage" :href="blogSettings.giteeHomepage" variant="ghost" size="icon"
                  target="_blank" rel="noopener noreferrer" aria-label="Gitee" title="Gitee">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M11.984 0A12 12 0 0 0 0 12a12 12 0 0 0 12 12 12 12 0 0 0 12-12A12 12 0 0 0 12 0a12 12 0 0 0-.016 0zm6.09 5.333c.328 0 .593.128.793.376.21.249.317.569.317.955 0 .386-.107.708-.317.955-.2.248-.465.376-.793.376s-.593-.128-.793-.376c-.21-.247-.317-.569-.317-.955 0-.386.107-.708.317-.955.2-.248.465-.376.793-.376zM7.333 7.333h9.334v2H7.333zm0 4h9.334v2H7.333zm0 4h9.334v2H7.333z"/></svg>
      </ButtonLink>
      <!-- 知乎 -->
      <ButtonLink v-if="blogSettings.zhihuHomepage" :href="blogSettings.zhihuHomepage" variant="ghost" size="icon"
                  target="_blank" rel="noopener noreferrer" aria-label="知乎" title="知乎">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M5.721 0C2.251 0 0 2.25 0 5.719V18.28C0 21.751 2.252 24 5.721 24h12.56C21.751 24 24 21.75 24 18.281V5.72C24 2.249 21.75 0 18.281 0zm1.964 4.078h5.36c.076-.328.15-.66.224-.991h-5.27c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h5.809c.076-.328.15-.66.224-.992H7.237c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.258c.076-.328.15-.66.224-.992H7.013c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h6.707c.076-.328.15-.66.224-.992H6.789c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.156c.076-.328.15-.66.224-.992H6.565c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h7.605c.076-.328.15-.66.224-.992H6.341c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.054c.076-.328.15-.66.224-.992H6.117c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.503c.076-.328.15-.66.224-.992H5.893c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h8.952c.076-.328.15-.66.224-.992H5.669c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h9.401c.076-.328.15-.66.224-.992H5.445c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h9.85c.076-.328.15-.66.224-.992H5.221c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.299c.076-.328.15-.66.224-.992H4.997c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h10.748c.076-.328.15-.66.224-.992H4.773c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h11.197c.076-.328.15-.66.224-.992H4.549c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h11.646c.076-.328.15-.66.224-.992H4.325c-.266 0-.398.156-.398.398 0 .076.012.15.037.224zm-.224 1.328h12.095c.076-.328.15-.66.224-.992H4.101c-.266 0-.398.156-.398.398 0 .076.012.15.037.224z"/></svg>
      </ButtonLink>
      <!-- CSDN -->
      <ButtonLink v-if="blogSettings.csdnHomepage" :href="blogSettings.csdnHomepage" variant="ghost" size="icon"
                  target="_blank" rel="noopener noreferrer" aria-label="CSDN" title="CSDN">
        <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm0 2c5.523 0 10 4.477 10 10s-4.477 10-10 10S2 17.523 2 12 6.477 2 12 2zm0 4c-3.314 0-6 2.686-6 6s2.686 6 6 6 6-2.686 6-6-2.686-6-6-6zm0 2c2.21 0 4 1.79 4 4s-1.79 4-4 4-4-1.79-4-4 1.79-4 4-4z"/></svg>
      </ButtonLink>
    </CardFooter>
  </Card>
</template>

<script setup>
import { computed, ref } from 'vue'
import { AnimatedNumber, ButtonLink, Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from 'beui-vue'
import { getStatisticsInfo } from '@/api/frontend/statistics'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { useCreatorStore } from '@/stores/creator'

const blogSettingsStore = useBlogSettingsStore()
const creatorStore = useCreatorStore()
const statistics = [
    { field: 'articleTotalCount', label: '文章', to: '/archive/list' },
    { field: 'categoryTotalCount', label: '分类', to: '/category/list' },
    { field: 'tagTotalCount', label: '标签', to: '/tag/list' }
]
const statisticsInfo = ref({})
const blogSettings = computed(() => blogSettingsStore.blogSettings || {})
const profile = computed(() => creatorStore.isLogined
    ? {
        avatar: creatorStore.creatorInfo.avatar,
        name: creatorStore.creatorInfo.nickName,
        description: creatorStore.creatorInfo.remark
    }
    : {
        avatar: blogSettings.value.avatar,
        name: blogSettings.value.author,
        description: blogSettings.value.introduction
    })
const hasSocialLinks = computed(() => {
    const { githubHomepage, giteeHomepage, zhihuHomepage, csdnHomepage } = blogSettings.value
    return Boolean(githubHomepage || giteeHomepage || zhihuHomepage || csdnHomepage)
})

getStatisticsInfo().then(res => {
    if (res.success) statisticsInfo.value = res.data || {}
}).catch(() => {
    // 请求失败由拦截器提示。
})
</script>

<style scoped>
.profile-card .profile-header {
    display: flex;
    align-items: center;
    gap: 12px;
}

.profile-avatar {
    display: grid;
    width: 44px;
    height: 44px;
    flex: none;
    place-items: center;
    overflow: hidden;
    border-radius: 50%;
    color: var(--beui-foreground);
    background: var(--beui-card);
    font-weight: 600;
}

.profile-avatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.profile-header .be-card-description {
    margin-top: 2px;
    font-size: 13px;
    line-height: 1.45;
}

.profile-stats {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 2px;
    padding: 4px;
    border-radius: 12px;
    background: var(--beui-card);
}

.profile-stat-link {
    display: grid;
    justify-items: center;
    gap: 3px;
    padding: 7px 4px;
    border-radius: 8px;
    color: var(--beui-muted-foreground);
    font-size: 12px;
    transition: background-color 150ms ease, color 150ms ease;
}

.profile-stat-link:is(:hover, :focus-visible) {
    color: var(--beui-foreground);
    background: var(--beui-background);
}

.profile-stat-link:focus-visible {
    outline: 2px solid var(--beui-ring);
    outline-offset: -2px;
}

.profile-stat-value {
    max-width: 100%;
    overflow-wrap: anywhere;
    color: var(--beui-foreground);
    font-size: 20px;
    font-weight: 600;
    line-height: 1.2;
    text-align: center;
}

.profile-socials {
    justify-content: center;
    flex-wrap: wrap;
}
</style>
