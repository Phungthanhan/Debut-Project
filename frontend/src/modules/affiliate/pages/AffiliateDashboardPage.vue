<template>
  <div class="p-4 md:p-6 max-w-7xl mx-auto space-y-8 page hide-scrollbar">
    
    <div class="relative overflow-hidden rounded-3xl bg-gradient-to-r from-blue-600 to-indigo-700 p-8 md:p-10 text-white shadow-lg transition-all duration-300 hover:shadow-xl">
      <div class="relative z-10">
        <div class="inline-block bg-white/20 backdrop-blur-md px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-white/10">
          Tổng quan Affiliate
        </div>
        <h1 class="text-3xl md:text-4xl font-black mb-2">
          👋 Chào mừng trở lại, Đối tác!
        </h1>
        <p class="text-blue-100 max-w-2xl text-base md:text-lg">
          Theo dõi doanh thu, bứt phá giới hạn và hoàn thành các lộ trình đào tạo để trở thành chuyên gia tư vấn hàng đầu.
        </p>
      </div>

      <div class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-64 h-64 bg-white opacity-10 rounded-full blur-3xl pointer-events-none"></div>
      <div class="absolute bottom-0 right-1/4 translate-y-1/2 w-48 h-48 bg-blue-300 opacity-20 rounded-full blur-2xl pointer-events-none"></div>
      <div class="absolute -bottom-4 -right-4 text-9xl opacity-10 rotate-12 pointer-events-none">🚀</div>
    </div>

    <div class="flex flex-col md:flex-row justify-between items-start md:items-center bg-white p-5 rounded-2xl border border-slate-200 shadow-sm gap-4">
      <div>
        <h2 class="text-lg font-bold text-slate-800">Mã giới thiệu của bạn</h2>
        <p class="text-slate-500 text-sm mt-1">Gửi link này cho khách hàng để ghi nhận hoa hồng.</p>
      </div>
      <div class="flex items-center w-full md:w-auto gap-2">
        <div class="px-4 py-2.5 bg-slate-50 text-slate-600 font-medium text-sm rounded-xl truncate max-w-[250px] md:max-w-xs border border-slate-200 w-full select-all">
          {{ referralLink }}
        </div>
        <el-button type="primary" class="!rounded-xl !h-10 font-bold !bg-indigo-600 !border-none" @click="copyReferralLink">
          <el-icon class="mr-2"><DocumentCopy /></el-icon> Copy Link
        </el-button>
      </div>
    </div>

    <div>
      <h2 class="text-xl font-black text-slate-800 mb-4 flex items-center gap-2"><span>💰</span> Hiệu suất Kinh doanh</h2>
      <el-skeleton :loading="affiliateStore.loadingStats" animated>
        <template #template>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
            <el-skeleton-item variant="rect" style="height: 140px; border-radius: 16px;" v-for="i in 3" :key="i" />
          </div>
        </template>

        <template #default>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div class="bg-gradient-to-br from-emerald-500 to-green-600 rounded-2xl p-6 text-white shadow-md hover:-translate-y-1 transition-transform cursor-pointer">
              <div class="flex items-center justify-between mb-4">
                <p class="text-green-100 text-sm font-bold uppercase tracking-wider">Hoa hồng chờ duyệt</p>
                <div class="w-10 h-10 bg-white/20 rounded-xl flex items-center justify-center backdrop-blur-sm"><el-icon class="text-xl"><Money /></el-icon></div>
              </div>
              <h3 class="text-3xl font-black">{{ formatCurrency(affiliateStore.stats.pending_commission) }}</h3>
            </div>

            <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm hover:shadow-md transition-shadow">
              <div class="flex items-center justify-between mb-4">
                <p class="text-slate-500 text-sm font-bold uppercase tracking-wider">Tỷ lệ chuyển đổi</p>
                <div class="w-10 h-10 bg-blue-50 text-blue-600 rounded-xl flex items-center justify-center"><el-icon class="text-xl"><DataLine /></el-icon></div>
              </div>
              <h3 class="text-3xl font-black text-slate-800">{{ affiliateStore.stats.conversion_rate }}%</h3>
            </div>

            <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm hover:shadow-md transition-shadow">
              <div class="flex items-center justify-between mb-4">
                <p class="text-slate-500 text-sm font-bold uppercase tracking-wider">Tổng khách hàng</p>
                <div class="w-10 h-10 bg-purple-50 text-purple-600 rounded-xl flex items-center justify-center"><el-icon class="text-xl"><User /></el-icon></div>
              </div>
              <h3 class="text-3xl font-black text-slate-800">{{ affiliateStore.stats.total_leads }} <span class="text-base text-slate-400 font-medium">leads</span></h3>
            </div>
          </div>
        </template>
      </el-skeleton>
    </div>

    <div class="pt-4">
      <h2 class="text-xl font-black text-slate-800 mb-4 flex items-center gap-2"><span>🎓</span> Tiến độ Đào tạo</h2>
      <div v-loading="lmsStore.isLoading" class="min-h-[150px]">
        <div v-if="lmsStore.dashboardData" class="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-blue-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">Tiến độ lộ trình</h3>
            <div class="text-4xl font-black text-blue-600 mb-4">{{ lmsStore.dashboardData.overallLearningProgress }}</div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <div class="flex justify-between items-center text-xs font-bold text-slate-500 mb-2">
                <span>Khóa bắt buộc</span>
                <span>{{ lmsStore.dashboardData.completedMandatoryCourses }} / {{ lmsStore.dashboardData.totalMandatoryCourses }}</span>
              </div>
              <div class="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
                <div class="bg-blue-600 h-2.5 rounded-full transition-all duration-1000 ease-out" :style="{ width: lmsStore.dashboardData.overallLearningProgress }"></div>
              </div>
            </div>
          </div>

          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-emerald-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">Điểm thi cao nhất</h3>
            <div class="text-4xl font-black text-emerald-600 mb-4">{{ lmsStore.dashboardData.highestQuizScore }} <span class="text-lg text-slate-400">điểm</span></div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <p class="text-sm font-bold text-slate-600 flex items-center gap-2">
                <span class="flex items-center justify-center w-5 h-5 rounded-full bg-emerald-100 text-emerald-600 text-xs">✓</span>
                Đã vượt qua <b class="text-emerald-600">{{ lmsStore.dashboardData.passedQuizzesCount }}</b> bài test
              </p>
            </div>
          </div>

          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-purple-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">KPI Tháng này</h3>
            <div class="text-3xl font-black text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-pink-500 mb-4 truncate" :title="formatCurrency(lmsStore.dashboardData.currentKpiValue)">
              {{ formatCurrency(lmsStore.dashboardData.currentKpiValue) }}
            </div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <div class="flex items-center justify-between">
                <span class="text-sm font-bold text-slate-500">Hạng hiện tại:</span>
                <span class="px-3 py-1 bg-amber-100 text-amber-700 text-xs font-black rounded-lg border border-amber-200 tracking-wide uppercase">
                  ⭐ {{ lmsStore.dashboardData.currentRank }}
                </span>
              </div>
            </div>
          </div>

        </div>

        <div v-else-if="!lmsStore.isLoading && !lmsStore.dashboardData" class="bg-white rounded-2xl flex flex-col items-center justify-center py-12 text-center border-dashed border-2 border-slate-200">
          <div class="text-5xl mb-3 opacity-50">📂</div>
          <h3 class="text-lg font-bold text-slate-700 mb-1">Chưa có dữ liệu học tập</h3>
          <p class="text-slate-500 mb-4 text-sm">Hãy bắt đầu khóa học đầu tiên để kích hoạt lộ trình của bạn nhé!</p>
          <el-button type="primary" class="!rounded-xl !bg-blue-600 hover:!bg-blue-700 !border-none font-bold" @click="$router.push({ name: 'AffiliateCourses' })">
            Đến Thư viện Đào tạo ➔
          </el-button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from "vue";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { useAffiliateStore } from "../stores/affiliate.store";
