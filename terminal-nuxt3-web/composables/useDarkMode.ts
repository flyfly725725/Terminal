export const useDarkMode = () => {
  const isDark = ref(false)

  const toggle = () => {
    isDark.value = !isDark.value
    if (isDark.value) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  }

  if (import.meta.client) {
    isDark.value = document.documentElement.classList.contains('dark')
  }

  return {
    isDark,
    toggle
  }
}
