<template>
  <div class="p-6 max-w-7xl mx-auto space-y-8 bg-[#F8FAFC] min-h-screen font-sans">
    
    <div class="relative overflow-hidden rounded-3xl bg-white border border-gray-200 shadow-sm p-8 md:p-10">
      <div class="relative z-10">
        <div class="inline-flex items-center gap-2 bg-indigo-50 text-indigo-600 px-3 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider mb-4 border border-indigo-100">
          <LayoutDashboard class="w-4 h-4" /> Tổng quan Đào tạo & Vận hành
        </div>
        <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 tracking-tight flex items-center gap-3">
          Bảng Điều Khiển Quản Trị Viên
        </h1>
        <p class="text-gray-500 max-w-2xl text-base mt-3 leading-relaxed">
          Trung tâm giám sát tiến độ học tập, đánh giá chất lượng khóa học và xử lý các tác vụ tồn đọng của hệ thống LMS.
        </p>
      </div>
      <div class="absolute top-0 right-0 -translate-y-12 translate-x-12 w-64 h-64 bg-gradient-to-br from-indigo-50 to-blue-50 opacity-50 rounded-full blur-3xl pointer-events-none"></div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6" v-loading="store.isLoading">
      
      <div class="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-start gap-4 hover:-translate-y-1 transition-transform group">
        <div class="w-12 h-12 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center shrink-0 group-hover:scale-110 transition-transform">
          <Users class="w-6 h-6" />
        </div>
        <div class="flex-1">
          <div class="flex items-center justify-between mb-1">
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider">Tổng học viên</div>
            <el-tooltip content="Tổng số nhân sự và Affiliate có hồ sơ trên hệ thống" placement="top" effect="light">
              <Info class="w-4 h-4 text-gray-300 hover:text-gray-600 cursor-help" />
            </el-tooltip>
          </div>
          <div class="text-2xl font-black text-gray-900">{{ store.stats?.totalLearners || 0 }}</div>
        </div>
      </div>

      <div class="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-start gap-4 hover:-translate-y-1 transition-transform group">
        <div class="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0 group-hover:scale-110 transition-transform">
          <BookOpen class="w-6 h-6" />
        </div>
        <div class="flex-1">
          <div class="flex items-center justify-between mb-1">
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider">Khóa học Active</div>
            <el-tooltip content="Số lượng khóa học đang ở trạng thái Công khai (PUBLISHED)" placement="top" effect="light">
              <Info class="w-4 h-4 text-gray-300 hover:text-gray-600 cursor-help" />
            </el-tooltip>
          </div>
          <div class="text-2xl font-black text-gray-900">{{ store.stats?.activeCourses || 0 }}</div>
        </div>
      </div>

      <div class="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-start gap-4 hover:-translate-y-1 transition-transform group">
        <div class="w-12 h-12 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center shrink-0 group-hover:scale-110 transition-transform">
          <TrendingUp class="w-6 h-6" />
        </div>
        <div class="flex-1">
          <div class="flex items-center justify-between mb-1">
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider">Tỷ lệ Hoàn thành</div>
            <el-tooltip content="Phần trăm nhân sự đã hoàn thành 100% lộ trình được gán" placement="top" effect="light">
              <Info class="w-4 h-4 text-gray-300 hover:text-gray-600 cursor-help" />
            </el-tooltip>
          </div>
          <div class="text-2xl font-black text-gray-900">{{ store.stats?.completionRate || 0 }}%</div>
        </div>
      </div>

      <div class="bg-white rounded-2xl p-6 border border-gray-100 shadow-sm flex items-start gap-4 hover:-translate-y-1 transition-transform group">
        <div class="w-12 h-12 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center shrink-0 group-hover:scale-110 transition-transform">
          <Award class="w-6 h-6" />
        </div>
        <div class="flex-1">
          <div class="flex items-center justify-between mb-1">
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider">Huy hiệu cấp</div>
            <el-tooltip content="Tổng số huy hiệu thành tích đã trao cho học viên" placement="top" effect="light">
              <Info class="w-4 h-4 text-gray-300 hover:text-gray-600 cursor-help" />
            </el-tooltip>
          </div>
          <div class="text-2xl font-black text-gray-900">{{ store.stats?.totalBadgesAwarded || 0 }}</div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <div class="lg:col-span-2 bg-white rounded-3xl p-6 border border-gray-100 shadow-sm flex flex-col min-h-[350px]">
        <div class="flex justify-between items-center mb-6">
          <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2">
            <BarChart3 class="w-5 h-5 text-indigo-500" /> Phân tích Hiệu suất Khóa học
          </h2>
          <button class="text-sm font-semibold text-indigo-600 hover:text-indigo-800">Chi tiết &rarr;</button>
        </div>
        
        <div class="flex-1 relative flex flex-col justify-center items-center">
            <table v-if="store.stats?.topCourses?.length" class="w-full text-left border-collapse">
                <thead>
                    <tr class="border-b border-gray-100 text-gray-500 text-xs uppercase tracking-wider">
                        <th class="pb-3 font-semibold">Tên Khóa Học</th>
                        <th class="pb-3 font-semibold text-center">Ghi Danh</th>
                        <th class="pb-3 font-semibold text-right">Tỷ lệ Đạt</th>
                    </tr>
                </thead>
                <tbody class="text-sm italic text-gray-400">
                    </tbody>
            </table>
            <el-empty v-else description="Dữ liệu hiệu suất đang được tổng hợp..." :image-size="80" />
        </div>
      </div>

      <div class="bg-white rounded-3xl p-6 border border-gray-100 shadow-sm flex flex-col relative overflow-hidden">
        <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2 mb-5">
          <AlertCircle class="w-5 h-5 text-red-500" /> Cần Xử Lý Gấp
        </h2>
        
        <div class="flex-1 space-y-4 relative z-10">
          
          <div 
            @click="$router.push({name: 'AdminLmsGrading'})" 
            class="p-4 rounded-2xl border border-orange-100 bg-orange-50/50 flex gap-4 cursor-pointer hover:bg-orange-100 transition-colors group"
          >
            <div class="w-10 h-10 rounded-full bg-white border border-orange-200 text-orange-600 flex items-center justify-center shrink-0 shadow-sm group-hover:scale-110 transition-transform">
              <ClipboardEdit class="w-5 h-5" />
            </div>
            <div class="flex-1">
              <div class="text-sm font-bold text-gray-800 group-hover:text-orange-700 transition-colors">Chờ chấm điểm tự luận</div>
              <div class="text-xs text-gray-500 mt-1 flex items-center gap-1">
                <span class="font-bold text-orange-600">{{ store.stats?.pendingGradingCount || 0 }} bài thi</span> đang tồn đọng
              </div>
            </div>
            <div class="flex items-center">
              <div class="text-orange-600 bg-orange-100 p-1.5 rounded-lg group-hover:bg-orange-200 transition-colors">
                <ChevronRight class="w-4 h-4"/>
              </div>
            </div>
          </div>

          <div 
            @click="$router.push({name: 'AdminLmsAssignments'})" 
            class="p-4 rounded-2xl border border-red-100 bg-red-50/50 flex gap-4 cursor-pointer hover:bg-red-100 transition-colors group"
          >
            <div class="w-10 h-10 rounded-full bg-white border border-red-200 text-red-600 flex items-center justify-center shrink-0 shadow-sm group-hover:scale-110 transition-transform">
              <Clock class="w-5 h-5" />
            </div>
            <div class="flex-1">
              <div class="text-sm font-bold text-gray-800 group-hover:text-red-700 transition-colors">Cảnh báo trễ Deadline</div>
              <div class="text-xs text-gray-500 mt-1 flex items-center gap-1">
                <span class="font-bold text-red-600">{{ store.stats?.overdueLearnersCount || 0 }} nhân sự</span> đã quá hạn
              </div>
            </div>
            <div class="flex items-center">
              <div class="text-red-600 bg-red-100 p-1.5 rounded-lg group-hover:bg-red-200 transition-colors">
                <ChevronRight class="w-4 h-4"/>
              </div>
            </div>
          </div>

        </div>
        
        <div class="absolute bottom-0 right-0 translate-y-1/3 translate-x-1/3 opacity-[0.03] pointer-events-none">
          <ShieldAlert class="w-48 h-48" />
        </div>
      </div>
    </div>

    <div class="bg-white rounded-3xl p-8 border border-gray-100 shadow-sm">
      <h2 class="text-lg font-bold text-gray-800 mb-6 flex items-center gap-2">
        <Compass class="w-5 h-5 text-indigo-500" /> Trung Tâm Điều Phối Hệ Thống
      </h2>
      
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        
        <button 
          @click="$router.push({name: 'AdminLearningPaths'})"
          class="flex flex-col items-start p-5 rounded-2xl border border-gray-200 hover:border-indigo-300 hover:bg-indigo-50/50 transition-all text-left group"
        >
          <div class="w-10 h-10 rounded-lg bg-indigo-100 text-indigo-600 flex items-center justify-center mb-3 group-hover:bg-indigo-600 group-hover:text-white transition-colors">
            <Map class="w-5 h-5" />
          </div>
          <span class="font-bold text-gray-800">Quản lý Lộ trình</span>
          <span class="text-xs text-gray-500 mt-1">Thiết kế chuỗi bài học</span>
        </button>

        <button 
          @click="$router.push({name: 'AdminLmsAssignments'})"
          class="flex flex-col items-start p-5 rounded-2xl border border-gray-200 hover:border-emerald-300 hover:bg-emerald-50/50 transition-all text-left group"
        >
          <div class="w-10 h-10 rounded-lg bg-emerald-100 text-emerald-600 flex items-center justify-center mb-3 group-hover:bg-emerald-600 group-hover:text-white transition-colors">
            <UserPlus class="w-5 h-5" />
          </div>
          <span class="font-bold text-gray-800">Điều phối Lộ trình</span>
          <span class="text-xs text-gray-500 mt-1">Gán khóa học bắt buộc</span>
        </button>

        <button 
          @click="$router.push({name: 'AdminLmsManager'})"
          class="flex flex-col items-start p-5 rounded-2xl border border-gray-200 hover:border-blue-300 hover:bg-blue-50/50 transition-all text-left group"
        >
          <div class="w-10 h-10 rounded-lg bg-blue-100 text-blue-600 flex items-center justify-center mb-3 group-hover:bg-blue-600 group-hover:text-white transition-colors">
            <BookOpenCheck class="w-5 h-5" />
          </div>
          <span class="font-bold text-gray-800">Quản lý Khóa học</span>
          <span class="text-xs text-gray-500 mt-1">Sửa nội dung bài giảng</span>
        </button>

        <button 
          @click="$router.push({name: 'AdminBadgeManagement'})"
          class="flex flex-col items-start p-5 rounded-2xl border border-gray-200 hover:border-amber-300 hover:bg-amber-50/50 transition-all text-left group"
        >
          <div class="w-10 h-10 rounded-lg bg-amber-100 text-amber-600 flex items-center justify-center mb-3 group-hover:bg-amber-600 group-hover:text-white transition-colors">
            <ShieldCheck class="w-5 h-5" />
          </div>
          <span class="font-bold text-gray-800">Cấu hình Huy hiệu</span>
          <span class="text-xs text-gray-500 mt-1">Vinh danh & Gamification</span>
        </button>

      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useAdminLmsDashboardStore } from '../stores/admin-lms-dashboard.store';

// 100% SVG Icons từ Lucide
import { 
  LayoutDashboard, Users, Info, BookOpen, TrendingUp, Award, 
  Compass, Map, UserPlus, BookOpenCheck, ShieldCheck,
  BarChart3, AlertCircle, ClipboardEdit, Clock, ShieldAlert, ChevronRight
} from 'lucide-vue-next';

const store = useAdminLmsDashboardStore();

onMounted(async () => {
  // Store sẽ tự động xử lý loading và lưu data vào store.stats
  await store.fetchStats();
});
</script>

<style scoped>
:deep(.el-tooltip__popper) {
  max-width: 250px;
  line-height: 1.5;
  font-weight: 500;
}
</style>