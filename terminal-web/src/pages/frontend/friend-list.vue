<template>
    <main class="friend-page flex-1 max-w-6xl mx-auto w-full px-4 sm:px-5 py-10">
        <div class="grid grid-cols-1 gap-10 lg:grid-cols-[minmax(0,1fr)_17rem]">
            <section class="min-w-0" aria-labelledby="friend-title" :aria-busy="loading">
                <h1 id="friend-title" class="mb-5 text-2xl font-semibold">友链</h1>
                <div v-if="loading" class="friend-state">
                    <Loader variant="comet" :size="24" label="正在加载友链" />
                </div>
                <div v-else-if="failed" class="friend-state" role="status">
                    <span>友链加载失败</span>
                    <ButtonBase size="sm" variant="outline" @click="loadFriends">重试</ButtonBase>
                </div>
                <template v-else>
                    <ul v-if="friends.length" ref="friendListRef" class="grid grid-cols-1 gap-4 sm:grid-cols-2">
                        <li v-for="friend in friends" :key="friend.id" class="min-w-0">
                            <Tooltip
                                :content="friend.description"
                                :disabled="!overflowingDescriptions.has(String(friend.id))"
                                content-class="friend-description-tooltip"
                            >
                                <Card size="compact" :interactive="Boolean(friend.href)" class="h-full">
                                    <CardContent class="friend-card-content">
                                        <span class="friend-avatar">
                                            <img v-if="friend.logo" :src="friend.logo" alt="" loading="lazy">
                                            <AgentIcon v-else name="Globe2" :size="19" aria-hidden="true" />
                                        </span>
                                        <div class="min-w-0 flex-1">
                                            <CardTitle as="h2" class="break-words">
                                                <a v-if="friend.href" :href="friend.href" target="_blank"
                                                   rel="noopener noreferrer" :class="CARD_TARGET_CLASS">
                                                    {{ friend.name }}
                                                </a>
                                                <span v-else>{{ friend.name }}</span>
                                            </CardTitle>
                                            <CardDescription
                                                v-if="friend.description"
                                                class="truncate"
                                                :data-friend-description="friend.id"
                                            >
                                                {{ friend.description }}
                                            </CardDescription>
                                        </div>
                                    </CardContent>
                                </Card>
                            </Tooltip>
                        </li>
                    </ul>
                    <div v-else class="friend-state">暂无友链</div>

                    <Card size="compact" class="mt-6">
                        <CardHeader><CardTitle as="h2">申请友链</CardTitle></CardHeader>
                        <CardContent class="friend-requirements">
                            <ul class="list-disc space-y-2 pl-5">
                                <li>网站合法合规，内容积极向上</li>
                                <li>至少发布 10 篇文章，稳定运行 3 个月</li>
                                <li>请先在您的网站上添加本站友链</li>
                                <li>使用自己的专属域名</li>
                            </ul>
                        </CardContent>
                        <CardFooter class="friend-application-actions">
                            <ButtonLink v-if="owner.email" variant="ghost" size="sm"
                                        :href="'mailto:' + owner.email">{{ owner.email }}</ButtonLink>
                            <ButtonBase size="sm" variant="outline" :disabled="submitting"
                                        @click="viewId = 'apply'">提交站点信息</ButtonBase>
                        </CardFooter>
                    </Card>

                    <Card v-if="siteInfo.length" size="compact" class="mt-4">
                        <CardHeader><CardTitle as="h2">本站友链信息</CardTitle></CardHeader>
                        <CardContent>
                            <dl class="friend-site-info">
                                <template v-for="field in siteInfo" :key="field.key">
                                    <dt>{{ field.label }}</dt>
                                    <dd>{{ owner[field.key] }}</dd>
                                </template>
                            </dl>
                        </CardContent>
                    </Card>
                </template>
            </section>

            <aside class="grid min-w-0 content-start gap-4" aria-label="站点信息">
                <UserInfoCard />
                <CategoryListCard />
                <TagListCard />
            </aside>
        </div>
    </main>
    <Footer />

    <Teleport to="body">
        <div class="friend-overlay">
            <MorphingModal v-model:view-id="viewId" label="提交站点信息" :labels="{ close: '关闭' }"
                           class="friend-dialog">
                <template #default>
                    <div class="friend-form">
                        <h2 class="text-xl font-semibold">提交站点信息</h2>
                        <Input v-for="field in fields" :key="field.key" v-model="form[field.key]" :label="field.label"
                               :type="field.type" :required="field.required" :placeholder="field.placeholder"
                               :disabled="submitting" :error="errors[field.key]"
                               @blur="validateField(field.key)" @keydown.enter.prevent="submitForm" />
                        <div class="friend-description" @keydown.enter.capture.stop>
                            <label class="be-input-label">网站简介</label>
                            <PromptInput v-model="form.description" aria-label="网站简介" placeholder="网站简介"
                                         :min-rows="2" :max-rows="4" :disabled="submitting" />
                        </div>
                        <div class="flex justify-end gap-2">
                            <ButtonBase variant="ghost" :disabled="submitting" @click="viewId = null">取消</ButtonBase>
                            <ButtonBase :disabled="submitting" @click="submitForm">
                                {{ submitting ? '提交中…' : '提交' }}
                            </ButtonBase>
                        </div>
                    </div>
                </template>
            </MorphingModal>
        </div>
    </Teleport>
