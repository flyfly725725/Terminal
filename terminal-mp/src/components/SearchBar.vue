<template>
    <view class="search-bar" :class="themeStore.themeClass">
        <view class="search-input-wrapper" :class="{ focused }">
            <view class="search-icon" aria-hidden="true" />
            <input class="search-input" type="text" :value="modelValue" :placeholder="placeholder"
                    placeholder-style="color: var(--beui-muted-foreground)" confirm-type="search" :focus="focus"
                    @input="onInput" @confirm="onSearch" @focus="onFocus" @blur="onBlur" />
            <button v-if="modelValue" class="clear-btn" aria-label="清空搜索" @click="onClear">
                <view class="clear-icon" aria-hidden="true" />
            </button>
        </view>
        <button v-if="showCancel" class="cancel-btn" @click="onCancel">取消</button>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { useThemeStore } from '@/stores/theme'

const props = defineProps({
    modelValue: { type: String, default: '' },
    placeholder: { type: String, default: '搜索文章...' },
    showCancel: { type: Boolean, default: false },
    focus: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'search', 'focus', 'blur', 'cancel'])
const themeStore = useThemeStore()
const focused = ref(false)

/**
 * 同步输入的关键词，交由页面管理搜索条件。
 */
function onInput(event) {
    emit('update:modelValue', event.detail.value)
}

/**
 * 将键盘确认操作交给页面执行当前关键词搜索。
 */
function onSearch() {
    emit('search', props.modelValue)
}

/**
 * 显示搜索栏聚焦边框，并通知页面调整搜索状态。
 */
function onFocus() {
    focused.value = true
    emit('focus')
}

/**
 * 收起搜索栏聚焦边框，同时保留已输入关键词。
 */
function onBlur() {
    focused.value = false
    emit('blur')
}

/**
 * 清空关键词并通知页面恢复未筛选的搜索结果。
 */
function onClear() {
    emit('update:modelValue', '')
    emit('search', '')
}

/**
 * 清空当前输入并交由页面结束搜索流程。
 */
function onCancel() {
    emit('update:modelValue', '')
    emit('cancel')
}
</script>

<style lang="scss" scoped>
.search-bar {
    display: flex;
    align-items: center;
    gap: 12rpx;
    padding: 16rpx 0;
}
.search-input-wrapper {
    display: flex;
    flex: 1;
    align-items: center;
    min-width: 0;
    height: 88rpx;
    min-height: 44px;
    padding-left: 28rpx;
    border: 1rpx solid var(--beui-border);
    border-radius: 9999rpx;
    background: var(--beui-card);
    color: var(--beui-muted-foreground);
    transition: border-color 0.18s ease;
}
.search-input-wrapper.focused {
    border-color: var(--beui-input-focus);
}
.search-icon {
    position: relative;
    width: 26rpx;
    height: 26rpx;
    flex: 0 0 26rpx;
    margin: -4rpx 22rpx 0 0;
    border: 3rpx solid currentColor;
    border-radius: 50%;
}
.search-icon::after {
    content: '';
    position: absolute;
    right: -10rpx;
    bottom: -5rpx;
    width: 12rpx;
    height: 3rpx;
    border-radius: 3rpx;
    background: currentColor;
    transform: rotate(45deg);
}
.search-input {
    flex: 1;
    min-width: 0;
    height: 100%;
    color: var(--beui-foreground);
    font-size: 28rpx;
}
.clear-btn, .cancel-btn {
    display: flex;
    flex: 0 0 auto;
    align-items: center;
    justify-content: center;
    min-width: max(88rpx, 44px);
    min-height: max(88rpx, 44px);
    margin: 0;
    padding: 0 12rpx;
    border: 0;
    border-radius: 9999rpx;
    background: transparent;
    color: var(--beui-muted-foreground);
    font-size: 26rpx;
    line-height: 1.4;
}
.clear-icon {
    position: relative;
    width: 28rpx;
    height: 28rpx;
}
.clear-icon::before, .clear-icon::after {
    content: '';
    position: absolute;
    top: 13rpx;
    left: 0;
    width: 28rpx;
    height: 3rpx;
    border-radius: 3rpx;
    background: currentColor;
    transform: rotate(45deg);
}
.clear-icon::after {
    transform: rotate(-45deg);
}
.clear-btn:active, .cancel-btn:active {
    color: var(--beui-foreground);
}
</style>
