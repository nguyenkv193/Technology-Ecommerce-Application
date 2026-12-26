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

  <div class="tet-ambient fixed inset-0 z-30 pointer-events-none overflow-hidden select-none" aria-hidden="true">
    <svg width="0" height="0" class="absolute">
      <defs>
        <linearGradient id="tet-mai" x2="0" y2="1">
          <stop stop-color="#fff09a" />
          <stop offset=".42" stop-color="#ffcf32" />
          <stop offset="1" stop-color="#ff8614" />
        </linearGradient>
        <linearGradient id="tet-dao" x2=".25" y2="1">
          <stop stop-color="#ffe1e8" />
          <stop offset=".48" stop-color="#ff91ab" />
          <stop offset="1" stop-color="#e53759" />
        </linearGradient>
        <g id="tet-petal">
          <path d="M24 25C19 23 10 12 16 5Q20 1 24 5Q29 0 33 6C37 13 29 22 24 25Z" />
          <path d="M23 22Q16 13 19 7Q18 14 23 22M25 22L30 10L26 21Z" fill="white" opacity=".48" />
        </g>
        <g id="tet-bloom">
          <use v-for="i in 5" :key="i" href="#tet-petal" :transform="'rotate(' + i * 72 + ' 24 24)'" />
          <circle cx="24" cy="24" r="5" fill="#dd531f" />
          <g v-for="i in 10" :key="i + 5" :transform="'rotate(' + i * 36 + ' 24 24)'">
            <path d="M24 24L23 16" stroke="#fff4ac" stroke-width="1.2" />
            <circle cx="23" cy="16" r="1.45" fill="#fffac0" />
          </g>
          <circle cx="24" cy="24" r="2.6" fill="#ffc843" />
        </g>
      </defs>
    </svg>
    <span v-for="(piece, i) in pieces" :key="i" class="fall" :style="piece.style">
      <span class="sway">
        <svg :viewBox="piece.bloom ? '0 0 48 48' : '12 2 24 24'" :fill="piece.fill">
          <use :href="piece.bloom ? '#tet-bloom' : '#tet-petal'" />
        </svg>
      </span>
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

// The first six paths cover the entire mobile viewport.
const pieces = [7, 82, 24, 94, 58, 39, 15, 69, 48, 88, 31, 3, 76, 53, 20, 97, 62, 35].map((left, i) => {
  const duration = 11 + (i * 7) % 9
  const bloom = i % 3 === 0 || i === 4
  return {
    bloom,
    fill: i % 2 ? 'url(#tet-dao)' : 'url(#tet-mai)',
    style: {
      left: left + '%',
      width: (bloom ? 21 + (i * 5) % 11 : 10 + (i * 3) % 8) + 'px',
      opacity: bloom ? 0.82 : 0.62,
      animationDuration: duration + 's',
      animationDelay: -((i * 0.618 + 0.18) % 1) * duration + 's',
      '--wind': (i % 2 ? -1 : 1) * (3 + i % 4) + 'vw',
      '--period': 2.4 + (i % 5) * 0.43 + 's',
      '--phase': -i * 1.3 + 's'
    }
  }
})
</script>

<style scoped>
.fall {
  position: absolute;
  top: -40px;
  animation: descend linear infinite;
}

.sway {
  display: block;
  animation: drift var(--period) ease-in-out var(--phase) infinite alternate;
}

.sway svg {
  width: 100%;
  animation: flutter calc(var(--period) * 2.4) linear var(--phase) infinite;
}

@keyframes descend {
  to { transform: translateY(calc(100vh + 80px)); }
}

@keyframes drift {
  from { transform: translateX(calc(var(--wind) * -0.55)); }
  to { transform: translateX(var(--wind)); }
}

@keyframes flutter {
  0% { transform: rotate(0deg) rotateX(20deg); }
  25% { transform: rotate(95deg) rotateX(68deg); }
  60% { transform: rotate(195deg) rotateX(-25deg); }
  80% { transform: rotate(285deg) rotateX(-57deg); }
  100% { transform: rotate(360deg) rotateX(20deg); }
}

@media (max-width: 767px) {
  .fall:nth-of-type(n+7) { display: none; }
  .sway svg { scale: 0.78; }
}

@media (prefers-reduced-motion: reduce) {
  .tet-ambient {
    display: none;
  }
}
</style>
