<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isAdmin = computed(() => userStore.isAdmin)

const navItems = computed(() => {
  if (isAdmin.value) {
    return [
      { path: '/admin/orders', title: '订单', icon: 'shopping-bag', active: route.path.startsWith('/admin/orders') },
      { path: '/admin/users', title: '用户', icon: 'user', active: route.path.startsWith('/admin/users') },
      { path: '/admin/grids', title: '格子', icon: 'shopping-cart', active: route.path.startsWith('/admin/grids') },
      { path: '/admin/system', title: '我的', icon: 'home-filled', active: route.path === '/admin/system' },
    ]
  }
  return [
    { path: '/grid/select', title: '格子', icon: ShoppingCart, active: route.path.startsWith('/grid') },
    { path: '/payment/history', title: '订单', icon: ShoppingBag, active: route.path.startsWith('/payment') || route.path.startsWith('/service') },
    { path: '/profile', title: '我的', icon: User, active: route.path === '/profile' },
  ]
})

function navigateTo(path: string) {
  router.push(path)
}
</script>

<template>
  <nav class="app-bottom-nav">
    <div class="nav-items">
      <button 
        v-for="(item, index) in navItems" 
        :key="item.path"
        class="nav-item"
        :class="{ 'is-active': item.active }"
        :style="{ '--item-index': index }"
        @click="navigateTo(item.path)"
      >
        <div class="nav-icon-wrapper">
          <SvgIcon :name="item.icon" :size="22" class="nav-icon" />
          <span v-if="item.active" class="active-dot"></span>
        </div>
        <span class="nav-title">{{ item.title }}</span>
      </button>
    </div>
  </nav>
</template>

<style scoped lang="scss">
.app-bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: var(--color-card);
  border-top: 1px solid var(--color-border);
  z-index: var(--z-fixed);
  padding: 0 var(--spacing-sm);
  padding-bottom: env(safe-area-inset-bottom, 0);

  .dark & {
    background: var(--color-card);
    border-top-color: var(--color-border);
  }
}

.nav-items {
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 100%;
  max-width: 500px;
  margin: 0 auto;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: var(--spacing-xs) var(--spacing-md);
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: var(--border-radius-lg);
  animation: slideInUp 0.3s ease-out both;
  animation-delay: calc(var(--item-index) * 80ms);

  &:active {
    transform: scale(0.92);
  }

  &:hover:not(.is-active) {
    background: rgba(59, 130, 246, 0.08);
    
    .nav-icon {
      transform: scale(1.1);
    }
  }
}

.nav-icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-icon {
  color: var(--color-muted);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.nav-title {
  font-size: 11px;
  font-weight: 500;
  color: var(--color-muted);
  transition: all 0.2s ease;
}

.active-dot {
  position: absolute;
  top: -4px;
  left: 50%;
  transform: translateX(-50%);
  width: 4px;
  height: 4px;
  background: var(--color-primary);
  border-radius: 50%;
  animation: pulse 2s ease-in-out infinite;
}

.nav-item.is-active {
  .nav-icon {
    color: var(--color-primary);
    transform: scale(1.1);
  }

  .nav-title {
    color: var(--color-primary);
    font-weight: 600;
  }
}

.nav-item:not(.is-active):hover {
  .nav-icon {
    color: var(--color-primary);
    transform: scale(1.1);
  }

  .nav-title {
    color: var(--color-primary);
  }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
