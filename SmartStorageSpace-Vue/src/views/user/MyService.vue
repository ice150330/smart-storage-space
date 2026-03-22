<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStorageStore, useOrderStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const storageStore = useStorageStore()
const orderStore = useOrderStore()
const loading = ref(false)

const myGrid = computed(() => storageStore.myGrid)
const activeOrders = computed(() => orderStore.activeOrders)

const remainingDays = computed(() => {
  if (!mainService.value?.endTime) return 0
  const end = new Date(mainService.value.endTime)
  const now = new Date()
  const diff = Math.ceil((end.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
  return Math.max(0, diff)
})

const remainingTime = computed(() => {
  if (!mainService.value?.endTime) return { days: 0, hours: 0, minutes: 0 }
  const end = new Date(mainService.value.endTime)
  const now = new Date()
  const diff = end.getTime() - now.getTime()
  if (diff <= 0) return { days: 0, hours: 0, minutes: 0 }
  
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  return { days, hours, minutes }
})

const progressPercent = computed(() => {
  if (!mainService.value) return 0
  return mainService.value.progressPercent || 0
})

const serviceGrids = computed(() => {
  return activeOrders.value.map(order => {
    const endDate = new Date(order.endTime)
    const now = new Date()
    const remainingDaysCalc = Math.ceil((endDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
    const totalDays = Math.ceil((endDate.getTime() - new Date(order.startTime).getTime()) / (1000 * 60 * 60 * 24))
    const progressPercentCalc = totalDays > 0 ? Math.min(100, Math.max(0, ((totalDays - remainingDaysCalc) / totalDays) * 100)) : 0
    
    return {
      ...order,
      remainingDays: Math.max(0, remainingDaysCalc),
      progressPercent: progressPercentCalc,
      isExpiringSoon: remainingDaysCalc <= 7 && remainingDaysCalc > 0,
      isExpired: remainingDaysCalc <= 0
    }
  })
})

const mainService = computed(() => serviceGrids.value[0] || null)
const otherServices = computed(() => serviceGrids.value.slice(1))

const totalServices = computed(() => serviceGrids.value.length)
const expiringCount = computed(() => serviceGrids.value.filter(s => s.isExpiringSoon).length)
const expiredCount = computed(() => serviceGrids.value.filter(s => s.isExpired).length)

const showExpiringWarning = computed(() => expiringCount.value > 0 && expiringCount.value <= 3)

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

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 19)
}

function goToRenew() {
  router.push('/service/renew-cancel')
}

function goToPayment() {
  router.push('/payment/history')
}
</script>

<template>
  <div class="my-service-page">
    <div class="page-header animate-slide-in-left">
      <h1>我的服务</h1>
      <p>查看您的存储服务详情</p>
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

      <div v-if="showExpiringWarning" class="warning-banner glass-card animate-fade-in-up" style="animation-delay: 50ms;">
        <div class="warning-icon">
          <SvgIcon name="bell" :size="20" />
        </div>
        <div class="warning-content">
          <span class="warning-title">服务即将到期</span>
          <span class="warning-desc">您有 {{ expiringCount }} 个格子即将到期，请及时续订</span>
        </div>
        <el-button type="primary" size="small" class="warning-btn" @click="goToRenew">
          立即续订
          <SvgIcon name="arrow-right" :size="14" />
        </el-button>
      </div>

      <template v-if="mainService">
        <div class="main-service-card glass-card animate-scale-in">
          <div class="card-glow"></div>
          
          <div class="status-header">
            <div class="grid-icon-wrapper">
              <SvgIcon name="grid" :size="48" class="grid-icon" />
            </div>
            <div class="grid-info">
              <h2>{{ mainService.gridId }}号格子</h2>
              <span class="size-badge">{{ mainService.size }}格</span>
            </div>
            <div class="status-badge" :class="{ 'is-expiring': mainService.isExpiringSoon, 'is-expired': mainService.isExpired }">
              <SvgIcon :name="mainService.isExpiringSoon || mainService.isExpired ? 'warning' : 'check'" :size="14" />
              {{ mainService.isExpired ? '已过期' : mainService.isExpiringSoon ? '即将到期' : '使用中' }}
            </div>
          </div>

          <div class="progress-wrapper">
            <div class="progress-header">
              <span>使用进度</span>
              <span class="progress-percent">{{ progressPercent.toFixed(0) }}%</span>
            </div>
            <div class="progress-bar">
              <div 
                class="progress-fill" 
                :class="{ 'is-warning': mainService.isExpiringSoon, 'is-danger': mainService.isExpired }"
                :style="{ width: `${progressPercent}%` }"
              ></div>
            </div>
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
              <span class="label">剩余时长</span>
              <span class="value remaining" :class="{ 'text-danger': mainService.isExpired, 'text-warning': mainService.isExpiringSoon }">
                <template v-if="mainService.isExpired">已过期</template>
                <template v-else>
                  {{ remainingTime.days }}天 {{ remainingTime.hours }}时 {{ remainingTime.minutes }}分
                </template>
              </span>
            </div>
          </div>

          <div class="info-section">
            <div class="info-row">
              <span class="label">开始时间</span>
              <span class="value">{{ formatDateTime(mainService.startTime) }}</span>
            </div>
            <div class="info-row">
              <span class="label">到期时间</span>
              <span class="value">{{ formatDateTime(mainService.endTime) }}</span>
            </div>
            <div class="info-row">
              <span class="label">订单编号</span>
              <span class="value font-code">{{ mainService.orderNo }}</span>
            </div>
          </div>

          <div class="action-buttons">
            <el-button type="primary" class="action-btn" @click="goToRenew">
              <SvgIcon name="clock" />
              续订服务
            </el-button>
            <el-button class="action-btn" @click="goToPayment">
              <SvgIcon name="box" />
              查看账单
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="otherServices.length > 0" class="services-section animate-fade-in-up" style="animation-delay: 100ms;">
        <h3 class="section-title">其他服务</h3>
        <div class="services-list">
          <div
            v-for="(service, index) in otherServices"
            :key="service.id"
            class="service-card card"
            :style="{ '--item-index': index }"
          >
            <div class="card-header">
              <div class="grid-icon" :class="{ 'is-expiring': service.isExpiringSoon, 'is-expired': service.isExpired }">
                <SvgIcon name="grid" :size="24" />
              </div>
              <div class="grid-info">
                <h4>格子 {{ service.gridId }}</h4>
                <span class="size-badge">{{ service.size }}格</span>
              </div>
              <div class="status-badge" :class="{ 'is-expiring': service.isExpiringSoon, 'is-expired': service.isExpired }">
                <SvgIcon :name="service.isExpiringSoon || service.isExpired ? 'warning' : 'check'" :size="12" />
                {{ service.isExpired ? '已过期' : service.isExpiringSoon ? '即将到期' : '使用中' }}
              </div>
            </div>

            <div class="service-info-row">
              <div class="info-item">
                <span class="label">剩余</span>
                <span class="value" :class="{ 
                  'text-danger': service.isExpired,
                  'text-warning': service.isExpiringSoon 
                }">
                  {{ service.isExpired ? '已过期' : service.remainingDays + '天' }}
                </span>
              </div>
              <div class="info-item">
                <span class="label">到期日</span>
                <span class="value">{{ formatDate(service.endTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">金额</span>
                <span class="value amount">¥{{ service.totalAmount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="help-card glass-card animate-fade-in-up" style="animation-delay: 150ms;">
        <div class="help-icon">
          <SvgIcon name="phone" :size="24" />
        </div>
        <div class="help-content">
          <span class="help-title">需要帮助？</span>
          <span class="help-desc">联系我们获取更多帮助</span>
        </div>
        <el-button text class="help-btn">
          <SvgIcon name="arrow-right" :size="14" />
        </el-button>
      </div>

      <div v-if="totalServices === 0" class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="grid" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无租用格子</p>
        <p class="empty-description">您还没有租用格子，请先选择并订购</p>
        <el-button type="primary" class="btn-gradient" @click="router.push('/grid/select')">
          立即订购
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.my-service-page {
  max-width: 800px;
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
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);

  @media (max-width: 600px) {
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

.warning-banner {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);
  background: rgba(245, 158, 11, 0.1);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: var(--border-radius-lg);

  .warning-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    background: var(--color-warning);
    border-radius: var(--border-radius-md);
    color: white;
  }

  .warning-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;

    .warning-title {
      font-weight: 600;
      color: var(--color-text);
    }

    .warning-desc {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }

  .warning-btn {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.main-service-card {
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

  .grid-info {
    flex: 1;

    h2 {
      font-family: var(--font-family-code);
      font-size: var(--font-size-2xl);
      margin-bottom: var(--spacing-xs);
    }

    .size-badge {
      padding: 4px 12px;
      background: rgba(59, 130, 246, 0.15);
      border-radius: var(--border-radius-md);
      color: #2563EB;
      font-weight: 600;

      .dark & {
        background: rgba(59, 130, 246, 0.2);
        color: #60A5FA;
      }
    }
  }

  .status-badge {
    display: flex;
    align-items: center;
    gap: 4px;
    padding: 8px 16px;
    border-radius: var(--border-radius-lg);
    font-size: var(--font-size-sm);
    font-weight: 600;
    background: rgba(16, 185, 129, 0.15);
    color: #059669;

    .dark & {
      background: rgba(16, 185, 129, 0.2);
      color: #34D399;
    }

    &.is-expiring {
      background: rgba(245, 158, 11, 0.15);
      color: #D97706;

      .dark & {
        background: rgba(245, 158, 11, 0.2);
        color: #FBBF24;
      }
    }

    &.is-expired {
      background: rgba(239, 68, 68, 0.15);
      color: #DC2626;

      .dark & {
        background: rgba(239, 68, 68, 0.2);
        color: #F87171;
      }
    }
  }
}

.progress-wrapper {
  margin-bottom: var(--spacing-xl);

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
    height: 10px;
    background: var(--color-primary-light);
    border-radius: 5px;
    overflow: hidden;

    .progress-fill {
      height: 100%;
      background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
      border-radius: 5px;
      transition: width 0.5s ease;

      &.is-warning {
        background: linear-gradient(90deg, var(--color-warning), #FBBF24);
      }

      &.is-danger {
        background: linear-gradient(90deg, var(--color-danger), #F87171);
      }
    }
  }
}

.status-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-xl);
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
    font-size: var(--font-size-base);
    font-weight: 600;
    text-align: center;
    line-height: 1.4;

    &.status-active {
      color: var(--color-success);
    }

    &.remaining {
      color: var(--color-accent);
    }

    &.text-warning {
      color: var(--color-warning);
    }

    &.text-danger {
      color: var(--color-danger);
    }
  }
}

.info-section {
  display: grid;
  gap: var(--spacing-md);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-border);
  margin-bottom: var(--spacing-lg);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-xs) 0;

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

.action-buttons {
  display: flex;
  gap: var(--spacing-md);

  .action-btn {
    flex: 1;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: var(--spacing-sm);
    font-weight: 600;
    border-radius: var(--border-radius-lg);
    transition: all 0.3s ease;
  }
}

.services-section {
  .section-title {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    margin-bottom: var(--spacing-md);
    color: var(--color-text);
  }
}

.services-list {
  display: grid;
  gap: var(--spacing-md);
}

.service-card {
  padding: var(--spacing-md);
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lg);
  }

  .card-header {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    margin-bottom: var(--spacing-sm);

    .grid-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      background: var(--color-primary);
      border-radius: var(--border-radius-md);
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

      h4 {
        font-size: var(--font-size-sm);
        font-weight: 600;
        margin-bottom: 2px;
      }

      .size-badge {
        font-size: var(--font-size-xs);
        padding: 2px 6px;
        background: rgba(59, 130, 246, 0.15);
        border-radius: var(--border-radius-sm);
        color: #2563EB;

        .dark & {
          background: rgba(59, 130, 246, 0.2);
          color: #60A5FA;
        }
      }
    }

    .status-badge {
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      border-radius: var(--border-radius-md);
      font-size: var(--font-size-xs);
      font-weight: 500;
      background: rgba(16, 185, 129, 0.15);
      color: #059669;

      .dark & {
        background: rgba(16, 185, 129, 0.2);
        color: #34D399;
      }

      &.is-expiring {
        background: rgba(245, 158, 11, 0.15);
        color: #D97706;

        .dark & {
          background: rgba(245, 158, 11, 0.2);
          color: #FBBF24;
        }
      }

      &.is-expired {
        background: rgba(239, 68, 68, 0.15);
        color: #DC2626;

        .dark & {
          background: rgba(239, 68, 68, 0.2);
          color: #F87171;
        }
      }
    }
  }

  .service-info-row {
    display: flex;
    justify-content: space-between;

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

        &.amount {
          color: var(--color-accent);
        }

        &.text-warning {
          color: var(--color-warning);
        }

        &.text-danger {
          color: var(--color-danger);
        }
      }
    }
  }
}

.help-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);

  .help-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: rgba(59, 130, 246, 0.1);
    border-radius: var(--border-radius-lg);
    color: var(--color-primary);
  }

  .help-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;

    .help-title {
      font-weight: 600;
      color: var(--color-text);
    }

    .help-desc {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }

  .help-btn {
    width: 40px;
    height: 40px;
    border-radius: 50%;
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
