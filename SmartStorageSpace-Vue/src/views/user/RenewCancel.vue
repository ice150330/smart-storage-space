<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useOrderStore } from '@/stores'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const orderStore = useOrderStore()
const loading = ref(false)

const activeOrders = computed(() => orderStore.activeOrders)
const hasValidOrder = computed(() => activeOrders.value.length > 0)

const activeTab = ref('renew')
const renewDuration = ref(30)
const selectedOrder = ref<number | null>(null)

const durations = [
  { label: '30天', value: 30, price: 30, desc: '适合短期存放' },
  { label: '60天', value: 60, price: 55, desc: '享9.2折优惠' },
  { label: '90天', value: 90, price: 80, desc: '享8.9折优惠' },
  { label: '180天', value: 180, price: 150, desc: '享8.3折优惠' },
  { label: '365天', value: 365, price: 280, desc: '享7.8折优惠' }
]

onMounted(async () => {
  loading.value = true
  await orderStore.fetchOrderList()
  if (activeOrders.value.length > 0) {
    selectedOrder.value = activeOrders.value[0].id
  }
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

function getRemainingDays(endTime: string) {
  const endDate = new Date(endTime)
  const now = new Date()
  return Math.ceil((endDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
}

function getSelectedOrderInfo() {
  return activeOrders.value.find(o => o.id === selectedOrder.value)
}

async function handleRenew() {
  if (!selectedOrder.value) {
    ElMessage.warning('请选择要续订的服务')
    return
  }
  
  loading.value = true
  try {
    await orderStore.renewOrderAction(selectedOrder.value, renewDuration.value)
    ElMessage.success('续订成功')
    await orderStore.fetchOrderList()
  } catch (e) {
    ElMessage.error('续订失败，请重试')
  } finally {
    loading.value = false
  }
}

async function handleCancel() {
  if (!selectedOrder.value) {
    ElMessage.warning('请选择要退订的服务')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '退订后将立即终止服务，剩余租金将按比例退还。退订申请提交后无法撤销，是否继续？',
      '确认退订',
      {
        confirmButtonText: '确认退订',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    try {
      await orderStore.cancelOrderAction(selectedOrder.value)
      ElMessage.success('退订成功')
      await orderStore.fetchOrderList()
    } catch (e) {
      ElMessage.error('退订失败，请重试')
    } finally {
      loading.value = false
    }
  } catch {
    // 用户取消
  }
}

function goToService() {
  router.push('/grid/status')
}
</script>

<template>
  <div class="renew-cancel-page">
    <div class="page-header animate-slide-in-left">
      <h1>续订 / 退订</h1>
      <p>管理您的存储服务</p>
    </div>

    <div v-loading="loading" class="page-content">
      <template v-if="hasValidOrder">
        <div class="service-selector glass-card animate-fade-in-up">
          <h3 class="selector-title">选择服务</h3>
          <div class="service-list">
            <div 
              v-for="order in activeOrders" 
              :key="order.id"
              class="service-option"
              :class="{ selected: selectedOrder === order.id }"
              @click="selectedOrder = order.id"
            >
              <div class="service-icon" :class="{ 'is-expiring': getRemainingDays(order.endTime) <= 7 }">
                <SvgIcon name="box" :size="24" />
              </div>
              <div class="service-detail">
                <div class="service-header">
                  <span class="grid-name">格子 {{ order.gridId }}</span>
                  <span class="size-tag">{{ order.size }}格</span>
                </div>
                <div class="service-info">
                  <span>到期: {{ formatDate(order.endTime) }}</span>
                  <span class="remaining" :class="{ warning: getRemainingDays(order.endTime) <= 7 }">
                    剩余 {{ getRemainingDays(order.endTime) }} 天
                  </span>
                </div>
              </div>
              <div class="check-icon">
                <SvgIcon v-if="selectedOrder === order.id" name="check" />
              </div>
            </div>
          </div>
        </div>

        <el-tabs v-model="activeTab" class="service-tabs animate-fade-in-up" style="animation-delay: 50ms;">
          <el-tab-pane label="续订服务" name="renew">
            <div class="renew-section glass-card animate-scale-in">
              <div class="section-header">
                <div class="section-icon">
                  <SvgIcon name="timer" :size="24" />
                </div>
                <div class="section-info">
                  <h3>选择续订时长</h3>
                  <p>为您的格子续订更多存储时间</p>
                </div>
              </div>

              <div class="duration-grid">
                <div 
                  v-for="d in durations" 
                  :key="d.value"
                  class="duration-card"
                  :class="{ selected: renewDuration === d.value }"
                  @click="renewDuration = d.value"
                >
                  <span class="duration-label">{{ d.label }}</span>
                  <span class="duration-price">¥{{ d.price }}</span>
                  <span class="duration-desc">{{ d.desc }}</span>
                </div>
              </div>

              <div v-if="getSelectedOrderInfo()" class="renew-summary">
                <div class="summary-row">
                  <span>当前格子</span>
                  <span>格子 {{ getSelectedOrderInfo()?.gridId }}</span>
                </div>
                <div class="summary-row">
                  <span>续订时长</span>
                  <span>{{ durations.find(d => d.value === renewDuration)?.label }}</span>
                </div>
                <div class="summary-row total">
                  <span>支付金额</span>
                  <span class="amount">¥{{ durations.find(d => d.value === renewDuration)?.price }}</span>
                </div>
              </div>

              <el-button type="primary" size="large" class="submit-btn" @click="handleRenew" :loading="loading">
                确认续订
                <SvgIcon name="arrow-right" />
              </el-button>
            </div>
          </el-tab-pane>

          <el-tab-pane label="申请退订" name="cancel">
            <div class="cancel-section glass-card animate-scale-in">
              <div class="section-header warning">
                <div class="section-icon">
                  <SvgIcon name="warning" :size="24" />
                </div>
                <div class="section-info">
                  <h3>申请退订</h3>
                  <p>退订后将立即终止服务</p>
                </div>
              </div>

              <div class="cancel-notice">
                <div class="notice-item">
                  <SvgIcon name="check" />
                  <span>退订后将立即终止服务</span>
                </div>
                <div class="notice-item">
                  <SvgIcon name="check" />
                  <span>剩余租金将按比例退还</span>
                </div>
                <div class="notice-item">
                  <SvgIcon name="check" />
                  <span>退订申请提交后无法撤销</span>
                </div>
              </div>

              <div v-if="getSelectedOrderInfo()" class="cancel-summary">
                <div class="summary-row">
                  <span>当前格子</span>
                  <span>格子 {{ getSelectedOrderInfo()?.gridId }}</span>
                </div>
                <div class="summary-row">
                  <span>租用时长</span>
                  <span>{{ getSelectedOrderInfo()?.duration }}天</span>
                </div>
                <div class="summary-row">
                  <span>已支付</span>
                  <span class="amount">¥{{ getSelectedOrderInfo()?.totalAmount }}</span>
                </div>
              </div>

              <el-button type="danger" size="large" class="cancel-btn" @click="handleCancel" :loading="loading">
                确认退订
              </el-button>
            </div>
          </el-tab-pane>
        </el-tabs>
      </template>

      <div v-else class="empty-state animate-scale-in">
        <div class="empty-icon-wrapper">
          <SvgIcon name="box" :size="64" class="empty-icon" />
        </div>
        <p class="empty-title">暂无有效服务</p>
        <p class="empty-description">您还没有租用任何格子，无法使用续订/退订服务</p>
        <el-button type="primary" class="empty-btn" @click="goToService">
          查看我的服务
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.renew-cancel-page {
  max-width: 800px;

  .page-content {
    min-height: 400px;
  }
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

.service-selector {
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);

  .selector-title {
    font-size: var(--font-size-base);
    font-weight: 600;
    color: var(--color-muted);
    margin-bottom: var(--spacing-md);
  }
}

.service-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.service-option {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  border: 1px solid var(--color-border);
  border-radius: var(--border-radius-lg);
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    background: rgba(59, 130, 246, 0.05);
  }

  &.selected {
    border-color: var(--color-primary);
    background: rgba(59, 130, 246, 0.08);
  }

  .service-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: var(--color-primary);
    border-radius: var(--border-radius-lg);
    color: white;

    &.is-expiring {
      background: var(--color-warning);
    }
  }

  .service-detail {
    flex: 1;

    .service-header {
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);
      margin-bottom: 4px;

      .grid-name {
        font-weight: 600;
        color: var(--color-text);
      }

      .size-tag {
        font-size: var(--font-size-xs);
        padding: 2px 8px;
        background: rgba(59, 130, 246, 0.15);
        border-radius: var(--border-radius-sm);
        color: #2563EB;

        .dark & {
          background: rgba(59, 130, 246, 0.2);
          color: #60A5FA;
        }
      }
    }

    .service-info {
      display: flex;
      gap: var(--spacing-md);
      font-size: var(--font-size-sm);
      color: var(--color-muted);

      .remaining {
        &.warning {
          color: var(--color-warning);
          font-weight: 500;
        }
      }
    }
  }

  .check-icon {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--color-primary);
  }
}

.service-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: var(--spacing-lg);
  }

  :deep(.el-tabs__item) {
    font-weight: 500;
    padding: 0 20px;
    font-size: var(--font-size-base);
    
    &.is-active {
      color: var(--color-primary);
    }
  }

  :deep(.el-tabs__active-bar) {
    background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
    height: 3px;
    border-radius: 2px;
  }
}

