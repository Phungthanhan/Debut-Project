<script setup lang="ts">
import { useEnrollmentStore } from '../store';
import { Sparkles, GraduationCap, Briefcase, LayoutGrid } from 'lucide-vue-next';

const store = useEnrollmentStore();

// Định nghĩa các bộ lọc dựa trên Insight người dùng
const filters = [
  { id: 'all', label: 'Tất cả dịch vụ', icon: LayoutGrid },
  { id: 'popular', label: 'Gói Top Xu Hướng', icon: Sparkles, color: 'text-yellow-500' },
  { id: 'student', label: 'Dành cho Học sinh/SV', icon: GraduationCap, color: 'text-primary' },
  { id: 'professional', label: 'Dành cho Người đi làm', icon: Briefcase, color: 'text-purple-500' },
];
</script>

<template>
  <div class="bg-card rounded-xl border border-border p-5 sticky top-24 shadow-sm">
    <h3 class="font-bold text-lg mb-4 text-foreground">Khám phá</h3>
    
    <div class="space-y-2">
      <button 
        v-for="item in filters" 
        :key="item.id"
        @click="store.setFilter(item.id as any)"
        class="w-full flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group"
        :class="store.activeFilter === item.id 
          ? 'bg-primary/10 text-primary border border-primary/20 shadow-sm' 
          : 'text-muted-foreground hover:bg-accent hover:text-foreground border border-transparent'"
      >
        <component 
          :is="item.icon" 
          class="w-4 h-4 transition-transform group-hover:scale-110" 
          :class="item.color || 'text-muted-foreground'"
        />
        {{ item.label }}
        
        <span v-if="item.id === 'all'" class="ml-auto text-xs opacity-60">{{ store.packages.length }}</span>
      </button>
    </div>

    <div class="mt-8 p-4 bg-gradient-to-br from-primary/80 to-primary rounded-lg text-primary-foreground text-center">
      <p class="text-xs font-medium opacity-90 mb-1">Bạn đang phân vân?</p>
      <h4 class="font-bold text-sm mb-3">Bài test tính cách miễn phí</h4>
      <button class="w-full bg-background text-primary text-xs font-bold py-2 rounded shadow-sm hover:bg-accent transition">
        Làm bài test ngay
      </button>
    </div>
  </div>
</template>