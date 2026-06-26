<template>
  <view class="search-bar">
    <view class="search-input-wrapper">
      <text class="search-icon">🔍</text>
      <input
        class="search-input"
        type="text"
        :value="modelValue"
        :placeholder="placeholder"
        confirm-type="search"
        @input="onInput"
        @confirm="onSearch"
        @focus="onFocus"
        @blur="onBlur"
      />
      <view
        v-if="modelValue"
        class="clear-btn"
        @click="onClear"
      >
        <text class="clear-icon">✕</text>
      </view>
    </view>
    <view
      v-if="showCancel"
      class="cancel-btn"
      @click="onCancel"
    >
      <text class="cancel-text">取消</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '搜索文章...'
  },
  showCancel: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'search', 'focus', 'blur', 'cancel'])

const isFocused = ref(false)

function onInput(e) {
  emit('update:modelValue', e.detail.value)
}

function onSearch() {
  emit('search', props.modelValue)
}

function onFocus() {
  isFocused.value = true
  emit('focus')
}

function onBlur() {
  isFocused.value = false
  emit('blur')
}

function onClear() {
  emit('update:modelValue', '')
  emit('search', '')
}

function onCancel() {
  emit('update:modelValue', '')
  emit('cancel')
}
</script>

<style  scoped>

.search-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 24rpx;
  background: #fff;
}

.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 9999rpx;
  padding: 0 24rpx;
  height: 72rpx;
}

.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1a1a1a;
  height: 72rpx;
  line-height: 72rpx;
}

.clear-btn {
  padding: 8rpx;
}

.clear-icon {
  font-size: 28rpx;
  color: #888;
}

.cancel-btn {
  padding: 8rpx 12rpx;
}

.cancel-text {
  font-size: 28rpx;
  color: #10b981;
}
</style>
