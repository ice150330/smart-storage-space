export interface Order {
  id: number
  orderNo: string
  userId: number
  gridId: number
  size: string
  duration: number
  totalAmount: number
  paymentStatus: 0 | 1
  orderStatus: '待支付' | '已支付' | '使用中' | '已完成' | '已退订'
  startTime: string
  endTime: string
  refundAmount?: number
  refundTime?: string
  createTime: string
  updateTime: string
}

export interface CreateOrderParams {
  gridId: number
  size: string
  duration: number
}

export interface OrderQueryParams {
  page?: number
  pageSize?: number
  orderStatus?: string
  paymentStatus?: number
  startTime?: string
  endTime?: string
}
