<script setup lang="ts">
import { computed } from 'vue';
import { cva, type VariantProps } from 'class-variance-authority';

// --- CẤU HÌNH STYLE SỬ DỤNG VARIABLES.CSS ---
const badgeVariants = cva(
  // Sử dụng var(--radius-md) cho rounded và var(--fw-medium) cho font weight
  "inline-flex items-center justify-center rounded-[var(--radius-md)] border px-2 py-0.5 text-xs font-[var(--fw-medium)] w-fit whitespace-nowrap shrink-0 transition-colors overflow-hidden",
  {
    variants: {
      variant: {
        // Default: Dùng màu Primary (Xanh dương đậm)
        default: "border-transparent bg-[var(--color-primary)] text-[var(--text-white)] hover:opacity-90",

        // Secondary: Dùng nền xám nhạt (bg-hover) và chữ chính
        secondary: "border-transparent bg-[var(--bg-hover)] text-[var(--text-primary)] hover:bg-[var(--border-color)]",

        // Destructive: Dùng màu DISC-D (Đỏ)
        destructive: "border-transparent bg-[var(--color-disc-d)] text-[var(--text-white)] hover:opacity-90",

        // Outline: Viền màu border và chữ chính
        outline: "text-[var(--text-primary)] border-[var(--border-color)] hover:bg-[var(--bg-hover)]",

        // --- Custom Variants theo bảng màu ---
        // Blue: Dùng màu DISC-C (Xanh dương Logic)
        blue: 'bg-[var(--color-disc-c)] text-[var(--text-white)] border-transparent hover:opacity-90',

        // Purple: Dùng màu Royal (Tím cao cấp)
        purple: 'bg-[var(--color-royal)] text-[var(--text-white)] border-transparent hover:opacity-90',

        // Dark: Dùng màu Text Primary làm nền
        dark: 'bg-[var(--text-primary)] text-[var(--text-white)] border-transparent hover:opacity-90',
      },
      size: {
        sm: 'text-[var(--text-xs)] px-1.5 py-0.5',
        md: 'text-[var(--text-sm)] px-2 py-1',
        lg: 'text-[var(--text-base)] px-3 py-1.5',
      }
    },
    defaultVariants: {
      variant: "default",
      size: "md"
    },
  }
);

// --- LOGIC COMPONENT ---
const props = defineProps({
  count: Number,
  dot: Boolean,
  variant: {
    type: String,
    default: 'default',
  },
  size: {
    type: String,
    default: 'md',
  },
  class: { type: String, default: '' }
});

const computedClass = computed(() => {
  return badgeVariants({ variant: props.variant as any, size: props.size as any }) + ' ' + props.class;
});

// Cập nhật màu cho chấm Dot sử dụng variables
const dotColorClass = computed(() => {
  switch (props.variant) {
    case 'blue': return 'bg-[var(--color-disc-c)]';
    case 'purple': return 'bg-[var(--color-royal)]';
    case 'dark': return 'bg-[var(--text-primary)]';
    // Default và Destructive dùng màu đỏ (DISC-D)
    default: return 'bg-[var(--color-disc-d)]';
  }
});
</script>

<template>
  <div v-if="dot" class="relative inline-block">
    <slot />
    <span
      :class="['absolute top-0 right-0 block h-2.5 w-2.5 rounded-full ring-2 ring-[var(--bg-surface)]', dotColorClass]" />
  </div>

  <span v-else :class="computedClass" data-slot="badge">
    <template v-if="count !== undefined">{{ count }}</template>
    <slot v-else />
  </span>
</template>