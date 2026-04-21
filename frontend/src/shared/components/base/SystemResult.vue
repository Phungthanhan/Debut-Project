<template>
  <div class="min-h-[80vh] flex flex-col items-center justify-center p-4 font-sans">
    <div class="bg-white max-w-md w-full rounded-3xl shadow-xl overflow-hidden transform transition-all border border-gray-100">
      
      <div 
        class="pt-10 pb-12 px-6 text-center relative"
        :class="themeClasses.bgGradient"
      >
        <div class="w-20 h-20 mx-auto bg-white rounded-full flex items-center justify-center shadow-lg mb-5 relative z-10">
          <component :is="themeClasses.icon" :class="themeClasses.iconColor" class="w-12 h-12" />
        </div>
        
        <h2 class="text-2xl font-extrabold text-white relative z-10 drop-shadow-sm">{{ title }}</h2>
        <p class="text-white/90 text-sm mt-2 relative z-10 px-2">{{ message }}</p>

        <svg class="absolute bottom-0 left-0 w-full" viewBox="0 0 1440 120" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M0 120L60 105C120 90 240 60 360 45C480 30 600 30 720 37.5C840 45 960 60 1080 67.5C1200 75 1320 75 1380 75L1440 75V120H1380C1320 120 1200 120 1080 120C960 120 840 120 720 120C600 120 480 120 360 120C240 120 120 120 60 120H0Z" fill="white"/>
        </svg>
      </div>

      <div class="p-6 md:p-8">
        
        <div v-if="details && details.length > 0" class="space-y-3 mb-8 bg-gray-50 p-5 rounded-2xl border border-gray-200/60">
          <div 
            v-for="(item, index) in details" 
            :key="index"
            class="flex justify-between items-center py-1.5 border-b border-gray-200/50 border-dashed last:border-0"
          >
            <span class="text-gray-500 font-medium text-sm">{{ item.label }}</span>
            <span 
              class="font-bold text-sm text-right max-w-[60%]"
              :class="item.highlight ? themeClasses.textColor : 'text-gray-800'"
            >
              {{ item.value }}
            </span>
          </div>
        </div>

        <slot name="extra"></slot>

        <div class="flex flex-col gap-3 mt-4">
          <button 
            v-if="primaryText"
            @click="$emit('primary')" 
            class="w-full text-white font-bold py-3.5 rounded-xl transition shadow-md flex items-center justify-center gap-2"
            :class="themeClasses.btnClass"
          >
            {{ primaryText }}
            <ArrowRight v-if="type === 'success'" class="w-5 h-5" />
            <RefreshCcw v-else-if="type === 'error'" class="w-5 h-5" />
          </button>
          
          <button 
            v-if="secondaryText"
            @click="$emit('secondary')" 
            class="w-full bg-white hover:bg-gray-50 text-gray-600 font-bold py-3.5 rounded-xl transition border border-gray-200"
          >
            {{ secondaryText }}
          </button>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { CheckCircle2, XCircle, AlertTriangle, Info, ArrowRight, RefreshCcw } from 'lucide-vue-next';

interface ResultDetail {
  label: string;
  value: string | number;
  highlight?: boolean; // Nếu true sẽ tô màu theo type
}

const props = defineProps<{
  type: 'success' | 'error' | 'warning' | 'info';
  title: string;
  message: string;
  details?: ResultDetail[];
  primaryText?: string;
  secondaryText?: string;
}>();

defineEmits(['primary', 'secondary']);

// Cấu hình màu sắc, icon tự động theo type
const themeClasses = computed(() => {
  const themes = {
    success: {
      bgGradient: 'bg-gradient-to-br from-emerald-400 to-green-600',
      icon: CheckCircle2,
      iconColor: 'text-emerald-500',
      textColor: 'text-emerald-600',
      btnClass: 'bg-emerald-500 hover:bg-emerald-600 shadow-emerald-200'
    },
    error: {
      bgGradient: 'bg-gradient-to-br from-red-400 to-rose-600',
      icon: XCircle,
      iconColor: 'text-rose-500',
      textColor: 'text-rose-600',
      btnClass: 'bg-rose-500 hover:bg-rose-600 shadow-rose-200'
    },
    warning: {
      bgGradient: 'bg-gradient-to-br from-amber-400 to-orange-500',
      icon: AlertTriangle,
      iconColor: 'text-orange-500',
      textColor: 'text-orange-600',
      btnClass: 'bg-orange-500 hover:bg-orange-600 shadow-orange-200'
    },
    info: {
      bgGradient: 'bg-gradient-to-br from-blue-400 to-indigo-600',
      icon: Info,
      iconColor: 'text-blue-500',
      textColor: 'text-blue-600',
      btnClass: 'bg-blue-600 hover:bg-blue-700 shadow-blue-200'
    }
  };
  return themes[props.type];
});
</script>