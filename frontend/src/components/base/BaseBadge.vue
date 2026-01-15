<script setup lang="ts">
import { computed } from 'vue';
import { cva, type VariantProps } from 'class-variance-authority';

// --- PHẦN 1: ĐỊNH NGHĨA BADGE CORE ---
const badgeVariants = cva(
  "inline-flex items-center justify-center rounded-md border px-2 py-0.5 text-xs font-medium w-fit whitespace-nowrap shrink-0 transition-colors overflow-hidden",
  {
    variants: {
      variant: {
        default: "border-transparent bg-[#A435F0] text-white hover:bg-[#A435F0]/90",
        secondary: "border-transparent bg-gray-100 text-gray-800 hover:bg-gray-200",
        destructive: "border-transparent bg-red-600 text-white hover:bg-red-700",
        outline: "text-gray-900 border-gray-300 hover:bg-gray-50",
        // Các variant custom của bạn
        blue: 'bg-blue-600 text-white hover:bg-blue-700 border-transparent',
        purple: 'bg-purple-600 text-white hover:bg-purple-700 border-transparent',
        dark: 'bg-slate-900 text-white hover:bg-slate-800 border-transparent',
      },
      size: {
        sm: 'text-xs px-1.5 py-0.5',
        md: 'text-sm px-2 py-1',
        lg: 'text-base px-3 py-1.5',
      }
    },
    defaultVariants: {
      variant: "default",
      size: "md"
    },
  }
);

// --- PHẦN 2: LOGIC CUSTOM BADGE ---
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

const computedClass = computed(() => badgeVariants({ variant: props.variant as any, size: props.size as any }) + ' ' + props.class);

const dotColorClass = computed(() => {
  switch (props.variant) {
    case 'blue': return 'bg-blue-600';
    case 'purple': return 'bg-purple-600';
    case 'dark': return 'bg-slate-900';
    default: return 'bg-red-600';
  }
});
</script>

<template>
  <div v-if="dot" class="relative inline-block">
    <slot />
    <span :class="['absolute top-0 right-0 block h-2.5 w-2.5 rounded-full ring-2 ring-white', dotColorClass]" />
  </div>

  <span v-else :class="computedClass" data-slot="badge">
    <template v-if="count !== undefined">{{ count }}</template>
    <slot v-else />
  </span>
</template>