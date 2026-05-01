// frontend/src/layouts/UserLayout.vue
<script setup lang="ts">
import { RouterView } from 'vue-router';
import AppHeader from '@/shared/components/AppHeader.vue';
import AppFooter from "@/layouts/AppFooter.vue";
</script>

<template>
  <div class="min-h-screen bg-background flex flex-col font-sans text-foreground">
    
    <AppHeader />

    <main class="flex-1 bg-gray-50/50 pt-20">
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
.fade-enter-active, .fade-leave-active { transition: opacity 0.25s ease-in-out; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>