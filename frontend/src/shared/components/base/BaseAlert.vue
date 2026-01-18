<script setup lang="ts">
interface AlertProps {
  title?: string;
  description?: string;
  closable?: boolean;
}

withDefaults(defineProps<AlertProps>(), {
  title: 'Cảnh báo',
  description: 'Đây là thông tin cảnh báo!',
  closable: true,
});

const emit = defineEmits<{
  (e: 'exit'): void;
  (e: 'close'): void;
}>();

const closeIcon = "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0nMjAnIGhlaWdodD0nMjAnIHZpZXdCb3g9JzAgMCAyMCAyMCcgZmlsbD0nbm9uZScgeG1sbnM9J2h0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnJz4KPHBhdGggZD0nTTE1IDVMNSAxNU01IDVMMTUgMTUnIHN0cm9rZT0nIzFFMUUxRScgc3Ryb2tlLXdpZHRoPScxLjYnIHN0cm9rZS1saW5lY2FwPSdyb3VuZCcgc3Ryb2tlLWxpbmVqb2luPSdyb3VuZCcvPgo8L3N2Zz4K";
</script>

<template>
  <div class="flex flex-col items-start gap-6 p-8 rounded-lg border border-[rgba(255,56,60,0.5)] bg-white shadow-sm relative">
    <div class="flex flex-col gap-3 w-full">
      <span class="text-2xl font-bold text-[#EB221E] leading-[120%]">{{ title }}</span>
      <span class="text-base font-normal text-[#EB221E] leading-[140%]">{{ description }}</span>
    </div>

    <div class="flex justify-end items-center gap-4 w-full z-10">
      <button 
        @click="emit('exit')"
        class="flex justify-center items-center gap-2 px-3 py-3 rounded-lg border-2 border-[rgba(255,56,60,0.5)] bg-[rgba(202,196,208,0.08)] text-[#FF5F57] hover:bg-red-50 transition-colors"
      >
        <span class="text-base font-medium leading-none">Exit</span>
      </button>
    </div>

    <button v-if="closable" @click="emit('close')" class="absolute top-4 right-4 p-2 rounded-full hover:bg-gray-100 z-20">
      <img :src="closeIcon" alt="Close" class="w-5 h-5" />
    </button>
  </div>
</template>