<template>
  <div class="p-6 max-w-7xl mx-auto space-y-8 page hide-scrollbar">
    <div
      class="relative overflow-hidden rounded-[var(--radius)] bg-gradient-to-r from-blue-600 to-indigo-700 p-8 md:p-10 text-white shadow-lg transition-smooth hover:shadow-xl"
    >
      <div class="relative z-10">
        <div
          class="inline-block bg-white/20 backdrop-blur-md px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-white/10"
        >
          Tổng quan Affiliate
        </div>
        <h1 class="text-3xl md:text-4xl font-black mb-2">
          👋 Chào mừng trở lại, Đối tác!
        </h1>
        <p class="text-blue-100 max-w-2xl text-base md:text-lg">
          Theo dõi tiến độ học tập, chinh phục các bài kiểm tra và bứt phá doanh
          thu cùng hệ thống của chúng tôi.
        </p>
      </div>

      <div
        class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-64 h-64 bg-white opacity-10 rounded-full blur-3xl pointer-events-none"
      ></div>
      <div
        class="absolute bottom-0 right-1/4 translate-y-1/2 w-48 h-48 bg-blue-300 opacity-20 rounded-full blur-2xl pointer-events-none"
      ></div>
      <div
        class="absolute -bottom-4 -right-4 text-9xl opacity-10 rotate-12 pointer-events-none"
      >
        🚀
      </div>
    </div>

    <div v-loading="store.isLoading" class="min-h-[300px]">
      <div
        v-if="store.dashboardData"
        class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"
      >
        <div
          class="ui-card hover-lift flex flex-col relative group border border-slate-200"
        >
          <div class="flex-between mb-6">
            <div
              class="w-12 h-12 rounded-2xl bg-blue-50 text-blue-600 flex items-center justify-center text-2xl shadow-sm border border-blue-100 transition-smooth group-hover:scale-110"
            >
              📚
            </div>
            <span
              class="text-[10px] font-extrabold text-blue-600 bg-blue-50 px-3 py-1 rounded-full uppercase tracking-wider"
              >Học tập</span
            >
          </div>

          <h3 class="text-slate-500 font-semibold mb-1 text-sm">
            Tiến độ lộ trình
          </h3>
          <div class="text-4xl font-black text-slate-800 mb-2">
            {{ store.dashboardData.overallLearningProgress }}
          </div>

          <div class="mt-auto pt-4">
            <div class="flex-between text-xs font-medium text-slate-500 mb-2">
              <span>Bắt buộc</span>
              <span
                >{{ store.dashboardData.completedMandatoryCourses }} /
                {{ store.dashboardData.totalMandatoryCourses }} khóa</span
              >
            </div>
            <div class="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
              <div
                class="bg-blue-600 h-2.5 rounded-full transition-all duration-1000 ease-out"
                :style="{ width: store.dashboardData.overallLearningProgress }"
              ></div>
            </div>
          </div>
        </div>

        <div
          class="ui-card hover-lift flex flex-col relative group border border-slate-200"
        >
          <div class="flex-between mb-6">
            <div
              class="w-12 h-12 rounded-2xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-2xl shadow-sm border border-emerald-100 transition-smooth group-hover:scale-110"
            >
              🎯
            </div>
            <span
              class="text-[10px] font-extrabold text-emerald-600 bg-emerald-50 px-3 py-1 rounded-full uppercase tracking-wider"
              >Năng lực</span
            >
          </div>

          <h3 class="text-slate-500 font-semibold mb-1 text-sm">
            Điểm thi cao nhất
          </h3>
          <div class="text-4xl font-black text-slate-800 mb-2">
            {{ store.dashboardData.highestQuizScore }}
            <span class="text-lg text-slate-400 font-semibold">điểm</span>
          </div>

          <div class="mt-auto pt-4 border-t border-slate-100">
            <p
              class="text-sm font-medium text-slate-600 flex items-center gap-2"
            >
              <span
                class="flex items-center justify-center w-5 h-5 rounded-full bg-emerald-100 text-emerald-600 text-xs"
                >✓</span
              >
              Đã vượt qua
              <b class="text-emerald-600">{{
                store.dashboardData.passedQuizzesCount
              }}</b>
              bài test
            </p>
          </div>
        </div>

        <div
          class="ui-card hover-lift flex flex-col relative group border border-slate-200"
        >
          <div class="flex-between mb-6">
            <div
              class="w-12 h-12 rounded-2xl bg-purple-50 text-purple-600 flex items-center justify-center text-2xl shadow-sm border border-purple-100 transition-smooth group-hover:scale-110"
            >
              🏆
            </div>
            <span
              class="text-[10px] font-extrabold text-purple-600 bg-purple-50 px-3 py-1 rounded-full uppercase tracking-wider"
              >Thành tích</span
            >
          </div>

          <h3 class="text-slate-500 font-semibold mb-1 text-sm">
            Doanh thu KPI
          </h3>
          <div
            class="text-3xl font-black text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-pink-500 mb-2 truncate"
            :title="formatCurrency(store.dashboardData.currentKpiValue)"
          >
            {{ formatCurrency(store.dashboardData.currentKpiValue) }}
          </div>

          <div class="mt-auto pt-4 border-t border-slate-100">
            <div class="flex items-center justify-between">
              <span class="text-sm font-medium text-slate-500"
                >Hạng hiện tại:</span
              >
              <span
                class="px-4 py-1.5 bg-gradient-to-r from-amber-200 to-yellow-400 text-yellow-900 text-xs font-extrabold rounded-full shadow-sm border border-yellow-300"
              >
                ⭐ {{ store.dashboardData.currentRank }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div
        v-else-if="!store.isLoading && !store.dashboardData"
        class="ui-card flex flex-col items-center justify-center py-16 text-center border-dashed border-2 border-slate-200"
      >
        <div class="text-6xl mb-4 opacity-50">📂</div>
        <h3 class="text-xl font-bold text-slate-700 mb-2">
          Chưa có dữ liệu học tập
        </h3>
        <p class="text-slate-500 mb-6">
          Hãy bắt đầu khóa học đầu tiên để kích hoạt lộ trình của bạn nhé!
        </p>
        <el-button
          type="primary"
          size="large"
          class="!rounded-xl !bg-blue-600 hover:!bg-blue-700 !border-none transition-smooth hover-lift"
        >
          Đến Lộ Trình Học Tập ➔
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useLmsAffiliateStore } from "../stores/lms-affiliate.store";

const store = useLmsAffiliateStore();

// Hàm format tiền tệ
const formatCurrency = (value: number) => {
  if (!value) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(value);
};

onMounted(() => {
  store.fetchDashboard();
});
</script>
