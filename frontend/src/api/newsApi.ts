import { apiClient } from './client'
import type { ApiResponse, PageResponse } from '@/types'

export interface TechNewsItem {
  id: number
  title: string
  slug: string
  summary: string
  thumbnailUrl?: string | null
  sourceName: string
  sourceUrl: string
  categoryTag: string
  publishedAt: string
  isPublished?: boolean
  viewCount: number
}

export interface TechNewsDetail extends TechNewsItem {
  contentHtml: string
  relatedNews: TechNewsItem[]
}

export const newsApi = {
  getNews: (params?: { categoryTag?: string; keyword?: string; page?: number; size?: number }): Promise<ApiResponse<PageResponse<TechNewsItem>>> =>
    apiClient.get('/news', { params }),

  getFeatured: (): Promise<ApiResponse<TechNewsItem[]>> =>
    apiClient.get('/news/featured'),

  getCategories: (): Promise<ApiResponse<string[]>> =>
    apiClient.get('/news/categories'),

  getBySlug: (slug: string): Promise<ApiResponse<TechNewsDetail>> =>
    apiClient.get(`/news/${slug}`)
}
