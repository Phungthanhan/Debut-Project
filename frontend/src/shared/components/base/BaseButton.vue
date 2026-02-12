<script lang="ts">
import { cva } from 'class-variance-authority';

// 1. ĐỊNH NGHĨA STYLE (Education Theme)
export const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap rounded-md text-sm font-medium ring-offset-white transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 active:scale-95 duration-100",
  {
    variants: {
      variant: {
        // Primary: Xanh dương đậm (Tin cậy)
        primary: "bg-blue-600 text-white hover:bg-blue-700 shadow-md shadow-blue-500/20 dark:bg-blue-600 dark:hover:bg-blue-500",
        
        // Secondary: Đen/Xám đậm (Chuyên nghiệp)
        secondary: "bg-slate-800 text-white hover:bg-slate-900 shadow-sm dark:bg-slate-700 dark:hover:bg-slate-600",
        
        // Destructive: Đỏ
        destructive: "bg-red-500 text-white hover:bg-red-600 shadow-sm",
        
        // Outline: Viền xanh
        outline: "border-2 border-blue-600 bg-transparent text-blue-600 hover:bg-blue-50 dark:border-blue-400 dark:text-blue-400 dark:hover:bg-blue-900/30",
        
        // Ghost: Chỉ hiện khi hover (dùng cho menu)
        ghost: "hover:bg-slate-100 text-slate-700 dark:text-slate-300 dark:hover:bg-slate-800",
        
        // Link: Dạng text
        link: "text-blue-600 underline-offset-4 hover:underline dark:text-blue-400",
        
        // White: Nền trắng chữ đen (Tương phản cao)
        white: "bg-white text-slate-900 border border-slate-200 hover:bg-slate-50 shadow-sm",
      },
      size: {
        default: "h-10 px-4 py-2",
        sm: "h-9 rounded-md px-3 text-xs",
        lg: "h-12 rounded-md px-8 text-base", // Nút to cho Call to Action
        icon: "h-10 w-10", // Nút chỉ có icon
      },
    },
    defaultVariants: {
      variant: "primary",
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
    type: String as () => "primary" | "secondary" | "destructive" | "outline" | "ghost" | "link" | "white",
    default: "primary",
  },
  size: {
    type: String as () => "default" | "sm" | "lg" | "icon",
    default: "default",
  },
  class: {
    type: String,
    default: "",
  },
  // Thêm prop loading để hiện spinner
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