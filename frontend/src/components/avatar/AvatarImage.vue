<script setup lang="ts">
interface ImageProps {
  src: string;
  alt?: string;
  class?: string;
}
defineProps<ImageProps>();

// Logic ẩn ảnh khi bị lỗi để hiện Fallback bên dưới
const handleError = (e: Event) => {
  (e.target as HTMLImageElement).style.display = 'none';
};
</script>

<template>
  <img 
    :src="src" 
    :alt="alt" 
    :class="['aspect-square h-full w-full object-cover', $props.class]"
    data-slot="avatar-image"
    @error="handleError"
  />
</template>