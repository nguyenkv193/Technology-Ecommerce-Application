<template>
  <div class="space-y-12 sm:space-y-16">
    <!-- ================= MODERN E-COMMERCE HERO GRID (PHONG VŨ / CELLPHONES STYLE) ================= -->
    <section class="space-y-3.5">
      <!-- 1. Top Trending Keyword Tags Bar -->
      <div class="flex items-center gap-2 py-1 px-1">
        <span class="text-[11px] font-bold text-red-600 uppercase flex items-center gap-1.5 shrink-0">
          <svg class="w-3.5 h-3.5 text-red-600 fill-red-500" viewBox="0 0 24 24" stroke="currentColor" stroke-width="1.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M15.362 5.214A8.252 8.252 0 0 1 12 21 8.25 8.25 0 0 1 6.038 7.047 8.287 8.287 0 0 0 9 9.601a8.983 8.983 0 0 1 3.361-6.867 8.21 8.21 0 0 0 3 2.48Z" />
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 18a3.75 3.75 0 0 0 .495-7.468 5.99 5.99 0 0 0-1.925 3.547 5.975 5.975 0 0 1-2.133-1.001A3.75 3.75 0 0 0 12 18Z" />
          </svg>
          <span>Xu hướng:</span>
        </span>
        <div
          ref="trendingScrollRef"
          class="flex items-center gap-1.5 flex-nowrap overflow-x-auto scrollbar-none flex-1 min-w-0 select-none"
          :class="isTrendingDragging ? 'cursor-grabbing' : 'cursor-grab'"
          @mousedown="onTrendingMouseDown"
          @wheel="onTrendingWheel"
          @click.capture="onTrendingClickCapture"
        >
          <router-link
            v-for="tag in trendingTags"
            :key="tag.label"
            :to="tag.link"
            draggable="false"
            class="px-2.5 py-1 rounded-full text-xs font-medium text-zinc-600 bg-zinc-100 hover:bg-red-50 hover:text-red-600 border border-zinc-200/60 transition-colors whitespace-nowrap shrink-0"
            :class="isTrendingDragging ? 'cursor-grabbing' : 'cursor-pointer'"
          >
            {{ tag.label }}
          </router-link>
        </div>
      </div>


      <!-- 2. Main Hero Slider + Side Promo Banners Grid -->
      <div class="grid grid-cols-1 lg:grid-cols-12 gap-3.5 items-stretch">
        <div 
          class="lg:col-span-8 w-full relative overflow-hidden rounded-2xl border border-zinc-200 bg-amber-50 shadow-xs flex flex-col justify-between h-[280px] sm:h-[380px] lg:h-[420px] group select-none"
          @mouseenter="stopSlideTimer"
          @mouseleave="startSlideTimer"
        >
          <!-- Full-bleed Image Banner Slide with Smooth Cross-Fade Transition -->
          <div class="relative w-full h-full flex-1 overflow-hidden">
            <router-link
              :to="currentSlide.link"
              @click="trackBannerClick(currentSlide)"
              class="absolute inset-0 block w-full h-full cursor-pointer group/slide focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-white"
            >
              <Transition name="hero-slide-fade">
                <img
                  :key="currentSlide.image"
                  :src="currentSlide.image"
                  :alt="currentSlide.title"
                  :class="currentSlide.isTet ? 'object-[54%_center] sm:object-center' : 'object-center'"
                  class="absolute inset-0 w-full h-full object-cover"
                  loading="eager"
                />
              </Transition>

              <template v-if="currentSlide.isTet">
                <div class="absolute inset-0 bg-gradient-to-r from-white/95 via-white/80 sm:via-white/65 to-transparent pointer-events-none"></div>
                <div class="absolute inset-0 z-10 p-4 sm:p-7 lg:p-9 pointer-events-none">
                  <div class="flex h-full max-w-[58%] flex-col items-start justify-between sm:max-w-[54%]">
                    <div class="inline-flex items-center gap-1.5 drop-shadow-md">
                      <img src="/logo.png" alt="" class="h-9 w-9 object-contain sm:h-11 sm:w-11" />
                      <span class="bg-gradient-to-r from-[#0B52B2] via-[#0877D5] to-[#168FDF] bg-clip-text text-[11px] font-black tracking-wide text-transparent sm:text-xs">TECHSTORE</span>
                    </div>
                    <div :key="currentSlide.title" class="hero-copy space-y-2.5 sm:space-y-3">
                      <div class="text-[9px] font-extrabold uppercase tracking-[0.18em] text-[#946200] sm:text-[11px]">Tết rộn ràng · Công nghệ sẵn sàng</div>
                      <h2 class="min-h-[3.3em] max-w-[15ch] text-[clamp(18px,5.5vw,22px)] font-black leading-[1.1] tracking-tight text-[#12345b] sm:text-3xl lg:text-[42px]">{{ currentSlide.title }}</h2>
                      <p v-if="currentSlide.subtitle" class="min-h-[3.25em] max-w-[28ch] text-[10px] font-medium leading-relaxed text-[#334a63] sm:text-sm">{{ currentSlide.subtitle }}</p>
                      <span class="inline-flex items-center gap-2 rounded-full border border-[#0B52B2]/20 bg-[#0B52B2] px-3 py-1.5 text-[10px] font-extrabold text-white shadow-md transition-transform group-hover/slide:translate-x-1 sm:px-4 sm:py-2 sm:text-xs">
                        Khám phá<span class="hidden sm:inline">công nghệ</span> <span aria-hidden="true">→</span>
                      </span>
                    </div>
                  </div>
                </div>
              </template>
              <template v-else>
                <div class="absolute bottom-5 left-5 sm:left-7 right-5 sm:right-36 z-10 pointer-events-none">
                  <div class="inline-flex items-center px-3.5 py-1.5 rounded-full bg-black/65 backdrop-blur-md border border-white/20 text-white text-xs font-semibold max-w-full shadow-md">
                    <span class="truncate font-sans">{{ currentSlide.title }}</span>
                  </div>
                </div>
              </template>
            </router-link>
          </div>

          <!-- Prev / Next Navigation Arrows (Smooth hover reveal) -->
          <button 
            type="button"
            @click.stop="prevSlide"
            class="max-lg:hidden absolute left-3.5 top-1/2 -translate-y-1/2 z-20 w-11 h-11 rounded-full bg-black/40 hover:bg-black/75 backdrop-blur-md text-white border border-white/20 flex items-center justify-center opacity-0 group-hover:opacity-100 focus-visible:opacity-100 transition-colors duration-200 active:scale-95 shadow-xl cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white"
            aria-label="Slide trước"
          >
            <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="15 18 9 12 15 6"/></svg>
          </button>
          <button 
            type="button"
            @click.stop="nextSlide"
            class="max-lg:hidden absolute right-3.5 top-1/2 -translate-y-1/2 z-20 w-11 h-11 rounded-full bg-black/40 hover:bg-black/75 backdrop-blur-md text-white border border-white/20 flex items-center justify-center opacity-0 group-hover:opacity-100 focus-visible:opacity-100 transition-colors duration-200 active:scale-95 shadow-xl cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white"
            aria-label="Slide tiếp theo"
          >
            <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="9 18 15 12 9 6"/></svg>
          </button>

          <!-- Bottom Navigation Indicators (Dots & Active Pill) -->
          <div class="absolute max-sm:top-5 sm:bottom-5 right-4 sm:right-7 z-20 flex items-center gap-2 px-3 py-1.5 rounded-full bg-black/60 backdrop-blur-md border border-white/20 shadow-md">
            <button
              v-for="(slide, sIdx) in featuredSlides"
              :key="slide.id"
              type="button"
              @click.stop="goToSlide(sIdx)"
              class="h-2 rounded-full transition-colors duration-300 cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white"
              :class="currentSlideIndex === sIdx ? 'w-7 bg-red-500' : 'w-2 bg-white/40 hover:bg-white/75'"
              :aria-label="`Chuyển tới slide ${sIdx + 1}: ${slide.title}`"
              :title="slide.title"
            ></button>
          </div>
        </div>

        <!-- Side Promo Banners (SIDE_PROMO) -->
        <div class="lg:col-span-4 grid grid-cols-2 lg:grid-cols-1 gap-3.5 lg:h-[420px]">
          <component
            :is="isExternalUrl(promo.link) ? 'a' : 'router-link'"
            v-for="promo in sidePromoBanners.slice(0, 2)"
            :key="promo.id"
            :to="!isExternalUrl(promo.link) ? promo.link : undefined"
            :href="isExternalUrl(promo.link) ? promo.link : undefined"
            :target="isExternalUrl(promo.link) ? '_blank' : undefined"
            :rel="isExternalUrl(promo.link) ? 'noopener noreferrer' : undefined"
            @click="trackBannerClick(promo)"
            class="relative overflow-hidden rounded-2xl border border-zinc-200 bg-zinc-950 shadow-xs h-[140px] sm:h-[180px] lg:h-full group focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-zinc-900 focus-visible:ring-offset-2"
          >
            <img
              :src="promo.image"
              :alt="promo.title"
              class="w-full h-full object-cover object-center transition-opacity duration-300 group-hover:opacity-90"
              loading="eager"
            />
            <template v-if="promo.isTet">
              <div class="absolute inset-0 bg-gradient-to-r from-white/95 via-white/78 to-white/5 pointer-events-none"></div>
              <div class="absolute inset-0 flex flex-col justify-between p-3 sm:p-4 pointer-events-none">
                <span class="inline-flex self-start items-center gap-1 drop-shadow-md">
                  <img src="/logo.png" alt="" class="h-7 w-7 object-contain" />
                  <span class="bg-gradient-to-r from-[#0B52B2] via-[#0877D5] to-[#168FDF] bg-clip-text text-[9px] font-black tracking-wide text-transparent">TECHSTORE</span>
                </span>
                <div class="max-w-[92%] space-y-1">
                  <div class="text-[8px] font-bold uppercase tracking-[0.15em] text-[#946200]">Tết công nghệ</div>
                  <div class="text-xs font-extrabold leading-snug text-[#12345b] sm:text-sm line-clamp-2">{{ promo.title }}</div>
                  <div class="text-[9px] font-bold text-[#34526f] sm:text-[10px]">Khám phá ngay <span aria-hidden="true">→</span></div>
                </div>
              </div>
            </template>
            <template v-else>
              <div class="absolute inset-x-0 bottom-0 h-24 bg-gradient-to-t from-black/85 via-black/35 to-transparent pointer-events-none"></div>
              <div class="absolute bottom-3 left-3.5 right-3.5 flex items-end justify-between gap-2 pointer-events-none">
                <span class="text-xs sm:text-sm font-semibold text-white leading-snug line-clamp-2">{{ promo.title }}</span>
                <span class="text-xs font-semibold text-white/90 shrink-0" aria-hidden="true">→</span>
              </div>
            </template>
          </component>
        </div>
      </div>

      <!-- 3. Minimalist Brand Trust & Service Guarantee Bar -->
      <div class="rounded-2xl border border-zinc-200/80 bg-white p-3.5 sm:p-4 shadow-sm">
        <div class="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4 divide-y sm:divide-y-0 divide-zinc-100">
          <!-- Item 1: 100% Chính Hãng -->
          <div class="flex items-center gap-3 p-2 rounded-xl transition-colors duration-200 hover:bg-zinc-50 group">
            <svg class="w-5 h-5 text-zinc-700 group-hover:text-red-600 shrink-0 transition-colors" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              <polyline points="9 12 11 14 15 10"/>
            </svg>
            <div class="min-w-0">
              <div class="text-xs sm:text-sm font-bold text-zinc-900 tracking-tight group-hover:text-red-600 transition-colors">100% Chính Hãng</div>
              <div class="text-[11px] text-zinc-500 truncate">Ủy quyền & bảo đảm nguồn gốc</div>
            </div>
          </div>

          <!-- Item 2: Giao Hỏa Tốc 2H -->
          <div class="flex items-center gap-3 p-2 rounded-xl transition-colors duration-200 hover:bg-zinc-50 group pt-3 sm:pt-2">
            <svg class="w-5 h-5 text-zinc-700 group-hover:text-red-600 shrink-0 transition-colors" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
            </svg>
            <div class="min-w-0">
              <div class="text-xs sm:text-sm font-bold text-zinc-900 tracking-tight group-hover:text-red-600 transition-colors">Giao Hỏa Tốc 2H</div>
              <div class="text-[11px] text-zinc-500 truncate">Nội thành miễn phí từ 500K</div>
            </div>
          </div>

          <!-- Item 3: Bảo Hành 12 Tháng -->
          <div class="flex items-center gap-3 p-2 rounded-xl transition-colors duration-200 hover:bg-zinc-50 group pt-3 sm:pt-2">
            <svg class="w-5 h-5 text-zinc-700 group-hover:text-red-600 shrink-0 transition-colors" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
            </svg>
            <div class="min-w-0">
              <div class="text-xs sm:text-sm font-bold text-zinc-900 tracking-tight group-hover:text-red-600 transition-colors">Bảo Hành 12 Tháng</div>
              <div class="text-[11px] text-zinc-500 truncate">Toàn diện tại TTBH ủy quyền</div>
            </div>
          </div>

          <!-- Item 4: Đổi Mới 30 Ngày -->
          <div class="flex items-center gap-3 p-2 rounded-xl transition-colors duration-200 hover:bg-zinc-50 group pt-3 sm:pt-2">
            <svg class="w-5 h-5 text-zinc-700 group-hover:text-red-600 shrink-0 transition-colors" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="23 4 23 10 17 10"/>
              <polyline points="1 20 1 14 7 14"/>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
            </svg>
            <div class="min-w-0">
              <div class="text-xs sm:text-sm font-bold text-zinc-900 tracking-tight group-hover:text-red-600 transition-colors">Đổi Mới 30 Ngày</div>
              <div class="text-[11px] text-zinc-500 truncate">Lỗi phần cứng 1-đổi-1 an tâm</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Danh Mục Nổi Bật (FPT Shop Style) -->
    <FeaturedCategoriesGrid />

    <!-- Gợi ý Dành Cho Bạn -->
    <RecommendationCarousel
      title="Gợi Ý Dành Riêng Cho Bạn"
      subtitle="Những thiết bị được chọn lọc phù hợp với sở thích của bạn"
      badge="Dành cho bạn"
      :items="personalizedProducts"
      :loading="loadingPersonalized"
    >
      <template #action>
        <router-link to="/products" class="catalog-shelf-link">Khám phá thêm <span aria-hidden="true">→</span></router-link>
      </template>
    </RecommendationCarousel>

    <!-- Sản phẩm Nổi Bật -->
    <RecommendationCarousel
      title="Sản Phẩm Bán Chạy"
      subtitle="Các sản phẩm bán nhiều nhất từ đơn hàng đã giao và thanh toán"
      badge="Nổi bật"
      :items="bestSellerProducts"
      :loading="loadingBestSellers"
      :show-best-seller-badge="true"
      empty-message="Chưa có dữ liệu bán chạy từ đơn hàng đã giao và thanh toán. Bạn có thể khám phá các sản phẩm bên dưới."
      :error-message="bestSellerError"
      @retry="loadBestSellers"
    >
      <template #action>
        <router-link to="/products" class="catalog-shelf-link">Khám phá sản phẩm <span aria-hidden="true">→</span></router-link>
      </template>
    </RecommendationCarousel>

    <!-- Mid-Page Promotional Banners (BOTTOM_CARD) -->
    <section v-if="bottomPromoBanners.length > 0" aria-label="Ưu đãi & Khuyến mãi nổi bật" class="space-y-3">
      <div class="flex items-center justify-between gap-2">
        <div>
          <h2 class="text-lg sm:text-xl font-bold text-zinc-900 tracking-tight">Ưu Đãi Nổi Bật</h2>
          <p class="text-xs text-zinc-500 mt-0.5">Chương trình khuyến mãi và bộ sưu tập đang diễn ra</p>
        </div>
        <router-link to="/products" class="catalog-shelf-link">
          Xem tất cả <span aria-hidden="true">→</span>
        </router-link>
      </div>
      <div class="relative overflow-hidden rounded-2xl select-none pointer-events-none">
        <div class="flex w-max promo-marquee-track">
          <div
            v-for="copy in 2"
            :key="copy"
            :aria-hidden="copy === 2 ? 'true' : undefined"
            class="flex shrink-0 gap-4 pr-4"
          >
            <div
              v-for="card in promoMarqueeItems"
              :key="`${copy}-${card.id}`"
              class="relative overflow-hidden rounded-2xl border border-zinc-200 bg-zinc-950 shadow-xs h-40 sm:h-44 w-[290px] sm:w-[360px] lg:w-[400px] shrink-0"
            >
              <img
                :src="card.image"
                :alt="copy === 1 ? card.title : ''"
                class="w-full h-full object-cover object-center"
                loading="lazy"
                draggable="false"
              />
              <template v-if="card.isTet">
                <div class="absolute inset-0 bg-gradient-to-r from-white/95 via-white/78 to-white/5"></div>
                <div class="absolute inset-0 flex flex-col justify-between p-3.5 sm:p-4">
                  <span class="inline-flex self-start items-center gap-1 drop-shadow-md">
                    <img src="/logo.png" alt="" class="h-7 w-7 object-contain" />
                    <span class="bg-gradient-to-r from-[#0B52B2] via-[#0877D5] to-[#168FDF] bg-clip-text text-[9px] font-black tracking-wide text-transparent">TECHSTORE</span>
                  </span>
                  <div class="max-w-[90%]">
                    <div class="mb-1 text-[8px] font-bold uppercase tracking-[0.15em] text-[#946200]">Tết công nghệ</div>
                    <span class="text-sm font-extrabold leading-snug text-[#12345b] line-clamp-2">{{ card.title }}</span>
                  </div>
                </div>
              </template>
              <template v-else>
                <div class="absolute inset-x-0 bottom-0 h-24 bg-gradient-to-t from-black/85 via-black/35 to-transparent"></div>
                <div class="absolute bottom-3.5 left-4 right-4">
                  <span class="text-sm font-semibold text-white leading-snug line-clamp-2">{{ card.title }}</span>
                </div>
              </template>
            </div>
          </div>
        </div>
      </div>
    </section>

    <template v-for="shelf in catalogShelves" :key="shelf.key">
      <RecommendationCarousel
        v-if="shelf.key === 'newest' || shelf.loading || shelf.error || shelf.products.length > 0"
        :title="shelf.title"
        :subtitle="shelf.subtitle"
        :badge="shelf.key === 'newest' ? 'Mới lên kệ' : 'Khám phá'"
        :items="shelf.products"
        :loading="shelf.loading"
        :error-message="shelf.error"
        empty-message="Chưa có sản phẩm trong danh sách này. Vui lòng quay lại sau."
        @retry="retryCatalogShelf(shelf)"
      >
        <template #action>
          <router-link :to="shelf.href" :aria-label="`Xem tất cả: ${shelf.title}`" class="catalog-shelf-link">
            Xem tất cả <span aria-hidden="true">→</span>
          </router-link>
        </template>
      </RecommendationCarousel>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import RecommendationCarousel from '@/components/RecommendationCarousel.vue'
