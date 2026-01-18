<script setup lang="ts">
interface ProgressProps {
  percent?: number;
}

withDefaults(defineProps<ProgressProps>(), {
  percent: 50
});
</script>

<template>
  <div class="w-full flex items-start gap-1.5 border border-black p-0.5">
    <div class="relative flex-grow h-3 bg-gray-100 rounded-sm overflow-hidden">
      <div 
        class="absolute top-0 left-0 h-full bg-primary transition-all duration-300 ease-out rounded-sm"
        :style="{ width: `${percent}%`, backgroundColor: '#4F378A' }"
      ></div>
    </div>
  </div>
</template>