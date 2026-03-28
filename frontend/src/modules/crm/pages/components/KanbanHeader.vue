<template>
  <div class="flex flex-col gap-6 shrink-0">
    <div class="flex justify-between items-center">
      <h1 class="text-[28px] font-bold text-gray-900 tracking-tight">{{ title }}</h1>
      
      <div class="flex items-center gap-4">
        <button class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-2 shadow-sm transition-colors">
          <el-icon><Download /></el-icon> Xuất File
        </button>
      </div>
    </div>
    
    <div class="flex justify-between items-center">
      <div class="flex gap-3">
        <el-select v-model="statusFilter" placeholder="Trạng thái" class="w-36 filter-select" clearable @change="emitFilters">
          <el-option label="Tất cả trạng thái" value="" />
          <el-option label="Mới (HOT)" value="HOT" />
          <el-option label="Đang chăm (WARM)" value="WARM" />
          <el-option label="Nguội (COLD)" value="COLD" />
        </el-select>

        <el-select v-model="sourceFilter" placeholder="Nguồn Lead" class="w-36 filter-select" clearable @change="emitFilters">
          <el-option label="Tất cả nguồn" value="" />
          <el-option label="Facebook" value="Facebook" />
          <el-option label="Zalo" value="Zalo" />
        </el-select>
      </div>

      <div class="flex items-center gap-3">
        <el-input v-model="searchQuery" placeholder="Tìm tên, SĐT, ID..." class="w-64 search-input" clearable @input="emitFilters">
          <template #prefix><el-icon><Filter /></el-icon></template>
        </el-input>

        <el-tooltip :content="isConnected ? 'Dữ liệu đồng bộ tức thì' : 'Đang mất mạng'" placement="top">
          <div class="flex items-center gap-2 bg-white px-3 py-1.5 border border-gray-200 rounded-lg shadow-sm">
            <span class="relative flex h-2.5 w-2.5">
              <span :class="isConnected ? 'bg-green-400 animate-ping' : 'bg-red-400'" class="absolute inline-flex h-full w-full rounded-full opacity-75"></span>
              <span :class="isConnected ? 'bg-green-500' : 'bg-red-500'" class="relative inline-flex rounded-full h-2.5 w-2.5"></span>
            </span>
            <span class="text-[12px] font-bold text-gray-600">{{ isConnected ? 'Trực tuyến' : 'Ngoại tuyến' }}</span>
          </div>
        </el-tooltip>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { Download, Filter } from '@element-plus/icons-vue';

defineProps<{ title: string; isConnected: boolean; }>();
const emit = defineEmits<{ 
  (e: 'filter-change', filters: { search: string, status: string, source: string }): void; 
}>();

const searchQuery = ref('');
const statusFilter = ref('');
const sourceFilter = ref('');

const emitFilters = () => {
  emit('filter-change', { search: searchQuery.value, status: statusFilter.value, source: sourceFilter.value });
};
</script>

<style scoped>
/* CSS cho ô Input giống thiết kế */
:deep(.el-input__wrapper) { box-shadow: none !important; border: 1px solid #E5E7EB; border-radius: 8px; }
:deep(.filter-select .el-input__wrapper) { background-color: white; font-weight: 500; color: #4B5563; }
</style>