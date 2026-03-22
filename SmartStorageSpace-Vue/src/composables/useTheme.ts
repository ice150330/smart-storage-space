import { ref, watch, onMounted } from 'vue'

export type Theme = 'light' | 'dark' | 'auto'

const theme = ref<Theme>('light')
const isDark = ref(false)

export function useTheme() {
  const initTheme = () => {
    const savedTheme = localStorage.getItem('theme') as Theme | null
    if (savedTheme) {
      theme.value = savedTheme
    }
    applyTheme()
  }

  const applyTheme = () => {
    let dark = theme.value === 'dark'
    
    if (theme.value === 'auto') {
      dark = window.matchMedia('(prefers-color-scheme: dark)').matches
    }
    
    isDark.value = dark
    
    if (dark) {
      document.documentElement.classList.add('dark')
    } else {
      document.documentElement.classList.remove('dark')
    }
  }

  const setTheme = (newTheme: Theme) => {
    theme.value = newTheme
    localStorage.setItem('theme', newTheme)
    applyTheme()
  }

  const toggleTheme = () => {
    const newTheme = theme.value === 'light' ? 'dark' : 'light'
    setTheme(newTheme)
  }

  onMounted(() => {
    initTheme()
  })

  watch(theme, () => {
    applyTheme()
  })

  return {
    theme,
    isDark,
    setTheme,
    toggleTheme,
    initTheme
  }
}
