<template>
  <div class="space-y-6">
    <!-- Top Action Bar -->
    <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-5 border-b border-zinc-200">
      <div>
        <div class="flex items-center gap-2">
          <h1 class="text-xl font-semibold tracking-tight text-zinc-900">Quản lý Danh mục</h1>
          <span class="px-2 py-0.5 rounded-full text-[10px] font-medium bg-zinc-100 text-zinc-700 border border-zinc-200">
            {{ filteredCategories.length }} danh mục
          </span>
        </div>
        <p class="text-xs text-zinc-500 mt-1">Cấu trúc cây danh mục ngành hàng sản phẩm trên toàn sàn</p>
      </div>

      <button
        type="button"
        @click="openAddModal"
        class="inline-flex items-center gap-2 px-3.5 py-2 rounded-lg bg-zinc-900 hover:bg-zinc-800 text-white text-xs font-medium shadow-sm transition-colors self-start sm:self-auto"
      >
        <Plus class="w-3.5 h-3.5" />
        <span>Thêm danh mục</span>
      </button>
    </div>

    <!-- Filters Bar -->
    <div class="bg-white border border-zinc-200 rounded-xl p-2.5 flex flex-wrap items-center gap-2.5 shadow-xs">
      <div class="relative flex-1 min-w-[220px]">
        <Search class="w-3.5 h-3.5 text-zinc-400 absolute left-3 top-1/2 -translate-y-1/2" />
        <input
          v-model="keyword"
          type="text"
          aria-label="Tìm kiếm danh mục"
          placeholder="Tìm theo tên danh mục, slug, mô tả..."
          class="w-full h-9 bg-zinc-50/70 focus:bg-white border border-zinc-200 rounded-lg pl-9 pr-8 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900 transition-colors"
        />
        <button
          v-if="keyword"
          type="button"
          @click="keyword = ''"
          class="absolute right-2.5 top-1/2 -translate-y-1/2 text-zinc-400 hover:text-zinc-600 text-xs"
        >
          ✕
        </button>
      </div>

      <div class="flex flex-wrap items-center gap-2">
        <CustomSelect v-model="productPresenceFilter" :options="presenceOptions" />
        <CustomSelect v-model="sortOption" :options="sortOptions" align="right" />
        <button
          type="button"
          @click="loadCategories"
          class="h-9 px-3.5 inline-flex items-center justify-center rounded-lg bg-zinc-900 hover:bg-zinc-800 border border-zinc-900 text-white text-xs font-medium shadow-xs transition-colors cursor-pointer shrink-0"
        >
          Tìm kiếm
        </button>
        <button
          type="button"
          @click="resetFilters"
          class="h-9 px-3 inline-flex items-center justify-center rounded-lg bg-white hover:bg-zinc-50 border border-zinc-200 text-zinc-700 hover:text-zinc-900 text-xs font-medium shadow-xs transition-colors cursor-pointer shrink-0"
        >
          Đặt lại
        </button>
      </div>
    </div>

    <!-- Data Table (Linear High-Density) -->
    <div class="bg-white border border-zinc-200 rounded-xl overflow-hidden shadow-sm">
      <div class="overflow-x-auto">
        <table class="w-full text-left text-xs text-zinc-700">
          <thead class="text-[11px] font-medium text-zinc-500 uppercase bg-zinc-50/80 border-b border-zinc-200">
            <tr>
              <th class="py-3 px-5">Tên danh mục</th>
              <th class="py-3 px-4">Slug URL</th>
              <th class="py-3 px-4">Mô tả</th>
              <th class="py-3 px-4 text-center">Số sản phẩm</th>
              <th class="py-3 px-5 text-right">Thao tác</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-zinc-100">
            <tr v-if="isLoading">
              <td colspan="5" class="py-12 text-center text-zinc-500 font-sans">
                <div class="flex items-center justify-center gap-2">
                  <Loader2 class="w-4 h-4  motion-reduce:animate-none text-zinc-500" />
                  <span>Đang tải danh mục...</span>
                </div>
              </td>
            </tr>
            <tr v-else-if="filteredCategories.length === 0">
              <td colspan="5" class="py-12 text-center text-zinc-400 text-xs font-sans">
                {{ categories.length === 0 ? 'Chưa có danh mục nào.' : 'Không tìm thấy danh mục phù hợp với bộ lọc.' }}
              </td>
            </tr>
            <tr
              v-for="cat in filteredCategories"
              :key="cat.id"
              class="hover:bg-zinc-50/70 transition-colors group"
            >
              <td class="py-3 px-5 font-semibold text-zinc-900 flex items-center gap-2.5 font-sans">
                <div class="w-7 h-7 rounded-md bg-zinc-100 border border-zinc-200 text-zinc-700 flex items-center justify-center shrink-0">
                  <Folder class="w-3.5 h-3.5" />
                </div>
                <span>{{ cat.name }}</span>
              </td>
              <td class="py-3 px-4 text-[11px] text-zinc-500">
                {{ cat.slug }}
              </td>
              <td class="py-3 px-4 text-xs font-sans text-zinc-600 max-w-sm truncate">
                {{ cat.description || '—' }}
              </td>
              <td class="py-3 px-4 text-center">
                <span class="px-2 py-0.5 rounded-full text-[10px] font-medium bg-zinc-100 text-zinc-700 border border-zinc-200">
                  {{ cat.productCount ?? 0 }}
                </span>
              </td>
              <td class="py-3 px-5 text-right font-sans">
                <div class="flex items-center justify-end gap-1">
                  <button
                    @click="openEditModal(cat)"
                    class="p-1.5 rounded-md text-zinc-500 hover:text-zinc-900 hover:bg-zinc-100 transition-colors"
                    title="Chỉnh sửa"
                  >
                    <Edit3 class="w-3.5 h-3.5" />
                  </button>
                  <button
                    @click="askDelete(cat)"
                    class="p-1.5 rounded-md text-zinc-500 hover:text-rose-600 hover:bg-rose-50 transition-colors"
                    title="Xóa"
                  >
                    <Trash2 class="w-3.5 h-3.5" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Category Form Modal (Add / Edit) -->
    <Teleport to="body">
      <div
        v-if="isModalOpen"
        class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-zinc-900/40 backdrop-blur-sm"
        @click.self="isModalOpen = false"
      >
      <div class="w-full max-w-xl max-h-[90vh] overflow-y-auto bg-white border border-zinc-200 rounded-xl p-5 shadow-2xl space-y-4">
        <div class="flex items-center justify-between pb-2 border-b border-zinc-100">
          <h3 class="text-sm font-semibold text-zinc-900">
            {{ editingId ? 'Cập nhật danh mục' : 'Thêm danh mục mới' }}
          </h3>
          <button @click="isModalOpen = false" class="text-zinc-400 hover:text-zinc-600 text-xs">✕</button>
        </div>

        <form @submit.prevent="submitCategory" class="space-y-3.5">
          <div>
            <label class="block text-xs font-medium text-zinc-700 mb-1">Tên danh mục *</label>
            <input
              v-model="modalForm.name"
              @input="autoGenerateSlug"
              type="text"
              required
              aria-label="Tên danh mục"
              placeholder="e.g. Điện thoại & Phụ kiện"
              class="w-full bg-white border border-zinc-200 rounded-lg px-3 py-2 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900 focus:ring-1 focus:ring-zinc-900/10 transition-colors"
            />
          </div>

          <div>
            <label class="block text-xs font-medium text-zinc-700 mb-1">Slug URL *</label>
            <input
              v-model="modalForm.slug"
              type="text"
              required
              aria-label="Slug URL"
              placeholder="e.g. dien-thoai-phu-kien"
              class="w-full bg-white border border-zinc-200 rounded-lg px-3 py-2 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900 focus:ring-1 focus:ring-zinc-900/10 transition-colors"
            />
          </div>

          <div>
            <label class="block text-xs font-medium text-zinc-700 mb-1">Mô tả</label>
            <textarea
              v-model="modalForm.description"
              rows="2"
              aria-label="Mô tả danh mục"
              placeholder="Mô tả ngành hàng..."
              class="w-full bg-white border border-zinc-200 rounded-lg px-3 py-2 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900 focus:ring-1 focus:ring-zinc-900/10 transition-colors"
            ></textarea>
          </div>

          <!-- Mega Menu Configuration Section -->
          <div class="pt-3 border-t border-zinc-100 space-y-3">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold text-zinc-800">Cấu hình Mega Menu (tùy chọn)</span>
              <span class="text-[10px] text-zinc-400">Để trống sẽ tự lấy sản phẩm thật</span>
            </div>

            <!-- Promo Banner Card -->
            <div class="p-3 rounded-lg bg-zinc-50 border border-zinc-200/80 space-y-2">
              <div class="text-[11px] font-medium text-zinc-700">Card nổi bật góc phải</div>
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-2">
                <input
                  v-model="modalForm.promoTag"
                  type="text"
                  placeholder="Tag (vd: BÁN CHẠY SỐ 1)"
                  class="bg-white border border-zinc-200 rounded-lg px-2.5 py-1.5 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900"
                />
                <input
                  v-model="modalForm.promoTitle"
                  type="text"
                  placeholder="Tiêu đề (vd: MacBook Pro 14)"
                  class="bg-white border border-zinc-200 rounded-lg px-2.5 py-1.5 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900"
                />
              </div>
              <input
                v-model="modalForm.promoSubtitle"
                type="text"
                placeholder="Mô tả ngắn (vd: Chip M3 Pro, pin 18h)"
                class="w-full bg-white border border-zinc-200 rounded-lg px-2.5 py-1.5 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900"
              />
              <div class="grid grid-cols-1 sm:grid-cols-2 gap-2">
                <input
                  v-model="modalForm.promoImageUrl"
                  type="text"
                  placeholder="URL ảnh banner"
                  class="bg-white border border-zinc-200 rounded-lg px-2.5 py-1.5 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900"
                />
                <input
                  v-model="modalForm.promoLink"
                  type="text"
                  placeholder="Link (vd: /products/3)"
                  class="bg-white border border-zinc-200 rounded-lg px-2.5 py-1.5 text-xs text-zinc-900 placeholder-zinc-400 focus:outline-none focus:border-zinc-900"
                />
              </div>
            </div>

            <!-- Highlights Tags -->
            <div class="p-3 rounded-lg bg-zinc-50 border border-zinc-200/80 space-y-2">
              <div class="flex items-center justify-between">
                <span class="text-[11px] font-medium text-zinc-700">Phân loại đặc sắc (tối đa 5)</span>
                <button
                  v-if="modalForm.highlights.length < 5"
                  type="button"
                  @click="addHighlightRow"
                  class="text-[11px] font-medium text-zinc-700 hover:text-zinc-950 px-2 py-0.5 rounded border border-zinc-200 bg-white"
                >
                  + Thêm ô
                </button>
              </div>
              <div
                v-for="(hl, idx) in modalForm.highlights"
                :key="idx"
                class="grid grid-cols-12 gap-1.5 items-center"
              >
                <input
                  v-model="hl.label"
                  type="text"
                  placeholder="Nhãn (vd: Gaming RTX)"
                  class="col-span-5 bg-white border border-zinc-200 rounded-lg px-2 py-1.5 text-xs text-zinc-900"
                />
                <input
                  v-model="hl.keyword"
                  type="text"
                  placeholder="Từ khóa lọc"
                  class="col-span-4 bg-white border border-zinc-200 rounded-lg px-2 py-1.5 text-xs text-zinc-900"
                />
                <select
                  v-model="hl.iconKey"
                  class="col-span-2 bg-white border border-zinc-200 rounded-lg px-1.5 py-1.5 text-[11px] text-zinc-700"
                >
                  <option value="sparkles">AI</option>
                  <option value="cpu">CPU</option>
                  <option value="zap">Nhanh</option>
                  <option value="gamepad">Game</option>
                  <option value="monitor">Màn</option>
                  <option value="smartphone">Phone</option>
                  <option value="laptop">Laptop</option>
                  <option value="headphones">Âm thanh</option>
                </select>
                <button
                  type="button"
                  @click="modalForm.highlights.splice(idx, 1)"
                  class="col-span-1 text-zinc-400 hover:text-rose-600 text-xs text-center"
                  title="Xóa"
                >
                  ✕
                </button>
              </div>
              <div v-if="modalForm.highlights.length === 0" class="text-[11px] text-zinc-400">
                Chưa có ô phân loại đặc sắc nào.
              </div>
            </div>
          </div>

          <div class="pt-3 border-t border-zinc-100 flex items-center justify-end gap-2.5">
            <button
              type="button"
              @click="isModalOpen = false"
              class="px-3 py-1.5 rounded-lg text-xs font-medium text-zinc-700 hover:text-zinc-900 bg-white hover:bg-zinc-50 border border-zinc-200 shadow-xs transition-colors"
            >
              Hủy
            </button>
            <button
              type="submit"
              :disabled="isSubmitting"
              class="px-3.5 py-1.5 rounded-lg bg-zinc-900 hover:bg-zinc-800 text-white text-xs font-medium shadow-sm flex items-center gap-2 transition-colors disabled:opacity-50"
            >
              <Loader2 v-if="isSubmitting" class="w-3.5 h-3.5  motion-reduce:animate-none" />
              <span>{{ isSubmitting ? 'Đang lưu...' : 'Lưu danh mục' }}</span>
            </button>
          </div>
        </form>
      </div>
      </div>
    </Teleport>

    <!-- Confirm Delete Modal -->
    <ConfirmModal
      :is-open="isConfirmOpen"
      title="Xóa danh mục"
      :message="`Bạn có chắc chắn muốn xóa danh mục '${categoryToDelete?.name}'? Các sản phẩm thuộc danh mục này có thể bị ảnh hưởng.`"
      confirm-text="Xóa danh mục"
      :is-loading="isDeleting"
      @confirm="executeDelete"
      @cancel="isConfirmOpen = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Edit3, Trash2, Folder, Loader2 } from 'lucide-vue-next'
