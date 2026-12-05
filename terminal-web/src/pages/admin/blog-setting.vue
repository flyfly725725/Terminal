<template>
    <div class="admin-page-stack">
        <section class="admin-surface-card setting-panel" aria-label="博客基础与社交配置">
            <form class="setting-form" novalidate @submit.prevent="onSubmit">
                <div class="setting-section">
                    <h3 class="setting-section-title">站点信息</h3>
                    <div class="admin-form-row">
                        <label class="admin-form-field">
                            <span class="admin-form-label">博客名称 <span class="admin-form-required">*</span></span>
                            <Input v-model="form.name" placeholder="请输入博客名称"
                                   @update:model-value="errors.name = ''" />
                            <p v-if="errors.name" class="admin-form-error">{{ errors.name }}</p>
                        </label>

                        <label class="admin-form-field">
                            <span class="admin-form-label">作者名 <span class="admin-form-required">*</span></span>
                            <Input v-model="form.author" placeholder="请输入作者名"
                                   @update:model-value="errors.author = ''" />
                            <p v-if="errors.author" class="admin-form-error">{{ errors.author }}</p>
                        </label>
                    </div>

                    <div class="admin-form-row">
                        <div class="admin-form-field">
                            <span class="admin-form-label">博客 LOGO <span class="admin-form-required">*</span></span>
                            <label class="admin-upload-box admin-upload-box--square">
                                <img v-if="form.logo" :src="form.logo" alt="博客 LOGO" />
                                <span v-else class="admin-upload-placeholder">
                                    <Upload :size="18" aria-hidden="true" />
                                    <span>上传 LOGO</span>
                                </span>
                                <input type="file" accept="image/*" @change="e => handleImageUpload(e, 'logo')" />
                            </label>
                            <p v-if="errors.logo" class="admin-form-error">{{ errors.logo }}</p>
                        </div>

                        <div class="admin-form-field">
                            <span class="admin-form-label">作者头像 <span class="admin-form-required">*</span></span>
                            <label class="admin-upload-box admin-upload-box--square">
                                <img v-if="form.avatar" :src="form.avatar" alt="作者头像" />
                                <span v-else class="admin-upload-placeholder">
                                    <Upload :size="18" aria-hidden="true" />
                                    <span>上传头像</span>
                                </span>
                                <input type="file" accept="image/*" @change="e => handleImageUpload(e, 'avatar')" />
                            </label>
                            <p v-if="errors.avatar" class="admin-form-error">{{ errors.avatar }}</p>
                        </div>
                    </div>

                    <label class="admin-form-field">
                        <span class="admin-form-label">介绍语 <span class="admin-form-required">*</span></span>
                        <textarea v-model="form.introduction" class="admin-textarea" rows="4"
                                  placeholder="请输入站点介绍语" @input="errors.introduction = ''" />
                        <p v-if="errors.introduction" class="admin-form-error">{{ errors.introduction }}</p>
                    </label>

                    <div class="admin-form-field">
                        <span class="admin-form-label">关于我关联文章</span>
                        <CreatorSelect :model-value="form.aboutId" :options="aboutSelectOptions"
                                       label="关于我关联文章" placeholder="请选择文章"
                                       :disabled="aboutOptionsLoading"
                                       @update:model-value="val => form.aboutId = val" />
                    </div>
                </div>

                <div class="setting-divider"></div>

                <div class="setting-section">
                    <h3 class="setting-section-title">第三方平台主页</h3>
                    <div class="setting-platforms">
                        <div v-for="platform in platforms" :key="platform.key" class="setting-platform-item">
                            <div class="setting-platform-head">
                                <span class="setting-platform-label">开启 {{ platform.label }} 访问</span>
                                <Switch :checked="platformStates[platform.key]"
                                        :aria-label="'开启 ' + platform.label + ' 访问'"
                                        @update:checked="val => onPlatformSwitchChange(platform, val)" />
                            </div>
                            <Input v-if="platformStates[platform.key]" v-model="form[platform.field]"
                                   :placeholder="`请输入 ${platform.label} 主页访问的 URL`" />
                        </div>
                    </div>
                </div>

                <div class="setting-footer">
                    <ButtonBase type="submit" :disabled="btnLoading">
                        {{ btnLoading ? '保存中...' : '保存设置' }}
                    </ButtonBase>
                </div>
            </form>
        </section>
    </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ButtonBase, Input, Switch } from 'beui-vue'
import { Upload } from 'lucide-vue-next'
import CreatorSelect from '@/layouts/creator/components/CreatorSelect.vue'
import {
    getAboutArticleOptions, getBlogSettingsDetail, updateBlogSettings
} from '@/api/admin/blogsettings'
import { uploadFile } from '@/api/admin/file'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { showMessage } from '@/composables/util'

