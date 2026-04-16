<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import axios from 'axios'; // Hoặc dùng request service của bạn
import { 
  BookOpen, Users, Star, Award, Calendar, Clock, 
  ChevronRight, MessageSquare, FileText
} from 'lucide-vue-next';

const authStore = useAuthStore();
const loading = ref(true);

// Khởi tạo state rỗng
const stats = ref({ totalClasses: 0, activeStudents: 0, avgRating: 0, kpiPoints: 0 });
const upcomingClasses = ref<any[]>([]);
const recentFeedbacks = ref<any[]>([]);
const workshopProposals = ref<any[]>([]);

const fetchData = async () => {
  loading.value = true;
  try {
    const token = localStorage.getItem("accessToken");
    const res = await axios.get('http://localhost:8080/api/v1/workshops/dashboard/stats', {
      headers: { Authorization: `Bearer ${token}` }
    });
    
    if (res.data.code === 1000) {
      const data = res.data.result;
      stats.value = {
        totalClasses: data.totalClasses,
        activeStudents: data.activeStudents,
        avgRating: data.avgRating,
        kpiPoints: data.kpiPoints
      };
      upcomingClasses.value = data.upcomingClasses;
      recentFeedbacks.value = data.recentFeedbacks;
      workshopProposals.value = data.workshopProposals;
    }
  } catch (error) {
    console.error("Lỗi khi tải dữ liệu dashboard:", error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchData();
});

const instructorName = computed(() => authStore.user?.fullName || 'Giảng viên');
</script>

<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans" v-loading="loading">
    
    <div class="bg-gradient-to-r from-blue-600 to-indigo-700 rounded-2xl p-8 text-white shadow-lg shadow-blue-200 mb-6 relative overflow-hidden">
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-white opacity-10 rounded-full blur-2xl"></div>
      <div class="absolute bottom-0 right-20 w-32 h-32 bg-indigo-400 opacity-20 rounded-full blur-xl"></div>
      
      <div class="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 class="text-2xl md:text-3xl font-extrabold mb-2">Chào {{ instructorName }}, chúc bạn một ngày tốt lành! 👋</h1>
          <p class="text-blue-100 font-medium">Hôm nay bạn có <span class="text-white font-bold bg-white/20 px-2 py-0.5 rounded">{{ upcomingClasses.length }}</span> ca giảng dạy đang chờ.</p>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-6">
      <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center shrink-0">
          <BookOpen class="w-6 h-6" />
        </div>
        <div>
          <p class="text-xs font-bold text-gray-400 uppercase tracking-wide">Tổng Lớp Tham Gia</p>
          <h3 class="text-2xl font-extrabold text-gray-800">{{ stats.totalClasses }}</h3>
        </div>
      </div>

      <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0">
          <Users class="w-6 h-6" />
        </div>
        <div>
          <p class="text-xs font-bold text-gray-400 uppercase tracking-wide">Học Viên Đang Kèm</p>
          <h3 class="text-2xl font-extrabold text-gray-800">{{ stats.activeStudents }}</h3>
        </div>
      </div>

      <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-amber-50 text-amber-500 flex items-center justify-center shrink-0">
          <Star class="w-6 h-6" />
        </div>
        <div>
          <p class="text-xs font-bold text-gray-400 uppercase tracking-wide">Điểm Đánh Giá TB</p>
          <div class="flex items-end gap-1.5">
            <h3 class="text-2xl font-extrabold text-gray-800">{{ stats.avgRating }}</h3>
            <span class="text-sm font-semibold text-gray-400 mb-1">/ 5.0</span>
          </div>
        </div>
      </div>

      <div class="bg-white p-5 rounded-2xl shadow-sm border border-gray-100 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-purple-50 text-purple-600 flex items-center justify-center shrink-0">
          <Award class="w-6 h-6" />
        </div>
        <div>
          <p class="text-xs font-bold text-gray-400 uppercase tracking-wide">Điểm Uy Tín (KPI)</p>
          <h3 class="text-2xl font-extrabold text-gray-800">{{ stats.kpiPoints }}<span class="text-sm font-semibold text-gray-400 ml-1">pt</span></h3>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-3 gap-6">
      
      <div class="xl:col-span-2 bg-white rounded-2xl shadow-sm border border-gray-100 p-6 flex flex-col">
        <div class="flex justify-between items-center mb-6">
          <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2">
            <Calendar class="w-5 h-5 text-indigo-600" /> Lịch Giảng Dạy Sắp Tới
          </h2>
        </div>

        <div class="space-y-4 flex-1">
          <div v-if="upcomingClasses.length === 0" class="h-full flex flex-col items-center justify-center text-gray-400 py-10">
            <Calendar class="w-12 h-12 mb-2 opacity-20" />
            <p>Tuyệt vời! Bạn không có lịch dạy nào sắp tới.</p>
          </div>

          <div v-for="item in upcomingClasses" :key="item.id" 
               class="flex items-center gap-4 p-4 rounded-xl border border-gray-100 hover:border-blue-200 hover:bg-blue-50/30 transition cursor-pointer group">
            <div class="bg-indigo-50 text-indigo-700 font-bold p-3 rounded-xl text-center min-w-[90px] group-hover:bg-indigo-600 group-hover:text-white transition">
              <span class="block text-xs uppercase opacity-80 mb-0.5">{{ item.date }}</span>
              <span class="block text-sm">{{ item.time }}</span>
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex items-center gap-2 mb-1">
                <span class="px-2 py-0.5 text-[10px] font-bold rounded uppercase tracking-wider bg-emerald-100 text-emerald-700">{{ item.type }}</span>
              </div>
              <h3 class="font-bold text-gray-800 truncate text-base group-hover:text-indigo-700 transition">{{ item.title }}</h3>
            </div>
            <div class="hidden sm:block">
              <span class="px-3 py-1 rounded-full text-xs font-semibold bg-gray-100 text-gray-600 flex items-center gap-1.5">
                <span class="w-1.5 h-1.5 rounded-full bg-blue-500"></span> {{ item.status }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div class="space-y-6">
        
        <div class="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
          <div class="flex justify-between items-center mb-5">
            <h2 class="text-base font-bold text-gray-800 flex items-center gap-2">
              <FileText class="w-5 h-5 text-purple-600" /> Đề xuất Workshop mới
            </h2>
          </div>
          <div class="space-y-3">
            <div v-if="workshopProposals.length === 0" class="text-sm text-gray-400 text-center py-2">Chưa có đề xuất nào.</div>
            <div v-for="prop in workshopProposals" :key="prop.id" class="flex justify-between items-center p-3 rounded-lg bg-gray-50 border border-gray-100">
              <span class="text-sm font-semibold text-gray-700 truncate pr-2">{{ prop.title }}</span>
              <span class="px-2 py-1 rounded text-[10px] font-bold uppercase shrink-0"
                    :class="prop.status === 'approved' ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'">
                {{ prop.label }}
              </span>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
          <div class="flex justify-between items-center mb-5">
            <h2 class="text-base font-bold text-gray-800 flex items-center gap-2">
              <MessageSquare class="w-5 h-5 text-emerald-600" /> Feedback mới nhất
            </h2>
          </div>
          <div class="space-y-4">
            <div v-if="recentFeedbacks.length === 0" class="text-sm text-gray-400 text-center py-2">Chưa có đánh giá nào.</div>
            <div v-for="(fb, index) in recentFeedbacks" :key="index" class="border-b border-gray-50 pb-4 last:border-0 last:pb-0">
              <div class="flex justify-between items-start mb-1">
                <span class="text-sm font-bold text-gray-800">{{ fb.studentName }}</span>
                <div class="flex items-center gap-1 bg-amber-50 px-1.5 py-0.5 rounded">
                  <Star class="w-3 h-3 text-amber-500 fill-amber-500" />
                  <span class="text-xs font-bold text-amber-600">{{ fb.rating }}</span>
                </div>
              </div>
              <p class="text-[10px] font-semibold text-indigo-500 uppercase tracking-wider mb-2">{{ fb.courseTitle }}</p>
              <p class="text-xs text-gray-600 italic line-clamp-2 bg-gray-50 p-2 rounded-lg">"{{ fb.comment }}"</p>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
</style>