.renew-section,
.cancel-section {
  padding: var(--spacing-xl);
}

.section-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-xl);

  .section-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 56px;
    height: 56px;
    background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
    border-radius: var(--border-radius-lg);
    color: white;
  }

  &.warning .section-icon {
    background: linear-gradient(135deg, var(--color-danger), #F87171);
  }

  .section-info {
    h3 {
      font-family: var(--font-family-code);
      font-size: var(--font-size-lg);
      margin-bottom: 4px;
    }

    p {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }
}

.duration-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-xl);

  @media (max-width: 600px) {
    grid-template-columns: repeat(2, 1fr);
  }
}

.duration-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: var(--spacing-md);
  border: 2px solid var(--color-border);
  border-radius: var(--border-radius-lg);
  cursor: pointer;
  transition: all 0.25s ease;

  &:hover {
    border-color: #3B82F6;
    background: rgba(59, 130, 246, 0.05);

    .dark & {
      border-color: #60A5FA;
      background: rgba(59, 130, 246, 0.1);
    }
  }

  &.selected {
    border-color: #2563EB;
    background: rgba(59, 130, 246, 0.1);

    .dark & {
      border-color: #60A5FA;
      background: rgba(59, 130, 246, 0.15);
    }

    .duration-price {
      color: #2563EB;

      .dark & {
        color: #60A5FA;
      }
    }
  }

  .duration-label {
    font-weight: 600;
    color: var(--color-text);
  }

  .duration-price {
    font-family: var(--font-family-code);
    font-size: var(--font-size-lg);
    font-weight: 700;
    color: var(--color-text);
  }

  .duration-desc {
    font-size: var(--font-size-xs);
    color: var(--color-muted);
  }
}

