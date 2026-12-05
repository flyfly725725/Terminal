<template>
    <component :is="beui ? CreatorDialog : ElDialog" :model-value="modelValue" title="多图排版"
               width="min(720px, calc(100% - 32px))"
               :class="['markdown-gallery-dialog', { 'creator-gallery-dialog': beui }]"
               v-bind="beui ? { closeOnClickModal: false } : { appendToBody: true, zIndex: 30000, closeOnClickModal: false }"
               @update:model-value="emit('update:modelValue', $event)">
        <div class="gallery-options">
            <div class="gallery-columns">
                <span id="gallery-columns-label">列数</span>
                <Tabs v-if="beui" :model-value="String(columns)" variant="pill"
                      @update:model-value="columns = Number($event)">
                    <TabsList aria-labelledby="gallery-columns-label">
                        <TabsTrigger v-for="count in [2, 3, 4]" :key="count" :value="String(count)">
                            {{ count }} 列
                        </TabsTrigger>
                    </TabsList>
                </Tabs>
                <el-radio-group v-else v-model="columns" aria-labelledby="gallery-columns-label">
                    <el-radio-button v-for="count in [2, 3, 4]" :key="count" :value="count">
                        {{ count }} 列
                    </el-radio-button>
                </el-radio-group>
            </div>
            <ButtonBase v-if="beui" variant="outline" @click="fileInput?.click()">
                <LucidePlus :size="16" aria-hidden="true" />{{ images.length ? '继续添加' : '选择图片' }}
            </ButtonBase>
            <el-button v-else :icon="Plus" @click="fileInput?.click()">{{ images.length ? '继续添加' : '选择图片' }}</el-button>
            <input ref="fileInput" type="file" accept="image/*" multiple hidden @change="selectImages" />
        </div>
        <p class="gallery-hint">可直接插入空表格，稍后填写图片地址；也可选择图片并调整顺序，图片保留原比例。</p>
        <div v-if="images.length" class="gallery-preview" :style="{ '--gallery-preview-columns': columns }">
            <div v-for="(image, index) in images" :key="image.id" class="gallery-item">
                <button v-if="beui" type="button" class="gallery-thumbnail-button"
                        :aria-label="'预览 ' + image.name" @click="previewImage = image">
                    <img :src="image.preview" :alt="image.name" class="gallery-thumbnail" />
                </button>
                <el-image v-else :src="image.preview" :alt="image.name" fit="contain" class="gallery-thumbnail"
                          :preview-src-list="previewUrls" :initial-index="index" :z-index="30010" preview-teleported />
                <div class="gallery-item-heading">
                    <span class="gallery-item-number">{{ index + 1 }}</span>
                    <span class="gallery-item-name" :title="image.name">{{ image.name }}</span>
                </div>
                <div class="gallery-item-state" role="status">
                    <span v-if="image.status === 'uploading'" class="gallery-uploading">上传中…</span>
                    <span v-else-if="image.status === 'failed'" class="gallery-failed">上传失败</span>
                    <span v-else class="gallery-uploaded">已上传</span>
                    <ButtonBase v-if="beui && image.status === 'failed'" variant="ghost" size="sm"
                                @click="uploadImage(image)">重试</ButtonBase>
                    <el-button v-else-if="image.status === 'failed'" link type="primary" @click="uploadImage(image)">
                        重试
                    </el-button>
                </div>
                <div class="gallery-item-actions">
                    <template v-if="beui">
                        <ButtonBase variant="ghost" size="icon" :disabled="index === 0" aria-label="向前移动"
                                    title="向前移动" @click="moveImage(index, -1)">
                            <LucideArrowLeft :size="15" aria-hidden="true" />
                        </ButtonBase>
                        <ButtonBase variant="ghost" size="icon" :disabled="index === images.length - 1"
                                    aria-label="向后移动" title="向后移动" @click="moveImage(index, 1)">
                            <LucideArrowRight :size="15" aria-hidden="true" />
                        </ButtonBase>
                        <ButtonBase variant="ghost" size="icon" class="creator-danger" aria-label="移除图片"
                                    title="移除图片" @click="removeImage(image)">
                            <Trash2 :size="15" aria-hidden="true" />
                        </ButtonBase>
                    </template>
                    <template v-else>
                        <el-button text :icon="ArrowLeft" :disabled="index === 0" aria-label="向前移动"
                                   title="向前移动" @click="moveImage(index, -1)" />
                        <el-button text :icon="ArrowRight" :disabled="index === images.length - 1" aria-label="向后移动"
                                   title="向后移动" @click="moveImage(index, 1)" />
                        <el-button text type="danger" :icon="Delete" aria-label="移除图片" title="移除图片"
                                   @click="removeImage(image)" />
                    </template>
                </div>
            </div>
        </div>
        <div v-else class="gallery-empty">
            <Images v-if="beui" :size="32" aria-hidden="true" />
            <el-icon v-else :size="36"><PictureRounded /></el-icon>
            <p>无需上传图片，可直接插入 {{ columns }} 列空表格</p>
        </div>
        <template #footer>
            <div class="gallery-footer">
                <span class="gallery-summary" role="status" aria-live="polite">
                    共 {{ images.length }} 张<span v-if="uploadingCount">，{{ uploadingCount }} 张上传中</span>
                    <span v-else-if="failedCount">，{{ failedCount }} 张失败，请重试或移除</span>
                </span>
                <div class="gallery-footer-actions">
                    <ButtonBase v-if="beui" variant="outline" @click="emit('update:modelValue', false)">取消</ButtonBase>
                    <el-button v-else @click="emit('update:modelValue', false)">取消</el-button>
                    <ButtonBase v-if="beui" :disabled="!canInsert" @click="insertImages">
                        {{ images.length ? `插入（${images.length} 张）` : '插入空表格' }}
                    </ButtonBase>
                    <el-button v-else type="primary" :disabled="!canInsert" @click="insertImages">
                        {{ images.length ? `插入（${images.length} 张）` : '插入空表格' }}
                    </el-button>
                </div>
            </div>
        </template>
    </component>

    <CreatorDialog v-if="beui" :model-value="Boolean(previewImage)" :title="previewImage?.name || '图片预览'"
                   width="min(760px, calc(100vw - 32px))" class="creator-gallery-preview-dialog"
                   @update:model-value="value => { if (!value) previewImage = null }">
        <img v-if="previewImage" :src="previewImage.preview" :alt="previewImage.name" class="gallery-full-preview" />
    </CreatorDialog>
