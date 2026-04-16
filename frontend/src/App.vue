<script setup lang="ts">
import { RouterView } from 'vue-router'
import { useAppStore } from '@/stores/app.store';
import { onMounted } from 'vue';

const appStore = useAppStore();

onMounted(() => {
  appStore.applyTheme(); // Gọi hàm này để add class 'dark' vào html ngay lập tức
});
</script>

<template>
  <RouterView />
</template>

<style>
/* CSS Reset cơ bản để đảm bảo App full màn hình */
html,
body,
#app {
  height: 100%;
  width: 100%;
  margin: 0;
  padding: 0;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}
</style>