<template>
  <div class="min-h-screen bg-slate-50 p-4 md:p-8 hide-scrollbar">
    <div class="max-w-5xl mx-auto">
      <div class="text-center mb-12 animate-fade-in-up">
        <div
          class="inline-flex items-center justify-center p-1.5 mb-6 bg-white rounded-2xl shadow-sm border border-slate-200"
        >
          <button
            v-for="tab in timeFilters"
            :key="tab.value"
            @click="changePeriod(tab.value)"
            class="px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-300"
            :class="
              selectedPeriod === tab.value
                ? 'bg-indigo-600 text-white shadow-md'
                : 'text-slate-500 hover:text-indigo-600 hover:bg-indigo-50'
            "
          >
            {{ tab.label }}
          </button>
        </div>

        <h1
          class="text-4xl md:text-5xl font-black text-transparent bg-clip-text bg-gradient-to-r from-amber-500 via-orange-500 to-rose-500 tracking-tight mb-4 drop-shadow-sm"
        >
          🏆 BẢNG VÀNG VINH DANH
        </h1>
        <p
          class="text-slate-500 text-base md:text-lg max-w-2xl mx-auto font-medium"
        >
          Nơi tôn vinh những chiến binh xuất sắc nhất hệ thống. Cày điểm kinh
          nghiệm (EXP) để ghi danh lên bảng vàng ngay hôm nay!
        </p>
      </div>

      <div
        v-if="store.isLoadingLeaderboard"
        class="flex flex-col items-center justify-center py-20"
      >
        <div
          class="animate-spin rounded-full h-14 w-14 border-4 border-indigo-100 border-t-indigo-600 mb-4"
        ></div>
        <p class="text-indigo-600 font-bold animate-pulse">
          Đang tổng hợp dữ liệu...
        </p>
      </div>

      <div
        v-else-if="!store.leaderboardData || store.leaderboardData.length === 0"
        class="bg-white rounded-3xl p-16 text-center shadow-sm border border-slate-100"
      >
        <span class="text-6xl mb-4 block opacity-50">🏃‍♂️</span>
        <h2 class="text-2xl font-black text-slate-700 mb-2">
          Đường đua đang trống!
        </h2>
        <p class="text-slate-500">
          Chưa có chiến binh nào ghi điểm trong thời gian này. Hãy là người đầu
          tiên bứt phá!
        </p>
      </div>

      <div v-else class="space-y-12 animate-fade-in">
        <div
          class="flex flex-col md:flex-row items-end justify-center gap-4 md:gap-6 pt-10 px-4"
        >
          <div
            v-if="top3[1]"
            class="w-full md:w-1/3 flex flex-col items-center order-2 md:order-1 hover:-translate-y-2 transition-transform duration-300"
          >
            <div class="relative mb-4">
              <div
                class="absolute -inset-2 bg-slate-300 rounded-full blur-md opacity-50"
              ></div>
              <el-avatar
                :size="90"
                class="!bg-slate-200 !text-slate-600 font-black text-3xl border-4 border-white shadow-xl relative z-10"
              >
                {{ getInitials(top3[1].fullName) }}
              </el-avatar>
              <div
                class="absolute -bottom-3 -right-3 bg-slate-300 text-slate-700 w-8 h-8 rounded-full flex items-center justify-center font-black border-2 border-white shadow-md z-20"
              >
                2
              </div>
            </div>
            <div
              class="bg-white w-full rounded-t-3xl rounded-b-xl shadow-lg border-t-4 border-slate-300 p-6 text-center h-[180px] flex flex-col justify-center"
            >
              <h3
                class="font-bold text-slate-800 text-lg line-clamp-1"
                :title="top3[1].fullName"
              >
                {{ top3[1].fullName }}
              </h3>
              <p class="text-slate-400 text-sm mt-1">Tổng điểm</p>
              <p class="text-2xl font-black text-slate-600 mt-1">
                {{ formatNumber(top3[1].periodExp) }}
                <span class="text-sm">EXP</span>
              </p>
            </div>
          </div>

          <div
            v-if="top3[0]"
            class="w-full md:w-1/3 flex flex-col items-center order-1 md:order-2 z-10 hover:-translate-y-3 transition-transform duration-300"
          >
            <div class="relative mb-6">
              <div
                class="absolute -top-8 left-1/2 -translate-x-1/2 text-5xl z-30 drop-shadow-md animate-bounce"
              >
                👑
              </div>
              <div
                class="absolute -inset-4 bg-amber-400 rounded-full blur-xl opacity-60 animate-pulse"
              ></div>
              <el-avatar
                :size="120"
                class="!bg-amber-100 !text-amber-600 font-black text-4xl border-4 border-white shadow-2xl relative z-10"
              >
                {{ getInitials(top3[0].fullName) }}
              </el-avatar>
              <div
                class="absolute -bottom-4 -right-2 bg-amber-400 text-amber-950 w-10 h-10 rounded-full flex items-center justify-center font-black text-lg border-2 border-white shadow-lg z-20"
              >
                1
              </div>
            </div>
            <div
              class="bg-gradient-to-b from-amber-50 to-white w-full rounded-t-[40px] rounded-b-2xl shadow-xl border-t-4 border-amber-400 p-8 text-center h-[220px] flex flex-col justify-center relative overflow-hidden"
            >
              <div
                class="absolute top-0 right-0 w-32 h-32 bg-amber-400 opacity-5 rounded-full -translate-y-1/2 translate-x-1/2"
              ></div>
              <h3
                class="font-black text-amber-900 text-xl line-clamp-1"
                :title="top3[0].fullName"
              >
                {{ top3[0].fullName }}
              </h3>
              <p class="text-amber-600/70 text-sm mt-1 font-bold">
                NHÀ VÔ ĐỊCH
              </p>
              <p class="text-4xl font-black text-amber-500 mt-2 drop-shadow-sm">
                {{ formatNumber(top3[0].periodExp) }}
                <span class="text-base text-amber-600">EXP</span>
              </p>
            </div>
          </div>

          <div
            v-if="top3[2]"
            class="w-full md:w-1/3 flex flex-col items-center order-3 md:order-3 hover:-translate-y-2 transition-transform duration-300"
          >
            <div class="relative mb-4">
              <div
                class="absolute -inset-2 bg-orange-300 rounded-full blur-md opacity-50"
              ></div>
              <el-avatar
                :size="90"
                class="!bg-orange-100 !text-orange-700 font-black text-3xl border-4 border-white shadow-xl relative z-10"
              >
                {{ getInitials(top3[2].fullName) }}
              </el-avatar>
              <div
                class="absolute -bottom-3 -right-3 bg-orange-400 text-white w-8 h-8 rounded-full flex items-center justify-center font-black border-2 border-white shadow-md z-20"
              >
                3
              </div>
            </div>
            <div
              class="bg-white w-full rounded-t-3xl rounded-b-xl shadow-lg border-t-4 border-orange-400 p-6 text-center h-[160px] flex flex-col justify-center"
            >
              <h3
                class="font-bold text-slate-800 text-lg line-clamp-1"
                :title="top3[2].fullName"
              >
                {{ top3[2].fullName }}
              </h3>
              <p class="text-slate-400 text-sm mt-1">Tổng điểm</p>
              <p class="text-2xl font-black text-orange-600 mt-1">
                {{ formatNumber(top3[2].periodExp) }}
                <span class="text-sm">EXP</span>
              </p>
            </div>
          </div>
        </div>

        <div
          v-if="others.length > 0"
          class="max-w-3xl mx-auto space-y-3 mt-12 bg-white p-6 md:p-8 rounded-3xl shadow-sm border border-slate-100"
        >
          <h4
            class="font-black text-slate-800 text-lg uppercase tracking-wider mb-6 flex items-center gap-2"
          >
            <span class="text-indigo-500">🔥</span> Bám đuổi sát nút
          </h4>

          <div
            v-for="(user, index) in others"
            :key="user.userId"
            class="flex items-center gap-4 p-4 rounded-2xl transition-all duration-300 hover:bg-slate-50 border border-transparent hover:border-slate-200 group"
          >
            <div
              class="w-10 h-10 shrink-0 rounded-full bg-slate-100 text-slate-500 font-black flex items-center justify-center text-lg group-hover:bg-indigo-100 group-hover:text-indigo-600 transition-colors"
            >
              {{ index + 4 }}
            </div>

            <div class="flex items-center gap-3 flex-1 min-w-0">
              <el-avatar
                :size="46"
                class="!bg-indigo-50 !text-indigo-600 font-bold shrink-0"
              >
                {{ getInitials(user.fullName) }}
              </el-avatar>
              <div class="truncate">
                <p class="font-bold text-slate-800 text-base truncate">
                  {{ user.fullName }}
                </p>
              </div>
            </div>

            <div class="text-right shrink-0">
              <span class="font-black text-indigo-600 text-xl">{{
                formatNumber(user.periodExp)
              }}</span>
              <span class="text-xs font-bold text-slate-400 ml-1">EXP</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";

