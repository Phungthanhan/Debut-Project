<script setup lang="ts">
import { computed, type PropType } from 'vue';
import { cva, type VariantProps } from 'class-variance-authority';

// Định nghĩa các biến thể màu sắc (giống bản .ts cũ)
const badgeVariants = cva(
  "inline-flex items-center justify-center rounded-md border px-2 py-0.5 text-xs font-medium w-fit whitespace-nowrap shrink-0 transition-colors overflow-hidden",
  {
    variants: {
      variant: {
        default: "border-transparent bg-[#A435F0] text-white hover:bg-[#A435F0]/90",
        secondary: "border-transparent bg-gray-100 text-gray-800 hover:bg-gray-200",
        destructive: "border-transparent bg-red-600 text-white hover:bg-red-700",
        outline: "text-gray-900 border-gray-300 hover:bg-gray-50",
      },
    },
    defaultVariants: {
      variant: "default",
    },
  }
);

interface Props {
  variant?: VariantProps<typeof badgeVariants>['variant'];
  class?: string;
  tag?: string;
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'default',
  class: '',
  tag: 'span'
});

const classes = computed(() => badgeVariants({ variant: props.variant }) + ' ' + props.class);
</script>

<template>
  <component :is="tag" :class="classes" data-slot="badge">
    <slot />
  </component>
</template>