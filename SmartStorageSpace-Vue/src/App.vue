<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { onMounted } from 'vue'
import { useTheme } from '@/composables/useTheme'
import { useUserStore } from '@/stores'

const { initTheme } = useTheme()
const userStore = useUserStore()
const route = useRoute()

const isLandingPage = computed(() => {
  return route.path === '/' || route.path === '/login'
})

onMounted(async () => {
  initTheme()
  
  const token = localStorage.getItem('token')
  if (token && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      // 忽略错误，保持未登录状态
    }
  }
})
</script>

<template>
  <router-view v-slot="{ Component }">
    <transition :name="isLandingPage ? 'bg-fade' : 'page'" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<style>
@import '@/assets/styles/main.scss';

.bg-fade-enter-active {
  transition: opacity 0.4s ease;
}

.bg-fade-leave-active {
  transition: opacity 0.3s ease;
}

.bg-fade-enter-from,
.bg-fade-leave-to {
  opacity: 0;
}

.page-enter-active {
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateY(15px) scale(0.98);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px) scale(0.98);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
