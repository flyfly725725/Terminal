<template>
    <CreatorDialog v-model="dialogVisible" :title="title" :width="resolvedWidth"
                   :close-on-click-modal="false" :close-on-press-escape="false"
                   @closed="emit('closed')">
        <slot v-if="!destroyOnClose || dialogVisible" />
        <template #footer>
            <div class="admin-form-dialog-footer">
                <ButtonBase type="button" variant="outline" :disabled="btnLoading" @click="close">
                    取消
                </ButtonBase>
                <ButtonBase type="button" :disabled="btnLoading" @click="submit">
                    {{ btnLoading ? '提交中...' : confirmText }}
                </ButtonBase>
            </div>
        </template>
    </CreatorDialog>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ButtonBase } from 'beui-vue'
import CreatorDialog from '@/layouts/creator/components/CreatorDialog.vue'

const props = defineProps({
    title: String,
    width: {
        type: String,
        default: '480px'
    },
    destroyOnClose: {
        type: Boolean,
        default: false
    },
    confirmText: {
        type: String,
        default: '提交'
    }
})

const emit = defineEmits(['submit', 'closed'])
const btnLoading = ref(false)
const dialogVisible = ref(false)

const resolvedWidth = computed(() => {
    if (!props.width) return 'min(480px, calc(100vw - 32px))'
    if (props.width.endsWith('%')) {
        const ratio = Number.parseFloat(props.width)
        const px = Number.isFinite(ratio) ? Math.max(420, Math.round(ratio * 12)) : 480
        return `min(${px}px, calc(100vw - 32px))`
    }
    return `min(${props.width}, calc(100vw - 32px))`
})

/**
 * 标记表单弹窗提交按钮进入加载态，防止重复提交。
 */
function showBtnLoading() {
    btnLoading.value = true
}

/**
 * 恢复表单弹窗提交按钮的可点击状态。
 */
function closeBtnLoading() {
    btnLoading.value = false
}

/**
 * 打开表单弹窗。
 */
function open() {
    dialogVisible.value = true
}

/**
 * 关闭表单弹窗。
 */
function close() {
    dialogVisible.value = false
}

/**
 * 触发父组件的表单提交处理。
 */
function submit() {
    emit('submit')
}

defineExpose({
    open,
    close,
    showBtnLoading,
    closeBtnLoading
})
</script>

<style scoped>
.admin-form-dialog-footer {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 20px;
}
</style>
