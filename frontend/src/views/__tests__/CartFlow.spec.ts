import { beforeEach, describe, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { toast } from 'vue-sonner'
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

function mountCart(items: any[]) {
  const auth = useAuthStore()
  const cart = useCartStore()
  auth.token = 'fixture'
  vi.spyOn(cart, 'fetchCart').mockResolvedValue()
  cart.items = items
  return mount(CartView, {
    global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
  })
}

describe('CART module baseline tests (C1, C2, C4)', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('CART-06 (C1): clicking minus at quantity 1 removes item instead of sending quantity 0', async () => {
    const cart = useCartStore()
    const updateSpy = vi.spyOn(cart, 'updateQuantity').mockResolvedValue({} as any)
    const removeSpy = vi.spyOn(cart, 'removeItem').mockResolvedValue({} as any)
    const wrapper = mountCart([{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 10000000, stock: 5, quantity: 1, subTotal: 10000000, thumbnailUrl: ''
    }])

    const decBtn = wrapper.findAll('button').find(b => b.text() === '-')
    expect(decBtn).toBeDefined()
    await decBtn!.trigger('click')
    await flushPromises()

    expect(removeSpy).toHaveBeenCalledWith(1)
    expect(updateSpy).not.toHaveBeenCalled()
  })

  it('CART-08 (C2): disables plus button at stock limit and shows toast on update error', async () => {
    const cart = useCartStore()
    vi.spyOn(cart, 'updateQuantity').mockRejectedValueOnce(new Error('Số lượng yêu cầu vượt quá tồn kho'))
    const wrapper = mountCart([{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 10000000, stock: 2, quantity: 2, subTotal: 20000000, thumbnailUrl: ''
    }])

    const incBtn = wrapper.findAll('button').find(b => b.text() === '+')
    expect(incBtn).toBeDefined()
    expect((incBtn!.element as HTMLButtonElement).disabled).toBe(true)

    const decBtn = wrapper.findAll('button').find(b => b.text() === '-')
    await decBtn!.trigger('click')
    await flushPromises()
    expect(toast.error).toHaveBeenCalledWith('Số lượng yêu cầu vượt quá tồn kho')
  })

  it('CART-12 (C4): shows stock warning when stock is less than cart quantity', async () => {
    const wrapper = mountCart([{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 10000000, stock: 1, quantity: 3, subTotal: 30000000, thumbnailUrl: ''
    }])

    const warning = wrapper.find('[data-testid="cart-stock-warning"]')
    expect(warning.exists()).toBe(true)
  })
})