import { toast } from 'vue-sonner'
import ConfirmModal from '@/components/common/ConfirmModal.vue'
import CustomSelect, { type CustomSelectOption } from '@/components/common/CustomSelect.vue'
import { fetchCategories, createCategory, updateCategory, deleteCategory } from '@/api/categories'
import type { Category } from '@/types'

const categories = ref<Category[]>([])
const isLoading = ref(false)
const keyword = ref('')
const productPresenceFilter = ref<'ALL' | 'HAS_PRODUCTS' | 'EMPTY'>('ALL')
const sortOption = ref<'DEFAULT' | 'NAME_ASC' | 'PRODUCTS_DESC'>('DEFAULT')

const presenceOptions: CustomSelectOption[] = [
  { value: 'ALL', label: 'Tất cả danh mục' },
  { value: 'HAS_PRODUCTS', label: 'Đã có sản phẩm' },
  { value: 'EMPTY', label: 'Chưa có sản phẩm' }
]

const sortOptions: CustomSelectOption[] = [
  { value: 'DEFAULT', label: 'Mặc định' },
  { value: 'NAME_ASC', label: 'Tên A–Z' },
  { value: 'PRODUCTS_DESC', label: 'Nhiều sản phẩm nhất' }
]

const filteredCategories = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  const list = categories.value.filter((cat) => {
    const matchesKeyword =
      !kw ||
      cat.name.toLowerCase().includes(kw) ||
      cat.slug.toLowerCase().includes(kw) ||
      (cat.description || '').toLowerCase().includes(kw)
    const count = cat.productCount ?? 0
    const matchesPresence =
      productPresenceFilter.value === 'ALL' ||
      (productPresenceFilter.value === 'HAS_PRODUCTS' && count > 0) ||
      (productPresenceFilter.value === 'EMPTY' && count === 0)
    return matchesKeyword && matchesPresence
  })

  if (sortOption.value === 'NAME_ASC') {
    return [...list].sort((a, b) => a.name.localeCompare(b.name, 'vi'))
  }
  if (sortOption.value === 'PRODUCTS_DESC') {
    return [...list].sort((a, b) => (b.productCount ?? 0) - (a.productCount ?? 0))
  }
  return list
})

