// frontend/src/modules/enrollment/pages/DetailCoachingGroup.vue
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { useCoachingGroupStore } from '../../coaching_group/stores/coaching_group.store';
import { 
  Video, Calendar, User, ChevronLeft, Clock, 
  Loader2, CheckCircle2, PlayCircle, FileSignature, Map, AlertCircle, Sparkles, Search
} from 'lucide-vue-next';
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();
const coachingStore = useCoachingGroupStore();

const classId = Number(route.params.id);
// Ép kiểu chấp nhận cả string (id của placeholder) và number (id thật)
const isJoining = ref<number | string | null>(null);

onMounted(async () => {
  if (!classId) return;
  await store.fetchClassDetail(classId);
  await coachingStore.fetchJourneyStatus();
});

// Xử lý Lộ trình Học tập
const journeyTimeline = computed(() => {
  const currentClass = store.currentClass as any; // Ép kiểu any để tránh lỗi thiếu property
  if (!currentClass?.basicInfo) return [];

  const now = new Date();
  const schedules = currentClass.schedules || [];
  const jStatus = coachingStore.journeyStatus;
  
  let totalSessions = jStatus?.totalSessions || schedules.length; 
  if (totalSessions < schedules.length) totalSessions = schedules.length;

  const timeline: any[] = [];

  // LƯỢT 1: Buổi học ĐÃ ĐƯỢC CHỐT
  schedules.forEach((session: any) => {
    const startTime = new Date(session.startTime);
    const endTime = new Date(session.endTime);
    
    let status = 'locked';
    if (session.isCompleted || session.recapStatus === 'SENT' || now > endTime) {
      status = 'completed';
    } else if (now >= startTime && now <= endTime) {
      status = 'happening';
    } else if (now < startTime) {
      status = 'upcoming';
    }
    
    timeline.push({ 
      ...session, 
      isPlaceholder: false,
      computedStatus: status, 
      startTime, 
      endTime 
    });
  });

  // LƯỢT 2: Buổi học "TƯƠNG LAI" (Placeholder)
  const currentSessionCount = timeline.length;
  if (currentSessionCount < totalSessions) {
    for (let i = currentSessionCount + 1; i <= totalSessions; i++) {
      let status = 'locked';
      let title = `Đang đợi xếp lớp - Buổi ${i}`;
      let description = 'Hệ thống AI sẽ tự động ghép lớp cho bạn sau khi hoàn thành các yêu cầu của buổi trước.';

      if (jStatus && jStatus.currentStage === 'PENDING_SURVEY' && i === currentSessionCount + 1) {
         status = 'pending_survey';
         title = 'Cần làm khảo sát định kỳ';
         description = 'Bạn cần hoàn thành bài Đánh giá trước khi hệ thống có thể sắp xếp buổi học này.';
      } 
      else if (jStatus && jStatus.currentStage === 'WAITING_POOL' && i === currentSessionCount + 1) {
         status = 'waiting_pool';
         title = 'AI Đang tìm kiếm lớp phù hợp';
         description = 'Hệ thống đang rà soát các học viên có cùng tiến độ và lịch rảnh tương tự để tạo lớp mới.';
      }

      // Thêm các trường Dummy để vượt qua bài kiểm tra Type của TypeScript
      timeline.push({
         id: `placeholder-${i}`,
         title: title,
         description: description,
         isPlaceholder: true,
         computedStatus: status,
         startTime: new Date(0), // Dummy data
         endTime: new Date(0),   // Dummy data
         recapStatus: null,      // Dummy data
         recordingUrl: null      // Dummy data
      });
    }
  }

  return timeline.sort((a, b) => {
    if (!a.isPlaceholder && !b.isPlaceholder) return a.startTime.getTime() - b.startTime.getTime();
    if (!a.isPlaceholder && b.isPlaceholder) return -1;
    if (a.isPlaceholder && !b.isPlaceholder) return 1;
    return 0;
  });
});

const progressPercentage = computed(() => {
  if (journeyTimeline.value.length === 0) return 0;
  const completedCount = journeyTimeline.value.filter((s: any) => s.computedStatus === 'completed').length;
  return Math.round((completedCount / journeyTimeline.value.length) * 100);
});

