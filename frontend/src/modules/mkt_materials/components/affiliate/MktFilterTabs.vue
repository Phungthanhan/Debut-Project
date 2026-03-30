<template>
  <div class="flex items-center gap-2 overflow-x-auto pb-4 scrollbar-hide">
    <button
      v-for="tab in tabs"
      :key="tab.value"
      @click="$emit('update:modelValue', tab.value)"
      :class="[
        'whitespace-nowrap px-5 py-2 rounded-full text-sm font-semibold transition-all duration-300',
        modelValue === tab.value
          ? 'bg-gray-900 text-white shadow-md'
          : 'bg-white text-gray-500 hover:bg-gray-100 hover:text-gray-900 border border-gray-200'
      ]"
    >
      {{ tab.label }}
    </button>
  </div>
</template>

<script setup lang="ts">
import { MaterialType } from '../../types/mkt_material.type';

defineProps<{
  modelValue: string;
}>();

defineEmits(['update:modelValue']);

const tabs = [
  { label: 'Tất cả', value: 'ALL' },
  { label: 'Hình ảnh (Banner)', value: MaterialType.BANNER },
  { label: 'Video ngắn', value: MaterialType.VIDEO },
  { label: 'Bài viết mẫu', value: MaterialType.SAMPLE_POST },
  { label: 'Tài liệu PDF', value: MaterialType.DOCUMENT },
];
</script>

<style scoped>
/* m c thanh cun ngang n nhng vn cun c trên mobile */
.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
.scrollbar-hide {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>