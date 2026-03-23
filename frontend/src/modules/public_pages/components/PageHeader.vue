<script setup lang="ts">
defineProps<{
  title: string;
  description?: string;
}>();
</script>

<template>
  <div class="w-full bg-gradient-to-r from-[var(--color-primary-bg)] to-white py-8 md:py-12 mb-6 md:mb-8 text-center border-b border-[var(--border-color)] px-4">
    <div class="container mx-auto">
      <h1 class="text-2xl md:text-4xl font-bold text-[var(--color-primary)] mb-2 md:mb-3">
        {{ title }}
      </h1>
      <p v-if="description" class="text-[var(--text-secondary)] text-sm md:text-lg max-w-2xl mx-auto">
        {{ description }}
      </p>
    </div>
  </div>
</template>