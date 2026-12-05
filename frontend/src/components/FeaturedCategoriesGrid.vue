<template>
  <section class="bg-gradient-to-br from-white via-amber-50/40 to-red-50/30 rounded-2xl border border-amber-200/85 shadow-xs overflow-hidden">
    <!-- Top Festive Accent Bar -->
    <div class="h-1 w-full bg-gradient-to-r from-[#8e1717] via-amber-400 to-[#8e1717]"></div>

    <div class="p-5 sm:p-6">
      <!-- Header -->
      <div class="flex flex-wrap items-center justify-between gap-3 mb-5">
        <div class="flex items-center gap-0 flex-wrap">
          <h2 class="text-base sm:text-lg font-bold text-zinc-900 tracking-tight">
            Danh mục nổi bật
          </h2>

          <!-- Sinuous Tết Blossom Branch sprouting beside title -->
          <svg
            aria-hidden="true"
            class="pointer-events-none select-none hidden md:block w-52 h-11 ml-1 -my-2 shrink-0"
            viewBox="0 0 240 56"
            preserveAspectRatio="xMinYMid meet"
            fill="none"
          >
            <path
              d="M0 28 C32 8, 66 46, 112 22 C154 2, 192 44, 234 16"
              stroke="#6b2f0b"
              stroke-width="1.8"
              stroke-linecap="round"
            />
            <path
              d="M48 20 C68 8, 86 6, 106 12"
              stroke="#6b2f0b"
              stroke-width="1.1"
              stroke-linecap="round"
            />
            <ellipse cx="28" cy="16" rx="4" ry="1.7" transform="rotate(-30 28 16)" fill="#84cc16" opacity="0.9" />
            <ellipse cx="136" cy="11" rx="4" ry="1.7" transform="rotate(-12 136 11)" fill="#65a30d" opacity="0.85" />
            <ellipse cx="212" cy="24" rx="4" ry="1.6" transform="rotate(-24 212 24)" fill="#84cc16" opacity="0.85" />

            <!-- Red Hanging Ornament -->
            <g transform="translate(74, 31)">
              <line x1="0" y1="0" x2="0" y2="7" stroke="#b45309" stroke-width="0.9" />
              <rect x="-4" y="7" width="8" height="9" rx="3.5" fill="#dc2626" stroke="#fbbf24" stroke-width="0.8" />
              <line x1="0" y1="16" x2="0" y2="23" stroke="#ef4444" stroke-width="1.2" stroke-linecap="round" />
            </g>
            <g transform="translate(178, 25)">
              <line x1="0" y1="0" x2="0" y2="7" stroke="#b45309" stroke-width="0.85" />
              <polygon points="0,6 4,10.5 0,15 -4,10.5" fill="#dc2626" stroke="#fbbf24" stroke-width="0.75" />
              <line x1="0" y1="15" x2="0" y2="21" stroke="#ef4444" stroke-width="1.1" stroke-linecap="round" />
            </g>

            <!-- Hoa Đào & Hoa Mai -->
            <g transform="translate(18, 19) scale(0.8)">
              <circle cx="0" cy="-5" r="3.1" fill="#fda4af" />
              <circle cx="4.8" cy="-1.5" r="3.1" fill="#fb7185" />
              <circle cx="3" cy="4" r="3.1" fill="#fda4af" />
              <circle cx="-3" cy="4" r="3.1" fill="#fb7185" />
              <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fda4af" />
              <circle cx="0" cy="0" r="1.8" fill="#be123c" />
            </g>
            <g transform="translate(116, 20) scale(0.84)">
              <circle cx="0" cy="-5" r="3.1" fill="#fde047" />
              <circle cx="4.8" cy="-1.5" r="3.1" fill="#fbbf24" />
              <circle cx="3" cy="4" r="3.1" fill="#fde047" />
              <circle cx="-3" cy="4" r="3.1" fill="#fbbf24" />
              <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fde047" />
              <circle cx="0" cy="0" r="1.8" fill="#b45309" />
            </g>
            <g transform="translate(226, 17) scale(0.78)">
              <circle cx="0" cy="-5" r="3.1" fill="#fecdd3" />
              <circle cx="4.8" cy="-1.5" r="3.1" fill="#fda4af" />
              <circle cx="3" cy="4" r="3.1" fill="#fecdd3" />
              <circle cx="-3" cy="4" r="3.1" fill="#fda4af" />
              <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fecdd3" />
              <circle cx="0" cy="0" r="1.8" fill="#be123c" />
            </g>
          </svg>
        </div>

        <router-link
          to="/products"
          class="text-xs font-semibold text-[#991b1b] hover:text-[#7f1d1d] px-3 py-1.5 rounded-full bg-white/90 border border-amber-200/80 hover:border-red-300 transition flex items-center gap-1 shadow-2xs"
        >
          <span>Tất cả thiết bị</span>
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 18l6-6-6-6"/>
          </svg>
        </router-link>
      </div>

      <!-- 16 Categories Grid: 8 cols on desktop, 4 on mobile -->
      <div class="grid grid-cols-4 sm:grid-cols-6 lg:grid-cols-8 gap-2.5 sm:gap-3">
        <router-link
          v-for="item in featuredCategories"
          :key="item.name"
          :to="item.link"
          class="group flex flex-col items-center justify-start text-center cursor-pointer select-none rounded-xl p-2.5 bg-white/85 hover:bg-white border border-amber-100/90 hover:border-red-300/80 hover:shadow-md transition-all duration-200 hover:-translate-y-0.5"
        >
          <!-- Product Thumbnail Canvas -->
          <div class="relative w-12 h-12 sm:w-14 sm:h-14 rounded-2xl bg-gradient-to-br from-amber-50/90 to-red-50/50 group-hover:from-amber-100/80 group-hover:to-red-100/60 p-1.5 flex items-center justify-center transition-colors">
            <img
              :src="item.img"
              :alt="item.name"
              class="max-w-full max-h-full object-contain transition-transform duration-300 group-hover:scale-105 drop-shadow-2xs"
              loading="lazy"
            />
          </div>

          <!-- Label -->
          <span class="text-[11px] sm:text-xs font-medium text-zinc-700 group-hover:text-[#991b1b] transition-colors line-clamp-2 leading-tight mt-2 max-w-[85px] sm:max-w-[100px]">
            {{ item.name }}
          </span>
        </router-link>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
