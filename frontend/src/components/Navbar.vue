<template>
  <nav class="sticky top-0 z-50 bg-white/85 backdrop-blur-md border-b border-zinc-200/80 transition-colors">
    <!-- Hanging Tết Lanterns attached to sticky Navbar bottom -->
    <div class="hidden xl:block absolute top-full left-3 pointer-events-none select-none opacity-90 tet-lantern-sway" aria-hidden="true">
      <svg class="w-11 h-[84px] drop-shadow-md" viewBox="0 0 80 150" fill="none">
        <defs>
          <radialGradient id="tetLanternGlowL" cx="50%" cy="45%" r="55%">
            <stop offset="0%" stop-color="#fb923c" />
            <stop offset="38%" stop-color="#dc2626" />
            <stop offset="82%" stop-color="#991b1b" />
            <stop offset="100%" stop-color="#6b1010" />
          </radialGradient>
          <linearGradient id="tetGoldTrimL" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stop-color="#b45309" />
            <stop offset="35%" stop-color="#fde68a" />
            <stop offset="65%" stop-color="#f59e0b" />
            <stop offset="100%" stop-color="#92400e" />
          </linearGradient>
          <linearGradient id="tetTasselL" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stop-color="#dc2626" />
            <stop offset="70%" stop-color="#b91c1c" />
            <stop offset="100%" stop-color="#fbbf24" />
          </linearGradient>
        </defs>
        <line x1="40" y1="0" x2="40" y2="16" stroke="#d97706" stroke-width="2" />
        <path d="M40 12L45 17L40 22L35 17Z" fill="#dc2626" stroke="#fbbf24" stroke-width="1.2" />
        <circle cx="40" cy="24" r="2.2" fill="#fde68a" />
        <rect x="27" y="26" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimL)" />
        <rect x="30" y="24.5" width="20" height="2" rx="1" fill="#fde68a" />
        <path
          d="M27 32C12 36 8 52 10 66C12 80 18 90 27 94L53 94C62 90 68 80 70 66C72 52 68 36 53 32Z"
          fill="url(#tetLanternGlowL)"
          stroke="#f59e0b"
          stroke-width="1.2"
        />
        <path d="M33 32C22 44 21 78 33 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <path d="M47 32C58 44 59 78 47 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <line x1="40" y1="32" x2="40" y2="94" stroke="#fca5a5" stroke-opacity="0.28" stroke-width="1" />
        <path d="M40 48L54 62L40 76L26 62Z" fill="#7f1d1d" fill-opacity="0.88" stroke="#fde68a" stroke-width="1.4" />
        <path d="M40 51L51 62L40 73L29 62Z" stroke="#f59e0b" stroke-opacity="0.6" stroke-width="0.8" />
        <text x="40" y="66.5" text-anchor="middle" fill="#fef3c7" font-size="13" font-weight="700" font-family="serif">福</text>
        <rect x="27" y="93" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimL)" />
        <circle cx="40" cy="103" r="3.2" fill="url(#tetGoldTrimL)" />
        <path d="M35 106C33 119 32 132 31 142" stroke="url(#tetTasselL)" stroke-width="1.6" stroke-linecap="round" />
        <path d="M38 106C37 120 37 134 36.5 146" stroke="url(#tetTasselL)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M40 106L40 148" stroke="url(#tetTasselL)" stroke-width="2" stroke-linecap="round" />
        <path d="M42 106C43 120 43 134 43.5 146" stroke="url(#tetTasselL)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M45 106C47 119 48 132 49 142" stroke="url(#tetTasselL)" stroke-width="1.6" stroke-linecap="round" />
      </svg>
    </div>

    <div class="hidden xl:block absolute top-full right-3 pointer-events-none select-none opacity-90 tet-lantern-sway-delayed" aria-hidden="true">
      <svg class="w-11 h-[84px] drop-shadow-md" viewBox="0 0 80 150" fill="none">
        <defs>
          <radialGradient id="tetLanternGlowR" cx="50%" cy="45%" r="55%">
            <stop offset="0%" stop-color="#fb923c" />
            <stop offset="38%" stop-color="#dc2626" />
            <stop offset="82%" stop-color="#991b1b" />
            <stop offset="100%" stop-color="#6b1010" />
          </radialGradient>
          <linearGradient id="tetGoldTrimR" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stop-color="#b45309" />
            <stop offset="35%" stop-color="#fde68a" />
            <stop offset="65%" stop-color="#f59e0b" />
            <stop offset="100%" stop-color="#92400e" />
          </linearGradient>
          <linearGradient id="tetTasselR" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stop-color="#dc2626" />
            <stop offset="70%" stop-color="#b91c1c" />
            <stop offset="100%" stop-color="#fbbf24" />
          </linearGradient>
        </defs>
        <line x1="40" y1="0" x2="40" y2="16" stroke="#d97706" stroke-width="2" />
        <path d="M40 12L45 17L40 22L35 17Z" fill="#dc2626" stroke="#fbbf24" stroke-width="1.2" />
        <circle cx="40" cy="24" r="2.2" fill="#fde68a" />
        <rect x="27" y="26" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimR)" />
        <rect x="30" y="24.5" width="20" height="2" rx="1" fill="#fde68a" />
        <path
          d="M27 32C12 36 8 52 10 66C12 80 18 90 27 94L53 94C62 90 68 80 70 66C72 52 68 36 53 32Z"
          fill="url(#tetLanternGlowR)"
          stroke="#f59e0b"
          stroke-width="1.2"
        />
        <path d="M33 32C22 44 21 78 33 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <path d="M47 32C58 44 59 78 47 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <line x1="40" y1="32" x2="40" y2="94" stroke="#fca5a5" stroke-opacity="0.28" stroke-width="1" />
        <path d="M40 48L54 62L40 76L26 62Z" fill="#7f1d1d" fill-opacity="0.88" stroke="#fde68a" stroke-width="1.4" />
        <path d="M40 51L51 62L40 73L29 62Z" stroke="#f59e0b" stroke-opacity="0.6" stroke-width="0.8" />
        <text x="40" y="66.5" text-anchor="middle" fill="#fef3c7" font-size="13" font-weight="700" font-family="serif">祿</text>
        <rect x="27" y="93" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimR)" />
        <circle cx="40" cy="103" r="3.2" fill="url(#tetGoldTrimR)" />
        <path d="M35 106C33 119 32 132 31 142" stroke="url(#tetTasselR)" stroke-width="1.6" stroke-linecap="round" />
        <path d="M38 106C37 120 37 134 36.5 146" stroke="url(#tetTasselR)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M40 106L40 148" stroke="url(#tetTasselR)" stroke-width="2" stroke-linecap="round" />
        <path d="M42 106C43 120 43 134 43.5 146" stroke="url(#tetTasselR)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M45 106C47 119 48 132 49 142" stroke="url(#tetTasselR)" stroke-width="1.6" stroke-linecap="round" />
      </svg>
    </div>
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
      <div class="flex flex-wrap items-center md:flex-nowrap md:h-16 md:justify-between md:gap-3 lg:gap-4">
        <!-- Logo Chính Thức -->
        <router-link to="/" class="flex w-fit items-center gap-2 shrink-0 group py-2 md:py-1" title="TechStore - Trang chủ">
          <img 
            src="/logo.png" 
            alt="TechStore Logo" 
            class="h-10 sm:h-11 w-auto max-w-[170px] object-contain transition-transform duration-200" 
          />
        </router-link>

        <!-- Category Mega Menu Dropdown -->
        <CategoryMegaMenu class="max-md:ml-2 max-md:flex-1" />

        <!-- Search Bar -->
        <div class="flex-1 max-w-xl mx-2 hidden md:block">
          <SearchBox />
        </div>

        <router-link to="/products" class="nav-section" active-class="section-active">
          <ShoppingBag class="size-4 md:hidden" aria-hidden="true" />
          Sản phẩm
        </router-link>
        <router-link to="/news" class="nav-section" active-class="section-active">
          <Newspaper class="size-4 md:hidden" aria-hidden="true" />
          <span class="md:hidden">Tin tức</span>
          <span class="hidden md:inline">Tin công nghệ</span>
        </router-link>

        <!-- Navigation Links & Actions -->
        <div class="flex items-center gap-0.5 sm:gap-3 shrink-0">
          <!-- Mobile Search Trigger -->
          <button 
            type="button"
            data-testid="mobile-search-trigger"
            @click="mobileSearchOpen = true"
            class="p-2.5 text-zinc-600 hover:text-zinc-900 rounded-lg hover:bg-zinc-100 transition md:hidden cursor-pointer"
            title="Tìm kiếm trên di động"
          >
            <Search class="size-5" />
          </button>

          <!-- Notification Bell -->
          <div v-if="authStore.isAuthenticated" ref="notifContainer" class="relative">
            <button
              type="button"
              @click.stop="toggleNotifications"
              class="relative p-2 text-zinc-600 hover:text-zinc-900 rounded-lg hover:bg-zinc-100 transition cursor-pointer"
              title="Thông báo"
            >
              <Bell class="w-[18px] h-[18px]" />
              <span
                v-if="notificationStore.unreadCount > 0"
                class="absolute top-0.5 right-0.5 translate-x-0.5 -translate-y-0.5 min-w-[15px] h-[15px] px-1 rounded-full bg-[#b91c1c] text-white text-[9px] font-bold leading-none flex items-center justify-center ring-2 ring-white"
              >
                {{ notificationStore.unreadCount > 99 ? '99+' : notificationStore.unreadCount }}
              </span>
            </button>

            <div
              v-if="notifOpen"
              class="absolute right-0 mt-2 w-96 max-md:fixed max-md:inset-x-3 max-md:top-14 max-md:w-auto bg-white rounded-2xl border border-zinc-200/90 shadow-xl z-50 overflow-hidden"
            >
              <div class="px-4 py-3 border-b border-zinc-100 flex items-center justify-between bg-zinc-50/70">
                <div class="text-xs font-bold text-zinc-900">Thông báo đơn hàng</div>
                <button
                  v-if="notificationStore.unreadCount > 0"
                  type="button"
                  @click="notificationStore.markAllAsRead()"
                  class="text-[11px] font-semibold text-[#991b1b] hover:underline cursor-pointer"
                >
                  Đánh dấu đã đọc
                </button>
              </div>

              <div class="max-h-80 overflow-y-auto divide-y divide-zinc-100">
                <div v-if="notificationStore.loading && notificationStore.items.length === 0" class="p-6 text-center text-xs text-zinc-400">
                  Đang tải thông báo...
                </div>
                <div v-else-if="notificationStore.items.length === 0" class="p-6 text-center text-xs text-zinc-400">
                  Chưa có thông báo nào.
                </div>
                <button
                  v-for="item in notificationStore.items"
                  :key="item.id"
                  type="button"
                  @click="handleNotificationClick(item)"
                  class="w-full text-left px-4 py-3 hover:bg-zinc-50 transition flex items-start gap-2.5 cursor-pointer"
                  :class="{ 'bg-amber-50/40': !item.isRead }"
                >
                  <span
                    class="w-2 h-2 rounded-full mt-1.5 shrink-0"
                    :class="item.isRead ? 'bg-zinc-200' : 'bg-[#b91c1c]'"
                  ></span>
                  <div class="min-w-0 flex-1 space-y-0.5">
                    <div class="text-xs font-semibold text-zinc-900 line-clamp-1">{{ item.title }}</div>
                    <p class="text-[11px] text-zinc-600 line-clamp-2 leading-snug">{{ item.message }}</p>
                    <div class="text-[10px] text-zinc-400">{{ formatNotifTime(item.createdAt) }}</div>
                  </div>
                </button>
              </div>
            </div>
          </div>

          <!-- Wishlist -->
          <router-link v-if="authStore.isAuthenticated" to="/wishlist" class="relative p-2 text-zinc-600 hover:text-zinc-900 rounded-lg hover:bg-zinc-100 transition" title="Danh sách yêu thích">
            <svg class="w-[18px] h-[18px]" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.8" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" /></svg>
            <span v-if="wishlistStore.items.length > 0" class="absolute top-0.5 right-0.5 translate-x-0.5 -translate-y-0.5 min-w-[15px] h-[15px] px-1 rounded-full bg-[#b91c1c] text-white text-[9px] font-bold leading-none flex items-center justify-center ring-2 ring-white">
              {{ wishlistStore.items.length }}
            </span>
          </router-link>

          <!-- Cart -->
          <router-link v-if="authStore.isAuthenticated" to="/cart" class="relative p-2 text-zinc-600 hover:text-zinc-900 rounded-lg hover:bg-zinc-100 transition" title="Giỏ hàng">
            <svg class="w-[18px] h-[18px]" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.8" d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" /></svg>
            <span v-if="cartStore.totalItems > 0" class="absolute top-0.5 right-0.5 translate-x-0.5 -translate-y-0.5 min-w-[15px] h-[15px] px-1 rounded-full bg-[#b91c1c] text-white text-[9px] font-bold leading-none flex items-center justify-center ring-2 ring-white">
              {{ cartStore.totalItems }}
            </span>
          </router-link>

          <!-- User Account -->
          <div v-if="authStore.isAuthenticated && !authStore.sessionError" class="relative ml-1">
            <button 
              @click="userMenuOpen = !userMenuOpen"
              class="flex items-center gap-2 p-1 pl-2 pr-2.5 rounded-lg bg-zinc-100 hover:bg-zinc-200/80 border border-zinc-200/60 transition cursor-pointer"
            >
              <img
                v-if="authStore.user?.avatarUrl"
                :src="authStore.user.avatarUrl"
                alt="Avatar"
                data-testid="navbar-avatar"
                class="w-6 h-6 rounded-md object-cover"
              />
              <div v-else class="w-6 h-6 rounded-md bg-zinc-900 text-white font-bold text-[11px] flex items-center justify-center">
                {{ authStore.user?.fullName?.charAt(0) || 'U' }}
              </div>
              <span class="text-xs font-medium text-zinc-800 hidden lg:inline-block max-w-[90px] truncate">
                {{ authStore.user?.fullName || 'Tài khoản' }}
              </span>
            </button>

            <!-- Dropdown Menu -->
            <div 
              v-if="userMenuOpen" 
              @click.outside="userMenuOpen = false"
              class="absolute right-0 mt-2 w-48 rounded-xl bg-white border border-zinc-200 shadow-xl p-1.5 z-50 space-y-0.5"
            >
              <div class="px-3 py-2 border-b border-zinc-100 text-xs">
                <div class="font-semibold text-zinc-900">{{ authStore.user?.fullName }}</div>
                <div class="text-zinc-400 truncate text-[11px]">{{ authStore.user?.email }}</div>
              </div>
              <router-link to="/profile" @click="userMenuOpen = false" class="flex items-center gap-2 px-3 py-2 text-xs font-medium text-zinc-700 hover:bg-zinc-100 rounded-lg transition">
                <svg class="w-3.5 h-3.5 text-zinc-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                Thông tin cá nhân
              </router-link>
              <router-link to="/orders" @click="userMenuOpen = false" class="flex items-center gap-2 px-3 py-2 text-xs font-medium text-zinc-700 hover:bg-zinc-100 rounded-lg transition">
                <svg class="w-3.5 h-3.5 text-zinc-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2"/><rect x="9" y="3" width="6" height="4" rx="2"/></svg>
                Lịch sử đơn hàng
              </router-link>
              <button @click="handleLogout" class="w-full text-left flex items-center gap-2 px-3 py-2 text-xs font-medium text-red-600 hover:bg-red-50 rounded-lg transition cursor-pointer">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
                <span>Đăng xuất</span>
              </button>
            </div>
          </div>

          <button
            v-else-if="authStore.isAuthenticated && authStore.sessionError"
            type="button"
            data-testid="navbar-retry-session"
            @click="authStore.fetchProfile()"
            class="px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-amber-100 hover:bg-amber-200 text-amber-900 border border-amber-200 transition ml-1 cursor-pointer"
          >
            Thử lại
          </button>

          <button 
            v-else
            type="button"
            @click="authStore.openLoginModal()"
            class="px-3.5 py-1.5 rounded-lg text-xs font-semibold bg-zinc-900 hover:bg-zinc-800 text-white transition ml-1 cursor-pointer"
          >
            Đăng nhập
          </button>
        </div>
      </div>
    </div>

    <!-- Mobile Search Modal Drawer -->
    <Teleport to="body">
      <Transition name="fade">
        <div 
          v-if="mobileSearchOpen" 
          class="fixed inset-0 bg-black/50 backdrop-blur-sm z-[100] md:hidden flex flex-col"
        >
          <div class="bg-white p-4 shadow-xl border-b border-zinc-200">
            <div class="flex items-center gap-3">
              <div class="flex-1">
                <SearchBox />
              </div>
              <button 
                type="button"
                @click="mobileSearchOpen = false"
                class="px-3 py-2 rounded-xl text-xs font-semibold text-zinc-600 hover:bg-zinc-100 transition cursor-pointer shrink-0"
              >
                Đóng
              </button>
            </div>
          </div>
          <div class="flex-1" @click="mobileSearchOpen = false"></div>
        </div>
      </Transition>
    </Teleport>
  </nav>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, Search, Newspaper, ShoppingBag } from 'lucide-vue-next'
