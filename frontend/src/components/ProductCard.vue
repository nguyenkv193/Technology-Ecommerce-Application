<template>
  <div
    class="group relative bg-gradient-to-b from-white via-white to-amber-50/35 border border-amber-200/80 hover:border-red-300 rounded-xl transition-[border-color,box-shadow,transform] duration-200 hover:shadow-lg hover:-translate-y-0.5 flex flex-col justify-between"
    :class="compact ? 'p-3' : 'p-4'"
  >
    <div>
      <!-- Product Image Canvas -->
      <div
        ref="imageFrame"
        class="product-image-frame relative overflow-hidden rounded-lg bg-[#f6f6f8] flex items-center justify-center select-none focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-zinc-900 focus-visible:ring-offset-2"
        :class="compact ? 'aspect-[4/3] mb-2.5' : 'aspect-square mb-3.5'"
        tabindex="0"
        role="group"
        :aria-label="`Ảnh ${product.name}. Kính lúp: dùng phím mũi tên để xem các góc, Escape để đóng.`"
        @pointerenter="updateImageZoom"
        @pointermove="updateImageZoom"
        @pointerleave="resetImageZoom"
        @pointercancel="resetImageZoom"
        @focus="focusImageZoom"
        @blur="resetImageZoom"
        @keydown="handleImageZoomKey"
      >
        <img 
          :src="productThumbnail" 
          :alt="product.name"
          class="product-zoom-image block h-full w-full object-contain pointer-events-none select-none text-[10px] text-zinc-400 text-center"
          :draggable="false"
          loading="lazy"
        />

        <Transition name="magnifier">
          <div
            v-if="imageZoomed"
            data-testid="product-zoom-preview"
            aria-hidden="true"
            class="product-magnifier absolute left-0 top-0 z-10 pointer-events-none overflow-hidden rounded-full bg-[#f6f6f8]"
            :style="zoomPreviewStyle"
          >
            <img :src="productThumbnail" alt="" :draggable="false" class="absolute left-0 top-0 max-w-none object-contain select-none" :style="zoomPreviewImageStyle" />
          </div>
        </Transition>

        <!-- Tết Hoa Mai / Hoa Đào Corner Blossom -->
        <div
          aria-hidden="true"
          class="absolute z-10 top-2 left-2 pointer-events-none select-none opacity-85 group-hover:opacity-100 transition-opacity"
        >
          <svg v-if="product.id % 2 === 0" class="w-7 h-7 drop-shadow-2xs" viewBox="0 0 32 32" fill="none">
            <path d="M2 8C7 7 12 4 16 1" stroke="#92400e" stroke-width="1.3" stroke-linecap="round" />
            <g transform="translate(10, 10)">
              <circle cx="0" cy="-4.2" r="2.6" fill="#fbbf24" />
              <circle cx="4" cy="-1.3" r="2.6" fill="#f59e0b" />
              <circle cx="2.5" cy="3.4" r="2.6" fill="#fbbf24" />
              <circle cx="-2.5" cy="3.4" r="2.6" fill="#f59e0b" />
              <circle cx="-4" cy="-1.3" r="2.6" fill="#fbbf24" />
              <circle cx="0" cy="0" r="1.6" fill="#b45309" />
            </g>
            <g transform="translate(21, 5) scale(0.65)">
              <circle cx="0" cy="-4.2" r="2.6" fill="#fcd34d" />
              <circle cx="4" cy="-1.3" r="2.6" fill="#fbbf24" />
              <circle cx="2.5" cy="3.4" r="2.6" fill="#fcd34d" />
              <circle cx="-2.5" cy="3.4" r="2.6" fill="#fbbf24" />
              <circle cx="-4" cy="-1.3" r="2.6" fill="#fcd34d" />
              <circle cx="0" cy="0" r="1.5" fill="#b45309" />
            </g>
          </svg>
          <svg v-else class="w-7 h-7 drop-shadow-2xs" viewBox="0 0 32 32" fill="none">
            <path d="M2 8C7 7 12 4 16 1" stroke="#78350f" stroke-width="1.3" stroke-linecap="round" />
            <g transform="translate(10, 10)">
              <circle cx="0" cy="-4.2" r="2.6" fill="#fda4af" />
              <circle cx="4" cy="-1.3" r="2.6" fill="#fb7185" />
              <circle cx="2.5" cy="3.4" r="2.6" fill="#fda4af" />
              <circle cx="-2.5" cy="3.4" r="2.6" fill="#fb7185" />
              <circle cx="-4" cy="-1.3" r="2.6" fill="#fda4af" />
              <circle cx="0" cy="0" r="1.6" fill="#be123c" />
            </g>
            <g transform="translate(21, 5) scale(0.65)">
              <circle cx="0" cy="-4.2" r="2.6" fill="#fecdd3" />
              <circle cx="4" cy="-1.3" r="2.6" fill="#fda4af" />
              <circle cx="2.5" cy="3.4" r="2.6" fill="#fecdd3" />
              <circle cx="-2.5" cy="3.4" r="2.6" fill="#fda4af" />
              <circle cx="-4" cy="-1.3" r="2.6" fill="#fecdd3" />
              <circle cx="0" cy="0" r="1.5" fill="#be123c" />
            </g>
          </svg>
        </div>

        <!-- Wishlist Button -->
        <button 
          @click.stop.prevent="handleToggleWishlist"
          class="absolute z-20 top-2.5 right-2.5 p-1.5 rounded-full bg-white/90 hover:bg-white border border-zinc-200/80 transition text-zinc-400 hover:text-red-500 shadow-xs cursor-pointer"
          :class="{ 'text-red-500': isFav }"
          title="Thêm vào yêu thích"
        >
          <svg class="w-4 h-4" :fill="isFav ? 'currentColor' : 'none'" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
          </svg>
        </button>

        <!-- Bottom Badges Row (Brand + Best-Seller) -->
        <div
          v-if="brandDisplayName || (showBestSellerBadge && (product.soldCount ?? 0) > 0)"
          class="absolute z-10 inset-x-2 bottom-2 sm:inset-x-2.5 sm:bottom-2.5 flex items-center justify-between gap-1.5 pointer-events-none select-none"
        >
          <div v-if="brandDisplayName" class="min-w-0">
            <span class="block truncate text-[9px] sm:text-[10px] font-semibold uppercase px-1.5 sm:px-2 py-0.5 rounded-md bg-white/95 text-zinc-700 border border-zinc-200/80 shadow-xs">
              {{ brandDisplayName }}
            </span>
          </div>

          <div
            v-if="showBestSellerBadge && (product.soldCount ?? 0) > 0"
            data-testid="product-bestseller-badge"
            class="shrink-0 ml-auto"
          >
            <span
              class="inline-flex items-center gap-0.5 sm:gap-1 px-1.5 sm:px-2 py-0.5 rounded-full text-[9px] sm:text-[10px] font-bold tracking-wide text-white bg-gradient-to-r from-[#b91c1c] via-[#dc2626] to-[#f97316] shadow-sm ring-1 ring-white/50 whitespace-nowrap"
            >
              <Flame class="w-2.5 h-2.5 sm:w-3 sm:h-3 text-amber-100 fill-amber-200/90 shrink-0" :stroke-width="2.2" aria-hidden="true" />
              <span>Bán chạy</span>
            </span>
          </div>
        </div>
      </div>

      <!-- Product Meta -->
      <div class="space-y-1">
        <span class="text-[11px] text-amber-700/90 font-semibold block">{{ categoryDisplayName }}</span>
        <router-link :to="`/products/${product.id}`" class="block">
          <h3 class="font-medium text-zinc-900 group-hover:text-[#991b1b] transition-colors line-clamp-2 text-xs sm:text-sm leading-snug">
            {{ product.name }}
          </h3>
        </router-link>
      </div>

      <!-- Variant / Configuration Chips -->
      <div v-if="product.variants && product.variants.length > 0" class="mt-2.5 flex flex-wrap gap-1.5 items-center">
        <button
          v-for="variant in product.variants"
          :key="variant.id"
          type="button"
          @click.stop.prevent="selectVariant(variant)"
          :title="variant.name"
          class="px-2 py-0.5 rounded-md text-[11px] font-medium border transition-colors duration-200 cursor-pointer select-none"
          :class="activeVariant?.id === variant.id 
            ? 'bg-[#991b1b] text-amber-50 border-[#991b1b] shadow-xs ring-1 ring-[#991b1b]' 
            : 'bg-amber-50/50 hover:bg-amber-100/70 text-zinc-700 border-amber-200/70 hover:border-amber-300'"
        >
          {{ getVariantLabel(variant) }}
        </button>
      </div>
    </div>

    <!-- Pricing, Payment Logos & Action Buttons -->
    <div class="product-pricing mt-3.5 pt-3 border-t border-amber-200/60 space-y-2.5">
      <div>
        <div class="price-row flex items-center gap-1.5 flex-wrap">
          <span class="sale-price text-sm sm:text-base font-bold text-[#b91c1c] leading-tight">
            {{ formatPrice(displayPrice) }}
          </span>
          <span
            v-if="displayOriginalPrice && displayOriginalPrice > displayPrice"
            class="original-price text-[11px] text-zinc-500 line-through leading-tight"
          >
            {{ formatPrice(displayOriginalPrice) }}
          </span>
          <span
            v-if="discountPercent > 0"
            class="discount px-1.5 py-0.5 rounded-md text-[10px] font-bold bg-red-100 text-[#991b1b] border border-red-200/80 leading-none"
          >
            -{{ discountPercent }}%
          </span>
        </div>

        <div class="mt-1.5 flex flex-wrap items-center justify-between gap-x-2 gap-y-1">
          <div class="flex items-center gap-1.5">
            <PaymentMethodLogo method="COD" size="sm" />
            <PaymentMethodLogo method="BANK_TRANSFER" size="sm" />
            <PaymentMethodLogo method="VNPAY" size="sm" />
          </div>
          <span
            data-testid="product-sold-count"
            class="text-[10px] sm:text-[11px] font-medium text-zinc-500 whitespace-nowrap shrink-0"
          >
            Đã bán {{ formattedSoldCount }}
          </span>
        </div>
      </div>

      <div class="grid grid-cols-1 gap-1.5 sm:grid-cols-[repeat(auto-fit,minmax(min(100%,5.5rem),1fr))]">
        <button
          type="button"
          :disabled="addingCart"
          @click.stop.prevent="handleAddToCart"
          class="inline-flex items-center justify-center gap-1 px-2 py-2 rounded-lg text-[11px] font-semibold border border-amber-300 bg-amber-50 hover:bg-amber-100 text-amber-950 transition-colors active:scale-95 cursor-pointer disabled:opacity-50"
          title="Thêm vào giỏ hàng"
        >
          <svg class="w-3.5 h-3.5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="9" cy="21" r="1" />
            <circle cx="20" cy="21" r="1" />
            <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
          </svg>
          <span class="truncate">Thêm giỏ</span>
        </button>

        <button
          type="button"
          :disabled="addingCart"
          @click.stop.prevent="handleBuyNow"
          class="inline-flex items-center justify-center px-2 py-2 rounded-lg text-[11px] font-semibold bg-gradient-to-r from-[#991b1b] to-[#b91c1c] hover:from-[#7f1d1d] hover:to-[#991b1b] text-amber-50 transition-all active:scale-95 shadow-xs cursor-pointer disabled:opacity-50"
        >
          Mua ngay
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onUnmounted, getCurrentInstance } from 'vue'
import { toast } from 'vue-sonner'
import { Flame } from 'lucide-vue-next'
import { useWishlistStore } from '@/stores/wishlist'
import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'
import PaymentMethodLogo from '@/components/common/PaymentMethodLogo.vue'
import type { Product, ProductVariant } from '@/types'

