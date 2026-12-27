import { describe, it, expect, beforeEach, vi } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import apiClient, { ADMIN_TOKEN_KEY } from '@/api/client'
import { useAdminAuthStore } from '@/stores/auth'

vi.mock('@/api/client', () => ({
  ADMIN_TOKEN_KEY: 'techstore_admin_token',
  default: {
    post: vi.fn(),
    get: vi.fn(),
    interceptors: {
      request: { use: vi.fn() },
      response: { use: vi.fn() }
    }
  }
}))

vi.mock('@/views/LoginView.vue', () => ({ default: { template: '<div>Login</div>' } }))
vi.mock('@/layouts/AdminLayout.vue', () => ({ default: { template: '<router-view />' } }))
vi.mock('@/views/DashboardView.vue', () => ({ default: { template: '<div>Dashboard</div>' } }))
vi.mock('@/views/NotFoundView.vue', () => ({ default: { template: '<div>Not Found</div>' } }))

async function loadRouter() {
  vi.resetModules()
  const mod = await import('../index')
  return mod.default
}

describe('admin router auth guard', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.clearAllMocks()
    window.history.replaceState({}, '', '/login')
  })

  it('ADM-03 verifies existing admin token and redirects /login to /', async () => {
    const adminUser = {
      id: 1,
      email: 'manager@example.com',
      fullName: 'Manager',
      role: 'ADMIN',
      status: 'ACTIVE'
    }
    localStorage.setItem(ADMIN_TOKEN_KEY, 'valid-admin-token')
    vi.mocked(apiClient.get).mockResolvedValueOnce({
      data: { success: true, data: adminUser }
    })

    const router = await loadRouter()
    await router.push('/login')
    await router.isReady()

    const authStore = useAdminAuthStore()
    expect(apiClient.get).toHaveBeenCalledWith('/users/profile')
    expect(router.currentRoute.value.path).toBe('/')
    expect(authStore.user).toEqual(adminUser)
  })

  it('stays on /login and clears token when profile verification fails with 401', async () => {
    localStorage.setItem(ADMIN_TOKEN_KEY, 'expired-admin-token')
    vi.mocked(apiClient.get).mockRejectedValueOnce({
      response: { status: 401 }
    })

    const router = await loadRouter()
    await router.push('/login')
    await router.isReady()

    const authStore = useAdminAuthStore()
    expect(apiClient.get).toHaveBeenCalledWith('/users/profile')
    expect(router.currentRoute.value.path).toBe('/login')
    expect(authStore.token).toBeNull()
    expect(localStorage.getItem(ADMIN_TOKEN_KEY)).toBeNull()
  })

  it('stays on /login without calling profile API for guests', async () => {
    const router = await loadRouter()
    await router.push('/login')
    await router.isReady()

    expect(apiClient.get).not.toHaveBeenCalled()
    expect(router.currentRoute.value.path).toBe('/login')
  })

  it('renders not-found route for authenticated admin visiting an unknown path', async () => {
    const adminUser = {
      id: 1,
      email: 'manager@example.com',
      fullName: 'Manager',
      role: 'ADMIN',
      status: 'ACTIVE'
    }
    localStorage.setItem(ADMIN_TOKEN_KEY, 'valid-admin-token')
    vi.mocked(apiClient.get).mockResolvedValueOnce({
      data: { success: true, data: adminUser }
    })

    const router = await loadRouter()
    await router.push('/unknown-admin-page')
    await router.isReady()

    expect(router.currentRoute.value.name).toBe('not-found')
    expect(router.currentRoute.value.path).toBe('/unknown-admin-page')
    expect(document.title).toBe('Không tìm thấy trang | TechStore Admin')
  })

  it('redirects unauthenticated guest visiting an unknown path to /login', async () => {
    const router = await loadRouter()
    await router.push('/unknown-admin-page')
    await router.isReady()

    expect(apiClient.get).not.toHaveBeenCalled()
    expect(router.currentRoute.value.path).toBe('/login')
  })
})
