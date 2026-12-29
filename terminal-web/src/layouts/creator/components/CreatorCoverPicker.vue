<template>
    <div class="creator-cover-picker" :aria-busy="uploading">
        <img v-if="cover" :src="cover" :alt="label" class="creator-cover-preview" draggable="false" />
        <FileUpload :model-value="[]" accept="image/*" :multiple="false" :disabled="disabled || uploading"
                    :title="uploading ? '封面上传中…' : '拖放图片到这里'" description=""
                    :browse-label="cover ? '更换封面' : '选择图片'" :labels="{ input: `上传${label}` }"
                    @files-added="selectCover" @dragover.prevent @drop.prevent />
    </div>
</template>

<script setup>
import { inject } from 'vue'
import { FileUpload } from 'beui-vue'

const props = defineProps({
    cover: String,
    label: { type: String, required: true },
    disabled: Boolean,
    uploading: Boolean
})
const emit = defineEmits(['select'])
const showMessage = inject('showFrontendToast')

/**
 * 将点击选择和拖放统一为单张封面选择，上传前拦截空文件和非图片。
 */
function selectCover(_items, [file]) {
    if (!file || props.disabled || props.uploading) return
    if (!file.type.startsWith('image/') || file.size === 0) {
        showMessage('请选择非空的图片文件', 'warning')
        return
    }
    emit('select', file)
}
</script>

<style scoped>
.creator-cover-picker {
    display: grid;
    gap: 8px;
}
.creator-cover-preview {
    width: 128px;
    height: 80px;
    border-radius: 10px;
    object-fit: cover;
}
.creator-cover-picker :deep(.be-file-upload-dropzone.is-row) {
    gap: 8px;
    padding: 10px;
}
.creator-cover-picker :deep(.be-file-upload-icon.is-row) {
    width: 40px;
    height: 40px;
}
.creator-cover-picker :deep(.be-file-upload-description:empty),
.creator-cover-picker :deep(.be-file-upload-queue) {
    display: none;
}
</style>