const instance = getCurrentInstance()
const router = instance?.appContext.config.globalProperties.$router

const imageZoomed = ref(false)
const imageFrame = ref<HTMLElement | null>(null)
const imageZoomOrigin = ref({ x: 50, y: 50 })
const zoomFrameSize = ref({ width: 1, height: 1 })
const zoomPreview = ref({ size: 132 })
const zoomRegion = computed(() => {
  const { width, height } = zoomFrameSize.value
  const lensWidth = Math.min(width, zoomPreview.value.size / 2)
  const lensHeight = Math.min(height, zoomPreview.value.size / 2)
  return {
    width: lensWidth,
    height: lensHeight,
    left: Math.max(0, Math.min(width - lensWidth, imageZoomOrigin.value.x / 100 * width - lensWidth / 2)),
    top: Math.max(0, Math.min(height - lensHeight, imageZoomOrigin.value.y / 100 * height - lensHeight / 2))
  }
})
let cachedFrameRect: DOMRect | null = null
let zoomRafId: number | null = null
let pendingZoomCoords: { x: number; y: number } | null = null

const zoomPreviewStyle = computed(() => {
  const size = zoomPreview.value.size
  const { width, height } = zoomFrameSize.value
  const left = Math.max(6, Math.min(width - size - 6, imageZoomOrigin.value.x / 100 * width - size / 2))
  const top = Math.max(6, Math.min(height - size - 6, imageZoomOrigin.value.y / 100 * height - size / 2))
  return {
    width: `${size}px`,
    height: `${size}px`,
    transform: `translate3d(${left}px, ${top}px, 0)`
  }
})
const zoomPreviewImageStyle = computed(() => ({
  width: `${zoomFrameSize.value.width * 2}px`,
  height: `${zoomFrameSize.value.height * 2}px`,
  transform: `translate3d(${-zoomRegion.value.left * 2}px, ${-zoomRegion.value.top * 2}px, 0)`
}))

