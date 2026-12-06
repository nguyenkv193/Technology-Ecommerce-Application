<template>
  <div class="space-y-5">
    <!-- Header & Manual Crawl Action -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3 bg-white p-4 rounded-xl border border-zinc-200">
      <div>
        <h2 class="text-sm font-bold text-zinc-900">Tin tức công nghệ (Batch Crawler)</h2>
        <p class="text-xs text-zinc-500 mt-0.5">
          Tự động kéo tin mỗi 2 giờ từ VnExpress Số hóa & Thanh Niên Công nghệ
        </p>
      </div>
      <div class="flex items-center gap-2">
        <button
          type="button"
          :disabled="crawling"
          @click="handleCrawlNow"
          class="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg text-xs font-semibold bg-zinc-900 hover:bg-zinc-800 text-white transition cursor-pointer disabled:opacity-50"
        >
          <RefreshCw class="w-3.5 h-3.5" :class="{ 'animate-spin': crawling }" />
          <span>{{ crawling ? 'Đang crawl tin...' : 'Crawl tin mới ngay' }}</span>
        </button>
      </div>
    </div>

    <!-- Search Filter -->
    <div class="bg-white p-3 rounded-xl border border-zinc-200 flex flex-col sm:flex-row items-center gap-3">
      <input
        v-model="keyword"
        @keyup.enter="fetchNews(0)"
        type="text"
        placeholder="Tìm theo tiêu đề bài viết..."
        class="w-full sm:w-80 px-3 py-1.5 rounded-lg border border-zinc-200 text-xs focus:outline-none focus:border-zinc-900"
      />
      <button
        type="button"
        @click="fetchNews(0)"
        class="px-3 py-1.5 rounded-lg border border-zinc-200 hover:bg-zinc-50 text-xs font-medium text-zinc-700 cursor-pointer"
      >
        Tìm kiếm
      </button>
    </div>

    <!-- Table -->
    <div class="bg-white rounded-xl border border-zinc-200 overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse text-xs">
          <thead>
            <tr class="bg-zinc-50 border-b border-zinc-200 text-zinc-500 font-semibold">
              <th class="py-3 px-4">Bài viết</th>
              <th class="py-3 px-3">Chuyên mục</th>
              <th class="py-3 px-3">Nguồn</th>
              <th class="py-3 px-3">Lượt xem</th>
              <th class="py-3 px-3">Trạng thái</th>
              <th class="py-3 px-4 text-right">Hành động</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-zinc-100">
            <tr v-if="loading && items.length === 0">
              <td colspan="6" class="py-8 text-center text-zinc-400">Đang tải danh sách bài viết...</td>
            </tr>
            <tr v-else-if="items.length === 0">
              <td colspan="6" class="py-8 text-center text-zinc-400">
                Chưa có bài viết nào. Bấm "Crawl tin mới ngay" để kéo dữ liệu.
              </td>
            </tr>
            <tr v-for="item in items" :key="item.id" class="hover:bg-zinc-50/70 transition">
              <td class="py-3 px-4 max-w-md">
                <div class="flex items-center gap-3">
                  <img
                    v-if="item.thumbnailUrl"
                    :src="item.thumbnailUrl"
                    alt=""
                    class="w-14 h-10 rounded-lg object-cover bg-zinc-100 shrink-0"
                  />
                  <div class="min-w-0">
                    <div class="font-semibold text-zinc-900 line-clamp-1">{{ item.title }}</div>
                    <div class="text-[11px] text-zinc-400 mt-0.5">{{ formatDate(item.publishedAt) }}</div>
                  </div>
                </div>
              </td>
              <td class="py-3 px-3">
                <span class="px-2 py-0.5 rounded-md bg-zinc-100 text-zinc-700 font-medium text-[11px]">
                  {{ item.categoryTag }}
                </span>
              </td>
              <td class="py-3 px-3 text-zinc-600">{{ item.sourceName }}</td>
              <td class="py-3 px-3 text-zinc-600">{{ item.viewCount }}</td>
              <td class="py-3 px-3">
                <span
                  class="px-2 py-0.5 rounded-full text-[10px] font-semibold"
                  :class="item.isPublished ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' : 'bg-zinc-100 text-zinc-500 border border-zinc-200'"
                >
                  {{ item.isPublished ? 'Đang hiển thị' : 'Đang ẩn' }}
                </span>
              </td>
              <td class="py-3 px-4 text-right space-x-2 whitespace-nowrap">
                <button
                  type="button"
                  @click="togglePublish(item)"
                  class="px-2.5 py-1 rounded-lg border border-zinc-200 hover:bg-zinc-100 text-zinc-700 font-medium cursor-pointer"
                >
                  {{ item.isPublished ? 'Ẩn' : 'Hiện' }}
                </button>
                <button
                  type="button"
                  @click="deleteItem(item)"
                  class="px-2.5 py-1 rounded-lg border border-red-200 hover:bg-red-50 text-red-600 font-medium cursor-pointer"
                >
                  Xóa
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="totalPages > 1" class="px-4 py-3 border-t border-zinc-200 flex items-center justify-between text-xs">
        <span class="text-zinc-500">Trang {{ page + 1 }} / {{ totalPages }}</span>
        <div class="flex gap-2">
          <button
            type="button"
            :disabled="page <= 0"
            @click="fetchNews(page - 1)"
            class="px-3 py-1 rounded-lg border border-zinc-200 disabled:opacity-40 cursor-pointer"
          >
            Trước
          </button>
          <button
            type="button"
            :disabled="page + 1 >= totalPages"
            @click="fetchNews(page + 1)"
            class="px-3 py-1 rounded-lg border border-zinc-200 disabled:opacity-40 cursor-pointer"
          >
            Sau
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RefreshCw } from 'lucide-vue-next'
import { toast } from 'vue-sonner'
import apiClient from '@/api/client'

