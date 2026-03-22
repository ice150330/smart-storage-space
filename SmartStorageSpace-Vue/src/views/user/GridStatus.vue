<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useStorageStore, useOrderStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const storageStore = useStorageStore()
const orderStore = useOrderStore()

const loading = ref(false)

const myGrid = computed(() => storageStore.myGrid)
const activeOrder = computed(() => orderStore.activeOrders[0] || null)

const remainingDays = computed(() => {
  if (!activeOrder.value?.endTime) return 0
  const end = new Date(activeOrder.value.endTime)
  const now = new Date()
  const diff = Math.ceil((end.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
  return Math.max(0, diff)
})

const progressPercent = computed(() => {
  if (!activeOrder.value?.startTime || !activeOrder.value?.endTime) return 0
  const start = new Date(activeOrder.value.startTime).getTime()
  const end = new Date(activeOrder.value.endTime).getTime()
  const now = new Date().getTime()
  const percent = ((now - start) / (end - start)) * 100
  return Math.min(100, Math.max(0, percent))
})

onMounted(async () => {
  loading.value = true
  await Promise.all([
    storageStore.fetchMyGrid(),
    orderStore.fetchOrderList()
  ])
  loading.value = false
})
</script>

<template>
  <div class="grid-status-page">
    <div class="page-header animate-slide-in-left">
      <h1>格子状态</h1>
      <p>查看您的存储格子当前状态</p>
    </div>

    <div v-loading="loading" class="page-content">
      <template v-if="myGrid && activeOrder">
        <div class="status-card glass-card animate-scale-in">
          <div class="card-glow"></div>
          
          <div class="status-header">
            <div class="grid-icon-wrapper">
              <SvgIcon name="grid" :size="48" class="grid-icon" />
            </div>
            <div class="grid-info">
              <h2>{{ myGrid.gridNo }}</h2>
              <span class="size-badge">{{ myGrid.size }}格</span>
            </div>
          </div>

          <div class="progress-wrapper">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: `${progressPercent}%` }"></div>
            </div>
            <span class="progress-text">{{ progressPercent.toFixed(0) }}% 已使用</span>
          </div>

          <div class="status-grid">
            <div class="status-item">
              <div class="status-icon">
                <SvgIcon name="lock" :size="24" />
              </div>
              <span class="label">状态</span>
              <span class="value status-active">使用中</span>
            </div>
            <div class="status-item">
              <div class="status-icon">
                <SvgIcon name="clock" :size="24" />
              </div>
              <span class="label">剩余天数</span>
              <span class="value remaining">{{ remainingDays }}天</span>
            </div>
          </div>
        </div>

        <div class="card info-card animate-slide-in-left" style="animation-delay: 100ms;">
          <h3>使用信息</h3>
          <div class="info-list">
            <div class="info-row">
              <span class="label">位置</span>
              <span class="value">{{ myGrid.location }}</span>
            </div>
            <div class="info-row">
              <span class="label">开始时间</span>
              <span class="value">{{ activeOrder.startTime }}</span>
            </div>
            <div class="info-row">
              <span class="label">到期时间</span>
              <span class="value">{{ activeOrder.endTime }}</span>
            </div>
            <div class="info-row">
              <span class="label">订单编号</span>
              <span class="value font-code">{{ activeOrder.orderNo }}</span>
            </div>
          </div>
        </div>
      </template>

      <div v-else class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="grid" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无租用格子</p>
        <p class="empty-description">您还没有租用格子，请先选择并订购</p>
        <el-button type="primary" class="btn-gradient" @click="$router.push('/grid/select')">
          立即订购
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.grid-status-page {
  max-width: 600px;
}

.page-header {
  margin-bottom: var(--spacing-xl);

  h1 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-2xl);
    margin-bottom: var(--spacing-xs);
  }

  p {
    color: var(--color-muted);
  }
}

.page-content {
  display: grid;
  gap: var(--spacing-lg);
}

.status-card {
  padding: var(--spacing-xl);
  position: relative;
  overflow: hidden;

  .card-glow {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
  }
}

.status-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-xl);

  .grid-icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%);
    border-radius: var(--border-radius-lg);
    color: white;
  }

  h2 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-2xl);
    margin-bottom: var(--spacing-xs);
  }

  .size-badge {
    padding: 4px 12px;
    background: var(--color-primary-light);
    border-radius: var(--border-radius-md);
    color: var(--color-primary);
    font-weight: 600;
  }
}

.progress-wrapper {
  margin-bottom: var(--spacing-xl);
}

.progress-bar {
  height: 8px;
  background: var(--color-primary-light);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: var(--spacing-xs);

  .progress-fill {
    height: 100%;
    background: linear-gradient(90deg, var(--color-primary) 0%, var(--color-accent) 100%);
    border-radius: 4px;
    transition: width 0.5s ease;
  }
}

.progress-text {
  font-size: var(--font-size-xs);
  color: var(--color-muted);
}

.status-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
}

.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-lg);
  background: var(--color-background);
  border-radius: var(--border-radius-lg);
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-2px);
  }

  .status-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: var(--color-primary);
    border-radius: var(--border-radius-md);
    color: white;
  }

  .label {
    font-size: var(--font-size-sm);
    color: var(--color-muted);
  }

  .value {
    font-family: var(--font-family-code);
    font-size: var(--font-size-xl);
    font-weight: 600;

    &.status-active {
      color: var(--color-success);
    }

    &.remaining {
      color: var(--color-accent);
    }
  }
}

.info-card {
  padding: var(--spacing-lg);

  h3 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    margin-bottom: var(--spacing-md);
  }
}

.info-list {
  display: grid;
  gap: var(--spacing-md);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--color-border);

  &:last-child {
    border-bottom: none;
  }

  .label {
    color: var(--color-muted);
  }

  .value {
    font-weight: 500;
    
    &.font-code {
      font-family: var(--font-family-code);
    }
  }
}

  .empty-state {
  text-align: center;
  padding: var(--spacing-3xl) var(--spacing-lg);

  .empty-icon-wrapper {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 120px;
    height: 120px;
    background: var(--color-primary);
    border-radius: 50%;
    margin-bottom: var(--spacing-lg);
  }

  .empty-icon {
    color: white;
  }

  .empty-title {
    font-size: var(--font-size-lg);
    font-weight: 600;
    margin-bottom: var(--spacing-xs);
  }

  .empty-description {
    color: var(--color-muted);
    margin-bottom: var(--spacing-lg);
  }
}
</style>
