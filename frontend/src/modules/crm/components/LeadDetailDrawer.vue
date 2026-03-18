<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="lead ? `Chi tiết: ${lead.studentName}` : 'Chi tiết Khách hàng'"
    size="500px"
  >
    <div v-if="lead" class="space-y-6">
      
      <div class="flex items-center gap-4 border-b pb-4">
        <el-avatar :size="64" class="bg-primary text-white text-2xl font-bold">
          {{ lead.studentName.charAt(0) }}
        </el-avatar>
        <div>
          <h2 class="text-xl font-bold text-gray-800">{{ lead.studentName }}</h2>
          <p class="text-gray-500 text-sm">Mã Lead: #{{ lead.id }}</p>
          <div class="mt-1 flex gap-2">
            <el-tag size="small" :type="lead.leadType === 'HOT' ? 'danger' : 'info'">
              {{ lead.totalScore }} điểm
            </el-tag>
          </div>
        </div>
      </div>

      <div>
        <h3 class="font-bold text-lg mb-3 flex items-center gap-2">
          <el-icon><DataAnalysis /></el-icon> Phân tích DISC
        </h3>
        <div class="h-48 bg-gray-50 dark:bg-[#1e1e1e] rounded-lg border border-dashed border-gray-300 flex items-center justify-center text-gray-400">
          (Biểu đồ Radar sẽ được nhúng vào đây)
        </div>
      </div>

    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { DataAnalysis } from '@element-plus/icons-vue';
import type { KanbanCard } from '../models/crm-kanban.model';

// 🔥 FIX TYPE ERROR CHÍNH NẰM Ở ĐÂY: Chấp nhận undefined
defineProps<{
  visible: boolean;
  lead?: KanbanCard | null; // Dấu ? cho phép nhận undefined
}>();

defineEmits(['update:visible']);
</script>