<template>
  <!-- Top Tết 2027 Announcement Bar -->
  <div
    v-if="!dismissed"
    class="relative z-50 bg-gradient-to-r from-[#750d14] via-[#a11620] to-[#750d14] text-[#fff6e0] border-b border-amber-300/30"
  >
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-1.5 flex items-center justify-between gap-3 text-[11px] sm:text-xs">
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
        <p class="truncate font-medium tracking-wide">
          <span class="font-bold text-amber-200">Xuân Đinh Mùi 2027</span>
          <span class="mx-1.5 text-amber-300/60">·</span>
          <span>Chúc Mừng Năm Mới — Lì xì công nghệ, giao hàng hỏa tốc xuyên Tết</span>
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
        class="p-1 rounded-md text-amber-200/80 hover:text-white hover:bg-white/10 transition shrink-0 cursor-pointer"
      >
        <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
          <path d="M18 6 6 18M6 6l12 12" />
        </svg>
      </button>
    </div>
  </div>

  <!-- Subtle Ambient Petals & Corner Lanterns (pointer-events-none, non-blocking) -->
  <div class="tet-ambient fixed inset-0 z-30 pointer-events-none overflow-hidden select-none" aria-hidden="true">
    <!-- Left Lantern -->
    <div
      class="hidden xl:block absolute left-3 opacity-90 tet-lantern-sway transition-[top] duration-200"
      :class="dismissed ? 'top-16' : 'top-[100px]'"
    >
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
        <!-- Hanging cord & ornamental knot -->
        <line x1="40" y1="0" x2="40" y2="16" stroke="#d97706" stroke-width="2" />
        <path d="M40 12L45 17L40 22L35 17Z" fill="#dc2626" stroke="#fbbf24" stroke-width="1.2" />
        <circle cx="40" cy="24" r="2.2" fill="#fde68a" />

        <!-- Top ornate collar -->
        <rect x="27" y="26" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimL)" />
        <rect x="30" y="24.5" width="20" height="2" rx="1" fill="#fde68a" />

        <!-- Glowing lantern body -->
        <path
          d="M27 32C12 36 8 52 10 66C12 80 18 90 27 94L53 94C62 90 68 80 70 66C72 52 68 36 53 32Z"
          fill="url(#tetLanternGlowL)"
          stroke="#f59e0b"
          stroke-width="1.2"
        />
        <!-- Curved bamboo ribs -->
        <path d="M33 32C22 44 21 78 33 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <path d="M47 32C58 44 59 78 47 94" stroke="#fca5a5" stroke-opacity="0.35" stroke-width="1" />
        <line x1="40" y1="32" x2="40" y2="94" stroke="#fca5a5" stroke-opacity="0.28" stroke-width="1" />

        <!-- Center gold diamond medallion -->
        <path d="M40 48L54 62L40 76L26 62Z" fill="#7f1d1d" fill-opacity="0.88" stroke="#fde68a" stroke-width="1.4" />
        <path d="M40 51L51 62L40 73L29 62Z" stroke="#f59e0b" stroke-opacity="0.6" stroke-width="0.8" />
        <text x="40" y="66.5" text-anchor="middle" fill="#fef3c7" font-size="13" font-weight="700" font-family="serif">福</text>

        <!-- Bottom ornate collar & gold bead -->
        <rect x="27" y="93" width="26" height="6" rx="2.5" fill="url(#tetGoldTrimL)" />
        <circle cx="40" cy="103" r="3.2" fill="url(#tetGoldTrimL)" />

        <!-- Flowing multi-strand silk tassel -->
        <path d="M35 106C33 119 32 132 31 142" stroke="url(#tetTasselL)" stroke-width="1.6" stroke-linecap="round" />
        <path d="M38 106C37 120 37 134 36.5 146" stroke="url(#tetTasselL)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M40 106L40 148" stroke="url(#tetTasselL)" stroke-width="2" stroke-linecap="round" />
        <path d="M42 106C43 120 43 134 43.5 146" stroke="url(#tetTasselL)" stroke-width="1.8" stroke-linecap="round" />
        <path d="M45 106C47 119 48 132 49 142" stroke="url(#tetTasselL)" stroke-width="1.6" stroke-linecap="round" />
      </svg>
    </div>

    <!-- Right Lantern -->
    <div
      class="hidden xl:block absolute right-3 opacity-90 tet-lantern-sway-delayed transition-[top] duration-200"
      :class="dismissed ? 'top-16' : 'top-[100px]'"
    >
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

.tet-petal {
  animation-name: tetFall;
  animation-timing-function: linear;
  animation-iteration-count: infinite;
}

.tet-lantern-sway {
  animation: lanternSway 5s ease-in-out infinite;
}

.tet-lantern-sway-delayed {
  animation: lanternSway 5.6s ease-in-out -2s infinite;
}

@media (prefers-reduced-motion: reduce) {
  .tet-ambient {
    display: none;
  }
}
</style>
