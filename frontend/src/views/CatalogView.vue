<template>
  <div class="space-y-8">
    <!-- Header -->
    <div class="flex flex-col lg:flex-row lg:items-center justify-between pb-4 border-b border-zinc-200/80 gap-4">
      <div>
        <h1 class="text-lg sm:text-xl font-bold text-zinc-900 tracking-tight">Danh Mục Sản Phẩm Công Nghệ</h1>
        <p class="text-xs text-zinc-500 mt-1">Lọc sản phẩm theo cấu hình phần cứng, thương hiệu và mức giá đầu tư</p>
      </div>

      <!-- Sort Selection -->
      <div class="flex items-center gap-2">
        <button type="button" class="flex h-9 items-center gap-1.5 rounded-xl bg-zinc-900 px-2 sm:px-3 text-xs font-semibold text-white lg:hidden"
          aria-haspopup="dialog" @click="openFilters">
          <SlidersHorizontal v-if="!filterCount" class="size-4" aria-hidden="true" />
          Bộ lọc
          <span v-if="filterCount" class="rounded-full bg-white px-1.5 text-zinc-900">{{ filterCount }}</span>
        </button>
        <span class="hidden lg:inline text-xs text-zinc-400">Sắp xếp:</span>
        <CatalogSortMenu v-model="filters.sortBy" label="Sắp xếp theo" :options="sortOptions" @change="applyFilters" />
        <CatalogSortMenu v-model="filters.sortDirection" label="Thứ tự" :options="directionOptions" @change="applyFilters" />
      </div>
    </div>

    <!-- Main Content Layout (Sidebar + Grid) -->
    <div class="grid grid-cols-1 lg:grid-cols-4 gap-8 items-start">
      <!-- Filter Sidebar -->
      <component :is="desktop ? 'aside' : 'dialog'" ref="panel" aria-labelledby="filter-title"
        class="filter-panel bg-white lg:border lg:border-zinc-200/80 lg:rounded-2xl lg:p-5 space-y-5 lg:sticky lg:top-24 shadow-xs"
        @cancel.prevent="cancelFilters" @click.self="onPanelClick">
        <div class="flex items-center gap-3 border-b border-zinc-100 pb-3 max-lg:sticky max-lg:top-0 max-lg:bg-white max-lg:pt-3">
          <h3 id="filter-title" class="flex-1 font-semibold text-zinc-900 text-sm lg:text-xs lg:uppercase">Bộ lọc tìm kiếm</h3>
          <button @click="resetFilters" class="text-xs font-medium text-red-700">Đặt lại</button>
          <button v-if="!desktop" aria-label="Đóng bộ lọc" class="p-2" @click="cancelFilters"><X class="size-5" /></button>
        </div>

        <!-- Keyword Filter -->
        <div>
          <label class="block text-xs font-medium text-zinc-700 mb-1.5">Từ khóa tìm kiếm</label>
          <input 
            v-model="filters.keyword"
            @input="handleKeywordInput"
            @keyup.enter="applyFilters"
            type="text" 
            aria-label="Từ khóa tìm kiếm"
            placeholder="Ví dụ: M3, OLED, 16GB..." 
            class="w-full bg-zinc-50 border border-zinc-200 rounded-xl px-3 py-2 text-xs text-zinc-900 placeholder-zinc-400 focus:bg-white focus:outline-none focus:border-zinc-800 transition"
          />
        </div>

        <!-- Category Filter -->
        <div>
          <label class="block text-xs font-medium text-zinc-700 mb-2">Danh mục thiết bị</label>
          <div class="space-y-1 max-h-48 overflow-y-auto pr-1">
            <label class="flex items-center gap-2 text-xs text-zinc-600 hover:text-zinc-900 cursor-pointer py-1">
              <input type="radio" :value="null" v-model="filters.categoryId" @change="onFilterChange" class="accent-zinc-900" />
              <span>Tất cả danh mục</span>
            </label>
            <label 
              v-for="cat in categories" 
              :key="cat.id" 
              class="flex items-center gap-2 text-xs text-zinc-600 hover:text-zinc-900 cursor-pointer py-1"
            >
              <input type="radio" :value="cat.id" v-model="filters.categoryId" @change="onFilterChange" class="accent-zinc-900" />
              <span>{{ cat.name }}</span>
            </label>
          </div>
        </div>

        <!-- Brand Filter -->
        <div>
          <label class="block text-xs font-medium text-zinc-700 mb-2">Thương hiệu</label>
          <div class="space-y-1 max-h-48 overflow-y-auto pr-1">
            <label class="flex items-center gap-2 text-xs text-zinc-600 hover:text-zinc-900 cursor-pointer py-1">
              <input type="radio" :value="null" v-model="filters.brandId" @change="onFilterChange" class="accent-zinc-900" />
              <span>Tất cả thương hiệu</span>
            </label>
            <label 
              v-for="brand in brands" 
              :key="brand.id" 
              class="flex items-center gap-2 text-xs text-zinc-600 hover:text-zinc-900 cursor-pointer py-1"
            >
              <input type="radio" :value="brand.id" v-model="filters.brandId" @change="onFilterChange" class="accent-zinc-900" />
              <span>{{ brand.name }}</span>
            </label>
          </div>
        </div>

        <!-- Price Range Filter -->
        <div>
          <label class="block text-xs font-medium text-zinc-700 mb-2">Khoảng giá</label>
          <div class="space-y-1.5">
            <button 
              v-for="(p, idx) in priceOptions" 
              :key="idx"
              @click="selectPriceRange(p.min, p.max)"
              :class="isPriceSelected(p.min, p.max) ? 'bg-zinc-900 text-white font-medium' : 'bg-zinc-50 text-zinc-600 border border-zinc-200/80 hover:bg-zinc-100'"
              class="w-full text-left px-3 py-1.5 rounded-lg text-xs transition"
            >
              {{ p.label }}
            </button>
          </div>
        </div>

        <div class="max-lg:sticky max-lg:bottom-0 max-lg:bg-white max-lg:py-3">
          <button @click="applyFilters" class="w-full py-3 lg:py-2 bg-zinc-900 hover:bg-zinc-800 text-white text-xs font-medium rounded-xl shadow-xs transition">
            Áp dụng bộ lọc
          </button>
        </div>
      </component>

      <!-- Products Grid & Pagination -->
      <main class="min-w-0 lg:col-span-3 space-y-8">
        <div v-if="loading" class="catalog-grid">
          <div v-for="i in 6" :key="i" class="bg-white border border-zinc-200/80 rounded-2xl p-2.5 sm:p-4 motion-reduce:animate-none space-y-3">
            <div class="bg-zinc-100 rounded-xl aspect-square"></div>
            <div class="h-3.5 bg-zinc-100 rounded w-3/4"></div>
            <div class="h-3 bg-zinc-100 rounded w-1/2"></div>
          </div>
        </div>

        <div v-else-if="products.length === 0" class="text-center py-16 bg-white rounded-2xl border border-zinc-200/80 p-8">
          <svg class="w-12 h-12 mx-auto text-zinc-400 mb-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/><line x1="8" y1="11" x2="14" y2="11"/></svg>
          <h3 class="text-base font-semibold text-zinc-800">Không tìm thấy sản phẩm phù hợp</h3>
          <p class="text-xs text-zinc-500 mt-1 max-w-sm mx-auto">Vui lòng điều chỉnh lại mức giá, thương hiệu hoặc từ khóa tìm kiếm.</p>
          <button @click="resetFilters" class="mt-4 px-4 py-2 rounded-xl text-xs font-medium bg-zinc-900 text-white hover:bg-zinc-800 transition">
            Xóa bộ lọc
          </button>
        </div>

        <div v-else class="catalog-grid">
          <ProductCard 
            v-for="p in products" 
            class="min-w-0 max-sm:p-2.5"
            :key="p.id" 
            :product="p" 
          />
        </div>

        <!-- Pagination -->
        <div v-if="totalPages > 1" class="flex items-center justify-center gap-2 pt-6 border-t border-zinc-200/80">
          <button 
            :disabled="filters.page === 0"
            @click="changePage(filters.page - 1)"
            class="px-3.5 py-1.5 rounded-xl text-xs font-medium bg-white border border-zinc-200 text-zinc-700 hover:bg-zinc-50 disabled:opacity-40 transition shadow-2xs"
          >
            Trang trước
          </button>

          <span class="text-xs text-zinc-500 px-3">
            Trang {{ filters.page + 1 }} / {{ totalPages }}
          </span>

          <button 
            :disabled="filters.page >= totalPages - 1"
            @click="changePage(filters.page + 1)"
            class="px-3.5 py-1.5 rounded-xl text-xs font-medium bg-white border border-zinc-200 text-zinc-700 hover:bg-zinc-50 disabled:opacity-40 transition shadow-2xs"
          >
            Trang sau
          </button>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { SlidersHorizontal, X } from 'lucide-vue-next'
