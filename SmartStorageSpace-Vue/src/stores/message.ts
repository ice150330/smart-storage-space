import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Message, MessageQueryParams } from '@/types/message'
import { 
  getMessageList as getMessageListApi, 
  markAsRead as markAsReadApi,
  markAllAsRead as markAllAsReadApi,
  deleteMessage as deleteMessageApi,
  getUnreadCount as getUnreadCountApi
} from '@/api/message'

export const useMessageStore = defineStore('message', () => {
  const messageList = ref<Message[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)

  const hasUnread = computed(() => unreadCount.value > 0)

  async function fetchMessageList(params?: MessageQueryParams) {
    loading.value = true
    try {
      const res = await getMessageListApi(params)
      messageList.value = res.data.list
    } finally {
      loading.value = false
    }
  }

  async function fetchUnreadCount() {
    try {
      const res = await getUnreadCountApi()
      unreadCount.value = res.data.count
    } catch {
      unreadCount.value = 0
    }
  }

  async function markRead(messageId: number) {
    try {
      await markAsReadApi(messageId)
      const msg = messageList.value.find(m => m.id === messageId)
      if (msg) {
        msg.readStatus = true
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
    } catch {
    }
  }

  async function markAllRead() {
    try {
      await markAllAsReadApi()
      messageList.value.forEach(m => m.readStatus = true)
      unreadCount.value = 0
    } catch {
    }
  }

  async function deleteMessageAction(messageId: number) {
    try {
      await deleteMessageApi(messageId)
      const index = messageList.value.findIndex(m => m.id === messageId)
      if (index > -1) {
        if (!messageList.value[index].readStatus) {
          unreadCount.value = Math.max(0, unreadCount.value - 1)
        }
        messageList.value.splice(index, 1)
      }
    } catch {
    }
  }

  return {
    messageList,
    unreadCount,
    loading,
    hasUnread,
    fetchMessageList,
    fetchUnreadCount,
    markRead,
    markAllRead,
    deleteMessageAction
  }
})
