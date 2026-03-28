<template>
  <div class="p-6 bg-slate-50 min-h-screen" v-loading="dashboardStore.isLoading">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-900 tracking-tight flex items-center gap-3">
          <span class="p-2 bg-indigo-600 text-white rounded-lg shadow-lg shadow-indigo-200 text-xl">📊</span>
          Sales Executive Insights
        </h1>
        <p class="text-slate-500 font-medium mt-1 ml-12">Hệ thống phân tích dữ liệu kinh doanh thời gian thực</p>
      </div>

      <div class="flex items-center gap-3 bg-white p-2 rounded-2xl shadow-sm border border-slate-200">
        <div class="flex flex-col px-3 border-r border-slate-100">
          <span class="text-[10px] font-bold text-slate-400 uppercase">Kỳ báo cáo</span>
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            format="MM/YYYY"
            value-format="MM-YYYY"
            :clearable="false"
            class="!border-none !p-0 shadow-none w-28"
            @change="loadDashboard"
          />
        </div>
        <el-button type="primary" circle class="!bg-indigo-600 !border-none shadow-md" @click="loadDashboard" :loading="dashboardStore.isLoading">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
      <div v-for="card in dynamicSummaryCards" :key="card.title" 
           class="bg-white rounded-3xl p-6 border border-slate-100 shadow-sm hover:shadow-xl hover:-translate-y-1 transition-all duration-300 relative overflow-hidden group">
        <div :class="`absolute -right-4 -top-4 w-20 h-20 opacity-10 rounded-full ${card.colorClass} group-hover:scale-150 transition-transform duration-500`"></div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <span :class="`p-2 rounded-xl text-lg ${card.bgClass} ${card.textClass}`">{{ card.icon }}</span>
          </div>
          <p class="text-slate-500 font-bold text-xs uppercase tracking-wider">{{ card.title }}</p>
          <h3 class="text-2xl font-black text-slate-800 mt-1">{{ card.value }}</h3>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-12 gap-6 mb-8">
      <div class="col-span-12 lg:col-span-8 bg-white rounded-3xl border border-slate-100 shadow-sm p-6">
        <div class="flex justify-between items-center mb-6">
          <h3 class="font-bold text-slate-800 flex items-center gap-2">
            <span class="w-1.5 h-6 bg-indigo-600 rounded-full"></span>
            Diễn biến Doanh thu & Lead theo ngày
          </h3>
          <el-radio-group v-model="chartView" size="small">
            <el-radio-button label="revenue">Doanh thu</el-radio-button>
            <el-radio-button label="leads">Số lượng Lead</el-radio-button>
          </el-radio-group>
        </div>
        <div class="h-[350px]">
          <apexchart type="area" height="350" :options="mainChartOptions" :series="mainChartSeries"></apexchart>
        </div>
      </div>

      <div class="col-span-12 lg:col-span-4 bg-white rounded-3xl border border-slate-100 shadow-sm p-6 flex flex-col">
        <h3 class="font-bold text-slate-800 mb-6 flex items-center gap-2">
          <span class="w-1.5 h-6 bg-emerald-500 rounded-full"></span>
          Hiệu suất Pipeline
        </h3>
        <p class="text-xs text-slate-400 mb-6 font-medium -mt-4">Xếp hạng theo Doanh thu & Lead</p>
        
        <div class="flex-1 w-full flex flex-col gap-5 justify-center">
          
          <div v-for="(item, index) in pipelineList" :key="index" class="w-full group">
            <div class="flex justify-between items-end mb-2">
              <span class="text-sm font-bold text-slate-700 truncate pr-2 group-hover:text-emerald-600 transition-colors">
                {{ item.name }}
              </span>
              <div class="text-right shrink-0">
                <span class="text-sm font-black text-slate-800 group-hover:text-emerald-600 transition-colors">
                  {{ formatMoneySmall(item.revenue) }}
                </span>
                <span class="text-xs font-semibold text-slate-400 ml-1">({{ item.leads }} Leads)</span>
              </div>
            </div>
            
            <div class="h-2.5 w-full bg-slate-100 rounded-full overflow-hidden">
              <div class="h-full bg-gradient-to-r from-emerald-400 to-emerald-500 rounded-full transition-all duration-1000"
                   :style="{ width: Math.max(item.percent, 2) + '%' }"></div>
                   </div>
          </div>

          <div v-if="pipelineList.length === 0" class="text-center text-slate-400 text-sm py-8">
            Chưa có dữ liệu giao dịch
          </div>

        </div>
      </div>
    </div>

    <div class="grid grid-cols-12 gap-6">
      <div class="col-span-12 lg:col-span-5 bg-white rounded-3xl border border-slate-100 shadow-sm p-6">
         <h3 class="font-bold text-slate-800 mb-6">Hiệu suất Phễu bán hàng</h3>
         
         <div class="space-y-3">
            <div v-for="(item, index) in dynamicFunnelData" :key="item.name" class="relative group">
              <div class="flex justify-between text-xs font-bold text-slate-600 mb-1 px-2">
                <span>{{ item.name }}</span>
                <span>{{ item.value }} Leads</span>
              </div>
              <div class="h-10 bg-slate-50 rounded-xl overflow-hidden flex items-center relative">
                <div class="h-full bg-gradient-to-r from-indigo-500 to-indigo-400 transition-all duration-1000 shadow-inner"
                     :style="{ width: item.percent + '%' }"></div>
                <span class="absolute right-3 text-[10px] font-black text-slate-400">{{ item.percent }}%</span>
              </div>
              <div v-if="index < dynamicFunnelData.length - 1" class="flex justify-center -my-1 relative z-10">
                <div class="bg-white border border-slate-100 text-[9px] px-2 py-0.5 rounded-full shadow-sm text-red-400 font-bold">
                  -{{ Math.max(0, (dynamicFunnelData[index]!.percent - dynamicFunnelData[index+1]!.percent)).toFixed(1) }}%
                </div>
              </div>
            </div>
            <div v-if="dynamicFunnelData.length === 0" class="text-center py-8 text-slate-400 text-sm">
                Chưa có dữ liệu phễu trong tháng
            </div>
         </div>
      </div>

      <div class="col-span-12 lg:col-span-7 space-y-6">
        <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-6">
          <h3 class="font-bold text-slate-800 mb-6 flex justify-between items-center">
            Đội ngũ tinh anh (Top Performers)
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div v-for="(sale, i) in dynamicLeaderboard" :key="sale.id" 
                 class="flex items-center gap-4 p-3 bg-slate-50/50 rounded-2xl border border-transparent hover:border-indigo-100 hover:bg-white transition-all">
              <div class="relative">
                <img :src="`https://ui-avatars.com/api/?name=${sale.name}&background=random`" class="w-12 h-12 rounded-xl object-cover shadow-sm" />
                <span class="absolute -top-2 -left-2 w-6 h-6 bg-amber-400 text-white text-[10px] flex items-center justify-center rounded-lg font-black shadow-sm border-2 border-white">{{ sale.rank }}</span>
              </div>
              <div class="flex-1 min-w-0">
                <h4 class="font-bold text-slate-800 truncate text-sm">{{ sale.name }}</h4>
                <div class="text-xs text-slate-500 font-medium">Chốt: <span class="text-emerald-500 font-bold">{{ sale.wonLeads }} khách</span></div>
              </div>
              <div class="text-right shrink-0">
                <p class="text-xs font-black text-indigo-600">{{ formatMoneySmall(sale.revenue) }}</p>
                <p class="text-[9px] text-slate-400 font-bold uppercase">Doanh thu</p>
              </div>
            </div>
            
            <div v-if="dynamicLeaderboard.length === 0" class="col-span-2 text-center text-slate-400 text-sm py-4">
               Chưa có dữ liệu Top Sales
            </div>
          </div>
        </div>

        <div class="bg-gradient-to-br from-slate-900 to-slate-800 rounded-3xl p-6 text-white shadow-xl relative overflow-hidden">
          <div class="absolute right-0 bottom-0 opacity-10">
            <el-icon :size="150"><Money /></el-icon>
          </div>
          <div class="relative z-10 flex flex-col md:flex-row justify-between items-center gap-6">
            <div>
              <p class="text-slate-400 text-xs font-bold uppercase tracking-widest mb-1">Hiệu quả Marketing (ROI)</p>
              <h2 class="text-3xl font-black" :class="Number(roiStats.percent) >= 0 ? 'text-emerald-400' : 'text-red-400'">
                 {{ Number(roiStats.percent) > 0 ? '+' : '' }}{{ roiStats.percent }}%
              </h2>
              <p class="text-emerald-400 text-[10px] font-bold mt-2 flex items-center gap-1" v-if="Number(roiStats.percent) >= 0">
                 <span>🟢</span> Hệ thống đang sinh lời
              </p>
              <p class="text-red-400 text-[10px] font-bold mt-2 flex items-center gap-1" v-else>
                 <span>🔴</span> Đang lỗ chi phí quảng cáo
              </p>
            </div>
            <div class="flex gap-4">
              <div class="text-center bg-white/5 p-3 rounded-2xl backdrop-blur-sm min-w-[100px]">
                <p class="text-[10px] text-slate-400 font-bold uppercase mb-1">Chi phí</p>
                <p class="text-sm font-black">{{ formatMoneySmall(roiStats.budget) }}</p>
              </div>
              <div class="text-center bg-indigo-600/40 p-3 rounded-2xl backdrop-blur-sm min-w-[100px] border border-indigo-500/30">
                <p class="text-[10px] text-indigo-200 font-bold uppercase mb-1">Doanh thu</p>
                <p class="text-sm font-black text-indigo-100">{{ formatMoneySmall(roiStats.revenue) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { Refresh, Money } from '@element-plus/icons-vue';
import { useCrmDashboardStore } from '../stores/crm-dashboard.store';

const dashboardStore = useCrmDashboardStore();

const currentMonth = new Date().getMonth() + 1;
const currentYear = new Date().getFullYear();
const selectedMonth = ref(`${currentMonth.toString().padStart(2, '0')}-${currentYear}`);
const chartView = ref('revenue');

const formatMoney = (val: number) => {
  if (!val) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
};

const formatMoneySmall = (val: number) => {
  if (!val) return '0';
  if (val >= 1000000000) return (val / 1000000000).toFixed(1) + 'B';
  if (val >= 1000000) return (val / 1000000).toFixed(1) + 'M';
  return val.toLocaleString('vi-VN');
};

const dynamicSummaryCards = computed(() => {
  const data = dashboardStore.overview;
  return [
    { title: 'Tổng Lead Đổ Về', value: data?.totalLeads || 0, icon: '🎯', colorClass: 'bg-blue-500', bgClass: 'bg-blue-50', textClass: 'text-blue-600' },
    { title: 'Lead Đã Chốt', value: data?.totalWonLeads || 0, icon: '🏆', colorClass: 'bg-emerald-500', bgClass: 'bg-emerald-50', textClass: 'text-emerald-600' },
    { title: 'Doanh thu Đợi', value: formatMoneySmall(data?.totalExpectedRevenue || 0), icon: '⏳', colorClass: 'bg-orange-500', bgClass: 'bg-orange-50', textClass: 'text-orange-600' },
    { title: 'Thực thu (Tháng)', value: formatMoneySmall(data?.totalActualRevenue || 0), icon: '💰', colorClass: 'bg-indigo-500', bgClass: 'bg-indigo-50', textClass: 'text-indigo-600' },
  ];
});

const dynamicFunnelData = computed(() => {
  return dashboardStore.funnelData.map(item => ({
    name: item.stageName,
    value: item.leadCount,
    percent: item.conversionPercentage
  }));
});

const dynamicLeaderboard = computed(() => {
  return dashboardStore.leaderboard.map(item => ({
    id: item.staffId,
    name: item.staffName,
    revenue: item.totalRevenue,
    wonLeads: item.totalWonLeads,
    rank: item.rank
  }));
});

const pipelineChartSeries = computed(() => {
  const data = (dashboardStore.pipelineComparison || []).filter(p => p.totalRevenue > 0 || p.totalLeads > 0);
  return [{ name: 'Doanh thu', data: data.map(p => p.totalRevenue || 0) }];
});

// 🌟 TÍNH TOÁN DATA CHO CUSTOM PROGRESS BAR
const pipelineList = computed(() => {
  const data = dashboardStore.pipelineComparison || [];
  // Lọc bỏ pipeline rỗng
  const validData = data.filter(p => p.totalRevenue > 0 || p.totalLeads > 0);

  // Tìm doanh thu cao nhất để tính % chiều dài thanh Bar
  const maxRevenue = Math.max(...validData.map(p => p.totalRevenue), 1);

  return validData.map(p => ({
    name: p.pipelineName,
    revenue: p.totalRevenue,
    leads: p.totalLeads,
    percent: (p.totalRevenue / maxRevenue) * 100 // Thằng nào doanh thu cao nhất sẽ fill đầy 100% cột
  })).sort((a, b) => b.revenue - a.revenue); // Sắp xếp doanh thu từ cao xuống thấp
});

const pipelineChartOptions = computed(() => {
  const data = (dashboardStore.pipelineComparison || []).filter(p => p.totalRevenue > 0 || p.totalLeads > 0);
  const labels = data.map(p => p.pipelineName);

  return {
    chart: { 
      type: 'bar', 
      toolbar: { show: false }, 
      fontFamily: 'Plus Jakarta Sans, sans-serif',
      parentHeightOffset: 0,
      sparkline: { enabled: false } // Đảm bảo biểu đồ có không gian để vẽ
    },
    plotOptions: {
      bar: {
        horizontal: true,       
        borderRadius: 4,        
        barHeight: '20%', // 🌟 Làm mỏng thanh bar để trông như Progress Bar
        dataLabels: { 
          position: 'top' // Đẩy data labels lên phía đuôi thanh bar
        }
      }
    },
    colors: ['#10b981'], // Giữ màu Xanh Ngọc
    dataLabels: {
      enabled: true,
      textAnchor: 'start',
      style: { 
        colors: ['#1e293b'], // Chữ đậm màu than
        fontWeight: 800, 
        fontSize: '13px' 
      },
      formatter: function (val: number, opt: any) {
         const leadCount = data[opt.dataPointIndex]?.totalLeads || 0;
         return formatMoneySmall(val) + ' (' + leadCount + ' Leads)';
      },
      offsetX: 15, // Cân đối khoảng cách từ đuôi cột
      background: {
        enabled: true,
        foreColor: '#ffffff', // Chữ bên trong background (Tùy chọn)
        padding: 4,
        borderRadius: 4,
        borderWidth: 0,
        opacity: 0.05 // Tạo nền nhạt để tôn chữ lên
      },
      dropShadow: { enabled: false }
    },
    xaxis: { 
      categories: labels, 
      labels: { show: false }, 
      axisBorder: { show: false }, 
      axisTicks: { show: false },
      // Mở rộng max của trục X thêm 30% để đảm bảo DataLabels không bao giờ bị cắt cụt
      max: function(max: number) { return max * 1.3; } 
    },
    yaxis: { 
      labels: { 
        show: true,
        style: { 
          fontWeight: 600, 
          colors: '#64748b', // Đổi màu xám nhạt cho tên Pipeline
          fontSize: '13px' 
        }, 
        maxWidth: 180, // Khống chế chiều rộng
        offsetY: -15, // 🌟 MA THUẬT: Đẩy tên Pipeline trồi lên TRÊN thanh bar
        offsetX: 10
      } 
    },
    grid: { 
      show: false,
      padding: { top: 0, bottom: 0, left: -10, right: 20 } // Bóp lề để không gian rộng hơn
    }, 
    tooltip: { 
      y: { formatter: (val: number) => formatMoney(val) } 
    },
    noData: { 
      text: 'Chưa có giao dịch nào trong tháng này', align: 'center', verticalAlign: 'middle',
      style: { color: '#94a3b8', fontSize: '14px', fontFamily: 'Plus Jakarta Sans' }
    }
  };
});

const mainChartSeries = computed(() => {
  const data = dashboardStore.dailyStats || [];
  if (chartView.value === 'revenue') {
    return [{ name: 'Doanh thu (VNĐ)', data: data.map(d => d.revenue) }];
  } else {
    return [{ name: 'Số lượng Lead', data: data.map(d => d.leadCount) }];
  }
});

const mainChartOptions = computed(() => {
  const categories = dashboardStore.dailyStats?.map(d => d.date) || [];
  
  return {
    chart: { toolbar: { show: false }, zoom: { enabled: false }, fontFamily: 'Plus Jakarta Sans, sans-serif' },
    dataLabels: { enabled: false },
    stroke: { curve: 'smooth', width: 3 },
    colors: chartView.value === 'revenue' ? ['#6366f1'] : ['#10b981'],
    fill: { type: 'gradient', gradient: { shadeIntensity: 1, opacityFrom: 0.4, opacityTo: 0, stops: [0, 90, 100] } },
    xaxis: { categories: categories, tickAmount: 10 },
    yaxis: { 
      labels: { 
        formatter: (v: number) => {
          if (chartView.value === 'revenue') return formatMoneySmall(v);
          return v + ' Leads';
        } 
      } 
    },
    grid: { borderColor: '#f1f5f9' },
    noData: { text: 'Chưa có dữ liệu' }
  };
});

const roiStats = computed(() => {
  const roiDataList = dashboardStore.roiData || [];
  
  if (roiDataList.length === 0) {
    return { budget: 0, revenue: 0, percent: 0 };
  }

  let totalBudget = 0;
  let totalRevenue = 0;

  roiDataList.forEach(item => {
    totalBudget += Number(item.budgetSpent) || 0;
    totalRevenue += Number(item.revenueGenerated) || 0;
  });

  let percent = 0;
  if (totalBudget > 0) {
    percent = ((totalRevenue - totalBudget) / totalBudget) * 100;
  } else if (totalRevenue > 0) {
    percent = 100;
  }

  return {
    budget: totalBudget,
    revenue: totalRevenue,
    percent: percent.toFixed(1)
  };
});

onMounted(() => {
  loadDashboard();
});

const loadDashboard = () => {
  dashboardStore.fetchDashboardData(selectedMonth.value);
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;600;800&display=swap');

:deep(.el-input__wrapper) {
  box-shadow: none !important;
  padding: 0 !important;
}
:deep(.el-input__inner) {
  font-weight: 800;
  color: #1e293b;
  cursor: pointer;
}
</style>