import CategoryMegaMenu from '@/components/CategoryMegaMenu.vue'
import SearchBox from '@/components/SearchBox.vue'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { useWishlistStore } from '@/stores/wishlist'
import { useNotificationStore } from '@/stores/notification'
import type { UserNotification } from '@/api/notificationApi'
import { toast } from 'vue-sonner'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const wishlistStore = useWishlistStore()
const notificationStore = useNotificationStore()

const userMenuOpen = ref<boolean>(false)
const notifOpen = ref<boolean>(false)
const notifContainer = ref<HTMLElement | null>(null)
const mobileSearchOpen = ref<boolean>(false)

const handleDocumentClick = (event: MouseEvent) => {
  if (!notifOpen.value) return
  const target = event.target as Node | null
  if (target && notifContainer.value && !notifContainer.value.contains(target)) {
    notifOpen.value = false
  }
}

const handleDocumentKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape') {
    notifOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleDocumentClick)
  document.addEventListener('keydown', handleDocumentKeydown)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)
  document.removeEventListener('keydown', handleDocumentKeydown)
})

const toggleNotifications = () => {
  userMenuOpen.value = false
  notifOpen.value = !notifOpen.value
  if (notifOpen.value) {
    void notificationStore.fetchNotifications()
  }
}

const handleNotificationClick = async (item: UserNotification) => {
  notifOpen.value = false
  await notificationStore.markAsRead(item.id)
  router.push(item.linkUrl || '/orders')
}

