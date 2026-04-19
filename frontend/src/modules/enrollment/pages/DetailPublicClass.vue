<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { Video, Calendar, User, ChevronLeft, Clock, Loader2, Info } from 'lucide-vue-next';
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const classId = Number(route.params.id);
const isJoining = ref(false);

// Vì Public Class chỉ có 1 buổi duy nhất, ta lấy luôn phần tử đầu tiên của mảng schedules
const singleSession = computed(() => {
  const schedules = store.currentClass?.schedules || [];
  if (schedules.length === 0) return null;
  
  const session = schedules[0];
  if (!session) return null;
  const startTime = new Date(session.startTime);
  const endTime = new Date(session.endTime);
  const now = new Date();
  
  let status = 'locked';
  if (now > endTime) status = 'completed';
  else if (now >= startTime && now <= endTime) status = 'happening';
  else if (now < startTime) status = 'upcoming';
  
  return { ...session, computedStatus: status, startTime, endTime };
});

onMounted(async () => {
  if (!classId) return;
  await store.fetchClassDetail(classId);
});

const handleJoinMeet = async () => {
  isJoining.value = true;
  try {
    const res = await request.post(`/classes/${classId}/join`);
    const meetingUrl = res.data?.result?.joinInfo?.meetingUrl;
    
    if (meetingUrl) {
      window.open(meetingUrl, '_blank');
    } else {
      ElMessage.warning('Giảng viên chưa mở phòng họp, vui lòng thử lại sau.');
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Không thể tham gia lớp học lúc này.');
  } finally {
    isJoining.value = false;
  }
};

const formatDate = (dateObj: Date) => {
  if (!dateObj || isNaN(dateObj.getTime())) return '';
  return `${dateObj.getDate().toString().padStart(2, '0')}/${(dateObj.getMonth() + 1).toString().padStart(2, '0')}/${dateObj.getFullYear()}`;
};

const formatTimeOnly = (dateObj: Date) => {
  if (!dateObj || isNaN(dateObj.getTime())) return '';
  return `${dateObj.getHours().toString().padStart(2, '0')}:${dateObj.getMinutes().toString().padStart(2, '0')}`;
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20">
    <div v-if="store.isLoading" class="flex items-center justify-center h-screen">
      <Loader2 class="w-12 h-12 animate-spin text-primary" />
    </div>

    <div v-else-if="store.currentClass?.basicInfo">
      <div class="bg-white border-b border-gray-200 shadow-sm sticky top-0 z-20">
        <div class="container mx-auto px-4 py-4 max-w-5xl">
          <button @click="router.push({ name: 'MyLearning' })" class="flex items-center text-sm text-gray-500 hover:text-primary mb-4 transition">
            <ChevronLeft class="w-4 h-4 mr-1" /> Quay lại danh sách lớp
          </button>

          <div class="flex items-center gap-2 mb-2">
             <span class="px-2 py-0.5 rounded text-[10px] font-bold uppercase bg-blue-100 text-blue-700">Class #{{ classId }}</span>
             <span class="px-2 py-0.5 rounded text-[10px] font-bold uppercase bg-indigo-100 text-indigo-700">
                Lớp Đại Trà (Public)
             </span>
          </div>
          
          <h1 class="text-2xl md:text-3xl font-bold text-gray-900 leading-tight">
            {{ store.currentClass.basicInfo.title }}
          </h1>
          
          <div class="flex items-center gap-4 mt-3 text-sm text-gray-600">
            <span class="flex items-center gap-1.5 bg-gray-100 px-3 py-1.5 rounded-lg font-medium">
              <User class="w-4 h-4 text-gray-500" /> GV: {{ store.currentClass.basicInfo.instructorName || 'Đang cập nhật' }}
            </span>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-8 max-w-5xl">
        <div v-if="singleSession" class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden">
          
          <div 
            class="p-4 border-b flex items-center justify-between"
            :class="{
              'bg-blue-50 border-blue-100': singleSession.computedStatus === 'happening' || singleSession.computedStatus === 'upcoming',
              'bg-gray-50 border-gray-200': singleSession.computedStatus === 'completed'
            }"
          >
            <div class="flex items-center gap-2">
              <Info class="w-5 h-5" :class="singleSession.computedStatus === 'completed' ? 'text-gray-400' : 'text-blue-600'" />
              <span class="font-bold text-sm uppercase tracking-wide" :class="singleSession.computedStatus === 'completed' ? 'text-gray-500' : 'text-blue-800'">
                Thông tin buổi học
              </span>
            </div>
            <span 
              class="text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wide border"
              :class="{
                'bg-green-100 text-green-700 border-green-200': singleSession.computedStatus === 'completed',
                'bg-blue-100 text-blue-700 border-blue-200 animate-pulse-slow': singleSession.computedStatus === 'happening',
                'bg-yellow-100 text-yellow-700 border-yellow-200': singleSession.computedStatus === 'upcoming'
              }"
            >
              {{ singleSession.computedStatus === 'happening' ? 'Đang diễn ra' : (singleSession.computedStatus === 'completed' ? 'Đã kết thúc' : 'Sắp diễn ra') }}
            </span>
          </div>

          <div class="p-6 md:p-8 flex flex-col md:flex-row items-center justify-between gap-8">
            <div class="flex-1 w-full grid grid-cols-1 md:grid-cols-2 gap-6">
              <div class="flex gap-4 items-start">
                <div class="w-12 h-12 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center shrink-0">
                  <Calendar class="w-6 h-6" />
                </div>
                <div>
                  <p class="text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Ngày diễn ra</p>
                  <p class="text-lg font-bold text-gray-900">{{ formatDate(singleSession.startTime) }}</p>
                </div>
              </div>
              
              <div class="flex gap-4 items-start">
                <div class="w-12 h-12 rounded-xl bg-orange-50 text-orange-600 flex items-center justify-center shrink-0">
                  <Clock class="w-6 h-6" />
                </div>
                <div>
                  <p class="text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Thời gian</p>
                  <p class="text-lg font-bold text-gray-900">
                    {{ formatTimeOnly(singleSession.startTime) }} - {{ formatTimeOnly(singleSession.endTime) }}
                  </p>
                </div>
              </div>
            </div>

            <div class="w-full md:w-auto shrink-0 border-t md:border-t-0 md:border-l border-gray-100 pt-6 md:pt-0 md:pl-8 text-center">
              <button 
                @click="handleJoinMeet"
                :disabled="isJoining || singleSession.computedStatus === 'completed'"
                class="w-full md:w-auto px-8 py-4 rounded-xl font-bold shadow-lg flex items-center justify-center gap-2 transition-all transform hover:scale-105 active:scale-95 text-lg"
                :class="singleSession.computedStatus === 'completed' 
                  ? 'bg-gray-200 text-gray-500 cursor-not-allowed shadow-none' 
                  : 'bg-primary text-white shadow-primary/30 hover:bg-primary-600 animate-pulse-slow disabled:opacity-50 disabled:cursor-not-allowed'"
              >
                <Loader2 v-if="isJoining" class="w-6 h-6 animate-spin" />
                <Video v-else class="w-6 h-6" />
                <span>{{ singleSession.computedStatus === 'completed' ? 'Buổi học đã kết thúc' : 'Vào lớp (Google Meet)' }}</span>
              </button>
              <p v-if="singleSession.computedStatus !== 'completed'" class="text-xs text-gray-400 mt-3">
                *Link sẽ khả dụng trước 15 phút.
              </p>
            </div>
          </div>
        </div>
        
        <div v-else class="text-center py-20 bg-white rounded-2xl border border-gray-200 shadow-sm">
          <Calendar class="w-12 h-12 text-gray-300 mx-auto mb-4" />
          <h3 class="text-gray-900 font-bold text-lg">Chưa có lịch khai giảng</h3>
          <p class="text-gray-500 text-sm mt-1">Giảng viên đang cập nhật thời gian diễn ra buổi học.</p>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-pulse-slow {
  animation: pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
</style>