const clampZoomPosition = (value: number) => Math.max(0, Math.min(100, value))

const resetImageZoom = () => {
  if (zoomRafId !== null) {
    cancelAnimationFrame(zoomRafId)
    zoomRafId = null
  }
  pendingZoomCoords = null
  cachedFrameRect = null
  imageZoomed.value = false
}

const positionZoomPreview = () => {
  const frame = imageFrame.value?.getBoundingClientRect()
  if (!frame || frame.width <= 0 || frame.height <= 0) return null
  if (zoomFrameSize.value.width !== frame.width || zoomFrameSize.value.height !== frame.height) {
    zoomFrameSize.value = { width: frame.width, height: frame.height }
  }
  // Keep the magnifier and its white rim inside the image frame.
  const nextSize = Math.max(1, Math.min(132, frame.width - 12, frame.height - 12))
  if (zoomPreview.value.size !== nextSize) {
    zoomPreview.value = { size: nextSize }
  }
  return frame
}

onUnmounted(() => {
  if (zoomRafId !== null) {
    cancelAnimationFrame(zoomRafId)
    zoomRafId = null
  }
})

// Only an open preview needs listeners; Vue cleans them up on unmount too.
watch(imageZoomed, (visible, _previous, onCleanup) => {
  if (!visible) return
  window.addEventListener('scroll', resetImageZoom, { capture: true, passive: true })
  window.addEventListener('resize', resetImageZoom)
  onCleanup(() => {
    window.removeEventListener('scroll', resetImageZoom, true)
    window.removeEventListener('resize', resetImageZoom)
  })
})

