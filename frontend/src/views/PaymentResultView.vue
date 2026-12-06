<template>
  <div class="max-w-lg mx-auto py-12 px-4">
    <!-- Simulated Sandbox Gateway Card -->
    <div v-if="isSimulated && !completedStatus" class="bg-white border border-zinc-200 rounded-2xl p-6 sm:p-8 shadow-sm space-y-5">
      <div class="flex items-center justify-between pb-4 border-b border-zinc-100">
        <div class="flex items-center gap-2.5">
          <span
            class="px-2.5 py-1 rounded-lg text-xs font-bold text-white"
            :class="gateway === 'MOMO' ? 'bg-[#a50064]' : 'bg-[#005baa]'"
          >
            {{ gatewayLabel }}
          </span>
          <span class="text-xs font-medium text-zinc-500">Sandbox Mô Phỏng</span>
        </div>
        <span class="text-[11px] font-mono text-zinc-500">{{ orderCode }}</span>
      </div>

      <div class="space-y-2 text-center py-2">
        <p class="text-xs text-zinc-500">Số tiền thanh toán</p>
        <div class="text-2xl font-bold text-zinc-900">{{ formatPrice(amount) }}</div>
        <p class="text-[11px] text-zinc-400">
          Chưa cấu hình key Sandbox thật trong <code>.env</code> nên hệ thống hiển thị màn hình mô phỏng để test luồng.
        </p>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
        <button
          type="button"
          :disabled="processing"
          @click="submitSimulated('SUCCESS')"
          class="py-2.5 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold transition cursor-pointer disabled:opacity-50"
        >
          {{ processing ? 'Đang xử lý...' : 'Thanh toán thành công' }}
        </button>
        <button
          type="button"
          :disabled="processing"
          @click="submitSimulated('FAILED')"
          class="py-2.5 px-4 rounded-xl bg-zinc-100 hover:bg-zinc-200 text-zinc-700 text-xs font-semibold transition cursor-pointer disabled:opacity-50"
        >
          Hủy / Thất bại
        </button>
      </div>
    </div>

    <!-- Payment Result Card -->
    <div v-else class="bg-white border border-zinc-200 rounded-2xl p-6 sm:p-8 shadow-sm text-center space-y-4">
      <div
        class="w-14 h-14 mx-auto rounded-full flex items-center justify-center"
        :class="isSuccess ? 'bg-emerald-50 text-emerald-600' : 'bg-rose-50 text-rose-600'"
      >
        <svg v-if="isSuccess" class="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
          <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
          <polyline points="22 4 12 14.01 9 11.01" />
        </svg>
        <svg v-else class="w-7 h-7" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
          <circle cx="12" cy="12" r="10" />
          <path d="m15 9-6 6M9 9l6 6" />
        </svg>
      </div>

      <div class="space-y-1">
        <h1 class="text-lg font-bold text-zinc-900">
          {{ isSuccess ? 'Thanh toán thành công!' : 'Thanh toán chưa hoàn tất' }}
        </h1>
        <p class="text-xs text-zinc-500">
          Cổng thanh toán: <strong>{{ gatewayLabel }}</strong>
          <template v-if="orderCode"> · Mã đơn: <span class="font-mono">{{ orderCode }}</span></template>
        </p>
        <p v-if="!isSuccess" class="text-[11px] text-zinc-400 pt-1">
          Bạn có thể vào mục Đơn hàng để thử thanh toán lại hoặc đổi sang phương thức khác (VietQR, MoMo, COD).
        </p>
      </div>

      <div class="pt-3 flex items-center justify-center gap-3">
        <router-link
          to="/orders"
          class="px-5 py-2.5 rounded-xl bg-zinc-900 hover:bg-zinc-800 text-white text-xs font-semibold transition"
        >
          Xem đơn hàng của tôi
        </router-link>
        <router-link
          to="/products"
          class="px-5 py-2.5 rounded-xl border border-zinc-200 hover:bg-zinc-50 text-zinc-700 text-xs font-semibold transition"
        >
          Tiếp tục mua sắm
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { toast } from 'vue-sonner'
import { orderApi } from '@/api/orderApi'

const route = useRoute()
const processing = ref(false)
const completedStatus = ref<'SUCCESS' | 'FAILED' | null>(null)

const gateway = computed(() => String(route.query.gateway || 'VNPAY').toUpperCase())
const gatewayLabel = computed(() => (gateway.value === 'MOMO' ? 'Ví MoMo' : 'VNPay'))
const orderCode = computed(() => String(route.query.orderCode || route.query.orderId || ''))
const amount = computed(() => Number(route.query.amount || 0))
const isSimulated = computed(() => route.query.simulated === 'true')

const isSuccess = computed(() => {
  if (completedStatus.value) return completedStatus.value === 'SUCCESS'
  if (route.query.resultCode !== undefined) return String(route.query.resultCode) === '0'
  return String(route.query.status || '').toLowerCase() === 'success'
})

const formatPrice = (value: number) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0)

const submitSimulated = async (status: 'SUCCESS' | 'FAILED') => {
  if (!orderCode.value) return
  processing.value = true
  try {
    await orderApi.confirmSandboxPayment(orderCode.value, status)
    completedStatus.value = status
    if (status === 'SUCCESS') {
      toast.success('Thanh toán mô phỏng thành công!')
    } else {
      toast.info('Đã ghi nhận thanh toán thất bại')
    }
  } catch (err: any) {
    toast.error(err?.message || 'Không thể xác nhận thanh toán')
  } finally {
    processing.value = false
  }
}
</script>
