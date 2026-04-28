<template>
  <div class="flex justify-between items-center mb-4 shrink-0">
    <div v-if="myPipelines.length > 0">
      <el-radio-group :model-value="activePipelineId" @update:model-value="$emit('update:activePipelineId', $event)" size="large" @change="$emit('switch-pipeline')" class="pipeline-tabs shadow-sm">
        <el-radio-button v-for="p in myPipelines" :key="p.id" :label="p.id">
          <span class="px-2">{{ p.name }} <span v-if="p.activeLeadsCount !== undefined">({{ p.activeLeadsCount }})</span></span>
        </el-radio-button>
      </el-radio-group>
    </div>

    <div class="bg-white px-3 py-2 rounded-xl shadow-sm border border-slate-200 flex gap-3 items-center">
      <el-input :model-value="filters.keyword" @update:model-value="val => updateFilter('keyword', val)" placeholder="🔍 Tìm tên, SĐT..." class="w-56 !rounded-lg" clearable @input="$emit('filter-change')" />
      <el-select :model-value="filters.tagId" @update:model-value="val => updateFilter('tagId', val)" placeholder="🏷️ Nhãn" clearable class="w-40 !rounded-lg" @change="$emit('filter-change')">
        <el-option v-for="tag in activeTags" :key="tag.id" :label="tag.name" :value="tag.id" />
      </el-select>
      <el-date-picker :model-value="filters.dateRange" @update:model-value="val => updateFilter('dateRange', val)" type="daterange" range-separator="-" start-placeholder="Từ ngày" end-placeholder="Đến ngày" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="!w-60 !rounded-lg" @change="$emit('filter-change')"/>
      <el-button @click="$emit('reset-filters')" class="!rounded-lg" plain>Xóa lọc</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{
  myPipelines: any[];
  activePipelineId: number | null;
  filters: any;
  activeTags: any[];
}>();

const emit = defineEmits(['update:activePipelineId', 'update:filters', 'switch-pipeline', 'filter-change', 'reset-filters']);

const updateFilter = (key: string, value: any) => {
  emit('update:filters', { ...props.filters, [key]: value });
};
</script>

<style scoped>
/* Mang CSS tab của bạn sang đây cho gọn */
:deep(.pipeline-tabs) {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 0; 
}
:deep(.pipeline-tabs .el-radio-button__inner) {
  border-radius: 12px !important; 
  border: 1px solid #e2e8f0 !important; 
  margin-right: 8px; 
  font-weight: 800; 
  color: #64748b; 
  background-color: white;
  box-shadow: none !important; 
}
:deep(.pipeline-tabs .el-radio-button.is-active .el-radio-button__inner) {
  background-color: #4f46e5 !important; 
  color: white !important; 
  border-color: #4f46e5 !important; 
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2) !important;
}
</style>