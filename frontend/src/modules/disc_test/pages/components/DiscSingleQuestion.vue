<script setup lang="ts">
import { computed } from 'vue';
import { Check, Close, Right } from '@element-plus/icons-vue';
import type { DiscQuestion } from '../../services/disc.service';

// Trong file DiscSingleQuestion.vue

const props = defineProps<{
  question: DiscQuestion;
  index: number;
  total: number;
  // [SỬA DÒNG NÀY]: Thêm "| null" vào sau number
  modelValue?: { most_option_id?: number | null; least_option_id?: number | null };
}>();

const emit = defineEmits(['update:most', 'update:least', 'completed']);

// Helper check
const isMost = (optId: number) => props.modelValue?.most_option_id === optId;
const isLeast = (optId: number) => props.modelValue?.least_option_id === optId;

const handleSelect = (type: 'most' | 'least', optId: number) => {
  // Logic chặn: Không thể chọn Most và Least cùng 1 đáp án
  if (type === 'most' && isLeast(optId)) {
     emit('update:least', null); // Bỏ chọn Least cũ nếu trùng
  }
  if (type === 'least' && isMost(optId)) {
     emit('update:most', null); // Bỏ chọn Most cũ nếu trùng
  }

  // Emit update
  if (type === 'most') emit('update:most', optId);
  else emit('update:least', optId);

  // Kiểm tra xem đã chọn đủ chưa để Auto Next
  // Cần timeout nhỏ để UI kịp render state mới trước khi chuyển
  setTimeout(() => {
    const currentMost = type === 'most' ? optId : props.modelValue?.most_option_id;
    const currentLeast = type === 'least' ? optId : props.modelValue?.least_option_id;

    if (currentMost && currentLeast) {
      emit('completed');
    }
  }, 350); // Delay 350ms cho user thấy mình đã chọn
};
</script>

<template>
  <div class="max-w-3xl mx-auto">
    <div class="mb-8 text-center">
       <span class="inline-block bg-blue-50 text-blue-600 font-bold px-3 py-1 rounded-full text-xs mb-3 tracking-wide uppercase">
          Câu hỏi {{ index + 1 }} / {{ total }}
       </span>
       <h2 class="text-2xl font-bold text-gray-800 leading-snug">
         {{ question.content || 'Trong các dòng dưới đây, dòng nào mô tả GIỐNG BẠN NHẤT và dòng nào KHÁC BẠN NHẤT?' }}
       </h2>
    </div>

    <div class="space-y-3">
      <div 
        v-for="opt in question.options" 
        :key="opt.id"
        class="group relative bg-white border-2 rounded-xl p-4 transition-all duration-200 hover:shadow-md flex items-center gap-4"
        :class="[
          isMost(opt.id) ? 'border-green-500 bg-green-50/30' : 
          isLeast(opt.id) ? 'border-red-500 bg-red-50/30' : 'border-gray-100 hover:border-blue-200'
        ]"
      >
        
        <button 
          class="flex-shrink-0 w-10 h-10 rounded-full border-2 flex items-center justify-center transition-all focus:outline-none"
          :class="isMost(opt.id) 
            ? 'bg-green-500 border-green-500 text-white shadow-green-200 shadow-lg scale-110' 
            : 'border-gray-200 text-gray-300 hover:border-green-400 hover:text-green-400'"
          @click="handleSelect('most', opt.id)"
          title="Giống tôi nhất"
        >
          <el-icon class="font-bold"><Check /></el-icon>
        </button>

        <div class="flex-grow text-gray-700 font-medium text-lg leading-relaxed cursor-default select-none">
          {{ opt.content }}
        </div>

        <button 
          class="flex-shrink-0 w-10 h-10 rounded-full border-2 flex items-center justify-center transition-all focus:outline-none"
          :class="isLeast(opt.id) 
            ? 'bg-red-500 border-red-500 text-white shadow-red-200 shadow-lg scale-110' 
            : 'border-gray-200 text-gray-300 hover:border-red-400 hover:text-red-400'"
          @click="handleSelect('least', opt.id)"
          title="Khác tôi nhất"
        >
          <el-icon class="font-bold"><Close /></el-icon>
        </button>

        <div class="absolute -top-2 left-1/2 transform -translate-x-1/2 bg-gray-800 text-white text-[10px] px-2 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none md:hidden">
            Trái: Giống | Phải: Khác
        </div>
      </div>
    </div>
    
    <div class="mt-6 flex justify-center gap-8 text-sm text-gray-400">
        <div class="flex items-center gap-2">
            <div class="w-4 h-4 rounded-full bg-green-500 flex items-center justify-center text-white text-[10px]"><el-icon><Check /></el-icon></div>
            <span>Giống tôi nhất</span>
        </div>
        <div class="flex items-center gap-2">
            <div class="w-4 h-4 rounded-full bg-red-500 flex items-center justify-center text-white text-[10px]"><el-icon><Close /></el-icon></div>
            <span>Khác tôi nhất</span>
        </div>
    </div>

  </div>
</template>