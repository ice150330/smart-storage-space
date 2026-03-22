import request from './index'
import type { Message, MessageQueryParams, MessageTemplate } from '@/types/message'

export function getMessageList(params?: MessageQueryParams) {
  return request<{ list: Message[]; total: number }>({
    url: '/messages',
    method: 'GET',
    params
  })
}

export function getUnreadCount() {
  return request<{ count: number }>({
    url: '/messages/unread-count',
    method: 'GET'
  })
}

export function markAsRead(messageId: number) {
  return request({
    url: `/messages/${messageId}/read`,
    method: 'PUT'
  })
}

export function markAllAsRead() {
  return request({
    url: '/messages/read-all',
    method: 'PUT'
  })
}

export function deleteMessage(messageId: number) {
  return request({
    url: `/messages/${messageId}`,
    method: 'DELETE'
  })
}

export function sendMessage(data: { userIds?: number[]; type: string; title: string; content: string }) {
  return request({
    url: '/messages/send',
    method: 'POST',
    data
  })
}

export function getMessageTemplates() {
  return request<{ templates: MessageTemplate[] }>({
    url: '/messages/templates',
    method: 'GET'
  })
}

export function createMessageTemplate(data: { name: string; type: string; title: string; content: string }) {
  return request({
    url: '/messages/templates',
    method: 'POST',
    data
  })
}

export function getMessageHistory(params: { userId?: number; type?: string; startTime?: string; endTime?: string; page?: number; pageSize?: number }) {
  return request<{ list: Message[]; total: number }>({
    url: '/messages/history',
    method: 'GET',
    params
  })
}

export function getMessageStats() {
  return request<{ total: number; system: number; expire: number; overdue: number }>({
    url: '/messages/stats',
    method: 'GET'
  })
}
