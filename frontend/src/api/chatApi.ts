import { apiClient } from './client'
import type { ApiResponse } from '@/types'

export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
}

export interface ChatProductCard {
  id: number
  name: string
  slug: string
  brandName?: string
  categoryName?: string
  minPrice?: number
  originalPrice?: number
  totalStock: number
  inStock: boolean
  thumbnailUrl?: string
}

export interface ChatResponseData {
  reply: string
  products: ChatProductCard[]
  mode: 'rag' | 'fallback'
}

export const chatApi = {
  sendMessage(message: string, history: ChatMessage[] = []): Promise<ApiResponse<ChatResponseData>> {
    return apiClient.post('/chat', {
      message,
      history: history.slice(-8)
    })
  }
}