.renew-summary,
.cancel-summary {
  padding: var(--spacing-md);
  background: var(--color-background);
  border-radius: var(--border-radius-lg);
  margin-bottom: var(--spacing-lg);

  .summary-row {
    display: flex;
    justify-content: space-between;
    padding: var(--spacing-xs) 0;
    color: var(--color-muted);
    font-size: var(--font-size-sm);

    &.total {
      border-top: 1px solid var(--color-border);
      margin-top: var(--spacing-xs);
      padding-top: var(--spacing-sm);
      font-weight: 600;
      color: var(--color-text);

      .amount {
        font-family: var(--font-family-code);
        font-size: var(--font-size-lg);
        color: var(--color-primary);
      }
    }

    .amount {
      font-family: var(--font-family-code);
      font-weight: 600;
      color: var(--color-text);
    }
  }
}

.cancel-notice {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-lg);

  .notice-item {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    font-size: var(--font-size-sm);
    color: var(--color-muted);

    .el-icon {
      color: var(--color-success);
    }
  }
}

.submit-btn,
.cancel-btn {
  width: 100%;
  height: 52px;
  font-size: var(--font-size-base);
  font-weight: 600;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(59, 130, 246, 0.35);
  }
}

.submit-btn {
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  border: none;
}

.cancel-btn {
  background: var(--color-danger);
  border: none;

  &:hover {
    box-shadow: 0 8px 20px rgba(239, 68, 68, 0.35);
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

  .empty-btn {
    background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
    border: none;
    font-weight: 600;
    padding: 12px 32px;
    border-radius: var(--border-radius-lg);
  }
}
</style>
