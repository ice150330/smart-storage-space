<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores'
import { useTheme } from '@/composables/useTheme'
import SvgIcon from '@/components/icons/SvgIcon.vue'

interface Props {
  isMobile?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  isMobile: false
})

const emit = defineEmits<{
  'toggle-sidebar': []
}>()

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { theme, toggleTheme } = useTheme()

const isScrolled = ref(false)

const isAdmin = computed(() => userStore.isAdmin)

function handleProfileClick() {
  if (route.path.startsWith('/admin')) {
    router.push('/admin/profile')
  } else {
    router.push('/profile')
  }
}

function handleScroll() {
  isScrolled.value = window.scrollY > 10
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<template>
  <header 
    class="app-header"
    :class="{ 'is-scrolled': isScrolled }"
  >
    <div class="header-left">
      <button 
        v-if="props.isMobile" 
        class="menu-btn"
        @click="emit('toggle-sidebar')"
      >
        <SvgIcon name="menu" :size="22" />
      </button>
      
      <div class="logo" @click="router.push('/grid/select')">
        <svg class="logo-icon" viewBox="0 0 32 32" fill="none">
          <rect x="4" y="8" width="24" height="18" rx="2" stroke="currentColor" stroke-width="2"/>
          <path d="M10 8V6C10 4.89543 10.8954 4 12 4H20C21.1046 4 22 4.89543 22 6V8" stroke="currentColor" stroke-width="2"/>
          <circle cx="16" cy="17" r="3" stroke="currentColor" stroke-width="2"/>
        </svg>
        <span class="logo-text hide-mobile">云巢驿站</span>
      </div>
    </div>

    <div class="header-right">
      <div class="header-capsule-group">
        <button
          :class="['header-capsule-btn', { 'is-active': theme === 'light' }]"
          @click="theme === 'light' ? null : toggleTheme()"
        >
          <svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="5"/>
            <line x1="12" y1="1" x2="12" y2="3"/>
            <line x1="12" y1="21" x2="12" y2="23"/>
            <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/>
            <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
            <line x1="1" y1="12" x2="3" y2="12"/>
            <line x1="21" y1="12" x2="23" y2="12"/>
            <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/>
            <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
          </svg>
        </button>
        <button
          :class="['header-capsule-btn', { 'is-active': theme === 'dark' }]"
          @click="theme === 'dark' ? null : toggleTheme()"
        >
          <svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
          </svg>
        </button>
      </div>

      <div class="user-capsule" @click="handleProfileClick">
        <div class="avatar-wrapper">
          <img v-if="userStore.userInfo?.avatarUrl" :src="userStore.userInfo.avatarUrl" class="avatar-img" />
          <SvgIcon v-else name="user" :size="16" class="avatar-fallback" />
        </div>
        <span class="user-name hide-mobile">{{ userStore.userInfo?.realName || userStore.userInfo?.username || '用户' }}</span>
        <span v-if="isAdmin" class="user-role">
          <SvgIcon name="star" :size="12" />
          管理员
        </span>
      </div>
    </div>
  </header>
</template>

<style scoped lang="scss">
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: var(--header-height);
  padding: 0 var(--spacing-lg);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid transparent;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: var(--z-fixed);
  transition: all 0.3s ease;

  .dark & {
    background: rgba(30, 41, 59, 0.9);
    border-bottom-color: rgba(148, 163, 184, 0.1);
  }

  &.is-scrolled {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    
    .dark & {
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
    }
  }
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.menu-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border: none;
  background: transparent;
  border-radius: var(--border-radius-md);
  color: var(--color-text);
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: var(--color-primary-light);
    color: var(--color-primary);
  }
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;

  .logo-icon {
    width: 32px;
    height: 32px;
    color: var(--color-primary);
  }

  .logo-text {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    font-weight: 600;
    color: var(--color-text);
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.header-capsule-group {
  display: flex;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  padding: 2px;
}

.header-capsule-group {
  display: flex;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 20px;
  padding: 3px;
}

.header-capsule-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  border-radius: 50%;
  color: var(--color-muted);
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    color: var(--color-primary);
  }

  &.is-active {
    background: var(--color-primary);
    color: white;
  }

  .theme-icon {
    width: 16px;
    height: 16px;
  }
}

  .user-capsule {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: 4px 12px 4px 4px;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: var(--color-primary);
    
    .user-name, .user-role {
      color: var(--color-primary);
    }
  }

  .avatar-wrapper {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    overflow: hidden;
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--color-primary);
    color: white;
  }

  .avatar-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .avatar-fallback {
    color: white;
  }

  .user-name {
    font-size: var(--font-size-sm);
    font-weight: 500;
    color: var(--color-text);
    max-width: 80px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .user-role {
    display: flex;
    align-items: center;
    gap: 2px;
    font-size: 11px;
    color: var(--color-primary);
    padding: 2px 6px;
    background: rgba(37, 99, 235, 0.1);
    border-radius: 10px;
  }
}

@media (max-width: 768px) {
  .app-header {
    padding: 0 var(--spacing-md);
  }

  .hide-mobile {
    display: none !important;
  }

  .user-capsule {
    padding: 4px;
    border-radius: 20px;
  }
}
</style>
