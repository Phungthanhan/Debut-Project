<template>
  <!-- <div class="icon-btn" @click="appStore.toggleTheme" :title="appStore.isDark ? 'Chế độ Sáng' : 'Chế độ Tối'">
    <el-icon :size="20">
      <component :is="appStore.isDark ? Sunny : Moon" />
    </el-icon>
  </div> -->
</template>

<script setup lang="ts">
import { useAppStore } from '@/stores/app.store';
import { Moon, Sunny } from "@element-plus/icons-vue";

const appStore = useAppStore();
</script>

<style scoped>
.icon-btn {
  padding: 8px;
  cursor: pointer;
  color: inherit;
  border-radius: 50%;
  display: flex;
  align-items: center;
  transition: all 0.3s;
}
.icon-btn:hover {
  background-color: rgba(0, 0, 0, 0.05);
}
:global(.dark) .icon-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
}
</style>