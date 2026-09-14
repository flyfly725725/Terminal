<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900">
    <CreatorHeader @toggle-mobile-menu="mobileMenuOpen = !mobileMenuOpen" />
    <div class="flex">
      <CreatorSidebar :mobile-menu-open="mobileMenuOpen" @close-mobile-menu="mobileMenuOpen = false" />
      <main class="min-w-0 flex-1 overflow-x-hidden px-4 py-4 pb-24 sm:p-6 sm:pb-6">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
const mobileMenuOpen = ref(false)
</script>