const flushZoomCoords = () => {
  zoomRafId = null
  if (!pendingZoomCoords) return
  imageZoomOrigin.value = pendingZoomCoords
  pendingZoomCoords = null
}

const updateImageZoom = (event: PointerEvent) => {
  if (event.pointerType !== 'mouse') return
  if (!imageZoomed.value && !window.matchMedia('(hover: hover) and (pointer: fine)').matches) return
  if ((event.target as HTMLElement).closest('button')) {
    resetImageZoom()
    return
  }
  const frame = cachedFrameRect ?? positionZoomPreview()
  if (!frame) return
  cachedFrameRect = frame
  const nextCoords = {
    x: clampZoomPosition((event.clientX - frame.left) / frame.width * 100),
    y: clampZoomPosition((event.clientY - frame.top) / frame.height * 100)
  }
  if (!imageZoomed.value) {
    imageZoomOrigin.value = nextCoords
    imageZoomed.value = true
    return
  }
  pendingZoomCoords = nextCoords
  if (zoomRafId === null) {
    zoomRafId = requestAnimationFrame(flushZoomCoords)
  }
}

const focusImageZoom = (event: FocusEvent) => {
  if (!(event.currentTarget as HTMLElement).matches(':focus-visible')) return
  if (!positionZoomPreview()) return
  imageZoomOrigin.value = { x: 50, y: 50 }
  imageZoomed.value = true
}