import FeaturedCategoriesGrid from '@/components/FeaturedCategoriesGrid.vue'
import { recommendationApi } from '@/api/recommendationApi'
import { catalogApi } from '@/api/catalogApi'
import { bannerApi } from '@/api/bannerApi'
import { behaviorApi } from '@/api/behaviorApi'
import { useAuthStore } from '@/stores/auth'
import type { Product, Category } from '@/types'

const authStore = useAuthStore()

type EnrichedProduct = Product & { reason?: string; aiScore?: number }

const personalizedProducts = ref<EnrichedProduct[]>([])
const bestSellerProducts = ref<EnrichedProduct[]>([])
const loadingPersonalized = ref<boolean>(false)
const loadingBestSellers = ref<boolean>(true)
const bestSellerError = ref('')

interface CatalogShelf {
  key: string
  title: string
  subtitle: string
  categorySlugs: string[]
  categoryId?: number
  href: string
  products: Product[]
  loading: boolean
  error: string
}

const catalogShelves = ref<CatalogShelf[]>([
  { key: 'newest', title: 'Sản Phẩm Mới Lên Kệ', subtitle: 'Những sản phẩm vừa được cập nhật trong cửa hàng', categorySlugs: [] },
  { key: 'phones', title: 'Điện Thoại', subtitle: 'Khám phá các dòng điện thoại và cấu hình đang có tại TechStore', categorySlugs: ['dien-thoai'] },
  { key: 'laptops', title: 'Laptop', subtitle: 'Tìm chiếc laptop phù hợp cho công việc, học tập và giải trí', categorySlugs: ['laptop'] },
  { key: 'tablets', title: 'Máy Tính Bảng', subtitle: 'Thiết bị gọn nhẹ cho học tập, sáng tạo và sử dụng hằng ngày', categorySlugs: ['may-tinh-bang'] },
  { key: 'accessories', title: 'Linh Kiện & Phụ Kiện', subtitle: 'Hoàn thiện góc làm việc và nâng cấp trải nghiệm của bạn', categorySlugs: ['linh-kien-phu-kien'] },
  { key: 'audio', title: 'Tai Nghe & Âm Thanh', subtitle: 'Khám phá các thiết bị nghe nhạc và giải trí', categorySlugs: ['tai-nghe', 'am-thanh'] }
].map(shelf => ({ ...shelf, href: '/products', products: [], loading: true, error: '' })))

