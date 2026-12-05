<template>
    <Teleport to="body">
        <div class="creator-dialog-shell" :class="{ 'creator-dialog-fullscreen': fullscreen }"
             @click.capture="preventBackdropClose" @keydown.esc="preventEscapeClose"
             :style="{ '--creator-dialog-width': width }">
            <MorphingModal :view-id="modelValue ? 'form' : null" placement="center" :label="title"
                           :labels="{ close: '关闭' }" @update:view-id="view => { if (!view) requestClose() }">
                <div class="creator-dialog-content" v-bind="$attrs">
                    <slot v-if="$slots.header" name="header" />
                    <div v-else-if="title && !fullscreen" class="creator-dialog-heading">
                        <h2>{{ title }}</h2>
                        <ButtonBase v-if="showClose" size="icon" variant="ghost" aria-label="关闭" @click="requestClose()">
                            <X :size="18" aria-hidden="true" />
                        </ButtonBase>
                    </div>
                    <slot />
                    <slot name="footer" />
                </div>
            </MorphingModal>
        </div>
    </Teleport>
</template>

<script setup>
import { watch } from 'vue'
import { ButtonBase, MorphingModal } from 'beui-vue'
import { X } from 'lucide-vue-next'

defineOptions({ inheritAttrs: false })
const props = defineProps({
    modelValue: Boolean,
    title: String,
    width: { type: String, default: '480px' },
    fullscreen: Boolean,
    showClose: { type: Boolean, default: true },
    closeOnClickModal: { type: Boolean, default: false },
    closeOnPressEscape: { type: Boolean, default: true },
    beforeClose: Function
})
const emit = defineEmits(['update:modelValue', 'closed'])

watch(() => props.modelValue, visible => { if (!visible) emit('closed') })

/**
 * 避免误点遮罩时关闭仍在编辑的表单。
 */
function preventBackdropClose(event) {
    if (!props.closeOnClickModal && event.target.matches?.('.be-mm-backdrop')) event.stopPropagation()
}

/**
 * 保留全屏编辑和提交期间的键盘关闭规则。
 */
function preventEscapeClose(event) {
    if (!props.closeOnPressEscape) event.stopPropagation()
}

/**
 * 保留编辑器的关闭校验，并在关闭时清理表单会话。
 */
function requestClose() {
    if (props.beforeClose) {
        props.beforeClose(() => emit('update:modelValue', false))
    } else {
        emit('update:modelValue', false)
    }
}
</script>

<style>
.creator-dialog-shell .be-mm-panel {
    max-width: var(--creator-dialog-width);
    max-height: calc(100dvh - 32px);
    overflow: auto;
    overscroll-behavior: contain;
}
.creator-dialog-shell .be-mm-body { padding: 0; }
.creator-dialog-shell .be-mm-backdrop { background: var(--beui-modal-backdrop); }
.creator-dialog-content {
    --el-bg-color: var(--beui-background);
    --el-fill-color-light: var(--beui-card);
    --el-border-color: var(--beui-border-strong);
    --el-border-color-light: var(--beui-border);
    --el-border-color-lighter: var(--beui-border);
    --el-text-color-primary: var(--beui-foreground);
    --el-text-color-regular: var(--beui-muted-foreground);
    --el-text-color-secondary: var(--beui-muted-foreground);
    --el-color-primary: var(--beui-primary);
    padding: clamp(16px, 3vw, 24px);
    color: var(--beui-foreground);
    background: var(--beui-background);
}
.creator-dialog-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; gap: 12px; }
.creator-dialog-heading h2 { font-size: 20px; font-weight: 650; }
.creator-dialog-fullscreen .be-mm-layer { inset: 0; }
.creator-dialog-fullscreen .be-mm-panel {
    height: 100dvh;
    max-height: none;
    max-width: none;
    border: 0;
    border-radius: 0;
}
.creator-dialog-fullscreen .be-mm-body, .creator-dialog-fullscreen .creator-dialog-content { height: 100%; }
.creator-dialog-fullscreen .creator-dialog-content { padding: 0; }
.creator-dialog-shell .creator-field-error { margin: 6px 0 0; color: var(--beui-destructive); font-size: 12px; line-height: 1.5; }
.creator-image-picker { position: relative; display: grid; place-items: center; width: 128px; height: 80px; overflow: hidden;
    border: 1px dashed var(--beui-border-strong); border-radius: 10px; color: var(--beui-muted-foreground); cursor: pointer; }
.creator-image-picker:focus-within { outline: 2px solid var(--beui-ring); }
.creator-image-picker img { width: 100%; height: 100%; object-fit: cover; }
.creator-image-picker input { position: absolute; inset: 0; width: 100%; height: 100%; opacity: 0; cursor: pointer; }
.creator-editor-label { display: grid; gap: 6px; font-size: 13px; font-weight: 600; }
.creator-textarea { width: 100%; resize: vertical; border: 1px solid var(--beui-border-strong); border-radius: 10px;
    background: var(--beui-background); color: var(--beui-foreground); padding: 10px 12px; font-weight: 400; }
.creator-textarea:focus { outline: 2px solid var(--beui-ring); border-color: var(--beui-ring); box-shadow: none; }
.creator-dialog-shell .creator-danger { color: var(--beui-destructive); }
</style>
