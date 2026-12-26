<template>
  <div ref="widget" class="fixed bottom-5 right-5 z-50 flex flex-col items-end font-sans">
    <!-- Chat Panel -->
    <transition
      enter-active-class="transition duration-200 ease-out"
      enter-from-class="opacity-0 translate-y-4 scale-95"
      enter-to-class="opacity-100 translate-y-0 scale-100"
      leave-active-class="transition duration-150 ease-in"
      leave-from-class="opacity-100 translate-y-0 scale-100"
      leave-to-class="opacity-0 translate-y-4 scale-95"
    >
      <div
        v-if="isOpen"
        class="mb-2.5 w-[calc(100vw-2.5rem)] sm:w-[390px] h-[440px] max-h-[calc(100dvh-200px)] bg-white border border-zinc-200/80 rounded-3xl shadow-[0_20px_50px_-12px_rgba(0,0,0,0.22)] flex flex-col overflow-hidden"
      >
        <!-- Header -->
        <div class="px-4 py-3.5 bg-gradient-to-r from-zinc-950 via-zinc-900 to-zinc-800 text-white flex items-center justify-between shrink-0">
          <div class="flex items-center gap-3">
            <div class="w-9 h-9 rounded-2xl bg-white/10 border border-white/15 flex items-center justify-center">
              <Sparkles class="w-4 h-4 text-white" />
            </div>
            <div>
              <h3 class="text-sm font-semibold tracking-tight leading-tight">TechStore AI</h3>
              <p class="text-[11px] text-zinc-400 mt-0.5">Tư vấn sản phẩm, giá &amp; tồn kho thực tế</p>
            </div>
          </div>

          <div class="flex items-center gap-1">
            <button
              v-if="messages.length > 0"
              type="button"
              class="p-2 rounded-xl text-zinc-400 hover:text-white hover:bg-white/10 transition"
              title="Cuộc trò chuyện mới"
              aria-label="Làm mới hội thoại"
              @click="resetChat"
            >
              <RotateCcw class="w-4 h-4" />
            </button>
            <button
              type="button"
              class="p-2 rounded-xl text-zinc-400 hover:text-white hover:bg-white/10 transition"
              aria-label="Đóng chat"
              @click="isOpen = false"
            >
              <X class="w-4 h-4" />
            </button>
          </div>
        </div>

        <!-- Messages -->
        <div ref="messagesContainer" class="flex-1 overflow-y-auto px-4 py-4 space-y-4 bg-[#f8f9fb]">
          <!-- Welcome State -->
          <div v-if="messages.length === 0" class="space-y-2">
            <p class="text-[11px] font-medium text-zinc-400 uppercase tracking-wider px-1">
              Gợi ý nhanh
            </p>
            <div class="flex flex-col gap-2">
              <button
                v-for="preset in quickPrompts"
                :key="preset"
                type="button"
                class="group flex items-center justify-between gap-2 text-xs px-3.5 py-2.5 rounded-xl bg-white border border-zinc-200/80 text-zinc-700 hover:border-zinc-300 hover:bg-zinc-50/80 hover:text-zinc-900 hover:shadow-sm transition text-left"
                @click="sendMessage(preset)"
              >
                <span>{{ preset }}</span>
                <ArrowUpRight class="w-3.5 h-3.5 text-zinc-400 group-hover:text-zinc-600 shrink-0 transition" />
              </button>
            </div>
          </div>

          <!-- Conversation Turns -->
          <div
            v-for="(item, idx) in messages"
            :key="idx"
            class="flex flex-col gap-2.5"
            :class="item.role === 'user' ? 'items-end' : 'items-start'"
          >
            <!-- User Bubble -->
            <div
              v-if="item.role === 'user'"
              class="max-w-[82%] rounded-2xl rounded-br-md px-3.5 py-2.5 text-[13px] whitespace-pre-line leading-relaxed bg-zinc-900 text-white shadow-sm"
            >
              {{ item.content }}
            </div>

            <!-- Assistant Bubble -->
            <div v-else class="w-full flex items-start gap-2">
              <div class="w-6 h-6 rounded-full bg-zinc-900 text-white flex items-center justify-center shrink-0 mt-0.5 shadow-sm">
                <Bot class="w-3.5 h-3.5" />
              </div>
              <div
                class="min-w-0 flex-1 rounded-2xl rounded-tl-md px-3.5 py-3 text-[13px] leading-relaxed bg-white border border-zinc-200/80 text-zinc-800 shadow-sm chat-markdown"
                v-html="formatAssistantMessage(item.content)"
              />
            </div>

            <!-- Horizontal Product Carousel -->
            <div v-if="item.products && item.products.length > 0" class="w-full pl-8">
              <div class="flex items-center justify-between mb-1.5 pr-1">
                <span class="text-[11px] font-medium text-zinc-500">
                  Sản phẩm gợi ý ({{ item.products.length }})
                </span>
                <span v-if="item.products.length > 1" class="text-[10px] text-zinc-400">
                  Lướt ngang để xem thêm →
                </span>
              </div>

              <div class="flex gap-2.5 overflow-x-auto pb-2 snap-x snap-mandatory chat-scroll">
                <router-link
                  v-for="product in item.products"
                  :key="product.id"
                  :to="`/products/${product.id}`"
                  class="snap-start w-[215px] shrink-0 p-2.5 bg-white border border-zinc-200/90 rounded-2xl hover:border-zinc-300 hover:shadow-md transition-all group flex flex-col gap-2"
                  @click="isOpen = false"
                >
                  <div class="flex items-center gap-2.5">
                    <img
                      v-if="product.thumbnailUrl"
                      :src="product.thumbnailUrl"
                      :alt="product.name"
                      class="w-12 h-12 rounded-xl object-contain bg-zinc-50 border border-zinc-100 p-1 shrink-0"
                    />
                    <div
                      v-else
                      class="w-12 h-12 rounded-xl bg-zinc-100 flex items-center justify-center text-zinc-400 shrink-0"
                    >
                      <Package class="w-5 h-5" />
                    </div>
                    <div class="min-w-0 flex-1">
                      <p class="text-[10px] font-medium text-zinc-400 truncate">
                        {{ product.brandName || product.categoryName || 'TechStore' }}
                      </p>
                      <p class="text-xs font-semibold text-zinc-900 line-clamp-2 leading-snug group-hover:underline">
                        {{ product.name }}
                      </p>
                    </div>
                  </div>

                  <div class="flex items-center justify-between gap-1.5 pt-1.5 border-t border-zinc-100">
                    <div class="min-w-0">
                      <p class="text-xs font-bold text-zinc-950 truncate">
                        {{ formatVnd(product.minPrice) }}
                      </p>
                      <p
                        v-if="product.originalPrice && product.minPrice && product.originalPrice > product.minPrice"
                        class="text-[10px] text-zinc-400 line-through truncate"
                      >
                        {{ formatVnd(product.originalPrice) }}
                      </p>
                    </div>
                    <span
                      class="text-[10px] font-semibold px-2 py-0.5 rounded-full shrink-0"
                      :class="product.inStock ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'"
                    >
                      {{ product.inStock ? `Còn ${product.totalStock}` : 'Hết hàng' }}
                    </span>
                  </div>
                </router-link>
              </div>
            </div>
          </div>

          <!-- Typing Indicator -->
          <div v-if="loading" class="flex items-start gap-2">
            <div class="w-6 h-6 rounded-full bg-zinc-900 text-white flex items-center justify-center shrink-0 shadow-sm">
              <Bot class="w-3.5 h-3.5" />
            </div>
            <div class="bg-white border border-zinc-200/80 rounded-2xl rounded-tl-md px-4 py-3 shadow-sm flex items-center gap-1.5">
              <span class="w-1.5 h-1.5 rounded-full bg-zinc-400 animate-bounce [animation-delay:-0.3s]" />
              <span class="w-1.5 h-1.5 rounded-full bg-zinc-400 animate-bounce [animation-delay:-0.15s]" />
              <span class="w-1.5 h-1.5 rounded-full bg-zinc-400 animate-bounce" />
            </div>
          </div>
        </div>

        <!-- Input Bar -->
        <form
          class="p-3 bg-white border-t border-zinc-200/80 flex items-center gap-2 shrink-0"
          @submit.prevent="handleSubmit"
        >
          <input
            v-model="inputText"
            type="text"
            maxlength="1000"
            placeholder="Nhập nhu cầu, tầm giá hoặc tên sản phẩm..."
            class="flex-1 text-[13px] px-3.5 py-2.5 rounded-2xl border border-zinc-200 bg-zinc-50 text-zinc-900 placeholder:text-zinc-400 focus:outline-none focus:border-zinc-400 focus:bg-white focus:ring-2 focus:ring-zinc-900/5 transition"
            :disabled="loading"
          />
          <button
            type="submit"
            :disabled="loading || !inputText.trim()"
            class="w-10 h-10 rounded-2xl bg-zinc-900 text-white hover:bg-zinc-800 disabled:opacity-35 disabled:cursor-not-allowed transition flex items-center justify-center shrink-0 shadow-sm"
            aria-label="Gửi tin nhắn"
          >
            <Send class="w-4 h-4" />
          </button>
        </form>
      </div>
    </transition>

    <!-- Floating Circular Action Stack -->
    <button
      v-if="!isOpen"
      ref="supportButton"
      type="button"
      class="order-last grid size-12 place-items-center rounded-full bg-red-700 text-white shadow-lg ring-2 ring-white active:scale-95 sm:hidden"
      :aria-label="menuOpen ? 'Đóng menu hỗ trợ' : 'Mở menu hỗ trợ'"
      :aria-expanded="menuOpen"
      aria-controls="support-actions"
      @click="menuOpen = !menuOpen"
    >
      <X class="support-icon size-5" :class="{ 'icon-hidden': !menuOpen }" aria-hidden="true" />
      <MessageCircleMore class="support-icon size-6" :class="{ 'icon-hidden': menuOpen }" aria-hidden="true" />
    </button>
    <div id="support-actions" class="flex flex-col items-end gap-3 max-sm:absolute max-sm:bottom-full max-sm:mb-3 max-sm:w-max"
      :class="{ 'menu-collapsed': !menuOpen, 'max-sm:hidden': isOpen }">
      <!-- Hotline -->
      <a
        href="tel:18008889"
        @click="menuOpen = false"
        class="group relative flex items-center"
        aria-label="Gọi hotline 1800 8889"
      >
        <span
          class="flex items-center mr-[-18px] pl-4 pr-6 py-2 rounded-full bg-white border border-zinc-200/80 shadow-md group-hover:shadow-lg transition-all"
        >
          <span class="text-sm font-extrabold tracking-tight text-rose-600 leading-none">
            1800 8889
          </span>
        </span>
        <span class="relative z-10 flex items-center justify-center">
          <span class="absolute inset-0 rounded-full bg-blue-500 soft-pulse" />
          <span
            class="relative w-12 h-12 rounded-full bg-blue-600 text-white shadow-[0_8px_20px_-4px_rgba(37,99,235,0.45)] group-hover:bg-blue-700 group-hover:scale-105 active:scale-95 transition-all flex items-center justify-center ring-2 ring-white"
          >
            <Phone class="w-5 h-5" />
          </span>
        </span>
      </a>

      <!-- Crisp Live Support -->
      <button
        v-if="crispEnabled"
        type="button"
        class="group relative flex items-center"
        aria-label="Chat với tư vấn viên"
        @click="openLiveSupport"
      >
        <span
          class="flex flex-col items-end mr-[-18px] pl-3.5 pr-6 py-1.5 rounded-full bg-white border border-zinc-200/80 shadow-md group-hover:shadow-lg transition-all"
        >
          <span class="text-[9px] font-bold uppercase tracking-wide text-zinc-700 leading-none">
            Chat với
          </span>
          <span class="text-[11px] font-extrabold uppercase text-rose-600 leading-tight mt-0.5">
            Tư vấn viên
          </span>
        </span>
        <span class="relative z-10 flex items-center justify-center">
          <span class="absolute inset-0 rounded-full bg-blue-500 soft-pulse" />
          <span
            class="relative w-12 h-12 rounded-full bg-blue-600 text-white shadow-[0_8px_20px_-4px_rgba(37,99,235,0.45)] group-hover:bg-blue-700 group-hover:scale-105 active:scale-95 transition-all flex items-center justify-center ring-2 ring-white"
          >
            <Headset class="w-5 h-5" />
          </span>
        </span>
      </button>

      <!-- AI Chatbot Toggle -->
      <button
        type="button"
        class="group relative flex items-center"
        aria-label="Mở trợ lý tư vấn AI"
        @click="menuOpen = false; isOpen = !isOpen"
      >
        <span
          class="flex flex-col items-end mr-[-18px] pl-3.5 pr-6 py-1.5 rounded-full bg-white border border-zinc-200/80 shadow-md group-hover:shadow-lg transition-all"
        >
          <span class="text-[9px] font-bold uppercase tracking-wide text-zinc-500 leading-none">
            Hỏi đáp 24/7
          </span>
          <span class="text-[11px] font-extrabold uppercase text-zinc-900 leading-tight mt-0.5">
            Trợ lý AI
          </span>
        </span>
        <span class="relative z-10 flex items-center justify-center">
          <span v-if="!isOpen" class="absolute inset-0 rounded-full bg-zinc-600 soft-pulse" />
          <span
            class="relative w-12 h-12 rounded-full bg-zinc-900 text-white shadow-[0_8px_20px_-4px_rgba(24,24,27,0.45)] group-hover:bg-zinc-800 group-hover:scale-105 active:scale-95 transition-all flex items-center justify-center ring-2 ring-white"
          >
            <X v-if="isOpen" class="w-5 h-5" />
            <Sparkles v-else class="w-5 h-5" />
          </span>
        </span>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, ref } from 'vue'
