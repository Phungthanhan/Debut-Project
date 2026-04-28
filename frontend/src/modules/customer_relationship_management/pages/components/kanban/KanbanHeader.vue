<template>
  <div class="flex flex-col sm:flex-row justify-between gap-6 mb-4 shrink-0">
    <div class="flex-1 flex gap-6 items-center">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">🎯 Smart Kanban Board</h1>
        <p class="text-slate-500 text-sm mt-1 font-medium">Khu vực làm việc chuyên sâu dành cho chiến thần Sale</p>
      </div>
      
      <div v-if="kpiData" class="flex-1 max-w-md bg-white p-3 rounded-xl shadow-sm border border-slate-200 ml-4">
        <div class="flex justify-between items-end mb-1.5">
          <span class="text-[11px] font-bold text-slate-500 uppercase tracking-wider">Tiến độ Tháng {{ currentMonth }}</span>
          <div class="text-right leading-none">
            <span class="text-lg font-black text-indigo-600">{{ formatCurrency(kpiData.actual) }}</span>
            <span class="text-[10px] font-bold text-slate-400"> / {{ formatCurrencyShort(kpiData.target) }}</span>
          </div>
        </div>
        <el-progress :percentage="kpiData.percentage" :stroke-width="10" :color="kpiColors" :show-text="false" />
      </div>
    </div>
    
    <div class="flex gap-3 items-center shrink-0">
      <el-button type="success" plain @click="$emit('open-import')" class="!rounded-lg !font-bold">📥 Nhập Excel</el-button>
      <el-button type="warning" plain @click="$emit('export-excel')" class="!rounded-lg !font-bold" :loading="isExporting">📤 Xuất Excel</el-button>
      <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-md shadow-indigo-200 font-bold">
        <span class="mr-2">➕</span> Thêm Lead Nhanh
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import dayjs from 'dayjs';

defineProps<{
  kpiData: any;
  isExporting: boolean;
}>();

defineEmits(['open-import', 'export-excel']);

const currentMonth = dayjs().format('MM/YYYY');
const kpiColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#10b981', percentage: 100 }
];

const formatCurrency = (value: number) => { if (!value) return '0 đ'; return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value); };
const formatCurrencyShort = (value: number) => {
  if (!value) return '0';
  if (value >= 1000000) return (value / 1000000).toFixed(0) + ' Tr';
  return formatCurrency(value);
};
</script>