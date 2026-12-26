<template>
  <div class="min-h-screen flex flex-col bg-[#fafafc] text-zinc-900 selection:bg-zinc-900 selection:text-white">
    <TetDecorations />
    <Navbar />
    
    <main class="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12">
      <div
        v-if="authStore.sessionError"
        role="alert"
        data-testid="session-error-banner"
        class="mb-6 flex flex-col sm:flex-row sm:items-center justify-between gap-3 rounded-2xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs text-amber-900"
      >
        <span>{{ authStore.sessionError }}</span>
        <button
          type="button"
          data-testid="retry-session-btn"
          @click="retrySession"
          class="shrink-0 rounded-lg bg-amber-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-amber-800 transition cursor-pointer"
        >
          Thử lại
        </button>
      </div>
      <router-view />
    </main>

    <Footer />

    <!-- Global Auth Modal -->
    <AuthModal />

    <!-- Global AI Chatbot Widget -->
    <ChatWidget class="support-widget" />

    <!-- Minimalist Bottom-Right Toast Notifications -->
    <Toaster position="bottom-right" :duration="2500" :closeButton="false" :richColors="false" theme="light" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, watch } from 'vue'
import { Toaster } from 'vue-sonner'
import Navbar from '@/components/Navbar.vue'
import Footer from '@/components/Footer.vue'
import TetDecorations from '@/components/TetDecorations.vue'
import AuthModal from '@/components/auth/AuthModal.vue'
import ChatWidget from '@/components/ChatWidget.vue'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { useWishlistStore } from '@/stores/wishlist'
import { useNotificationStore } from '@/stores/notification'

const authStore = useAuthStore()
const cartStore = useCartStore()
const wishlistStore = useWishlistStore()
const notificationStore = useNotificationStore()

watch(
  () => authStore.isAuthenticated,
  (loggedIn) => {
    if (loggedIn) {
      notificationStore.startPolling()
    } else {
      notificationStore.reset()
      cartStore.resetCart()
      wishlistStore.items = []
      wishlistStore.wishlistedIds.clear()
    }
  },
  { immediate: true }
)

const retrySession = async () => {
  await authStore.fetchProfile()
  if (authStore.isAuthenticated && !authStore.sessionError) {
    await Promise.all([
      cartStore.fetchCart(),
      wishlistStore.fetchWishlist()
    ])
  }
}

onMounted(async () => {
  if (authStore.isAuthenticated) {
    await retrySession()
  }
})
</script>

<style scoped>
/* Leave room for the fixed purchase bar and a gap above it. */
main:has([data-purchase-bar]) ~ .support-widget {
  bottom: 5rem;
}
</style>