import { useRoute, useRouter } from 'vue-router'
import CatalogSortMenu from '@/components/CatalogSortMenu.vue'
import ProductCard from '@/components/ProductCard.vue'
import { catalogApi } from '@/api/catalogApi'
import type { Product, Category, Brand } from '@/types'

const route = useRoute()
const router = useRouter()

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const brands = ref<Brand[]>([])
const loading = ref<boolean>(false)
const totalPages = ref<number>(1)

interface FilterState {
  keyword: string
  categoryId: number | null
  brandId: number | null
  minPrice: number | null
  maxPrice: number | null
  page: number
  size: number
  sortBy: string
  sortDirection: string
}

function parseNumberQuery(value: unknown): number | null {
  if (value === undefined || value === null || value === '') return null
  const num = Number(value)
  return Number.isFinite(num) ? num : null
}

function defaultSortBy(keyword: string): string {
  return keyword.trim() ? 'relevance' : 'createdAt'
}

function syncFiltersFromQuery(q: Record<string, any>) {
  const kw = (q.keyword as string) || ''
  filters.keyword = kw
  filters.categoryId = parseNumberQuery(q.categoryId)
  filters.brandId = parseNumberQuery(q.brandId)
  filters.minPrice = parseNumberQuery(q.minPrice)
  filters.maxPrice = parseNumberQuery(q.maxPrice)
  filters.sortBy = (q.sortBy as string) || defaultSortBy(kw)
  filters.sortDirection = (q.sortDirection as string) || 'DESC'
  const pageNum = parseNumberQuery(q.page)
  filters.page = pageNum !== null && pageNum >= 0 ? pageNum : 0
}