const handleJoinMeet = async (scheduleId: number | string) => {
  // Chặn trường hợp click nhầm vào buổi Placeholder
  if (typeof scheduleId === 'string') return; 

  isJoining.value = scheduleId;
  try {
    const res: any = await request.post(`/classes/${classId}/join`);
    
    // Tương thích với cả Axios gốc (res.data.result) và Axios đã qua Interceptor (res.result)
    const dataObj = res.data || res; 
    const meetingUrl = dataObj?.result?.joinInfo?.meetingUrl;
    
    if (meetingUrl) {
      ElMessage.success('Đang mở không gian lớp học...');
      // Mở link trong tab mới
      const newWindow = window.open(meetingUrl, '_blank');
      
      // Xử lý chống lỗi trình duyệt chặn Popup (Popup Blocker)
      if (!newWindow || newWindow.closed || typeof newWindow.closed === 'undefined') {
          // Nếu bị chặn, chuyển hướng trực tiếp ở tab hiện tại luôn
          window.location.href = meetingUrl;
      }
    } else {
      ElMessage.warning('Giảng viên chưa mở phòng họp, vui lòng thử lại sau.');
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || error.message || 'Không thể tham gia buổi học lúc này.');
  } finally {
    isJoining.value = null;
  }
};

const handleDoSurvey = () => {
  router.push({ name: 'SurveySubmit' });
};

const formatDate = (dateObj: Date) => {
  if (!dateObj || isNaN(dateObj.getTime()) || dateObj.getTime() === 0) return '';
  return new Intl.DateTimeFormat('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric' }).format(dateObj);
};

const formatTimeOnly = (dateObj: Date) => {
  if (!dateObj || isNaN(dateObj.getTime()) || dateObj.getTime() === 0) return '';
  return `${dateObj.getHours().toString().padStart(2, '0')}:${dateObj.getMinutes().toString().padStart(2, '0')}`;
};
</script>