const btnLoading = ref(false)
const aboutOptions = ref([])
const aboutOptionsLoading = ref(false)
const blogSettingsStore = useBlogSettingsStore()

const platforms = [
    { key: 'github', label: 'GitHub', field: 'githubHomepage' },
    { key: 'gitee', label: 'Gitee', field: 'giteeHomepage' },
    { key: 'zhihu', label: '知乎', field: 'zhihuHomepage' },
    { key: 'csdn', label: 'CSDN', field: 'csdnHomepage' }
]

const platformStates = reactive({
    github: false,
    gitee: false,
    zhihu: false,
    csdn: false
})

const form = reactive({
    name: '',
    author: '',
    logo: '',
    avatar: '',
    introduction: '',
    aboutId: null,
    githubHomepage: '',
    giteeHomepage: '',
    zhihuHomepage: '',
    csdnHomepage: ''
})

const errors = reactive({
    name: '',
    author: '',
    logo: '',
    avatar: '',
    introduction: ''
})

const aboutSelectOptions = computed(() => [
    { label: '不关联文章', value: null },
    ...aboutOptions.value.map(item => ({ label: item.label, value: item.value }))
])

/**
 * 切换第三方平台开关，关闭时同步清空对应的主页地址。
 */
function onPlatformSwitchChange(platform, checked) {
    platformStates[platform.key] = checked
    if (!checked) form[platform.field] = ''
}

/**
 * 上传站点 LOGO 或作者头像并回填图片地址。
 */
async function handleImageUpload(event, field) {
    const file = event.target.files?.[0]
    event.target.value = ''
    if (!file) return
    const formData = new FormData()
    formData.append('file', file)
    try {
        const res = await uploadFile(formData)
        if (!res.success) {
            showMessage(res.message || '上传失败', 'error')
            return
        }
        form[field] = res.data.url
        errors[field] = ''
        showMessage('上传成功')
    } catch {
        // 请求拦截器已提示错误
    }
}

/**
 * 加载博客基础设置并初始化平台开关状态。
 */
async function initBlogSettings() {
    const res = await getBlogSettingsDetail()
    if (!res.success) return
    form.name = res.data.name || ''
    form.author = res.data.author || ''
    form.logo = res.data.logo || ''
    form.avatar = res.data.avatar || ''
    form.introduction = res.data.introduction || ''
    form.aboutId = res.data.aboutId ?? null
    platforms.forEach((platform) => {
        const value = res.data[platform.field]
        platformStates[platform.key] = Boolean(value)
        form[platform.field] = value || ''
    })
}

/**
 * 读取可公开展示的负 ID 文章供博客关于页选择。
 */
async function loadAboutArticleOptions() {
    aboutOptionsLoading.value = true
    try {
        const res = await getAboutArticleOptions()
        if (res.success) aboutOptions.value = res.data || []
    } finally {
        aboutOptionsLoading.value = false
    }
}

/**
 * 校验站点配置必填项。
 */
function validateForm() {
    errors.name = form.name.trim() ? '' : '请输入博客名称'
    errors.author = form.author.trim() ? '' : '请输入作者名'
    errors.logo = form.logo ? '' : '请上传博客 LOGO'
    errors.avatar = form.avatar ? '' : '请上传作者头像'
    errors.introduction = form.introduction.trim() ? '' : '请输入介绍语'
    return !errors.name && !errors.author && !errors.logo && !errors.avatar && !errors.introduction
}

/**
 * 保存博客配置并刷新全局博客设置缓存。
 */
async function onSubmit() {
    if (btnLoading.value || !validateForm()) return
    btnLoading.value = true
    try {
        const res = await updateBlogSettings(form)
        if (res.success === false) {
            showMessage(res.message, 'error')
            return
        }
        await initBlogSettings()
        await blogSettingsStore.getBlogSettings(true)
        showMessage('保存成功')
    } finally {
        btnLoading.value = false
    }
}

initBlogSettings()
loadAboutArticleOptions()
</script>

<style scoped>
.setting-panel {
    width: 100%;
    max-width: 860px;
}

.setting-form {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.setting-section {
    display: grid;
    gap: 16px;
}

.setting-section-title {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--admin-text);
}

.setting-divider {
    height: 1px;
    background: var(--admin-border);
}

.setting-platforms {
    display: grid;
    gap: 14px;
}

.setting-platform-item {
    display: grid;
    gap: 10px;
    padding: 12px 14px;
    border: 1px solid var(--admin-border);
    border-radius: 10px;
    background: var(--admin-soft);
}

.setting-platform-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
}

.setting-platform-label {
    font-size: 13px;
    font-weight: 500;
    color: var(--admin-body);
}

.setting-footer {
    display: flex;
    justify-content: flex-end;
    padding-top: 4px;
}
</style>