const handleImageZoomKey = (event: KeyboardEvent) => {
  // Do not intercept keyboard events from the nested wishlist button.
  if (event.target !== event.currentTarget) return
  if (event.key === 'Escape') {
    event.preventDefault()
    resetImageZoom()
    return
  }
  const directions: Record<string, [number, number]> = {
    ArrowLeft: [-10, 0], ArrowRight: [10, 0], ArrowUp: [0, -10], ArrowDown: [0, 10]
  }
  const direction = directions[event.key]
  if (!direction) return
  event.preventDefault()
  if (!positionZoomPreview()) return
  imageZoomOrigin.value = {
    x: clampZoomPosition(imageZoomOrigin.value.x + direction[0]),
    y: clampZoomPosition(imageZoomOrigin.value.y + direction[1])
  }
  imageZoomed.value = true
}

const props = withDefaults(defineProps<{
  product: Product
  reason?: string
  compact?: boolean
  showBestSellerBadge?: boolean
}>(), {
  reason: '',
  compact: false,
  showBestSellerBadge: false
})

const defaultImage = 'https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop&q=60'

const brandDisplayName = computed(() => props.product.brandName || props.product.brand?.name || '')
const categoryDisplayName = computed(() => props.product.categoryName || props.product.category?.name || 'Thiết bị công nghệ')

const productThumbnail = computed(() => {
  if (props.product.thumbnailUrl) return props.product.thumbnailUrl
  if (props.product.images && props.product.images.length > 0) {
    const thumb = props.product.images.find(img => img.isThumbnail)
    return thumb?.url || props.product.images[0].url
  }
  return defaultImage
})

watch(productThumbnail, () => {
  resetImageZoom()
  imageZoomOrigin.value = { x: 50, y: 50 }
})

const wishlistStore = useWishlistStore()
const cartStore = useCartStore()
const authStore = useAuthStore()
const isFav = computed(() => wishlistStore.isWishlisted(props.product.id))
const addingCart = ref(false)

const selectedVariant = ref<ProductVariant | null>(null)

watch(() => props.product.id, () => {
  selectedVariant.value = null
  resetImageZoom()
})

const activeVariant = computed<ProductVariant | null>(() => {
  if (selectedVariant.value) return selectedVariant.value
  if (props.product.variants && props.product.variants.length > 0) {
    return props.product.variants[0]
  }
  return null
})

const displayPrice = computed(() => {
  if (activeVariant.value?.price) {
    return activeVariant.value.price
  }
  return props.product.minPrice ?? 0
})

const displayOriginalPrice = computed(() => {
  return activeVariant.value?.originalPrice ?? null
})

const discountPercent = computed(() => {
  if (!displayOriginalPrice.value || displayOriginalPrice.value <= displayPrice.value) return 0
  return Math.round(((displayOriginalPrice.value - displayPrice.value) / displayOriginalPrice.value) * 100)
})

const formatSoldCount = (value?: number | null): string => {
  const count = Math.max(0, Number(value) || 0)
  if (count >= 1000) {
    return `${(count / 1000).toFixed(count >= 10000 ? 0 : 1).replace(/\.0$/, '')}k`
  }
  return String(count)
}

const formattedSoldCount = computed(() => formatSoldCount(props.product.soldCount))

const addVariantToCart = async (redirectToCart: boolean) => {
  if (!authStore.isAuthenticated) {
    toast.info('Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng')
    authStore.openLoginModal(() => {
      void addVariantToCart(redirectToCart)
    })
    return
  }

  const variant = activeVariant.value
  if (!variant?.id) {
    router?.push(`/products/${props.product.id}`)
    return
  }
  if (typeof variant.stockQuantity === 'number' && variant.stockQuantity <= 0) {
    toast.error('Phiên bản đang chọn hiện đã hết hàng')
    return
  }

  addingCart.value = true
  try {
    await cartStore.addToCart(variant.id, 1, props.product.id)
    toast.success('Đã thêm vào giỏ hàng!')
    if (redirectToCart) {
      router?.push('/cart')
    }
  } catch (err: any) {
    toast.error(err?.message || 'Không thể thêm sản phẩm vào giỏ hàng')
  } finally {
    addingCart.value = false
  }
}

