import { describe, it, expect, vi, beforeEach } from 'vitest'
import { fetchDashboardOverview } from '@/api/dashboard'
import apiClient from '@/api/client'

vi.mock('@/api/client', () => ({
  default: {
    get: vi.fn()
  }
}))

describe('AdminDashboardRevenue (ADMU-08 / AU3)', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('excludes CANCELLED orders from totalRevenue even when paymentStatus is PAID', async () => {
    vi.mocked(apiClient.get).mockImplementation(async (url: string) => {
      if (url.startsWith('/products')) {
        return {
          data: {
            data: {
              content: [],
              totalElements: 0,
              totalPages: 1
            }
          }
        } as any
      }
      if (url.startsWith('/orders')) {
        return {
          data: {
            data: {
              content: [
                {
                  id: 1,
                  orderCode: 'ORD-001',
                  orderStatus: 'DELIVERED',
                  paymentStatus: 'PAID',
                  totalAmount: 10_000_000,
                  finalAmount: 10_000_000
                },
                {
                  id: 2,
                  orderCode: 'ORD-002',
                  orderStatus: 'CANCELLED',
                  paymentStatus: 'PAID',
                  totalAmount: 5_000_000,
                  finalAmount: 5_000_000
                }
              ],
              totalElements: 2,
              totalPages: 1
            }
          }
        } as any
      }
      return { data: { data: null } } as any
    })

    const overview = await fetchDashboardOverview()
    expect(overview.metrics.totalRevenue).toBe(10_000_000)
  })
})