function buildRouteQuery(): Record<string, string> {
  const query: Record<string, string> = {}
  const kw = filters.keyword.trim()
  if (kw) query.keyword = kw
  if (filters.categoryId != null) query.categoryId = String(filters.categoryId)
  if (filters.brandId != null) query.brandId = String(filters.brandId)
  if (filters.minPrice != null) query.minPrice = String(filters.minPrice)
  if (filters.maxPrice != null) query.maxPrice = String(filters.maxPrice)
  if (filters.sortBy && filters.sortBy !== defaultSortBy(kw)) query.sortBy = filters.sortBy
  if (filters.sortDirection && filters.sortDirection !== 'DESC') query.sortDirection = filters.sortDirection
  if (filters.page > 0) query.page = String(filters.page)
  return query
}

function isSameQuery(a: Record<string, any>, b: Record<string, string>): boolean {
  const keysA = Object.keys(a).filter(k => a[k] !== undefined && a[k] !== null && a[k] !== '')
  const keysB = Object.keys(b)
  if (keysA.length !== keysB.length) return false
  return keysB.every(k => String(a[k]) === b[k])
}

function syncQueryToRoute() {
  const nextQuery = buildRouteQuery()
  if (typeof router?.replace === 'function' && !isSameQuery(route.query as Record<string, any>, nextQuery)) {
    void router.replace({ query: nextQuery })
  }
}

const filters = reactive<FilterState>({
  keyword: (route.query.keyword as string) || '',
  categoryId: parseNumberQuery(route.query.categoryId),
  brandId: parseNumberQuery(route.query.brandId),
  minPrice: parseNumberQuery(route.query.minPrice),
  maxPrice: parseNumberQuery(route.query.maxPrice),
  page: (() => {
    const p = parseNumberQuery(route.query.page)
    return p !== null && p >= 0 ? p : 0
  })(),
  size: 9,
  sortBy: (route.query.sortBy as string) || defaultSortBy((route.query.keyword as string) || ''),
  sortDirection: (route.query.sortDirection as string) || 'DESC'
})

const sortOptions = computed(() => [
  ...(filters.keyword.trim() ? [{ value: 'relevance', label: 'Phù hợp nhất' }] : []),
  { value: 'createdAt', label: 'Mới nhất' },
  { value: 'name', label: 'Tên A-Z' }
])
const directionOptions = [
  { value: 'DESC', label: 'Giảm dần' },
  { value: 'ASC', label: 'Tăng dần' }
]

const desktopQuery = window.matchMedia('(min-width: 1024px)')
const desktop = ref(desktopQuery.matches)
const panel = ref<HTMLElement | null>(null)
let snapshot: FilterState | null = null
const filterCount = computed(() => [
  filters.keyword.trim(), filters.categoryId, filters.brandId,
  filters.minPrice != null || filters.maxPrice != null
].filter(Boolean).length)

function openFilters() {
  if (!(panel.value instanceof HTMLDialogElement)) return
  snapshot = { ...filters }
  panel.value.showModal()
}

function cancelFilters() {
  if (snapshot) Object.assign(filters, snapshot)
  snapshot = null
  if (panel.value instanceof HTMLDialogElement) panel.value.close()
}