function resetFilters() {
  keyword.value = ''
  productPresenceFilter.value = 'ALL'
  sortOption.value = 'DEFAULT'
}

const isModalOpen = ref(false)
const isSubmitting = ref(false)
const editingId = ref<number | null>(null)

const modalForm = reactive({
  name: '',
  slug: '',
  description: '',
  promoTag: '',
  promoTitle: '',
  promoSubtitle: '',
  promoImageUrl: '',
  promoLink: '',
  highlights: [] as { label: string; keyword: string; iconKey: string }[]
})

function addHighlightRow() {
  if (modalForm.highlights.length < 5) {
    modalForm.highlights.push({ label: '', keyword: '', iconKey: 'sparkles' })
  }
}

const isConfirmOpen = ref(false)
const isDeleting = ref(false)
const categoryToDelete = ref<Category | null>(null)

async function loadCategories() {
  isLoading.value = true
  try {
    categories.value = await fetchCategories()
  } finally {
    isLoading.value = false
  }
}

function openAddModal() {
  editingId.value = null
  modalForm.name = ''
  modalForm.slug = ''
  modalForm.description = ''
  modalForm.promoTag = ''
  modalForm.promoTitle = ''
  modalForm.promoSubtitle = ''
  modalForm.promoImageUrl = ''
  modalForm.promoLink = ''
  modalForm.highlights = []
  isModalOpen.value = true
}