</template>

<script setup>
import { computed, inject, reactive, ref, watch } from 'vue'
import { useResizeObserver } from '@vueuse/core'
import {
    AgentIcon, ButtonBase, ButtonLink, Card, CARD_TARGET_CLASS, CardContent, CardDescription, CardFooter,
    CardHeader, CardTitle, Input, Loader, MorphingModal, PromptInput, Tooltip
} from 'beui-vue'
import CategoryListCard from '@/layouts/frontend/components/CategoryListCard.vue'
import Footer from '@/layouts/frontend/components/Footer.vue'
import TagListCard from '@/layouts/frontend/components/TagListCard.vue'
import UserInfoCard from '@/layouts/frontend/components/UserInfoCard.vue'
import { addFriendLink, getFriendLinkList } from '@/api/frontend/friendlink'

const showToast = inject('showFrontendToast')
const requestOptions = { notifyError: showToast }
const owner = ref({})
const friends = ref([])
const friendListRef = ref(null)
const overflowingDescriptions = ref(new Set())
const loading = ref(false)
const failed = ref(false)
const submitting = ref(false)
const viewId = ref(null)
const emptyForm = { name: '', url: '', logo: '', description: '', email: '' }
const form = reactive({ ...emptyForm })
const errors = reactive({})
const fields = [
    { key: 'name', label: '网站名称', type: 'text', required: true },
    { key: 'url', label: '网站地址', type: 'url', required: true, placeholder: 'https://example.com' },
    { key: 'logo', label: '网站 Logo', type: 'url', required: true, placeholder: 'https://example.com/logo.png' },
    { key: 'email', label: '联系邮箱', type: 'email', required: false }
]
const siteInfo = computed(() => [
    { key: 'name', label: '名称' }, { key: 'url', label: '网址' },
    { key: 'logo', label: 'Logo' }, { key: 'description', label: '简介' }
].filter(field => owner.value[field.key]))

watch(viewId, (view) => {
    if (!view) fields.forEach(field => { errors[field.key] = '' })
})

useResizeObserver(friendListRef, ([{ target }]) => {
    const descriptions = Array.from(target.querySelectorAll('[data-friend-description]'))
    overflowingDescriptions.value = new Set(descriptions
        .filter(description => description.scrollWidth > description.clientWidth)
        .map(description => description.dataset.friendDescription))
})

/**
 * 解析可公开打开的网站地址，确保渲染为真实的网页链接。
 */
