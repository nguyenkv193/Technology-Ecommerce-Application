import { apiClient } from './client'
import type { ApiResponse, PageResponse } from '@/types'

export interface UserNotification {
  id: number
  title: string
  message: string
  type: string
  referenceId?: number | null
  linkUrl?: string | null
  isRead: boolean
  createdAt: string
}

export const notificationApi = {
  getNotifications: (page = 0, size = 15): Promise<ApiResponse<PageResponse<UserNotification>>> =>
    apiClient.get('/notifications', { params: { page, size } }),

  getUnreadCount: (): Promise<ApiResponse<{ unreadCount: number }>> =>
    apiClient.get('/notifications/unread-count'),

  markAsRead: (id: number): Promise<ApiResponse<UserNotification>> =>
    apiClient.patch(`/notifications/${id}/read`),

  markAllAsRead: (): Promise<ApiResponse<{ updated: number }>> =>
    apiClient.patch('/notifications/read-all')
}
