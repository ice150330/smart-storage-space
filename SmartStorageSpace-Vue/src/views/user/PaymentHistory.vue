<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getPaymentList } from '@/api/payment'
import type { PaymentRecord } from '@/types/payment'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const payments = ref<PaymentRecord[]>([])
const loading = ref(false)

async function fetchPayments() {
  loading.value = true
  try {
    const res = await getPaymentList()
    payments.value = res.data.list
  } catch (e) {
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPayments()
})

function getStatusText(status: number) {
  switch (status) {
    case 0: return '未支付'
    case 1: return '已支付'
    case 2: return '已退款'
    default: return '未知'
  }
}

function getStatusClass(status: number) {
  switch (status) {
    case 0: return 'status-pending'
    case 1: return 'status-success'
    case 2: return 'status-refund'
    default: return ''
  }
}
</script>

<template>
  <div class="payment-history-page">
    <div class="page-header animate-slide-in-left">
      <h1>支付记录</h1>
      <p>查看您的支付历史和退款记录</p>
    </div>

    <div v-loading="loading" class="page-content">
      <div v-if="payments.length > 0" class="payment-list">
        <div
          v-for="(payment, index) in payments"
          :key="payment.id"
          class="card payment-card"
          :style="{ '--item-index': index }"
        >
          <div class="payment-header">
            <div class="icon-wrapper">
              <SvgIcon name="wallet" :size="24" />
            </div>
            <div class="payment-info">
              <span class="payment-no">{{ payment.paymentNo }}</span>
              <span class="payment-time">{{ payment.paymentTime }}</span>
            </div>
            <span :class="['status-badge', getStatusClass(payment.paymentStatus)]">
              {{ getStatusText(payment.paymentStatus) }}
            </span>
          </div>
          <div class="payment-body">
            <div class="info-row">
              <span class="label">支付方式</span>
              <span class="value">{{ payment.paymentMethod }}</span>
            </div>
            <div class="info-row">
              <span class="label">支付金额</span>
              <span class="value amount">¥{{ payment.paymentAmount }}</span>
            </div>
            <template v-if="payment.refundAmount">
              <div class="info-row">
                <span class="label">退款金额</span>
                <span class="value refund">¥{{ payment.refundAmount }}</span>
              </div>
              <div class="info-row">
                <span class="label">退款时间</span>
                <span class="value">{{ payment.refundTime }}</span>
              </div>
            </template>
          </div>
        </div>
      </div>

      <div v-else class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="wallet" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无支付记录</p>
        <p class="empty-description">您还没有任何支付记录</p>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.payment-history-page {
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

.payment-list {
  display: grid;
  gap: var(--spacing-md);
}

.payment-card {
  padding: var(--spacing-lg);
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lg);
  }
}

.payment-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--color-border);

  .icon-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%);
    border-radius: var(--border-radius-md);
    color: white;
  }

  .payment-info {
    flex: 1;
    display: flex;
    flex-direction: column;

    .payment-no {
      font-family: var(--font-family-code);
      font-weight: 600;
    }

    .payment-time {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }
}

.status-badge {
  padding: 4px 12px;
  border-radius: var(--border-radius-md);
  font-size: var(--font-size-sm);
  font-weight: 500;

  &.status-pending {
    background: rgba(245, 158, 11, 0.15);
    color: var(--color-warning);
  }

  &.status-success {
    background: rgba(16, 185, 129, 0.15);
    color: var(--color-success);
  }

  &.status-refund {
    background: rgba(239, 68, 68, 0.15);
    color: var(--color-danger);
  }
}

.payment-body {
  display: grid;
  gap: var(--spacing-sm);
}

.info-row {
  display: flex;
  justify-content: space-between;

  .label {
    color: var(--color-muted);
    font-size: var(--font-size-sm);
  }

  .value {
    font-weight: 500;
    font-size: var(--font-size-sm);
    font-family: var(--font-family-code);

    &.amount {
      color: var(--color-accent);
      font-weight: 600;
    }

    &.refund {
      color: var(--color-danger);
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