</template>

<script setup>
import { computed, inject, onUnmounted, ref, watch } from 'vue'
import { ArrowLeft, ArrowRight, Delete, PictureRounded, Plus } from '@element-plus/icons-vue'
import { ArrowLeft as LucideArrowLeft, ArrowRight as LucideArrowRight, Images, Plus as LucidePlus, Trash2 } from 'lucide-vue-next'
import { ButtonBase, Tabs, TabsList, TabsTrigger } from 'beui-vue'
import { ElDialog } from 'element-plus'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'
import { uploadFile } from '@/api/admin/file'
import { showMessage as elementMessage } from '@/composables/util'
import { createMarkdownGallery, isGalleryImageUrl } from '@/composables/markdownGallery'

const props = defineProps({
    modelValue: { type: Boolean, default: false },
    beui: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'insert'])
const showMessage = props.beui ? inject('showFrontendToast', elementMessage) : elementMessage
const columns = ref(2)
const images = ref([])
const previewImage = ref(null)
const fileInput = ref(null)
let session = 0
let nextImageId = 0

const previewUrls = computed(() => images.value.map((image) => image.preview))
const uploadingCount = computed(() => images.value.filter((image) => image.status === 'uploading').length)
const failedCount = computed(() => images.value.filter((image) => image.status === 'failed').length)
const canInsert = computed(() => !uploadingCount.value && !failedCount.value)

watch(() => props.modelValue, resetGallery)
onUnmounted(resetGallery)

/**
 * 关闭或重新打开排版弹窗时释放本地预览，并使上次未结束的上传结果失效。
 */
function resetGallery() {
    session++
    previewImage.value = null
    images.value.forEach((image) => URL.revokeObjectURL(image.preview))
    images.value = []
    columns.value = 2
    if (fileInput.value) fileInput.value.value = ''
}

/**
 * 先按用户选择顺序建立图片项，再分别上传，避免异步完成顺序改变排版。
 */
function selectImages(event) {
    const files = Array.from(event.target.files || [])
    event.target.value = ''
    const validFiles = files.filter((file) => file.type.startsWith('image/') && file.size > 0)
    if (validFiles.length !== files.length) showMessage('请选择有效的图片文件', 'warning')
    if (!validFiles.length) return
    const addedImages = validFiles.map((file) => ({
        id: ++nextImageId, name: file.name, file, preview: URL.createObjectURL(file), url: '', status: 'uploading'
    }))
    images.value.push(...addedImages)
    // 从响应式列表取得图片项，保证上传状态变化能立即刷新界面。
    images.value.slice(-addedImages.length).forEach((image) => uploadImage(image))
}

/**
 * 上传单张图片并允许失败后重试，忽略已关闭弹窗或已移除图片的旧响应。
 */
