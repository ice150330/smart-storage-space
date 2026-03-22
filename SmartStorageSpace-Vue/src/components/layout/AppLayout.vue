<script setup lang="ts">
import { onMounted, computed, ref } from 'vue'
import { useUserStore, useMessageStore } from '@/stores'
import { useSidebar } from '@/composables/useSidebar'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AppBottomNav from './AppBottomNav.vue'

const userStore = useUserStore()
const messageStore = useMessageStore()
const { sidebarCollapsed } = useSidebar()

const isMobile = ref(window.innerWidth < 768)

const mainMarginLeft = computed(() => {
  if (isMobile.value) return '0'
  return sidebarCollapsed.value ? 'var(--sidebar-collapsed-width)' : 'var(--sidebar-width)'
})

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.fetchUserInfo()
    await messageStore.fetchUnreadCount()
  }
  
  window.addEventListener('resize', handleResize)
})

function handleResize() {
  isMobile.value = window.innerWidth < 768
}
</script>

<template>
  <div class="app-layout">
    <AppHeader :is-mobile="isMobile" @toggle-sidebar="useSidebar().toggleSidebar()" />
    
    <div class="app-body">
      <AppSidebar v-if="!isMobile" />
      
      <main 
        class="app-main"
        :style="{ marginLeft: mainMarginLeft }"
      >
        <div class="main-content animate-fade-in-up">
          <router-view v-slot="{ Component }">
            <transition name="page" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </main>
    </div>
    
    <AppBottomNav v-if="isMobile" />
  </div>
</template>

<style scoped lang="scss">
.app-layout {
  min-height: 100vh;
  background-color: var(--color-background);
  transition: background-color 0.3s ease;
}

.app-body {
  display: flex;
  min-height: 100vh;
}

.app-main {
  flex: 1;
  margin-top: var(--header-height);
  padding: var(--spacing-lg);
  transition: margin-left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: calc(100vh - var(--header-height));
  
  @media (max-width: 768px) {
    margin-left: 0 !important;
    padding: var(--spacing-md);
    padding-bottom: 80px;
  }
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
}

.page-enter-active {
  transition: all 0.3s ease-out;
}

.page-leave-active {
  transition: all 0.2s cubic-bezier(1, 0.5, 0.8, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
