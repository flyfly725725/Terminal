export const useMenuStore = defineStore('menu', () => {
  const menuWidth = ref('250px')

  const handleMenuWidth = () => {
    menuWidth.value = menuWidth.value === '250px' ? '64px' : '250px'
  }

  return { menuWidth, handleMenuWidth }
}, {
  persist: true
})
