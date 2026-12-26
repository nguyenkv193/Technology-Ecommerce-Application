<template>
  <div ref="root" class="relative min-w-0 flex-1 lg:flex-none" @keydown.esc="close"
    @focusout="onFocusOut">
    <button ref="trigger" type="button" :aria-expanded="open" :aria-label="label + ': ' + selected"
      class="flex h-9 w-full items-center justify-between gap-1 rounded-xl border bg-white px-2 text-xs font-medium text-zinc-800 transition-colors sm:px-3 lg:min-w-32"
      :class="open ? 'border-red-600 ring-2 ring-red-100' : 'border-zinc-200 hover:border-zinc-400'"
      @click="open = !open">
      <span class="truncate">{{ selected }}</span>
      <ChevronDown class="size-3.5 shrink-0 text-zinc-500 motion-safe:transition-transform" :class="{ 'rotate-180': open }" />
    </button>
    <Transition name="sort">
      <div v-if="open" role="group" :aria-label="label"
        class="absolute right-0 z-30 mt-2 w-max min-w-full rounded-xl border border-zinc-200 bg-white p-1 shadow-lg">
        <button v-for="option in options" :key="option.value" type="button"
          :aria-pressed="option.value === modelValue"
          class="flex min-h-10 w-full items-center justify-between gap-4 rounded-lg px-3 text-xs font-medium text-zinc-700 hover:bg-zinc-50 aria-pressed:bg-red-50 aria-pressed:text-red-700"
          @click="choose(option.value)">
          {{ option.label }}
          <Check class="size-4" :class="{ invisible: option.value !== modelValue }" />
        </button>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { Check, ChevronDown } from 'lucide-vue-next'

const props = defineProps<{
  label: string
  options: { value: string; label: string }[]
  modelValue: string
}>()
const emit = defineEmits<{ 'update:modelValue': [value: string]; change: [] }>()
const selected = computed(() => props.options.find(o => o.value === props.modelValue)?.label)
const root = ref<HTMLElement>()
const trigger = ref<HTMLButtonElement>()
const open = ref(false)

function close() {
  open.value = false
  trigger.value?.focus()
}
function choose(value: string) {
  if (value !== props.modelValue) {
    emit('update:modelValue', value)
    emit('change')
  }
  close()
}
function onFocusOut(event: FocusEvent) {
  if (event.relatedTarget instanceof Node && !root.value?.contains(event.relatedTarget)) open.value = false
}
function outside(event: PointerEvent) {
  if (!root.value?.contains(event.target as Node)) open.value = false
}
onMounted(() => document.addEventListener('pointerdown', outside))
onUnmounted(() => document.removeEventListener('pointerdown', outside))
</script>

<style scoped>
@media (prefers-reduced-motion: no-preference) {
  .sort-enter-active, .sort-leave-active { transition: opacity 140ms, transform 140ms; }
  .sort-enter-from, .sort-leave-to { opacity: 0; transform: translateY(-4px); }
}
</style>
