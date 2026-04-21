// frontend/src/modules/dashboard/pages/AdminDashboard.vue
<template>
  <div class="p-6 md:p-8 bg-[#f8fafc] min-h-screen font-sans">
    
    <div class="mb-8 relative overflow-hidden bg-indigo-700 rounded-3xl p-8 shadow-lg shadow-indigo-100 group">
      <div class="absolute top-0 right-0 w-64 h-64 bg-white/10 rounded-full -mr-20 -mt-20 blur-3xl transition-transform group-hover:scale-110"></div>
      <div class="relative z-10 flex flex-col md:flex-row justify-between items-center gap-6">
        <div>
          <h1 class="text-3xl font-black text-white tracking-tight">Chào mừng quay trở lại, {{ adminName }}</h1>
          <p class="text-indigo-100 mt-2 font-medium">Hôm nay hệ thống đang có {{ dashboardData.stats.studentsInPool }} học viên chờ bạn kết nối vào các lộ trình phù hợp.</p>
        </div>
        <BaseButton variant="outline" @click="refreshData" :loading="isLoading" class="!bg-white/10 !border-white/20 !text-white !rounded-2xl hover:!bg-white/20 backdrop-blur-md">
          <el-icon class="mr-2"><Refresh /></el-icon> Làm mới hệ thống
        </BaseButton>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      
      <BaseCard class="p-6 rounded-[2rem] border-none shadow-sm hover:shadow-md transition-all relative overflow-hidden group bg-white">
        <div class="flex items-center gap-4">
          <div class="w-14 h-14 rounded-2xl bg-blue-50 text-blue-600 flex items-center justify-center text-2xl shadow-inner">
            <el-icon><User /></el-icon>
          </div>
          <div>
            <div class="text-slate-400 text-[10px] font-black uppercase tracking-widest mb-1">HV Chờ Ghép Lớp</div>
            <el-skeleton v-if="isLoading" animated><template #template><el-skeleton-item variant="text" style="width: 40px; height: 32px;" /></template></el-skeleton>
            <div v-else class="text-2xl font-black text-slate-800">{{ dashboardData.stats.studentsInPool }} <span class="text-xs font-bold text-slate-400">Target</span></div>
          </div>
        </div>
      </BaseCard>

      <BaseCard class="p-6 rounded-[2rem] border-none shadow-sm hover:shadow-md transition-all relative overflow-hidden group bg-white">
        <div class="flex items-center gap-4">
          <div class="w-14 h-14 rounded-2xl bg-orange-50 text-orange-600 flex items-center justify-center text-2xl shadow-inner">
            <el-icon><VideoCamera /></el-icon>
          </div>
          <div>
            <div class="text-slate-400 text-[10px] font-black uppercase tracking-widest mb-1">Lớp Chờ Duyệt</div>
            <el-skeleton v-if="isLoading" animated><template #template><el-skeleton-item variant="text" style="width: 40px; height: 32px;" /></template></el-skeleton>
            <div v-else class="text-2xl font-black text-slate-800">{{ dashboardData.stats.pendingClasses }} <span class="text-xs font-bold text-slate-400">Class</span></div>
          </div>
        </div>
      </BaseCard>

      <BaseCard class="p-6 rounded-[2rem] border-none shadow-sm hover:shadow-md transition-all relative overflow-hidden group bg-white">
        <div class="flex items-center gap-4">
          <div class="w-14 h-14 rounded-2xl bg-rose-50 text-rose-600 flex items-center justify-center text-2xl shadow-inner">
            <el-icon><Document /></el-icon>
          </div>
          <div>
            <div class="text-slate-400 text-[10px] font-black uppercase tracking-widest mb-1">Báo Cáo Đợi Duyệt</div>
            <el-skeleton v-if="isLoading" animated><template #template><el-skeleton-item variant="text" style="width: 40px; height: 32px;" /></template></el-skeleton>
            <div v-else class="text-2xl font-black text-slate-800">{{ dashboardData.stats.pendingReports }} <span class="text-xs font-bold text-slate-400">Report</span></div>
          </div>
        </div>
      </BaseCard>
    </div>

    <div class="grid grid-cols-1 gap-8">
      <BaseCard class="p-8 rounded-[2.5rem] border-none shadow-sm flex flex-col min-h-[500px] bg-white">
        <div class="flex justify-between items-center mb-8 px-2">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
              <el-icon class="text-xl"><Guide /></el-icon>
            </div>
            <div>
              <h3 class="font-black text-slate-800 text-lg tracking-tight">Hàng đợi ghép lớp (Pool Heatmap)</h3>
              <p class="text-slate-400 text-xs font-medium">Danh sách các nhóm học viên đã đóng cọc và sẵn sàng mở lớp.</p>
            </div>
          </div>
          <button @click="$router.push('/admin/coaching-group/pool-heatmap')" class="px-5 py-2.5 text-xs font-bold rounded-xl bg-slate-100 text-slate-600 hover:bg-indigo-600 hover:text-white transition-all shadow-sm">
            Quản lý chi tiết bể chờ
          </button>
        </div>
        
        <div class="flex-1 overflow-hidden rounded-2xl border border-slate-100">
          <el-skeleton v-if="isLoading" class="p-6" :rows="8" animated />
          
          <div v-else-if="dashboardData.poolHeatmap.length > 0" class="overflow-x-auto custom-scrollbar">
            <table class="w-full text-left border-collapse">
              <thead>
                <tr class="bg-slate-50/50 text-[11px] uppercase tracking-widest text-slate-400 font-black border-b border-slate-100">
                  <th class="p-5">Lộ trình đào tạo</th>
                  <th class="p-5">Khung giờ rảnh</th>
                  <th class="p-5">Nhóm đối tượng</th>
                  <th class="p-5 text-center">Sĩ số hiện tại</th>
                </tr>
              </thead>
              <tbody class="text-sm">
                <tr v-for="(item, idx) in dashboardData.poolHeatmap" :key="idx" class="border-b border-slate-50 hover:bg-slate-50/30 transition-colors">
                  <td class="p-5">
                    <div class="font-extrabold text-slate-700">{{ item.pathway_name || 'Lộ trình chung' }}</div>
                    <div class="text-[11px] text-indigo-500 font-black mt-1 uppercase tracking-tighter bg-indigo-50 w-fit px-1.5 py-0.5 rounded">Buổi số {{ item.session_index || 1 }}</div>
                  </td>
                  <td class="p-5 font-bold text-slate-600">
                    <span class="flex items-center gap-2"><el-icon class="text-slate-300"><Clock /></el-icon> {{ item.time_slot }}</span>
                  </td>
                  <td class="p-5">
                    <span class="bg-slate-100 px-3 py-1 rounded-lg text-[10px] font-black text-slate-500 uppercase">{{ item.target_type || item.tag_key }}</span>
                  </td>
                  <td class="p-5 text-center">
                    <div class="inline-flex items-center justify-center px-4 py-1.5 rounded-full bg-orange-100 text-orange-700 font-black text-xs">
                      {{ item.waiting_count }} / 6
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div v-else class="text-center flex flex-col items-center justify-center h-[350px] text-slate-400 bg-slate-50/30">
            <el-empty description="Tuyệt vời! Bể chờ đang trống" :image-size="120"></el-empty>
          </div>
        </div>
      </BaseCard>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { HomeFilled, Refresh, User, VideoCamera, Document, Guide, Clock } from '@element-plus/icons-vue';
