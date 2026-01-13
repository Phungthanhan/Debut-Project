<script setup lang="ts">
interface AvatarProps {
  class?: string;
}
defineProps<AvatarProps>();
</script>

<template>
  <div 
    :class="['relative flex h-10 w-10 shrink-0 overflow-hidden rounded-full bg-gray-200', $props.class]"
    data-slot="avatar"
  >
    <slot />
  </div>
</template>