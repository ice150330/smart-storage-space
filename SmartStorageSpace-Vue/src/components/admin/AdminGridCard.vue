<script setup lang="ts">
import { computed } from 'vue'
import type { StorageGrid } from '@/types/storage'
import SvgIcon from '@/components/icons/SvgIcon.vue'

interface Props {
  grid: StorageGrid
}

const props = defineProps<Props>()

const emit = defineEmits<{
  edit: [grid: StorageGrid]
  delete: [gridId: number]
  statusChange: [grid: StorageGrid, status: number]
}>()

const statusText = computed(() => {
  switch (props.grid.status) {
    case 0: return '空闲'
    case 1: return '占用'
    case 2: return '维护'
    default: return '未知'
  }
})

const statusClass = computed(() => {
  switch (props.grid.status) {
    case 0: return 'status-available'
    case 1: return 'status-occupied'
    case 2: return 'status-maintenance'
    default: return ''
  }
})

const statusIcon = computed(() => {
  switch (props.grid.status) {
    case 0: return 'check'
    case 1: return 'lock'
    case 2: return 'warning'
    default: return 'box'
  }
})

function handleStatusChange(status: number) {
  emit('statusChange', props.grid, status)
}
</script>

<template>
  <div :class="['admin-grid-card', 'card', statusClass]">
    <div class="card-header">
      <div class="header-left">
        <div class="icon-wrapper" :class="statusClass">
          <SvgIcon :name="statusIcon" :size="18" />
        </div>
        <span class="grid-no">{{ grid.gridNo }}</span>
      </div>
      <div class="header-right">
        <span :class="['status-badge', statusClass]">{{ statusText }}</span>
      </div>
    </div>
    
    <div class="card-body">
      <div class="info-row">
        <span class="label">规格</span>
        <span class="value">{{ grid.size }}</span>
      </div>
      <div class="info-row">
        <span class="label">位置</span>
        <span class="value">{{ grid.location }}</span>
      </div>
      <div class="info-row">
        <span class="label">价格</span>
        <span class="value price">¥{{ grid.rentPrice }}/天</span>
      </div>
      <div class="info-row">
        <span class="label">状态</span>
        <div class="status-capsules">
          <button
            :class="['status-btn', 'available', { 'is-active': grid.status === 0 }]"
            @click="handleStatusChange(0)"
          >
            空闲
          </button>
          <button
            :class="['status-btn', 'occupied', { 'is-active': grid.status === 1 }]"
            @click="handleStatusChange(1)"
          >
            占用
          </button>
          <button
            :class="['status-btn', 'maintenance', { 'is-active': grid.status === 2 }]"
            @click="handleStatusChange(2)"
          >
            维护
          </button>
        </div>
      </div>
    </div>
    
    <div class="card-actions">
      <button class="action-btn edit" @click="emit('edit', grid)">
        <SvgIcon name="edit" />
        编辑
      </button>
      <button class="action-btn delete" @click="emit('delete', grid.id)">
        <SvgIcon name="delete" />
        删除
      </button>
    </div>
  </div>
</template>

<style scoped lang="scss">
.admin-grid-card {
  padding: var(--spacing-md);
  position: relative;
  transition: all 0.25s ease;
  border: 1px solid var(--color-border);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  &:hover {
    border-color: var(--color-primary-light);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }

  &.status-available {
    .icon-wrapper.status-available {
      background: var(--color-primary);
      color: white;
    }
    .status-badge.status-available {
      color: var(--color-success);
    }
  }

  &.status-occupied {
    .icon-wrapper.status-occupied {
      background: var(--color-primary);
      color: white;
    }
    .status-badge.status-occupied {
      color: var(--color-warning);
    }
  }

  &.status-maintenance {
    .icon-wrapper.status-maintenance {
      background: var(--color-primary);
      color: white;
    }
    .status-badge.status-maintenance {
      color: var(--color-danger);
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-sm);
  border-bottom: 1px solid var(--color-border);

  .header-left {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
  }

  .icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border-radius: var(--border-radius-sm);
  }

  .grid-no {
    font-family: var(--font-family-code);
    font-size: var(--font-size-base);
    font-weight: 600;
    color: var(--color-text);
  }

  .status-badge {
    font-size: 14px;
    font-weight: 500;
    padding: 4px 12px;
    border-radius: var(--border-radius-md);
    background: var(--color-primary-light);
    
    &.status-available {
      color: var(--color-success);
      background: rgba(16, 185, 129, 0.15);
    }
    &.status-occupied {
      color: var(--color-warning);
      background: rgba(245, 158, 11, 0.15);
    }
    &.status-maintenance {
      color: var(--color-danger);
      background: rgba(239, 68, 68, 0.15);
    }
  }
}

.card-body {
  display: grid;
  gap: var(--spacing-xs);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .label {
    font-size: var(--font-size-sm);
    color: var(--color-muted);
  }

  .value {
    font-size: var(--font-size-sm);
    color: var(--color-text);
    font-weight: 500;
    font-family: var(--font-family-code);
  }

  .price {
    color: var(--color-primary);
  }

  .status-capsules {
    display: flex;
    background: var(--color-background);
    border: 1px solid var(--color-border);
    border-radius: 16px;
    padding: 2px;
  }

  .status-btn {
    padding: 3px 10px;
    border: none;
    background: transparent;
    border-radius: 14px;
    font-size: 11px;
    cursor: pointer;
    transition: all 0.2s ease;

    &.available {
      color: #6b7280;
      &:hover {
        background: rgba(16, 185, 129, 0.15);
        color: var(--color-success);
      }
      &.is-active {
        background: var(--color-success);
        color: white;
      }
    }

    &.occupied {
      color: #6b7280;
      &:hover {
        background: rgba(245, 158, 11, 0.15);
        color: var(--color-warning);
      }
      &.is-active {
        background: var(--color-warning);
        color: white;
      }
    }

    &.maintenance {
      color: #6b7280;
      &:hover {
        background: rgba(239, 68, 68, 0.15);
        color: var(--color-danger);
      }
      &.is-active {
        background: var(--color-danger);
        color: white;
      }
    }
  }
}

.card-actions {
  display: flex;
  justify-content: space-between;
  margin-top: var(--spacing-sm);
  padding-top: var(--spacing-sm);
  border-top: 1px solid var(--color-border);

  .action-btn {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 4px 10px;
    border: none;
    border-radius: var(--border-radius-md);
    font-size: 12px;
    cursor: pointer;
    transition: all 0.2s ease;

    &.edit {
      background: rgba(37, 99, 235, 0.1);
      color: var(--color-primary);
      
      &:hover {
        background: var(--color-primary);
        color: white;
      }
    }

    &.delete {
      background: rgba(239, 68, 68, 0.1);
      color: var(--color-danger);
      
      &:hover {
        background: var(--color-danger);
        color: white;
      }
    }
  }
}
</style>
