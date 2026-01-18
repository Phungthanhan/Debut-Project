<script lang="ts">
import { cva } from 'class-variance-authority';

// 1. CHUYỂN LOGIC NÀY RA SCRIPT THƯỜNG ĐỂ EXPORT ĐƯỢC
export const buttonVariants = cva(
  "inline-flex items-center justify-center whitespace-nowrap rounded-[var(--radius-md)] text-[var(--text-sm)] font-[var(--fw-medium)] ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[var(--color-primary)] focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50",
  {
    variants: {
      variant: {
        default: "bg-[var(--color-primary)] text-white hover:bg-[var(--color-primary-hover)]",
        destructive: "bg-[var(--color-disc-d)] text-white hover:bg-[var(--color-disc-d)]/90",
        outline: "border border-[var(--border-color)] bg-[var(--bg-surface)] hover:bg-[var(--bg-hover)] text-[var(--text-primary)]",
        secondary: "bg-[var(--bg-hover)] text-[var(--text-primary)] hover:bg-[var(--border-color)]",
        ghost: "hover:bg-[var(--bg-hover)] text-[var(--text-primary)]",
        link: "text-[var(--color-primary)] underline-offset-4 hover:underline",
        accent: "bg-[var(--color-accent)] text-[var(--text-primary)] hover:bg-[var(--color-accent-hover)]",
        royal: "bg-[var(--color-royal)] text-white hover:bg-[var(--color-royal)]/90",
      },
      size: {
        default: "h-10 px-4 py-2",
        sm: "h-9 rounded-[var(--radius-md)] px-3",
        lg: "h-11 rounded-[var(--radius-md)] px-8",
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

// 2. Props và Logic component vẫn giữ trong script setup
const props = defineProps({
  variant: {
    type: String,
    default: "default",
  },
  size: {
    type: String,
    default: "default",
  },
  class: {
    type: String,
    default: "",
  },
});

// 3. Tính toán class
// buttonVariants vẫn dùng được ở đây vì script setup truy cập được scope của script thường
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
  <button :class="computedClass">
    <slot />
  </button>
</template>