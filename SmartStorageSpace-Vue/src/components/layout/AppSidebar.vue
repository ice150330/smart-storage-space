<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useSidebar } from '@/composables/useSidebar'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const route = useRoute()
const { sidebarCollapsed, toggleSidebar } = useSidebar()

const isAdminRoute = computed(() => route.path.startsWith('/admin'))

const userMenuItems = [
  { path: '/grid/select', title: '选择格子', icon: 'shopping-cart' },
  { path: '/grid/status', title: '我的服务', icon: 'grid' },
  { path: '/service/renew-cancel', title: '续订/退订', icon: 'timer' },
  { path: '/payment/history', title: '支付记录', icon: 'wallet' },
  { path: '/message', title: '消息中心', icon: 'message' },
]

const adminMenuItems = [
  { path: '/admin/system', title: '系统信息', icon: 'data-analysis' },
  { path: '/admin/users', title: '用户管理', icon: 'star' },
  { path: '/admin/orders', title: '订单管理', icon: 'shopping-bag' },
  { path: '/admin/grids', title: '格子管理', icon: 'grid' },
  { path: '/admin/messages', title: '消息推送', icon: 'bell' },
]

const menuItems = computed(() => {
  if (isAdminRoute.value) {
    return adminMenuItems
  }
  return userMenuItems
})
</script>

<template>
  <aside class="app-sidebar" :class="{ 'is-collapsed': sidebarCollapsed }">
    <div class="sidebar-toggle" @click="toggleSidebar">
      <SvgIcon :name="sidebarCollapsed ? 'd-arrow-right' : 'd-arrow-left'" :size="16" class="toggle-icon" />
    </div>

    <el-menu
      :default-active="route.path"
      :router="true"
      class="sidebar-menu"
      :collapse="sidebarCollapsed"
      :collapse-transition="false"
    >
      <template v-for="(item, index) in menuItems" :key="item.path">
        <el-menu-item 
          :index="item.path" 
          class="menu-item"
          :style="{ '--item-index': index }"
        >
          <SvgIcon :name="item.icon" :size="sidebarCollapsed ? 34 : 18" class="menu-icon" />
          <template #title>
            <span class="menu-title">{{ item.title }}</span>
          </template>
        </el-menu-item>
      </template>
    </el-menu>
  </aside>
</template>

<style scoped lang="scss">
.app-sidebar {
  width: var(--sidebar-width);
  height: calc(100vh - var(--header-height));
  position: fixed;
  top: var(--header-height);
  left: 0;
  background: var(--color-card);
  border-right: 1px solid var(--color-border);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: var(--z-sticky);

  .dark & {
    background: var(--color-card);
    border-right-color: var(--color-border);
  }

  &.is-collapsed {
    width: var(--sidebar-collapsed-width);
  }
}

.sidebar-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  margin: var(--spacing-sm);
  border-radius: var(--border-radius-md);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  color: var(--color-muted);
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: var(--color-primary);
    border-color: var(--color-primary);
    color: white;
  }

  .toggle-icon {
    transition: transform 0.3s ease;
  }
}

.sidebar-menu {
  border-right: none;
  background: transparent;
  padding: var(--spacing-xs);

  &:not(.el-menu--collapse) {
    width: 100%;
  }
  
  &.el-menu--collapse {
    padding: var(--spacing-xs) 0;
  }
}

:deep(.el-menu) {
  border-right: none !important;
}

:deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  margin: 4px 8px;
  border-radius: 22px;
  color: var(--color-muted);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  background: transparent;

  &:hover {
    background: rgba(59, 130, 246, 0.08) !important;
    color: var(--color-text) !important;
    transform: translateX(4px);
    
    .dark & {
      background: rgba(59, 130, 246, 0.15) !important;
    }
    
    .menu-icon {
      color: var(--color-primary) !important;
      transform: scale(1.15);
    }
  }

  &.is-active {
    background: rgba(59, 130, 246, 0.12) !important;
    color: var(--color-primary) !important;
    transform: translateX(4px);
    
    .dark & {
      background: rgba(96, 165, 250, 0.2) !important;
      color: #60A5FA !important;
    }

    .menu-icon {
      color: var(--color-primary);
    }
  }

  .menu-icon {
    font-size: 18px;
    color: var(--color-muted);
    transition: all 0.25s ease;
  }
}

:deep(.el-menu--collapse) {
  .el-menu-item {
    display: flex !important;
    justify-content: center !important;
    align-items: center !important;
    width: 56px !important;
    height: 56px !important;
    margin: 4px auto !important;
    padding: 0 !important;
    border-radius: 12px !important;
    
    .menu-icon {
      margin: 0 !important;
    }
    
    .menu-title {
      display: none;
    }
  }
}

.menu-item {
  animation: slideInLeft 0.3s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);
}

.menu-title {
  font-size: var(--font-size-sm);
  font-weight: 500;
  transition: opacity 0.2s ease;
}

.is-collapsed {
  .menu-title {
    opacity: 0;
    width: 0;
    overflow: hidden;
  }

  .sidebar-toggle {
    margin: var(--spacing-sm) auto;
    width: calc(100% - var(--spacing-md));
  }
}
</style>