// 🌟 ĐÃ SỬA: Import thêm Store của nhà bên kia (LMS)
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import { Money, DataLine, User, DocumentCopy } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const authStore = useAuthStore();

// 🌟 ĐÃ SỬA: Khai báo 2 biến rõ ràng cho 2 Store khác nhau
const affiliateStore = useAffiliateStore();
const lmsStore = useLmsAffiliateStore();

// Lấy mã giới thiệu
const myRefCode = computed(() => authStore.user?.id || 'NEW_CTV'); 
const referralLink = computed(() => `https://goalin.vn/register?ref=${myRefCode.value}`);

onMounted(() => {
  // 🌟 ĐÃ SỬA: Thằng nào việc nấy, gọi hàm chuẩn xác
  affiliateStore.fetchDashboardStats();
  lmsStore.fetchDashboard();
});

// Hàm format tiền tệ
const formatCurrency = (value: number) => {
  if (!value) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
};

// Hàm Copy Link
const copyReferralLink = async () => {
  try {
    await navigator.clipboard.writeText(referralLink.value);
    ElMessage.success('Đã sao chép link giới thiệu vào khay nhớ tạm!');
  } catch (err) {
    ElMessage.error('Không thể sao chép, vui lòng thử lại.');
  }
};
</script>

<style scoped>
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
</style>