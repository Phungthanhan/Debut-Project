<template>
  <div v-if="dot" class="relative inline-block">
    <slot />
    <span 
      :class="[
        'absolute top-0 right-0 block h-2.5 w-2.5 rounded-full ring-2 ring-white',
        dotColorClass
      ]"
    />
  </div>

  <Badge 
    v-else 
    :class="[
      variantClasses[variant], 
      sizeClasses[size], 
      props.class
    ]"
  >
    <template v-if="count !== undefined">{{ count }}</template>
    <slot v-else />
  </Badge>
</template>

<script setup>
import { computed } from 'vue';
import Badge from './Badge.vue'; // Đảm bảo đường dẫn này đúng với dự án của bạn

const props = defineProps({
  count: {
    type: Number,
    default: undefined
  },
  dot: {
    type: Boolean,
    default: false
  },
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'blue', 'purple', 'dark'].includes(v)
  },
  size: {
    type: String,
    default: 'md',
    validator: (v) => ['sm', 'md', 'lg'].includes(v)
  },
  class: {
    type: String,
    default: ''
  }
});

// Mapping class cho màu sắc Badge
const variantClasses = {
  default: 'bg-slate-100 text-slate-900 hover:bg-slate-200',
  blue: 'bg-blue-600 text-white hover:bg-blue-700',
  purple: 'bg-purple-600 text-white hover:bg-purple-700',
  dark: 'bg-slate-900 text-white hover:bg-slate-800',
};

// Mapping class cho kích thước
const sizeClasses = {
  sm: 'text-xs px-1.5 py-0.5',
  md: 'text-sm px-2 py-1',
  lg: 'text-base px-3 py-1.5',
};

// Tính toán màu cho chấm Dot dựa trên variant
const dotColorClass = computed(() => {
  switch (props.variant) {
    case 'blue': return 'bg-blue-600';
    case 'purple': return 'bg-purple-600';
    case 'dark': return 'bg-slate-900';
    default: return 'bg-red-600';
  }
});
</script>