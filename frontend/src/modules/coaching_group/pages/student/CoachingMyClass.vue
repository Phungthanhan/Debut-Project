<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import CoachingService, { type MyClassResponse } from '../../services/coaching.service';
import { 
  VideoCamera, Document, VideoPlay, Calendar, UserFilled, Trophy 
} from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const loading = ref(false);
const classData = ref<MyClassResponse | null>(null);

const fetchData = async () => {
  loading.value = true;
  try {
    const res = await CoachingService.getMyClassDetails();
    if (res.code === 1000) {
      classData.value = res.result;
    }
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// Format ngày giờ: "19:30 - Thứ 2, 12/03/2026"
const formatTime = (start: string, end: string) => {
  const date = new Date(start);
  const timeStart = date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
  const dateStr = date.toLocaleDateString('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit' });
  return `${timeStart} - ${dateStr}`;
};

// Kiểm tra xem nút "Vào học" có nên sáng không (Trước giờ học 15p và chưa kết thúc)
const canJoin = (session: any) => {
  if (session.status === 'COMPLETED') return false;
  // Logic check thời gian thực tế ở đây nếu cần
  return true; 
};

onMounted(() => {
  fetchData();
});
</script>

<template>
  <div class="min-h-screen bg-slate-50 py-8 px-4">
    <div class="max-w-4xl mx-auto space-y-6">

      <div v-if="loading" class="bg-white p-6 rounded-xl shadow-sm"><el-skeleton :rows="5" animated /></div>

      <div v-else-if="classData">
        
        <div class="bg-gradient-to-r from-indigo-600 to-purple-600 rounded-2xl p-8 text-white shadow-xl">
          <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
            <div>
              <div class="inline-flex items-center gap-2 bg-white/20 px-3 py-1 rounded-full text-xs font-bold mb-3 backdrop-blur-sm">
                <el-icon><Trophy /></el-icon> {{ classData.topic }}
              </div>
              <h1 class="text-3xl font-bold mb-2">{{ classData.className }}</h1>
              <p class="flex items-center gap-2 opacity-90">
                <el-icon><UserFilled /></el-icon> Mentor: <b>{{ classData.mentorName }}</b>
              </p>
            </div>
            
            <div class="bg-white/10 p-4 rounded-xl backdrop-blur-sm text-center min-w-[120px]">
              <p class="text-xs uppercase opacity-70 mb-1">Tiến độ</p>
              <div class="text-3xl font-bold">{{ classData.finishedSessions }}/{{ classData.totalSessions }}</div>
              <p class="text-xs">Buổi học</p>
            </div>
          </div>
        </div>

        <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
          <h3 class="font-bold text-slate-800 text-lg mb-6 flex items-center gap-2">
            <el-icon class="text-indigo-600"><Calendar /></el-icon> Lộ trình học tập
          </h3>

          <el-timeline>
            <el-timeline-item
              v-for="session in classData.sessions"
              :key="session.id"
              :type="session.status === 'COMPLETED' ? 'success' : (session.status === 'IN_PROGRESS' ? 'primary' : '')"
              :hollow="session.status === 'SCHEDULED'"
              :timestamp="formatTime(session.startTime, session.endTime)"
              placement="top"
              size="large"
            >
              <div class="bg-slate-50 p-4 rounded-lg border border-slate-200 hover:shadow-md transition-shadow">
                <div class="flex flex-col md:flex-row justify-between md:items-center gap-4">
                  
                  <div>
                    <h4 class="font-bold text-slate-800">Buổi {{ session.sessionNumber }}</h4>
                    <p class="text-sm text-slate-500 mt-1">
                      <span v-if="session.status === 'COMPLETED'" class="text-green-600 font-medium">Đã hoàn thành</span>
                      <span v-else-if="session.status === 'IN_PROGRESS'" class="text-blue-600 font-medium animate-pulse">● Đang diễn ra</span>
                      <span v-else class="text-slate-400">Sắp diễn ra</span>
                    </p>
                  </div>

                  <div class="flex gap-2">
                    <a 
                      v-if="session.status !== 'COMPLETED'" 
                      :href="session.zoomLink" target="_blank"
                      class="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 font-medium text-sm transition-colors"
                    >
                      <el-icon><VideoCamera /></el-icon> Vào lớp Zoom
                    </a>

                    <a 
                      v-if="session.documentUrl" 
                      :href="session.documentUrl" target="_blank"
                      class="inline-flex items-center gap-2 px-4 py-2 bg-white border border-slate-300 text-slate-700 rounded-lg hover:bg-slate-50 font-medium text-sm"
                    >
                      <el-icon><Document /></el-icon> Slide
                    </a>

                    <a 
                      v-if="session.recordingUrl" 
                      :href="session.recordingUrl" target="_blank"
                      class="inline-flex items-center gap-2 px-4 py-2 bg-red-50 text-red-600 border border-red-100 rounded-lg hover:bg-red-100 font-medium text-sm"
                    >
                      <el-icon><VideoPlay /></el-icon> Xem lại
                    </a>
                  </div>

                </div>
              </div>
            </el-timeline-item>
          </el-timeline>

          <el-empty v-if="!classData.sessions.length" description="Chưa có lịch học chi tiết" />
        </div>

      </div>
      
      <div v-else class="text-center py-20">
        <el-empty description="Bạn chưa tham gia lớp học nào." />
      </div>

    </div>
  </div>
</template>

<style scoped>
/* Custom style nếu cần */
</style>