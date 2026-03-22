export interface StorageGrid {
  id: number
  gridNo: string
  size: '大' | '中' | '小'
  location: string
  status: 0 | 1 | 2
  rentPrice: number
  currentUserId?: number
  startTime?: string
  endTime?: string
  createTime: string
}

export interface GridPrice {
  size: string
  pricePerDay: number
  pricePerWeek?: number
  pricePerMonth: number
}

export interface GridQueryParams {
  page?: number
  pageSize?: number
  size?: string
  status?: number
  location?: string
}

export interface GridStatus {
  gridId: number
  isOpen: boolean
  lastOpenTime?: string
  errorCode?: string
}