const flattenCategories = (categories: Category[]): Category[] =>
  categories.flatMap(category => [category, ...flattenCategories(category.children ?? [])])

const loadCatalogShelf = async (shelf: CatalogShelf) => {
  shelf.loading = true
  shelf.error = ''
  try {
    const res = await catalogApi.getProducts({
      page: 0, size: 10, status: 'ACTIVE', sortBy: 'createdAt', sortDirection: 'DESC',
      ...(shelf.categoryId !== undefined ? { categoryId: shelf.categoryId } : {})
    })
    if (!res.success) throw new Error('Catalog request failed')
    shelf.products = res.data.content
  } catch {
    shelf.error = 'Chưa thể tải danh sách sản phẩm. Vui lòng thử lại.'
  } finally {
    shelf.loading = false
  }
}

const loadCategoryShelves = async () => {
  const shelves = catalogShelves.value.filter(shelf => shelf.categorySlugs.length > 0)
  shelves.forEach(shelf => { shelf.loading = true; shelf.error = '' })
  try {
    const res = await catalogApi.getCategories()
    if (!res.success) throw new Error('Categories request failed')
    const categories = flattenCategories(res.data)
    await Promise.allSettled(shelves.map(async shelf => {
      const category = shelf.categorySlugs.map(slug => categories.find(item => item.slug === slug)).find(Boolean)
      if (!category) {
        shelf.products = []
        shelf.loading = false
        return
      }
      shelf.categoryId = category.id
      shelf.href = `/products?categoryId=${category.id}`
      await loadCatalogShelf(shelf)
    }))
  } catch {
    shelves.forEach(shelf => {
      shelf.loading = false
      shelf.error = 'Chưa thể tải danh mục sản phẩm. Vui lòng thử lại.'
    })
  }
}

