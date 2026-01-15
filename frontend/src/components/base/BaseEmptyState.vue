<template>
  <div :class="['flex flex-col items-center justify-center py-12 px-4 text-center', props.class]">
    <div :class="['w-20 h-20 rounded-full flex items-center justify-center mb-4', config.bgColor]">

      <div v-if="$slots.icon" :class="config.iconColor">
        <slot name="icon" />
      </div>

      <component v-else :is="config.icon" :class="['w-10 h-10', config.iconColor]" />
    </div>

    <h3 class="text-[var(--text-lg)] font-[var(--fw-medium)] text-[var(--text-primary)] mb-2">{{ title }}</h3>

    <p v-if="description" class="text-[var(--text-sm)] text-[var(--text-secondary)] max-w-md mb-6">
      {{ description }}
    </p>

    <Button v-if="action" @click="action.onClick"
      class="bg-[var(--color-primary)] hover:bg-[var(--color-primary-hover)] text-[var(--text-white)]">
      {{ action.label }}
    </Button>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { Inbox, SearchX, FileX, AlertCircle } from 'lucide-vue-next';
import Button from '@/components/base/BaseButton.vue';

const props = defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
  action: {
    type: Object,
    default: null
  },
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'search', 'error', 'file'].includes(v)
  },
  class: { type: String, default: '' }
});

// CẬP NHẬT: Mapping màu variants
const variantConfig = {
  default: {
    icon: Inbox,
    iconColor: 'text-[var(--text-disabled)]',
    bgColor: 'bg-[var(--bg-hover)]',
  },
  search: {
    icon: SearchX,
    iconColor: 'text-[var(--color-disc-c)]', // Màu xanh DISC-C
    bgColor: 'bg-[var(--color-disc-c-bg)]',
  },
  error: {
    icon: AlertCircle,
    iconColor: 'text-[var(--color-disc-d)]', // Màu đỏ DISC-D
    bgColor: 'bg-[var(--color-disc-d-bg)]',
  },
  file: {
    icon: FileX,
    iconColor: 'text-[var(--color-royal)]', // Màu tím Royal
    bgColor: 'bg-[var(--color-royal-bg)]',
  },
};

const config = computed(() => variantConfig[props.variant]);
</script>