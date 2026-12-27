<template>
  <div 
    class="relative category-menu"
    ref="menuContainerRef"
    @mouseenter="handleMouseEnter"
    @mouseleave="handleMouseLeave"
  >
    <!-- Trigger Button in Navbar -->
    <button
      type="button"
      @click="toggleMenu"
      class="flex items-center justify-center whitespace-nowrap gap-1.5 min-w-10 h-10 rounded-xl bg-zinc-100 md:h-auto md:gap-2 md:px-3 md:py-2 text-xs font-semibold transition-colors duration-200 cursor-pointer select-none"
      :class="isOpen 
        ? 'text-red-700 md:bg-zinc-900 md:text-white md:shadow-sm'
        : 'md:bg-zinc-100 md:hover:bg-zinc-200/80 text-zinc-800 md:border border-zinc-200/70'"
      title="Danh mục thiết bị công nghệ"
      :aria-expanded="isOpen"
      aria-label="Mở danh mục thiết bị"
    >
      <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
        <line x1="3" y1="6" x2="21" y2="6"/>
        <line x1="3" y1="12" x2="21" y2="12"/>
        <line x1="3" y1="18" x2="21" y2="18"/>
      </svg>
      <span class="category-label">Danh mục</span>
      <svg 
        class="hidden md:block w-3.5 h-3.5 transition-transform duration-200"
        :class="isOpen ? 'rotate-180' : ''" 
        viewBox="0 0 24 24" 
        fill="none" 
        stroke="currentColor" 
        stroke-width="2"
      >
        <polyline points="6 9 12 15 18 9"/>
      </svg>
    </button>

    <!-- Semi-transparent Backdrop Overlay -->
    <Teleport to="body">
      <Transition name="fade">
        <div 
          v-if="isOpen" 
          @click="closeMenu"
          class="fixed inset-0 bg-black/25 backdrop-blur-[2px] z-40"
        ></div>
      </Transition>
    </Teleport>

    <!-- Mega Menu Dropdown Panel -->
    <Transition name="mega-dropdown">
      <div
        v-if="isOpen"
        class="fixed max-lg:top-full left-4 right-4 sm:left-6 sm:right-6 lg:left-auto lg:right-auto lg:absolute lg:top-full lg:pt-2.5 lg:left-0 w-auto lg:w-[980px] xl:w-[1120px] max-w-[calc(100vw-2rem)] z-50"
      >
        <div class="bg-white rounded-2xl border border-amber-200/90 shadow-2xl overflow-hidden">
          <div class="h-1 w-full bg-gradient-to-r from-[#8e1717] via-amber-400 to-[#8e1717]"></div>
        <div class="grid grid-cols-1 lg:grid-cols-12 lg:min-h-[500px] max-h-[calc(100dvh-8rem)] overflow-y-auto lg:overflow-hidden">
          
          <!-- COLUMN 1: Categories Left Sidebar (3 cols = 25%) -->
          <div class="lg:col-span-3 lg:min-h-0 bg-[#fafafc] border-b lg:border-b-0 lg:border-r border-zinc-200/80 p-3 flex flex-col justify-between select-none">
            <div class="space-y-3">
              <!-- Category Header -->
              <div class="space-y-1">
                <div class="px-2 py-1 text-[10px] font-bold uppercase text-zinc-400">
                  Danh mục sản phẩm
                </div>

                <div v-if="loadingMeta && categories.length === 0" class="px-2 py-4 text-xs text-zinc-400">
                  Đang tải danh mục...
                </div>

                <div v-else class="space-y-0.5 max-h-[260px] overflow-y-auto pr-1" @mouseleave="cancelCategoryHover">
                  <button
                    v-for="cat in categories"
                    :key="cat.id"
                    @mouseenter="scheduleCategorySelect(cat.id)"
                    @click="selectCategory(cat.id)"
                    class="w-full flex items-center justify-between px-2.5 py-2 rounded-xl text-xs font-medium transition-colors text-left cursor-pointer"
                    :class="activeCatId === cat.id 
                      ? 'bg-white text-zinc-950 font-bold shadow-xs border border-zinc-200/80' 
                      : 'text-zinc-600 hover:text-zinc-900 hover:bg-zinc-200/50 border border-transparent'"
                  >
                    <div class="flex items-center gap-2.5 min-w-0">
                      <span 
                        class="w-7 h-7 rounded-lg flex items-center justify-center transition-colors shrink-0"
                        :class="activeCatId === cat.id ? 'bg-[#991b1b] text-amber-100' : 'bg-zinc-200/80 text-zinc-700'"
                        v-html="getCategoryIcon(cat)"
                      ></span>
                      <span class="truncate">{{ cat.name }}</span>
                    </div>
                    <svg 
                      class="w-3.5 h-3.5 transition-transform shrink-0"
                      :class="activeCatId === cat.id ? 'text-zinc-900 translate-x-0.5' : 'text-zinc-400'"
                      viewBox="0 0 24 24" 
                      fill="none" 
                      stroke="currentColor" 
                      stroke-width="2"
                    >
                      <polyline points="9 18 15 12 9 6"/>
                    </svg>
                  </button>
                </div>
              </div>

              <!-- Chuyên trang thương hiệu -->
              <div v-if="featuredBrandPortals.length" class="pt-2 border-t border-zinc-200/70 space-y-1.5">
                <div class="px-2 text-[10px] font-bold uppercase text-zinc-400 flex items-center justify-between">
                  <span>Chuyên trang thương hiệu</span>
                </div>

                <div class="grid grid-cols-2 gap-1 px-0.5">
                  <router-link
                    v-for="b in featuredBrandPortals"
                    :key="b.id"
                    :to="`/products?brandId=${b.id}`"
                    @click="closeMenu"
                    class="flex items-center gap-2 px-2 py-1.5 rounded-lg text-xs font-semibold text-zinc-700 hover:text-zinc-950 hover:bg-white transition border border-transparent hover:border-zinc-200/80 shadow-2xs group"
                  >
                    <div class="w-5 h-5 rounded-md bg-white border border-zinc-200/80 flex items-center justify-center shrink-0 p-0.5 overflow-hidden">
                      <img
                        v-if="b.logoUrl && !failedBrandLogos[b.id]"
                        :src="b.logoUrl"
                        :alt="b.name"
                        class="max-h-full max-w-full object-contain"
                        @error="markLogoFailed(b.id)"
                      />
                      <span v-else class="text-[9px] font-bold text-zinc-600">{{ b.name.charAt(0) }}</span>
                    </div>
                    <span class="truncate text-[11px] font-medium">{{ b.name }}</span>
                  </router-link>
                </div>
              </div>
            </div>

            <!-- Bottom Left Footer Link -->
            <div class="pt-2.5 border-t border-zinc-200/70 px-1">
              <router-link
                to="/products"
                @click="closeMenu"
                class="flex items-center justify-between text-xs font-semibold text-zinc-700 hover:text-zinc-950 transition py-1.5 px-2 rounded-lg hover:bg-white"
              >
                <span>Tất cả sản phẩm</span>
                <span class="text-zinc-400">→</span>
              </router-link>
            </div>
          </div>

          <!-- COLUMN 2: Subcategories, Brands & Groups (6 cols) -->
          <div class="lg:col-span-6 xl:col-span-6 lg:min-h-0 p-5 sm:p-6 bg-white overflow-y-auto flex flex-col justify-between">
            <div v-if="currentCat" class="space-y-5">
              <!-- Top Row: "Gợi ý cho bạn" -->
              <div>
                <div class="flex items-center justify-between gap-3 mb-3">
                  <div class="relative inline-flex items-center gap-1.5 text-xs font-bold text-zinc-900">
                    <svg class="w-3.5 h-3.5 text-red-600 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z"/></svg>
                    <span>Gợi ý cho bạn</span>
                    <!-- Delicate Tết branch sprouting next to heading without touching right link -->
                    <span class="hidden sm:inline-flex items-center ml-1 pointer-events-none select-none" aria-hidden="true">
                      <svg class="w-36 h-8 overflow-visible" viewBox="0 0 160 36" fill="none">
                        <path
                          d="M0 18C26 10 52 24 82 20C108 17 132 10 156 19C132 12 108 19 82 22C52 26 26 13 0 16Z"
                          fill="#78350f"
                        />
                        <path d="M44 16C58 9 72 7 88 10C72 9 59 11 46 18Z" fill="#78350f" />
                        <path d="M96 19C110 26 122 29 138 28C123 27 111 24 98 18Z" fill="#78350f" />
                        <path d="M30 15C34 11 39 11 41 13C38 15 34 16 30 15Z" fill="#65a30d" fill-opacity="0.7" />
                        <path d="M122 14C127 10 132 10 134 13C130 15 126 15 122 14Z" fill="#65a30d" fill-opacity="0.7" />
                        <g transform="translate(20, 15) rotate(-10) scale(0.72)">
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fb7185" transform="rotate(72)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" transform="rotate(144)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fb7185" transform="rotate(216)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" transform="rotate(288)" />
                          <circle cx="0" cy="0" r="1.5" fill="#be123c" />
                        </g>
                        <g transform="translate(78, 9) rotate(14) scale(0.7)">
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fbbf24" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#f59e0b" transform="rotate(72)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fbbf24" transform="rotate(144)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#f59e0b" transform="rotate(216)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fbbf24" transform="rotate(288)" />
                          <circle cx="0" cy="0" r="1.5" fill="#b45309" />
                        </g>
                        <g transform="translate(92, 21) rotate(-6) scale(0.8)">
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fb7185" transform="rotate(72)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" transform="rotate(144)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fb7185" transform="rotate(216)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fda4af" transform="rotate(288)" />
                          <circle cx="0" cy="0" r="1.6" fill="#be123c" />
                        </g>
                        <g transform="translate(138, 27) rotate(18) scale(0.68)">
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fde047" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fbbf24" transform="rotate(72)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fde047" transform="rotate(144)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fbbf24" transform="rotate(216)" />
                          <path d="M0 -1.5C-2.5 -5 -2.2 -8.5 0 -8.5C2.2 -8.5 2.5 -5 0 -1.5Z" fill="#fde047" transform="rotate(288)" />
                          <circle cx="0" cy="0" r="1.4" fill="#b45309" />
                        </g>
                        <circle cx="58" cy="18" r="1.8" fill="#fda4af" />
                        <circle cx="152" cy="18" r="1.7" fill="#fbbf24" />
                      </svg>
                    </span>
                  </div>
                  <router-link 
                    :to="`/products?categoryId=${currentCat.id}`" 
                    @click="closeMenu"
                    class="text-[11px] font-medium text-zinc-500 hover:text-zinc-900 transition shrink-0"
                  >
                    Xem tất cả {{ currentCat.name }} →
                  </router-link>
                </div>

                <!-- Brand Cards -->
                <div v-if="currentCatBrands.length" class="flex flex-wrap gap-2">
                  <router-link
                    v-for="brand in currentCatBrands"
                    :key="brand.id"
                    :to="`/products?categoryId=${currentCat.id}&brandId=${brand.id}`"
                    @click="closeMenu"
                    class="h-8 px-3 rounded-xl bg-white hover:bg-zinc-50 border border-zinc-200/90 hover:border-zinc-300 shadow-2xs hover:shadow-xs flex items-center justify-center gap-1.5 py-1 transition-colors cursor-pointer shrink-0"
                    :title="brand.name"
                  >
                    <img 
                      v-if="brand.logoUrl && !failedBrandLogos[brand.id]"
                      :src="brand.logoUrl" 
                      :alt="brand.name" 
                      class="w-4 h-4 object-contain shrink-0"
                      loading="lazy"
                      @error="markLogoFailed(brand.id)"
                    />
                    <span class="text-[11px] font-semibold text-zinc-700 whitespace-nowrap">{{ brand.name }}</span>
                  </router-link>
                </div>
              </div>

              <!-- Feature Highlights (Admin-configured or subcategory fallback) -->
              <div v-if="currentHighlights.length">
                <div class="text-[10px] font-bold text-zinc-400 uppercase mb-2.5">
                  Phân loại đặc sắc
                </div>
                <div class="grid grid-cols-3 sm:grid-cols-5 gap-2">
                  <router-link
                    v-for="(hl, hIdx) in currentHighlights"
                    :key="hIdx"
                    :to="hl.link || `/products?categoryId=${currentCat.id}&keyword=${encodeURIComponent(hl.keyword)}`"
                    @click="closeMenu"
                    class="flex flex-col items-center text-center p-2 rounded-xl bg-zinc-50/80 hover:bg-zinc-100/90 border border-zinc-200/60 hover:border-zinc-300 transition-colors group cursor-pointer"
                  >
                    <div class="w-10 h-10 rounded-xl bg-white flex items-center justify-center mb-1.5 shadow-2xs border border-zinc-100">
                      <span class="w-5 h-5 flex items-center justify-center text-zinc-700" v-html="getHighlightIcon(hl.iconKey)"></span>
                    </div>
                    <span class="text-[11px] font-semibold text-zinc-700 group-hover:text-zinc-950 leading-tight">
                      {{ hl.label }}
                    </span>
                  </router-link>
                </div>
              </div>

              <!-- Multi-column Real Product Groups -->
              <div v-if="currentGroups.length" class="pt-3 border-t border-zinc-100 grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4">
                <div v-for="(group, gIdx) in currentGroups" :key="gIdx" class="space-y-2">
                  <h4 class="text-xs font-bold text-zinc-900">{{ group.title }}</h4>
                  <ul class="space-y-1.5">
                    <li v-for="item in group.items" :key="item.link + item.name">
                      <router-link
                        :to="item.link"
                        @click="closeMenu"
                        class="text-[11px] text-zinc-600 hover:text-zinc-950 hover:underline transition-colors block py-0.5 truncate"
                      >
                        {{ item.name }}
                      </router-link>
                    </li>
                  </ul>
                </div>
              </div>
              <div v-else-if="loadingCategoryProducts[currentCat.id]" class="pt-3 border-t border-zinc-100 text-xs text-zinc-400">
                Đang tải sản phẩm trong {{ currentCat.name }}...
              </div>
            </div>

            <div v-else class="text-xs text-zinc-400 py-8 text-center">
              Chưa có danh mục sản phẩm nào.
            </div>

            <!-- Bottom Quality Assurance -->
            <div class="pt-4 mt-4 border-t border-zinc-100 flex items-center justify-between text-[11px] text-zinc-400">
              <span>Cam kết 100% hàng chính hãng đầy đủ VAT</span>
              <span class="text-emerald-600 font-medium flex items-center gap-1">
                <span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                Sẵn hàng tại kho
              </span>
            </div>
          </div>

          <!-- COLUMN 3: Services & Featured Promo Banner (3 cols) -->
          <div class="lg:col-span-3 xl:col-span-3 lg:min-h-0 bg-zinc-50/60 border-t lg:border-t-0 lg:border-l border-zinc-200/80 p-4 flex flex-col justify-between">
            <!-- Services / Perks List -->
            <div class="space-y-3">
              <div class="text-[11px] font-bold uppercase text-zinc-400 px-1">
                Dịch vụ & Tiện ích
              </div>

              <div class="space-y-1">
                <div 
                  v-for="(service, sIdx) in services" 
                  :key="sIdx"
                  class="flex items-start gap-2.5 p-2 rounded-xl hover:bg-white transition border border-transparent hover:border-zinc-200/60 shadow-2xs"
                >
                  <span class="w-7 h-7 rounded-lg bg-white border border-zinc-200/80 shadow-2xs flex items-center justify-center shrink-0" v-html="service.icon"></span>
                  <div class="min-w-0">
                    <div class="text-xs font-semibold text-zinc-900 leading-snug">{{ service.title }}</div>
                    <div class="text-[10px] text-zinc-500 leading-tight mt-0.5">{{ service.desc }}</div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Dynamic Category Promo Banner Card (Admin-configured or real top product fallback) -->
            <div v-if="currentPromoBanner" class="mt-4 pt-3 border-t border-zinc-200/70">
              <router-link
                :to="currentPromoBanner.link"
                @click="closeMenu"
                class="block relative rounded-xl overflow-hidden group border border-zinc-200 shadow-sm"
              >
                <div class="aspect-[16/10] bg-zinc-900 relative overflow-hidden">
                  <img
                    v-if="currentPromoBanner.imageUrl"
                    :src="currentPromoBanner.imageUrl"
                    :alt="currentPromoBanner.title"
                    class="w-full h-full object-cover transition-transform duration-500 opacity-80 group-hover:opacity-90"
                    loading="lazy"
                  />
                  <div class="absolute inset-0 bg-gradient-to-t from-black/85 via-black/30 to-transparent"></div>
                  
                  <div v-if="currentPromoBanner.tag" class="absolute top-2 left-2">
                    <span class="text-[9px] font-bold uppercase px-2 py-0.5 rounded bg-zinc-900/90 text-white backdrop-blur-md border border-white/20">
                      {{ currentPromoBanner.tag }}
                    </span>
                  </div>

                  <div class="absolute bottom-2 left-2 right-2 text-white">
                    <div class="font-bold text-xs leading-tight drop-shadow-sm truncate">
                      {{ currentPromoBanner.title }}
                    </div>
                    <div v-if="currentPromoBanner.subtitle" class="text-[10px] text-zinc-300 mt-0.5 truncate">
                      {{ currentPromoBanner.subtitle }}
                    </div>
                  </div>
                </div>
              </router-link>
            </div>
          </div>

        </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { catalogApi } from '@/api/catalogApi'
