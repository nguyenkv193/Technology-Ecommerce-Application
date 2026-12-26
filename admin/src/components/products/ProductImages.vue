<template>
  <fieldset :disabled="disabled" class="min-w-0 bg-white border border-zinc-200 rounded-xl p-5 shadow-sm space-y-3">
    <h2 class="text-xs font-semibold uppercase text-zinc-900">Hình ảnh sản phẩm</h2>
    <input ref="picker" type="file" accept="image/*" multiple hidden @change="selectFiles" />
    <button type="button" class="flex w-full items-center justify-center gap-2 rounded-lg border border-dashed border-zinc-300 bg-zinc-50 py-4 text-xs font-semibold hover:bg-zinc-100" @click="picker?.click()">
      <Images class="size-4" /> Chọn nhiều ảnh
    </button>
    <p class="text-xs text-zinc-500">Tối đa 5 MB mỗi ảnh. Ảnh chỉ tải lên khi lưu sản phẩm.</p>
    <div class="flex gap-2">
      <input v-model="link" type="url" aria-label="URL ảnh" placeholder="Dán URL ảnh" class="min-w-0 flex-1 rounded-lg border border-zinc-200 px-3 py-2 text-xs" @keydown.enter.prevent="addLink" />
      <button type="button" class="rounded-lg border border-zinc-200 px-3 text-xs font-medium disabled:opacity-50" :disabled="!link.trim()" @click="addLink">Thêm</button>
    </div>
    <div v-if="items.length" class="grid grid-cols-2 gap-2">
      <div v-for="(item, index) in items" :key="item.preview" class="relative">
        <button type="button" :aria-pressed="index === 0" class="w-full rounded-lg overflow-hidden border text-xs font-medium" :class="index === 0 ? 'border-zinc-900 bg-zinc-900 text-white' : 'border-zinc-200 hover:border-zinc-500'" @click="makeCover(index)">
          <img :src="item.preview" :alt="'Ảnh ' + (index + 1)" class="aspect-square w-full object-contain bg-white p-2" />
          <span class="block py-2">{{ index === 0 ? 'Đại diện' : 'Đặt làm đại diện' }}</span>
        </button>
        <button type="button" :aria-label="'Bỏ ảnh ' + (index + 1)" class="absolute right-1 top-1 rounded-full bg-white p-1.5 shadow hover:text-red-600" @click="remove(index)">
          <X class="size-4" />
        </button>
      </div>
    </div>
  </fieldset>
</template>

<script setup lang="ts">
import { onUnmounted, ref } from 'vue'
import { Images, X } from 'lucide-vue-next'
import { toast } from 'vue-sonner'
import { uploadAdminImage } from '@/api/uploads'
import type { ProductImage } from '@/types'

const props = defineProps<{ initialUrls: string[], disabled: boolean }>()
type Entry = { preview: string, file?: File, url?: string }
const items = ref<Entry[]>(props.initialUrls.map(url => ({ preview: url, url })))
const picker = ref<HTMLInputElement>()
const link = ref('')

function selectFiles(event: Event) {
  const input = event.target as HTMLInputElement
  for (const file of Array.from(input.files ?? [])) {
    if (!file.type.startsWith('image/') || !file.size || file.size > 5 * 1024 * 1024) {
      toast.error(file.name + ' phải là ảnh hợp lệ, tối đa 5 MB.')
      continue
    }
    if (items.value.some(({ file: f }) => f && f.name === file.name && f.size === file.size && f.lastModified === file.lastModified)) continue
    items.value.push({ file, preview: URL.createObjectURL(file) })
  }
  input.value = ''
}

function addLink() {
  const url = link.value.trim()
  if (!url) return true
  if (!/^https?:\/\//i.test(url) || !URL.canParse(url)) {
    toast.warning('Vui lòng nhập URL ảnh HTTP hoặc HTTPS hợp lệ.')
    return false
  }
  if (!items.value.some(item => item.url === url)) items.value.push({ preview: url, url })
  link.value = ''
  return true
}

function makeCover(index: number) {
  const [item] = items.value.splice(index, 1)
  if (item) items.value.unshift(item)
}

function release(item: Entry) {
  if (item.file) URL.revokeObjectURL(item.preview)
}

function remove(index: number) {
  items.value.splice(index, 1).forEach(release)
}

onUnmounted(() => items.value.forEach(release))

async function resolveImages(): Promise<ProductImage[] | null> {
  if (!addLink()) return null
  const images: ProductImage[] = []
  for (const item of items.value) {
    if (!item.url && item.file) item.url = await uploadAdminImage(item.file, 'products')
    if (!item.url) throw new Error('Không nhận được URL ảnh.')
    images.push({ url: item.url, isThumbnail: !images.length, sortOrder: images.length })
  }
  return images
}

defineExpose({ resolveImages })
</script>
