import { beforeEach, describe, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import CartView from '../CartView.vue'
import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'

vi.mock('@/api/vietnamAddressApi', () => ({
  vietnamAddressApi: { getProvinces: vi.fn().mockResolvedValue([]) }
}))
vi.mock('@/api/authApi', () => ({
  authApi: { getAddresses: vi.fn().mockResolvedValue({ success: true, data: [] }) }
}))
vi.mock('@/api/orderApi', () => ({ orderApi: { checkout: vi.fn() } }))
vi.mock('@/api/behaviorApi', () => ({ behaviorApi: { track: vi.fn() } }))
vi.mock('vue-sonner', () => ({
  toast: { success: vi.fn(), error: vi.fn(), warning: vi.fn() }
}))

describe('POINT module baseline tests (PT-10 / PT3)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('PT-10 (PT3): auto-clamps pointsToUse when cart total drops', async () => {
    const auth = useAuthStore()
    const cart = useCartStore()
    auth.token = 'fixture'
    auth.user = {
      id: 1, fullName: 'Point User', email: 'qa@example.com',
      rewardPoints: 500000, role: 'USER', status: 'ACTIVE'
    } as any
    vi.spyOn(cart, 'fetchCart').mockResolvedValue()
    cart.items = [{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 10000000, stock: 5, quantity: 2, subTotal: 20000000, thumbnailUrl: ''
    }] as any

    const wrapper = mount(CartView, {
      global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
    })
    await flushPromises()

    const maxBtn = wrapper.findAll('button').find(b => b.text().includes('Dùng tối đa'))!
    await maxBtn.trigger('click')
    const pointsInput = wrapper.find('input[aria-label="Số điểm sử dụng"]')
    expect((pointsInput.element as HTMLInputElement).value).toBe('200000')

    // Cart total drops to 10,000,000 VND -> maxUsablePoints becomes 100,000
    cart.items = [{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 10000000, stock: 5, quantity: 1, subTotal: 10000000, thumbnailUrl: ''
    }] as any
    await flushPromises()

    expect((pointsInput.element as HTMLInputElement).value).toBe('100000')
  })
})
