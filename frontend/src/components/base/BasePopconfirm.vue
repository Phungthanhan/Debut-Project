<script setup lang="ts">
interface PopconfirmProps {
  title?: string;
  description?: string;
}

withDefaults(defineProps<PopconfirmProps>(), {
  title: 'Pop confirm',
  description: 'Bạn có chắc muốn xoá?'
});

const emit = defineEmits<{
  (e: 'confirm'): void;
  (e: 'cancel'): void;
}>();
</script>

<template>
  <div class="flex flex-col items-end w-full max-w-[300px] bg-[#F4F7FE] rounded-[28px] border border-[#7EA8E6] shadow-md overflow-hidden">
    <div class="flex flex-col items-start gap-4 p-6 w-full">
      <span class="text-2xl text-[#0060B5] leading-8">{{ title }}</span>
      <span class="text-sm text-[#3090EF] leading-5">{{ description }}</span>
    </div>

    <div class="flex items-center gap-2 p-2 pr-6 w-full justify-end">
      <button @click="emit('cancel')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#0088FF] hover:bg-blue-50 font-medium text-sm">
        Action 2
      </button>
      <button @click="emit('confirm')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#0088FF] hover:bg-blue-50 font-medium text-sm">
        Action 1
      </button>
    </div>
  </div>
</template>