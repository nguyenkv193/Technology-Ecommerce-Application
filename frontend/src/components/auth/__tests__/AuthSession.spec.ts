import { beforeEach, afterEach, expect, it, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import AuthModal from '../AuthModal.vue'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { useWishlistStore } from '@/stores/wishlist'
import { apiClient } from '@/api/client'

vi.mock('vue-sonner', () => ({ toast: { success: vi.fn(), error: vi.fn(), warning: vi.fn() } }))

beforeEach(() => {
  localStorage.clear()
  setActivePinia(createPinia())
})

afterEach(() => {
  vi.restoreAllMocks()
  localStorage.clear()
})

it.each([false, true])('LOG-09 handles pending action, cancelled=%s', async cancelled => {
  const auth = useAuthStore()
  const action = vi.fn()
  auth.openLoginModal(action)
  const wrapper = mount(AuthModal, { global: { stubs: { teleport: true } } })
  try {
    if (cancelled) {
      await wrapper.get('button[title^="Đóng"]').trigger('click')
      auth.openLoginModal()
      await wrapper.vm.$nextTick()
    }
    vi.spyOn(auth, 'login').mockResolvedValue({
      success: true, message: 'ok', timestamp: new Date().toISOString(), data: {
        accessToken: 'fixture', refreshToken: 'fixture', tokenType: 'Bearer', expiresIn: 300,
        user: { id: 1, fullName: 'Fixture', email: 'qa@example.com', role: 'USER', status: 'ACTIVE' }
      }
    })
    vi.spyOn(useCartStore(), 'fetchCart').mockResolvedValue(undefined)
    vi.spyOn(useWishlistStore(), 'fetchWishlist').mockResolvedValue(undefined)
    await wrapper.get('input[type=email]').setValue('qa@example.com')
    await wrapper.get('input[type=password]').setValue('fixture-only')
    await wrapper.get('input[type=checkbox]').setValue(true)
    await wrapper.get('form').trigger('submit')
    await vi.waitFor(() => expect(auth.isAuthModalOpen).toBe(false))
    expect(action).toHaveBeenCalledTimes(cancelled ? 0 : 1)
    expect(auth.onAuthSuccess).toBeNull()
  } finally {
    wrapper.unmount()
  }
})

it('SES-05 clears active Pinia and local session on private API 401', async () => {
  localStorage.setItem('techstore_access_token', 'fixture')
  localStorage.setItem('techstore_refresh_token', 'fixture')
  localStorage.setItem('techstore_user', JSON.stringify({ id: 1 }))
  const auth = useAuthStore()
  expect(auth.isAuthenticated).toBe(true)
  await expect(apiClient.get('/orders', {
    adapter: async () => Promise.reject({ response: { status: 401, data: { message: 'expired' } } })
  })).rejects.toThrow('expired')
  expect.soft(localStorage.getItem('techstore_refresh_token')).toBeNull()
  expect.soft(auth.isAuthenticated).toBe(false)
  expect.soft(auth.user).toBeNull()
})

it('SES-06 preserves tokens and allows retry on transient network outage', async () => {
  localStorage.setItem('techstore_access_token', 'fixture')
  localStorage.setItem('techstore_refresh_token', 'fixture-refresh')
  localStorage.setItem('techstore_user', JSON.stringify({ id: 1, fullName: 'Fixture', email: 'qa@example.com', role: 'USER', status: 'ACTIVE' }))
  const auth = useAuthStore()

  const origAdapter = apiClient.defaults.adapter
  apiClient.defaults.adapter = async () => Promise.reject(new Error('Network Error'))
  try {
    await auth.fetchProfile()
    expect(localStorage.getItem('techstore_access_token')).toBe('fixture')
    expect(localStorage.getItem('techstore_refresh_token')).toBe('fixture-refresh')
    expect(auth.token).toBe('fixture')
    expect(auth.user).toBeNull()
    expect(auth.sessionError).toBeTruthy()

    const user = { id: 1, fullName: 'Fixture', email: 'qa@example.com', role: 'USER', status: 'ACTIVE' }
    apiClient.defaults.adapter = async (config) => ({
      data: { success: true, message: 'ok', data: user },
      status: 200,
      statusText: 'OK',
      headers: {},
      config
    })
    await auth.fetchProfile()
    expect(auth.user).toEqual(user)
    expect(auth.sessionError).toBeNull()
  } finally {
    apiClient.defaults.adapter = origAdapter
  }
})