import { ArrowUpRight, Bot, Headset, MessageCircleMore, Package, Phone, RotateCcw, Send, Sparkles, X } from 'lucide-vue-next'
import { chatApi, type ChatMessage, type ChatProductCard } from '@/api/chatApi'

declare global {
  interface Window {
    $crisp?: unknown[][]
    CRISP_WEBSITE_ID?: string
    CRISP_RUNTIME_CONFIG?: {
      locale?: string
    }
  }
}

import { storeConfig } from '@/storeConfig'
const crispWebsiteId = (storeConfig.crisp || '').trim()
const crispEnabled = Boolean(crispWebsiteId)
const crispGreeted = ref(false)

function initCrisp() {
  if (!crispEnabled || document.getElementById('crisp-script')) return

  window.$crisp = window.$crisp || []
  window.CRISP_WEBSITE_ID = crispWebsiteId
  window.CRISP_RUNTIME_CONFIG = { locale: 'vi' }
  window.$crisp.push(['do', 'chat:hide'])
  window.$crisp.push([
    'on',
    'chat:closed',
    () => {
      window.$crisp?.push(['do', 'chat:hide'])
    }
  ])

  const script = document.createElement('script')
  script.id = 'crisp-script'
  script.async = true
  script.src = 'https://client.crisp.chat/l.js'
  document.head.appendChild(script)
}

