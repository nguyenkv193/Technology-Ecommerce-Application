<template>
  <div class="page-loading space-y-6 sm:space-y-8 pb-20" role="status">
    <span class="sr-only">Đang tải thông tin sản phẩm…</span>
    <div aria-hidden="true" class="space-y-3 border-b border-zinc-200/80 pb-3">
      <div class="placeholder h-3 w-48" />
      <div class="placeholder h-6 w-5/6 max-w-lg" />
      <div class="flex gap-4">
        <div class="placeholder h-4 w-20" />
        <div class="placeholder h-4 w-32" />
      </div>
    </div>

    <div aria-hidden="true" class="grid gap-8 lg:grid-cols-12 lg:gap-10">
      <div class="space-y-6 lg:col-span-7">
        <div class="grid aspect-[4/3] place-items-center rounded-xl border border-zinc-200/90 bg-white sm:aspect-square">
          <div class="flex flex-col items-center gap-4 text-sm font-medium text-zinc-500">
            <div class="product-loader grid size-16 place-items-center text-red-600">
              <Package :size="28" :stroke-width="1.6" />
            </div>
            Đang tải sản phẩm…
          </div>
        </div>
        <div class="flex justify-center gap-3">
          <div v-for="i in 4" :key="i" class="placeholder size-14 sm:size-16" />
        </div>
      </div>

      <div class="space-y-6 lg:col-span-5">
        <div class="space-y-3 rounded-xl border border-zinc-200 bg-white p-5">
          <div class="placeholder h-7 w-2/5" />
          <div class="placeholder h-3 w-3/5" />
        </div>
        <div v-for="n in [3, 4]" :key="n" class="space-y-3">
          <div class="placeholder h-4 w-28" />
          <div class="flex gap-2">
            <div v-for="i in n" :key="i" class="placeholder h-12 flex-1" />
          </div>
        </div>
        <div class="space-y-4 rounded-xl border border-zinc-200 bg-white p-5">
          <div class="placeholder h-4 w-1/3" />
          <div class="placeholder h-3 w-full" />
          <div class="placeholder h-3 w-3/4" />
        </div>
        <div class="placeholder h-14" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Package } from 'lucide-vue-next'
</script>

<style scoped>
.placeholder {
  border-radius: 0.5rem;
  background: linear-gradient(105deg, #e9e9ee 35%, #f6f6f9 50%, #e9e9ee 65%) 100% 0 / 250% 100%;
}

.product-loader {
  position: relative;
}

.product-loader::before {
  content: '';
  position: absolute;
  inset: 0;
  border: 2px solid #fee2e2;
  border-top-color: currentColor;
  border-radius: 50%;
}

@media (prefers-reduced-motion: no-preference) {
  .placeholder { animation: shimmer 1.8s ease-in-out infinite; }
  .product-loader::before { animation: orbit 1s linear infinite; }
}

@keyframes shimmer {
  to { background-position: 0 0; }
}

@keyframes orbit {
  to { transform: rotate(1turn); }
}
</style>
