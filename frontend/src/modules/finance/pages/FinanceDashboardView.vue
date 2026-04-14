<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900 flex items-center gap-2">
          <el-icon class="text-indigo-600"><DataAnalysis /></el-icon> Báo cáo Tài chính
        </h1>
        <p class="text-gray-500 text-sm mt-1">Phân tích doanh thu và trạng thái giao dịch.</p>
      </div>
      
      <div class="flex flex-wrap gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-200">
        <el-select v-model="groupBy" class="w-32" @change="loadData">
          <el-option label="Theo Ngày" value="day" />
          <el-option label="Theo Tháng" value="month" />
          <el-option label="Theo Năm" value="year" />
        </el-select>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          :shortcuts="dateShortcuts"
          range-separator="tới"
          start-placeholder="Từ ngày"
          end-placeholder="Đến ngày"
          :clearable="false"
          @change="handleDateChange"
          class="!w-64"
        />
        
        <BaseButton v-permission="'FINANCE_EXPORT'" variant="success" @click="handleExport">
          <el-icon class="mr-2"><Download /></el-icon> Xuất CSV
        </BaseButton>
      </div>
    </div>

    <div v-loading="store.isLoading" class="min-h-[500px]">
      
      <div v-if="store.dashboardData">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
          <BaseCard class="p-6 border-l-4 border-l-blue-500 shadow-sm border-gray-200">
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Doanh thu (PAID)</div>
            <div class="text-3xl font-black text-gray-900">{{ formatMoney(store.dashboardData.totalRevenue) }}</div>
          </BaseCard>

          <BaseCard class="p-6 border-l-4 border-l-orange-500 shadow-sm border-gray-200">
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Đã Hoàn tiền (REFUNDED)</div>
            <div class="text-3xl font-black text-gray-900">{{ formatMoney(store.dashboardData.totalRefunded) }}</div>
          </BaseCard>

          <BaseCard class="p-6 border-l-4 border-l-red-500 shadow-sm border-gray-200">
            <div class="text-gray-500 text-xs font-bold uppercase mb-1">Tỷ lệ Hoàn tiền</div>
            <div class="text-3xl font-black" :class="store.dashboardData.refundRate > 5 ? 'text-red-600' : 'text-emerald-600'">
              {{ store.dashboardData.refundRate.toFixed(2) }}%
            </div>
          </BaseCard>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <BaseCard class="p-6 shadow-sm border-gray-200">
            <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
              <el-icon class="text-blue-500"><TrendCharts /></el-icon> Tăng trưởng Doanh thu
            </h3>
            <v-chart class="h-80 w-full" :option="revenueChartOption" autoresize />
          </BaseCard>

          <BaseCard class="p-6 shadow-sm border-gray-200">
            <h3 class="font-bold text-gray-800 mb-4 flex items-center gap-2">
              <el-icon class="text-orange-500"><PieChart /></el-icon> Cơ cấu Nguồn thu
            </h3>
            <v-chart class="h-80 w-full" :option="typeChartOption" autoresize />
          </BaseCard>
        </div>
      </div>
      
      <div v-else-if="!store.isLoading" class="py-20 text-center bg-white rounded-xl border border-gray-200 shadow-sm">
        <el-icon class="text-5xl text-gray-300 mb-4"><DataBoard /></el-icon>
        <p class="text-gray-500">Không có dữ liệu tài chính trong khoảng thời gian này.</p>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useFinanceStore } from '@/modules/finance/stores/finance.store';
import { DataAnalysis, Download, TrendCharts, PieChart, DataBoard } from '@element-plus/icons-vue';

// Import Base Components
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import { use } from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { LineChart, PieChart as EPieChart } from 'echarts/charts';
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components';
import VChart from 'vue-echarts';
use([CanvasRenderer, LineChart, EPieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent]);

const store = useFinanceStore();
const groupBy = ref("month");

const dateShortcuts = [
  { text: 'Tháng này', value: () => [new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()] },
  { text: '3 tháng qua', value: () => { const start = new Date(); start.setMonth(start.getMonth() - 3); return [start, new Date()]; } },
  { text: 'Năm nay', value: () => [new Date(new Date().getFullYear(), 0, 1), new Date()] }
];
const today = new Date();
const firstDayOfYear = new Date(today.getFullYear(), 0, 1);
const dateRange = ref<[Date, Date]>([firstDayOfYear, today]);

// --- HÀM UTILS: CHỐNG LỖI MÚI GIỜ KHI GỬI XUỐNG BACKEND ---
// Tránh việc .toISOString() trừ đi 7 tiếng làm ngày bị nhảy lùi về hôm qua
const formatLocalISOString = (date: Date, isEndOfDay = false) => {
  const d = new Date(date);
  if (isEndOfDay) {
    d.setHours(23, 59, 59, 999);
  } else {
    d.setHours(0, 0, 0, 0);
  }
  const pad = (n: number) => n.toString().padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
};

const loadData = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    const startDate = formatLocalISOString(dateRange.value[0], false);
    const endDate = formatLocalISOString(dateRange.value[1], true);
    store.fetchDashboard(startDate, endDate, groupBy.value);
  }
};

const handleDateChange = (val: any) => {
  // Đề phòng User táy máy làm null DatePicker
  if (!val) {
    dateRange.value = [new Date(new Date().getFullYear(), 0, 1), new Date()];
  }
  loadData();
};

onMounted(() => loadData());

const handleExport = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    const startDate = formatLocalISOString(dateRange.value[0], false);
    const endDate = formatLocalISOString(dateRange.value[1], true);
    store.exportCsv(startDate, endDate);
  }
};

// =================================================================
// CẤU HÌNH CHART (TỰ ĐỘNG CẬP NHẬT)
// =================================================================
const revenueChartOption = computed(() => {
  const data = store.dashboardData?.revenueByTime || [];
  return {
    tooltip: { 
      trigger: 'axis', 
      formatter: (p: any) => `${p[0].name}<br/><b style="color: #3b82f6;">${formatMoney(p[0].value)}</b>` 
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: data.map((d: any) => d.timePeriod) },
    yAxis: { type: 'value', axisLabel: { formatter: (val: number) => (val / 1000000) + 'M' } },
    series: [{ 
      data: data.map((d: any) => d.totalRevenue), 
      type: 'line', 
      smooth: true, 
      itemStyle: { color: '#3b82f6' },
      areaStyle: { color: 'rgba(59, 130, 246, 0.2)' }
    }]
  };
});

const typeChartOption = computed(() => {
  const data = store.dashboardData?.revenueByType || [];
  return {
    tooltip: { trigger: 'item', formatter: '{b}: <b>{c} đ</b> ({d}%)' },
    legend: { bottom: '0%', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: data.map((d: any) => ({ name: d.transactionType, value: d.totalRevenue }))
    }]
  };
});

const formatMoney = (val?: number) => {
  if (!val && val !== 0) return "0 ₫";
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};
</script>