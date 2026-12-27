import { beforeEach, describe, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { toast } from 'vue-sonner'
import CartView from '../CartView.vue'
import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'
import { orderApi } from '@/api/orderApi'

vi.mock('@/api/vietnamAddressApi', () => ({
  vietnamAddressApi: { getProvinces: vi.fn().mockResolvedValue([]) }
}))
vi.mock('@/api/authApi', () => ({
  authApi: {
    getAddresses: vi.fn().mockResolvedValue({
      success: true,
      data: [{
        id: 1, isDefault: true, recipientName: 'Nguyen An',
        phone: '0912345678', province: 'HCM', district: 'Q1', ward: 'BN',
        addressDetail: '1 Le Loi', fullAddress: '1 Le Loi, BN, Q1, HCM'
      }]
    })
  }
}))
vi.mock('@/api/orderApi', () => ({ orderApi: { checkout: vi.fn() } }))
vi.mock('@/api/behaviorApi', () => ({ behaviorApi: { track: vi.fn() } }))
vi.mock('vue-sonner', () => ({
  toast: { success: vi.fn(), error: vi.fn(), warning: vi.fn() }
}))

function mountReadyCart() {
  const auth = useAuthStore()
  const cart = useCartStore()
  auth.token = 'fixture'
  auth.user = { id: 1, fullName: 'Nguyen An', email: 'qa@example.com', phone: '0912345678', role: 'USER', status: 'ACTIVE' } as any
  vi.spyOn(cart, 'fetchCart').mockResolvedValue()
  cart.items = [{
    id: 1, variantId: 10, productId: 100, productName: 'Laptop Pro', variantName: '16GB',
    sku: 'LP-16', price: 10000000, stock: 5, quantity: 1, subTotal: 10000000, thumbnailUrl: ''
  }] as any
  return mount(CartView, {
    global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
  })
}

describe('CHECKOUT module baseline tests (K2, K3, CHK-12)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('CHK-04 (K2): blocks invalid phone format before calling checkout API', async () => {
    const wrapper = mountReadyCart()
    await flushPromises()
    await wrapper.find('input[type="tel"]').setValue('123')
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(orderApi.checkout).not.toHaveBeenCalled()
    expect(toast.error).toHaveBeenCalled()
  })

  it('CHK-11 (K3): prevents duplicate checkout submissions while pending', async () => {
    let resolveCheckout!: (value: any) => void
    vi.mocked(orderApi.checkout).mockReturnValueOnce(new Promise(resolve => { resolveCheckout = resolve }))
    const wrapper = mountReadyCart()
    await flushPromises()

    const form = wrapper.find('form')
    await form.trigger('submit')
    await form.trigger('submit')
    expect(orderApi.checkout).toHaveBeenCalledTimes(1)

    resolveCheckout({
      success: true,
      data: {
        id: 1, orderCode: 'ORD123', recipientName: 'Nguyen An',
        shippingAddress: '1 Le Loi', finalAmount: 10000000, paymentMethod: 'COD', items: []
      }
    })
    await flushPromises()
  })

  it('CHK-12: shows order confirmation modal on successful COD checkout', async () => {
    vi.mocked(orderApi.checkout).mockResolvedValueOnce({
      success: true,
      data: {
        id: 1, orderCode: 'ORD999', recipientName: 'Nguyen An',
        shippingAddress: '1 Le Loi, BN, Q1, HCM', finalAmount: 10000000, paymentMethod: 'COD', items: []
      }
    } as any)
    const wrapper = mountReadyCart()
    await flushPromises()
    await wrapper.find('form').trigger('submit')
    await flushPromises()

    expect(wrapper.text()).toContain('ORD999')
  })
})
