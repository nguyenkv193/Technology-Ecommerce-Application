<template>
  <Teleport to="body">
    <div
      v-if="isOpen"
    role="dialog"
    aria-modal="true"
    :aria-label="title"
    tabindex="-1"
    class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-zinc-900/40 backdrop-blur-sm"
    @click.self="emit('cancel')"
    @keydown.esc="emit('cancel')"
  >
    <div class="w-full max-w-md bg-white border border-zinc-200 rounded-xl p-5 shadow-2xl relative">
      <div class="flex items-start gap-3.5">
        <div
          class="w-9 h-9 rounded-lg flex items-center justify-center shrink-0"
          :class="isDanger ? 'bg-rose-50 text-rose-600 border border-rose-200' : 'bg-zinc-100 text-zinc-700 border border-zinc-200'"
        >
          <AlertTriangle v-if="isDanger" class="w-4 h-4" />
          <Info v-else class="w-4 h-4" />
        </div>
        <div class="flex-1">
          <h3 class="text-sm font-semibold text-zinc-900">{{ title }}</h3>
          <p class="text-xs text-zinc-500 mt-1 leading-relaxed">{{ message }}</p>
        </div>
      </div>

      <div class="mt-5 flex items-center justify-end gap-2.5 pt-4 border-t border-zinc-100">
        <button
          type="button"
          @click="emit('cancel')"
          class="px-3.5 py-1.5 rounded-lg text-xs font-medium text-zinc-700 hover:text-zinc-900 bg-white hover:bg-zinc-50 border border-zinc-200 shadow-xs transition-colors"
        >
          Hủy bỏ
        </button>
        <button
          type="button"
          @click="emit('confirm')"
          :disabled="isLoading"
          class="px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-colors shadow-sm flex items-center gap-2 disabled:opacity-50"
          :class="isDanger ? 'bg-rose-600 hover:bg-rose-700 text-white' : 'bg-zinc-900 hover:bg-zinc-800 text-white'"
        >
          <Loader2 v-if="isLoading" class="w-3.5 h-3.5 animate-spin motion-reduce:animate-none" />
          <span>{{ confirmText }}</span>
        </button>
      </div>
    </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { AlertTriangle, Info, Loader2 } from 'lucide-vue-next'

withDefaults(
  defineProps<{
    isOpen: boolean
    title: string
    message: string
    confirmText?: string
    isDanger?: boolean
    isLoading?: boolean
  }>(),
  {
    confirmText: 'Xác nhận',
    isDanger: true,
    isLoading: false
  }
)

const emit = defineEmits<{
  (e: 'confirm'): void
  (e: 'cancel'): void
}>()
</script>
