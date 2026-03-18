<template>
  <div class="mb-6 flex justify-between items-end shrink-0">
    <div>
      <h1 class="text-2xl font-bold text-gray-900 dark:text-white">{{ title }}</h1>
      <p class="text-sm text-gray-500 mt-1">{{ subtitle }}</p>
    </div>
    <div class="flex gap-3">
      <el-input placeholder="Tìm Tên, SĐT, hoặc Tag..." prefix-icon="Search" class="w-64 hidden sm:block" clearable />
      <el-button type="primary" icon="Plus" class="shadow-md shadow-primary/30">Tạo Lead Mới</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Search, Plus } from '@element-plus/icons-vue';
defineProps<{
  title: string;
  subtitle: string;
}>();
</script>