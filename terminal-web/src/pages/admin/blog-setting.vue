<template>
  <div>
    <el-card shadow="never" class="admin-setting-panel">
      <el-form ref="formRef" :model="form" :label-width="isMobile ? 'auto' : '160px'"
               :label-position="isMobile ? 'top' : 'right'" :rules="rules">
        <el-form-item label="博客名称" prop="name">
          <el-input v-model="form.name" clearable/>
        </el-form-item>
        <el-form-item label="作者名" prop="author">
          <el-input v-model="form.author" clearable/>
        </el-form-item>
        <el-form-item label="博客 LOGO" prop="logo">
          <el-upload class="avatar-uploader" action="#" :on-change="handleLogoChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.logo" :src="form.logo" class="avatar"/>
            <el-icon v-else class="avatar-uploader-icon"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="作者头像" prop="avatar">
          <el-upload class="avatar-uploader" action="#" :on-change="handleAvatarChange" :auto-upload="false" :show-file-list="false">
            <img v-if="form.avatar" :src="form.avatar" class="avatar"/>
            <el-icon v-else class="avatar-uploader-icon"><Plus/></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="介绍语" prop="introduction">
          <el-input v-model="form.introduction" type="textarea" :rows="4"/>
        </el-form-item>
        <el-form-item label="关于我关联文章" prop="aboutId">
          <el-select v-model="form.aboutId" clearable filterable placeholder="请选择文章" class="w-full"
                     @clear="form.aboutId = null"
                     :loading="aboutOptionsLoading" :disabled="aboutOptionsLoading">
            <el-option v-for="article in aboutOptions" :key="article.value"
                       :label="article.label" :value="article.value"/>
          </el-select>
        </el-form-item>

        <!-- 第三方平台配置 -->
        <template v-for="platform in platforms" :key="platform.key">
          <el-form-item :label="`开启 ${platform.label} 访问`">
            <el-switch v-model="platformStates[platform.key]" inline-prompt :active-icon="Check" :inactive-icon="Close" @change="onPlatformSwitchChange(platform)"/>
          </el-form-item>
          <el-form-item :label="`${platform.label} 主页访问地址`" v-if="platformStates[platform.key]">
            <el-input v-model="form[platform.field]" clearable :placeholder="`请输入 ${platform.label} 主页访问的 URL`"/>
          </el-form-item>
        </template>

        <el-form-item>
          <el-button type="primary" :loading="btnLoading" @click="onSubmit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useMediaQuery } from '@vueuse/core'
import { getAboutArticleOptions, getBlogSettingsDetail, updateBlogSettings } from '@/api/admin/blogsettings'
import { useBlogSettingsStore } from '@/stores/blogsettings'
import { showMessage } from '@/composables/util'
import { useFileUpload } from '@/composables/useFileUpload'
import { Check, Close } from '@element-plus/icons-vue'

// 使用文件上传 composable
const { createUploader } = useFileUpload()
const isMobile = useMediaQuery('(max-width: 640px)')

// 按钮 loading 状态
const btnLoading = ref(false)
// 表单引用
const formRef = ref(null)
const aboutOptions = ref([])
const aboutOptionsLoading = ref(false)
const blogSettingsStore = useBlogSettingsStore()

// 第三方平台配置
const platforms = [
  { key: 'github', label: 'GitHub', field: 'githubHomepage' },
  { key: 'gitee', label: 'Gitee', field: 'giteeHomepage' },
  { key: 'zhihu', label: '知乎', field: 'zhihuHomepage' },
  { key: 'csdn', label: 'CSDN', field: 'csdnHomepage' }
]

// 平台开关状态
const platformStates = reactive({
  github: false,
  gitee: false,
  zhihu: false,
  csdn: false
})

// 平台开关变化处理
const onPlatformSwitchChange = (platform) => {
  if (!platformStates[platform.key]) {
    form[platform.field] = ''
  }
}

// 表单对象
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

// 规则校验
const rules = {
  name: [{ required: true, message: '请输入博客名称', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者名', trigger: 'blur' }],
  logo: [{ required: true, message: '请上传博客 LOGO', trigger: 'blur' }],
  avatar: [{ required: true, message: '请上传作者头像', trigger: 'blur' }],
  introduction: [{ required: true, message: '请输入介绍语', trigger: 'blur' }]
}

// 上传 LOGO
const handleLogoChange = createUploader((url) => { form.logo = url })

// 上传作者头像
const handleAvatarChange = createUploader((url) => { form.avatar = url })

// 初始化博客设置数据
function initBlogSettings() {
  getBlogSettingsDetail().then((res) => {
    if (res.success) {
      form.name = res.data.name
      form.author = res.data.author
      form.logo = res.data.logo
      form.avatar = res.data.avatar
      form.introduction = res.data.introduction
      form.aboutId = res.data.aboutId ?? null

      // 设置第三方平台信息
      platforms.forEach(platform => {
        const value = res.data[platform.field]
        platformStates[platform.key] = !!value
        if (value) {
          form[platform.field] = value
        }
      })
    }
  })
}

/**
 * 读取可公开展示的负 ID 文章供博客设置选择。
 */
function loadAboutArticleOptions() {
  aboutOptionsLoading.value = true
  getAboutArticleOptions().then((res) => {
    if (res.success) aboutOptions.value = res.data || []
  }).finally(() => { aboutOptionsLoading.value = false })
}

// 保存博客设置
const onSubmit = () => {
  formRef.value.validate((valid) => {
    if (!valid) return
    btnLoading.value = true
    updateBlogSettings(form).then(async (res) => {
      if (res.success === false) {
        showMessage(res.message, 'error')
        return
      }
      initBlogSettings()
      await blogSettingsStore.getBlogSettings(true)
      showMessage('保存成功')
    }).finally(() => btnLoading.value = false)
  })
}

// 初始化
initBlogSettings()
loadAboutArticleOptions()
</script>

<style scoped>
.admin-setting-panel {
  width: 100%;
  max-width: 880px;
}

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
