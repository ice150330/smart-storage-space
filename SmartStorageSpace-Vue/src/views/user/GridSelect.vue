<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStorageStore, useOrderStore } from '@/stores'
import type { StorageGrid } from '@/types/storage'
import StorageGridCard from '@/components/business/StorageGridCard.vue'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const storageStore = useStorageStore()
const orderStore = useOrderStore()

const selectedGrid = ref<StorageGrid | null>(null)
const sizeFilter = ref('')
const statusFilter = ref('')

const filteredGrids = computed(() => {
  let result = storageStore.gridList
  
  if (sizeFilter.value) {
    result = result.filter(g => g.size === sizeFilter.value)
  }
  
  if (statusFilter.value !== '') {
    result = result.filter(g => g.status === Number(statusFilter.value))
  }
  
  return result
})

const availableCount = computed(() => storageStore.availableGrids.length)

const statusOptions = [
  { label: '全部', value: '' },
  { label: '空闲', value: '0' },
  { label: '占用', value: '1' },
  { label: '维护', value: '2' }
]

const sizeOptions = [
  { label: '全部', value: '' },
  { label: '小格', value: '小' },
  { label: '中格', value: '中' },
  { label: '大格', value: '大' }
]

onMounted(async () => {
  await Promise.all([
    storageStore.fetchGridList(),
    storageStore.fetchGridPrices()
  ])
})

function handleSelectGrid(grid: StorageGrid) {
  selectedGrid.value = grid
}

function proceedToOrder() {
  if (!selectedGrid.value) return
  storageStore.selectGrid(selectedGrid.value)
  orderStore.setOrderParams({
    gridId: selectedGrid.value.id,
    size: selectedGrid.value.size,
    duration: 30
  })
  router.push('/grid/order')
}

function clearFilters() {
  sizeFilter.value = ''
  statusFilter.value = ''
}
</script>

<template>
  <div class="grid-select-page">
    <div class="page-header">
      <div class="header-content animate-slide-in-left">
        <h1>选择格子</h1>
        <p>选择您需要的存储空间</p>
      </div>
      <div class="stats-card glass-card animate-slide-in-right">
        <div class="stats-icon-wrapper">
          <SvgIcon name="grid" :size="24" />
        </div>
        <div class="stats-info">
          <span class="count">{{ availableCount }}</span>
          <span class="label">可用格子</span>
        </div>
      </div>
    </div>

    <div class="filters animate-fade-in-up">
      <div class="filter-capsules">
        <div class="capsule-group">
          <span class="capsule-label">规格</span>
          <div class="capsule-buttons">
            <button
              v-for="item in sizeOptions"
              :key="item.value"
              :class="['capsule-btn', { 'is-active': sizeFilter === item.value }]"
              @click="sizeFilter = item.value"
            >
              {{ item.label }}
            </button>
          </div>
        </div>
        <div class="capsule-group">
          <span class="capsule-label">状态</span>
          <div class="capsule-buttons">
            <button
              v-for="item in statusOptions"
              :key="item.value"
              :class="['capsule-btn', { 'is-active': statusFilter === item.value }]"
              @click="statusFilter = item.value"
            >
              {{ item.label }}
            </button>
          </div>
        </div>
      </div>
      <div class="filter-right">
        <span class="result-count">共 {{ filteredGrids.length }} 个格子</span>
        <el-button v-if="sizeFilter || statusFilter" text @click="clearFilters">
          清除
        </el-button>
      </div>
    </div>

    <div v-loading="storageStore.loading" class="grid-list">
      <StorageGridCard
        v-for="(grid, index) in filteredGrids"
        :key="grid.id"
        :grid="grid"
        :selectable="grid.status === 0"
        :selected="selectedGrid?.id === grid.id"
        class="grid-item"
        :style="{ '--item-index': index }"
        @select="handleSelectGrid"
      />
    </div>

    <div v-if="filteredGrids.length === 0" class="empty-state animate-scale-in">
      <div class="empty-icon-wrapper">
        <SvgIcon name="grid" :size="64" class="empty-icon" />
      </div>
      <p class="empty-title">暂无格子</p>
      <p class="empty-description">没有符合条件的格子，请调整筛选条件</p>
      <el-button @click="clearFilters">清除筛选</el-button>
    </div>

    <transition name="slide-up">
      <div v-if="selectedGrid" class="action-bar glass-card">
        <div class="selected-info">
          <span class="label">已选择：</span>
          <span class="grid-no">{{ selectedGrid.gridNo }}</span>
          <span class="size">{{ selectedGrid.size }}格</span>
          <span class="price">¥{{ selectedGrid.rentPrice }}<small>/天</small></span>
        </div>
        <el-button type="primary" size="large" @click="proceedToOrder">
          立即订购
        </el-button>
      </div>
    </transition>
  </div>
