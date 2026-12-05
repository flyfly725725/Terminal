<template>
    <Select
        :model-value="String(modelValue ?? 'all')" :options="choices" :label="label"
        :placeholder="placeholder" :disabled="disabled"
        @update:model-value="selectValue"
    />
</template>

<script setup>
import { computed } from 'vue'
import { Select } from 'beui-vue'

const props = defineProps({
    modelValue: [String, Number],
    options: { type: Array, required: true },
    label: String,
    placeholder: String,
    disabled: Boolean
})
const emit = defineEmits(['update:modelValue'])

const choices = computed(() => props.options.map(option => ({
    ...option,
    value: String(option.value ?? 'all')
})))

/**
 * 从下拉选项取回接口使用的原始类型，保留数字和全部选项的空值。
 */
function selectValue(value) {
    const selected = props.options.find(option => String(option.value ?? 'all') === value)
    emit('update:modelValue', selected?.value ?? null)
}
</script>