function onPanelClick(event: MouseEvent) {
  if (panel.value instanceof HTMLDialogElement && event.clientY < panel.value.getBoundingClientRect().top) {
    cancelFilters()
  }
}

function applyFilters() {
  snapshot = null
  if (panel.value instanceof HTMLDialogElement) panel.value.close()
  filters.page = 0
  syncQueryToRoute()
  void fetchProducts()
}

function onFilterChange() {
  if (!snapshot) applyFilters()
}

function syncLayout() {
  cancelFilters()
  desktop.value = desktopQuery.matches
}

const priceOptions = [
  { label: 'Tất cả mức giá', min: null, max: null },
  { label: 'Dưới 15 triệu', min: null, max: 15000000 },
  { label: 'Từ 15 - 30 triệu', min: 15000000, max: 30000000 },
  { label: 'Từ 30 - 50 triệu', min: 30000000, max: 50000000 },
  { label: 'Trên 50 triệu', min: 50000000, max: null }
]

const selectPriceRange = (min: number | null, max: number | null) => {
  filters.minPrice = min
  filters.maxPrice = max
  onFilterChange()
}

const handleKeywordInput = () => {
  filters.sortBy = filters.keyword.trim() ? 'relevance' : 'createdAt'
}

const isPriceSelected = (min: number | null, max: number | null) => {
  return filters.minPrice === min && filters.maxPrice === max
}

const resetFilters = () => {
  filters.keyword = ''
  filters.categoryId = null
  filters.brandId = null
  filters.minPrice = null
  filters.maxPrice = null
  handleKeywordInput()
  onFilterChange()
}

const changePage = (newPage: number) => {
  filters.page = newPage
  syncQueryToRoute()
  fetchProducts()
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: filters.page,
      size: filters.size,
      sortBy: filters.sortBy,
      sortDirection: filters.sortDirection
    }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.categoryId) params.categoryId = filters.categoryId
    if (filters.brandId) params.brandId = filters.brandId
    if (filters.minPrice != null) params.minPrice = filters.minPrice
    if (filters.maxPrice != null) params.maxPrice = filters.maxPrice

    const res = await catalogApi.getProducts(params)
    if (res.success && res.data) {
      products.value = res.data.content || []
      totalPages.value = res.data.totalPages || 1
    }
  } catch (err) {
    console.error('Lỗi tải sản phẩm:', err)
  } finally {
    loading.value = false
  }
}

const fetchFilterOptions = async () => {
  try {
    const [catRes, brandRes] = await Promise.all([
      catalogApi.getCategories(),
      catalogApi.getBrands()
    ])
    if (catRes.success) categories.value = catRes.data || []
    if (brandRes.success) brands.value = brandRes.data || []
  } catch (err) {
    console.error('Lỗi tải danh mục / thương hiệu:', err)
  }
}

watch(() => route.query, (newQuery) => {
  if (isSameQuery(newQuery as Record<string, any>, buildRouteQuery())) return
  cancelFilters()
  syncFiltersFromQuery(newQuery as Record<string, any>)
  fetchProducts()
})

onBeforeUnmount(() => desktopQuery.removeEventListener('change', syncLayout))

onMounted(() => {
  desktopQuery.addEventListener('change', syncLayout)
  fetchFilterOptions()
  fetchProducts()
})
</script>

<style scoped>
.catalog-grid {
  @apply grid grid-cols-2 gap-2 sm:gap-5 md:grid-cols-3;
}

dialog.filter-panel {
  margin: auto 0 0;
  width: 100%;
  max-width: none;
  max-height: 85dvh;
  padding: 0 1.25rem env(safe-area-inset-bottom);
  border-radius: 1.5rem 1.5rem 0 0;
  overscroll-behavior: contain;
}
dialog.filter-panel::backdrop { background: rgb(24 24 27 / 45%); }
dialog.filter-panel label:has(input) { min-height: 2.5rem; }
:global(body:has(dialog.filter-panel[open])) { overflow: hidden; }
@media (prefers-reduced-motion: no-preference) {
  dialog.filter-panel,
  dialog.filter-panel::backdrop {
    transition: transform 180ms ease-in, opacity 180ms ease-in,
      display 180ms allow-discrete, overlay 180ms allow-discrete;
  }
  dialog.filter-panel:not([open]) { transform: translateY(100%); }
  dialog.filter-panel:not([open])::backdrop { opacity: 0; }
  dialog.filter-panel[open],
  dialog.filter-panel[open]::backdrop { transition-timing-function: ease-out; }
  @starting-style {
    dialog.filter-panel[open] { transform: translateY(100%); }
    dialog.filter-panel[open]::backdrop { opacity: 0; }
  }
}
</style>
