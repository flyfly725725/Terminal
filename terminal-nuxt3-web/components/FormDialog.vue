<template>
  <el-dialog
    v-model="visible"
    :title="props.title"
    :width="props.width"
    :draggable="true"
    :destroy-on-close="props.destroyOnClose"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <slot />
    <template #footer>
      <div class="flex justify-end gap-2">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="buttonLoading" @click="submit">
          {{ props.confirmText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  title?: string
  width?: string
  destroyOnClose?: boolean
  confirmText?: string
}>(), {
  width: '40%',
  destroyOnClose: false,
  confirmText: '提交'
})

const emit = defineEmits<{
  (event: 'submit'): void
  (event: 'close'): void
}>()

const visible = ref(false)
const buttonLoading = ref(false)

const open = () => { visible.value = true }
const close = () => { visible.value = false }
const showBtnLoading = () => { buttonLoading.value = true }
const closeBtnLoading = () => { buttonLoading.value = false }
const submit = () => emit('submit')
const handleClose = () => emit('close')

defineExpose({ open, close, showBtnLoading, closeBtnLoading })
</script>
