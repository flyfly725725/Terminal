<template>
  <span class="brand-mark" :class="{ 'brand-mark-large': size === 'large' }" aria-hidden="true">
    <span>&gt;</span>
    <span class="brand-cursor">_</span>
  </span>
</template>

<script setup lang="ts">
defineProps<{
  size?: 'default' | 'large'
}>()
</script>

<style scoped>
.brand-mark {
  display: inline-flex;
  width: 34px;
  height: 34px;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  gap: 1px;
  border-radius: 6px;
  background: #17201c;
  color: #74e0b7;
  font-family: "SF Mono", "Fira Code", Consolas, monospace;
  font-size: 15px;
  font-weight: 700;
  line-height: 1;
}

.brand-mark-large {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  font-size: 24px;
}

.brand-cursor {
  animation: cursor-blink 1.2s steps(1) infinite;
}

@keyframes cursor-blink {
  0%, 48% { opacity: 1; }
  49%, 100% { opacity: 0.16; }
}

@media (prefers-reduced-motion: reduce) {
  .brand-cursor {
    animation: none;
    opacity: 1;
  }
}
</style>
