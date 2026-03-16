<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="lead ? `Chi tiết: ${lead.studentName}` : 'Chi tiết Khách hàng'"
    size="450px"
  >
    <div v-if="lead" class="space-y-6">
      <div class="text-center">
        <el-avatar :size="80" class="bg-primary text-white text-3xl font-bold mb-3">
          {{ lead.studentName.charAt(0) }}
        </el-avatar>
        <h2 class="text-xl font-bold">{{ lead.studentName }}</h2>
        <p class="text-gray-500">Mã Lead: #{{ lead.id }}</p>
      </div>
      <el-alert type="info" :closable="false">
        Màn hình phân tích DISC & Kịch bản tư vấn sẽ nằm ở đây.
      </el-alert>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import type { KanbanCard } from '../models/crm-kanban.model';

defineProps<{
  visible: boolean;
  lead: KanbanCard | null;
}>();

defineEmits(['update:visible']);
</script>