import BaseCard from '@/shared/components/base/BaseCard.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

import AdminService from '@/modules/coaching_group/services/admin.service';
import DiscService from '@/modules/disc_manager/services/disc.service';
import type { PoolHeatmapResponse } from '@/modules/coaching_group/services/admin.service';

const isLoading = ref(true);
const authStore = useAuthStore();
const adminName = computed(() => authStore.user?.fullName || 'ADMIN');
const dashboardData = reactive({
  stats: {
    studentsInPool: 0,
    pendingClasses: 0,
    pendingReports: 0
  },
  poolHeatmap: [] as PoolHeatmapResponse[]
});

const fetchDashboardData = async () => {
  isLoading.value = true;
  try {
    const [poolRes, classesRes, reportsRes] = await Promise.all([
      AdminService.getPoolHeatmap().catch(() => null),
      AdminService.getCoachingClasses({ status: 'SCHEDULED' }).catch(() => null),
      DiscService.getPendingReports({ limit: 1 }).catch(() => null)
    ]);
    
    // 1. Cập nhật Heatmap & Tổng số người chờ
    if (poolRes && poolRes.result) {
      dashboardData.poolHeatmap = poolRes.result;
      dashboardData.stats.studentsInPool = poolRes.result.reduce((sum, item) => sum + (item.waiting_count || 0), 0);
    }

    // 2. Lớp chờ duyệt
    if (classesRes && classesRes.result) {
      dashboardData.stats.pendingClasses = classesRes.result.length || 0;
    }

    // 3. Reports DISC chờ duyệt
    if (reportsRes && reportsRes.result) {
      dashboardData.stats.pendingReports = reportsRes.result.totalElements || reportsRes.result.length || 0;
    }

  } catch (error) {
    console.error("Lỗi Dashboard:", error);
  } finally {
    isLoading.value = false;
  }
};

const refreshData = () => fetchDashboardData();

onMounted(() => fetchDashboardData());
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #cbd5e1; }
</style>