const handleAddToCart = () => addVariantToCart(false)
const handleBuyNow = () => addVariantToCart(true)

const selectVariant = (variant: ProductVariant) => {
  selectedVariant.value = variant
}

const getVariantLabel = (variant: ProductVariant): string => {
  if (!variant || !variant.name) return ''
  const name = variant.name.trim()

  // RTX and SSD: e.g. "Core Ultra 9 / RTX 4070 / 32GB / 1TB SSD" -> "RTX 4070 • 1TB"
  const rtxMatch = name.match(/RTX\s*\d{4}/i)
  const ssdMatch = name.match(/(\d+(?:GB|TB))\s*SSD/i)
  if (rtxMatch && ssdMatch) {
    return `${rtxMatch[0]} • ${ssdMatch[1]}`
  } else if (rtxMatch) {
    return rtxMatch[0]
  }

  // RAM and SSD combo: e.g. "16GB RAM / 512GB SSD" or "Core Ultra 7 / 16GB RAM / 512GB SSD"
  const ramMatch = name.match(/(\d+\s*GB)\s*RAM/i)
  if (ramMatch && ssdMatch) {
    return `${ramMatch[1]} / ${ssdMatch[1]}`
  }

  // Storage with Wi-Fi / 5G / Cellular: e.g. "256GB Wi-Fi Space Black" -> "256GB Wi-Fi"
  const storageWifiMatch = name.match(/^(\d+\s*(?:GB|TB))\s+(Wi-Fi|5G)/i)
  if (storageWifiMatch) {
    return `${storageWifiMatch[1]} ${storageWifiMatch[2]}`
  }

  // Leading storage: e.g. "256GB Titan Tự Nhiên", "512GB Xanh Navy" -> "256GB"
  const storageMatch = name.match(/^(\d+\s*(?:GB|TB))/i)
  if (storageMatch) {
    return storageMatch[1]
  }

  // Color e.g. "Màu Đen Midnight Black" -> "Đen"
  const colorMatch = name.match(/^Màu\s+([\p{L}]+)/iu)
  if (colorMatch) {
    return colorMatch[1]
  }

  // Smartwatch size e.g. "49mm Titan Dây Trail Loop" -> "49mm Titan"
  const watchMatch = name.match(/^(\d+mm\s+[^\s]+)/i)
  if (watchMatch) {
    return watchMatch[1]
  }

  // Keyboard switch e.g. "Bàn phím cơ full-size Switch Tactile Quiet" -> "Tactile Quiet"
  const switchMatch = name.match(/Switch\s+(.+)$/i)
  if (switchMatch) {
    return switchMatch[1]
  }

  if (name.length > 18) {
    return name.slice(0, 16) + '...'
  }
  return name
}

const handleToggleWishlist = async () => {
  await wishlistStore.toggleWishlist(props.product)
}

const formatPrice = (value?: number | null): string => {
  if (!value || isNaN(value)) return 'Liên hệ'
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value)
}
</script>

<style scoped>
.product-pricing {
  container-type: inline-size;
}

.sale-price, .original-price {
  overflow-wrap: anywhere;
}

@container (max-width: 12rem) {
  .sale-price { flex-basis: 100%; }
}

@container (max-width: 7.5rem) {
  .price-row { gap: 4px; }
  .sale-price { font-size: clamp(12px, 12cqi, 14px); }
  .original-price { font-size: 10px; }
  .discount { padding-inline: 3px; }
}

.product-magnifier {
  box-shadow: 0 0 0 3px rgb(255 255 255 / 95%), 0 5px 18px rgb(24 24 27 / 18%);
  will-change: transform;
  contain: layout paint;
}

.product-magnifier > img {
  will-change: transform;
}

.magnifier-enter-active,
.magnifier-leave-active {
  transition: opacity 140ms ease;
}

.magnifier-enter-from,
.magnifier-leave-to {
  opacity: 0;
}

@media (hover: hover) and (pointer: fine) {
  .product-image-frame {
    cursor: crosshair;
  }
}

@media (prefers-reduced-motion: reduce) {
  .magnifier-enter-active,
  .magnifier-leave-active {
    transition: none;
  }
}
</style>