interface AdminNewsItem {
  id: number
  title: string
  slug: string
  thumbnailUrl?: string | null
  sourceName: string
  categoryTag: string
  publishedAt: string
  isPublished: boolean
  viewCount: number
}

const items = ref<AdminNewsItem[]>([])
const keyword = ref('')
const page = ref(0)
const totalPages = ref(0)
const loading = ref(false)
const crawling = ref(false)

const fetchNews = async (targetPage = page.value) => {
  loading.value = true
  page.value = targetPage
  try {
    const res = await apiClient.get('/admin/news', {
      params: { keyword: keyword.value || undefined, page: targetPage, size: 15 }
    })
    const data = res.data?.data
    items.value = data?.content || []
    totalPages.value = data?.totalPages || 0
  } catch (err: any) {
    toast.error(err?.response?.data?.message || 'Không thể tải danh sách tin tức')
  } finally {
    loading.value = false
  }
}

const handleCrawlNow = async () => {
  crawling.value = true
  try {
    const res = await apiClient.post('/admin/news/crawl')
    const s = res.data?.data
    toast.success(`Crawl xong: thêm ${s?.savedCount ?? 0} bài mới (bỏ qua ${s?.skippedCount ?? 0} bài trùng)`)
    await fetchNews(0)
  } catch (err: any) {
    toast.error(err?.response?.data?.message || 'Crawl tin tức thất bại')
  } finally {
    crawling.value = false
  }
}

const togglePublish = async (item: AdminNewsItem) => {
  try {
    const res = await apiClient.patch(`/admin/news/${item.id}/toggle-publish`)
    const updated = res.data?.data
    if (updated) item.isPublished = updated.isPublished
    toast.success(item.isPublished ? 'Đã hiển thị bài viết' : 'Đã ẩn bài viết')
  } catch (err: any) {
    toast.error(err?.response?.data?.message || 'Không thể cập nhật trạng thái')
  }
}

const deleteItem = async (item: AdminNewsItem) => {
  try {
    await apiClient.delete(`/admin/news/${item.id}`)
    items.value = items.value.filter(i => i.id !== item.id)
    toast.success('Đã xóa bài viết')
  } catch (err: any) {
    toast.error(err?.response?.data?.message || 'Không thể xóa bài viết')
  }
}

const formatDate = (val?: string) => {
  if (!val) return ''
  return new Date(val).toLocaleString('vi-VN')
}

onMounted(() => fetchNews(0))
</script>
