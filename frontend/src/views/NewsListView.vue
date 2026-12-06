<template>
  <div class="space-y-8">
    <!-- Top Header + Category Tabs (FPTShop 24h Công nghệ + Tết Blossom style) -->
    <div class="relative overflow-hidden bg-gradient-to-br from-white via-amber-50/45 to-red-50/40 rounded-2xl border border-amber-200/90 shadow-xs">
      <!-- Top Festive Accent Bar -->
      <div class="h-1 w-full bg-gradient-to-r from-[#8e1717] via-amber-400 to-[#8e1717]"></div>

      <div class="relative z-10 p-5 sm:p-6 space-y-4">
        <div class="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div>
            <div class="flex items-center gap-0 mb-1.5 flex-wrap">
              <div class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-red-100/80 border border-red-200/80 text-[10px] font-bold uppercase tracking-wider text-[#991b1b] relative z-10">
                <span class="w-1.5 h-1.5 rounded-full bg-[#b91c1c] animate-pulse"></span>
                <span>TechStore 24h Công Nghệ</span>
              </div>
              <!-- Curving S-wave Hoa Đào & Hoa Mai Branch with Red Hanging Ornaments -->
              <svg
                aria-hidden="true"
                class="pointer-events-none select-none hidden sm:block w-64 md:w-72 h-14 -ml-1 -my-3 shrink-0"
                viewBox="0 0 280 68"
                preserveAspectRatio="xMinYMid meet"
                fill="none"
              >
                <!-- Sinuous S-wave main branch sprouting flush from the pill -->
                <path
                  d="M0 32 C34 6, 72 56, 124 26 C172 -2, 216 56, 274 16"
                  stroke="#6b2f0b"
                  stroke-width="2"
                  stroke-linecap="round"
                />
                <!-- Upper secondary twig -->
                <path
                  d="M52 24 C74 10, 96 6, 118 14"
                  stroke="#6b2f0b"
                  stroke-width="1.25"
                  stroke-linecap="round"
                />
                <!-- Lower secondary twig -->
                <path
                  d="M174 22 C194 42, 214 50, 238 46"
                  stroke="#6b2f0b"
                  stroke-width="1.2"
                  stroke-linecap="round"
                />

                <!-- Young green leaves along the waves -->
                <ellipse cx="32" cy="18" rx="4.5" ry="1.9" transform="rotate(-32 32 18)" fill="#84cc16" opacity="0.9" />
                <ellipse cx="148" cy="12" rx="4.5" ry="1.9" transform="rotate(-12 148 12)" fill="#65a30d" opacity="0.85" />
                <ellipse cx="250" cy="24" rx="4.5" ry="1.8" transform="rotate(-28 250 24)" fill="#84cc16" opacity="0.88" />

                <!-- Red Hanging Ornament 1 (Lucky Diamond + Gold Tassel) -->
                <g transform="translate(80, 38)">
                  <line x1="0" y1="0" x2="0" y2="8" stroke="#b45309" stroke-width="0.95" />
                  <polygon points="0,7 4.8,12 0,17 -4.8,12" fill="#dc2626" stroke="#fbbf24" stroke-width="0.85" />
                  <line x1="0" y1="17" x2="0" y2="25" stroke="#ef4444" stroke-width="1.25" stroke-linecap="round" />
                  <line x1="-1.6" y1="18" x2="-2.2" y2="24" stroke="#f59e0b" stroke-width="0.75" stroke-linecap="round" />
                  <line x1="1.6" y1="18" x2="2.2" y2="24" stroke="#f59e0b" stroke-width="0.75" stroke-linecap="round" />
                </g>

                <!-- Red Hanging Ornament 2 (Mini Red Lantern + Tassel) -->
                <g transform="translate(158, 17)">
                  <line x1="0" y1="0" x2="0" y2="9" stroke="#b45309" stroke-width="0.95" />
                  <rect x="-4.5" y="9" width="9" height="10.5" rx="4" fill="#dc2626" stroke="#fbbf24" stroke-width="0.85" />
                  <line x1="-3.5" y1="9" x2="3.5" y2="9" stroke="#fbbf24" stroke-width="1.2" />
                  <line x1="-3.5" y1="19.5" x2="3.5" y2="19.5" stroke="#fbbf24" stroke-width="1.2" />
                  <line x1="0" y1="19.5" x2="0" y2="28" stroke="#ef4444" stroke-width="1.3" stroke-linecap="round" />
                  <line x1="-1.6" y1="20.5" x2="-2.2" y2="27" stroke="#f59e0b" stroke-width="0.75" stroke-linecap="round" />
                  <line x1="1.6" y1="20.5" x2="2.2" y2="27" stroke="#f59e0b" stroke-width="0.75" stroke-linecap="round" />
                </g>

                <!-- Red Hanging Ornament 3 (Red Knot + Tassel) -->
                <g transform="translate(226, 36)">
                  <line x1="0" y1="0" x2="0" y2="7" stroke="#b45309" stroke-width="0.9" />
                  <circle cx="0" cy="10" r="3.2" fill="#dc2626" stroke="#fbbf24" stroke-width="0.75" />
                  <line x1="0" y1="13" x2="0" y2="21" stroke="#ef4444" stroke-width="1.15" stroke-linecap="round" />
                </g>

                <!-- Hoa Đào (Pink) on crest 1 -->
                <g transform="translate(20, 22) scale(0.88)">
                  <circle cx="0" cy="-5" r="3.1" fill="#fda4af" />
                  <circle cx="4.8" cy="-1.5" r="3.1" fill="#fb7185" />
                  <circle cx="3" cy="4" r="3.1" fill="#fda4af" />
                  <circle cx="-3" cy="4" r="3.1" fill="#fb7185" />
                  <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fda4af" />
                  <circle cx="0" cy="0" r="1.8" fill="#be123c" />
                </g>
                <!-- Hoa Đào (Pink) on upper twig -->
                <g transform="translate(106, 11) scale(0.8)">
                  <circle cx="0" cy="-5" r="3.1" fill="#fecdd3" />
                  <circle cx="4.8" cy="-1.5" r="3.1" fill="#fda4af" />
                  <circle cx="3" cy="4" r="3.1" fill="#fecdd3" />
                  <circle cx="-3" cy="4" r="3.1" fill="#fda4af" />
                  <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fecdd3" />
                  <circle cx="0" cy="0" r="1.8" fill="#be123c" />
                </g>
                <!-- Hoa Mai (Gold) on center wave -->
                <g transform="translate(128, 24) scale(0.9)">
                  <circle cx="0" cy="-5" r="3.1" fill="#fde047" />
                  <circle cx="4.8" cy="-1.5" r="3.1" fill="#fbbf24" />
                  <circle cx="3" cy="4" r="3.1" fill="#fde047" />
                  <circle cx="-3" cy="4" r="3.1" fill="#fbbf24" />
                  <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fde047" />
                  <circle cx="0" cy="0" r="1.8" fill="#b45309" />
                </g>
                <!-- Hoa Đào (Pink) on lower twig -->
                <g transform="translate(206, 44) scale(0.82)">
                  <circle cx="0" cy="-5" r="3.1" fill="#fda4af" />
                  <circle cx="4.8" cy="-1.5" r="3.1" fill="#fb7185" />
                  <circle cx="3" cy="4" r="3.1" fill="#fda4af" />
                  <circle cx="-3" cy="4" r="3.1" fill="#fb7185" />
                  <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fda4af" />
                  <circle cx="0" cy="0" r="1.8" fill="#be123c" />
                </g>
                <!-- Hoa Mai (Gold) tip -->
                <g transform="translate(268, 18) scale(0.8)">
                  <circle cx="0" cy="-5" r="3.1" fill="#fcd34d" />
                  <circle cx="4.8" cy="-1.5" r="3.1" fill="#f59e0b" />
                  <circle cx="3" cy="4" r="3.1" fill="#fcd34d" />
                  <circle cx="-3" cy="4" r="3.1" fill="#f59e0b" />
                  <circle cx="-4.8" cy="-1.5" r="3.1" fill="#fcd34d" />
                  <circle cx="0" cy="0" r="1.8" fill="#b45309" />
                </g>
              </svg>
            </div>
            <h1 class="text-xl sm:text-2xl font-bold text-zinc-900 tracking-tight">
              Tin tức công nghệ mới nhất
            </h1>
            <p class="text-xs text-zinc-500 mt-0.5">
              Cập nhật tự động từ VnExpress, Thanh Niên, Tuổi Trẻ, VietnamNet, Znews & VTC News
            </p>
          </div>

          <form @submit.prevent="applySearch" class="relative w-full md:w-72">
            <input
              v-model="keywordInput"
              type="text"
              placeholder="Tìm bài viết công nghệ..."
              class="w-full pl-9 pr-4 py-2 rounded-xl border border-amber-200/90 bg-white/95 focus:bg-white focus:border-[#991b1b] focus:outline-none text-xs transition shadow-2xs"
            />
            <svg class="w-4 h-4 text-zinc-400 absolute left-3 top-1/2 -translate-y-1/2" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8" />
              <path d="m21 21-4.3-4.3" />
            </svg>
          </form>
        </div>

        <div class="flex items-center gap-2 flex-wrap pt-3 border-t border-amber-200/60">
          <button
            type="button"
            @click="selectCategory('')"
            class="px-3.5 py-1.5 rounded-full text-xs font-semibold transition cursor-pointer"
            :class="!activeCategory
              ? 'bg-gradient-to-r from-[#991b1b] to-[#b91c1c] text-amber-50 shadow-xs'
              : 'bg-white/90 text-zinc-700 border border-amber-200/80 hover:bg-amber-50'"
          >
            Tất cả
          </button>
          <button
            v-for="cat in categories"
            :key="cat"
            type="button"
            @click="selectCategory(cat)"
            class="px-3.5 py-1.5 rounded-full text-xs font-semibold transition cursor-pointer"
            :class="activeCategory === cat
              ? 'bg-gradient-to-r from-[#991b1b] to-[#b91c1c] text-amber-50 shadow-xs'
              : 'bg-white/90 text-zinc-700 border border-amber-200/80 hover:bg-amber-50'"
          >
            {{ cat }}
          </button>
        </div>
      </div>
    </div>

    <!-- Loading Skeleton -->
    <div v-if="loading && articles.length === 0" class="grid grid-cols-1 md:grid-cols-3 gap-5">
      <div v-for="i in 6" :key="i" class="bg-white rounded-2xl border border-zinc-200 p-4 space-y-3 animate-pulse">
        <div class="aspect-[16/10] rounded-xl bg-zinc-100"></div>
        <div class="h-4 bg-zinc-100 rounded w-3/4"></div>
        <div class="h-3 bg-zinc-100 rounded w-full"></div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else-if="articles.length === 0" class="bg-white rounded-2xl border border-zinc-200 p-12 text-center space-y-3">
      <p class="text-sm font-semibold text-zinc-800">Chưa có bài viết nào phù hợp</p>
      <p class="text-xs text-zinc-500">Hệ thống batch crawl đang cập nhật tin mới từ các đầu báo công nghệ.</p>
      <button
        v-if="activeCategory || keyword"
        type="button"
        @click="resetFilters"
        class="px-4 py-2 rounded-xl bg-zinc-900 text-white text-xs font-semibold cursor-pointer"
      >
        Xem tất cả tin
      </button>
    </div>

    <template v-else>
      <!-- Featured Hero Section (only on page 0 without search) -->
      <div v-if="featuredHero && page === 0 && !keyword && !activeCategory" class="grid grid-cols-1 lg:grid-cols-12 gap-5">
        <router-link
          :to="`/news/${featuredHero.slug}`"
          class="lg:col-span-7 group bg-white rounded-2xl border border-zinc-200/80 hover:border-red-300 overflow-hidden shadow-xs hover:shadow-md transition flex flex-col"
        >
          <div class="aspect-[16/9] bg-zinc-100 overflow-hidden relative">
            <img
              v-if="featuredHero.thumbnailUrl"
              :src="featuredHero.thumbnailUrl"
              :alt="featuredHero.title"
              class="w-full h-full object-cover group-hover:scale-[1.02] transition-transform duration-500"
            />
            <span class="absolute top-3 left-3 px-2.5 py-1 rounded-lg text-[10px] font-bold uppercase bg-[#991b1b] text-amber-100 shadow-xs">
              {{ featuredHero.categoryTag }}
            </span>
          </div>
          <div class="p-5 space-y-2 flex-1 flex flex-col justify-between">
            <div class="space-y-2">
              <h2 class="text-base sm:text-lg font-bold text-zinc-900 group-hover:text-[#991b1b] transition-colors line-clamp-2">
                {{ featuredHero.title }}
              </h2>
              <p class="text-xs text-zinc-600 line-clamp-2 leading-relaxed">
                {{ featuredHero.summary }}
              </p>
            </div>
            <div class="flex items-center justify-between text-[11px] text-zinc-400 pt-2">
              <span class="font-medium text-zinc-600">{{ featuredHero.sourceName }}</span>
              <span>{{ formatDate(featuredHero.publishedAt) }}</span>
            </div>
          </div>
        </router-link>

        <!-- Right 4 Top Headlines -->
        <div class="lg:col-span-5 bg-white rounded-2xl border border-zinc-200/80 p-4 space-y-3 shadow-xs">
          <div class="text-xs font-bold uppercase tracking-wider text-zinc-500 px-1">
            Tiêu điểm mới nhất
          </div>
          <div class="divide-y divide-zinc-100">
            <router-link
              v-for="item in featuredSide"
              :key="item.id"
              :to="`/news/${item.slug}`"
              class="flex gap-3 py-2.5 first:pt-1 last:pb-1 group"
            >
              <div class="w-24 h-16 rounded-lg bg-zinc-100 overflow-hidden shrink-0">
                <img
                  v-if="item.thumbnailUrl"
                  :src="item.thumbnailUrl"
                  :alt="item.title"
                  class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                  loading="lazy"
                />
              </div>
              <div class="min-w-0 flex-1 flex flex-col justify-between">
                <h3 class="text-xs font-semibold text-zinc-900 group-hover:text-[#991b1b] transition-colors line-clamp-2 leading-snug">
                  {{ item.title }}
                </h3>
                <div class="flex items-center gap-2 text-[10px] text-zinc-400">
                  <span class="text-[#991b1b] font-medium">{{ item.categoryTag }}</span>
                  <span>•</span>
                  <span>{{ formatDate(item.publishedAt) }}</span>
                </div>
              </div>
            </router-link>
          </div>
        </div>
      </div>

      <!-- Main News Grid (5 columns on desktop) -->
      <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-3.5">
        <router-link
          v-for="item in listArticles"
          :key="item.id"
          :to="`/news/${item.slug}`"
          class="group bg-white rounded-xl border border-zinc-200/80 hover:border-red-300 overflow-hidden shadow-xs hover:shadow-md transition flex flex-col"
        >
          <div class="aspect-[16/10] bg-zinc-100 overflow-hidden relative">
            <img
              v-if="item.thumbnailUrl"
              :src="item.thumbnailUrl"
              :alt="item.title"
              class="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-500"
              loading="lazy"
            />
            <span class="absolute top-2 left-2 px-1.5 py-0.5 rounded-md text-[9px] font-bold bg-white/95 text-[#991b1b] border border-red-200/80 shadow-2xs">
              {{ item.categoryTag }}
            </span>
          </div>
          <div class="p-3 flex-1 flex flex-col justify-between space-y-2.5">
            <div class="space-y-1">
              <h3 class="text-xs font-bold text-zinc-900 group-hover:text-[#991b1b] transition-colors line-clamp-2 leading-snug">
                {{ item.title }}
              </h3>
              <p class="text-[11px] text-zinc-500 line-clamp-2 leading-relaxed">
                {{ item.summary }}
              </p>
            </div>
            <div class="flex items-center justify-between gap-1 text-[10px] text-zinc-400 pt-2 border-t border-zinc-100">
              <span class="font-medium text-zinc-600 truncate">{{ item.sourceName }}</span>
              <span class="shrink-0">{{ formatDate(item.publishedAt) }}</span>
            </div>
          </div>
        </router-link>
      </div>

      <!-- Pagination -->
      <div v-if="totalPages > 1" class="flex items-center justify-center gap-1.5 flex-wrap pt-2">
        <button
          type="button"
          :disabled="page <= 0"
          @click="changePage(page - 1)"
          class="px-3 py-2 rounded-xl border border-zinc-200 bg-white text-xs font-medium text-zinc-700 hover:bg-zinc-50 disabled:opacity-40 cursor-pointer"
        >
          ← Trước
        </button>
        <button
          v-for="p in visiblePages"
          :key="p"
          type="button"
          @click="changePage(p)"
          class="w-8 h-8 rounded-xl text-xs font-semibold transition cursor-pointer border"
          :class="p === page
            ? 'bg-[#991b1b] text-amber-50 border-[#991b1b] shadow-xs'
            : 'bg-white text-zinc-700 border-zinc-200 hover:bg-zinc-50'"
        >
          {{ p + 1 }}
        </button>
        <button
          type="button"
          :disabled="page + 1 >= totalPages"
          @click="changePage(page + 1)"
          class="px-3 py-2 rounded-xl border border-zinc-200 bg-white text-xs font-medium text-zinc-700 hover:bg-zinc-50 disabled:opacity-40 cursor-pointer"
        >
          Sau →
        </button>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { newsApi, type TechNewsItem } from '@/api/newsApi'

const articles = ref<TechNewsItem[]>([])
const featured = ref<TechNewsItem[]>([])
const categories = ref<string[]>([])
const activeCategory = ref('')
const keywordInput = ref('')
const keyword = ref('')
const page = ref(0)
const totalPages = ref(0)
const loading = ref(false)

const featuredHero = computed(() => featured.value[0] || null)
const featuredSide = computed(() => featured.value.slice(1, 5))

const visiblePages = computed(() => {
  const total = totalPages.value
  if (total <= 7) return Array.from({ length: total }, (_, i) => i)
  const start = Math.max(0, Math.min(page.value - 3, total - 7))
  return Array.from({ length: 7 }, (_, i) => start + i)
})

const listArticles = computed(() => {
  if (featuredHero.value && page.value === 0 && !keyword.value && !activeCategory.value) {
    const heroIds = new Set(featured.value.slice(0, 5).map(i => i.id))
    const remaining = articles.value.filter(i => !heroIds.has(i.id))
    return remaining.length > 0 ? remaining : articles.value
  }
  return articles.value
})

const fetchNews = async () => {
  loading.value = true
  try {
    const res = await newsApi.getNews({
      categoryTag: activeCategory.value || undefined,
      keyword: keyword.value || undefined,
      page: page.value,
      size: 20
    })
    if (res.success && res.data) {
      articles.value = res.data.content || []
      totalPages.value = res.data.totalPages || 0
    }
  } finally {
    loading.value = false
  }
}

const fetchMeta = async () => {
  try {
    const [featRes, catRes] = await Promise.all([
      newsApi.getFeatured(),
      newsApi.getCategories()
    ])
    if (featRes.success && featRes.data) featured.value = featRes.data
    if (catRes.success && catRes.data) categories.value = catRes.data
  } catch {
    // Non-critical metadata
  }
}

const selectCategory = (cat: string) => {
  activeCategory.value = cat
  page.value = 0
  fetchNews()
}

const applySearch = () => {
  keyword.value = keywordInput.value.trim()
  page.value = 0
  fetchNews()
}

const resetFilters = () => {
  activeCategory.value = ''
  keywordInput.value = ''
  keyword.value = ''
  page.value = 0
  fetchNews()
}

const changePage = (newPage: number) => {
  page.value = newPage
  fetchNews()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const formatDate = (value?: string) => {
  if (!value) return ''
  return new Date(value).toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(async () => {
  await Promise.all([fetchMeta(), fetchNews()])
})
</script>