const retryCatalogShelf = (shelf: CatalogShelf) => {
  if (shelf.categorySlugs.length > 0 && shelf.categoryId === undefined) {
    void loadCategoryShelves()
  } else {
    void loadCatalogShelf(shelf)
  }
}

// ================= E-COMMERCE HERO GRID DATA (ADMIN-READY) =================
// Top Trending Keyword Tags (Tự động tải từ hành vi người dùng)
interface TrendingTag {
  label: string
  link: string
  count?: number
}

const trendingTags = ref<TrendingTag[]>([
  { label: 'iPhone 16 Pro Max', link: '/products?keyword=iPhone+16' },
  { label: 'Laptop AI 2026', link: '/products?keyword=AI' },
  { label: 'MacBook Air M3', link: '/products?keyword=MacBook' },
  { label: 'Màn Hình 144Hz', link: '/products?keyword=Màn+hình' },
  { label: 'PC Gaming ROG', link: '/products?keyword=ROG' },
  { label: 'Bàn Phím Cơ', link: '/products?keyword=Bàn+phím' },
  { label: 'Tai Nghe ANC', link: '/products?keyword=Tai+nghe' },
  { label: 'Back to School 50%', link: '/products?keyword=Khuyen+mai' }
])

const loadTrendingKeywords = async () => {
  try {
    const res = await behaviorApi.getTrendingKeywords(8, 7)
    if (res.success && res.data && res.data.length > 0) {
      trendingTags.value = res.data.map(item => ({
        label: item.keyword,
        link: item.link,
        count: item.searchCount
      }))
    }
  } catch (err) {
    // Keep defaults on network/api error
  }
}

