<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { X, User, CalendarDays, Video, CheckCircle2 } from 'lucide-vue-next';
import type { CoachingSession } from '../models';

const showCoachingModal = ref(false);
const selectedCoaching = ref<CoachingSession | null>(null);

// Expose hàm open
const open = (session: CoachingSession) => {
  selectedCoaching.value = session;
  showCoachingModal.value = true;
  document.body.style.overflow = 'hidden';
};

defineExpose({ open });

const closeCoachingModal = () => {
  showCoachingModal.value = false;
  selectedCoaching.value = null;
  document.body.style.overflow = 'auto';
};

// 🔥 VALIDATE NÚT VÀO PHÒNG MEET
const handleJoinMeet = (link: string) => {
  if (link && link.trim() !== '') {
    window.open(link, '_blank');
  } else {
    ElMessage.warning('Chưa có link cuộc gọi. Vui lòng chờ Giảng viên cập nhật trước buổi học!');
  }
};

const formatDateTime = (isoStr: string) => {
  if (!isoStr) return 'Đang cập nhật'; 
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, '0')} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};
</script>

<template>
  <div v-if="showCoachingModal" class="fixed inset-0 z-50 flex items-center justify-center px-4">
      <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="closeCoachingModal"></div>
      
      <div class="relative bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] flex flex-col overflow-hidden animate-fade-in">
        
        <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-start bg-gray-50/50">
          <div>
            <span class="bg-purple-100 text-purple-700 text-[10px] font-bold px-2.5 py-1 rounded-full uppercase tracking-wider mb-2 inline-block">Chi tiết lộ trình 1-1</span>
            <h2 class="text-xl font-bold text-gray-900">{{ selectedCoaching?.title }}</h2>
            <p class="text-sm text-gray-500 mt-1 flex items-center gap-2">
              <User class="w-4 h-4" /> Mentor: {{ selectedCoaching?.instructorName }}
            </p>
          </div>
          <button @click="closeCoachingModal" class="p-2 text-gray-400 hover:text-gray-700 hover:bg-gray-100 rounded-full transition-colors">
            <X class="w-5 h-5" />
          </button>
        </div>

        <div class="p-6 overflow-y-auto flex-1 custom-scrollbar">
          
          <div v-if="!selectedCoaching?.slots || selectedCoaching.slots.length === 0" class="text-center py-10 text-gray-500">
            Chưa có lịch học cụ thể nào được xếp. Giảng viên sẽ cập nhật sớm.
          </div>

          <div v-else class="relative border-l-2 border-purple-100 ml-3 md:ml-4 space-y-8">
            <div 
              v-for="(slot, index) in selectedCoaching.slots" 
              :key="slot.id"
              class="relative pl-6 md:pl-8"
            >
              <div 
                class="absolute -left-[9px] top-1 w-4 h-4 rounded-full border-2 border-white shadow-sm flex items-center justify-center"
                :class="slot.status === 'COMPLETED' ? 'bg-green-500' : 'bg-purple-500'"
              >
                <CheckCircle2 v-if="slot.status === 'COMPLETED'" class="w-3 h-3 text-white" />
              </div>

              <div class="bg-white border border-gray-100 rounded-xl p-4 hover:shadow-md transition-shadow">
                <div class="flex flex-col md:flex-row md:justify-between md:items-start gap-4">
                  
                  <div class="flex-1">
                    <div class="flex items-center gap-2 mb-1">
                      <span class="text-xs font-bold text-gray-400">BUỔI {{ index + 1 }}</span>
                      <span 
                        class="text-[10px] px-2 py-0.5 rounded font-bold uppercase"
                        :class="slot.status === 'COMPLETED' ? 'bg-green-100 text-green-700' : 'bg-purple-100 text-purple-700'"
                      >
                        {{ slot.status === 'COMPLETED' ? 'Đã học' : 'Sắp diễn ra' }}
                      </span>
                    </div>
                    <h4 class="font-bold text-gray-900 text-lg">{{ slot.topic || 'Chưa cập nhật chủ đề' }}</h4>
                    
                    <div class="mt-3 flex items-center gap-2 text-sm text-gray-600 bg-gray-50 inline-flex px-3 py-1.5 rounded-lg border border-gray-100">
                      <CalendarDays class="w-4 h-4 text-purple-500" />
                      {{ formatDateTime(slot.startTime) }} - {{ formatDateTime(slot.endTime).split(' - ')[0] }}
                    </div>
                  </div>

                  <div class="shrink-0 w-full md:w-auto mt-2 md:mt-0">
                    <button 
                      @click="handleJoinMeet(slot.meetingLink)"
                      :disabled="slot.status === 'COMPLETED'"
                      class="w-full md:w-auto px-5 py-2.5 rounded-lg font-bold text-sm shadow-sm transition-all flex justify-center items-center gap-2"
                      :class="slot.status === 'COMPLETED' 
                        ? 'bg-gray-100 text-gray-400 cursor-not-allowed border border-gray-200' 
                        : 'bg-purple-600 hover:bg-purple-700 text-white shadow-purple-200 hover:shadow-md'"
                    >
                      <Video v-if="slot.status !== 'COMPLETED'" class="w-4 h-4" />
                      {{ slot.status === 'COMPLETED' ? 'Đã kết thúc' : 'Vào phòng Meet' }}
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div> 
</template>

<style scoped>
.animate-fade-in { animation: fadeIn 0.3s ease-out; }
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #d8b4fe; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #a855f7; }
</style>