import type { Category, Brand, Product } from '@/types'

const route = useRoute()
const isOpen = ref<boolean>(false)
const menuContainerRef = ref<HTMLElement | null>(null)
const activeCatId = ref<number | null>(null)
const loadingMeta = ref<boolean>(false)
const categories = ref<Category[]>([])
const brands = ref<Brand[]>([])
const productsByCategory = reactive<Record<number, Product[]>>({})
const loadingCategoryProducts = reactive<Record<number, boolean>>({})

let openTimer: ReturnType<typeof setTimeout> | null = null
let closeTimer: ReturnType<typeof setTimeout> | null = null
let categoryHoverTimer: ReturnType<typeof setTimeout> | null = null
let openedByHoverAt = 0

const clearHoverTimers = () => {
  if (openTimer) {
    clearTimeout(openTimer)
    openTimer = null
  }
  if (closeTimer) {
    clearTimeout(closeTimer)
    closeTimer = null
  }
  if (categoryHoverTimer) {
    clearTimeout(categoryHoverTimer)
    categoryHoverTimer = null
  }
}

const loadMenuMetadata = async () => {
  if (loadingMeta.value || categories.value.length > 0) return
  loadingMeta.value = true
  try {
    const [catRes, brandRes] = await Promise.all([
      catalogApi.getCategories(),
      catalogApi.getBrands()
    ])
    if (catRes.success && Array.isArray(catRes.data)) {
      categories.value = catRes.data
      if (categories.value.length > 0 && activeCatId.value == null) {
        activeCatId.value = categories.value[0].id
        void ensureCategoryProducts(categories.value[0].id)
      }
    }
    if (brandRes.success && Array.isArray(brandRes.data)) {
      brands.value = brandRes.data
    }
  } catch (err) {
    console.error('Không thể tải dữ liệu Mega Menu:', err)
  } finally {
    loadingMeta.value = false
  }
}

