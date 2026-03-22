<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { useAdminStore } from '@/stores'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import type { GroupByType, IntervalType } from '@/types/admin'

const adminStore = useAdminStore()
const loading = ref(false)

const groupByOptions: { value: GroupByType; label: string }[] = [
  { value: 'date', label: '按时间' },
  { value: 'size', label: '按格子大小' },
  { value: 'duration', label: '按租用时长' },
  { value: 'paymentStatus', label: '按支付状态' }
]

const intervalOptions: { value: IntervalType; label: string }[] = [
  { value: 'day', label: '按天' },
  { value: 'week', label: '按周' },
  { value: 'month', label: '按月' },
  { value: 'year', label: '按年' }
]

const selectedGroupBy = ref<GroupByType>('date')
const selectedInterval = ref<IntervalType>('day')

onMounted(async () => {
  loading.value = true
  await Promise.all([
    adminStore.fetchSystemStats(),
    adminStore.fetchGridUsageStats(),
    adminStore.fetchRevenueAnalysis({ groupBy: selectedGroupBy.value, interval: selectedInterval.value })
  ])
  loading.value = false
  
  await nextTick()
  initChart()
})

watch([selectedGroupBy, selectedInterval], async () => {
  await adminStore.fetchRevenueAnalysis({ 
    groupBy: selectedGroupBy.value, 
    interval: selectedInterval.value 
  })
  await nextTick()
  initChart()
})

function initChart() {
  const chartEl = document.getElementById('revenue-chart')
  if (!chartEl || !adminStore.revenueAnalysis) return
  
  const data = adminStore.revenueAnalysis.data
  
  if (!data || data.length === 0) {
    return
  }
  
  const labels = data.map(item => item.label)
  const amounts = data.map(item => item.amount)
  const counts = data.map(item => item.count)
  const refundAmounts = data.map(item => -(item.refundAmount || 0))
  const refundCounts = data.map(item => item.refundCount || 0)
  
  const chart = echarts.init(chartEl)
  
  const isCategoryChart = selectedGroupBy.value === 'size' || selectedGroupBy.value === 'paymentStatus'
  
  const option = {
    responsive: true,
    maintainAspectRatio: false,
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const idx = params[0].dataIndex
        const label = labels[idx]
        const income = amounts[idx] || 0
        const incomeCount = counts[idx] || 0
        const refund = Math.abs(refundAmounts[idx]) || 0
        const refundCount = refundCounts[idx] || 0
        
        let html = `${label}<br/>`
        html += `<span style="display:inline-block;margin-right:4px;border-radius:4px;width:10px;height:10px;background:#3b82f6;"></span> 收入: ¥${income.toFixed(2)} (${incomeCount}单)<br/>`
        if (refund > 0) {
          html += `<span style="display:inline-block;margin-right:4px;border-radius:4px;width:10px;height:10px;background:#ef4444;"></span> 退订: ¥${refund.toFixed(2)} (${refundCount}单)`
        }
        return html
      }
    },
    legend: {
      data: ['收入', '退订'],
      top: 0,
      textStyle: {
        color: '#64748b'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '20%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: true,
      data: labels,
      axisLine: {
        lineStyle: {
          color: '#e2e8f0'
        }
      },
      axisLabel: {
        color: '#64748b',
        rotate: isCategoryChart ? 0 : 0
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#f1f5f9'
        }
      },
      axisLabel: {
        color: '#64748b',
        formatter: (value: number) => `¥${value}`
      }
    },
    series: [
      {
        name: '收入',
        type: isCategoryChart ? 'bar' : 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        barMaxWidth: 40,
        barBorderRadius: [4, 4, 0, 0],
        lineStyle: {
          color: '#2563eb',
          width: 2
        },
        itemStyle: isCategoryChart ? {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#3b82f6' },
              { offset: 1, color: '#60a5fa' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        } : {
          color: '#2563eb'
        },
        areaStyle: !isCategoryChart ? {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(37, 99, 235, 0.25)' },
              { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
            ]
          }
        } : undefined,
        data: amounts
      },
      {
        name: '退订',
        type: isCategoryChart ? 'bar' : 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        barMaxWidth: 40,
        barBorderRadius: [4, 4, 0, 0],
        lineStyle: {
          color: '#ef4444',
          width: 2
        },
        itemStyle: isCategoryChart ? {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#fca5a5' },
              { offset: 1, color: '#ef4444' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        } : {
          color: '#ef4444'
        },
        areaStyle: !isCategoryChart ? {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(239, 68, 68, 0.2)' },
              { offset: 1, color: 'rgba(239, 68, 68, 0.02)' }
            ]
          }
        } : undefined,
        data: refundAmounts
      }
    ]
  }
  
  chart.setOption(option)
}

function handleGroupByChange() {
  if (selectedGroupBy.value !== 'date') {
    selectedInterval.value = 'day'
  }
}
</script>

