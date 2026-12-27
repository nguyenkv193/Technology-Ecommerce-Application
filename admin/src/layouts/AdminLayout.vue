<template>
  <div class="h-screen w-full flex bg-[#fafafc] overflow-hidden font-sans text-zinc-900 antialiased selection:bg-zinc-900 selection:text-white">
    <!-- Mobile Sidebar Backdrop -->
    <div
      v-if="isSidebarOpen"
      class="fixed inset-0 z-30 bg-zinc-900/40 backdrop-blur-[1px] lg:hidden"
      aria-hidden="true"
      @click="isSidebarOpen = false"
    />

    <!-- Sidebar -->
    <AdminSidebar :open="isSidebarOpen" @close="isSidebarOpen = false" />

    <!-- Main Container -->
    <div class="flex-1 flex flex-col min-w-0 overflow-hidden bg-[#fafafc] relative">
      <!-- Ambient light effect at top -->
      <div class="absolute inset-x-0 top-0 h-96 bg-[radial-gradient(ellipse_80%_50%_at_50%_-20%,rgba(59,130,246,0.04),transparent)] pointer-events-none"></div>

      <!-- Top Header -->
      <AdminHeader @toggle-sidebar="isSidebarOpen = !isSidebarOpen" />

      <!-- Scrollable Main View Area -->
      <main class="flex-1 overflow-y-auto px-4 py-5 sm:px-6 sm:py-6 lg:px-8 lg:py-8 bg-transparent relative">
        <div class="max-w-7xl mx-auto space-y-8 pb-12">
          <router-view />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import AdminSidebar from '@/components/layout/AdminSidebar.vue'
import AdminHeader from '@/components/layout/AdminHeader.vue'

const route = useRoute()
const isSidebarOpen = ref(false)

watch(
  () => route.fullPath,
  () => {
    isSidebarOpen.value = false
  }
)

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && isSidebarOpen.value) {
    isSidebarOpen.value = false
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>
