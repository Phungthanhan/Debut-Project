<script setup lang="ts">
interface FallbackProps {
  class?: string;
}
defineProps<FallbackProps>();
</script>

<template>
  <div 
    :class="['flex h-full w-full items-center justify-center rounded-full bg-gray-100 text-sm font-medium text-gray-600', $props.class]"
    data-slot="avatar-fallback"
  >
    <slot />
  </div>
</template>