const formatNotifTime = (val?: string) => {
  if (!val) return ''
  return new Date(val).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleLogout = () => {
  userMenuOpen.value = false
  notifOpen.value = false
  authStore.logout()
  cartStore.resetCart()
  wishlistStore.items = []
  notificationStore.reset()
  toast.success('Đã đăng xuất')

  if (['/orders', '/profile'].includes(router.currentRoute.value.path)) {
    router.push('/')
  }
}
</script>

<style scoped>
.nav-section {
  @apply max-md:order-last max-md:w-1/2 flex h-11 items-center justify-center gap-1.5 whitespace-nowrap text-xs font-semibold text-zinc-700 transition-colors hover:text-red-700 md:h-9 md:rounded-lg md:px-2 md:font-medium md:hover:bg-zinc-100;
}
.section-active {
  @apply text-red-700 max-md:shadow-[inset_0_-2px_currentColor];
}

@keyframes lanternSway {
  0%, 100% {
    transform: rotate(-2.5deg);
    transform-origin: top center;
  }
  50% {
    transform: rotate(2.5deg);
    transform-origin: top center;
  }
}

.tet-lantern-sway {
  animation: lanternSway 5s ease-in-out infinite;
}

.tet-lantern-sway-delayed {
  animation: lanternSway 5.6s ease-in-out -2s infinite;
}

@media (prefers-reduced-motion: reduce) {
  .tet-lantern-sway,
  .tet-lantern-sway-delayed {
    animation: none;
  }
}
</style>
