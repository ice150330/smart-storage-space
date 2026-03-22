export interface PaymentRecord {
  id: number
  userId: number
  orderId: number
  paymentNo: string
  paymentMethod: '微信' | '支付宝'
  paymentAmount: number
  paymentStatus: number
  paymentTime?: string
  refundNo?: string
  refundAmount?: number
  refundTime?: string
}

export interface PaymentParams {
  orderId: number
  paymentMethod: '微信' | '支付宝'
}

export interface PayResult {
  paymentNo: string
  qrCodeUrl?: string
  payUrl?: string
}
