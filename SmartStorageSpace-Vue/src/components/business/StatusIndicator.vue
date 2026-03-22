<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  status: 'success' | 'warning' | 'danger' | 'info' | 'pending'
  text?: string
  size?: 'small' | 'medium' | 'large'
  pulse?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  size: 'medium',
  pulse: true
})

const statusText = computed(() => {
  if (props.text) return props.text
  switch (props.status) {
    case 'success': return '成功'
    case 'warning': return '警告'
    case 'danger': return '错误'
    case 'info': return '信息'
    case 'pending': return '待处理'
    default: return ''
  }
})
</script>

<template>
  <span :class="['status-indicator', `status-${status}`, `size-${size}`]">
    <span class="dot-wrapper">
      <span class="dot" :class="{ 'animate-pulse': pulse }"></span>
    </span>
    <span class="text">{{ statusText }}</span>
  </span>
</template>

<style scoped lang="scss">
.status-indicator {
  display: inline-flex;
  align-items: center;
  gap: 6px;

  .dot-wrapper {
    position: relative;
  }

  .dot {
    border-radius: 50%;
    flex-shrink: 0;
    transition: all 0.2s ease;
  }

  .text {
    font-weight: 500;
  }

  &.size-small {
    .dot {
      width: 6px;
      height: 6px;
    }
    .text {
      font-size: var(--font-size-xs);
    }
  }

  &.size-medium {
    .dot {
      width: 8px;
      height: 8px;
    }
    .text {
      font-size: var(--font-size-sm);
    }
  }

  &.size-large {
    .dot {
      width: 10px;
      height: 10px;
    }
    .text {
      font-size: var(--font-size-base);
    }
  }

  &.status-success {
    .dot {
      background-color: var(--color-success);
      box-shadow: 0 0 8px rgba(16, 185, 129, 0.5);
    }
    .text {
      color: var(--color-success);
    }
  }

  &.status-warning {
    .dot {
      background-color: var(--color-warning);
      box-shadow: 0 0 8px rgba(245, 158, 11, 0.5);
    }
    .text {
      color: var(--color-warning);
    }
  }

  &.status-danger {
    .dot {
      background-color: var(--color-danger);
      box-shadow: 0 0 8px rgba(239, 68, 68, 0.5);
    }
    .text {
      color: var(--color-danger);
    }
  }

  &.status-info {
    .dot {
      background-color: var(--color-primary);
      box-shadow: 0 0 8px rgba(37, 99, 235, 0.5);
    }
    .text {
      color: var(--color-primary);
    }
  }

  &.status-pending {
    .dot {
      background-color: var(--color-muted);
    }
    .text {
      color: var(--color-muted);
    }
  }
}

.animate-pulse {
  animation: statusPulse 2s ease-in-out infinite;
}

@keyframes statusPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.7;
  }
}
</style>
