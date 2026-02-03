<script setup lang="ts">
import { Clock, Users, ArrowRight, Zap } from 'lucide-vue-next';
import type { Package } from '../models';

const props = defineProps<{
  pkg: Package
}>();

const emit = defineEmits(['book']);

const formatPrice = (price: number) => 
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
</script>

<template>
  <div class="group relative bg-card rounded-xl border border-border shadow-sm hover:shadow-lg hover:-translate-y-1 transition-all duration-300 flex flex-col md:flex-row overflow-hidden">
    
    <div v-if="pkg.is_popular" class="absolute top-0 left-0 bg-yellow-400 text-yellow-900 text-[10px] font-bold px-3 py-1 rounded-br-lg z-10 flex items-center gap-1 shadow-sm">
      <Zap class="w-3 h-3 fill-current" /> TOP YÊU THÍCH
    </div>

    <div class="w-full md:w-56 h-48 md:h-auto bg-muted shrink-0 relative overflow-hidden">
      <img 
        v-if="pkg.image" 
        :src="pkg.image" 
        alt="Thumbnail" 
        class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
      />
      <div v-else class="w-full h-full flex items-center justify-center bg-accent text-muted-foreground">
        <span class="text-xs font-medium">No Image</span>
      </div>
      
      <div class="absolute bottom-2 left-2 bg-black/60 backdrop-blur-sm text-white text-xs px-2 py-1 rounded">
        {{ pkg.class_type_name }}
      </div>
    </div>

    <div class="flex-1 p-5 md:p-6 flex flex-col">
      <div class="flex-1">
        <h3 class="text-xl font-bold text-foreground mb-2 group-hover:text-primary transition-colors line-clamp-1">
          {{ pkg.name }}
        </h3>
        
        <div class="flex items-center gap-4 text-xs text-muted-foreground mb-4">
          <div class="flex items-center gap-1.5">
            <Clock class="w-3.5 h-3.5" /> <span>Lộ trình chuẩn</span>
          </div>
          <div class="flex items-center gap-1.5">
            <Users class="w-3.5 h-3.5" /> <span>{{ pkg.target_student_count }} học viên/lớp</span>
          </div>
        </div>

        <p class="text-sm text-muted-foreground line-clamp-2" v-html="pkg.description"></p>
      </div>

      <div class="mt-5 pt-4 border-t border-border flex items-end justify-between">
        <div>
          <p class="text-xs text-muted-foreground mb-0.5">Chi phí đầu tư</p>
          <p class="text-xl font-bold text-primary">{{ formatPrice(pkg.price) }}</p>
        </div>
        
        <button 
          @click="emit('book', pkg)"
          class="bg-secondary hover:bg-secondary/90 text-secondary-foreground font-semibold py-2 px-5 rounded-lg shadow-sm flex items-center gap-2 transition-all active:scale-95"
        >
          Đặt lịch <ArrowRight class="w-4 h-4" />
        </button>
      </div>
    </div>
  </div>
</template>