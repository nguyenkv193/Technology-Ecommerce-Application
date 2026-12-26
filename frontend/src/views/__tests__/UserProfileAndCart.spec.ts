import { beforeEach, afterEach, describe, expect, it, vi } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ProfileView from '../ProfileView.vue'
import CartView from '../CartView.vue'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { authApi } from '@/api/authApi'
import { apiClient } from '@/api/client'
import { vietnamAddressApi } from '@/api/vietnamAddressApi'

vi.mock('@/api/vietnamAddressApi', () => ({
  vietnamAddressApi: {
    getProvinces: vi.fn().mockResolvedValue([]),
    getDistrictsByProvince: vi.fn().mockResolvedValue([]),
    getWardsByDistrict: vi.fn().mockResolvedValue([])
  }
}))
vi.mock('@/api/orderApi', () => ({ orderApi: { checkout: vi.fn() } }))
vi.mock('@/api/behaviorApi', () => ({ behaviorApi: { track: vi.fn() } }))
vi.mock('vue-sonner', () => ({ toast: { success: vi.fn(), error: vi.fn(), warning: vi.fn() } }))

describe('USER module baseline tests (U1, U2, U5)', () => {
  beforeEach(() => {
    localStorage.clear()
    setActivePinia(createPinia())
    vi.clearAllMocks()
    vi.mocked(vietnamAddressApi.getProvinces).mockResolvedValue([])
    vi.mocked(vietnamAddressApi.getDistrictsByProvince).mockResolvedValue([])
    vi.mocked(vietnamAddressApi.getWardsByDistrict).mockResolvedValue([])
  })

  afterEach(() => {
    localStorage.clear()
  })

  it('USR-09 (U1): wrong current password 401 on /users/change-password must not log out user', async () => {
    localStorage.setItem('techstore_access_token', 'fixture-access')
    localStorage.setItem('techstore_refresh_token', 'fixture-refresh')
    localStorage.setItem('techstore_user', JSON.stringify({ id: 1, fullName: 'QA', email: 'qa@example.com', role: 'USER', status: 'ACTIVE' }))
    const auth = useAuthStore()
    expect(auth.isAuthenticated).toBe(true)

    await expect(apiClient.post('/users/change-password', {
      currentPassword: 'wrong',
      newPassword: 'NewPassword123'
    }, {
      adapter: async () => Promise.reject({
        config: { url: '/users/change-password' },
        response: { status: 401, data: { message: 'Mật khẩu hiện tại không chính xác' } }
      })
    })).rejects.toThrow('Mật khẩu hiện tại không chính xác')

    expect.soft(auth.isAuthenticated).toBe(true)
    expect.soft(auth.user).not.toBeNull()
    expect.soft(localStorage.getItem('techstore_access_token')).toBe('fixture-access')
    expect.soft(localStorage.getItem('techstore_refresh_token')).toBe('fixture-refresh')
  })

  it('USR-06 (U2): clearing phone in ProfileView sends empty string instead of undefined', async () => {
    const auth = useAuthStore()
    auth.token = 'fixture'
    auth.user = { id: 1, fullName: 'Nguyen An', email: 'qa@example.com', phone: '0912345678', role: 'USER', status: 'ACTIVE' } as any
    vi.spyOn(authApi, 'getAddresses').mockResolvedValue({ success: true, data: [] } as any)
    vi.spyOn(authApi, 'getPointsHistory').mockResolvedValue({ success: true, data: [] } as any)
    const updateSpy = vi.spyOn(authApi, 'updateProfile').mockResolvedValue({
      success: true,
      data: { ...auth.user, phone: null }
    } as any)

    const wrapper = mount(ProfileView)
    await flushPromises()
    await wrapper.find('#phone').setValue('')
    await wrapper.find('[data-testid="profile-form"]').trigger('submit')
    await flushPromises()

    expect(updateSpy).toHaveBeenCalledWith({ fullName: 'Nguyen An', phone: '' })
  })

  it('USR-24 (U5): CartView prefills user.phone when switching to a new shipping address', async () => {
    const auth = useAuthStore()
    const cart = useCartStore()
    auth.token = 'fixture'
    auth.user = { id: 1, fullName: 'Quynh Test', email: 'qa@example.com', phone: '0912345678', role: 'USER', status: 'ACTIVE' } as any
    vi.spyOn(cart, 'fetchCart').mockResolvedValue()
    cart.items = [{
      id: 1, variantId: 10, productId: 100, productName: 'Laptop', variantName: '16GB',
      sku: 'LP-16', price: 20000000, quantity: 1, subTotal: 20000000, thumbnailUrl: 'img.png'
    }] as any
    vi.spyOn(authApi, 'getAddresses').mockResolvedValue({
      success: true,
      data: [{
        id: 1, recipientName: 'Old Recipient', phone: '0900000000',
        province: 'HCM', district: 'Q1', ward: 'BN', addressDetail: '1 Le Loi',
        fullAddress: '1 Le Loi, BN, Q1, HCM', isDefault: true
      }]
    } as any)

    const wrapper = mount(CartView, {
      global: { stubs: { routerLink: { template: '<a><slot /></a>' } } }
    })
    await flushPromises()

    const newAddrOption = wrapper.findAll('label').find(l => l.text().includes('Giao đến địa chỉ mới khác'))
    expect(newAddrOption).toBeDefined()
    await newAddrOption!.trigger('click')
    await flushPromises()

    const phoneInput = wrapper.find('input[type="tel"]')
    expect(phoneInput.exists()).toBe(true)
    expect((phoneInput.element as HTMLInputElement).value).toBe('0912345678')
  })
})
