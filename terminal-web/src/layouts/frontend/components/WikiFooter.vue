<template>
  <footer class="bg-white mt-5 dark:bg-gray-800 ">
    <div class="w-full mx-auto max-w-screen-2xl border-t border-b border-gray-200 py-6 md:flex md:items-center md:justify-between">
            <span class="text-sm text-gray-500 sm:text-center dark:text-gray-400 dark:text-white">© 2026 <a href="#"
                                                                                            class="hover:underline">ByFly</a>. All Rights Reserved.
            </span>
            <ul class="flex flex-wrap items-center mt-3 text-xs font-medium text-gray-500 dark:text-gray-400 sm:mt-0 space-x-4">
        <li class="dark:text-white text-xs flex items-center h-5">
          备案号：<a href="https://beian.miit.gov.cn" class="mr-4 hover:underline md:mr-6 text-xs flex items-center h-5">蜀ICP备2026002273号-1</a>
        </li>
        <li class="dark:text-white text-xs flex items-center h-5">
          <a href="https://beian.mps.gov.cn/#/query/webSearch?code=51012402001598" rel="noreferrer" target="_blank" class="flex items-center h-5">
            <img :src="Filingicon" alt="公安备案" width="13" height="13" class="mr-1">
            川公网安备51012402001598号
          </a>
        </li>
      </ul>
    </div>
  </footer>
</template>

<script setup>
import Filingicon from '@/assets/filingicon.png';

</script>