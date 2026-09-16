<template>
  <view class="search-bar">
    <view class="search-input-wrapper">
      <image class="search-icon" src="/static/icons/search-magnifier.png" mode="aspectFit" />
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
        <image class="clear-icon" src="/static/icons/clear.png" mode="aspectFit" />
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

function onInput(e) {
  emit('update:modelValue', e.detail.value)
}

function onSearch() {
  emit('search', props.modelValue)
}

function onFocus() {
  emit('focus')
}

function onBlur() {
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

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 0;
}

.search-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  height: 76rpx;
  padding: 0 24rpx;
  border: 1rpx solid #cdd4cf;
  border-radius: 10rpx;
  background: #ffffff;
}

.search-icon {
  width: 28rpx;
  height: 28rpx;
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  height: 74rpx;
  color: #17201c;
  line-height: 74rpx;
}

.clear-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48rpx;
  height: 48rpx;
}

.clear-icon {
  width: 28rpx;
  height: 28rpx;
}

.cancel-btn {
  padding: 8rpx 12rpx;
}

.cancel-text {
  font-size: 28rpx;
  color: #087451;
}
</style>
