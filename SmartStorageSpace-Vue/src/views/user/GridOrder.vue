<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStorageStore, useOrderStore } from '@/stores'
import { ElMessage } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const storageStore = useStorageStore()
const orderStore = useOrderStore()

const loading = ref(false)
const paying = ref(false)
const duration = ref(30)
const paymentMethod = ref<'微信' | '支付宝'>('微信')

const durations = [
  { label: '30天', value: 30 },
  { label: '60天', value: 60 },
  { label: '90天', value: 90 },
  { label: '180天', value: 180 },
  { label: '365天', value: 365 }
]

const selectedGrid = computed(() => storageStore.selectedGrid)
const totalPrice = computed(() => {
  if (!selectedGrid.value) return 0
  return selectedGrid.value.rentPrice * duration.value
})

const discount = computed(() => {
  if (duration.value >= 365) return 0.85
  if (duration.value >= 180) return 0.9
  if (duration.value >= 90) return 0.95
  return 1
})

const finalPrice = computed(() => {
  return Math.round(totalPrice.value * discount.value)
})

onMounted(() => {
  if (!selectedGrid.value) {
    router.push('/grid/select')
  }
})

async function handleSubmit() {
  if (!selectedGrid.value) {
    ElMessage.warning('请先选择格子')
    return
  }

  loading.value = true
  try {
    const order = await orderStore.createOrderAction({
      gridId: selectedGrid.value.id,
      size: selectedGrid.value.size,
      duration: duration.value
    })
    ElMessage.success('订单创建成功')
    
    paying.value = true
    ElMessage.info('正在发起支付...')
    
    await new Promise(resolve => setTimeout(resolve, 1500))
    
    try {
      await orderStore.payOrderAction(order.id)
      ElMessage.success('支付成功')
      
      await storageStore.fetchGridList()
      await storageStore.fetchMyGrid()
      await orderStore.fetchOrderList()
      
      router.push('/grid/status')
    } catch {
      ElMessage.error('支付失败，请重试')
      router.push('/payment/history')
    } finally {
      paying.value = false
    }
  } catch (e) {
    ElMessage.error('订单创建失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="grid-order-page">
    <div class="page-header animate-slide-in-left">
      <h1>订购格子</h1>
      <p>确认订单信息并完成支付</p>
    </div>

    <div v-if="selectedGrid" class="order-content">
      <div class="card order-card animate-slide-in-left" style="animation-delay: 50ms;">
        <div class="card-header">
          <SvgIcon name="timer" />
          <h3>格子信息</h3>
        </div>
        <div class="grid-info">
          <div class="info-row">
            <span class="label">格子编号</span>
            <span class="value">{{ selectedGrid.gridNo }}</span>
          </div>
          <div class="info-row">
            <span class="label">规格</span>
            <span class="value size-badge">{{ selectedGrid.size }}格</span>
          </div>
          <div class="info-row">
            <span class="label">位置</span>
            <span class="value">{{ selectedGrid.location }}</span>
          </div>
          <div class="info-row">
            <span class="label">单价</span>
            <span class="value price">¥{{ selectedGrid.rentPrice }}<small>/天</small></span>
          </div>
        </div>
      </div>

      <div class="card duration-card animate-slide-in-left" style="animation-delay: 100ms;">
        <div class="card-header">
          <SvgIcon name="timer" />
          <h3>租用时长</h3>
        </div>
        <el-radio-group v-model="duration" class="duration-group">
          <el-radio-button
            v-for="d in durations"
            :key="d.value"
            :label="d.value"
            class="duration-btn"
          >
            <span class="duration-label">{{ d.label }}</span>
            <span v-if="d.value >= 90" class="discount-badge">
              {{ d.value >= 365 ? '85折' : d.value >= 180 ? '9折' : '95折' }}
            </span>
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="card payment-card animate-slide-in-left" style="animation-delay: 150ms;">
        <div class="card-header">
          <SvgIcon name="money" />
          <h3>支付方式</h3>
        </div>
        <el-radio-group v-model="paymentMethod" class="payment-group">
          <el-radio-button label="微信" class="payment-btn">
            <span>微信支付</span>
          </el-radio-button>
          <el-radio-button label="支付宝" class="payment-btn">
            <span>支付宝</span>
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="card summary-card animate-slide-in-right">
        <div class="card-header">
          <SvgIcon name="check" />
          <h3>订单摘要</h3>
        </div>
        <div class="summary-content">
          <div class="summary-row">
            <span>租用时长</span>
            <span class="value">{{ duration }}天</span>
          </div>
          <div class="summary-row">
            <span>单价</span>
            <span class="value">¥{{ selectedGrid.rentPrice }}/天</span>
          </div>
          <div v-if="discount < 1" class="summary-row discount">
            <span>折扣</span>
            <span class="value">{{ Math.round((1 - discount) * 100) }}% off</span>
          </div>
          <div class="summary-row total">
            <span>总计</span>
            <div class="price-wrapper">
              <span v-if="discount < 1" class="original-price">¥{{ totalPrice }}</span>
              <span class="final-price">¥{{ finalPrice }}</span>
            </div>
          </div>
        </div>
        <el-button
          type="primary"
          size="large"
          class="submit-btn btn-gradient"
          :loading="loading || paying"
          @click="handleSubmit"
        >
          确认支付
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.grid-order-page {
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

.order-content {
  display: grid;
  gap: var(--spacing-lg);
}

.card {
  padding: var(--spacing-lg);
  background: var(--color-card);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-border);
  transition: all 0.25s ease;

  &:hover {
    border-color: var(--color-primary-light);
  }

  .dark & {
    background: var(--color-card);
    border-color: var(--color-border);
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-lg);

  .el-icon {
    font-size: 20px;
    color: var(--color-primary);
  }

  h3 {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    font-weight: 600;
  }
}

.grid-info {
  display: grid;
  gap: var(--spacing-md);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-xs) 0;
  border-bottom: 1px solid var(--color-border);

  &:last-child {
    border-bottom: none;
  }

  .label {
    color: var(--color-muted);
  }

  .value {
    font-weight: 500;
    font-family: var(--font-family-code);
  }

  .size-badge {
    padding: 2px 10px;
    background: var(--color-primary-light);
    border-radius: var(--border-radius-sm);
    color: var(--color-primary);
  }

  .price {
    color: var(--color-accent);
    font-size: var(--font-size-base);

    small {
      font-size: var(--font-size-xs);
      color: var(--color-muted);
    }
  }
}

.duration-group,
.payment-group {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-sm);
}

:deep(.el-radio-button__inner) {
  padding: 12px 20px;
  border-radius: var(--border-radius-md);
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%);
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

.duration-label {
  font-weight: 500;
}

.discount-badge {
  font-size: 10px;
  padding: 2px 6px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
}

.summary-content {
  margin-bottom: var(--spacing-lg);
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--color-border);

  &:last-child {
    border-bottom: none;
  }

  &.discount {
    color: var(--color-success);

    .value {
      color: var(--color-success);
    }
  }

  &.total {
    padding-top: var(--spacing-md);

    .value {
      font-weight: 600;
    }
  }

  .value {
    font-family: var(--font-family-code);
    font-weight: 500;
  }

  .price-wrapper {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);

    .original-price {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      text-decoration: line-through;
    }

    .final-price {
      font-size: var(--font-size-xl);
      font-weight: 700;
      color: var(--color-accent);
    }
  }
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: var(--font-size-base);
  font-weight: 600;
  border: none;
  border-radius: var(--border-radius-md);
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-accent) 100%);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(37, 99, 235, 0.4);
  }

  &:active {
    transform: translateY(0) scale(0.98);
  }
}
</style>
