<script setup lang="ts">
interface DialogProps {
  isOpen: boolean;
  title?: string;
  description?: string;
  confirmText?: string;
  cancelText?: string;
}

withDefaults(defineProps<DialogProps>(), {
  title: 'Alert Dialog',
  description: 'A dialog is a type of modal window that appears in front of app content.',
  confirmText: 'Đồng ý',
  cancelText: 'Hủy',
});

const emit = defineEmits<{
  (e: 'confirm'): void;
  (e: 'cancel'): void;
}>();
</script>

<template>
  <Teleport to="body">
    <div v-if="isOpen" class="fixed inset-0 z-[3000] flex items-center justify-center bg-black/50 backdrop-blur-sm">
      <div class="flex flex-col items-end w-full max-w-[400px] bg-white rounded-[28px] border border-[#FF9B9D] shadow-md overflow-hidden animate-fade-in">
        
        <div class="flex flex-col items-start gap-4 p-6 w-full">
          <span class="text-2xl text-[#ED302D] leading-8">{{ title }}</span>
          <span class="text-sm text-[#EC221F] leading-5">{{ description }}</span>
        </div>

        <div class="flex items-center gap-2 px-6 py-5 w-full justify-end">
          <button @click="emit('cancel')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#FF5F57] hover:bg-red-50 font-medium text-sm">
            {{ cancelText }}
          </button>
          <button @click="emit('confirm')" class="h-12 px-4 flex items-center justify-center rounded-full text-[#FF5F57] hover:bg-red-50 font-medium text-sm">
            {{ confirmText }}
          </button>
        </div>
        
      </div>
    </div>
  </Teleport>
</template>