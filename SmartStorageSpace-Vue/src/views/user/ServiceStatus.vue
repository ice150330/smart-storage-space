<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useStorageStore, useOrderStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const storageStore = useStorageStore()
const orderStore = useOrderStore()
const loading = ref(false)

const activeOrders = computed(() => orderStore.activeOrders)

const serviceGrids = computed(() => {
  return activeOrders.value.map(order => {
    const endDate = new Date(order.endTime)
    const now = new Date()
    const remainingDays = Math.ceil((endDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
    const totalDays = Math.ceil((endDate.getTime() - new Date(order.startTime).getTime()) / (1000 * 60 * 60 * 24))
    const progressPercent = Math.min(100, Math.max(0, ((totalDays - remainingDays) / totalDays) * 100))
    
    return {
      ...order,
      remainingDays: Math.max(0, remainingDays),
      progressPercent,
      isExpiringSoon: remainingDays <= 7 && remainingDays > 0,
      isExpired: remainingDays <= 0
    }
  })
})

const totalServices = computed(() => serviceGrids.value.length)
const expiringCount = computed(() => serviceGrids.value.filter(s => s.isExpiringSoon).length)
const expiredCount = computed(() => serviceGrids.value.filter(s => s.isExpired).length)

onMounted(async () => {
  loading.value = true
  await Promise.all([
    storageStore.fetchMyGrid(),
    orderStore.fetchOrderList()
  ])
  loading.value = false
})

function formatDate(dateStr: string) {
  if (!dateStr) return '-'
  return dateStr.split('T')[0]
}
</script>

<template>
  <div class="service-status-page">
    <div class="page-header animate-slide-in-left">
      <h1>服务详情</h1>
      <p>查看您所有正在服务的格子</p>
    </div>

    <div v-loading="loading" class="page-content">
      <div class="stats-row animate-fade-in-up">
        <div class="stat-card glass-card">
          <div class="stat-icon">
            <SvgIcon name="box" :size="24" />
          </div>
          <span class="stat-value">{{ totalServices }}</span>
          <span class="stat-label">服务格子</span>
        </div>
        <div class="stat-card glass-card warning">
          <div class="stat-icon">
            <SvgIcon name="warning" :size="24" />
          </div>
          <span class="stat-value">{{ expiringCount }}</span>
          <span class="stat-label">即将到期</span>
        </div>
        <div class="stat-card glass-card danger">
          <div class="stat-icon">
            <SvgIcon name="calendar" :size="24" />
          </div>
          <span class="stat-value">{{ expiredCount }}</span>
          <span class="stat-label">已过期</span>
        </div>
      </div>

      <template v-if="serviceGrids.length > 0">
        <div class="service-list">
          <div
            v-for="(service, index) in serviceGrids"
            :key="service.id"
            class="service-card card"
            :style="{ '--item-index': index }"
          >
            <div class="card-header">
              <div class="grid-icon" :class="{ 'is-expiring': service.isExpiringSoon, 'is-expired': service.isExpired }">
                <SvgIcon name="box" :size="28" />
              </div>
              <div class="grid-info">
                <h3>格子 {{ service.gridId }}</h3>
                <span class="size-badge">{{ service.size }}格</span>
              </div>
              <div class="status-badge" :class="{ 'is-expiring': service.isExpiringSoon, 'is-expired': service.isExpired }">
                <SvgIcon :name="service.isExpiringSoon || service.isExpired ? 'warning' : 'check'" :size="14" />
                {{ service.isExpired ? '已过期' : service.isExpiringSoon ? '即将到期' : '使用中' }}
              </div>
            </div>

            <div class="progress-section">
              <div class="progress-header">
                <span>使用进度</span>
                <span class="progress-percent">{{ service.progressPercent.toFixed(0) }}%</span>
              </div>
              <div class="progress-bar">
                <div 
                  class="progress-fill" 
                  :class="{ 'is-warning': service.isExpiringSoon, 'is-danger': service.isExpired }"
                  :style="{ width: `${service.progressPercent}%` }"
                ></div>
              </div>
            </div>

            <div class="info-grid">
              <div class="info-item">
                <span class="label">租用时长</span>
                <span class="value">{{ service.duration }}天</span>
              </div>
              <div class="info-item">
                <span class="label">开始日期</span>
                <span class="value">{{ formatDate(service.startTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">到期日期</span>
                <span class="value" :class="{ 'text-danger': service.isExpired }">
                  {{ formatDate(service.endTime) }}
                </span>
              </div>
              <div class="info-item highlight">
                <span class="label">剩余天数</span>
                <span class="value" :class="{ 
                  'text-danger': service.isExpired,
                  'text-warning': service.isExpiringSoon 
                }">
                  {{ service.isExpired ? '已过期' : service.remainingDays + '天' }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </template>

      <div v-else class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="box" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无服务</p>
        <p class="empty-description">您还没有租用任何格子</p>
        <el-button type="primary" @click="$router.push('/grid/select')">
          立即订购
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.service-status-page {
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
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-xl);

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
}

  .stat-card {
  padding: var(--spacing-lg);
  text-align: center;
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
  }

  .stat-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: var(--color-primary);
    border-radius: var(--border-radius-lg);
    color: white;
    margin-bottom: var(--spacing-sm);
  }

  &.warning .stat-icon {
    background: var(--color-warning);
  }

  &.danger .stat-icon {
    background: var(--color-danger);
  }

  .stat-value {
    display: block;
    font-family: var(--font-family-code);
    font-size: var(--font-size-3xl);
    font-weight: 700;
    color: var(--color-text);
  }

  .stat-label {
    font-size: var(--font-size-sm);
    color: var(--color-muted);
  }
}

.service-list {
  display: grid;
  gap: var(--spacing-lg);
}

.service-card {
  padding: var(--spacing-lg);
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 100ms);

  .card-header {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    margin-bottom: var(--spacing-lg);
    padding-bottom: var(--spacing-md);
    border-bottom: 1px solid var(--color-border);

    .grid-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 56px;
      height: 56px;
      background: var(--color-primary);
      border-radius: var(--border-radius-lg);
      color: white;

      &.is-expiring {
        background: var(--color-warning);
      }

      &.is-expired {
        background: var(--color-danger);
      }
    }

    .grid-info {
      flex: 1;

      h3 {
        font-family: var(--font-family-code);
        font-size: var(--font-size-lg);
        margin-bottom: 2px;
      }

      .size-badge {
        font-size: var(--font-size-xs);
        padding: 2px 8px;
        background: var(--color-primary-light);
        border-radius: var(--border-radius-sm);
        color: var(--color-primary);
      }
    }

    .status-badge {
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 6px 12px;
      border-radius: var(--border-radius-md);
      font-size: var(--font-size-sm);
      font-weight: 500;
      background: rgba(16, 185, 129, 0.15);
      color: var(--color-success);

      &.is-expiring {
        background: rgba(245, 158, 11, 0.15);
        color: var(--color-warning);
      }

      &.is-expired {
        background: rgba(239, 68, 68, 0.15);
        color: var(--color-danger);
      }
    }
  }
}

