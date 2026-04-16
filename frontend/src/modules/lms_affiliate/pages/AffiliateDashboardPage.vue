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

        <div class="mt-6 flex flex-wrap gap-4 items-center">
          <el-button 
            type="warning" 
            size="large" 
            class="!rounded-2xl !h-12 !px-8 !font-black !bg-amber-400 hover:!bg-amber-300 !text-amber-950 !border-none shadow-[0_0_20px_rgba(251,191,36,0.4)] hover-lift transition-all"
            @click="$router.push({ name: 'AffiliateLeaderboard' })"
          >
            🏆 XEM BẢNG VÀNG ĐUA TOP
          </el-button>
          <div class="text-indigo-200 text-sm font-medium flex items-center gap-2">
            <span class="relative flex h-3 w-3">
              <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
              <span class="relative inline-flex rounded-full h-3 w-3 bg-emerald-500"></span>
            </span>
            Cập nhật liên tục theo thời gian thực
          </div>
        </div>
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

    <div class="bg-white rounded-3xl p-6 md:p-8 shadow-sm border border-slate-100 mb-8 relative overflow-hidden">
        <div class="absolute top-0 right-0 w-64 h-64 bg-amber-50 rounded-full blur-3xl -translate-y-1/2 translate-x-1/4 z-0"></div>

        <div class="relative z-10">
          <div class="flex items-center justify-between mb-8">
            <div>
              <h2 class="text-2xl font-black text-slate-800 flex items-center gap-3">
                <span class="text-amber-500 text-3xl drop-shadow-sm">🏅</span> Bộ Sưu Tập Huy Hiệu
              </h2>
              <p class="text-slate-500 font-medium mt-1 text-sm md:text-base">Những thành tựu đáng tự hào trên chặng đường chinh phục mục tiêu.</p>
            </div>
            <div class="bg-amber-100 text-amber-700 px-4 py-2 rounded-xl font-bold border border-amber-200 shadow-sm">
              Sở hữu: <span class="text-xl">{{ store.myBadges?.length || 0 }}</span>
            </div>
          </div>

          <div v-if="store.isLoadingBadges" class="flex justify-center py-12">
            <div class="animate-spin rounded-full h-10 w-10 border-4 border-amber-100 border-t-amber-500"></div>
          </div>

          <div v-else-if="!store.myBadges || store.myBadges.length === 0" class="text-center py-12 bg-slate-50 rounded-3xl border border-dashed border-slate-200">
            <div class="text-6xl opacity-40 mb-4 grayscale hover:grayscale-0 hover:scale-110 transition-all duration-300">🎖️</div>
            <h3 class="text-slate-600 font-bold text-lg">Tủ kính đang trống</h3>
            <p class="text-slate-400 mt-1">Bạn chưa có huy hiệu nào. Hãy hoàn thành khóa học và đạt điểm tuyệt đối bài thi để nhận huy hiệu đầu tiên nhé!</p>
          </div>

          <div v-else class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-6">
            <div
              v-for="(badge, index) in store.myBadges"
              :key="badge.badgeId"
              class="flex flex-col items-center bg-white border border-slate-100 p-5 rounded-2xl shadow-sm hover:shadow-lg hover:-translate-y-2 transition-all duration-300 group relative"
            >
              <div class="absolute inset-0 bg-gradient-to-b from-amber-50 to-transparent opacity-0 group-hover:opacity-100 rounded-2xl transition-opacity"></div>
              
              <div class="w-20 h-20 mb-4 relative flex justify-center items-center">
                <div class="absolute inset-0 bg-amber-100 rounded-full blur-md opacity-0 group-hover:opacity-70 transition-opacity"></div>
                <img v-if="badge.iconUrl" :src="badge.iconUrl" :alt="badge.name" class="w-16 h-16 object-contain relative z-10 drop-shadow-md group-hover:scale-110 group-hover:rotate-3 transition-transform duration-300" />
                <div v-else class="text-5xl relative z-10 drop-shadow-md group-hover:scale-110 group-hover:rotate-3 transition-transform duration-300">🎖️</div>
              </div>
              
              <h4 class="font-bold text-slate-800 text-center text-sm mb-1 line-clamp-2 relative z-10" :title="badge.name">{{ badge.name }}</h4>
              
              <el-tooltip :content="badge.description" placement="top" effect="dark">
                <p class="text-xs text-slate-400 text-center line-clamp-1 cursor-help relative z-10">{{ badge.description }}</p>
              </el-tooltip>
              
              <div class="mt-4 text-[11px] font-bold text-amber-700 bg-amber-100/80 px-3 py-1.5 rounded-lg w-full text-center relative z-10 border border-amber-200/50">
                Nhận: {{ new Date(badge.earnedAt).toLocaleDateString('vi-VN') }}
              </div>
            </div>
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
  store.fetchMyBadges(); 
  // 🔥 THÊM DÒNG NÀY: Gọi dữ liệu lộ trình hiện tại của user về
  store.fetchMyLearningPath();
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