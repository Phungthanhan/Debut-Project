<template>
  <transition name="el-zoom-in-bottom">
    <div v-if="selectedLeadCount > 0" class="absolute bottom-6 left-1/2 -translate-x-1/2 bg-slate-800 text-white px-6 py-4 rounded-2xl shadow-2xl flex items-center gap-6 z-50 border border-slate-700">
      <div class="flex items-center gap-3">
        <span class="flex h-6 w-6 bg-indigo-500 text-white rounded-full items-center justify-center font-bold text-xs">{{ selectedLeadCount }}</span>
        <span class="font-bold text-sm">khách đang chọn</span>
      </div>
      <div class="h-6 w-px bg-slate-600"></div>
      <div class="flex items-center gap-3">
        <span class="text-sm font-medium text-slate-300">Chuyển sang bước:</span>
        <el-select :model-value="bulkTargetStageId" @update:model-value="$emit('update:bulkTargetStageId', $event)" placeholder="Chọn bước..." class="w-48" size="small">
          <el-option v-for="col in activeColumns" :key="col.stageId" :label="col.stageName" :value="col.stageId" />
        </el-select>
        <el-button type="primary" size="small" :disabled="!bulkTargetStageId" @click="$emit('submit-bulk-move')" class="!font-bold !rounded-lg" :loading="isLoading">Xác nhận</el-button>
      </div>
      <el-button link class="!text-slate-400 hover:!text-white absolute -top-2 -right-2 bg-slate-800 rounded-full" @click="$emit('clear-selection')"><el-icon><Close /></el-icon></el-button>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { Close } from '@element-plus/icons-vue';

defineProps<{
  selectedLeadCount: number;
  bulkTargetStageId: number | null;
  activeColumns: any[];
  isLoading: boolean;
}>();

defineEmits(['update:bulkTargetStageId', 'submit-bulk-move', 'clear-selection']);
</script>