const trendingScrollRef = ref<HTMLElement | null>(null)
const isTrendingDragging = ref(false)
let trendingDragStartX = 0
let trendingDragStartScrollLeft = 0
let trendingDidDrag = false

const onTrendingMouseMove = (e: MouseEvent) => {
  const el = trendingScrollRef.value
  if (!el) return
  const dx = e.pageX - trendingDragStartX
  if (Math.abs(dx) > 4) {
    isTrendingDragging.value = true
    trendingDidDrag = true
  }
  if (isTrendingDragging.value) {
    el.scrollLeft = trendingDragStartScrollLeft - dx
  }
}

const stopTrendingDrag = () => {
  window.removeEventListener('mousemove', onTrendingMouseMove)
  window.removeEventListener('mouseup', stopTrendingDrag)
  isTrendingDragging.value = false
  if (trendingDidDrag) {
    setTimeout(() => {
      trendingDidDrag = false
    }, 0)
  }
}

const onTrendingMouseDown = (e: MouseEvent) => {
  if (e.button !== 0 || !trendingScrollRef.value) return
  trendingDragStartX = e.pageX
  trendingDragStartScrollLeft = trendingScrollRef.value.scrollLeft
  trendingDidDrag = false
  window.addEventListener('mousemove', onTrendingMouseMove)
  window.addEventListener('mouseup', stopTrendingDrag)
}

