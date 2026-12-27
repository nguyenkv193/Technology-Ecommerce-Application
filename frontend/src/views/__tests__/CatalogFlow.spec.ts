import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import CatalogView from '../CatalogView.vue'
import ProductDetailView from '../ProductDetailView.vue'
import { catalogApi } from '@/api/catalogApi'
import { recommendationApi } from '@/api/recommendationApi'

const mockRouterReplace = vi.fn()
const mockRouterPush = vi.fn()
let mockRoute: any = { query: {}, params: { id: '1' } }

vi.mock('vue-router', () => ({
  useRoute: () => mockRoute,
  useRouter: () => ({
    push: mockRouterPush,
    replace: mockRouterReplace
  })
}))

vi.mock('@/api/catalogApi', () => ({
  catalogApi: {
    getCategories: vi.fn(),
    getBrands: vi.fn(),
    getProducts: vi.fn(),
    getProductById: vi.fn(),
    getProductStorefront: vi.fn(),
    getReviews: vi.fn(),
    getReviewSummary: vi.fn(),
    getReviewEligibility: vi.fn(),
    submitReview: vi.fn()
  }
}))

vi.mock('@/api/recommendationApi', () => ({
  recommendationApi: {
    getSimilar: vi.fn()
  }
}))

vi.mock('@/api/behaviorApi', () => ({
  behaviorApi: {
    track: vi.fn()
  }
}))

describe('CatalogFlow (CAT-07 / CAT-08)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    mockRoute = { query: {}, params: { id: '1' } }
  })

  it('CAT-07 (C3): syncs selected price filter into URL query so Back preserves filters', async () => {
    vi.mocked(catalogApi.getCategories).mockResolvedValue({ success: true, message: 'OK', data: [] })
    vi.mocked(catalogApi.getBrands).mockResolvedValue({ success: true, message: 'OK', data: [] })
    vi.mocked(catalogApi.getProducts).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { content: [], totalPages: 1, totalElements: 0 } as any
    })

    const wrapper = mount(CatalogView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          ProductCard: true
        }
      }
    })
    await flushPromises()

    const priceBtn = wrapper.findAll('button').find(b => b.text().includes('Dưới 15 triệu'))
    expect(priceBtn).toBeDefined()
    await priceBtn!.trigger('click')
    await flushPromises()

    expect(mockRouterReplace).toHaveBeenCalledWith(
      expect.objectContaining({
        query: expect.objectContaining({ maxPrice: '15000000' })
      })
    )
  })

  it('CAT-08: switching variant updates displayed price and out-of-stock state', async () => {
    vi.mocked(catalogApi.getProductById).mockResolvedValue({
      success: true,
      message: 'OK',
      data: {
        id: 1,
        name: 'Phone Pro Test',
        slug: 'phone-pro-test',
        description: 'Desc',
        brand: { id: 1, name: 'Apple' },
        category: { id: 1, name: 'Điện thoại' },
        minPrice: 20_000_000,
        images: [{ id: 1, url: 'https://example.com/p.png' }],
        attributes: [{ id: 1, name: 'Chip', value: 'A18' }],
        variants: [
          { id: 11, productId: 1, sku: 'P-128', name: '128GB', price: 20_000_000, stock: 5, status: 'ACTIVE' },
          { id: 12, productId: 1, sku: 'P-256', name: '256GB', price: 25_000_000, stock: 0, status: 'ACTIVE' }
        ]
      } as any
    })
    vi.mocked(catalogApi.getProductStorefront).mockResolvedValue({
      success: true,
      message: 'OK',
      data: {
        storySections: [],
        media: {},
        promotions: [],
        paymentOffers: [],
        bundleOffers: [],
        installmentPlans: [],
        tradeInOffers: [],
        cityAvailability: [],
        storePolicy: {},
        faqs: []
      } as any
    })
    vi.mocked(catalogApi.getReviews).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { content: [], totalPages: 0, totalElements: 0 } as any
    })
    vi.mocked(catalogApi.getReviewSummary).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { averageRating: 0, totalReviews: 0 } as any
    })
    vi.mocked(recommendationApi.getSimilar).mockResolvedValue({ success: true, message: 'OK', data: [] })

    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          Teleport: true
        }
      }
    })
    await flushPromises()

    expect(wrapper.text()).toContain('20.000.000')

    const variantBtn = wrapper.findAll('button').find(b => b.text().includes('256GB'))
    expect(variantBtn).toBeDefined()
    await variantBtn!.trigger('click')
    await flushPromises()

    expect(wrapper.text()).toContain('25.000.000')
    expect(wrapper.text()).toMatch(/Hết hàng|Tạm hết hàng/i)
  })
})
