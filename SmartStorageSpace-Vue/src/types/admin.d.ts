export interface SystemStats {
  totalUsers: number
  activeUsers: number
  totalOrders: number
  totalRevenue: number
  gridUsage: number
}

export interface RevenueData {
  date: string
  amount: number
  count: number
}

export interface RevenueAnalysisData {
  key: string
  label: string
  amount: number
  count: number
  refundAmount: number
  refundCount: number
}

export interface RevenueAnalysisResult {
  data: RevenueAnalysisData[]
  totalAmount: number
  totalRefundAmount: number
  totalCount: number
  totalRefundCount: number
  groupBy: string
  interval: string
}

export type GroupByType = 'date' | 'size' | 'duration' | 'paymentStatus'
export type IntervalType = 'day' | 'week' | 'month' | 'year'

export interface UserStats {
  todayRegister: number
  weekRegister: number
  monthRegister: number
  totalActive: number
}

export interface GridUsageStats {
  total: number
  occupied: number
  available: number
  maintenance?: number
  usageRate: number
}