const onTrendingClickCapture = (e: MouseEvent) => {
  if (trendingDidDrag) {
    e.preventDefault()
    e.stopPropagation()
  }
}

const onTrendingWheel = (e: WheelEvent) => {
  const el = trendingScrollRef.value
  if (!el || el.scrollWidth <= el.clientWidth) return
  if (Math.abs(e.deltaY) > Math.abs(e.deltaX)) {
    e.preventDefault()
    el.scrollLeft += e.deltaY
  }
}

// Flagship Showcase & Promo Banners
interface FeaturedSlide {
  id: number
  title: string
  subtitle?: string
  image: string
  link: string
  isLive?: boolean
  isTet?: boolean
}

const sidePromoBanners = ref<FeaturedSlide[]>([
  {
    id: -101,
    title: 'Bật ý tưởng mới cùng laptop',
    subtitle: 'Góc làm việc mới, cảm hứng mới',
    image: '/banners/tet-laptop-bright.png',
    link: '/products?keyword=Laptop',
    isTet: true
  },
  {
    id: -102,
    title: 'Sắc xuân rộn ràng, chất game cuốn hút',
    subtitle: 'Gaming gear & âm thanh',
    image: '/banners/tet-gaming-bright.png',
    link: '/products?keyword=Gaming',
    isTet: true
  }
])

const bottomPromoBanners = ref<FeaturedSlide[]>([
  {
    id: -201,
    title: 'Lên đời thiết bị, đón xuân rực rỡ',
    subtitle: 'Điện thoại, tablet & phụ kiện',
    image: '/banners/tet-devices-bright.png',
    link: '/products?keyword=Điện+thoại',
    isTet: true
  },
  {
    id: -202,
    title: 'Rộn sắc xuân, trọn chất game',
    subtitle: 'Màn hình, gaming gear & âm thanh',
    image: '/banners/tet-gaming-bright.png',
    link: '/products?keyword=Gaming',
    isTet: true
  },
  {
    id: -203,
    title: 'Nhà gọn Tết, thảnh thơi du xuân',
    subtitle: 'Thiết bị nhà thông minh cho mùa sum vầy',
    image: '/banners/tet-smarthome-bright.png',
    link: '/products?keyword=Nhà+thông+minh',
    isTet: true
  }
])

const promoMarqueeItems = computed(() => bottomPromoBanners.value.slice(0, 3))

