<template>
    <DateRangePicker :model-value="selection" :mode="mode" :label="label" :placeholder="label"
                     locale="zh-CN" :presets="presets" :labels="labels" close-on-select
                     @update:model-value="updateSelection" />
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { DateRangePicker } from 'beui-vue'

const props = defineProps({
    modelValue: [String, Array],
    presets: Array,
    mode: { type: String, default: 'range' },
    label: { type: String, default: '选择日期范围' }
})
const emit = defineEmits(['update:modelValue'])
const pendingStart = ref(null)
const selection = computed(() => {
    if (props.mode === 'single') return props.modelValue ? { from: props.modelValue, to: props.modelValue } : null
    if (pendingStart.value) return pendingStart.value
    return props.modelValue?.length === 2 ? { from: props.modelValue[0], to: props.modelValue[1] } : null
})
const labels = {
    previousMonth: '上个月', nextMonth: '下个月', previousYear: '上一年', nextYear: '下一年',
    previousYears: '前一组年份', nextYears: '后一组年份', chooseMonth: '选择月份', chooseYear: '选择年份',
    monthChoices: '月份', yearChoices: '年份', startDate: '开始日期', endDate: '结束日期',
    selectEnd: '选择结束日期', selectDate: '选择日期', clear: '清空', clearLabel: '清空日期范围',
    singleClearLabel: '清空日期', singlePlaceholder: '选择日期', singleLabel: '选择日期',
    chooseStartDate: '选择开始日期', chooseEndDate: '选择结束日期', cleared: '已清空日期范围',
    singleCleared: '已清空日期', singleSelected: '已选择 {date}', daySelected: '已选择 1 天',
    daysSelected: '已选择 {count} 天', rangeSelected: '已选择 {from} 至 {to}',
    startSelected: '已选择 {date}，请选择结束日期', rangeUnavailable: '该日期范围不可用',
    help: '使用方向键选择日期'
}

watch(() => props.modelValue, () => { pendingStart.value = null })

/**
 * 将完整日期范围或单日传给查询表单，保留日历内待选的起始日。
 */
function updateSelection(value) {
    if (props.mode === 'single') {
        emit('update:modelValue', value?.from || '')
    } else if (value && !value.to) {
        pendingStart.value = value
    } else {
        pendingStart.value = null
        emit('update:modelValue', value ? [value.from, value.to] : [])
    }
}
</script>
