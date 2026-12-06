import { defineStore } from 'pinia'
import { ref } from 'vue'
import { notificationApi, type UserNotification } from '@/api/notificationApi'

export const useNotificationStore = defineStore('notification', () => {
  const items = ref<UserNotification[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)
  let pollTimer: number | null = null

  const fetchUnreadCount = async () => {
    try {
      const res = await notificationApi.getUnreadCount()
      if (res.success && res.data) {
        unreadCount.value = res.data.unreadCount || 0
      }
    } catch {
      // Ignore silent polling errors
    }
  }

  const fetchNotifications = async () => {
    loading.value = true
    try {
      const [listRes, countRes] = await Promise.all([
        notificationApi.getNotifications(0, 15),
        notificationApi.getUnreadCount()
      ])
      if (listRes.success && listRes.data) {
        items.value = listRes.data.content || []
      }
      if (countRes.success && countRes.data) {
        unreadCount.value = countRes.data.unreadCount || 0
      }
    } catch {
      // Ignore
    } finally {
      loading.value = false
    }
  }

  const markAsRead = async (id: number) => {
    const target = items.value.find(i => i.id === id)
    if (target && target.isRead) return
    try {
      await notificationApi.markAsRead(id)
      if (target) target.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch {
      // Ignore
    }
  }

  const markAllAsRead = async () => {
    try {
      await notificationApi.markAllAsRead()
      items.value.forEach(i => { i.isRead = true })
      unreadCount.value = 0
    } catch {
      // Ignore
    }
  }

  const startPolling = () => {
    stopPolling()
    void fetchUnreadCount()
    if (typeof window !== 'undefined') {
      pollTimer = window.setInterval(() => {
        void fetchUnreadCount()
      }, 20000)
    }
  }

  const stopPolling = () => {
    if (pollTimer !== null && typeof window !== 'undefined') {
      window.clearInterval(pollTimer)
      pollTimer = null
    }
  }

  const reset = () => {
    stopPolling()
    items.value = []
    unreadCount.value = 0
  }

  return {
    items,
    unreadCount,
    loading,
    fetchUnreadCount,
    fetchNotifications,
    markAsRead,
    markAllAsRead,
    startPolling,
    stopPolling,
    reset
  }
})
