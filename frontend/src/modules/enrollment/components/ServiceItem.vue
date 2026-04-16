
<script setup lang="ts">
import { computed } from 'vue';
import { Clock, CheckCircle2 } from 'lucide-vue-next';
import type { Package } from '../models';

const props = defineProps<{
  pkg: Package
}>();

const emit = defineEmits(['book']);

const formatPrice = (price: number) => 
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);

// 🔥 BẮT CHUẨN MỌI ĐỊNH DẠNG ẢNH
const coverImage = computed(() => {
  const p = props.pkg as any;
  return p.thumbnailUrl || p.thumbnail || p.image || null;
});
</script>

<template>
  <div class="group bg-card rounded-xl border border-border shadow-sm hover:shadow-md transition-all duration-300 p-4 sm:p-6 flex flex-col sm:flex-row gap-6">
    <div class="w-full sm:w-48 h-32 rounded-lg bg-muted overflow-hidden shrink-0 relative">
      <img 
        v-if="coverImage" 
        :src="coverImage" 
        alt="Course Thumbnail" 
        class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
      />
      <div v-else class="w-full h-full flex items-center justify-center bg-primary/5 text-primary">
        <svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>
      </div>
    </div>

    <div class="flex-1 flex flex-col justify-between">
      <div>
        <div class="flex justify-between items-start mb-2">
          <h3 class="text-lg font-bold text-foreground group-hover:text-primary transition-colors cursor-pointer">
            {{ pkg.name || (pkg as any).title }}
          </h3>
          <span class="inline-flex items-center rounded-full border border-transparent bg-secondary px-2.5 py-0.5 text-xs font-semibold text-secondary-foreground shadow hover:bg-secondary/80">
            {{ pkg.class_type_name || (pkg as any).classTypeName || 'Khóa học' }}
          </span>
        </div>
        
        <div class="flex items-center gap-4 text-sm text-muted-foreground mb-3">
          <div class="flex items-center gap-1.5">
            <Clock class="w-4 h-4" />
            <span>Sắp khai giảng</span>
          </div>
          <div class="flex items-center gap-1.5">
            <CheckCircle2 class="w-4 h-4 text-green-500" />
            <span>Cam kết đầu ra</span>
          </div>
        </div>

        <p class="text-sm text-muted-foreground line-clamp-2" v-html="pkg.description || 'Nội dung đang được cập nhật.'"></p>
      </div>
    </div>

    <div class="flex sm:flex-col justify-between sm:justify-center items-end gap-2 border-t sm:border-t-0 sm:border-l border-border pt-4 sm:pt-0 sm:pl-6 sm:w-40 shrink-0">
      <div class="text-right">
        <span class="block text-xs text-muted-foreground">Học phí</span>
        <span class="block text-lg font-bold text-primary">{{ formatPrice(pkg.price) }}</span>
      </div>
      
      <button 
        @click="emit('book', pkg)"
        class="w-full rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground shadow hover:bg-primary/90 focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring disabled:pointer-events-none disabled:opacity-50 transition-colors"
      >
        Đặt lịch ngay
      </button>
    </div>
  </div>
</template>