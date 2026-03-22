<script setup lang="ts">
import { computed } from 'vue'
import type { StorageGrid } from '@/types/storage'
import SvgIcon from '@/components/icons/SvgIcon.vue'

interface Props {
  grid: StorageGrid
  selectable?: boolean
  selected?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  selectable: false,
  selected: false
})

const emit = defineEmits<{
  select: [grid: StorageGrid]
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

function handleSelect() {
  if (props.grid.status === 0 && props.selectable) {
    emit('select', props.grid)
  }
}
</script>

<template>
  <div 
    :class="[
      'storage-grid-card', 
      'card', 
      statusClass,
      { 'is-selectable': selectable && grid.status === 0, 'is-selected': selected }
    ]"
    @click="handleSelect"
  >
    <div class="card-header">
      <div class="icon-wrapper">
        <SvgIcon name="box" :size="24" />
      </div>
      <div class="header-info">
        <span class="grid-no">{{ grid.gridNo }}</span>
        <span :class="['status-badge', statusClass]">
          <SvgIcon :name="statusIcon" :size="12" />
          {{ statusText }}
        </span>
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
        <span class="value price">¥{{ grid.rentPrice }}<small>/天</small></span>
      </div>
    </div>
    
    <div v-if="selected" class="selected-indicator">
      <SvgIcon name="check" :size="14" />
    </div>
  </div>
</template>

<style scoped lang="scss">
.storage-grid-card {
  padding: var(--spacing-md);
  position: relative;
  cursor: default;
  transition: all 0.25s ease;
  border: 2px solid transparent;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  &:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }

  &.is-selectable {
    cursor: pointer;

    &:hover {
      border-color: var(--color-primary-light);
      transform: translateY(-4px);
      box-shadow: 0 12px 32px rgba(37, 99, 235, 0.15);
    }

    &:active {
      transform: translateY(-2px);
    }
  }

  &.is-selected {
    border-color: var(--color-primary);
    background: rgba(37, 99, 235, 0.03);
    box-shadow: 0 8px 24px rgba(37, 99, 235, 0.2);
    
    .icon-wrapper {
      background: var(--color-primary);
      color: white;
    }
  }

  &.status-available {
    .status-badge.status-available {
      color: var(--color-success);
    }
  }

  &.status-occupied {
    opacity: 0.7;
    .status-badge.status-occupied {
      color: var(--color-warning);
    }
  }

  &.status-maintenance {
    opacity: 0.5;
    .status-badge.status-maintenance {
      color: var(--color-danger);
    }
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-md);

  .icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    background: var(--color-primary);
    border-radius: var(--border-radius-md);
    color: white;
    transition: all 0.2s ease;
  }

  .header-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .grid-no {
    font-family: var(--font-family-code);
    font-size: var(--font-size-base);
    font-weight: 600;
    color: var(--color-text);
  }

  .status-badge {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 11px;
    font-weight: 500;
  }
}

.card-body {
  display: grid;
  gap: var(--spacing-sm);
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
    font-weight: 600;
    font-size: var(--font-size-base);
    
    small {
      font-size: var(--font-size-xs);
      font-weight: 400;
      color: var(--color-muted);
    }
  }
}

.selected-indicator {
  position: absolute;
  top: var(--spacing-sm);
  right: var(--spacing-sm);
  width: 24px;
  height: 24px;
  background: white;
  border: 2px solid var(--color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-primary);
}
</style>