const isExternalUrl = (url?: string): boolean => Boolean(url && /^https?:\/\//i.test(url))

const trackBannerClick = (banner: FeaturedSlide) => {
  if (banner.isLive && banner.id > 0) {
    void bannerApi.recordClick(banner.id).catch(() => {})
  }
}

const featuredSlides = ref<FeaturedSlide[]>([
  {
    id: 3,
    title: 'Tết lên đời công nghệ cùng MacBook Pro',
    subtitle: 'Góc làm việc mới, cảm hứng mới',
    image: '/banners/tet-laptop-bright.png',
    link: '/products/3',
    isTet: true
  },
  {
    id: 1,
    title: 'Mở lộc đầu năm, sắm công nghệ mới',
    subtitle: 'Điện thoại, tablet & phụ kiện cho nhịp sống mới',
    image: '/banners/tet-devices-bright.png',
    link: '/products?keyword=Điện+thoại',
    isTet: true
  },
  {
    id: 5,
    title: 'Rộn sắc xuân, trọn chất game',
    subtitle: 'Màn hình, gaming gear & âm thanh',
    image: '/banners/tet-gaming-bright.png',
    link: '/products?keyword=Gaming',
    isTet: true
  },
  {
    id: 7,
    title: 'Nhà gọn Tết, thảnh thơi du xuân',
    subtitle: 'Thiết bị nhà thông minh cho mùa sum vầy',
    image: '/banners/tet-smarthome-bright.png',
    link: '/products?keyword=Nhà+thông+minh',
    isTet: true
  }
])

const currentSlideIndex = ref<number>(0)
const slideProgress = ref<number>(0)
let slideTimer: any = null
const SLIDE_DURATION = 5000 // 5 seconds per slide
const TICK_INTERVAL = 50

const currentSlide = computed(() => {
  return featuredSlides.value[currentSlideIndex.value] || featuredSlides.value[0]
})

const nextSlide = () => {
  currentSlideIndex.value = (currentSlideIndex.value + 1) % featuredSlides.value.length
  slideProgress.value = 0
}

const prevSlide = () => {
  currentSlideIndex.value = (currentSlideIndex.value - 1 + featuredSlides.value.length) % featuredSlides.value.length
  slideProgress.value = 0
}

const goToSlide = (idx: number) => {
  currentSlideIndex.value = idx
  slideProgress.value = 0
}

const startSlideTimer = () => {
  stopSlideTimer()
  slideTimer = setInterval(() => {
    slideProgress.value += (TICK_INTERVAL / SLIDE_DURATION) * 100
    if (slideProgress.value >= 100) {
      slideProgress.value = 0
      nextSlide()
    }
  }, TICK_INTERVAL)
}

const stopSlideTimer = () => {
  if (slideTimer !== null) {
    clearInterval(slideTimer)
    slideTimer = null
  }
}

const formatCurrency = (value?: number | null): string => {
  if (!value || isNaN(value)) return 'Liên hệ'
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}



const seasonalSeedOverrides = [
  { match: 'photo-1517336714731-489689fd1ca8', title: 'Tết lên đời công nghệ cùng MacBook Pro', subtitle: 'Góc làm việc mới, cảm hứng mới', image: '/banners/tet-laptop-bright.png', link: '/products/3' },
  { match: 'photo-1695048133142-1a20484d2569', title: 'Mở lộc đầu năm, sắm công nghệ mới', subtitle: 'Điện thoại, tablet & phụ kiện cho nhịp sống mới', image: '/banners/tet-devices-bright.png', link: '/products?keyword=Điện+thoại' },
  { match: 'photo-1603302576837-37561b2e2302', title: 'Rộn sắc xuân, trọn chất game', subtitle: 'Màn hình, gaming gear & âm thanh', image: '/banners/tet-gaming-bright.png', link: '/products?keyword=Gaming' },
  { match: 'photo-1505740420928-5e560c06d30e', title: 'Sắc xuân rộn ràng, chất âm cuốn hút', subtitle: 'Tai nghe & thiết bị giải trí cho mùa sum vầy', image: '/banners/tet-gaming-bright.png', link: '/products?keyword=Tai+nghe' },
  { match: 'photo-1523240795612-9a054b0db644', title: 'Bật ý tưởng mới cùng laptop', subtitle: 'Góc học tập và làm việc cho năm mới', image: '/banners/tet-laptop-bright.png', link: '/products?keyword=Laptop' },
  { match: 'photo-1607082348824-0a96f2a4b9da', title: 'Sắc xuân rộn ràng, chất game cuốn hút', subtitle: 'Gaming gear & âm thanh', image: '/banners/tet-gaming-bright.png', link: '/products?keyword=Gaming' },
  { match: '/banners/promo-apple.jpg', title: 'Lên đời thiết bị, đón xuân rực rỡ', subtitle: 'Điện thoại, tablet & phụ kiện', image: '/banners/tet-devices-bright.png', link: '/products?keyword=Điện+thoại' },
  { match: '/banners/promo-gaming.jpg', title: 'Rộn sắc xuân, trọn chất game', subtitle: 'Màn hình, gaming gear & âm thanh', image: '/banners/tet-gaming-bright.png', link: '/products?keyword=Gaming' },
  { match: '/banners/promo-audio.jpg', title: 'Sắc xuân rộn ràng, chất âm cuốn hút', subtitle: 'Tai nghe & thiết bị giải trí cho mùa sum vầy', image: '/banners/tet-devices-bright.png', link: '/products?keyword=Tai+nghe' }
]

const mapBannerToSlide = (b: { id: number; title: string; imageUrl: string; linkUrl: string }): FeaturedSlide => {
  const seasonalContent = seasonalSeedOverrides.find(({ match }) => b.imageUrl.includes(match))

  return {
    id: b.id,
    title: seasonalContent?.title || b.title,
    subtitle: seasonalContent?.subtitle,
    image: seasonalContent?.image || b.imageUrl,
    link: b.linkUrl && b.linkUrl !== '#' ? b.linkUrl : seasonalContent?.link || '/products',
    isLive: true,
    isTet: Boolean(seasonalContent)
  }
}

const loadBannersByPosition = async (position: string, target: { value: FeaturedSlide[] }) => {
  try {
    const res = await bannerApi.getActiveBanners(position)
    if (res.success && res.data && res.data.length > 0) {
      target.value = res.data.map(mapBannerToSlide)
    }
  } catch {
    // Keep fallback banners when API is unavailable or empty
  }
}

const loadHeroBanners = () =>
  Promise.allSettled([
    loadBannersByPosition('HERO_SLIDER', featuredSlides),
    loadBannersByPosition('SIDE_PROMO', sidePromoBanners),
    loadBannersByPosition('BOTTOM_CARD', bottomPromoBanners)
  ])

const loadBestSellers = async () => {
  loadingBestSellers.value = true
  bestSellerError.value = ''
  try {
    const res = await catalogApi.getBestSellers(10)
    bestSellerProducts.value = res.data
  } catch (error) {
    bestSellerProducts.value = []
    bestSellerError.value = 'Chưa thể tải sản phẩm bán chạy. Vui lòng thử lại.'
    console.error('Không thể tải sản phẩm bán chạy:', error)
  } finally {
    loadingBestSellers.value = false
  }
}

let personalizedRequestId = 0
const loadPersonalized = async () => {
  const requestId = ++personalizedRequestId
  loadingPersonalized.value = true
  personalizedProducts.value = []
  try {
    const res = await recommendationApi.getPersonalized(10)
    if (requestId !== personalizedRequestId) return
    personalizedProducts.value = res.data.recommendations.map(item => ({
      ...item.product,
      reason: item.reason,
      aiScore: item.score ?? undefined
    }))
  } catch (error) {
    if (requestId === personalizedRequestId) console.error('Không thể tải gợi ý sản phẩm:', error)
  } finally {
    if (requestId === personalizedRequestId) loadingPersonalized.value = false
  }
}

watch(() => authStore.token, loadPersonalized, { immediate: true })

onMounted(() => {
  void loadHeroBanners()
  void loadTrendingKeywords()
  loadBestSellers()
  const newest = catalogShelves.value.find(shelf => shelf.key === 'newest')
  if (newest) void loadCatalogShelf(newest)
  void loadCategoryShelves()
  startSlideTimer()
})

onUnmounted(() => {
  personalizedRequestId++
  stopSlideTimer()
  stopTrendingDrag()
})
</script>

<style scoped>
.catalog-shelf-link {
 @apply inline-flex items-center justify-center gap-1.5 self-start sm:self-auto shrink-0 rounded-full border border-zinc-200/90 bg-white px-3.5 py-1.5 text-xs font-semibold text-zinc-700 shadow-sm transition-colors hover:border-zinc-300 hover:text-red-600 hover:bg-zinc-50 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-zinc-900 focus-visible:ring-offset-2;
}

/* Card Slide Transition */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.35s ease, transform 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px) scale(0.98);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px) scale(0.98);
}