const ensureCategoryProducts = async (catId: number) => {
  if (productsByCategory[catId] || loadingCategoryProducts[catId]) return
  loadingCategoryProducts[catId] = true
  try {
    const res = await catalogApi.getProducts({ categoryId: catId, page: 0, size: 12 })
    if (res.success && res.data?.content) {
      productsByCategory[catId] = res.data.content
    } else {
      productsByCategory[catId] = []
    }
  } catch {
    productsByCategory[catId] = []
  } finally {
    loadingCategoryProducts[catId] = false
  }
}

const cancelCategoryHover = () => {
  if (categoryHoverTimer) {
    clearTimeout(categoryHoverTimer)
    categoryHoverTimer = null
  }
}

const scheduleCategorySelect = (catId: number) => {
  cancelCategoryHover()
  categoryHoverTimer = setTimeout(() => {
    categoryHoverTimer = null
    selectCategory(catId)
  }, 80)
}

const selectCategory = (catId: number) => {
  cancelCategoryHover()
  activeCatId.value = catId
  void ensureCategoryProducts(catId)
}

const handleMouseEnter = () => {
  if (!window.matchMedia('(hover: hover) and (pointer: fine)').matches) return
  if (closeTimer) {
    clearTimeout(closeTimer)
    closeTimer = null
  }
  if (isOpen.value || openTimer) return
  openTimer = setTimeout(() => {
    openTimer = null
    isOpen.value = true
    openedByHoverAt = Date.now()
    void loadMenuMetadata()
  }, 180)
}