.progress-section {
  margin-bottom: var(--spacing-lg);

  .progress-header {
    display: flex;
    justify-content: space-between;
    font-size: var(--font-size-sm);
    color: var(--color-muted);
    margin-bottom: var(--spacing-xs);

    .progress-percent {
      font-weight: 600;
      color: var(--color-text);
    }
  }

  .progress-bar {
    height: 8px;
    background: var(--color-primary-light);
    border-radius: 4px;
    overflow: hidden;

    .progress-fill {
      height: 100%;
      background: var(--color-primary);
      border-radius: 4px;
      transition: width 0.5s ease;

      &.is-warning {
        background: var(--color-warning);
      }

      &.is-danger {
        background: var(--color-danger);
      }
    }
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-md);

  .info-item {
    display: flex;
    flex-direction: column;
    gap: 2px;

    .label {
      font-size: var(--font-size-xs);
      color: var(--color-muted);
    }

    .value {
      font-family: var(--font-family-code);
      font-size: var(--font-size-sm);
      font-weight: 500;
      color: var(--color-text);

      &.text-warning {
        color: var(--color-warning);
      }

      &.text-danger {
        color: var(--color-danger);
      }
    }

    &.highlight .value {
      font-size: var(--font-size-base);
    }
  }
}

.empty-state {
  text-align: center;
  padding: var(--spacing-3xl);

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
