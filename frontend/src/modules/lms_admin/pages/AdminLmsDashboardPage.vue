<template>
  <div class="p-4 md:p-6 max-w-7xl mx-auto space-y-8 page hide-scrollbar">
    <div class="relative overflow-hidden rounded-3xl bg-gradient-to-r from-slate-800 to-indigo-900 p-8 md:p-10 text-white shadow-lg">
      <div class="relative z-10">
        <div class="inline-block bg-white/10 backdrop-blur-md px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-white/10">
          Tổng quan Đào tạo Nội bộ
        </div>
        <h1 class="text-3xl md:text-4xl font-black mb-2 flex items-center gap-3">
          <span>📊</span> Bảng Điều Khiển Quản Lý (LMS)
        </h1>
        <p class="text-indigo-100 max-w-2xl text-base md:text-lg mt-2">
          Theo dõi tổng quan tiến độ học tập, đánh giá chất lượng nhân sự và tỷ lệ hoàn thành các khóa học bắt buộc toàn công ty.
        </p>
      </div>
      <div class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-64 h-64 bg-indigo-500 opacity-20 rounded-full blur-3xl pointer-events-none"></div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6" v-loading="isLoading">
      <div class="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex items-center gap-4 hover:-translate-y-1 transition-transform">
        <div class="w-14 h-14 rounded-2xl bg-blue-50 text-blue-600 flex items-center justify-center text-2xl font-black shrink-0">👥</div>
        <div>
          <div class="text-slate-500 text-xs font-bold uppercase tracking-wider mb-1">Tổng học viên</div>
          <div class="text-2xl font-black text-slate-800">{{ stats?.totalLearners || 0 }}</div>
        </div>
      </div>
      <div class="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex items-center gap-4 hover:-translate-y-1 transition-transform">
        <div class="w-14 h-14 rounded-2xl bg-emerald-50 text-emerald-600 flex items-center justify-center text-2xl font-black shrink-0">📚</div>
        <div>
          <div class="text-slate-500 text-xs font-bold uppercase tracking-wider mb-1">Khóa học Active</div>
          <div class="text-2xl font-black text-slate-800">{{ stats?.activeCourses || 0 }}</div>
        </div>
      </div>
      <div class="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex items-center gap-4 hover:-translate-y-1 transition-transform">
        <div class="w-14 h-14 rounded-2xl bg-amber-50 text-amber-600 flex items-center justify-center text-2xl font-black shrink-0">⚡</div>
        <div>
          <div class="text-slate-500 text-xs font-bold uppercase tracking-wider mb-1">Tỷ lệ hoàn thành</div>
          <div class="text-2xl font-black text-slate-800">{{ stats?.completionRate || 0 }}%</div>
        </div>
      </div>
      <div class="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex items-center gap-4 hover:-translate-y-1 transition-transform">
        <div class="w-14 h-14 rounded-2xl bg-purple-50 text-purple-600 flex items-center justify-center text-2xl font-black shrink-0">🎖️</div>
        <div>
          <div class="text-slate-500 text-xs font-bold uppercase tracking-wider mb-1">Huy hiệu đã cấp</div>
          <div class="text-2xl font-black text-slate-800">{{ stats?.totalBadgesAwarded || 0 }}</div>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-3xl p-6 md:p-8 shadow-sm border border-slate-100 relative overflow-hidden">
      <h2 class="text-xl font-black text-slate-800 mb-6">🚀 Thao tác nhanh</h2>
      <div class="flex flex-wrap gap-4">
        <el-button type="primary" size="large" class="!rounded-xl !bg-indigo-600 !border-none font-bold hover-lift" @click="$router.push({name: 'AdminLearningPaths'})">
          🗺️ Quản lý Lộ trình
        </el-button>
        
        <el-button size="large" class="!rounded-xl font-bold text-emerald-700 border-emerald-200 bg-emerald-50 hover:bg-emerald-100 hover-lift" @click="$router.push({name: 'AdminLmsAssignments'})">
          👥 Điều phối Lộ trình
        </el-button>

        <el-button size="large" class="!rounded-xl font-bold border-slate-200 hover:bg-slate-50 hover-lift" @click="$router.push({name: 'AdminLmsManager'})">
          📚 Quản lý Khóa học
        </el-button>

        <el-button size="large" class="!rounded-xl font-bold text-amber-600 border-amber-200 bg-amber-50 hover:bg-amber-100 hover-lift" @click="$router.push({name: 'AdminBadgeManagement'})">
          🎖️ Cấu hình Huy hiệu
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useLmsAdminStore } from '../stores/lms-admin.store';

const store = useLmsAdminStore();
const isLoading = ref(true);

// Biến chứa dữ liệu thật
const stats = ref<any>({
  totalLearners: 0,
  activeCourses: 0,
  completionRate: 0,
  totalBadgesAwarded: 0
});

onMounted(async () => {
  isLoading.value = true;
  try {
    // Gọi hàm fetch data từ Store
    const data = await store.fetchDashboardStats();
    if (data) {
      stats.value = data;
    }
  } catch (error) {
    console.error("Lỗi tải dashboard:", error);
  } finally {
    isLoading.value = false;
  }
});
</script>

<style scoped>
.hide-scrollbar { -ms-overflow-style: none; scrollbar-width: none; }
.hide-scrollbar::-webkit-scrollbar { display: none; }
.hover-lift { transition: transform 0.2s ease, box-shadow 0.2s ease; }
.hover-lift:hover { transform: translateY(-2px); box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06); }
</style>