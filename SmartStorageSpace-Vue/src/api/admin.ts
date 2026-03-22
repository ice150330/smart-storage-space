import request from './index'
import type { SystemStats, RevenueData, RevenueAnalysisResult, UserStats, GridUsageStats, GroupByType, IntervalType } from '@/types/admin'
import type { User } from '@/types/user'

export function getSystemStats() {
  return request<SystemStats>({
    url: '/admin/system/stats',
    method: 'GET'
  })
}

export function getRevenueData(params: { startDate: string; endDate: string }) {
  return request<{ data: RevenueData[] }>({
    url: '/admin/system/revenue',
    method: 'GET',
    params
  })
}

export function getRevenueAnalysis(params: {
  groupBy?: GroupByType
  interval?: IntervalType
  startDate?: string
  endDate?: string
}) {
  return request<RevenueAnalysisResult>({
    url: '/admin/system/revenue/analysis',
    method: 'GET',
    params
  })
}

export function getUserStats(params?: { startDate?: string; endDate?: string }) {
  return request<{ stats: UserStats }>({
    url: '/admin/system/users/stats',
    method: 'GET',
    params
  })
}

export function getGridUsageStats() {
  return request<{ usage: GridUsageStats }>({
    url: '/admin/system/grids/usage',
    method: 'GET'
  })
}

export function createUser(userData: Partial<User>) {
  return request<User>({
    url: '/admin/users',
    method: 'POST',
    data: userData
  })
}
