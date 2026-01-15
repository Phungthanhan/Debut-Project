<script setup lang="ts">
interface ToastProps {
  title?: string;
  message?: string;
}

defineProps<ToastProps>();
</script>

<template>
  <div class="flex flex-col items-end w-full max-w-sm bg-[#FEF7FF] rounded-bl border border-[#B58FF4] shadow-md overflow-hidden">
    <div class="flex flex-col items-center gap-4 px-6 pt-6 pb-0 w-full">
      <span class="text-2xl text-[#4F378B] text-center leading-8">{{ title || 'Toaster' }}</span>
      <span class="text-sm text-[#6750A4] text-left leading-5">
        {{ message || 'Thông báo hệ thống' }}
      </span>
    </div>
    <div class="h-4 w-full"></div>
  </div>
</template>