const handleMouseLeave = () => {
  if (openTimer) {
    clearTimeout(openTimer)
    openTimer = null
  }
  cancelCategoryHover()
  if (!isOpen.value) return
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
  closeTimer = setTimeout(() => {
    closeTimer = null
    isOpen.value = false
    openedByHoverAt = 0
  }, 250)
}

const toggleMenu = () => {
  if (openTimer) {
    clearTimeout(openTimer)
    openTimer = null
  }
  if (closeTimer) {
    clearTimeout(closeTimer)
    closeTimer = null
  }
  if (isOpen.value && openedByHoverAt > 0 && Date.now() - openedByHoverAt < 400) {
    openedByHoverAt = 0
    return
  }
  isOpen.value = !isOpen.value
  openedByHoverAt = 0
  if (isOpen.value) {
    void loadMenuMetadata()
  }
}

const closeMenu = () => {
  clearHoverTimers()
  openedByHoverAt = 0
  isOpen.value = false
}

watch(() => route?.fullPath, () => {
  closeMenu()
})

const handleClickOutside = (event: MouseEvent) => {
  if (menuContainerRef.value && !menuContainerRef.value.contains(event.target as Node)) {
    closeMenu()
  }
}

const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape') {
    closeMenu()
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  document.addEventListener('keydown', handleKeydown)
  void loadMenuMetadata()
})