interface FeaturedCategory {
  name: string
  img: string
  link: string
}

const featuredCategories: FeaturedCategory[] = [
  // Hàng 1
  { name: 'Điện thoại', img: '/categories/phone.png', link: '/products?categoryId=2' },
  { name: 'Máy tính bảng', img: '/categories/tablet.png', link: '/products?categoryId=3' },
  { name: 'Laptop', img: '/categories/laptop.png', link: '/products?categoryId=1' },
  { name: 'Màn hình', img: '/categories/monitor.png', link: '/products?keyword=Màn hình' },
  { name: 'PC - Máy tính để bàn', img: '/categories/pc.png', link: '/products?keyword=PC' },
  { name: 'Phụ kiện', img: '/categories/accessories.png', link: '/products?categoryId=5' },
  { name: 'SIM FPT', img: '/categories/sim.png', link: '/products?keyword=SIM' },
  { name: 'Đồng hồ thông minh', img: '/categories/smartwatch.png', link: '/products?keyword=Watch' },

  // Hàng 2
  { name: 'Tivi', img: '/categories/tv.png', link: '/products?keyword=Tivi' },
  { name: 'Máy lạnh - Điều hòa', img: '/categories/aircon.png', link: '/products?keyword=Điều hòa' },
  { name: 'Máy lọc nước', img: '/categories/water_purifier.png', link: '/products?keyword=Máy lọc nước' },
  { name: 'Robot hút bụi', img: '/categories/robot_vacuum.png', link: '/products?keyword=Robot hút bụi' },
  { name: 'Tủ lạnh', img: '/categories/fridge.png', link: '/products?keyword=Tủ lạnh' },
  { name: 'Quạt điều hòa', img: '/categories/cooler_fan.png', link: '/products?keyword=Quạt điều hòa' },
  { name: 'Máy giặt', img: '/categories/washing_machine.png', link: '/products?keyword=Máy giặt' },
  { name: 'Phần mềm bản quyền', img: '/categories/software.png', link: '/products?keyword=Phần mềm' }
]
</script>
