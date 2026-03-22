<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAdminStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const adminStore = useAdminStore()
const loading = ref(false)

const statusFilter = ref('')
const sizeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待支付', value: '待支付' },
  { label: '使用中', value: '使用中' },
  { label: '已完成', value: '已完成' },
  { label: '已退订', value: '已退订' }
]

const sizeOptions = [
  { label: '全部', value: '' },
  { label: '小格', value: '小' },
  { label: '中格', value: '中' },
  { label: '大格', value: '大' }
]

const filteredOrders = computed(() => {
  let orders = adminStore.allOrders || []
  if (statusFilter.value !== '') {
    orders = orders.filter(o => o.orderStatus === statusFilter.value)
  }
  if (sizeFilter.value !== '') {
    orders = orders.filter(o => o.size === sizeFilter.value)
  }
  total.value = orders.length
  const start = (currentPage.value - 1) * pageSize.value
  return orders.slice(start, start + pageSize.value)
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const stats = computed(() => {
  const list = adminStore.allOrders || []
  return {
    total: list.length,
    pending: list.filter(o => o.orderStatus === '待支付').length,
    active: list.filter(o => o.orderStatus === '使用中').length,
    revenue: list.filter(o => o.paymentStatus === 1).reduce((sum, o) => sum + Number(o.totalAmount), 0)
  }
})

onMounted(async () => {
  loading.value = true
  await adminStore.fetchAllOrders()
  loading.value = false
})

function getStatusClass(status: string) {
  switch (status) {
    case '待支付': return 'pending'
    case '已支付': return 'paid'
    case '使用中': return 'active'
    case '已完成': return 'completed'
    case '已退订': return 'cancelled'
    default: return ''
  }
}

function formatDate(dateStr: string) {
  if (!dateStr) return '-'
  return dateStr.replace('T', ' ').substring(0, 16)
}
</script>

<template>
  <div class="order-manage-page">
    <div class="admin-page-header animate-slide-in-left">
      <div class="header-left">
        <h1>订单管理</h1>
        <p>管理所有用户订单</p>
      </div>
    </div>

    <div class="admin-stats-grid animate-fade-in-up">
      <div class="admin-stat-card">
        <div class="admin-stat-icon primary">
          <SvgIcon name="shopping-bag" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value primary">{{ stats.total }}</span>
          <span class="admin-stat-label">全部订单</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon warning">
          <SvgIcon name="clock" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value warning">{{ stats.pending }}</span>
          <span class="admin-stat-label">待支付</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon success">
          <SvgIcon name="grid" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value success">{{ stats.active }}</span>
          <span class="admin-stat-label">使用中</span>
        </div>
      </div>
      <div class="admin-stat-card">
        <div class="admin-stat-icon purple">
          <SvgIcon name="money" :size="20" />
        </div>
        <div class="admin-stat-content">
          <span class="admin-stat-value purple">¥{{ stats.revenue }}</span>
          <span class="admin-stat-label">总收入</span>
        </div>
      </div>
    </div>

    <div class="admin-toolbar animate-fade-in">
      <div class="admin-capsule-group">
        <button
          v-for="item in statusOptions"
          :key="item.value"
          :class="['admin-capsule-btn', { 'is-active': statusFilter === item.value }]"
          @click="statusFilter = item.value"
        >
          {{ item.label }}
        </button>
      </div>
      <div class="admin-capsule-group">
        <button
          v-for="item in sizeOptions"
          :key="item.value"
          :class="['admin-capsule-btn', { 'is-active': sizeFilter === item.value }]"
          @click="sizeFilter = item.value"
        >
          {{ item.label }}
        </button>
      </div>
    </div>

    <div v-loading="loading" class="order-list-container animate-fade-in-up" style="animation-delay: 100ms;">
      <div
        v-for="(order, index) in filteredOrders"
        :key="order.id"
        class="order-capsule-card"
        :style="{ '--item-index': index }"
      >
        <div class="capsule-left">
          <div class="order-icon" :class="getStatusClass(order.orderStatus)">
            <SvgIcon name="shopping-bag" :size="20" />
          </div>
          <div class="order-info">
            <div class="order-no">
              <span class="no-text">{{ order.orderNo }}</span>
              <span :class="['status-tag', getStatusClass(order.orderStatus)]">
                {{ order.orderStatus }}
              </span>
            </div>
            <div class="order-details">
              <span class="detail-item">
                <SvgIcon name="user" :size="20" />
                用户ID: {{ order.userId }}
              </span>
              <span class="detail-item">
                <SvgIcon name="grid" :size="20" />
                格子{{ order.gridId }} · {{ order.size }}格 · {{ order.duration }}天
              </span>
              <span class="detail-item">
                <SvgIcon name="clock" :size="20" />
                {{ formatDate(order.createTime) }}
              </span>
            </div>
          </div>
        </div>

        <div class="capsule-right">
          <span :class="['amount', { 'is-cancelled': order.orderStatus === '已退订' }]">
            ¥{{ order.totalAmount }}
          </span>
          <span :class="['payment-tag', order.paymentStatus === 1 ? 'paid' : 'pending']">
            {{ order.paymentStatus === 1 ? '已支付' : '待支付' }}
          </span>
        </div>
      </div>

      <div v-if="total > pageSize" class="pagination-wrapper">
        <div class="admin-capsule-group">
          <button
            class="admin-capsule-btn"
            :disabled="currentPage === 1"
            @click="currentPage--"
          >
            上一页
          </button>
          <button
            v-for="page in totalPages"
            :key="page"
            :class="['admin-capsule-btn', { 'is-active': currentPage === page }]"
            @click="currentPage = page"
          >
            {{ page }}
          </button>
          <button
            class="admin-capsule-btn"
            :disabled="currentPage === totalPages"
            @click="currentPage++"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <div v-if="filteredOrders.length === 0 && !loading" class="admin-empty-state animate-scale-in">
      <div class="empty-icon-wrapper">
        <SvgIcon name="shopping-bag" :size="48" />
      </div>
      <p class="empty-title">暂无订单</p>
    </div>
  </div>
</template>

<style scoped lang="scss">
.order-list-container {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.order-capsule-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: 40px;
  transition: all 0.25s ease;
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);

  &:hover {
    transform: translateX(4px);
    box-shadow: var(--shadow-md);
    border-color: var(--color-primary-light);
    background: var(--color-background);
  }

  .capsule-left {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    flex: 1;
    min-width: 0;
  }

  .order-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 44px;
    height: 44px;
    min-width: 44px;
    background: var(--color-primary);
    border-radius: 50%;
    color: white;

    &.pending {
      background: #F59E0B;
    }

    &.paid {
      background: #10B981;
    }

    &.active {
      background: #3B82F6;
    }

    &.completed {
      background: #6366F1;
    }

    &.cancelled {
      background: #EF4444;
    }
  }

  .order-info {
    flex: 1;
    min-width: 0;
  }

  .order-no {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    margin-bottom: 4px;

    .no-text {
      font-family: var(--font-family-code);
      font-weight: 600;
      color: var(--color-text);
    }

    .status-tag {
      padding: 2px 10px;
      border-radius: 12px;
      font-size: 11px;
      font-weight: 500;

      &.pending {
        background: rgba(245, 158, 11, 0.15);
        color: #F59E0B;
      }

      &.paid {
        background: rgba(16, 185, 129, 0.15);
        color: #10B981;
      }

      &.active {
        background: rgba(59, 130, 246, 0.15);
        color: #3B82F6;
      }

      &.completed {
        background: rgba(99, 102, 241, 0.15);
        color: #6366F1;
      }

      &.cancelled {
        background: rgba(239, 68, 68, 0.15);
        color: #EF4444;
      }
    }
  }

  .order-details {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    flex-wrap: wrap;

    .detail-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: var(--font-size-sm);
      color: var(--color-muted);

      .el-icon {
        font-size: 12px;
      }
    }
  }

  .capsule-right {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    flex-shrink: 0;
  }

  .amount {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    font-weight: 600;
    color: var(--color-success);

    &.is-cancelled {
      color: var(--color-danger);
    }
  }

  .payment-tag {
    padding: 6px 14px;
    border-radius: 20px;
    font-size: var(--font-size-sm);
    font-weight: 500;

    &.paid {
      background: rgba(16, 185, 129, 0.15);
      color: #10B981;
    }

    &.pending {
      background: rgba(245, 158, 11, 0.15);
      color: #F59E0B;
    }
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-lg);
  padding-bottom: var(--spacing-lg);

  .admin-capsule-group {
    .admin-capsule-btn:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  }
}
</style>
