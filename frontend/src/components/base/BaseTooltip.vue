<script setup lang="ts">
interface TooltipProps {
  text?: string;
  subText?: string;
}

withDefaults(defineProps<TooltipProps>(), {
  text: 'Tooltip',
  subText: 'Body text'
});

// Assets mũi tên
const beak = "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0nMTInIGhlaWdodD0nMTInIHZpZXdCb3g9JzAgMCAxMiAxMicgZmlsbD0nbm9uZScgeG1sbnM9J2h0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnJz4KPHBhdGggZD0nTTUuNjU2NzQgMEwxMS4zMTM2IDUuNjU2ODVMNSAxMS4zMTM3TC0wLjAwMDExNTg3MSA1LjY1Njg1TDUuNjU2NzQgMFonIGZpbGw9J3doaXRlJy8+Cjwvc3ZnPgo=";
</script>

<template>
  <div class="relative inline-flex flex-col items-center px-3 py-2 bg-[rgba(208,188,255,0.16)] rounded-lg border border-[#D9D9D9] shadow-sm">
    <span class="text-base font-bold text-black z-10">{{ text }}</span>
    <span class="text-sm font-normal text-black z-10">{{ subText }}</span>
    
    <div class="absolute -bottom-2 left-1/2 transform -translate-x-1/2 w-3 h-2">
       <img :src="beak" class="w-full h-full object-cover" />
    </div>
  </div>
</template>