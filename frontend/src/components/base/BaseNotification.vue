<script setup lang="ts">
interface NotificationProps {
  title?: string;
  description?: string;
}

withDefaults(defineProps<NotificationProps>(), {
  title: 'Notification',
  description: 'Thông báo quan trọng cần chú ý.'
});

const emit = defineEmits<{
  (e: 'action1'): void;
  (e: 'action2'): void;
}>();
</script>

<template>
  <div class="flex flex-col items-end w-full max-w-sm bg-[#FEF7FF] rounded-[28px] border border-[#B590F4] shadow-md overflow-hidden">
    <div class="flex flex-col items-start gap-4 p-6 w-full">
      <span class="text-2xl text-[#4F378B] leading-8">{{ title }}</span>
      <span class="text-sm text-[#6750A4] leading-5">{{ description }}</span>
    </div>

    <div class="flex items-center gap-2 p-2 pr-6 w-full justify-end">
      <button @click="emit('action2')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#6750A4] hover:bg-purple-50 font-medium text-sm">
        Action 2
      </button>
      <button @click="emit('action1')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#6750A4] hover:bg-purple-50 font-medium text-sm">
        Action 1
      </button>
    </div>
  </div>
</template>