import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/authApi'
import { setUnauthorizedHandler } from '@/api/client'
import type { RegisterRequest, User } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('techstore_access_token') || null)
  const refreshToken = ref<string | null>(localStorage.getItem('techstore_refresh_token') || null)
  const user = ref<User | null>(JSON.parse(localStorage.getItem('techstore_user') || 'null'))
  const sessionError = ref<string | null>(null)

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  // Modal Control States
  const isAuthModalOpen = ref<boolean>(false)
  const authModalMode = ref<'login' | 'register'>('login')
  const isLogoutModalOpen = ref<boolean>(false)
  const onAuthSuccess = ref<(() => void) | null>(null)

  const openLoginModal = (callback?: () => void) => {
    authModalMode.value = 'login'
    isAuthModalOpen.value = true
    onAuthSuccess.value = callback || null
  }

  const openRegisterModal = (callback?: () => void) => {
    authModalMode.value = 'register'
    isAuthModalOpen.value = true
    onAuthSuccess.value = callback || null
  }

  const closeAuthModal = () => {
    isAuthModalOpen.value = false
    onAuthSuccess.value = null
  }

  const openLogoutModal = () => {
    isLogoutModalOpen.value = true
  }

  const closeLogoutModal = () => {
    isLogoutModalOpen.value = false
  }

  const persistSession = (session: {
    accessToken: string
    refreshToken: string
    user: User
  }) => {
    token.value = session.accessToken
    refreshToken.value = session.refreshToken
    user.value = session.user
    sessionError.value = null
    localStorage.setItem('techstore_access_token', session.accessToken)
    localStorage.setItem('techstore_refresh_token', session.refreshToken)
    localStorage.setItem('techstore_user', JSON.stringify(session.user))
  }

  const login = async (credentials: { email: string; password: string }) => {
    const res = await authApi.login(credentials)
    if (res.success && res.data) {
      persistSession(res.data)
    }
    return res
  }

  const register = async (userData: RegisterRequest) => {
    const res = await authApi.register(userData)
    if (res.success && res.data) {
      persistSession(res.data)
    }
    return res
  }

  const exchangeOAuthCode = async (code: string) => {
    const res = await authApi.exchangeOAuthCode(code)
    if (res.success && res.data) {
      persistSession(res.data)
    }
    return res
  }

  const logout = () => {
    token.value = null
    refreshToken.value = null
    user.value = null
    sessionError.value = null
    localStorage.removeItem('techstore_access_token')
    localStorage.removeItem('techstore_refresh_token')
    localStorage.removeItem('techstore_user')
  }

  setUnauthorizedHandler(logout)

  const fetchProfile = async () => {
    if (!token.value) return
    try {
      const res = await authApi.getProfile()
      if (res.success && res.data) {
        user.value = res.data
        sessionError.value = null
        localStorage.setItem('techstore_user', JSON.stringify(res.data))
      }
    } catch (e: any) {
      const status = e?.status ?? e?.response?.status
      if (status === 401 || status === 403) {
        logout()
        return
      }
      user.value = null
      sessionError.value = e?.message || 'Không thể kết nối đến máy chủ, vui lòng thử lại.'
    }
  }

  const updateProfile = async (data: { fullName: string; phone?: string; avatarUrl?: string }) => {
    const res = await authApi.updateProfile(data)
    if (res.success && res.data) {
      user.value = res.data
      localStorage.setItem('techstore_user', JSON.stringify(res.data))
    }
    return res
  }

  return {
    updateProfile,
    token,
    refreshToken,
    user,
    sessionError,
    isAuthenticated,
    isAdmin,
    isAuthModalOpen,
    authModalMode,
    isLogoutModalOpen,
    onAuthSuccess,
    openLoginModal,
    openRegisterModal,
    closeAuthModal,
    openLogoutModal,
    closeLogoutModal,
    exchangeOAuthCode,
    login,
    register,
    logout,
    fetchProfile
  }
})
