import request from './index'
import type { Order, CreateOrderParams, OrderQueryParams } from '@/types/order'

export function createOrder(data: CreateOrderParams) {
  return request<{ order: Order }>({
    url: '/orders',
    method: 'POST',
    data
  })
}

export function getOrderList(params?: OrderQueryParams) {
  return request<{ list: Order[]; total: number }>({
    url: '/orders',
    method: 'GET',
    params
  })
}

export function getOrderDetail(orderId: number) {
  return request<{ order: Order }>({
    url: `/orders/${orderId}`,
    method: 'GET'
  })
}

export function renewOrder(data: { orderId: number; duration: number }) {
  return request<{ order: Order }>({
    url: `/orders/${data.orderId}/renew`,
    method: 'POST',
    data: { duration: data.duration }
  })
}

export function cancelOrder(data: { orderId: number }) {
  return request({
    url: `/orders/${data.orderId}/cancel`,
    method: 'POST'
  })
}

export function getAllOrders(params?: OrderQueryParams) {
  return request<{ list: Order[]; total: number }>({
    url: '/orders/all',
    method: 'GET',
    params
  })
}

export function updateOrderStatus(orderId: number, status: number) {
  return request({
    url: `/orders/${orderId}/status`,
    method: 'PUT',
    data: { status }
  })
}
