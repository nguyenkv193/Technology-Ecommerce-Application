<template>
  <div class="fixed bottom-5 right-5 z-50 flex flex-col items-end">
    <!-- Chat Panel -->
    <transition
      enter-active-class="transition duration-200 ease-out"
      enter-from-class="opacity-0 translate-y-3 scale-95"
      enter-to-class="opacity-100 translate-y-0 scale-100"
      leave-active-class="transition duration-150 ease-in"
      leave-from-class="opacity-100 translate-y-0 scale-100"
      leave-to-class="opacity-0 translate-y-3 scale-95"
    >
      <div
        v-if="isOpen"
        class="mb-3 w-[360px] sm:w-[400px] h-[540px] max-h-[80vh] bg-white border border-zinc-200 rounded-2xl shadow-2xl flex flex-col overflow-hidden"
      >
        <!-- Header -->
        <div class="px-4 py-3.5 bg-zinc-900 text-white flex items-center justify-between">
          <div class="flex items-center gap-2.5">
            <div class="w-8 h-8 rounded-full bg-white/15 flex items-center justify-center">
              <Bot class="w-4 h-4 text-white" />
            </div>
            <div>
              <h3 class="text-sm font-semibold leading-tight">Trợ lý tư vấn TechStore</h3>
              <p class="text-[11px] text-zinc-300">Hỏi sản phẩm, giá &amp; tồn kho</p>
            </div>
          </div>
          <button
            type="button"
            class="p-1.5 rounded-lg text-zinc-300 hover:text-white hover:bg-white/10 transition"
            aria-label="Đóng chat"
            @click="isOpen = false"
          >
            <X class="w-4 h-4" />
          </button>
        </div>

        <!-- Messages -->
        <div ref="messagesContainer" class="flex-1 overflow-y-auto p-4 space-y-4 bg-zinc-50/70">
          <!-- Welcome / Quick Prompts -->
          <div v-if="messages.length === 0" class="space-y-3">
            <div class="bg-white border border-zinc-200 rounded-2xl rounded-tl-sm p-3.5 text-sm text-zinc-700 shadow-sm">
              Xin chào! Mình có thể giúp bạn tìm sản phẩm, báo giá mới nhất và kiểm tra số lượng tồn kho tại TechStore.
            </div>
            <div class="flex flex-wrap gap-2">
              <button
                v-for="preset in quickPrompts"
                :key="preset"
                type="button"
                class="text-xs px-3 py-1.5 rounded-full bg-white border border-zinc-200 text-zinc-700 hover:border-zinc-900 hover:text-zinc-900 transition text-left"
                @click="sendMessage(preset)"
              >
                {{ preset }}
              </button>
            </div>
          </div>

          <div
            v-for="(item, idx) in messages"
            :key="idx"
            class="flex flex-col gap-2"
            :class="item.role === 'user' ? 'items-end' : 'items-start'"
          >
            <div
              v-if="item.role === 'user'"
              class="max-w-[85%] rounded-2xl px-3.5 py-2.5 text-sm whitespace-pre-line leading-relaxed bg-zinc-900 text-white rounded-tr-sm"
            >
              {{ item.content }}
            </div>
            <div
              v-else
              class="max-w-[88%] rounded-2xl px-3.5 py-2.5 text-sm leading-relaxed bg-white border border-zinc-200 text-zinc-800 rounded-tl-sm shadow-sm chat-markdown"
              v-html="formatAssistantMessage(item.content)"
            />

            <!-- Suggested Product Cards -->
            <div v-if="item.products && item.products.length > 0" class="w-full space-y-2 mt-1">
              <router-link
                v-for="product in item.products"
                :key="product.id"
                :to="`/products/${product.id}`"
                class="flex items-center gap-3 p-2.5 bg-white border border-zinc-200 rounded-xl hover:border-zinc-900 transition group"
                @click="isOpen = false"
              >
                <img
                  v-if="product.thumbnailUrl"
                  :src="product.thumbnailUrl"
                  :alt="product.name"
                  class="w-12 h-12 rounded-lg object-cover bg-zinc-100 shrink-0"
                />
                <div
                  v-else
                  class="w-12 h-12 rounded-lg bg-zinc-100 flex items-center justify-center text-zinc-400 shrink-0"
                >
                  <Package class="w-5 h-5" />
                </div>
                <div class="min-w-0 flex-1">
                  <p class="text-xs font-semibold text-zinc-900 truncate group-hover:underline">
                    {{ product.name }}
                  </p>
                  <div class="flex items-center justify-between gap-2 mt-1">
                    <span class="text-xs font-bold text-zinc-900">
                      {{ formatVnd(product.minPrice) }}
                    </span>
                    <span
                      class="text-[10px] font-medium px-2 py-0.5 rounded-full"
                      :class="product.inStock ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'"
                    >
                      {{ product.inStock ? `Còn ${product.totalStock}` : 'Hết hàng' }}
                    </span>
                  </div>
                </div>
              </router-link>
            </div>
          </div>

          <!-- Typing Indicator -->
          <div v-if="loading" class="flex items-start">
            <div class="bg-white border border-zinc-200 rounded-2xl rounded-tl-sm px-3.5 py-2.5 text-xs text-zinc-500 shadow-sm flex items-center gap-2">
              <Loader2 class="w-3.5 h-3.5 animate-spin" />
              Đang tìm sản phẩm &amp; kiểm tra kho...
            </div>
          </div>
        </div>

        <!-- Input -->
        <form class="p-3 bg-white border-t border-zinc-200 flex items-center gap-2" @submit.prevent="handleSubmit">
          <input
            v-model="inputText"
            type="text"
            maxlength="1000"
            placeholder="Hỏi sản phẩm, giá, tồn kho..."
            class="flex-1 text-sm px-3.5 py-2 rounded-xl border border-zinc-200 focus:outline-none focus:border-zinc-900 bg-zinc-50 focus:bg-white transition"
            :disabled="loading"
          />
          <button
            type="submit"
            :disabled="loading || !inputText.trim()"
            class="p-2.5 rounded-xl bg-zinc-900 text-white hover:bg-zinc-800 disabled:opacity-40 disabled:cursor-not-allowed transition"
            aria-label="Gửi tin nhắn"
          >
            <Send class="w-4 h-4" />
          </button>
        </form>
      </div>
    </transition>

    <!-- Floating Toggle Button -->
    <button
      type="button"
      class="w-13 h-13 px-4 py-3.5 rounded-full bg-zinc-900 text-white shadow-lg hover:bg-zinc-800 active:scale-95 transition flex items-center gap-2"
      aria-label="Mở trợ lý tư vấn"
      @click="isOpen = !isOpen"
    >
      <MessageSquare class="w-5 h-5" />
      <span class="text-sm font-medium hidden sm:inline">Tư vấn AI</span>
    </button>
  </div>
</template>

<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { Bot, Loader2, MessageSquare, Package, Send, X } from 'lucide-vue-next'
import { chatApi, type ChatMessage, type ChatProductCard } from '@/api/chatApi'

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
  'Laptop gaming dưới 25 triệu còn hàng',
  'Điện thoại chụp ảnh đẹp tầm 20 triệu',
  'Tai nghe chống ồn giá tốt'
]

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
    .replace(/\*\*(.+?)\*\*/g, '<strong class="font-semibold text-zinc-900">$1</strong>')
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
.chat-markdown :deep(p:first-child) {
  margin-top: 0;
}
.chat-markdown :deep(p:last-child),
.chat-markdown :deep(ul:last-child) {
  margin-bottom: 0;
}
</style>
