<template>
  <div class="space-y-6">
    <!-- Breadcrumb -->
    <nav class="flex items-center gap-2 text-xs text-zinc-500">
      <router-link to="/" class="hover:text-zinc-900">Trang chủ</router-link>
      <span>/</span>
      <router-link to="/news" class="hover:text-zinc-900">Tin công nghệ</router-link>
      <template v-if="article">
        <span>/</span>
        <span class="text-zinc-800 font-medium truncate max-w-xs">{{ article.title }}</span>
      </template>
    </nav>

    <div v-if="loading" class="bg-white rounded-2xl border border-zinc-200 p-8 animate-pulse space-y-4">
      <div class="h-7 bg-zinc-100 rounded w-3/4"></div>
      <div class="h-4 bg-zinc-100 rounded w-1/3"></div>
      <div class="aspect-[16/9] bg-zinc-100 rounded-xl"></div>
    </div>

    <div v-else-if="!article" class="bg-white rounded-2xl border border-zinc-200 p-12 text-center space-y-3">
      <p class="text-base font-bold text-zinc-900">Không tìm thấy bài viết</p>
      <router-link to="/news" class="inline-block px-4 py-2 rounded-xl bg-zinc-900 text-white text-xs font-semibold">
        Quay lại trang tin tức
      </router-link>
    </div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
      <!-- Article Body -->
      <article class="lg:col-span-8 bg-white rounded-2xl border border-zinc-200/80 p-5 sm:p-8 shadow-xs space-y-5">
        <div class="space-y-3">
          <div class="flex flex-wrap items-center gap-2 text-xs">
            <span class="px-2.5 py-0.5 rounded-md bg-red-50 text-[#991b1b] border border-red-200/80 font-bold">
              {{ article.categoryTag }}
            </span>
            <span class="text-zinc-400">•</span>
            <span class="font-semibold text-zinc-700">{{ article.sourceName }}</span>
            <span class="text-zinc-400">•</span>
            <span class="text-zinc-500">{{ formatDate(article.publishedAt) }}</span>
            <span class="text-zinc-400">•</span>
            <span class="text-zinc-500">{{ article.viewCount }} lượt xem</span>
          </div>

          <h1 class="text-xl sm:text-2xl font-bold text-zinc-900 leading-snug">
            {{ article.title }}
          </h1>

          <p v-if="article.summary" class="text-sm text-zinc-600 font-medium leading-relaxed bg-zinc-50 border-l-4 border-[#991b1b] px-4 py-3 rounded-r-xl">
            {{ article.summary }}
          </p>
        </div>

        <div
          class="news-article-content prose prose-zinc max-w-none text-sm leading-relaxed text-zinc-800 space-y-4"
          v-html="article.contentHtml"
        ></div>

        <div class="pt-5 border-t border-zinc-100 flex flex-wrap items-center justify-between gap-3 text-xs">
          <router-link to="/news" class="font-semibold text-zinc-700 hover:text-[#991b1b]">
            ← Xem các tin khác
          </router-link>
          <a
            :href="article.sourceUrl"
            target="_blank"
            rel="noopener noreferrer"
            class="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-zinc-200 hover:border-zinc-400 text-zinc-700 font-semibold transition"
          >
            <span>Đọc bài gốc trên {{ article.sourceName }}</span>
            <span>↗</span>
          </a>
        </div>
      </article>

      <!-- Sidebar: Related Articles -->
      <aside class="lg:col-span-4 space-y-4 lg:sticky lg:top-24">
        <div class="bg-white rounded-2xl border border-zinc-200/80 p-4 shadow-xs space-y-3">
          <div class="flex items-center justify-between pb-2 border-b border-zinc-100">
            <h2 class="text-xs font-bold uppercase tracking-wider text-[#991b1b]">
              Bài viết liên quan
            </h2>
            <router-link to="/news" class="text-[11px] font-semibold text-zinc-500 hover:text-zinc-900">
              Xem tất cả →
            </router-link>
          </div>
          <div v-if="article.relatedNews?.length" class="divide-y divide-zinc-100">
            <router-link
              v-for="item in article.relatedNews"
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
                <div class="flex items-center gap-1.5 text-[10px] text-zinc-400">
                  <span class="text-[#991b1b] font-medium">{{ item.categoryTag }}</span>
                  <span>•</span>
                  <span>{{ formatDate(item.publishedAt) }}</span>
                </div>
              </div>
            </router-link>
          </div>
          <p v-else class="text-xs text-zinc-500">Chưa có bài viết liên quan.</p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { newsApi, type TechNewsDetail } from '@/api/newsApi'

const route = useRoute()
const article = ref<TechNewsDetail | null>(null)
const loading = ref(false)

const loadArticle = async (slug: string) => {
  loading.value = true
  try {
    const res = await newsApi.getBySlug(slug)
    if (res.success && res.data) {
      article.value = res.data
    } else {
      article.value = null
    }
  } catch {
    article.value = null
  } finally {
    loading.value = false
  }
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

watch(() => route.params.slug, (newSlug) => {
  if (typeof newSlug === 'string' && newSlug) {
    loadArticle(newSlug)
  }
})

onMounted(() => {
  if (typeof route.params.slug === 'string' && route.params.slug) {
    loadArticle(route.params.slug)
  }
})
</script>

<style scoped>
.news-article-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 0.75rem;
  margin: 1rem auto;
  display: block;
}
.news-article-content :deep(figure) {
  margin: 1.25rem 0;
}
.news-article-content :deep(figcaption) {
  font-size: 0.75rem;
  color: #71717a;
  text-align: center;
  margin-top: 0.4rem;
}
.news-article-content :deep(p) {
  margin-bottom: 0.85rem;
}
</style>
