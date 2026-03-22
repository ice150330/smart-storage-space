import { ref, watch, onMounted } from 'vue'

const sidebarCollapsed = ref(false)

export function useSidebar() {
  const initSidebar = () => {
    const savedState = localStorage.getItem('sidebar-collapsed')
    if (savedState !== null) {
      sidebarCollapsed.value = savedState === 'true'
    }
  }

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  const setSidebarCollapsed = (collapsed: boolean) => {
    sidebarCollapsed.value = collapsed
  }

  onMounted(() => {
    initSidebar()
  })

  watch(sidebarCollapsed, (newValue) => {
    localStorage.setItem('sidebar-collapsed', String(newValue))
  })

  return {
    sidebarCollapsed,
    toggleSidebar,
    setSidebarCollapsed,
    initSidebar
  }
}
