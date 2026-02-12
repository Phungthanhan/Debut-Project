
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useEnrollmentStore } from '../store';
import { 
  Video, FileText, Calendar, User, MessageSquare, 
  ChevronLeft, Clock, ExternalLink, Lock, CheckCircle, AlertCircle 
} from 'lucide-vue-next';

const route = useRoute();
const router = useRouter();
const store = useEnrollmentStore();

const classId = Number(route.params.id);
const activeTab = ref<'timeline' | 'materials' | 'forum'>('timeline');

// Tính toán trạng thái các buổi học (Giả lập logic nếu Backend chưa trả status)
const enrichedSchedules = computed(() => {
  const schedules = store.currentClass?.schedules || [];
  const now = new Date();
  
  return schedules.map(s => {
    const startTime = new Date(s.start_time);
    const endTime = new Date(s.end_time);
    
    let status = 'locked';
    if (now > endTime) status = 'completed';
    else if (now >= startTime && now <= endTime) status = 'happening'; // Đang diễn ra
    else if (now < startTime) status = 'upcoming';
    
    return { ...s, computedStatus: status };
  });
});

onMounted(async () => {
  if (!classId) return;
  
  // Gọi song song 2 API để load nhanh hơn
  await Promise.all([
    store.fetchClassDetail(classId), // Lấy lịch, tên lớp
    store.fetchJoinInfo(classId)     // Lấy link meet, tài liệu
  ]);
});

const handleJoinMeet = () => {
  store.openMeeting();
};

