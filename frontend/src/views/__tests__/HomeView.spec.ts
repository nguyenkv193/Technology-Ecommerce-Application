import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import HomeView from '../HomeView.vue'
import { createPinia, setActivePinia } from 'pinia'
import { catalogApi } from '@/api/catalogApi'
import { recommendationApi } from '@/api/recommendationApi'

vi.mock('@/api/catalogApi', () => ({
  catalogApi: {
    getBestSellers: vi.fn()
  }
}))

vi.mock('@/api/recommendationApi', () => ({
  recommendationApi: {
    getPersonalized: vi.fn()
  }
}))

describe('HomeView.vue', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()

    vi.mocked(catalogApi.getBestSellers).mockResolvedValue({
      success: true,
      message: 'OK',
      data: [
        { id: 1, name: 'iPhone 16 Pro', minPrice: 28000000, slug: 'ip16', description: 'Desc' }
      ]
    })

    vi.mocked(recommendationApi.getPersonalized).mockResolvedValue({
      success: true,
      message: 'OK',
      data: {
        recommendations: [
          {
            product: { id: 2, name: 'MacBook Air M3', minPrice: 27000000, slug: 'mba-m3', description: 'Desc' },
            reason: 'Phù hợp với nhu cầu thiết kế',
            score: 0.95
          }
        ]
      } as any
    })
  })

  it('renders hero image banner slider with navigation controls', () => {
    const wrapper = mount(HomeView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          FeaturedCategoriesGrid: true,
          RecommendationCarousel: true,
          ProductCard: true
        }
      }
    })

    expect(wrapper.text()).toContain('MacBook Pro')
    expect(wrapper.find('button[aria-label="Slide trước"]').exists()).toBe(true)
    expect(wrapper.find('button[aria-label="Slide tiếp theo"]').exists()).toBe(true)
  })

  it('fetches best sellers and personalized products on mount', async () => {
    const wrapper = mount(HomeView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          FeaturedCategoriesGrid: true,
          RecommendationCarousel: true,
          ProductCard: true
        }
      }
    })
    await flushPromises()

    expect(catalogApi.getBestSellers).toHaveBeenCalledWith(10)
    expect(recommendationApi.getPersonalized).toHaveBeenCalledWith(10)
  })

  it('renders enterprise brand promises and service guarantees', () => {
    const wrapper = mount(HomeView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          FeaturedCategoriesGrid: true,
          RecommendationCarousel: true,
          ProductCard: true
        }
      }
    })

    expect(wrapper.text()).toContain('100% Chính Hãng')
    expect(wrapper.text()).toContain('Giao Hỏa Tốc 2H')
    expect(wrapper.text()).toContain('Bảo Hành 12 Tháng')
    expect(wrapper.text()).toContain('Đổi Mới 30 Ngày')
  })
})
