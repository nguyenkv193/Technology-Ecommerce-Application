<template>
  <div class="inline-flex items-center">
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      class="hidden"
      @change="handleFileChange"
    />
    <button
      type="button"
      :disabled="isUploading"
      @click="fileInput?.click()"
      class="px-3 py-2 rounded-lg border border-zinc-200 bg-white hover:bg-zinc-50 text-xs font-medium text-zinc-700 inline-flex items-center gap-1.5 transition-colors disabled:opacity-50 whitespace-nowrap cursor-pointer"
    >
      <Loader2 v-if="isUploading" class="w-3.5 h-3.5 animate-spin" />
      <Upload v-else class="w-3.5 h-3.5" />
      <span>{{ isUploading ? 'Đang tải...' : 'Tải ảnh lên' }}</span>
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Upload, Loader2 } from 'lucide-vue-next'
import { toast } from 'vue-sonner'
import { uploadAdminImage, type UploadFolder } from '@/api/uploads'

const props = withDefaults(defineProps<{
  folder?: UploadFolder
}>(), {
  folder: 'techstore'
})

const emit = defineEmits<{
  (e: 'uploaded', url: string): void
}>()

const fileInput = ref<HTMLInputElement | null>(null)
const isUploading = ref(false)
const MAX_FILE_BYTES = 5 * 1024 * 1024

const handleFileChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return

  if (!file.type.startsWith('image/')) {
    toast.error('Vui lòng chọn file ảnh hợp lệ')
    return
  }
  if (file.size > MAX_FILE_BYTES) {
    toast.error('Dung lượng ảnh tối đa 5MB')
    return
  }

  isUploading.value = true
  try {
    const url = await uploadAdminImage(file, props.folder)
    emit('uploaded', url)
    toast.success('Đã tải ảnh lên Cloudinary')
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || 'Không thể tải ảnh lên'
    toast.error(msg)
  } finally {
    isUploading.value = false
  }
}
</script>