/* Hero Background Dynamic Crossfade */
.hero-bg-crossfade-enter-active,
.hero-bg-crossfade-leave-active {
  transition: opacity 0.9s cubic-bezier(0.4, 0, 0.2, 1);
}

.hero-bg-crossfade-enter-from,
.hero-bg-crossfade-leave-to {
  opacity: 0;
}

/* Hero Left Text Smooth Transition */
.hero-text-fade-enter-active,
.hero-text-fade-leave-active {
  transition: opacity 0.35s ease, transform 0.35s cubic-bezier(0.16, 1, 0.3, 1);
}

.hero-text-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.hero-text-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* Floating Animations for Product & Spec HUDs */
@keyframes float-slow {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
  }
  50% {
    transform: translateY(-8px) rotate(0.5deg);
  }
}

.animate-float-slow {
  animation: float-slow 4.5s ease-in-out infinite;
}

@keyframes hover-gentle {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-5px);
  }
}

.animate-hover-gentle {
  animation: hover-gentle 3.5s ease-in-out infinite;
}

.animate-hover-gentle-delay {
  animation: hover-gentle 4s ease-in-out infinite 1.8s;
}

/* Hero Product Zoom Transition */
.hero-product-zoom-enter-active,
.hero-product-zoom-leave-active {
  transition: opacity 0.4s ease, transform 0.45s cubic-bezier(0.16, 1, 0.3, 1);
}

.hero-product-zoom-enter-from {
  opacity: 0;
  transform: scale(0.93) translateY(12px);
}

.hero-product-zoom-leave-to {
  opacity: 0;
  transform: scale(0.96) translateY(-12px);
}

/* Hero Image Slide Fade Transition */
@media (prefers-reduced-motion: no-preference) {
  .hero-copy { animation: hero-copy-in 220ms ease-out; }
  @keyframes hero-copy-in { from { opacity: 0; } to { opacity: 1; } }
  .hero-slide-fade-enter-active,
  .hero-slide-fade-leave-active {
    transition: opacity 300ms ease;
  }
  .hero-slide-fade-enter-from { opacity: 0; }
  .hero-slide-fade-leave-active { pointer-events: none; }
}

@keyframes promo-marquee {
  0% {
    transform: translate3d(0, 0, 0);
  }
  100% {
    transform: translate3d(-50%, 0, 0);
  }
}

.promo-marquee-track {
  animation: promo-marquee 22s linear infinite;
  will-change: transform;
}

@media (prefers-reduced-motion: reduce) {
  .promo-marquee-track {
    animation: none;
  }
}

</style>
