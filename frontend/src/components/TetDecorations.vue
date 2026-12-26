<template>
  <!-- Top Tết 2027 Announcement Bar -->
  <div
    v-if="!dismissed"
    class="relative z-50 bg-gradient-to-r from-[#750d14] via-[#a11620] to-[#750d14] text-[#fff6e0] border-b border-amber-300/30"
  >
    <div class="max-w-7xl mx-auto px-2 sm:px-6 lg:px-8 py-1 sm:py-1.5 flex items-center justify-between gap-1 sm:gap-3 text-[11px] leading-4 sm:text-xs">
      <div class="flex items-center justify-center gap-2 flex-1 min-w-0">
        <!-- Hoa Mai SVG -->
        <svg class="w-3.5 h-3.5 text-amber-300 shrink-0" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
          <circle cx="12" cy="5.5" r="3.2" />
          <circle cx="18.2" cy="10" r="3.2" />
          <circle cx="15.8" cy="17.2" r="3.2" />
          <circle cx="8.2" cy="17.2" r="3.2" />
          <circle cx="5.8" cy="10" r="3.2" />
          <circle cx="12" cy="12" r="2.2" class="fill-red-700" />
        </svg>
        <p class="text-center text-balance font-medium sm:tracking-wide">
          <span class="font-bold text-amber-200">Xuân Đinh Mùi 2027</span>
          <span class="mx-1 text-amber-300/60">·</span>
          <span>Chúc Mừng Năm Mới</span>
          <span class="hidden lg:inline"> — </span>
          <span class="block lg:inline">Lì xì công nghệ, giao hàng hỏa tốc xuyên Tết</span>
        </p>
        <router-link
          to="/products"
          class="hidden sm:inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-amber-300/20 hover:bg-amber-300/30 border border-amber-200/40 text-amber-100 font-semibold text-[11px] transition shrink-0"
        >
          <span>Săn ưu đãi</span>
          <span aria-hidden="true">→</span>
        </router-link>
      </div>

      <button
        type="button"
        @click="dismissBanner"
        aria-label="Đóng thông báo Tết 2027"
        class="grid size-8 sm:size-auto sm:p-1 place-items-center rounded-md text-amber-200/80 hover:text-white hover:bg-white/10 transition shrink-0 cursor-pointer"
      >
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
          <path d="M18 6 6 18M6 6l12 12" />
        </svg>
      </button>
    </div>
  </div>

  <!-- Subtle Ambient Petals (pointer-events-none, non-blocking) -->
  <div class="tet-ambient fixed inset-0 z-30 pointer-events-none overflow-hidden select-none" aria-hidden="true">
    <!-- Subtle Falling Hoa Mai & Hoa Đào Petals -->
    <span
      v-for="petal in petals"
      :key="petal.id"
      class="tet-petal absolute -top-6"
      :style="{
        left: petal.left,
        animationDuration: petal.duration,
        animationDelay: petal.delay,
        opacity: petal.opacity
      }"
    >
      <svg
        :class="petal.sizeClass"
        viewBox="0 0 20 20"
        :fill="petal.color"
      >
        <path d="M10 2C12.8 5.2 14.5 8.5 13.5 12.2C12.7 15.1 10 17.5 10 17.5C10 17.5 7.3 15.1 6.5 12.2C5.5 8.5 7.2 5.2 10 2Z" />
      </svg>
    </span>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const STORAGE_KEY = 'techstore_tet_2027_banner_dismissed'
const dismissed = ref<boolean>(
  typeof window !== 'undefined' && window.sessionStorage.getItem(STORAGE_KEY) === '1'
)

const dismissBanner = () => {
  dismissed.value = true
  if (typeof window !== 'undefined') {
    window.sessionStorage.setItem(STORAGE_KEY, '1')
  }
}

const petals = [
  { id: 1, left: '6%', duration: '13s', delay: '0s', opacity: 0.45, color: '#f59e0b', sizeClass: 'w-3 h-3' },
  { id: 2, left: '16%', duration: '16s', delay: '-4s', opacity: 0.35, color: '#fb7185', sizeClass: 'w-2.5 h-2.5' },
  { id: 3, left: '28%', duration: '14s', delay: '-7s', opacity: 0.4, color: '#fbbf24', sizeClass: 'w-3 h-3' },
  { id: 4, left: '41%', duration: '17s', delay: '-2s', opacity: 0.3, color: '#fb7185', sizeClass: 'w-2.5 h-2.5' },
  { id: 5, left: '54%', duration: '15s', delay: '-9s', opacity: 0.4, color: '#f59e0b', sizeClass: 'w-3 h-3' },
  { id: 6, left: '67%', duration: '18s', delay: '-5s', opacity: 0.3, color: '#fb7185', sizeClass: 'w-2.5 h-2.5' },
  { id: 7, left: '79%', duration: '13.5s', delay: '-11s', opacity: 0.45, color: '#fbbf24', sizeClass: 'w-3 h-3' },
  { id: 8, left: '91%', duration: '15.5s', delay: '-3s', opacity: 0.35, color: '#fb7185', sizeClass: 'w-2.5 h-2.5' }
]
</script>

<style scoped>
@keyframes tetFall {
  0% {
    transform: translate3d(0, -10px, 0) rotate(0deg);
  }
  50% {
    transform: translate3d(18px, 50vh, 0) rotate(160deg);
  }
  100% {
    transform: translate3d(-12px, 105vh, 0) rotate(320deg);
  }
}

.tet-petal {
  animation-name: tetFall;
  animation-timing-function: linear;
  animation-iteration-count: infinite;
}

@media (prefers-reduced-motion: reduce) {
  .tet-ambient {
    display: none;
  }
}
</style>
