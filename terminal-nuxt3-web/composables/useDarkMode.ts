export const useDarkMode = () => {
  const isDark = useState('terminal-dark-mode', () => false)

  const applyTheme = (dark: boolean) => {
    if (!import.meta.client) return
    document.documentElement.classList.toggle('dark', dark)
    localStorage.setItem('terminal-theme', dark ? 'dark' : 'light')
  }

  const toggle = () => {
    isDark.value = !isDark.value
    applyTheme(isDark.value)
  }

  if (import.meta.client) {
    onMounted(() => {
      isDark.value = document.documentElement.classList.contains('dark')
    })
  }

  return {
    isDark,
    toggle
  }
}
