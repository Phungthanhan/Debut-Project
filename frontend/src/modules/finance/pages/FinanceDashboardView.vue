<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Báo cáo Tài chính</h1>
        <p class="text-gray-500 text-sm mt-1">Phân tích doanh thu và trạng thái giao dịch.</p>
      </div>
      
      <div class="flex gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-200">
        <el-select v-model="groupBy" class="w-32" @change="loadData">
          <el-option label="Theo Ngày" value="day" />
          <el-option label="Theo Tháng" value="month" />
          <el-option label="Theo Năm" value="year" />
        </el-select>

       <el-date-picker
          v-model="dateRange"
          type="daterange"
          :shortcuts="dateShortcuts"
          range-separator="-"
          start-placeholder="Từ ngày"
          end-placeholder="Đến ngày"
          value-format="YYYY-MM-DDTHH:mm:ss"
          :clearable="false"
          @change="loadData"
        />
        <el-button v-permission="'FINANCE_EXPORT'" type="success" icon="Download" @click="handleExport">Xuất CSV</el-button>
      </div>
    </div>

    <el-skeleton :loading="store.isLoading" animated>
      <template #template>
        <div class="grid grid-cols-3 gap-6 mb-6">
          <el-skeleton-item variant="rect" class="h-28 rounded-xl" />
          <el-skeleton-item variant="rect" class="h-28 rounded-xl" />
          <el-skeleton-item variant="rect" class="h-28 rounded-xl" />
        </div>
        <div class="grid grid-cols-2 gap-6">
          <el-skeleton-item variant="rect" class="h-96 rounded-xl" />
          <el-skeleton-item variant="rect" class="h-96 rounded-xl" />
        </div>
      </template>

      <template #default>
        <div v-if="store.dashboardData">
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
            <div class="bg-white p-6 rounded-xl shadow-sm border-l-4 border-blue-500">
              <div class="text-gray-500 text-xs font-bold uppercase mb-1">Doanh thu (PAID)</div>
              <div class="text-3xl font-bold text-gray-900">{{ formatMoney(store.dashboardData.totalRevenue) }}</div>
            </div>

            <div class="bg-white p-6 rounded-xl shadow-sm border-l-4 border-orange-500">
              <div class="text-gray-500 text-xs font-bold uppercase mb-1">Đã Hoàn tiền (REFUNDED)</div>
              <div class="text-3xl font-bold text-gray-900">{{ formatMoney(store.dashboardData.totalRefunded) }}</div>
            </div>

            <div class="bg-white p-6 rounded-xl shadow-sm border-l-4 border-red-500">
              <div class="text-gray-500 text-xs font-bold uppercase mb-1">Tỷ lệ Hoàn tiền</div>
              <div class="text-3xl font-bold" :class="store.dashboardData.refundRate > 5 ? 'text-red-600' : 'text-green-600'">
                {{ store.dashboardData.refundRate.toFixed(2) }}%
              </div>
            </div>
          </div>

          <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div class="bg-white p-6 rounded-xl shadow-sm">
              <h3 class="font-bold text-gray-800 mb-4">Tăng trưởng Doanh thu</h3>
              <v-chart class="h-80 w-full" :option="revenueChartOption" autoresize />
            </div>

            <div class="bg-white p-6 rounded-xl shadow-sm">
              <h3 class="font-bold text-gray-800 mb-4">Cơ cấu Nguồn thu</h3>
              <v-chart class="h-80 w-full" :option="typeChartOption" autoresize />
            </div>
          </div>
        </div>
        <el-empty v-else description="Không có dữ liệu trong khoảng thời gian này" />
      </template>
    </el-skeleton>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useFinanceStore } from '@/modules/finance/stores/finance.store';

// IMPORT ECHARTS MỚI (An toàn hơn cho Vite/TS)
import * as echarts from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { LineChart, PieChart } from 'echarts/charts';
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components';
import VChart from 'vue-echarts';

echarts.use([CanvasRenderer, LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent]);

const store = useFinanceStore();
const groupBy = ref("month");

const dateShortcuts = [
  { text: 'Tháng này', value: () => { const end = new Date(); const start = new Date(new Date().getFullYear(), new Date().getMonth(), 1); return [start, end]; } },
  { text: '3 tháng qua', value: () => { const end = new Date(); const start = new Date(); start.setMonth(start.getMonth() - 3); return [start, end]; } },
  { text: 'Năm nay', value: () => { const end = new Date(); const start = new Date(new Date().getFullYear(), 0, 1); return [start, end]; } }
];

const today = new Date();
const firstDayOfYear = new Date(today.getFullYear(), 0, 1);
const dateRange = ref<[string, string]>([
  firstDayOfYear.toISOString().slice(0, 19), 
  today.toISOString().slice(0, 19)
]);

const loadData = () => {
  if (dateRange.value) {
    store.fetchDashboard(dateRange.value[0], dateRange.value[1], groupBy.value);
  }
};

onMounted(() => loadData());

const handleExport = () => {
  if (dateRange.value) {
    store.exportCsv(dateRange.value[0], dateRange.value[1]);
  }
};

// Cấu hình Biểu đồ (Tự động cập nhật khi store đổi)
const revenueChartOption = computed(() => {
  const data = store.dashboardData?.revenueByTime || [];
  return {
    tooltip: { trigger: 'axis', formatter: (p: any) => `${p[0].name}<br/>
<b>${formatMoney(p[0].value)}</b>` },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', boundaryGap: false, data: data.map(d => d.timePeriod) },
    yAxis: { type: 'value', axisLabel: { formatter: (val: number) => (val / 1000000) + 'M' } },
    series: [{ 
      data: data.map(d => d.totalRevenue), 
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
    tooltip: { trigger: 'item', formatter: '{b}: {c} đ ({d}%)' },
    legend: { bottom: '0%', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: data.map(d => ({ name: d.transactionType, value: d.totalRevenue }))
    }]
  };
});

const formatMoney = (val?: number) => {
  if (!val) return "0 ₫";
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};
</script>