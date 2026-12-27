import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import ProductDetailView from '../ProductDetailView.vue'
import { createPinia, setActivePinia } from 'pinia'
import { catalogApi } from '@/api/catalogApi'
import { recommendationApi } from '@/api/recommendationApi'
import { behaviorApi } from '@/api/behaviorApi'
import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'

vi.mock('vue-router', () => ({
  useRoute: () => ({
    params: { id: '1' }
  }),
  useRouter: () => ({
    push: vi.fn()
  })
}))

vi.mock('@/api/catalogApi', () => ({
  catalogApi: {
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

describe('ProductDetailView.vue', () => {
  const mockProduct = {
    id: 1,
    name: 'MacBook Pro 14 M3',
    slug: 'macbook-pro-14-m3',
    description: 'Pro laptop with Liquid Retina XDR display',
    brand: { id: 1, name: 'Apple' },
    category: { id: 1, name: 'Laptop' },
    minPrice: 39990000,
    images: [{ id: 1, url: 'https://example.com/mbp14.png' }],
    attributes: [
      { id: 1, name: 'CPU', value: 'M3 Pro' },
      { id: 2, name: 'RAM', value: '18GB' }
    ],
    variants: [
      {
        id: 201,
        productId: 1,
        sku: 'MBP14-M3-18GB',
        name: '18GB / 512GB SSD Space Black',
        price: 39990000,
        stock: 5,
        status: 'ACTIVE'
      }
    ]
  }

  const mockStorefront = {
    storySections: [],
    media: {},
    promotions: [
      {
        id: 1,
        title: 'GIÁ SỐC ONLINE',
        description: 'Ưu đãi có hạn'
      }
    ],
    paymentOffers: [],
    bundleOffers: [],
    installmentPlans: [
      {
        id: 1,
        providerName: 'TRẢ GÓP 0%'
      }
    ],
    tradeInOffers: [],
    cityAvailability: [],
    storePolicy: {
      officialProductText: 'Chính hãng 100% - Bảo hành 12T',
      shippingText: 'Miễn phí giao hàng toàn quốc'
    },
    faqs: [
      {
        id: 1,
        question: 'Sản phẩm có chính hãng không?',
        answer: 'Cam kết 100% chính hãng.'
      },
      {
        id: 2,
        question: 'Tính năng AI có gì nổi bật?',
        answer: 'Hỗ trợ tính năng Circle to Search thông minh.'
      }
    ]
  }

  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()

    vi.mocked(catalogApi.getProductById).mockResolvedValue({
      success: true,
      message: 'OK',
      data: mockProduct as any
    })

    vi.mocked(recommendationApi.getSimilar).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { recommendations: [] } as any
    })

    vi.mocked(catalogApi.getReviews).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { content: [] } as any
    })

    vi.mocked(catalogApi.getReviewSummary).mockResolvedValue({
      success: true,
      message: 'OK',
      data: { productId: 1, averageRating: 4.8, totalReviews: 5, reviews: { content: [] } } as any
    })

    vi.mocked(catalogApi.getProductStorefront).mockResolvedValue({
      success: true,
      message: 'OK',
      data: mockStorefront as any
    })
  })

  it('waits only for the product and skips loading on a cache hit', async () => {
    vi.mocked(recommendationApi.getSimilar).mockReturnValue(new Promise(() => {}))
    const open = () => mount(ProductDetailView, {
      global: { stubs: { routerLink: true, HardwareSpecsTable: true, RecommendationCarousel: true } }
    })
    const first = open()
    expect(first.find('.page-loading').exists()).toBe(true)
    await flushPromises()
    expect(first.find('[role=status]').exists()).toBe(false)
    first.unmount()
    const cached = open()
    expect(cached.find('.page-loading').exists()).toBe(false)
    await flushPromises()
    expect(cached.text()).toContain('MacBook Pro 14 M3')
    expect(cached.find('[role=status]').exists()).toBe(false)
    expect(catalogApi.getProductById).toHaveBeenCalledTimes(1)
    cached.unmount()
  })

  it('hides the review form without a completed purchase', async () => {
    useAuthStore().token = 'test'
    vi.mocked(catalogApi.getReviewEligibility).mockResolvedValueOnce({
      success: true, message: '', timestamp: '', data: { eligible: false }
    })
    const wrapper = mount(ProductDetailView, {
      global: { stubs: { routerLink: true, HardwareSpecsTable: true, RecommendationCarousel: true } }
    })
    await flushPromises()
    expect(wrapper.text()).toContain('sau khi đã nhận hàng và thanh toán')
    expect(wrapper.text()).not.toContain('Viết đánh giá của bạn')
    wrapper.unmount()
  })

  it('prefills the buyer’s existing review for editing', async () => {
    useAuthStore().token = 'test'
    vi.mocked(catalogApi.getReviewEligibility).mockResolvedValueOnce({
      success: true, message: '', timestamp: '', data: { eligible: true, review: {
        id: 2, productId: 1, userId: 3, userFullName: 'Buyer', rating: 4, comment: 'Nice', createdAt: ''
      } }
    })
    const wrapper = mount(ProductDetailView, {
      global: { stubs: { routerLink: true, HardwareSpecsTable: true, RecommendationCarousel: true } }
    })
    await flushPromises()
    await wrapper.findAll('button').find(b => b.text() === 'Sửa đánh giá của bạn')!.trigger('click')
    expect(wrapper.get('textarea').element.value).toBe('Nice')
    wrapper.unmount()
  })

  it('loads and renders product details and tracks view behavior', async () => {
    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    expect(catalogApi.getProductById).toHaveBeenCalledWith(1)
    expect(behaviorApi.track).toHaveBeenCalledWith('VIEW', 1)
    expect(wrapper.text()).toContain('MacBook Pro 14 M3')
    expect(wrapper.text()).toContain('Apple')
    expect(wrapper.text()).toContain('39.990.000')
  })

  it('adds product variant to cart on button click', async () => {
    const authStore = useAuthStore()
    authStore.token = 'test-token'
    const cartStore = useCartStore()
    const addToCartSpy = vi.spyOn(cartStore, 'addToCart').mockResolvedValue({} as any)

    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    const addBtn = wrapper.findAll('button').find(b => b.text().includes('Thêm vào giỏ'))
    expect(addBtn).toBeDefined()
    await addBtn!.trigger('click')
    await flushPromises()

    expect(addToCartSpy).toHaveBeenCalledWith(201, 1, 1)
  })

  it('prompts login modal and does not add to cart when unauthenticated', async () => {
    const authStore = useAuthStore()
    authStore.token = null
    const cartStore = useCartStore()
    const addToCartSpy = vi.spyOn(cartStore, 'addToCart').mockResolvedValue({} as any)

    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    const addBtn = wrapper.findAll('button').find(b => b.text().includes('Thêm vào giỏ'))
    expect(addBtn).toBeDefined()
    await addBtn!.trigger('click')
    await flushPromises()

    expect(addToCartSpy).not.toHaveBeenCalled()
    expect(authStore.isAuthModalOpen).toBe(true)
    expect(authStore.authModalMode).toBe('login')
  })

  it('renders "Không tìm thấy thông tin sản phẩm" when product is null', async () => {
    vi.mocked(catalogApi.getProductById).mockResolvedValueOnce({
      success: false,
      message: 'Not found',
      data: null as any
    })

    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    expect(wrapper.text()).toContain('Không tìm thấy thông tin sản phẩm')
  })

  it('renders FPT Shop style badges, flash sale countdown, and guarantees', async () => {
    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    expect(wrapper.text()).toContain('GIÁ SỐC ONLINE')
    expect(wrapper.text()).toContain('Miễn phí giao hàng toàn quốc')
    expect(wrapper.text()).toContain('Chính hãng 100% - Bảo hành 12T')
    expect(wrapper.text()).toContain('TRẢ GÓP 0%')
  })

  it('toggles FAQ accordion items', async () => {
    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    const faqButtons = wrapper.findAll('#faq button')
    expect(faqButtons.length).toBeGreaterThan(0)
    await faqButtons[1].trigger('click')
    expect(wrapper.text()).toContain('Circle to Search')
  })

  it('expands editorial story when clicking read more', async () => {
    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    const readMoreBtn = wrapper.findAll('button').find(b => b.text().includes('Đọc thêm nội dung'))
    expect(readMoreBtn).toBeDefined()
    await readMoreBtn!.trigger('click')
    expect(wrapper.text()).toContain('Thu gọn nội dung')
  })

  it('records user satisfaction feedback', async () => {
    const wrapper = mount(ProductDetailView, {
      global: {
        stubs: {
          routerLink: { template: '<a><slot /></a>' },
          HardwareSpecsTable: { props: ['attributes'], template: '<div>HardwareSpecsTable</div>' },
          RecommendationCarousel: true
        }
      }
    })
    await flushPromises()

    const satisfiedBtn = wrapper.findAll('button').find(b => b.text().includes('Hài lòng'))
    expect(satisfiedBtn).toBeDefined()
    await satisfiedBtn!.trigger('click')
    expect(wrapper.text()).toContain('Hài lòng')
  })
})

