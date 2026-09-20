import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useMenuStore = defineStore('menu', () => {
  const EXPANDED_MENU_WIDTH = '250px'
  const COLLAPSED_MENU_WIDTH = '64px'

  // 左边栏菜单默认宽度
  const menuWidth = ref(EXPANDED_MENU_WIDTH)
  const isCollapsed = computed(() => menuWidth.value === COLLAPSED_MENU_WIDTH)

  /**
   * 切换后台侧边栏的展开状态，保持持久化宽度字段与现有布局兼容。
   */
  function toggleMenu() {
      menuWidth.value = isCollapsed.value ? EXPANDED_MENU_WIDTH : COLLAPSED_MENU_WIDTH
  }

  return { menuWidth, isCollapsed, toggleMenu }
},
{
  // 开启持久化
  persist: true,
}
)