<template>
  <div class="system-info-page">
    <div class="admin-page-header animate-slide-in-left">
      <div class="header-left">
        <h1>系统信息</h1>
        <p>查看系统运营数据统计</p>
      </div>
    </div>

    <div v-loading="loading" class="page-content">
      <div class="admin-stats-grid animate-fade-in-up">
        <div class="admin-stat-card">
          <div class="admin-stat-icon primary">
            <SvgIcon name="user" :size="24" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value primary">{{ adminStore.systemStats.totalUsers }}</span>
            <span class="admin-stat-label">总用户</span>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon success">
            <SvgIcon name="check" :size="24" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value success">{{ adminStore.systemStats.activeUsers }}</span>
            <span class="admin-stat-label">活跃用户</span>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon purple">
            <SvgIcon name="shopping-bag" :size="24" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value purple">{{ adminStore.systemStats.totalOrders }}</span>
            <span class="admin-stat-label">总订单</span>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon warning">
            <SvgIcon name="money" :size="24" />
          </div>
          <div class="admin-stat-content">
            <span class="admin-stat-value warning">¥{{ adminStore.systemStats.totalRevenue }}</span>
            <span class="admin-stat-label">总收入</span>
          </div>
        </div>
      </div>

      <div class="card animate-slide-in-left" style="animation-delay: 100ms;">
        <div class="card-header">
          <SvgIcon name="trend-charts" :size="20" />
          <h3>收入趋势分析</h3>
        </div>
        
        <div class="chart-controls">
          <div class="control-group">
            <label>分析维度：</label>
            <div class="admin-capsule-group">
              <button
                v-for="item in groupByOptions"
                :key="item.value"
                :class="['admin-capsule-btn', { 'is-active': selectedGroupBy === item.value }]"
                @click="selectedGroupBy = item.value; handleGroupByChange()"
              >
                {{ item.label }}
              </button>
            </div>
          </div>
          
          <div class="control-group" v-if="selectedGroupBy === 'date'">
            <label>时间粒度：</label>
            <div class="admin-capsule-group">
              <button
                v-for="item in intervalOptions"
                :key="item.value"
                :class="['admin-capsule-btn', { 'is-active': selectedInterval === item.value }]"
                @click="selectedInterval = item.value"
              >
                {{ item.label }}
              </button>
            </div>
          </div>
        </div>
        
        <div id="revenue-chart" class="chart-container">
          <div v-if="!adminStore.revenueAnalysis || adminStore.revenueAnalysis.data.length === 0" class="chart-empty">
            <SvgIcon name="money" :size="48" />
            <p>暂无收入数据</p>
          </div>
        </div>
      </div>

      <div class="card animate-slide-in-left" style="animation-delay: 200ms;">
        <div class="card-header">
          <SvgIcon name="grid" :size="20" />
          <h3>格子使用情况</h3>
        </div>
        <div class="usage-progress">
          <div class="progress-bar">
            <div 
              class="progress-fill" 
              :style="{ width: `${adminStore.gridUsageStats.usageRate}%` }"
            ></div>
          </div>
          <div class="progress-info">
            <span>使用率：{{ adminStore.gridUsageStats.usageRate.toFixed(1) }}%</span>
            <span>{{ adminStore.gridUsageStats.occupied }} / {{ adminStore.gridUsageStats.total }}</span>
          </div>
        </div>
        <div class="usage-stats">
          <div class="usage-item">
            <span class="label">总格子</span>
            <span class="value">{{ adminStore.gridUsageStats.total }}</span>
          </div>
          <div class="usage-item">
            <span class="label">已占用</span>
            <span class="value occupied">{{ adminStore.gridUsageStats.occupied }}</span>
          </div>
          <div class="usage-item">
            <span class="label">可用</span>
            <span class="value available">{{ adminStore.gridUsageStats.available }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.system-info-page {
  .card {
    padding: var(--spacing-xl);
    background: var(--color-card);
    border: 1px solid var(--color-border);
    border-radius: var(--border-radius-lg);
    margin-bottom: var(--spacing-lg);
  }

  .card-header {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    margin-bottom: var(--spacing-lg);

    h3 {
      font-family: var(--font-family-code);
      font-size: var(--font-size-lg);
      font-weight: 600;
    }

    .el-icon {
      color: var(--color-primary);
    }
  }

  .chart-controls {
    display: flex;
    align-items: center;
    gap: var(--spacing-lg);
    margin-bottom: var(--spacing-lg);
    flex-wrap: wrap;

    .control-group {
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);

      label {
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        white-space: nowrap;
      }
    }
  }

  .chart-container {
    height: 350px !important;
    min-height: 350px;
    width: 100%;
    position: relative;
    
    .chart-empty {
      position: absolute;
      inset: 0;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: var(--color-muted);
      
      .el-icon {
        opacity: 0.3;
        margin-bottom: var(--spacing-sm);
      }
    }
  }

  .usage-progress {
    margin-bottom: var(--spacing-lg);

    .progress-bar {
      height: 12px;
      background: var(--color-primary-light);
      border-radius: 6px;
      overflow: hidden;
      margin-bottom: var(--spacing-sm);

      .progress-fill {
        height: 100%;
        background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
        border-radius: 6px;
        transition: width 0.5s ease;
      }
    }

    .progress-info {
      display: flex;
      justify-content: space-between;
      font-size: var(--font-size-sm);
      color: var(--color-muted);
    }
  }

  .usage-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-md);

    .usage-item {
      text-align: center;
      padding: var(--spacing-md);
      background: var(--color-background);
      border-radius: var(--border-radius-md);

      .label {
        display: block;
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        margin-bottom: var(--spacing-xs);
      }

      .value {
        font-family: var(--font-family-code);
        font-size: var(--font-size-xl);
        font-weight: 600;

        &.occupied {
          color: var(--color-warning);
        }

        &.available {
          color: var(--color-success);
        }
      }
    }
  }
}
</style>
