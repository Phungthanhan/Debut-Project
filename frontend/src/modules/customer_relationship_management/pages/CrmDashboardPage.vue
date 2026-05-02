// frontend/src/modules/customer_relationship_management/pages/CrmDashboardPage.vue
<template>
  <div class="p-6 bg-slate-50/50 min-h-screen" v-loading="dashboardStore.isLoading">
    <!-- ========================================== -->
    <!-- 1. HEADER DYNAMIC                          -->
    <!-- ========================================== -->
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-900 tracking-tight flex items-center gap-3">
          <div class="p-2.5 bg-gradient-to-br from-indigo-600 to-indigo-500 text-white rounded-xl shadow-lg shadow-indigo-200/50 flex items-center justify-center">
            <LayoutDashboard class="w-6 h-6" stroke-width="2.5" />
          </div>
          Sales Executive Insights
        </h1>
        <p class="text-slate-500 font-medium mt-1 ml-14">
          Hệ thống phân tích dữ liệu kinh doanh thời gian thực
        </p>
      </div>

      <div class="flex items-center gap-3 bg-white p-2 rounded-2xl shadow-sm border border-slate-200/60 transition-all hover:shadow-md">
        <div class="flex flex-col px-3 border-r border-slate-100">
          <span class="text-[10px] font-bold text-slate-400 uppercase flex items-center gap-1">
            <Calendar class="w-3 h-3" /> Kỳ báo cáo
          </span>
          <el-date-picker v-model="selectedMonth" type="month" format="MM/YYYY" value-format="MM-YYYY"
            :clearable="false" :shortcuts="monthShortcuts" class="!border-none !p-0 shadow-none w-28"
            @change="handleDateChange" />
        </div>
        <el-button type="primary" class="!bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-md hover:shadow-lg !rounded-xl !h-10 !w-10 transition-all" @click="handleDateChange"
          :loading="dashboardStore.isLoading">
          <el-icon class="text-lg">
            <RefreshCw :class="{'animate-spin': dashboardStore.isLoading}" />
          </el-icon>
        </el-button>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 2. SUMMARY CARDS                           -->
    <!-- ========================================== -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
      <div v-for="card in dynamicSummaryCards" :key="card.title"
        class="bg-white rounded-[24px] p-6 border border-slate-100 shadow-sm hover:shadow-xl hover:-translate-y-1 transition-all duration-300 relative overflow-hidden group">
        <div
          :class="`absolute -right-4 -top-4 w-24 h-24 opacity-[0.04] rounded-full ${card.colorClass} group-hover:scale-150 transition-transform duration-700`">
        </div>
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div :class="`p-3 rounded-2xl flex items-center justify-center ${card.bgClass} ${card.textClass}`">
              <component :is="card.icon" class="w-6 h-6" stroke-width="2.5" />
            </div>
          </div>
          <p class="text-slate-500 font-bold text-xs uppercase tracking-wider">
            {{ card.title }}
          </p>
          <h3 class="text-3xl font-black text-slate-800 mt-1 tracking-tight">
            {{ card.value }}
          </h3>
        </div>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 3. CHARTS & PIPELINE PERFORMANCE           -->
    <!-- ========================================== -->
    <div class="grid grid-cols-12 gap-6 mb-8">
      <!-- MAIN CHART -->
      <div class="col-span-12 lg:col-span-8 bg-white rounded-[24px] border border-slate-100 shadow-sm p-6 relative overflow-hidden">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-6 gap-4">
          <h3 class="font-bold text-slate-800 flex items-center gap-2.5 text-lg">
            <div class="w-8 h-8 rounded-lg bg-indigo-50 flex items-center justify-center">
              <LineChart class="w-4 h-4 text-indigo-600" stroke-width="2.5" />
            </div>
            Diễn biến Doanh thu & Lead theo ngày
          </h3>
          <el-radio-group v-model="chartView" size="small" class="custom-radio-group">
            <el-radio-button label="revenue">Doanh thu</el-radio-button>
            <el-radio-button label="leads">Số lượng Lead</el-radio-button>
          </el-radio-group>
        </div>
        <div class="h-[350px]">
          <apexchart type="area" height="350" :options="mainChartOptions" :series="mainChartSeries"></apexchart>
        </div>
      </div>

      <!-- PIPELINE PERFORMANCE -->
      <div class="col-span-12 lg:col-span-4 bg-white rounded-[24px] border border-slate-100 shadow-sm p-6 flex flex-col">
        <div class="flex items-center gap-2.5 mb-2">
           <div class="w-8 h-8 rounded-lg bg-emerald-50 flex items-center justify-center">
              <Activity class="w-4 h-4 text-emerald-600" stroke-width="2.5" />
            </div>
          <h3 class="font-bold text-slate-800 text-lg">Hiệu suất Pipeline</h3>
        </div>
        <p class="text-xs text-slate-400 mb-6 font-medium ml-10">
          Xếp hạng theo Doanh thu & Lead
        </p>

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
                <span class="text-xs font-semibold text-slate-400 ml-1">({{ item.leads }} khách)</span>
              </div>
            </div>

            <div class="h-2.5 w-full bg-slate-100 rounded-full overflow-hidden">
              <div
                class="h-full bg-gradient-to-r from-emerald-400 to-emerald-500 rounded-full transition-all duration-1000 shadow-[inset_0_-2px_4px_rgba(0,0,0,0.1)]"
                :style="{ width: Math.max(item.percent, 2) + '%' }"></div>
            </div>
          </div>

          <div v-if="pipelineList.length === 0" class="flex flex-col items-center justify-center text-slate-400 text-sm py-8 gap-2">
            <Inbox class="w-8 h-8 opacity-50" />
            Chưa có dữ liệu giao dịch
          </div>
        </div>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 4. FUNNEL, LEADERBOARD & ROI               -->
    <!-- ========================================== -->
    <div class="grid grid-cols-12 gap-6">
      <!-- FUNNEL -->
      <div class="col-span-12 lg:col-span-5 bg-white rounded-[24px] border border-slate-100 shadow-sm p-6">
        <h3 class="font-bold text-slate-800 mb-6 flex items-center gap-2.5 text-lg">
           <div class="w-8 h-8 rounded-lg bg-indigo-50 flex items-center justify-center">
              <Filter class="w-4 h-4 text-indigo-600" stroke-width="2.5" />
            </div>
            Hiệu suất Phễu bán hàng
        </h3>

        <div class="space-y-3">
          <div v-for="(item, index) in dynamicFunnelData" :key="item.name" class="relative group">
            <div class="flex justify-between text-xs font-bold text-slate-600 mb-1 px-2">
              <span>{{ item.name }}</span>
              <span class="flex items-center gap-1"><Users class="w-3 h-3 text-slate-400" /> {{ item.value }} Leads</span>
            </div>
            <div class="h-10 bg-slate-50/80 rounded-xl overflow-hidden flex items-center relative border border-slate-100">
              <div
                class="h-full bg-gradient-to-r from-indigo-500 to-indigo-400 transition-all duration-1000 shadow-inner"
                :style="{ width: item.percent + '%' }"></div>
              <span class="absolute right-3 text-[10px] font-black" :class="item.percent > 85 ? 'text-indigo-50' : 'text-slate-500'">{{ item.percent }}%</span>
            </div>
            <div v-if="index < dynamicFunnelData.length - 1" class="flex justify-center -my-1 relative z-10">
              <div
                class="bg-white border border-slate-100 text-[9px] px-2.5 py-0.5 rounded-full shadow-sm text-red-400 font-bold flex items-center gap-1">
                <TrendingDown class="w-3 h-3" />
                {{
                  Math.max(
                    0,
                    dynamicFunnelData[index]!.percent -
                    dynamicFunnelData[index + 1]!.percent,
                  ).toFixed(1)
                }}%
              </div>
            </div>
          </div>
          <div v-if="dynamicFunnelData.length === 0" class="flex flex-col items-center justify-center py-8 text-slate-400 text-sm gap-2">
            <FilterX class="w-8 h-8 opacity-50" />
            Chưa có dữ liệu phễu trong tháng
          </div>
        </div>
      </div>

      <!-- LEADERBOARD & ROI -->
      <div class="col-span-12 lg:col-span-7 space-y-6">
        <!-- LEADERBOARD -->
        <div class="bg-white rounded-[24px] border border-slate-100 shadow-sm p-6">
          <h3 class="font-bold text-slate-800 mb-6 flex justify-between items-center text-lg">
            <div class="flex items-center gap-2.5">
               <div class="w-8 h-8 rounded-lg bg-amber-50 flex items-center justify-center">
                  <Medal class="w-4 h-4 text-amber-500" stroke-width="2.5" />
                </div>
                Đội ngũ tinh anh (Top Performers)
            </div>
          </h3>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div v-for="(sale, i) in dynamicLeaderboard" :key="sale.id"
              class="flex items-center gap-4 p-3 bg-slate-50/50 rounded-2xl border border-transparent hover:border-indigo-100 hover:bg-white hover:shadow-md hover:-translate-y-0.5 transition-all cursor-default">
              <div class="relative">
                <img :src="`https://ui-avatars.com/api/?name=${sale.name}&background=random`"
                  class="w-12 h-12 rounded-xl object-cover shadow-sm" />
                <span
                  class="absolute -top-2 -left-2 w-6 h-6 bg-gradient-to-br from-amber-400 to-orange-500 text-white text-[10px] flex items-center justify-center rounded-lg font-black shadow-sm border-2 border-white">
                  {{ sale.rank }}
                </span>
              </div>
              <div class="flex-1 min-w-0">
                <h4 class="font-bold text-slate-800 truncate text-sm">
                  {{ sale.name }}
                </h4>
                <div class="text-xs text-slate-500 font-medium flex items-center gap-1 mt-0.5">
                  <CheckCircle2 class="w-3 h-3 text-emerald-500" />
                  <span class="text-emerald-600 font-bold">{{ sale.wonLeads }} khách</span>
                </div>
              </div>
              <div class="text-right shrink-0">
                <p class="text-sm font-black text-indigo-600">
                  {{ formatMoneySmall(sale.revenue) }}
                </p>
                <p class="text-[9px] text-slate-400 font-bold uppercase mt-0.5 tracking-wider">
                  Doanh thu
                </p>
              </div>
            </div>

            <div v-if="dynamicLeaderboard.length === 0" class="col-span-2 flex flex-col items-center justify-center text-slate-400 text-sm py-4 gap-2">
              <Users class="w-8 h-8 opacity-50" />
              Chưa có dữ liệu Top Sales
            </div>
          </div>
        </div>

        <!-- ROI CARD -->
        <div class="bg-gradient-to-br from-slate-900 via-slate-800 to-indigo-950 rounded-[24px] p-6 text-white shadow-xl relative overflow-hidden group">
          <div class="absolute -right-8 -bottom-8 opacity-10 group-hover:scale-110 group-hover:rotate-12 transition-transform duration-700">
            <PieChart class="w-64 h-64" stroke-width="1" />
          </div>
          <div class="relative z-10 flex flex-col md:flex-row justify-between items-center gap-6">
            <div>
              <p class="text-indigo-200 text-xs font-bold uppercase tracking-widest mb-1 flex items-center gap-1.5">
                <BarChart3 class="w-4 h-4" /> Hiệu quả Marketing (ROI)
              </p>
              <h2 class="text-4xl font-black mt-2" :class="Number(roiStats.percent) >= 0 ? 'text-emerald-400' : 'text-rose-400'">
                {{ Number(roiStats.percent) > 0 ? "+" : "" }}{{ roiStats.percent }}%
              </h2>
              <p class="text-emerald-400 text-xs font-bold mt-2 flex items-center gap-1.5" v-if="Number(roiStats.percent) >= 0">
                <ArrowUpRight class="w-4 h-4" /> Hệ thống đang sinh lời
              </p>
              <p class="text-rose-400 text-xs font-bold mt-2 flex items-center gap-1.5" v-else>
                <ArrowDownRight class="w-4 h-4" /> Đang lỗ chi phí quảng cáo
              </p>
            </div>
            
            <div class="flex gap-4 w-full md:w-auto">
              <div class="flex-1 md:flex-none text-center bg-white/5 p-4 rounded-2xl backdrop-blur-md border border-white/10 shadow-lg min-w-[110px]">
                <p class="text-[10px] text-slate-400 font-bold uppercase mb-1.5 tracking-wider">Chi phí</p>
                <p class="text-base font-black text-white">{{ formatMoneySmall(roiStats.budget) }}</p>
              </div>
              <div class="flex-1 md:flex-none text-center bg-indigo-600/40 p-4 rounded-2xl backdrop-blur-md border border-indigo-400/30 shadow-lg min-w-[110px]">
                <p class="text-[10px] text-indigo-200 font-bold uppercase mb-1.5 tracking-wider">Doanh thu</p>
                <p class="text-base font-black text-white">{{ formatMoneySmall(roiStats.revenue) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, markRaw } from "vue";
import { useCrmDashboardStore } from "../stores/crm-dashboard.store";
import { ElNotification } from "element-plus";
import SockJS from "sockjs-client";
import { Client, type IMessage } from "@stomp/stompjs";
import { 
  LayoutDashboard, RefreshCw, Calendar, Target, Trophy, 
  Hourglass, Coins, LineChart, Activity, Inbox, 
  Filter, FilterX, Users, TrendingDown, Medal, 
  CheckCircle2, PieChart, BarChart3, ArrowUpRight, ArrowDownRight 
} from "lucide-vue-next";

const dashboardStore = useCrmDashboardStore();

const currentMonth = new Date().getMonth() + 1;
const currentYear = new Date().getFullYear();
const selectedMonth = ref(
  `${currentMonth.toString().padStart(2, "0")}-${currentYear}`,
);
const chartView = ref("revenue");

const formatMoney = (val: number) => {
  if (!val) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(val);
};

const formatMoneySmall = (val: number) => {
  if (!val) return "0";
  if (val >= 1000000000) return (val / 1000000000).toFixed(1) + "B";
  if (val >= 1000000) return (val / 1000000).toFixed(1) + "M";
  return val.toLocaleString("vi-VN");
};

// Đã bọc markRaw cho Icon Component để tránh cảnh báo của Vue về Reactivity Performance
const dynamicSummaryCards = computed(() => {
  const data = dashboardStore.overview;
  return [
    {
      title: "Tổng Lead Đổ Về",
      value: data?.totalLeads || 0,
      icon: markRaw(Target),
      colorClass: "bg-blue-500",
      bgClass: "bg-blue-50",
      textClass: "text-blue-600",
    },
    {
      title: "Lead Đã Chốt",
      value: data?.totalWonLeads || 0,
      icon: markRaw(Trophy),
      colorClass: "bg-emerald-500",
      bgClass: "bg-emerald-50",
      textClass: "text-emerald-600",
    },
    {
      title: "Doanh thu Đợi",
      value: formatMoneySmall(data?.totalExpectedRevenue || 0),
      icon: markRaw(Hourglass),
      colorClass: "bg-orange-500",
      bgClass: "bg-orange-50",
      textClass: "text-orange-600",
    },
    {
      title: "Thực thu (Tháng)",
      value: formatMoneySmall(data?.totalActualRevenue || 0),
      icon: markRaw(Coins),
      colorClass: "bg-indigo-500",
      bgClass: "bg-indigo-50",
      textClass: "text-indigo-600",
    },
  ];
});

const dynamicFunnelData = computed(() => {
  return dashboardStore.funnelData.map((item) => ({
    name: item.stageName,
    value: item.leadCount,
    percent: item.conversionPercentage,
  }));
});

const dynamicLeaderboard = computed(() => {
  return dashboardStore.leaderboard.map((item) => ({
    id: item.staffId,
    name: item.staffName,
    revenue: item.totalRevenue,
    wonLeads: item.totalWonLeads,
    rank: item.rank,
  }));
});

const pipelineChartSeries = computed(() => {
  const data = (dashboardStore.pipelineComparison || []).filter(
    (p) => p.totalRevenue > 0 || p.totalLeads > 0,
  );
  return [{ name: "Doanh thu", data: data.map((p) => p.totalRevenue || 0) }];
});

const pipelineList = computed(() => {
  const data = dashboardStore.pipelineComparison || [];
  const validData = data.filter((p) => p.totalRevenue > 0 || p.totalLeads > 0);
  const totalRevenueAll = validData.reduce(
    (sum, p) => sum + (Number(p.totalRevenue) || 0),
    0,
  );
  const safeTotal = totalRevenueAll > 0 ? totalRevenueAll : 1;

  return validData
    .map((p) => ({
      name: p.pipelineName,
      revenue: p.totalRevenue,
      leads: p.totalLeads,
      percent: ((Number(p.totalRevenue) || 0) / safeTotal) * 100,
    }))
    .sort((a, b) => b.revenue - a.revenue);
});

const getBaseDate = () => {
  if (!selectedMonth.value) return new Date();
  const [month, year] = selectedMonth.value.split("-");
  return new Date(Number(year), Number(month) - 1, 1);
};

const monthShortcuts = [
  {
    text: "Tháng hiện tại",
    value: new Date(),
  },
  {
    text: "Tháng trước",
    value: () => {
      const date = getBaseDate();
      date.setMonth(date.getMonth() - 1);
      return date;
    },
  },
  {
    text: "Tháng cùng kỳ năm ngoái",
    value: () => {
      const date = getBaseDate();
      date.setFullYear(date.getFullYear() - 1);
      return date;
    },
  },
];

let timeoutId: any = null;

const handleDateChange = () => {
  if (timeoutId) clearTimeout(timeoutId);
  timeoutId = setTimeout(() => {
    dashboardStore.fetchDashboardData(selectedMonth.value);
  }, 300);
};

const pipelineChartOptions = computed(() => {
  const data = (dashboardStore.pipelineComparison || []).filter(
    (p) => p.totalRevenue > 0 || p.totalLeads > 0,
  );
  const labels = data.map((p) => p.pipelineName);

  return {
    chart: {
      type: "bar",
      toolbar: { show: false },
      fontFamily: "Plus Jakarta Sans, sans-serif",
      parentHeightOffset: 0,
      sparkline: { enabled: false },
    },
    plotOptions: {
      bar: {
        horizontal: true,
        borderRadius: 4,
        barHeight: "20%",
        dataLabels: {
          position: "top",
        },
      },
    },
    colors: ["#10b981"],
    dataLabels: {
      enabled: true,
      textAnchor: "start",
      style: {
        colors: ["#1e293b"],
        fontWeight: 800,
        fontSize: "13px",
      },
      formatter: function (val: number, opt: any) {
        const leadCount = data[opt.dataPointIndex]?.totalLeads || 0;
        return formatMoneySmall(val) + " (" + leadCount + " Leads)";
      },
      offsetX: 15,
      background: {
        enabled: true,
        foreColor: "#ffffff",
        padding: 4,
        borderRadius: 4,
        borderWidth: 0,
        opacity: 0.05,
      },
      dropShadow: { enabled: false },
    },
    xaxis: {
      categories: labels,
      labels: { show: false },
      axisBorder: { show: false },
      axisTicks: { show: false },
      max: function (max: number) {
        return max * 1.3;
      },
    },
    yaxis: {
      labels: {
        show: true,
        style: {
          fontWeight: 600,
          colors: "#64748b",
          fontSize: "13px",
        },
        maxWidth: 180,
        offsetY: -15,
        offsetX: 10,
      },
    },
    grid: {
      show: false,
      padding: { top: 0, bottom: 0, left: -10, right: 20 },
    },
    tooltip: {
      y: { formatter: (val: number) => formatMoney(val) },
    },
    noData: {
      text: "Chưa có giao dịch nào trong tháng này",
      align: "center",
      verticalAlign: "middle",
      style: {
        color: "#94a3b8",
        fontSize: "14px",
        fontFamily: "Plus Jakarta Sans",
      },
    },
  };
});

const mainChartSeries = computed(() => {
  const data = dashboardStore.dailyStats || [];
  if (chartView.value === "revenue") {
    return [{ name: "Doanh thu (VNĐ)", data: data.map((d) => d.revenue) }];
  } else {
    return [{ name: "Số lượng Lead", data: data.map((d) => d.leadCount) }];
  }
});

const mainChartOptions = computed(() => {
  const categories = dashboardStore.dailyStats?.map((d) => d.date) || [];

  return {
    chart: {
      toolbar: { show: false },
      zoom: { enabled: false },
      fontFamily: "Plus Jakarta Sans, sans-serif",
    },
    dataLabels: { enabled: false },
    stroke: { curve: "smooth", width: 4 },
    colors: chartView.value === "revenue" ? ["#4f46e5"] : ["#10b981"],
    fill: {
      type: "gradient",
      gradient: {
        shadeIntensity: 1,
        opacityFrom: 0.45,
        opacityTo: 0.05,
        stops: [0, 90, 100],
      },
    },
    xaxis: { 
      categories: categories, 
      tickAmount: 10,
      labels: { style: { colors: '#94a3b8', fontWeight: 600 } },
      axisBorder: { show: false },
      axisTicks: { show: false }
    },
    yaxis: {
      labels: {
        style: { colors: '#94a3b8', fontWeight: 600 },
        formatter: (v: number) => {
          if (chartView.value === "revenue") return formatMoneySmall(v);
          return v + " Leads";
        },
      },
    },
    grid: { borderColor: "#f8fafc", strokeDashArray: 4 },
    noData: { text: "Chưa có dữ liệu" },
  };
});

const roiStats = computed(() => {
  const roiDataList = dashboardStore.roiData || [];

  if (roiDataList.length === 0) {
    return { budget: 0, revenue: 0, percent: 0 };
  }

  let totalBudget = 0;
  let totalRevenue = 0;

  roiDataList.forEach((item) => {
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
    percent: percent.toFixed(1),
  };
});

let stompClient: Client | null = null;

const connectWebSocket = () => {
  const token =
    localStorage.getItem("token") || localStorage.getItem("access_token") || "";

  if (!token) {
    console.warn(
      "⚠️ CẢNH BÁO: Không tìm thấy Token trong localStorage! WebSocket sẽ kết nối dạng Khách.",
    );
  } else {
    console.log("🔑 Token lấy được:", token.substring(0, 10) + "...");
  }

  stompClient = new Client({
    webSocketFactory: () => new SockJS("http://localhost:8080/api/v1/ws-crm"),
    connectHeaders: {
      Authorization: `Bearer ${token}`,
    },

    debug: (str) => {
      console.log("[STOMP]:", str);
    },

    reconnectDelay: 5000,

    onConnect: () => {
      console.log("✅ Đã kết nối WebSocket thành công!");

      stompClient?.subscribe("/topic/crm-live-stream", (message: IMessage) => {
        const data = JSON.parse(message.body);

        ElNotification({
          title: data.title,
          message: data.message,
          type: data.type === "EMAIL_OPEN" ? "success" : "info",
          position: "bottom-right",
          duration: 4000,
        });
      });
    },

    onStompError: (frame) => {
      console.error("❌ Lỗi WebSocket:", frame.headers["message"]);
    },
  });

  stompClient.activate();
};

const disconnectWebSocket = () => {
  if (stompClient) {
    stompClient.deactivate();
  }
};

onMounted(() => {
  loadDashboard();
  connectWebSocket();
});

onUnmounted(() => {
  disconnectWebSocket();
});

const loadDashboard = () => {
  handleDateChange();
  dashboardStore.fetchDashboardData(selectedMonth.value);
};
</script>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800;900&display=swap");

:deep(.el-input__wrapper) {
  box-shadow: none !important;
  padding: 0 !important;
  background-color: transparent !important;
}

:deep(.el-input__inner) {
  font-weight: 800;
  color: #1e293b;
  cursor: pointer;
  text-align: center;
}

/* Custom Element Plus Radio Button to match Tailwind style */
:deep(.custom-radio-group .el-radio-button__inner) {
  border-radius: 8px !important;
  border: 1px solid #f1f5f9 !important;
  background-color: #f8fafc;
  color: #64748b;
  font-weight: 600;
  font-family: "Plus Jakarta Sans", sans-serif;
  margin-left: 4px;
  box-shadow: none !important;
  padding: 8px 16px;
  transition: all 0.2s ease;
}

:deep(.custom-radio-group .el-radio-button.is-active .el-radio-button__inner) {
  background-color: #4f46e5;
  border-color: #4f46e5 !important;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2), 0 2px 4px -1px rgba(79, 70, 229, 0.1) !important;
}

:deep(.custom-radio-group .el-radio-button:first-child .el-radio-button__inner) {
  margin-left: 0;
}
</style>