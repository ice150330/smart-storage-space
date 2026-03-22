import request from './index'
import type { PaymentRecord, PaymentParams, PayResult } from '@/types/payment'

export function createPayment(data: PaymentParams) {
  return request<PayResult>({
    url: '/payments',
    method: 'POST',
    data
  })
}

export function getPaymentStatus(paymentNo: string) {
  return request<{ status: number; payment: PaymentRecord }>({
    url: `/payments/${paymentNo}/status`,
    method: 'GET'
  })
}

export function getPaymentList(params?: { orderId?: number; type?: string }) {
  return request<{ list: PaymentRecord[]; total: number }>({
    url: '/payments',
    method: 'GET',
    params
  })
}

export function getPaymentDetail(paymentId: number) {
  return request<{ payment: PaymentRecord }>({
    url: `/payments/${paymentId}`,
    method: 'GET'
  })
}

export function applyRefund(data: { orderId: number; reason: string }) {
  return request({
    url: '/payments/refund',
    method: 'POST',
    data
  })
}