const formatTime = (isoStr: string) => {
  if (!isoStr) return '';
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')} ${d.getDate()}/${d.getMonth() + 1}`;
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 pb-20">
    
    <div v-if="store.isLoading" class="flex items-center justify-center h-screen">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
    </div>

    <div v-else>
      <div class="bg-white border-b border-gray-200 shadow-sm sticky top-0 z-10">
        <div class="container mx-auto px-4 py-4">
          <button @click="router.push({ name: 'MyLearning' })" class="flex items-center text-sm text-gray-500 hover:text-primary mb-3 transition">
            <ChevronLeft class="w-4 h-4 mr-1" /> Quay lại danh sách lớp
          </button>

          <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <h1 class="text-2xl font-bold text-gray-900 leading-tight">
                {{ store.currentClass?.title || 'Đang tải thông tin...' }}
              </h1>
              <div class="flex items-center gap-4 mt-2 text-sm text-gray-600">
                <span class="flex items-center gap-1 bg-gray-100 px-2 py-1 rounded-md">
                  <User class="w-4 h-4" /> GV: {{ store.currentClass?.instructor_name }}
                </span>
                <span v-if="store.currentJoinInfo?.status" class="flex items-center gap-1 bg-green-100 text-green-700 px-2 py-1 rounded-md font-medium capitalize">
                  <CheckCircle class="w-4 h-4" /> {{ store.currentJoinInfo.status }}
                </span>
              </div>
            </div>
            
            <button 
              @click="handleJoinMeet"
              :disabled="!store.currentJoinInfo?.join_info?.meeting_url"
              class="w-full md:w-auto px-6 py-3 rounded-xl font-bold shadow-lg flex items-center justify-center gap-2 transition-all transform hover:scale-105 active:scale-95"
              :class="store.currentJoinInfo?.join_info?.meeting_url 
                ? 'bg-primary text-white shadow-primary/30 hover:bg-primary-600 animate-pulse-slow' 
                : 'bg-gray-200 text-gray-400 cursor-not-allowed'"
            >
              <Video class="w-5 h-5" />
              <span>
                {{ store.currentJoinInfo?.join_info?.meeting_url ? 'Vào Google Meet Ngay' : 'Chưa có link phòng' }}
              </span>
            </button>
          </div>

          <div class="flex items-center gap-8 mt-6">
            <button 
              v-for="tab in ['timeline', 'materials', 'forum']" 
              :key="tab"
              @click="activeTab = tab as any"
              class="pb-3 border-b-2 font-medium text-sm transition-colors flex items-center gap-2 capitalize"
              :class="activeTab === tab ? 'text-primary border-primary' : 'text-gray-500 border-transparent hover:text-gray-700'"
            >
              <Calendar v-if="tab==='timeline'" class="w-4 h-4" />
              <FileText v-if="tab==='materials'" class="w-4 h-4" />
              <MessageSquare v-if="tab==='forum'" class="w-4 h-4" />
              {{ tab === 'timeline' ? 'Lộ trình học' : (tab === 'materials' ? 'Tài liệu' : 'Thảo luận') }}
            </button>
          </div>
        </div>
      </div>

      <div class="container mx-auto px-4 py-8">
        
        <div v-if="activeTab === 'timeline'" class="max-w-3xl mx-auto">
          <div v-if="store.currentJoinInfo?.join_info?.session_title" class="mb-6 p-4 bg-blue-50 border border-blue-100 rounded-xl flex items-start gap-3">
             <AlertCircle class="w-5 h-5 text-blue-600 shrink-0 mt-0.5" />
             <div>
               <h4 class="font-bold text-blue-800">Buổi học sắp tới</h4>
               <p class="text-blue-600 text-sm">{{ store.currentJoinInfo.join_info.session_title }}</p>
             </div>
          </div>

          <div class="space-y-4 relative">
            <div class="absolute left-8 top-4 bottom-4 w-0.5 bg-gray-200 z-0"></div>

            <div 
              v-for="(session, idx) in enrichedSchedules" 
              :key="session.id"
              class="relative z-10 bg-white p-5 rounded-xl border border-gray-200 shadow-sm flex gap-4 transition hover:shadow-md"
              :class="{'opacity-70': session.computedStatus === 'locked'}"
            >
              <div 
                class="flex flex-col items-center justify-center w-16 h-16 rounded-lg shrink-0 border"
                :class="{
                  'bg-green-100 text-green-700 border-green-200': session.computedStatus === 'completed',
                  'bg-blue-600 text-white border-blue-600 shadow-lg shadow-blue-200': session.computedStatus === 'happening' || session.computedStatus === 'upcoming',
                  'bg-gray-100 text-gray-400 border-gray-200': session.computedStatus === 'locked'
                }"
              >
                <span class="text-[10px] font-bold uppercase">Buổi</span>
                <span class="text-xl font-bold">{{ idx + 1 }}</span>
              </div>

              <div class="flex-1">
                <div class="flex flex-col md:flex-row md:justify-between md:items-start gap-2">
                  <h3 class="font-bold text-gray-900 text-lg">{{ session.content || `Buổi học số ${idx+1}` }}</h3>
                  
                  <span 
                    class="self-start text-[10px] font-bold px-2 py-1 rounded uppercase tracking-wide"
                    :class="{
                      'bg-green-100 text-green-700': session.computedStatus === 'completed',
                      'bg-blue-100 text-blue-700': session.computedStatus === 'happening',
                      'bg-yellow-100 text-yellow-700': session.computedStatus === 'upcoming',
                      'bg-gray-100 text-gray-500': session.computedStatus === 'locked'
                    }"
                  >
                    {{ session.computedStatus === 'happening' ? 'Đang diễn ra' : session.computedStatus }}
                  </span>
                </div>
                
                <div class="text-sm text-gray-500 mt-2 flex flex-wrap items-center gap-4">
                  <span class="flex items-center gap-1.5"><Calendar class="w-4 h-4" /> {{ formatTime(session.start_time) }}</span>
                  <span class="flex items-center gap-1.5"><Clock class="w-4 h-4" /> 90 phút</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else-if="activeTab === 'materials'">
          <div v-if="store.currentJoinInfo?.materials?.length" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <a 
              v-for="(item, index) in store.currentJoinInfo.materials" 
              :key="index"
              :href="item.url"
              target="_blank"
              class="bg-white p-5 rounded-xl border border-gray-200 hover:border-primary/50 hover:shadow-lg transition group cursor-pointer"
            >
              <div class="flex items-start justify-between mb-4">
                <div class="p-3 rounded-lg"
                  :class="{
                    'bg-red-50 text-red-600': item.type === 'pdf',
                    'bg-blue-50 text-blue-600': item.type === 'video',
                    'bg-green-50 text-green-600': item.type === 'drive_folder',
                    'bg-gray-50 text-gray-600': item.type === 'link'
                  }"
                >
                  <FileText v-if="item.type === 'pdf'" class="w-6 h-6" />
                  <Video v-else-if="item.type === 'video'" class="w-6 h-6" />
                  <ExternalLink v-else class="w-6 h-6" />
                </div>
                <ExternalLink class="w-4 h-4 text-gray-400 group-hover:text-primary transition" />
              </div>
              <h3 class="font-bold text-gray-900 mb-1 group-hover:text-primary transition">{{ item.name }}</h3>
              <p class="text-xs text-gray-500 capitalize">{{ item.type.replace('_', ' ') }}</p>
            </a>
          </div>
          
          <div v-else class="text-center py-20 bg-white rounded-xl border border-dashed border-gray-300">
            <FileText class="w-12 h-12 text-gray-300 mx-auto mb-3" />
            <h3 class="text-gray-900 font-medium">Chưa có tài liệu nào</h3>
            <p class="text-gray-500 text-sm">Giảng viên chưa upload tài liệu cho lớp này.</p>
          </div>
        </div>

        <div v-else class="text-center py-24 bg-white rounded-xl border border-gray-100 shadow-sm">
          <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-4">
            <Lock class="w-8 h-8 text-gray-400" />
          </div>
          <h3 class="font-bold text-xl text-gray-800">Tính năng đang phát triển</h3>
          <p class="text-gray-500 mt-2 max-w-md mx-auto">Chúng tôi đang xây dựng khu vực thảo luận để bạn có thể trao đổi trực tiếp với giảng viên và các bạn học khác.</p>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-pulse-slow {
  animation: pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}
@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: .9; }
}
</style>