<template>
  <header class="site-header">
    <div class="mx-auto flex h-[60px] max-w-5xl items-center justify-between px-5">
      <NuxtLink to="/wiki/list" class="text-gray-900 transition-colors hover:text-accent dark:text-white">
        <SiteBrand name="知识库" subtitle="KNOWLEDGE BASE" />
      </NuxtLink>
      <NuxtLink to="/" class="text-sm text-gray-500 transition-colors hover:text-accent dark:text-gray-400">
        返回博客
      </NuxtLink>
    </div>
  </header>
</template>
