// frontend/src/modules/public_pages/components/PublicLayout.vue
<script setup lang="ts">
import { RouterView } from 'vue-router';
import AppHeader from '@/shared/components/AppHeader.vue';
// ĐÃ SỬA: Bỏ chữ "src/" thừa đi, chỉ cần bắt đầu từ @/layouts/...
import AppFooter from '@/layouts/AppFooter.vue';
</script>

<template>
  <div class="public-layout flex flex-col min-h-screen bg-white font-sans">
    
    <AppHeader />

    <main class="flex-1 pt-20"> 
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" :key="$route.fullPath"/>
        </transition>
      </router-view>
    </main>

    <AppFooter />

  </div>
</template>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>