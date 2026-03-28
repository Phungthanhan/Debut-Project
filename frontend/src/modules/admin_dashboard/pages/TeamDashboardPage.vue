<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen">
    
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
          <el-icon class="text-indigo-600"><DataAnalysis /></el-icon>
          Bảng Điều Khiển Quản Lý
        </h1>
        <p class="text-gray-500 text-sm mt-1">Tổng quan doanh thu toàn đội và giám sát hiệu suất nhân sự.</p>
      </div>

      <div class="flex items-center gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-100">
        <span class="text-sm font-bold text-gray-600 pl-2">Ngày đối soát:</span>
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="Hôm nay"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          :clearable="false"
          @change="loadData"
          class="!w-40"
        />
        <el-button type="primary" :icon="Refresh" circle @click="loadData" :loading="adminStore.loading" />
      </div>
    </div>

    <div v-loading="adminStore.loading">
      
      <div class="grid grid-cols-1 xl:grid-cols-3 gap-6 mb-6">
        
        <div class="xl:col-span-1 bg-gradient-to-br from-indigo-900 to-slate-800 rounded-2xl p-6 text-white shadow-lg relative overflow-hidden flex flex-col justify-between">
          <div class="absolute top-0 right-0 w-40 h-40 bg-white opacity-5 rounded-full -mr-10 -mt-10"></div>
          <div class="absolute bottom-0 left-0 w-24 h-24 bg-indigo-500 opacity-20 rounded-full blur-xl"></div>
          
          <div class="relative z-10">
            <h3 class="text-indigo-200 font-bold mb-2 flex items-center gap-2">
              <el-icon><Money /></el-icon> TỔNG DOANH THU TOÀN ĐỘI
            </h3>
            <div class="text-4xl md:text-5xl font-black tracking-tight mt-4">
              {{ formatCurrency(adminStore.dashboardStats?.total_team_revenue || 0) }}
            </div>
          </div>

          <div class="relative z-10 mt-8 flex justify-between items-end border-t border-white/10 pt-4">
            <div>
              <p class="text-xs text-indigo-300">Tốc độ tăng trưởng</p>
              <p class="text-sm font-bold text-green-400 mt-1 flex items-center">
                <el-icon class="mr-1"><TopRight /></el-icon> +12.5% so với tháng trước
              </p>
            </div>
            <el-icon class="text-6xl text-white/10"><TrendCharts /></el-icon>
          </div>
        </div>

        <div class="xl:col-span-2 bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden flex flex-col">
          <div class="px-6 py-4 border-b border-gray-50 flex justify-between items-center bg-gray-50/50">
            <h3 class="font-bold text-gray-800 flex items-center gap-2">
              <el-icon class="text-yellow-500"><Trophy /></el-icon> 
              Bảng Vàng Doanh Thu (Top 5)
            </h3>
          </div>
          
          <div class="p-4 flex-1 overflow-x-auto">
            <div class="flex items-end h-full gap-4 pt-8 min-w-max pb-2 justify-around">
              
              <div v-for="(user, index) in topPerformers" :key="user.user_id" 
                   class="flex flex-col items-center justify-end w-24 group">
                
                <div class="opacity-0 group-hover:opacity-100 transition-opacity bg-gray-800 text-white text-xs px-2 py-1 rounded mb-2 whitespace-nowrap">
                  {{ formatCurrencyCompact(user.revenue) }}
                </div>

                <div class="w-8 h-8 rounded-full flex items-center justify-center font-bold text-white shadow-md z-10 -mb-4 border-2 border-white"
                     :class="getMedalColor(index)">
                  {{ index + 1 }}
                </div>

                <div class="w-16 rounded-t-lg transition-all duration-500 bg-gradient-to-t"
                     :class="getBarColor(index)"
                     :style="{ height: calculateBarHeight(user.revenue) + 'px' }">
                </div>

                <div class="mt-3 text-center">
                  <p class="font-bold text-gray-700 text-sm truncate w-20" :title="user.full_name">{{ user.full_name }}</p>
                  <p class="text-xs text-gray-400 font-medium">{{ formatCurrencyCompact(user.revenue) }}</p>
                </div>
              </div>

              <el-empty v-if="topPerformers.length === 0" description="Chưa có dữ liệu xếp hạng" :image-size="80" />
            </div>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="px-6 py-4 border-b border-gray-50 flex justify-between items-center">
          <h3 class="font-bold text-gray-800">Báo cáo Hoạt động Của Sale (Hôm nay)</h3>
          <el-input v-model="searchQuery" placeholder="Tìm tên nhân viên..." class="w-64" :prefix-icon="Search" />
        </div>

        <el-table :data="filteredTeamDaily" style="width: 100%" stripe :header-cell-style="{ background: '#f8fafc', color: '#475569' }">
          
          <el-table-column label="Nhân viên" min-width="200">
            <template #default="scope">
              <div class="flex items-center gap-3">
                <el-avatar :size="32" class="bg-indigo-100 text-indigo-600 font-bold">
                  {{ scope.row.staff_name.charAt(0).toUpperCase() }}
                </el-avatar>
                <div>
                  <div class="font-bold text-gray-800">{{ scope.row.staff_name }}</div>
                  <div class="text-xs text-gray-500">ID: {{ scope.row.staff_id }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Khách nhận mới" align="center" sortable sort-by="overview.new_leads_assigned">
            <template #default="scope">
              <span class="font-bold text-blue-600">{{ scope.row.overview.new_leads_assigned }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Đã chốt (WON)" align="center" sortable sort-by="overview.leads_won">
            <template #default="scope">
              <el-tag type="success" effect="dark" class="font-bold px-3 border-none shadow-sm shadow-green-200">
                {{ scope.row.overview.leads_won }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Thất bại (LOST)" align="center" sortable sort-by="overview.leads_lost">
            <template #default="scope">
              <span class="font-bold text-gray-500">{{ scope.row.overview.leads_lost }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Hoạt động (Logs)" align="center" sortable sort-by="overview.total_activities">
            <template #default="scope">
              <span class="text-gray-600">{{ scope.row.overview.total_activities }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Vi phạm SLA (>24h)" align="center" sortable sort-by="overview.sla_violated">
            <template #default="scope">
              <div v-if="scope.row.overview.sla_violated > 0" class="flex items-center justify-center gap-1 text-red-600 font-bold">
                <el-icon class="animate-pulse"><WarningFilled /></el-icon>
                {{ scope.row.overview.sla_violated }}
              </div>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>

        </el-table>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAdminDashboardStore } from '../stores/admin-dashboard.store';
import { DataAnalysis, Refresh, Money, TrendCharts, TopRight, Trophy, Search, WarningFilled } from '@element-plus/icons-vue';

const adminStore = useAdminDashboardStore();

// Ngày mặc định là hôm nay
const today = new Date().toISOString().split('T')[0];
const selectedDate = ref(today);
const searchQuery = ref('');

onMounted(() => {
  loadData();
});

const loadData = () => {
  adminStore.fetchDashboardData(String(selectedDate.value));
};

// ==========================================
// TÍNH TOÁN BIỂU ĐỒ BẢNG XẾP HẠNG
// ==========================================
const topPerformers = computed(() => adminStore.dashboardStats?.top_performers || []);

// Tìm doanh thu cao nhất để chia tỷ lệ chiều cao cột (Max height = 150px)
const maxRevenue = computed(() => {
  if (topPerformers.value.length === 0) return 1;
  return Math.max(...topPerformers.value.map(p => p.revenue));
});

const calculateBarHeight = (revenue: number) => {
  const minHeight = 20; // Chiều cao tối thiểu cho người chốt ít
  const calculated = (revenue / maxRevenue.value) * 150;
  return calculated < minHeight && revenue > 0 ? minHeight : calculated;
};

// Format tiền tệ chuẩn (1.500.000 VNĐ)
const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 }).format(amount);
};

// Format tiền tệ rút gọn (1.5M, 500K)
const formatCurrencyCompact = (amount: number) => {
  if (amount >= 1000000) return (amount / 1000000).toFixed(1) + 'Tr';
  if (amount >= 1000) return (amount / 1000).toFixed(0) + 'K';
  return amount.toString();
};

const getMedalColor = (index: number) => {
  if (index === 0) return 'bg-yellow-400'; // Vàng
  if (index === 1) return 'bg-gray-400';   // Bạc
  if (index === 2) return 'bg-amber-600';  // Đồng
  return 'bg-blue-300'; // Khuyến khích
};

const getBarColor = (index: number) => {
  if (index === 0) return 'from-yellow-200 to-yellow-400';
  if (index === 1) return 'from-gray-200 to-gray-400';
  if (index === 2) return 'from-amber-200 to-amber-500';
  return 'from-blue-100 to-blue-300';
};

// ==========================================
// TABLE FILTER
// ==========================================
const filteredTeamDaily = computed(() => {
  if (!searchQuery.value) return adminStore.teamDaily;
  const q = searchQuery.value.toLowerCase();
  return adminStore.teamDaily.filter(s => s.staff_name.toLowerCase().includes(q));
});
</script>