</template>

<style scoped lang="scss">
.grid-select-page {
  padding-bottom: 100px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-xl);
  gap: var(--spacing-md);
  flex-wrap: wrap;

  .header-content {
    h1 {
      font-family: var(--font-family-code);
      font-size: var(--font-size-2xl);
      margin-bottom: var(--spacing-xs);
    }

    p {
      color: var(--color-muted);
    }
  }

  .stats-card {
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    padding: var(--spacing-md) var(--spacing-lg);

    .stats-icon-wrapper {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 48px;
      height: 48px;
      background: var(--color-primary);
      border-radius: var(--border-radius-md);
      color: white;
    }

    .stats-info {
      display: flex;
      flex-direction: column;

      .count {
        font-family: var(--font-family-code);
        font-size: var(--font-size-2xl);
        font-weight: 700;
        color: var(--color-primary);
        line-height: 1;
      }

      .label {
        font-size: var(--font-size-xs);
        color: var(--color-muted);
        margin-top: 2px;
      }
    }
  }
}

.filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
  gap: var(--spacing-md);

  .filter-capsules {
    display: flex;
    gap: var(--spacing-lg);
    flex-wrap: wrap;
  }

  .capsule-group {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);

    .capsule-label {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      white-space: nowrap;
    }

    .capsule-buttons {
      display: flex;
      background: var(--color-card);
      border: 1px solid var(--color-border);
      border-radius: 24px;
      padding: 4px;
    }

    .capsule-btn {
      padding: 6px 16px;
      border: none;
      background: transparent;
      border-radius: 20px;
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      cursor: pointer;
      transition: all 0.2s ease;
      white-space: nowrap;

      &:hover {
        color: var(--color-primary);
      }

      &.is-active {
        background: var(--color-primary);
        color: white;
      }
    }
  }

  .filter-right {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
  }

  .result-count {
    font-size: var(--font-size-sm);
    color: var(--color-muted);
  }
}

.grid-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-md);
}

.grid-item {
  animation: fadeInUp 0.4s ease-out both;
  animation-delay: calc(var(--item-index) * 50ms);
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

.action-bar {
  position: fixed;
  bottom: var(--spacing-lg);
  left: calc(var(--sidebar-width) + var(--spacing-lg));
  right: var(--spacing-lg);
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-md) var(--spacing-lg);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-md);
  z-index: 100;

  @media (max-width: 768px) {
    left: var(--spacing-md);
    right: var(--spacing-md);
    bottom: 80px;
  }

  .selected-info {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    flex-wrap: wrap;

    .label {
      color: var(--color-muted);
    }

    .grid-no {
      font-family: var(--font-family-code);
      font-weight: 600;
      color: var(--color-text);
    }

    .size {
      padding: 2px 10px;
      background: var(--color-primary-light);
      border-radius: var(--border-radius-sm);
      color: var(--color-primary);
      font-weight: 600;
    }

    .price {
      font-family: var(--font-family-code);
      color: var(--color-primary);
      font-weight: 600;
      font-size: var(--font-size-lg);

      small {
        font-size: var(--font-size-xs);
        font-weight: 400;
        color: var(--color-muted);
      }
    }
  }
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(100%);
}
</style>
