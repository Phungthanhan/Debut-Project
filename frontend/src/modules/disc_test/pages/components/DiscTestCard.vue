<script setup lang="ts">
import { computed } from 'vue';
import { VideoPlay, Right } from '@element-plus/icons-vue';
import type { DiscAvailableTemplate } from '../../services/disc.service';

const props = defineProps<{
  template: DiscAvailableTemplate;
  isInternal?: boolean; // [MỚI] Thêm prop này
}>();

// Sửa lại logic hiển thị giá
const formattedPrice = computed(() => {
  if (props.isInternal) return 'Miễn phí (Nội bộ)'; // Ưu tiên hiển thị này
  if (props.template.price === 0) return 'Miễn phí';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(props.template.price);
});

const emit = defineEmits(['click']);

// Random màu gradient cho đẹp (hoặc dùng ảnh thật nếu có)
const gradients = [
  'from-blue-500 to-cyan-400',
  'from-purple-500 to-pink-400',
  'from-orange-400 to-red-400',
  'from-emerald-400 to-teal-500'
];
const randomGradient = computed(() => {
  const index = props.template.id % gradients.length;
  return gradients[index];
});


</script>

<template>
  <div 
    class="disc-card group bg-white rounded-xl shadow-sm hover:shadow-lg transition-all duration-300 border border-gray-100 overflow-hidden cursor-pointer flex flex-col h-full"
    @click="emit('click', template.id)"
  >
    <div :class="`h-32 bg-gradient-to-r ${randomGradient} relative flex items-center justify-center`">
      <div class="bg-white/20 p-3 rounded-full backdrop-blur-sm group-hover:scale-110 transition-transform duration-300">
        <el-icon class="text-white text-3xl"><VideoPlay /></el-icon>
      </div>
      
      <div 
        class="absolute top-3 right-3 backdrop-blur text-xs font-bold px-2 py-1 rounded-md shadow-sm"
        :class="isInternal ? 'bg-orange-100 text-orange-800' : 'bg-white/90 text-gray-800'"
      >
        <span v-if="isInternal && template.price > 0" class="line-through text-gray-500 mr-1 opacity-70">
           {{ new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(template.price) }}
        </span>
        {{ formattedPrice }}
      </div>
    </div>

    <div class="p-5 flex flex-col flex-grow">
      <h3 class="text-lg font-bold text-gray-800 mb-2 group-hover:text-[var(--el-color-primary)] transition-colors line-clamp-2">
        {{ template.title }}
      </h3>
      
      <p class="text-sm text-gray-500 mb-4 line-clamp-3 flex-grow">
        {{ template.description || 'Chưa có mô tả cho bài trắc nghiệm này.' }}
      </p>

      <div class="pt-4 mt-auto border-t border-gray-50 flex items-center justify-between">
        <span class="text-xs text-gray-400 font-medium">DISC System</span>
        <button class="text-sm font-semibold text-[var(--el-color-primary)] flex items-center gap-1 group-hover:gap-2 transition-all">
          Xem chi tiết <el-icon><Right /></el-icon>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.disc-card:hover {
  transform: translateY(-4px);
}
</style>