onUnmounted(() => {
  clearHoverTimers()
  openedByHoverAt = 0
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('keydown', handleKeydown)
})

const currentCat = computed<Category | null>(() => {
  if (!categories.value.length) return null
  return categories.value.find(c => c.id === activeCatId.value) || categories.value[0]
})

const featuredBrandPortals = computed(() => brands.value.slice(0, 8))

const currentProducts = computed<Product[]>(() => {
  if (!currentCat.value) return []
  return productsByCategory[currentCat.value.id] || []
})

const currentCatBrands = computed<Brand[]>(() => {
  const map = new Map<number, Brand>()
  for (const p of currentProducts.value) {
    const bId = p.brand?.id
    const bName = p.brand?.name || p.brandName
    if (bId && !map.has(bId)) {
      const matched = brands.value.find(b => b.id === bId)
      if (matched) map.set(bId, matched)
    } else if (bName) {
      const matched = brands.value.find(b => b.name.toLowerCase() === bName.toLowerCase())
      if (matched && !map.has(matched.id)) map.set(matched.id, matched)
    }
  }
  if (map.size > 0) return [...map.values()].slice(0, 6)
  return brands.value.slice(0, 4)
})

const currentHighlights = computed(() => {
  if (!currentCat.value) return []
  const configured = currentCat.value.megaMenuConfig?.highlights || []
  if (configured.length > 0) {
    return configured.slice(0, 5).map(h => ({
      label: h.label,
      keyword: h.keyword,
      iconKey: h.iconKey,
      link: ''
    }))
  }
  const subs = currentCat.value.subCategories || currentCat.value.children || []
  return subs.slice(0, 5).map(sub => ({
    label: sub.name,
    keyword: sub.name,
    iconKey: 'sparkles',
    link: `/products?categoryId=${sub.id}`
  }))
})

