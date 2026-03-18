<template>
  <div 
    v-if="card"
    @click="$emit('click-card', card)"
    class="bg-white dark:bg-[#2a2a2a] p-3.5 rounded-xl border transition-all relative overflow-hidden group hover:shadow-lg cursor-pointer"
    :class="[
      borderClass,
      {'bg-red-50/40 dark:bg-red-900/10': isViolated && stageCode !== 'WON'}
    ]"
  >
    <div v-if="isViolated && stageCode !== 'WON'" class="absolute left-0 top-0 bottom-0 w-1 bg-red-500"></div>

    <div class="flex justify-between items-start pl-1">
      <div class="flex items-center gap-3">
        <el-avatar :size="36" class="bg-primary text-white text-sm font-bold shadow-sm shrink-0">
          {{ getInitials(card.studentName) }}
        </el-avatar>
        <div class="flex flex-col justify-center">
          <h4 class="font-bold text-[14px] text-gray-800 dark:text-gray-100 line-clamp-1 group-hover:text-primary transition-colors leading-tight">
            {{ card.studentName || 'Khách hàng ẩn' }}
          </h4>
          <p class="text-[11px] text-gray-400 font-mono mt-0.5">#{{ card.id }}</p>
        </div>
      </div>

      <div class="shrink-0">
        <span :class="scoreClass" class="px-2 py-1 rounded-md flex items-center gap-1 text-[12px] font-bold shadow-sm">
          {{ card.totalScore }}đ
        </span>
      </div>
    </div>

    <div class="flex flex-wrap items-center gap-1.5 mt-3 pl-1">
      <div v-if="isViolated && stageCode !== 'WON'" class="flex items-center gap-1 text-[10px] text-red-600 font-bold bg-red-100 dark:bg-red-900/50 border border-red-200 px-1.5 py-0.5 rounded-sm">
        <el-icon><Timer /></el-icon> Quá hạn
      </div>
      
      <span 
        v-for="tag in card.tags" 
        :key="tag.id"
        class="px-2 py-0.5 text-[10px] font-medium rounded-full bg-gray-50 dark:bg-[#1e1e1e] border border-gray-200 dark:border-gray-700"
        :style="{ color: tag.color }"
      >
        {{ tag.name }}
      </span>
    </div>

    <div class="absolute bottom-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity flex gap-2">
      <el-tooltip content="Gọi điện ngay" placement="top">
        <button @click.stop="$emit('call', card)" class="w-8 h-8 flex items-center justify-center rounded-full bg-green-100 text-green-600 hover:bg-green-500 hover:text-white transition-colors shadow-sm">
          <el-icon><Phone /></el-icon>
        </button>
      </el-tooltip>
      <el-tooltip content="Nhắn tin" placement="top">
        <button @click.stop="$emit('message', card)" class="w-8 h-8 flex items-center justify-center rounded-full bg-blue-100 text-blue-600 hover:bg-blue-500 hover:text-white transition-colors shadow-sm">
          <el-icon><ChatDotRound /></el-icon>
        </button>
      </el-tooltip>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { Timer, Phone, ChatDotRound } from '@element-plus/icons-vue';
import { LeadType, SlaStatus, type KanbanCard } from '../models/crm-kanban.model';

// 🔥 FIX TYPE ERROR: Khai báo rõ kiểu dữ liệu nhận vào
const props = defineProps<{
  card?: KanbanCard;
  stageCode?: string;
}>();

// 🔥 FIX TYPE ERROR: Khai báo rõ kiểu dữ liệu phát ra (Emit)
defineEmits<{
  (e: 'click-card', card: KanbanCard): void;
  (e: 'call', card: KanbanCard): void;
  (e: 'message', card: KanbanCard): void;
}>();

const isViolated = computed(() => props.card?.slaStatus === SlaStatus.VIOLATED);

const getInitials = (name?: string) => {
  if (!name || name.trim() === '') return 'U';
  return name.trim().charAt(0).toUpperCase();
};

const borderClass = computed(() => {
  if (isViolated.value && props.stageCode !== 'WON') return 'border-red-300 dark:border-red-800';
  if (props.card?.leadType === LeadType.HOT) return 'border-orange-200 dark:border-orange-800/50';
  return 'border-gray-200 dark:border-gray-700/80';
});

const scoreClass = computed(() => {
  switch(props.card?.leadType) {
    case LeadType.HOT: return 'bg-gradient-to-r from-orange-400 to-red-500 text-white border-none';
    case LeadType.WARM: return 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400';
    default: return 'bg-gray-100 text-gray-500 dark:bg-gray-800 dark:text-gray-400';
  }
});
</script>