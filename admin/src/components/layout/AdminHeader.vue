<template>
  <header class="h-14 bg-white/80 backdrop-blur-md border-b border-zinc-200 px-4 sm:px-6 flex items-center justify-between gap-3 shrink-0 relative z-10">
    <!-- Left: Mobile Menu & Breadcrumb Navigation -->
    <div class="flex items-center gap-2 text-xs min-w-0">
      <button
        type="button"
        aria-label="Mở menu điều hướng"
        class="lg:hidden p-1.5 -ml-1 rounded-lg text-zinc-600 hover:text-zinc-900 hover:bg-zinc-100 transition-colors cursor-pointer shrink-0"
        @click="emit('toggle-sidebar')"
      >
        <Menu class="w-5 h-5" />
      </button>
      <span class="hidden sm:inline text-zinc-400 shrink-0">TechStore</span>
      <ChevronRight class="hidden sm:block w-3.5 h-3.5 text-zinc-400 shrink-0" />
      <h2 class="font-semibold text-zinc-900 tracking-tight truncate">{{ currentTitle }}</h2>
    </div>

    <!-- Right: Storefront Link & User Info -->
    <div class="flex items-center gap-2 sm:gap-3 shrink-0">
      <!-- View Storefront Link -->
      <a
        :href="storefrontUrl"
        target="_blank"
        rel="noopener noreferrer"
        class="flex items-center gap-1.5 text-xs text-zinc-600 hover:text-zinc-900 transition-colors py-1.5 px-2.5 rounded-md hover:bg-zinc-100 border border-transparent hover:border-zinc-200"
      >
        <ExternalLink class="w-3.5 h-3.5" />
        <span class="hidden sm:inline">Xem TechStore</span>
      </a>

      <!-- Role Badge -->
      <div class="px-2 py-0.5 rounded text-[10px] font-medium bg-zinc-100 text-zinc-700 border border-zinc-200">
        {{ authStore.user?.role || 'ADMIN' }}
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
const storefrontUrl = import.meta.env.VITE_STOREFRONT_URL || 'http://localhost:3000'
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ExternalLink, ChevronRight, Menu } from 'lucide-vue-next'
import { useAdminAuthStore } from '@/stores/auth'

const emit = defineEmits<{
  (e: 'toggle-sidebar'): void
}>()

const route = useRoute()
const authStore = useAdminAuthStore()

const currentTitle = computed(() => {
  return (route.meta?.title as string) || 'Bảng điều khiển'
})
</script>
