<template>
  <div class="p-4">
    <el-card shadow="never">
      <el-form ref="formRef" :model="form" label-width="160px" :rules="rules">
        <el-form-item label="博客名称" prop="name">
          <el-input v-model="form.name" clearable />
        </el-form-item>
        <el-form-item label="作者名" prop="author">
          <el-input v-model="form.author" clearable />
        </el-form-item>
        <el-form-item label="博客 LOGO" prop="logo">
          <el-upload class="avatar-uploader" action="#" :on-change="handleLogoChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.logo" :src="form.logo" class="avatar" alt="logo">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="作者头像" prop="avatar">
          <el-upload class="avatar-uploader" action="#" :on-change="handleAvatarChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.avatar" :src="form.avatar" class="avatar" alt="avatar">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="介绍语" prop="introduction">
          <el-input v-model="form.introduction" type="textarea" />
        </el-form-item>
        <el-form-item label="关于我关联文章" prop="aboutId">
          <el-select v-model="form.aboutId" clearable filterable placeholder="请选择文章" class="w-full"
                     @clear="form.aboutId = null"
                     :loading="aboutOptionsLoading" :disabled="aboutOptionsLoading">
            <el-option v-for="article in aboutOptions" :key="article.value"
                       :label="article.label" :value="article.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="开启 GihHub 访问">
          <el-switch v-model="isGithubChecked" inline-prompt :active-icon="Check" :inactive-icon="Close" @change="githubSwitchChange" />
        </el-form-item>
        <el-form-item v-if="isGithubChecked" label="GitHub 主页访问地址">
          <el-input v-model="form.githubHomepage" clearable placeholder="请输入 GitHub 主页访问的 URL" />
        </el-form-item>

        <el-form-item label="开启 Gitee 访问">
          <el-switch v-model="isGiteeChecked" inline-prompt :active-icon="Check" :inactive-icon="Close" @change="giteeSwitchChange" />
        </el-form-item>
        <el-form-item v-if="isGiteeChecked" label="Gitee 主页访问地址">
          <el-input v-model="form.giteeHomepage" clearable placeholder="请输入 Gitee 主页访问的 URL" />
        </el-form-item>

        <el-form-item label="开启知乎访问">
          <el-switch v-model="isZhihuChecked" inline-prompt :active-icon="Check" :inactive-icon="Close" @change="zhihuSwitchChange" />
        </el-form-item>
        <el-form-item v-if="isZhihuChecked" label="知乎主页访问地址">
          <el-input v-model="form.zhihuHomepage" clearable placeholder="请输入知乎主页访问的 URL" />
        </el-form-item>

        <el-form-item label="开启 CSDN 访问">
          <el-switch v-model="isCSDNChecked" inline-prompt :active-icon="Check" :inactive-icon="Close" @change="csdnSwitchChange" />
        </el-form-item>
        <el-form-item v-if="isCSDNChecked" label="CSDN 主页访问地址">
          <el-input v-model="form.csdnHomepage" clearable placeholder="请输入 CSDN 主页访问的 URL" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="btnLoading" @click="onSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { Check, Close, Plus } from '@element-plus/icons-vue'
import { getAboutArticleOptions, getAdminBlogSettingsDetail, updateBlogSettings, uploadFile } from '~/composables/useBlogSettings'
import { showMessage } from '~/composables/useUtil'
import { useBlogSettingsStore } from '~/stores/blogsettings'

definePageMeta({
  layout: 'admin',
  middleware: 'auth'
})

useSeoMeta({ title: '博客设置', robots: 'noindex, nofollow' })

const blogSettingsStore = useBlogSettingsStore()
const btnLoading = ref(false)
const formRef = ref<any>(null)
const aboutOptions = ref<Array<{ label: string; value: number }>>([])
const aboutOptionsLoading = ref(false)

const isGithubChecked = ref(false)
const isGiteeChecked = ref(false)
const isZhihuChecked = ref(false)
const isCSDNChecked = ref(false)

const form = reactive({
  name: '',
  author: '',
  logo: '',
  avatar: '',
  introduction: '',
  aboutId: null as number | null,
  githubHomepage: '',
  giteeHomepage: '',
  zhihuHomepage: '',
  csdnHomepage: ''
})

const rules = {
  name: [{ required: true, message: '请输入博客名称', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者名', trigger: 'blur' }],
  logo: [{ required: true, message: '请上传博客 LOGO', trigger: 'blur' }],
  avatar: [{ required: true, message: '请上传作者头像', trigger: 'blur' }],
  introduction: [{ required: true, message: '请输入介绍语', trigger: 'blur' }]
}

const githubSwitchChange = (checked: boolean) => {
  if (!checked) form.githubHomepage = ''
}

const giteeSwitchChange = (checked: boolean) => {
  if (!checked) form.giteeHomepage = ''
}

const zhihuSwitchChange = (checked: boolean) => {
  if (!checked) form.zhihuHomepage = ''
}

const csdnSwitchChange = (checked: boolean) => {
  if (!checked) form.csdnHomepage = ''
}

const initBlogSettings = () => {
  getAdminBlogSettingsDetail().then((res: any) => {
    if (!res.success) return

    form.name = res.data.name
    form.author = res.data.author
    form.logo = res.data.logo
    form.avatar = res.data.avatar
    form.introduction = res.data.introduction
    form.aboutId = res.data.aboutId ?? null
    form.githubHomepage = res.data.githubHomepage || ''
    form.giteeHomepage = res.data.giteeHomepage || ''
    form.zhihuHomepage = res.data.zhihuHomepage || ''
    form.csdnHomepage = res.data.csdnHomepage || ''

    isGithubChecked.value = !!res.data.githubHomepage
    isGiteeChecked.value = !!res.data.giteeHomepage
    isZhihuChecked.value = !!res.data.zhihuHomepage
    isCSDNChecked.value = !!res.data.csdnHomepage
  })
}

/**
 * 读取可关联的负 ID 文章，以下拉选项展示标题。
 */
const loadAboutArticleOptions = async () => {
  aboutOptionsLoading.value = true
  try {
    const res: any = await getAboutArticleOptions()
    if (res.success) aboutOptions.value = res.data || []
  } finally {
    aboutOptionsLoading.value = false
  }
}

const uploadImage = async (file: any, field: 'logo' | 'avatar') => {
  const formData = new FormData()
  formData.append('file', file.raw)
  const res: any = await uploadFile(formData)
  if (!res.success) {
    showMessage(res.message, 'error')
    return
  }

  form[field] = res.data.url
  showMessage('上传成功')
}

const handleLogoChange = (file: any) => uploadImage(file, 'logo')
const handleAvatarChange = (file: any) => uploadImage(file, 'avatar')

const onSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  btnLoading.value = true
  updateBlogSettings(form).then(async (res: any) => {
    if (!res.success) {
      showMessage(res.message, 'error')
      return
    }

    await blogSettingsStore.getBlogSettings()
    initBlogSettings()
    showMessage('保存成功')
  }).finally(() => {
    btnLoading.value = false
  })
}

initBlogSettings()
loadAboutArticleOptions()
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  display: block;
}
</style>

<style>
.el-textarea__inner:focus {
  outline: 0 !important;
  box-shadow: 0 0 0 1px var(--el-input-focus-border-color) inset !important;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
}
</style>