const currentGroups = computed(() => {
  if (!currentCat.value) return []
  const groups: { title: string; items: { name: string; link: string }[] }[] = []

  const byBrand = new Map<string, { name: string; link: string }[]>()
  for (const p of currentProducts.value) {
    const brandName = p.brand?.name || p.brandName || 'Sản phẩm nổi bật'
    const list = byBrand.get(brandName) || []
    if (list.length < 4) {
      list.push({ name: p.name, link: `/products/${p.id}` })
      byBrand.set(brandName, list)
    }
  }

  for (const [title, items] of byBrand.entries()) {
    if (groups.length >= 3) break
    groups.push({ title, items })
  }

  const subs = currentCat.value.subCategories || currentCat.value.children || []
  if (subs.length > 0 && groups.length < 3) {
    groups.push({
      title: 'Danh mục con',
      items: subs.slice(0, 4).map(sub => ({
        name: sub.name,
        link: `/products?categoryId=${sub.id}`
      }))
    })
  }

  return groups
})

const formatPrice = (value?: number | null) => {
  if (value == null || isNaN(value)) return 'Liên hệ'
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}

const currentPromoBanner = computed(() => {
  if (!currentCat.value) return null
  const cfg = currentCat.value.megaMenuConfig?.promoBanner
  if (cfg && (cfg.title || cfg.imageUrl)) {
    return {
      tag: cfg.tag || 'NỔI BẬT',
      title: cfg.title || currentCat.value.name,
      subtitle: cfg.subtitle || '',
      imageUrl: cfg.imageUrl || '',
      link: cfg.link || `/products?categoryId=${currentCat.value.id}`
    }
  }
  const topProduct = currentProducts.value[0]
  if (!topProduct) return null
  return {
    tag: 'NỔI BẬT',
    title: topProduct.name,
    subtitle: formatPrice(topProduct.minPrice),
    imageUrl: topProduct.thumbnailUrl || topProduct.images?.[0]?.url || '',
    link: `/products/${topProduct.id}`
  }
})

