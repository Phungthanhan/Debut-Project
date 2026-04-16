<script lang="ts">
import { cva } from 'class-variance-authority';

export const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap rounded-[var(--radius-md)] text-sm font-semibold ring-offset-background transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 active:scale-[0.98] disabled:pointer-events-none disabled:opacity-50",
  {
    variants: {
      variant: {
        default: "bg-[var(--color-primary)] text-white hover:bg-[var(--color-primary-hover)] shadow-sm",
        primary: "bg-blue-600 text-white hover:bg-blue-700 shadow-sm",
        success: "bg-emerald-500 text-white hover:bg-emerald-600 shadow-sm",
        warning: "bg-amber-500 text-white hover:bg-amber-600 shadow-sm",
        destructive: "bg-rose-500 text-white hover:bg-rose-600 shadow-sm",
        secondary: "bg-gray-100 text-gray-700 hover:bg-gray-200",
        outline: "border border-gray-200 bg-white text-gray-700 hover:bg-gray-50 shadow-sm",
        ghost: "hover:bg-gray-100 text-gray-700",
        link: "text-[var(--color-primary)] underline-offset-4 hover:underline",
      },
      size: {
        default: "h-10 px-4 py-2",
        sm: "h-8 rounded-md px-3 text-xs",
        lg: "h-11 rounded-md px-8 text-base",
        icon: "h-9 w-9",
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
    type: String as () => "default" | "primary" | "success" | "warning" | "destructive" | "secondary" | "outline" | "ghost" | "link",
    default: "default",
  },
  size: {
    type: String as () => "default" | "sm" | "lg" | "icon",
    default: "default",
  },
  class: { type: String, default: "" },
  loading: { type: Boolean, default: false }
});

const computedClass = computed(() => {
  return cn(buttonVariants({ variant: props.variant as any, size: props.size as any }), props.class);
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