function openLiveSupport() {
  menuOpen.value = false
  isOpen.value = false
  window.$crisp?.push(['do', 'chat:show'])
  window.$crisp?.push(['do', 'chat:open'])
  if (!crispGreeted.value) {
    crispGreeted.value = true
    window.$crisp?.push([
      'do',
      'message:show',
      ['text', 'Xin chào! Nhân viên TechStore sẵn sàng hỗ trợ bạn. Bạn cần tư vấn sản phẩm hay đơn hàng nào ạ?']
    ])
  }
}

const menuOpen = ref(false)
const widget = ref<HTMLElement>()
const supportButton = ref<HTMLButtonElement>()

function dismissOutside(event: PointerEvent) {
  if (menuOpen.value && !widget.value?.contains(event.target as Node)) menuOpen.value = false
}

function dismissMenu(event: KeyboardEvent) {
  if (menuOpen.value && event.key === 'Escape') {
    menuOpen.value = false
    supportButton.value?.focus()
  }
}

onMounted(() => {
  initCrisp()
  document.addEventListener('pointerdown', dismissOutside)
  document.addEventListener('keydown', dismissMenu)
})
onUnmounted(() => {
  document.removeEventListener('pointerdown', dismissOutside)
  document.removeEventListener('keydown', dismissMenu)
})

