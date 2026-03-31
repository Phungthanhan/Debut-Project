<template>
  <div class="p-4 md:p-6 max-w-7xl mx-auto space-y-8 page hide-scrollbar">
    
    <div class="relative overflow-hidden rounded-3xl bg-gradient-to-r from-indigo-600 to-blue-700 p-8 md:p-10 text-white shadow-lg transition-all duration-300 hover:shadow-xl">
      <div class="relative z-10">
        <div class="inline-block bg-white/20 backdrop-blur-md px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-white/10">
          Tổng quan Học tập
        </div>
        <h1 class="text-3xl md:text-4xl font-black mb-2">
          👋 Hành trình tri thức!
        </h1>
        <p class="text-indigo-100 max-w-2xl text-base md:text-lg">
          Theo dõi tiến độ, bứt phá giới hạn và hoàn thành các lộ trình đào tạo để nâng cao kỹ năng thực chiến của bạn.
        </p>
      </div>

      <div class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-64 h-64 bg-white opacity-10 rounded-full blur-3xl pointer-events-none"></div>
      <div class="absolute bottom-0 right-1/4 translate-y-1/2 w-48 h-48 bg-indigo-300 opacity-20 rounded-full blur-2xl pointer-events-none"></div>
      <div class="absolute -bottom-4 -right-4 text-9xl opacity-10 rotate-12 pointer-events-none">🎓</div>
    </div>

    <div>
      <h2 class="text-xl font-black text-slate-800 mb-4 flex items-center gap-2"><span>📊</span> Báo cáo Học tập</h2>
      
      <div v-loading="store.isLoading" class="min-h-[150px]">
        <div v-if="store.dashboardData" class="grid grid-cols-1 md:grid-cols-3 gap-6">
          
          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-blue-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">Tiến độ lộ trình</h3>
            <div class="text-4xl font-black text-blue-600 mb-4">{{ store.dashboardData.overallLearningProgress }}</div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <div class="flex justify-between items-center text-xs font-bold text-slate-500 mb-2">
                <span>Khóa bắt buộc</span>
                <span>{{ store.dashboardData.completedMandatoryCourses }} / {{ store.dashboardData.totalMandatoryCourses }}</span>
              </div>
              <div class="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
                <div class="bg-blue-600 h-2.5 rounded-full transition-all duration-1000 ease-out" :style="{ width: store.dashboardData.overallLearningProgress }"></div>
              </div>
            </div>
          </div>

          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-emerald-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">Điểm thi cao nhất</h3>
            <div class="text-4xl font-black text-emerald-600 mb-4">{{ store.dashboardData.highestQuizScore }} <span class="text-lg text-slate-400">điểm</span></div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <p class="text-sm font-bold text-slate-600 flex items-center gap-2">
                <span class="flex items-center justify-center w-5 h-5 rounded-full bg-emerald-100 text-emerald-600 text-xs">✓</span>
                Đã vượt qua <b class="text-emerald-600">{{ store.dashboardData.passedQuizzesCount }}</b> bài test
              </p>
            </div>
          </div>

          <div class="bg-white rounded-2xl p-6 border border-slate-200 shadow-sm flex flex-col group hover:border-purple-300 transition-colors">
            <h3 class="text-slate-500 font-bold mb-1 text-sm uppercase tracking-wider">KPI Tháng này</h3>
            <div class="text-3xl font-black text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-pink-500 mb-4 truncate" :title="formatCurrency(store.dashboardData.currentKpiValue)">
              {{ formatCurrency(store.dashboardData.currentKpiValue) }}
            </div>
            <div class="mt-auto pt-4 border-t border-slate-50">
              <div class="flex items-center justify-between">
                <span class="text-sm font-bold text-slate-500">Hạng hiện tại:</span>
                <span class="px-3 py-1 bg-amber-100 text-amber-700 text-xs font-black rounded-lg border border-amber-200 tracking-wide uppercase">
                  ⭐ {{ store.dashboardData.currentRank }}
                </span>
              </div>
            </div>
          </div>

        </div>

        <div v-else-if="!store.isLoading && !store.dashboardData" class="bg-white rounded-2xl flex flex-col items-center justify-center py-12 text-center border-dashed border-2 border-slate-200">
          <div class="text-5xl mb-3 opacity-50">📂</div>
          <h3 class="text-lg font-bold text-slate-700 mb-1">Chưa có dữ liệu học tập</h3>
          <p class="text-slate-500 mb-4 text-sm">Hãy bắt đầu khóa học đầu tiên để kích hoạt lộ trình của bạn nhé!</p>
          <el-button type="primary" class="!rounded-xl !bg-indigo-600 hover:!bg-indigo-700 !border-none font-bold" @click="$router.push({ name: 'AffiliateCourses' })">
            Đến Thư viện Đào tạo ➔
          </el-button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
// 🌟 Chỉ import duy nhất Store của LMS, không dính dáng đến Affiliate bên kia
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";

const store = useLmsAffiliateStore();

onMounted(() => {
  store.fetchDashboard();
});

// Hàm format tiền tệ (Dùng cho KPI nếu có liên quan đến tiền thưởng học tập)
const formatCurrency = (value: number) => {
  if (!value) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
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