async function uploadImage(image) {
    const uploadSession = session
    image.status = 'uploading'
    try {
        const data = new FormData()
        data.append('file', image.file)
        const result = await uploadFile(data)
        if (uploadSession !== session || !images.value.includes(image)) return
        if (!result.success || !isGalleryImageUrl(result.data?.url)) {
            image.status = 'failed'
            showMessage(`${image.name} 上传失败，请重试`, 'error')
            return
        }
        image.url = result.data.url
        image.status = 'uploaded'
    } catch {
        if (uploadSession === session && images.value.includes(image)) image.status = 'failed'
    }
}

/**
 * 调整相邻图片的展示顺序，同时保持上传状态与原图片绑定。
 */
function moveImage(index, direction) {
    const target = index + direction
    if (target < 0 || target >= images.value.length) return
    const [image] = images.value.splice(index, 1)
    images.value.splice(target, 0, image)
}

/**
 * 从本次排版中移除图片并释放预览，不删除服务器上的原始文件。
 */
function removeImage(image) {
    if (previewImage.value?.id === image.id) previewImage.value = null
    images.value = images.value.filter((item) => item.id !== image.id)
    URL.revokeObjectURL(image.preview)
}

/**
 * 按所选列数插入空表格或已上传的图片组，失败或上传中的图片需先处理。
 */
function insertImages() {
    if (!canInsert.value) return
    const content = createMarkdownGallery(images.value, columns.value)
    if (content) emit('insert', content)
}
</script>

<style scoped>
:global(.creator-dialog-shell:has(.creator-gallery-dialog) .be-mm-backdrop),
:global(.creator-dialog-shell:has(.creator-gallery-dialog) .be-mm-layer) { z-index: 130; }
:global(.creator-dialog-shell:has(.creator-gallery-preview-dialog) .be-mm-backdrop),
:global(.creator-dialog-shell:has(.creator-gallery-preview-dialog) .be-mm-layer) { z-index: 140; }
.gallery-options, .gallery-columns, .gallery-footer, .gallery-footer-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}
.gallery-options, .gallery-footer { justify-content: space-between; flex-wrap: wrap; }
.gallery-columns { color: var(--el-text-color-primary); }
.gallery-hint { margin: 16px 0; color: var(--el-text-color-secondary); font-size: 13px; }
.gallery-preview {
    display: grid;
    grid-template-columns: repeat(var(--gallery-preview-columns), minmax(0, 1fr));
    gap: 12px;
    max-height: min(52vh, 520px);
    overflow-y: auto;
}
.gallery-item { min-width: 0; padding: 8px; border: 1px solid var(--el-border-color); border-radius: 8px; }
.gallery-thumbnail-button {
    display: block;
    width: 100%;
    padding: 0;
    border: 0;
    background: transparent;
    cursor: zoom-in;
}
.gallery-thumbnail {
    display: block;
    width: 100%;
    aspect-ratio: 4 / 3;
    border-radius: 4px;
    background: var(--el-fill-color-light);
    object-fit: contain;
    cursor: zoom-in;
}
.gallery-item-heading { display: flex; align-items: center; gap: 6px; margin-top: 8px; font-size: 12px; }
.gallery-item-number { flex: none; color: var(--el-text-color-secondary); }
.gallery-item-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.gallery-item-state {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: 28px;
    font-size: 12px;
}
.gallery-uploading { color: var(--el-text-color-secondary); }
.gallery-uploaded { color: var(--el-color-success); }
.gallery-failed { color: var(--el-color-danger); }
.creator-gallery-dialog .gallery-uploaded { color: var(--beui-success); }
.creator-gallery-dialog .gallery-failed { color: var(--beui-destructive); }
.gallery-item-actions { display: flex; justify-content: space-between; margin: 0 -4px; }
.gallery-item-actions .el-button { min-width: 36px; height: 36px; margin: 0; padding: 8px; }
.gallery-empty {
    display: grid;
    justify-items: center;
    padding: 44px 12px;
    border: 1px dashed var(--el-border-color);
    border-radius: 8px;
    text-align: center;
    color: var(--el-text-color-secondary);
}
.gallery-empty p { margin: 12px 0 0; }
.gallery-summary { color: var(--el-text-color-secondary); font-size: 13px; }
.gallery-footer-actions .el-button { margin: 0; }
.creator-gallery-dialog .gallery-footer { margin-top: 16px; }
.gallery-full-preview { display: block; width: 100%; max-height: 70dvh; object-fit: contain; }
@media (max-width: 640px) {
    .gallery-preview { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
    .gallery-item-actions .el-button { min-width: 44px; height: 44px; padding: 8px; }
    .gallery-footer { gap: 16px; }
    .gallery-footer-actions { margin-left: auto; }
}
@media (max-width: 360px) {
    .gallery-preview { grid-template-columns: minmax(0, 1fr); }
}
</style>
