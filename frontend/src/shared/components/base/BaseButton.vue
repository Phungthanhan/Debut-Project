<script lang="ts">
import { cva } from 'class-variance-authority';

export const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap rounded-[var(--radius-md)] text-[var(--text-sm)] font-[var(--fw-medium)] ring-offset-background transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--color-primary)] focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 active:scale-95 duration-100",
  {
    variants: {
      variant: {
        // Nút chính: Sử dụng màu Primary của hệ thống (thường là Xanh Indigo/Tím)
        default: "bg-[var(--color-primary)] text-white hover:bg-[var(--color-primary-hover)] shadow-md shadow-blue-500/20",
        
        // Nút Giáo dục: Màu xanh dương đậm tin cậy (từ file 1)
        primary: "bg-blue-600 text-white hover:bg-blue-700 shadow-md shadow-blue-500/20",
        
        // Nút Nguy hiểm: Màu đỏ (hợp nhất biến d)
        destructive: "bg-[var(--color-disc-d)] text-white hover:bg-[var(--color-disc-d)]/90 shadow-sm",
        
        // Nút Phụ: Màu xám chuyên nghiệp
        secondary: "bg-[var(--bg-hover)] text-[var(--text-primary)] hover:bg-[var(--border-color)] shadow-sm",
        
        // Nút Viền
        outline: "border-2 border-[var(--border-color)] bg-transparent text-[var(--text-primary)] hover:bg-[var(--bg-hover)]",
        
        // Nút Ghost (Menu/Icon)
        ghost: "hover:bg-[var(--bg-hover)] text-[var(--text-primary)]",
        
        // Nút Royal: Màu tím đậm sang trọng
        royal: "bg-[var(--color-royal)] text-white hover:bg-[var(--color-royal)]/90 shadow-md",
        
        // Nút Trắng
        white: "bg-white text-slate-900 border border-slate-200 hover:bg-slate-50 shadow-sm",

        link: "text-[var(--color-primary)] underline-offset-4 hover:underline",
      },
      size: {
        default: "h-10 px-4 py-2",
        sm: "h-9 rounded-[var(--radius-md)] px-3 text-xs",
        lg: "h-11 rounded-[var(--radius-md)] px-8 text-base",
        icon: "h-10 w-10",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
);
</script>

<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '@/shared/utils/cn';

const props = defineProps({
  variant: {
    type: String as () => "default" | "primary" | "secondary" | "destructive" | "outline" | "ghost" | "link" | "white" | "royal",
    default: "default",
  },
  size: {
    type: String as () => "default" | "sm" | "lg" | "icon",
    default: "default",
  },
  class: {
    type: String,
    default: "",
  },
  loading: {
    type: Boolean,
    default: false
  }
});

const computedClass = computed(() => {
  return cn(
    buttonVariants({
      variant: props.variant as any,
      size: props.size as any
    }),
    props.class
  );
});
</script>

<template>
  <button :class="computedClass" :disabled="loading">
    <svg v-if="loading" class="animate-spin -ml-1 mr-2 h-4 w-4 text-current" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
      <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
      <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
    </svg>
    <slot />
  </button>
</template>