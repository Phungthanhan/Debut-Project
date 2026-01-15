<template>
  <div :class="['flex flex-col items-center justify-center py-12 px-4 text-center', props.class]">
    <div :class="['w-20 h-20 rounded-full flex items-center justify-center mb-4', config.bgColor]">
      
      <div v-if="$slots.icon" :class="config.iconColor">
        <slot name="icon" />
      </div>

      <component 
        v-else
        :is="config.icon" 
        :class="['w-10 h-10', config.iconColor]" 
      />
    </div>
    
    <h3 class="text-lg font-medium text-slate-900 mb-2">{{ title }}</h3>
    
    <p v-if="description" class="text-sm text-slate-600 max-w-md mb-6">
      {{ description }}
    </p>
    
    <Button 
      v-if="action" 
      @click="action.onClick" 
      class="bg-blue-600 hover:bg-blue-700 text-white"
    >
      {{ action.label }}
    </Button>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { Inbox, SearchX, FileX, AlertCircle } from 'lucide-vue-next';
// QUAN TRỌNG: Import Button (Hãy kiểm tra đường dẫn thực tế trong project của bạn)
import { Button } from '@/components/ui/button'; 

const props = defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
  action: {
    type: Object,
    default: null // { label: string, onClick: () => void }
  },
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'search', 'error', 'file'].includes(v)
  },
  class: { type: String, default: '' }
});

const variantConfig = {
  default: {
    icon: Inbox,
    iconColor: 'text-slate-400',
    bgColor: 'bg-slate-100',
  },
  search: {
    icon: SearchX,
    iconColor: 'text-blue-400',
    bgColor: 'bg-blue-50',
  },
  error: {
    icon: AlertCircle,
    iconColor: 'text-red-400',
    bgColor: 'bg-red-50',
  },
  file: {
    icon: FileX,
    iconColor: 'text-purple-400',
    bgColor: 'bg-purple-50',
  },
};

const config = computed(() => variantConfig[props.variant]);
</script>