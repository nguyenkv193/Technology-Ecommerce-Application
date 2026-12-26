<template>
  <div class="min-h-screen flex flex-col bg-[#fafafc] text-zinc-900 selection:bg-zinc-900 selection:text-white">
    <TetDecorations />
    <Navbar />
    
    <main class="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8 sm:py-12">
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

onMounted(async () => {
  if (authStore.isAuthenticated) {
    await authStore.fetchProfile()
    if (authStore.isAuthenticated) {
      await Promise.all([
        cartStore.fetchCart(),
        wishlistStore.fetchWishlist()
      ])
    }
  }
})
</script>

<style scoped>
/* Leave room for the fixed purchase bar and a gap above it. */
main:has([data-purchase-bar]) ~ .support-widget {
  bottom: 5rem;
}
</style>