<template>
  <div class="min-h-screen bg-slate-50 pb-20">
    <div v-if="store.isLoading" class="flex items-center justify-center h-screen">
      <Loader2 class="w-12 h-12 animate-spin text-indigo-600" />
    </div>

    <div v-else-if="store.currentClass?.basicInfo">
      <!-- HEADER PHONG CÁCH COACHING VIP -->
      <div class="bg-gradient-to-r from-indigo-900 via-indigo-800 to-purple-900 text-white shadow-lg sticky top-0 z-20">
        <div class="container mx-auto px-4 py-6 max-w-5xl">
          <button @click="router.push({ name: 'MyLearning' })" class="flex items-center text-sm text-indigo-200 hover:text-white mb-6 transition">
            <ChevronLeft class="w-4 h-4 mr-1" /> Quay lại Lộ trình của tôi
          </button>

          <div class="flex flex-col md:flex-row justify-between items-start md:items-end gap-6">
            <div>
              <div class="flex items-center gap-2 mb-3">
                 <span class="px-2.5 py-1 rounded-md text-[10px] font-black uppercase tracking-wider bg-gradient-to-r from-amber-400 to-orange-500 text-white shadow-sm">
                   Coaching Group
                 </span>
                 <span class="px-2.5 py-1 rounded-md text-[10px] font-bold uppercase bg-white/20 backdrop-blur-sm text-indigo-50 border border-white/10">
                   Lớp hiện tại: #{{ classId }}
                 </span>
              </div>
              
              <h1 class="text-2xl md:text-4xl font-extrabold leading-tight mb-2">
                {{ coachingStore.journeyStatus?.pathwayName || store.currentClass.basicInfo.title }}
              </h1>
              
              <p class="text-indigo-200 flex items-center gap-2 text-sm md:text-base">
                <User class="w-4 h-4" /> Mentor hiện tại: <strong>{{ store.currentClass.basicInfo.instructorName || 'Chưa cập nhật' }}</strong>
              </p>
            </div>

            <!-- TIẾN ĐỘ LỚP HỌC -->
            <div class="bg-white/10 backdrop-blur-md border border-white/20 rounded-2xl p-4 w-full md:w-64 shrink-0">
              <div class="flex justify-between items-end mb-2">
                <span class="text-xs font-bold text-indigo-200 uppercase">Tiến độ Lộ trình</span>
                <span class="text-xl font-black">{{ progressPercentage }}%</span>
              </div>
              <div class="w-full bg-black/20 rounded-full h-2.5">
                <div class="bg-gradient-to-r from-amber-400 to-emerald-400 h-2.5 rounded-full transition-all duration-1000" :style="`width: ${progressPercentage}%`"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- MAIN CONTENT: TIMELINE HÀNH TRÌNH -->
      <div class="container mx-auto px-4 py-8 max-w-5xl">
        <h3 class="font-bold text-gray-800 text-xl mb-6 flex items-center gap-2">
          <Map class="w-6 h-6 text-indigo-600" />
          Bản đồ Hành trình Coaching
        </h3>

        <div v-if="journeyTimeline.length > 0" class="space-y-6 relative before:absolute before:inset-0 before:ml-[4.5rem] before:-translate-x-px md:before:mx-auto md:before:translate-x-0 before:h-full before:w-0.5 before:bg-gradient-to-b before:from-transparent before:via-indigo-200 before:to-transparent">
          
          <div 
            v-for="(session, index) in journeyTimeline" 
            :key="session.id"
            class="relative flex items-center justify-between md:justify-normal md:odd:flex-row-reverse group is-active"
          >
            <!-- Timeline Node -->
            <div class="flex items-center justify-center w-10 h-10 rounded-full border-4 border-slate-50 shrink-0 md:order-1 md:group-odd:-translate-x-1/2 md:group-even:translate-x-1/2 shadow-sm z-10"
                 :class="{
                   'bg-emerald-500': session.computedStatus === 'completed',
                   'bg-indigo-600 ring-4 ring-indigo-200 animate-pulse': session.computedStatus === 'happening',
                   'bg-amber-400': session.computedStatus === 'upcoming',
                   'bg-red-500': session.computedStatus === 'pending_survey',
                   'bg-blue-400 animate-bounce': session.computedStatus === 'waiting_pool',
                   'bg-slate-300': session.computedStatus === 'locked'
                 }">
               <CheckCircle2 v-if="session.computedStatus === 'completed'" class="w-5 h-5 text-white" />
               <FileSignature v-else-if="session.computedStatus === 'pending_survey'" class="w-5 h-5 text-white" />
               <Search v-else-if="session.computedStatus === 'waiting_pool'" class="w-5 h-5 text-white" />
               <span v-else class="text-white font-bold text-sm">{{ index + 1 }}</span>
            </div>

            <!-- Card Nội Dung -->
            <div class="w-[calc(100%-4rem)] md:w-[calc(50%-2.5rem)] p-4 rounded-2xl border bg-white shadow-sm transition-all hover:shadow-md"
                 :class="{
                   'border-emerald-200 opacity-80': session.computedStatus === 'completed',
                   'border-indigo-400 ring-1 ring-indigo-400': session.computedStatus === 'happening',
                   'border-amber-200': session.computedStatus === 'upcoming',
                   'border-red-300 bg-red-50/30': session.computedStatus === 'pending_survey',
                   'border-blue-300 bg-blue-50/30': session.computedStatus === 'waiting_pool',
                   'border-slate-200 opacity-50': session.computedStatus === 'locked'
                 }">
              
              <!-- Tag Trạng Thái -->
              <div class="mb-3">
                 <span class="text-[10px] font-bold px-2 py-0.5 rounded-full uppercase tracking-wide border"
                       :class="{
                         'bg-emerald-50 text-emerald-700 border-emerald-200': session.computedStatus === 'completed',
                         'bg-indigo-50 text-indigo-700 border-indigo-200': session.computedStatus === 'happening',
                         'bg-amber-50 text-amber-700 border-amber-200': session.computedStatus === 'upcoming',
                         'bg-red-50 text-red-700 border-red-200': session.computedStatus === 'pending_survey',
                         'bg-blue-50 text-blue-700 border-blue-200': session.computedStatus === 'waiting_pool',
                         'bg-slate-100 text-slate-500 border-slate-200': session.computedStatus === 'locked'
                       }">
                    {{ 
                      session.computedStatus === 'happening' ? 'Đang diễn ra' : 
                      session.computedStatus === 'completed' ? 'Đã kết thúc' : 
                      session.computedStatus === 'upcoming' ? 'Sắp diễn ra' :
                      session.computedStatus === 'pending_survey' ? 'Cần làm khảo sát' :
                      session.computedStatus === 'waiting_pool' ? 'Đang ghép lớp' : 'Chưa mở khóa'
                    }}
                 </span>
              </div>

              <!-- Tiêu đề Buổi -->
              <h4 class="font-bold text-gray-900 text-lg leading-tight mb-2">
                {{ session.title }}
              </h4>

              <!-- Thông tin Thời gian -->
              <div v-if="!session.isPlaceholder" class="space-y-1.5 mb-4">
                 <p class="text-sm text-gray-600 flex items-center gap-2">
                    <Calendar class="w-4 h-4 text-gray-400"/> {{ formatDate(session.startTime) }}
                 </p>
                 <p class="text-sm text-gray-600 flex items-center gap-2">
                    <Clock class="w-4 h-4 text-gray-400"/> {{ formatTimeOnly(session.startTime) }} - {{ formatTimeOnly(session.endTime) }}
                 </p>
              </div>

              <!-- Mô tả cho Placeholder -->
              <p v-else class="text-sm text-gray-500 mb-4 leading-relaxed">
                 {{ session.description }}
              </p>

              <!-- Khu vực Action -->
              <div class="border-t border-gray-100 pt-4 mt-2">
                <button 
                  v-if="['happening', 'upcoming'].includes(session.computedStatus)"
                  @click="handleJoinMeet(session.id)"
                  :disabled="isJoining === session.id"
                  class="w-full py-2 rounded-xl font-bold flex items-center justify-center gap-2 transition-all text-sm"
                  :class="session.computedStatus === 'happening' 
                    ? 'bg-indigo-600 text-white shadow-md hover:bg-indigo-700' 
                    : 'bg-indigo-50 text-indigo-700 hover:bg-indigo-100'"
                >
                  <Loader2 v-if="isJoining === session.id" class="w-4 h-4 animate-spin" />
                  <Video v-else class="w-4 h-4" />
                  <span>Vào lớp (Google Meet)</span>
                </button>

                <a 
                  v-if="session.computedStatus === 'completed' && session.recapStatus === 'SENT' && session.recordingUrl"
                  :href="session.recordingUrl"
                  target="_blank"
                  class="w-full py-2 rounded-xl font-bold flex items-center justify-center gap-2 bg-slate-50 text-slate-700 hover:bg-slate-100 transition-all text-sm border border-slate-200"
                >
                  <PlayCircle class="w-4 h-4 text-emerald-600" />
                  <span>Xem lại Video (Recap)</span>
                </a>

                <button 
                  v-if="session.computedStatus === 'pending_survey'"
                  @click="handleDoSurvey"
                  class="w-full py-2 rounded-xl font-bold flex items-center justify-center gap-2 bg-gradient-to-r from-red-500 to-orange-500 text-white shadow-md hover:shadow-lg transition-all text-sm animate-pulse"
                >
                  <FileSignature class="w-4 h-4" />
                  <span>Bắt đầu làm Khảo sát</span>
                </button>

                <div v-if="session.computedStatus === 'waiting_pool'" class="flex items-center gap-2 text-blue-600 text-sm font-medium justify-center">
                   <Sparkles class="w-4 h-4" /> Hệ thống đang làm việc...
                </div>

                <div v-if="session.computedStatus === 'completed' && (!session.recordingUrl || session.recapStatus !== 'SENT')" class="text-center text-sm font-medium text-emerald-600 flex items-center justify-center gap-1.5 bg-emerald-50 py-2 rounded-xl">
                   <CheckCircle2 class="w-4 h-4" /> Đã lưu trữ
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="text-center py-20 bg-white rounded-2xl border border-gray-200 shadow-sm">
          <AlertCircle class="w-12 h-12 text-gray-300 mx-auto mb-4" />
          <h3 class="text-gray-900 font-bold text-lg">Không tìm thấy Lộ trình</h3>
          <p class="text-gray-500 text-sm mt-1">Dữ liệu lộ trình đang được cập nhật.</p>
        </div>

      </div>
    </div>
  </div>
</template>