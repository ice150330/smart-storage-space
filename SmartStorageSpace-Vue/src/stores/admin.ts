import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { SystemStats, GridUsageStats, RevenueData, RevenueAnalysisResult, UserStats, GroupByType, IntervalType } from '@/types/admin'
import type { StorageGrid } from '@/types/storage'
import type { Order } from '@/types/order'
import type { User } from '@/types/user'
import { 
  getSystemStats as getSystemStatsApi,
  getGridUsageStats as getGridUsageStatsApi,
  getRevenueData as getRevenueDataApi,
  getRevenueAnalysis as getRevenueAnalysisApi,
  getUserStats as getUserStatsApi,
  createUser as createUserApi
} from '@/api/admin'
import { getAllGridStatus as getAllGridStatusApi, releaseGrid as releaseGridApi, updateGridStatus as updateGridStatusApi } from '@/api/storage'
import { getAllOrders as getAllOrdersApi, updateOrderStatus as updateOrderStatusApi } from '@/api/order'
import { getUserList as getUserListApi, updateUserStatus as updateUserStatusApi } from '@/api/user'

export const useAdminStore = defineStore('admin', () => {
  const systemStats = ref<SystemStats>({
    totalUsers: 0,
    activeUsers: 0,
    totalOrders: 0,
    totalRevenue: 0,
    gridUsage: 0
  })
  const gridUsageStats = ref<GridUsageStats>({
    total: 0,
    occupied: 0,
    available: 0,
    usageRate: 0
  })
  const allGridStatus = ref<StorageGrid[]>([])
  const allOrders = ref<Order[]>([])
  const allUsers = ref<User[]>([])
  const revenueData = ref<RevenueData[]>([])
  const revenueAnalysis = ref<RevenueAnalysisResult | null>(null)
  const currentGroupBy = ref<GroupByType>('date')
  const currentInterval = ref<IntervalType>('week')
  const userStats = ref<UserStats>({
    todayRegister: 0,
    weekRegister: 0,
    monthRegister: 0,
    totalActive: 0
  })
  const loading = ref(false)

  async function fetchSystemStats() {
    loading.value = true
    try {
      const res = await getSystemStatsApi()
      systemStats.value = res.data
    } catch {
    } finally {
      loading.value = false
    }
  }

  async function fetchGridUsageStats() {
    try {
      const res = await getGridUsageStatsApi()
      gridUsageStats.value = res.data.usage
    } catch {
    }
  }

  async function fetchAllGridStatus() {
    loading.value = true
    try {
      const res = await getAllGridStatusApi()
      allGridStatus.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function fetchAllOrders(params?: any) {
    loading.value = true
    try {
      const res = await getAllOrdersApi(params)
      allOrders.value = res.data.list
    } finally {
      loading.value = false
    }
  }

  async function fetchAllUsers(params?: any) {
    loading.value = true
    try {
      const res = await getUserListApi(params)
      allUsers.value = res.data.list
    } finally {
      loading.value = false
    }
  }

  async function fetchRevenueData(startDate: string, endDate: string) {
    try {
      const res = await getRevenueDataApi({ startDate, endDate })
      revenueData.value = res.data?.data || []
    } catch {
    }
  }

  async function fetchRevenueAnalysis(params?: {
    groupBy?: GroupByType
    interval?: IntervalType
    startDate?: string
    endDate?: string
  }) {
    try {
      const groupBy = params?.groupBy || currentGroupBy.value
      const interval = params?.interval || currentInterval.value
      const res = await getRevenueAnalysisApi({ groupBy, interval })
      revenueAnalysis.value = res.data
      currentGroupBy.value = groupBy
      currentInterval.value = interval
    } catch {
    }
  }

  async function fetchUserStats(params?: { startDate?: string; endDate?: string }) {
    try {
      const res = await getUserStatsApi(params)
      userStats.value = res.data.stats
    } catch {
    }
  }

  async function releaseGridAction(gridId: number) {
    try {
      await releaseGridApi(gridId)
      await fetchAllGridStatus()
    } catch {
    }
  }

  async function updateGridStatusAction(gridId: number, status: number) {
    try {
      await updateGridStatusApi(gridId, status)
      await fetchAllGridStatus()
    } catch {
    }
  }

  async function updateOrderStatusAction(orderId: number, status: number) {
    try {
      await updateOrderStatusApi(orderId, status)
      await fetchAllOrders()
    } catch {
    }
  }

  async function updateUserStatusAction(userId: number, status: number) {
    try {
      await updateUserStatusApi(userId, status)
      await fetchAllUsers()
    } catch {
    }
  }

  async function createUserAction(userData: Partial<User>) {
    try {
      await createUserApi(userData)
      await fetchAllUsers()
    } catch {
    }
  }

  return {
    systemStats,
    gridUsageStats,
    allGridStatus,
    allOrders,
    allUsers,
    revenueData,
    revenueAnalysis,
    currentGroupBy,
    currentInterval,
    userStats,
    loading,
    fetchSystemStats,
    fetchGridUsageStats,
    fetchAllGridStatus,
    fetchAllOrders,
    fetchAllUsers,
    fetchRevenueData,
    fetchRevenueAnalysis,
    fetchUserStats,
    releaseGridAction,
    updateGridStatusAction,
    updateOrderStatusAction,
    updateUserStatusAction,
    createUserAction
  }
})
