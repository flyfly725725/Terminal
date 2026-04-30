<template>
  <el-dialog v-model="visible" :title="isEdit ? '编辑目录' : '添加目录'" width="500px" @closed="closeDialog">
    <el-form ref="formRef" :model="form" label-width="80px">
      <el-form-item label="目录名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入目录名称" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="submit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
const visible = ref(false)
const isEdit = ref(false)
const formRef = ref<any>(null)
const form = reactive({
  id: null as number | null,
  name: '',
  sort: 0
})
const emit = defineEmits(['refresh'])

const open = (id?: number) => {
  isEdit.value = !!id
  form.id = id || null
  form.name = ''
  form.sort = 0
  visible.value = true
}

const closeDialog = () => {
  visible.value = false
  formRef.value?.resetFields()
}

const submit = () => {
  if (!form.name) return
  emit('refresh', form)
  closeDialog()
}

defineExpose({ open })
</script>
