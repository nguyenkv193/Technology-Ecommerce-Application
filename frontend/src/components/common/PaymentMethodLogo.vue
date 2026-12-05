<template>
  <!-- COD -->
  <span
    v-if="method === 'COD'"
    class="inline-flex items-center justify-center bg-emerald-50 border border-emerald-200/80 text-emerald-700 shrink-0"
    :class="size === 'sm' ? 'w-5 h-5 rounded-md' : 'w-7 h-7 rounded-lg'"
    title="COD (Tiền mặt)"
    aria-hidden="true"
  >
    <svg :class="size === 'sm' ? 'w-3 h-3' : 'w-4 h-4'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <rect x="2" y="6" width="20" height="12" rx="2" />
      <circle cx="12" cy="12" r="2.5" />
      <path d="M6 12h.01M18 12h.01" />
    </svg>
  </span>

  <!-- VietQR -->
  <span
    v-else-if="method === 'BANK_TRANSFER'"
    class="inline-flex items-center justify-center bg-white border border-zinc-200/80 shrink-0 overflow-hidden"
    :class="size === 'sm' ? 'w-5 h-5 rounded-md p-0.5' : 'w-7 h-7 rounded-lg p-0.5'"
    title="VietQR (Chuyển khoản)"
    aria-hidden="true"
  >
    <img src="/payments/vietqr.png" alt="VietQR" class="w-full h-full object-contain" />
  </span>

  <!-- VNPay -->
  <span
    v-else-if="method === 'VNPAY'"
    class="inline-flex items-center justify-center bg-white border border-zinc-200/80 shrink-0 overflow-hidden"
    :class="size === 'sm' ? 'w-5 h-5 rounded-md p-0.5' : 'w-7 h-7 rounded-lg p-0.5'"
    title="VNPay (ATM / QR)"
    aria-hidden="true"
  >
    <img src="/payments/vnpay.png" alt="VNPay" class="w-full h-full object-contain" />
  </span>

  <!-- MoMo -->
  <span
    v-else-if="method === 'MOMO'"
    class="inline-flex items-center justify-center bg-white border border-zinc-200/80 shrink-0 overflow-hidden"
    :class="size === 'sm' ? 'w-5 h-5 rounded-md p-0.5' : 'w-7 h-7 rounded-lg p-0.5'"
    title="Ví MoMo"
    aria-hidden="true"
  >
    <img src="/payments/momo.png" alt="MoMo" class="w-full h-full object-contain rounded-xs" />
  </span>
</template>

<script setup lang="ts">
import type { PaymentMethod } from '@/types'

withDefaults(
  defineProps<{
    method: PaymentMethod
    size?: 'sm' | 'md'
  }>(),
  {
    size: 'md'
  }
)
</script>
