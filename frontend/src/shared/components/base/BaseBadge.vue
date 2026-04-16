<script setup lang="ts">
import { computed } from 'vue';
import { cva } from 'class-variance-authority';

const badgeVariants = cva(
  "inline-flex items-center justify-center rounded-[var(--radius-md)] px-2.5 py-0.5 text-xs font-semibold w-fit whitespace-nowrap shrink-0 transition-all",
  {
    variants: {
      variant: {
        default: "bg-indigo-50 text-indigo-700 ring-1 ring-inset ring-indigo-700/10",
        primary: "bg-blue-50 text-blue-700 ring-1 ring-inset ring-blue-700/10",
        success: "bg-emerald-50 text-emerald-700 ring-1 ring-inset ring-emerald-600/20",
        warning: "bg-amber-50 text-amber-800 ring-1 ring-inset ring-amber-600/20",
        destructive: "bg-rose-50 text-rose-700 ring-1 ring-inset ring-rose-600/10",
        secondary: "bg-gray-50 text-gray-600 ring-1 ring-inset ring-gray-500/10",
        
        // Phong cách cũ nếu bạn vẫn muốn dùng Solid
        solid: "bg-[var(--color-primary)] text-white border-transparent",
        outline: "text-gray-700 border border-gray-200 hover:bg-gray-50",
      },
      size: {
        sm: 'text-[11px] px-2 py-0.5',
        md: 'text-xs px-2.5 py-1',
        lg: 'text-sm px-3 py-1.5',
      }
    },
    defaultVariants: {
      variant: "default",
      size: "md"
    },
  }
);

const props = defineProps({
  count: Number,
  dot: Boolean,
  variant: {
    type: String as () => "default" | "primary" | "success" | "warning" | "destructive" | "secondary" | "solid" | "outline",
    default: 'default',
  },
  size: {
    type: String as () => "sm" | "md" | "lg",
    default: 'md',
  },
  class: { type: String, default: '' }
});

const computedClass = computed(() => {
  return badgeVariants({ variant: props.variant, size: props.size }) + ' ' + props.class;
});

const dotColorClass = computed(() => {
  switch (props.variant) {
    case 'primary': return 'bg-blue-500';
    case 'success': return 'bg-emerald-500';
    case 'warning': return 'bg-amber-500';
    case 'destructive': return 'bg-rose-500';
    default: return 'bg-indigo-500';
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