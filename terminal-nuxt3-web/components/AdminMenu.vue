<template>
  <div class="fixed h-screen overflow-y-auto bg-slate-800 text-white transition-all duration-300" :style="{ width: menuStore.menuWidth }">
    <div class="flex h-16 items-center justify-center overflow-hidden border-b border-slate-700">
      <img
        v-if="menuStore.menuWidth === '250px'"
        src="~/assets/weblog-logo.png"
        alt="Terminal Blog"
        class="h-full w-full object-cover"
      >
      <img
        v-else
        src="~/assets/weblog-logo-mini.png"
        alt="Terminal Blog"
        class="h-full w-full object-cover"
      >
    </div>

    <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      :collapse-transition="false"
      :text-color="'#fff'"
      :active-text-color="'#409eff'"
      class="admin-menu border-r-0"
      @select="handleSelect"
    >
      <el-menu-item
        v-for="item in menus"
        :key="item.path"
        :index="item.path"
      >
        <el-icon>
          <component :is="item.icon" />
        </el-icon>
        <template #title>
          <span>{{ item.name }}</span>
        </template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import {
  Collection,
  Document,
  FolderOpened,
  Link,
  Monitor,
  PriceTag,
  Setting
} from '@element-plus/icons-vue'
import { useMenuStore } from '~/stores/menu'

const route = useRoute()
const router = useRouter()
const menuStore = useMenuStore()

const isCollapse = computed(() => menuStore.menuWidth !== '250px')
const activeMenu = ref(route.path)

watch(
  () => route.path,
  (path) => {
    activeMenu.value = path
  }
)

const menus = [
  { name: '仪表盘', icon: Monitor, path: '/admin' },
  { name: '文章管理', icon: Document, path: '/admin/article/list' },
  { name: '分类管理', icon: FolderOpened, path: '/admin/category/list' },
  { name: '标签管理', icon: PriceTag, path: '/admin/tag/list' },
  { name: '知识库管理', icon: Collection, path: '/admin/wiki/list' },
  { name: '友链管理', icon: Link, path: '/admin/friend-link/list' },
  { name: '博客设置', icon: Setting, path: '/admin/blog-setting' }
]

const handleSelect = (path: string) => {
  if (route.path !== path) {
    activeMenu.value = path
    router.push(path)
  }
}
</script>

<style scoped>
:deep(.admin-menu) {
  background-color: rgb(30 41 59 / 1);
  border-right: 0;
}

:deep(.admin-menu .el-menu-item),
:deep(.admin-menu .el-sub-menu__title) {
  color: #fff;
}

:deep(.admin-menu .el-menu-item:hover),
:deep(.admin-menu .el-sub-menu__title:hover) {
  background-color: rgb(255 255 255 / 0.06);
}

:deep(.admin-menu .el-menu-item.is-active) {
  position: relative;
  background-color: rgb(64 158 255 / 0.08);
  color: #fff;
}

:deep(.admin-menu .el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 2px;
  height: 100%;
  background-color: var(--el-color-primary);
}
</style>
