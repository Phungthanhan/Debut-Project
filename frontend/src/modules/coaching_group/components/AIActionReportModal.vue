<template>
  <el-dialog :model-value="visible" @update:model-value="$emit('update:visible', $event)" title="📊 Báo Cáo Xử Lý Hệ Thống" width="550px">
    <div class="flex flex-col gap-4">
      
      <div class="bg-indigo-50 p-4 rounded-xl flex items-start gap-4 border border-indigo-100">
        <div class="text-3xl mt-1">{{ getActionIcon(reportData?.type) }}</div>
        <div>
          <div class="font-bold text-indigo-900 text-base">{{ getActionTitle(reportData?.type) }}</div>
          <div class="text-xs text-indigo-700 mt-1">{{ reportData?.summary || 'Đã hoàn tất tiến trình.' }}</div>
        </div>
      </div>

      <div class="max-h-[300px] overflow-y-auto space-y-3 pr-2">
        <h4 class="font-bold text-gray-800 text-sm">Chi tiết tác động:</h4>
        
        <div v-if="!reportData?.details || reportData.details.length === 0" class="text-sm text-gray-500 italic">
          Không có học viên hay lớp học nào bị ảnh hưởng trong đợt quét này.
        </div>
        
        <div v-else v-for="(detail, index) in reportData.details" :key="index" class="p-3 bg-white border border-gray-200 rounded-lg flex justify-between items-center shadow-sm">
          <div class="flex items-center gap-3">
            <BaseBadge :variant="detail.status === 'SUCCESS' ? 'success' : 'warning'" size="sm">
              {{ detail.actionName }}
            </BaseBadge>
            <span class="text-sm font-medium text-gray-700">{{ detail.targetName }}</span>
          </div>
          <span class="text-xs text-gray-500">{{ detail.message }}</span>
        </div>
      </div>

    </div>
    <template #footer>
      <BaseButton variant="primary" @click="$emit('update:visible', false)">Đã hiểu & Đóng</BaseButton>
    </template>
  </el-dialog>
</template>

<script setup>
import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

defineProps(['visible', 'reportData']);
defineEmits(['update:visible']);

const getActionIcon = (type) => ({ MATCH: '🤖', FALLBACK: '🔓', DEADLINE: '⏰' }[type] || '⚙️');
const getActionTitle = (type) => ({ 
  MATCH: 'AI Quét & Khớp Lớp Tự Động', 
  FALLBACK: 'Cơ Chế Nới Lỏng (Ép Mở Lớp)', 
  DEADLINE: 'Rà Soát Deadline & Phạt' 
}[type] || 'Xử lý hệ thống');
</script>