function openEditModal(c: Category) {
  editingId.value = c.id
  modalForm.name = c.name
  modalForm.slug = c.slug
  modalForm.description = c.description || ''
  const cfg = c.megaMenuConfig
  modalForm.promoTag = cfg?.promoBanner?.tag || ''
  modalForm.promoTitle = cfg?.promoBanner?.title || ''
  modalForm.promoSubtitle = cfg?.promoBanner?.subtitle || ''
  modalForm.promoImageUrl = cfg?.promoBanner?.imageUrl || ''
  modalForm.promoLink = cfg?.promoBanner?.link || ''
  modalForm.highlights = (cfg?.highlights || []).map((h) => ({
    label: h.label || '',
    keyword: h.keyword || '',
    iconKey: h.iconKey || 'sparkles'
  }))
  isModalOpen.value = true
}

function autoGenerateSlug() {
  if (!editingId.value && modalForm.name) {
    modalForm.slug = modalForm.name
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/[đĐ]/g, 'd')
      .replace(/([^0-9a-z-\s])/g, '')
      .replace(/\s+/g, '-')
      .replace(/-+/g, '-')
      .replace(/^-+|-+$/g, '')
  }
}

async function submitCategory() {
  if (!modalForm.name || !modalForm.slug) {
    toast.warning('Vui lòng nhập tên và slug cho danh mục.')
    return
  }
  isSubmitting.value = true
  const cleanedHighlights = modalForm.highlights
    .filter((h) => h.label.trim() && h.keyword.trim())
    .map((h) => ({ label: h.label.trim(), keyword: h.keyword.trim(), iconKey: h.iconKey || 'sparkles' }))
  const hasPromo = [modalForm.promoTag, modalForm.promoTitle, modalForm.promoSubtitle, modalForm.promoImageUrl, modalForm.promoLink]
    .some((v) => v.trim().length > 0)
  const payload: Partial<Category> = {
    name: modalForm.name,
    slug: modalForm.slug,
    description: modalForm.description,
    megaMenuConfig: {
      highlights: cleanedHighlights,
      promoBanner: hasPromo
        ? {
            tag: modalForm.promoTag.trim() || undefined,
            title: modalForm.promoTitle.trim() || undefined,
            subtitle: modalForm.promoSubtitle.trim() || undefined,
            imageUrl: modalForm.promoImageUrl.trim() || undefined,
            link: modalForm.promoLink.trim() || undefined
          }
        : undefined
    }
  }
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, payload)
      toast.success('Đã cập nhật danh mục thành công!')
    } else {
      await createCategory(payload)
      toast.success('Đã thêm danh mục mới thành công!')
    }
    isModalOpen.value = false
    await loadCategories()
  } catch (err: any) {
    toast.error(err.response?.data?.message || 'Có lỗi xảy ra khi lưu danh mục.')
  } finally {
    isSubmitting.value = false
  }
}

function askDelete(c: Category) {
  categoryToDelete.value = c
  isConfirmOpen.value = true
}

async function executeDelete() {
  if (!categoryToDelete.value) return
  const deletedName = categoryToDelete.value.name
  isDeleting.value = true
  try {
    await deleteCategory(categoryToDelete.value.id)
    isConfirmOpen.value = false
    categoryToDelete.value = null
    toast.success(`Đã xóa danh mục "${deletedName}" thành công`)
    await loadCategories()
  } catch (err: any) {
    toast.error(err.response?.data?.message || 'Không thể xóa danh mục.')
  } finally {
    isDeleting.value = false
  }
}

onMounted(() => {
  loadCategories()
})
</script>
