<script setup lang="ts">
import { computed } from 'vue';
import type { DiscQuestion, DiscAnswerItem } from '../../services/disc.service';
import { Check, Close } from '@element-plus/icons-vue';

const props = defineProps<{
  question: DiscQuestion;
  index: number;
  modelValue?: DiscAnswerItem; // Giá trị câu trả lời hiện tại
}>();

const emit = defineEmits(['update:most', 'update:least']);

// Helper check active
const isMost = (optId: number) => props.modelValue?.most_option_id === optId;
const isLeast = (optId: number) => props.modelValue?.least_option_id === optId;

// Xử lý click
const handleSelect = (type: 'most' | 'least', optId: number) => {
  if (type === 'most') emit('update:most', optId);
  else emit('update:least', optId);
};
</script>

<template>
  <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-4 md:p-6 mb-6 transition-all hover:shadow-md">
    
    <div class="mb-4 flex items-start gap-3">
      <span class="bg-blue-100 text-blue-700 font-bold px-2 py-1 rounded text-sm whitespace-nowrap">
        Câu {{ index + 1 }}
      </span>
      <h3 class="text-gray-800 font-medium leading-relaxed">
        {{ question.content || 'Hãy chọn mô tả giống bạn nhất và khác bạn nhất trong các phương án dưới đây:' }}
      </h3>
    </div>

    <div class="grid grid-cols-12 gap-y-2 text-sm">
      
      <div class="col-span-8 md:col-span-8 text-gray-400 font-semibold px-2 hidden md:block">Nội dung</div>
      <div class="col-span-2 md:col-span-2 text-center text-green-600 font-bold bg-green-50 rounded-t py-1">Giống nhất</div>
      <div class="col-span-2 md:col-span-2 text-center text-red-500 font-bold bg-red-50 rounded-t py-1">Khác nhất</div>

      <div 
        v-for="opt in question.options" 
        :key="opt.id"
        class="col-span-12 grid grid-cols-12 items-center py-3 border-b border-gray-50 last:border-0 hover:bg-gray-50 rounded px-2 transition-colors"
        :class="{'bg-blue-50/50': isMost(opt.id) || isLeast(opt.id)}"
      >
        <div class="col-span-8 md:col-span-8 font-medium text-gray-700 pr-2">
          {{ opt.content }}
        </div>

        <div class="col-span-2 md:col-span-2 flex justify-center">
          <button 
            class="w-8 h-8 rounded-full border-2 flex items-center justify-center transition-all"
            :class="isMost(opt.id) ? 'border-green-500 bg-green-500 text-white' : 'border-gray-200 hover:border-green-300 text-transparent'"
            @click="handleSelect('most', opt.id)"
          >
            <el-icon v-if="isMost(opt.id)"><Check /></el-icon>
            <span v-else class="text-xs text-gray-300 font-bold">+</span>
          </button>
        </div>

        <div class="col-span-2 md:col-span-2 flex justify-center">
          <button 
            class="w-8 h-8 rounded-full border-2 flex items-center justify-center transition-all"
            :class="isLeast(opt.id) ? 'border-red-500 bg-red-500 text-white' : 'border-gray-200 hover:border-red-300 text-transparent'"
            @click="handleSelect('least', opt.id)"
          >
             <el-icon v-if="isLeast(opt.id)"><Close /></el-icon>
             <span v-else class="text-xs text-gray-300 font-bold">-</span>
          </button>
        </div>
      </div>

    </div>

    <div class="flex justify-between mt-2 md:hidden text-xs text-gray-400 px-2">
      <span><span class="text-green-600 font-bold">+</span> : Giống nhất</span>
      <span><span class="text-red-500 font-bold">-</span> : Khác nhất</span>
    </div>

  </div>
</template>