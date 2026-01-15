<script setup lang="ts">
interface PopoverProps {
  content?: string;
}

withDefaults(defineProps<PopoverProps>(), {
  content: 'Popover Content'
});
</script>

<template>
  <div class="relative inline-block">
    <slot />

    <div class="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 w-[120px] h-[120px] bg-white/30 backdrop-blur-md rounded-[20px] shadow-xl border border-white flex items-center justify-center">
       <div class="text-sm font-medium text-black">{{ content }}</div>
       
       <div class="absolute bottom-[-5px] left-1/2 transform -translate-x-1/2 w-4 h-4 bg-white rotate-45 border-r border-b border-white"></div>
    </div>
  </div>
</template>