function webLink(value) {
    try {
        const url = new URL(value)
        return ['http:', 'https:'].includes(url.protocol) ? url.href : ''
    } catch {
        return ''
    }
}

/**
 * 读取站点信息与公开友链，并为加载失败提供重试。
 */
async function loadFriends() {
    loading.value = true
    failed.value = false
    try {
        const res = await getFriendLinkList(requestOptions)
        if (!res?.success) throw new Error('友链加载失败')
        owner.value = res.data || {}
        friends.value = (owner.value.friendLinkList || []).map(friend => ({ ...friend, href: webLink(friend.url) }))
    } catch {
        failed.value = true
    } finally {
        loading.value = false
    }
}

/**
 * 在对应字段下提示遗漏或格式错误，保留用户已填写的内容。
 */
function validateField(key) {
    const { label, required, type } = fields.find(field => field.key === key)
    const value = form[key].trim()
    if (!value) {
        errors[key] = required ? '请输入' + label : ''
    } else if (type === 'url' && !webLink(value)) {
        errors[key] = '请输入有效的网址'
    } else if (type === 'email' && !/^\S+@\S+\.\S+$/.test(value)) {
        errors[key] = '请输入有效的邮箱'
    } else {
        errors[key] = ''
    }
}

/**
 * 提交友链申请，成功后清空表单，失败时保留内容供重试。
 */
async function submitForm() {
    if (submitting.value) return
    fields.forEach(field => validateField(field.key))
    if (Object.values(errors).some(Boolean)) return

    submitting.value = true
    try {
        const payload = Object.fromEntries(Object.entries(form).map(([key, value]) => [key, value.trim()]))
        const res = await addFriendLink(payload, requestOptions)
        if (!res?.success) {
            showToast(res?.message || '提交失败', 'error')
            return
        }
        viewId.value = null
        Object.assign(form, emptyForm)
        showToast('提交成功，请等待审核')
    } catch {
        // 请求失败提示由前台 Toast 显示。
    } finally {
        submitting.value = false
    }
}

loadFriends()
</script>

<style scoped>
.friend-page { color: var(--beui-foreground); }

.friend-state {
    display: grid;
    justify-items: center;
    gap: 12px;
    padding: 48px 12px;
    color: var(--beui-muted-foreground);
}

.friend-card-content { display: flex; align-items: flex-start; gap: 12px; }

:global(.be-tip-surface.friend-description-tooltip) {
    padding: 8px 12px;
    border-radius: 10px;
    overflow-wrap: anywhere;
    line-height: 1.5;
}

.friend-avatar {
    display: grid;
    width: 42px;
    height: 42px;
    flex: none;
    place-items: center;
    overflow: hidden;
    border-radius: 10px;
    color: var(--beui-muted-foreground);
    background: var(--beui-card);
}

.friend-avatar img { width: 100%; height: 100%; object-fit: cover; }
.friend-requirements { color: var(--beui-muted-foreground); }

.friend-application-actions { flex-wrap: wrap; justify-content: flex-end; }
.friend-application-actions a { margin-inline-end: auto; overflow-wrap: anywhere; max-width: 100%; }

.friend-site-info {
    display: grid;
    grid-template-columns: max-content minmax(0, 1fr);
    gap: 8px 12px;
    overflow-wrap: anywhere;
}

.friend-site-info dt { color: var(--beui-muted-foreground); }

.friend-overlay :deep(.friend-dialog) {
    max-width: 30rem;
    max-height: 100%;
    overflow-y: auto;
    background: var(--beui-background);
}

.friend-form,
.friend-description { display: grid; gap: 10px; }

.friend-form :deep(.be-input-native:focus) { border: 0; outline: none; box-shadow: none; }
.friend-description { gap: 4px; }
.friend-description :deep(.be-pi) { border-radius: 12px; }
.friend-description :deep(.be-pi-bar) { display: none; }
.friend-description :deep(.be-pi-field) { padding-block: 0; }
</style>
