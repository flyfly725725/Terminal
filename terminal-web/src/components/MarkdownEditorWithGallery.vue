<template>
    <div class="markdown-editor-with-gallery" :class="[$attrs.class, { 'is-beui': beui }]" :style="$attrs.style">
        <MdEditor ref="editorRef" v-bind="{ ...$attrs, class: undefined, style: undefined }"
                  class="gallery-editor" :model-value="modelValue" :toolbars="toolbars"
                  @update:model-value="emit('update:modelValue', $event)" @onFocus="hasFocused = true">
            <template #defToolbars>
                <NormalToolbar class="gallery-toolbar-button" title="多图排版" aria-label="多图排版"
                               @onClick="openGallery">
                    <Images v-if="beui" :size="16" class="gallery-toolbar-icon" aria-hidden="true" />
                    <el-icon v-else class="gallery-toolbar-icon"><PictureRounded /></el-icon>
                    <span>多图排版</span>
                </NormalToolbar>
            </template>
        </MdEditor>
        <MarkdownGalleryDialog v-model="galleryVisible" :beui="beui" @insert="insertGallery" />
    </div>
</template>

<script setup>
import { ref } from 'vue'
import { MdEditor, NormalToolbar, allToolbar } from 'md-editor-v3'
import { PictureRounded } from '@element-plus/icons-vue'
import { Images } from 'lucide-vue-next'
import 'md-editor-v3/lib/style.css'
import MarkdownGalleryDialog from '@/components/MarkdownGalleryDialog.vue'

defineOptions({ inheritAttrs: false })
defineProps({
    modelValue: { type: String, default: '' },
    beui: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])
const editorRef = ref(null)
const galleryVisible = ref(false)
const hasFocused = ref(false)
const toolbars = [...allToolbar]
toolbars.splice(toolbars.indexOf('save') + 1, 0, 0)
let insertionRange = null

/**
 * 在弹窗取得焦点前记录正文选区，首次使用时默认插入到正文末尾。
 */
function openGallery() {
    if (galleryVisible.value) return
    const view = editorRef.value?.getEditorView()
    if (!view) return
    const { from, to } = view.state.selection.main
    const end = view.state.doc.length
    insertionRange = hasFocused.value ? { from, to } : { from: end, to: end }
    galleryVisible.value = true
}

/**
 * 恢复打开弹窗时的选区，通过编辑器原生命令插入图片组并保留撤销记录。
 */
function insertGallery(content) {
    const editor = editorRef.value
    const view = editor?.getEditorView()
    if (!view || !insertionRange) return
    const from = Math.min(insertionRange.from, view.state.doc.length)
    const to = Math.min(insertionRange.to, view.state.doc.length)
    view.dispatch({ selection: { anchor: from, head: to } })
    editor.insert(() => ({ targetValue: content, select: false }))
    galleryVisible.value = false
}
</script>

<style scoped>
.markdown-editor-with-gallery {
    display: flex;
    flex-direction: column;
    width: 100%;
    height: 100%;
    min-width: 0;
    min-height: 0;
    box-sizing: border-box;
}
.gallery-editor { width: 100%; height: 100%; min-height: 0; border: 0; }
.gallery-toolbar-button {
    flex: none;
    flex-direction: row;
    gap: 5px;
    min-height: 28px;
    padding: 0 8px;
    white-space: nowrap;
    font-size: 13px;
    color: var(--el-color-primary);
}
.is-beui .gallery-toolbar-button {
    color: var(--beui-accent-text);
}
.gallery-toolbar-icon { width: 18px; height: 18px; font-size: 18px; }
</style>
