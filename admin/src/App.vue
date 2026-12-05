<template>
  <div class="min-h-screen bg-[#fafafc] text-zinc-900 flex flex-col font-sans antialiased">
    <router-view />
    <Toaster position="bottom-right" :duration="2500" :closeButton="false" :richColors="false" theme="light" />
  </div>
</template>

<script setup lang="ts">
import { Toaster } from 'vue-sonner'
</script>