interface UiMessage {
  role: 'user' | 'assistant'
  content: string
  products?: ChatProductCard[]
}

const isOpen = ref(false)
const inputText = ref('')
const loading = ref(false)
const messages = ref<UiMessage[]>([])
const messagesContainer = ref<HTMLElement | null>(null)

const quickPrompts = [
  'Tư vấn laptop gaming còn hàng',
  'Điện thoại tầm 8 triệu chụp ảnh đẹp',
  'Laptop phù hợp cho việc lập trình'
]

function resetChat() {
  messages.value = []
}

function formatVnd(value?: number): string {
  if (value === undefined || value === null) return 'Liên hệ'
  return new Intl.NumberFormat('vi-VN').format(value) + 'đ'
}

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function formatInlineMarkdown(escapedLine: string): string {
  return escapedLine
    .replace(/\*\*(.+?)\*\*/g, '<strong class="font-semibold text-zinc-950">$1</strong>')
    .replace(/\*([^*]+?)\*/g, '<em class="italic text-zinc-700">$1</em>')
    .replace(/`([^`]+)`/g, '<code class="px-1 py-0.5 rounded bg-zinc-100 text-zinc-900 text-xs">$1</code>')
}

function formatAssistantMessage(raw: string): string {
  const lines = escapeHtml(raw).split(/\r?\n/)
  const htmlParts: string[] = []
  let inList = false

  for (const line of lines) {
    const trimmed = line.trim()
    const bulletMatch = trimmed.match(/^(?:[-*•]|\d+\.)\s+(.+)$/)

    if (bulletMatch) {
      if (!inList) {
        htmlParts.push('<ul class="my-1.5 space-y-1 pl-4 list-disc marker:text-zinc-400">')
        inList = true
      }
      htmlParts.push(`<li>${formatInlineMarkdown(bulletMatch[1])}</li>`)
      continue
    }

    if (inList) {
      htmlParts.push('</ul>')
      inList = false
    }

    if (!trimmed) {
      htmlParts.push('<div class="h-1.5"></div>')
    } else {
      htmlParts.push(`<p class="my-0.5">${formatInlineMarkdown(trimmed)}</p>`)
    }
  }

  if (inList) {
    htmlParts.push('</ul>')
  }

  return htmlParts.join('')
}

async function scrollToBottom() {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

async function handleSubmit() {
  const text = inputText.value.trim()
  if (!text || loading.value) return
  inputText.value = ''
  await sendMessage(text)
}

async function sendMessage(text: string) {
  const historyPayload: ChatMessage[] = messages.value.slice(-8).map((m) => ({
    role: m.role,
    content: m.content
  }))

  messages.value.push({ role: 'user', content: text })
  loading.value = true
  await scrollToBottom()

  try {
    const res = await chatApi.sendMessage(text, historyPayload)
    messages.value.push({
      role: 'assistant',
      content: res.data.reply,
      products: res.data.products || []
    })
  } catch (err: any) {
    messages.value.push({
      role: 'assistant',
      content: err?.message || 'Xin lỗi, hiện không thể kết nối trợ lý tư vấn. Bạn thử lại sau nhé.'
    })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}
</script>

<style scoped>
.support-icon {
  grid-area: 1 / 1;
}
.icon-hidden {
  opacity: 0;
  transform: rotate(-60deg) scale(.65);
}
@media (width < 640px) {
  #support-actions.menu-collapsed {
    pointer-events: none;
  }
  #support-actions.menu-collapsed > * {
    opacity: 0;
    visibility: hidden;
    transform: translateY(14px) scale(.94);
  }
}
@media (width < 640px) and (prefers-reduced-motion: no-preference) {
  .support-icon {
    transition: transform 180ms ease-out, opacity 140ms ease-out;
  }
  #support-actions > * {
    transform-origin: right bottom;
    transition: transform 200ms cubic-bezier(.2,.8,.3,1), opacity 200ms, visibility 200ms;
  }
  #support-actions:not(.menu-collapsed) > :nth-last-child(2),
  #support-actions.menu-collapsed > :nth-child(2) { transition-delay: 40ms; }
  #support-actions:not(.menu-collapsed) > :nth-last-child(3),
  #support-actions.menu-collapsed > :nth-child(3) { transition-delay: 80ms; }
}

.chat-markdown :deep(p:first-child) {
  margin-top: 0;
}
.chat-markdown :deep(p:last-child),
.chat-markdown :deep(ul:last-child) {
  margin-bottom: 0;
}
.chat-scroll::-webkit-scrollbar {
  height: 5px;
}
.chat-scroll::-webkit-scrollbar-thumb {
  background: #d4d4d8;
  border-radius: 9999px;
}
@keyframes soft-pulse {
  0% {
    transform: scale(1);
    opacity: 0.65;
  }
  100% {
    transform: scale(1.48);
    opacity: 0;
  }
}
.soft-pulse {
  animation: soft-pulse 1.8s cubic-bezier(0.22, 1, 0.36, 1) infinite;
}
</style>