const store = useLmsAffiliateStore();

// Cấu hình các mốc thời gian
const selectedPeriod = ref("MONTH");
const timeFilters = [
  { label: "Hôm nay", value: "DAY" },
  { label: "Tuần này", value: "WEEK" },
  { label: "Tháng này", value: "MONTH" },
  { label: "Năm nay", value: "YEAR" },
  { label: "All-time", value: "ALL" },
];

// Lấy dữ liệu khi vào trang
onMounted(() => {
  store.fetchLeaderboard(selectedPeriod.value);
});

// Chuyển đổi bộ lọc
const changePeriod = (val: string) => {
  selectedPeriod.value = val;
  store.fetchLeaderboard(val);
};

// Computed xử lý mảng cho Top 3 (Thứ tự hiển thị: Hạng 2 - Hạng 1 - Hạng 3)
const top3 = computed(() => {
  const data = store.leaderboardData || [];
  return [
    data[0] || null, // Vị trí 0 trong mảng Vue là Hạng 1
    data[1] || null, // Vị trí 1 trong mảng Vue là Hạng 2
    data[2] || null, // Vị trí 2 trong mảng Vue là Hạng 3
  ];
});

// Computed xử lý mảng cho Top 4-10
const others = computed(() => {
  const data = store.leaderboardData || [];
  return data.slice(3); // Lấy từ phần tử thứ 4 trở đi
});

// Helpers
const getInitials = (name: string) => {
  if (!name) return "U";
  return name.charAt(0).toUpperCase();
};

const formatNumber = (num: number) => {
  if (!num) return "0";
  return new Intl.NumberFormat("vi-VN").format(num);
};
</script>

<style scoped>
@keyframes fade-in-up {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate-fade-in-up {
  animation: fade-in-up 0.6s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
.animate-fade-in {
  animation: fade-in-up 0.8s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