const services = [
  {
    icon: '<svg class="w-4 h-4 text-emerald-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 4 23 10 17 10"/><polyline points="1 20 1 14 7 14"/><path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/></svg>',
    title: 'Thu cũ đổi mới',
    desc: 'Trợ giá lên tới 3.000.000đ'
  },
  {
    icon: '<svg class="w-4 h-4 text-blue-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>',
    title: 'Giao hỏa tốc 2H',
    desc: 'Miễn phí nội thành siêu tốc'
  },
  {
    icon: '<svg class="w-4 h-4 text-violet-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>',
    title: 'Bảo hành 12 tháng',
    desc: '100% Chính hãng Apple, Samsung'
  },
  {
    icon: '<svg class="w-4 h-4 text-zinc-700" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="4" y="2" width="16" height="20" rx="2" ry="2"/><path d="M9 22v-4h6v4"/><path d="M8 6h.01"/><path d="M16 6h.01"/><path d="M12 6h.01"/><path d="M12 10h.01"/><path d="M12 14h.01"/><path d="M16 10h.01"/><path d="M16 14h.01"/><path d="M8 10h.01"/><path d="M8 14h.01"/></svg>',
    title: 'Khách hàng Doanh nghiệp',
    desc: 'Chiết khấu dự án & hợp đồng'
  }
]

const getCategoryIcon = (cat: Category) => {
  const key = `${cat.slug} ${cat.name}`.toLowerCase()
  if (key.includes('laptop')) {
    return '<svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="2" y1="20" x2="22" y2="20"/></svg>'
  }
  if (key.includes('tablet') || key.includes('bảng')) {
    return '<svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="4" y="2" width="16" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>'
  }
  if (key.includes('âm thanh') || key.includes('tai nghe') || key.includes('audio')) {
    return '<svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 18v-6a9 9 0 0 1 18 0v6"/><path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z"/></svg>'
  }
  if (key.includes('linh kiện') || key.includes('phụ kiện')) {
    return '<svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="4" y="4" width="16" height="16" rx="2"/><rect x="9" y="9" width="6" height="6"/><path d="M9 1v3M15 1v3M9 20v3M15 20v3M20 9h3M20 14h3M1 9h3M1 14h3"/></svg>'
  }
  return '<svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>'
}

const highlightIcons: Record<string, string> = {
  cpu: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="4" y="4" width="16" height="16" rx="2"/><rect x="9" y="9" width="6" height="6"/><path d="M9 1v3M15 1v3M9 20v3M15 20v3M20 9h3M20 14h3M1 9h3M1 14h3"/></svg>',
  zap: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>',
  gamepad: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="6" y1="12" x2="10" y2="12"/><line x1="8" y1="10" x2="8" y2="14"/><line x1="15" y1="13" x2="15.01" y2="13"/><line x1="18" y1="11" x2="18.01" y2="11"/><rect x="2" y="6" width="20" height="12" rx="2"/></svg>',
  monitor: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>',
  laptop: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="12" rx="2"/><line x1="2" y1="20" x2="22" y2="20"/></svg>',
  smartphone: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="5" y="2" width="14" height="20" rx="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>',
  headphones: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 18v-6a9 9 0 0 1 18 0v6"/><path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z"/></svg>',
  sparkles: '<svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>'
}

const getHighlightIcon = (iconKey?: string) => highlightIcons[iconKey || 'sparkles'] || highlightIcons.sparkles

const failedBrandLogos = ref<Record<number, boolean>>({})
const markLogoFailed = (brandId: number) => {
  failedBrandLogos.value[brandId] = true
}
</script>

<style scoped>
@media (width < 768px) {
  .category-menu {
    container-type: inline-size;
    min-width: 40px;
  }
}

@container (width < 100px) {
  .category-label { display: none; }
}

@container (width >= 100px) {
  .category-menu > button { padding-inline: 8px; }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.mega-dropdown-enter-active,
.mega-dropdown-leave-active {
  transition: opacity 0.25s cubic-bezier(0.16, 1, 0.3, 1), transform 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}
.mega-dropdown-enter-from,
.mega-dropdown-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.99);
}
</style>
