<script setup lang="ts">
import { computed } from 'vue';
import { cva } from 'class-variance-authority';
import { cn } from '@/shared/utils/cn'; // Hàm merge tailwind (giả định bạn đã có)

// 1. Định nghĩa Props
interface AlertProps {
  title?: string;
  description?: string;
  variant?: 'info' | 'success' | 'warning' | 'error';
  closable?: boolean;
}

const props = withDefaults(defineProps<AlertProps>(), {
  variant: 'info',
  closable: true,
});

const emit = defineEmits<{
  (e: 'close'): void;
}>();

// 2. Cấu hình màu sắc theo Theme Giáo Dục
const alertVariants = cva(
  "relative w-full rounded-lg border-l-4 p-4 shadow-sm transition-all duration-300 dark:bg-gray-900", // Base style
  {
    variants: {
      variant: {
        // Theme Giáo dục (Xanh dương chủ đạo)
        info: "bg-blue-50 border-blue-600 text-blue-900 dark:bg-blue-900/20 dark:text-blue-100 dark:border-blue-500",
        
        // Thành công (Xanh lá đậm)
        success: "bg-emerald-50 border-emerald-600 text-emerald-900 dark:bg-emerald-900/20 dark:text-emerald-100 dark:border-emerald-500",
        
        // Cảnh báo (Vàng cam)
        warning: "bg-amber-50 border-amber-500 text-amber-900 dark:bg-amber-900/20 dark:text-amber-100 dark:border-amber-500",
        
        // Lỗi (Đỏ đậm)
        error: "bg-red-50 border-red-600 text-red-900 dark:bg-red-900/20 dark:text-red-100 dark:border-red-500",
      },
    },
    defaultVariants: {
      variant: "info",
    },
  }
);

// Icon đóng (SVG inline cho gọn)
const closeIconClass = computed(() => {
  switch (props.variant) {
    case 'error': return 'text-red-500 hover:bg-red-200 dark:hover:bg-red-800';
    case 'success': return 'text-emerald-500 hover:bg-emerald-200 dark:hover:bg-emerald-800';
    case 'warning': return 'text-amber-500 hover:bg-amber-200 dark:hover:bg-amber-800';
    default: return 'text-blue-500 hover:bg-blue-200 dark:hover:bg-blue-800';
  }
});
</script>

<template>
  <div :class="cn(alertVariants({ variant }), 'mb-4')">
    <div class="flex items-start gap-4">
      <div class="flex-1">
        <h5 v-if="title" class="mb-1 font-bold leading-none tracking-tight">
          {{ title }}
        </h5>
        <div v-if="description" class="text-sm opacity-90 leading-relaxed">
          {{ description }}
        </div>
      </div>

      <button 
        v-if="closable" 
        @click="emit('close')"
        :class="cn('absolute top-3 right-3 p-1.5 rounded-full transition-colors', closeIconClass)"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>
      </button>
    </div>
  </div>
</template>