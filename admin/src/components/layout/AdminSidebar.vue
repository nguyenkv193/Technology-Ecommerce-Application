<template>
  <aside
    class="fixed inset-y-0 left-0 z-40 w-64 bg-white border-r border-zinc-200 flex flex-col shrink-0 select-none transform transition-transform duration-200 ease-out lg:static lg:z-20 lg:translate-x-0 lg:shadow-none"
    :class="props.open ? 'translate-x-0 shadow-xl' : '-translate-x-full'"
  >
    <!-- Brand / Workspace Header -->
    <div class="h-16 flex items-center px-5 gap-3 border-b border-zinc-200">
      <div class="w-8 h-8 rounded-lg bg-zinc-900 border border-zinc-800 flex items-center justify-center text-white shadow-xs shrink-0">
        <Cpu class="w-4 h-4 text-zinc-100" />
      </div>
      <div class="flex-1 min-w-0">
        <span class="font-semibold text-zinc-900 text-sm tracking-tight truncate block">TechStore Admin</span>
        <span class="block text-[11px] text-zinc-500 truncate">Hệ thống quản trị bán hàng</span>
      </div>
      <button
        type="button"
        aria-label="Đóng menu"
        class="lg:hidden p-1.5 -mr-1 rounded-lg text-zinc-400 hover:text-zinc-900 hover:bg-zinc-100 transition-colors cursor-pointer shrink-0"
        @click="emit('close')"
      >
        <X class="w-4 h-4" />
      </button>
    </div>

    <!-- Navigation Menu with Groups -->
    <nav class="flex-1 px-3 py-4 space-y-5 overflow-y-auto" @click="handleNavClick">
      <!-- Section: Tổng quan -->
      <div>
        <div class="px-3 pb-1.5 text-[10px] font-semibold tracking-wider text-zinc-400 uppercase">
          Tổng quan
        </div>
        <div class="space-y-1">
          <router-link
            to="/"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <LayoutDashboard class="w-4 h-4 transition-colors" :class="isActive('/') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Dashboard</span>
            </div>
          </router-link>
        </div>
      </div>

      <!-- Section: Quản lý thương mại -->
      <div>
        <div class="px-3 pb-1.5 text-[10px] font-semibold tracking-wider text-zinc-400 uppercase">
          Thương mại & Kho
        </div>
        <div class="space-y-1">
          <router-link
            to="/products"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/products')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <Package class="w-4 h-4 transition-colors" :class="isActive('/products') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Sản phẩm</span>
            </div>
          </router-link>

          <router-link
            to="/categories"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/categories')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <Layers class="w-4 h-4 transition-colors" :class="isActive('/categories') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Danh mục</span>
            </div>
          </router-link>

          <router-link
            to="/brands"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/brands')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <Award class="w-4 h-4 transition-colors" :class="isActive('/brands') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Thương hiệu</span>
            </div>
          </router-link>

          <router-link
            to="/banners"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/banners')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <ImageIcon class="w-4 h-4 transition-colors" :class="isActive('/banners') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Banner & Slider</span>
            </div>
          </router-link>

          <router-link
            to="/news"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/news')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <Newspaper class="w-4 h-4 transition-colors" :class="isActive('/news') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Tin công nghệ</span>
            </div>
          </router-link>

          <router-link
            to="/orders"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/orders')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <ShoppingCart class="w-4 h-4 transition-colors" :class="isActive('/orders') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Đơn hàng</span>
            </div>
          </router-link>

          <router-link
            to="/users"
            class="flex items-center px-3 py-2 rounded-lg text-xs font-medium transition-colors group"
            :class="[
              isActive('/users')
                ? 'bg-zinc-100 text-zinc-900 font-semibold border border-zinc-200/80 shadow-xs'
                : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-50'
            ]"
          >
            <div class="flex items-center gap-2.5">
              <Users class="w-4 h-4 transition-colors" :class="isActive('/users') ? 'text-zinc-900' : 'text-zinc-400 group-hover:text-zinc-700'" />
              <span>Người dùng</span>
            </div>
          </router-link>
        </div>
      </div>
    </nav>

    <!-- Footer Profile & Logout -->
    <div class="p-3 border-t border-zinc-200">
      <div class="p-2.5 rounded-xl bg-zinc-50 border border-zinc-200/80 flex items-center justify-between">
        <div class="flex items-center gap-2.5 overflow-hidden">
          <div class="w-7 h-7 rounded-lg bg-white border border-zinc-200 text-zinc-800 flex items-center justify-center text-xs font-semibold shrink-0 shadow-xs">
            {{ userInitial }}
          </div>
          <div class="truncate">
            <p class="text-xs font-medium text-zinc-800 truncate">{{ authStore.user?.fullName || 'Quản trị viên' }}</p>
            <p class="text-[10px] text-zinc-500 truncate">{{ authStore.user?.email || 'admin@techstore.vn' }}</p>
          </div>
        </div>
        <button
          @click="handleLogout"
          title="Đăng xuất"
          class="text-zinc-400 hover:text-rose-600 p-1.5 rounded-lg hover:bg-zinc-200/70 transition-colors shrink-0"
        >
          <LogOut class="w-3.5 h-3.5" />
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  LayoutDashboard,
  Package,
  Layers,
  Award,
  Image as ImageIcon,
  Newspaper,
  ShoppingCart,
  Users,
  Cpu,
  LogOut,
  X
} from 'lucide-vue-next'
import { toast } from 'vue-sonner'
import { useAdminAuthStore } from '@/stores/auth'

const props = withDefaults(defineProps<{
  open?: boolean
}>(), {
  open: false
})

const emit = defineEmits<{
  (e: 'close'): void
}>()

const route = useRoute()
const router = useRouter()
const authStore = useAdminAuthStore()

function handleNavClick(event: MouseEvent) {
  if ((event.target as HTMLElement).closest('a')) {
    emit('close')
  }
}

function isActive(path: string) {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}

const userInitial = computed(() => {
  const name = authStore.user?.fullName || 'Admin'
  return name.charAt(0).toUpperCase()
})

function handleLogout() {
  authStore.logout()
  toast.success('Đã đăng xuất khỏi hệ thống')
  router.push('/login')
}
</script>
