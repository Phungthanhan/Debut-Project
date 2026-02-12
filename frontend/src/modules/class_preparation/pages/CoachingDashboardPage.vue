<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          {{ store.insights?.class_info?.name || 'Đang tải...' }}
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Chủ đề: {{ store.insights?.class_info?.session_topic }}
        </p>
      </div>
      <el-button @click="loadData(true)">Làm mới dữ liệu</el-button>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        <div class="lg:col-span-1 space-y-6">
            <CoachingHealthCheck 
                :health="store.insights?.coaching_health" 
                :class-info="store.insights?.class_info"
                v-loading="store.loading"
            />

            <el-card shadow="never" class="bg-blue-50 border-blue-100 text-center py-6">
                <el-button type="primary" size="large" class="w-full !py-5 text-lg shadow-lg shadow-blue-200" @click="openStudentProfile">
                    <el-icon class="mr-2"><EditPen /></el-icon> Bắt đầu ghi chú
                </el-button>
                <p class="text-xs text-blue-400 mt-3">Mở hồ sơ học viên để ghi lại diễn biến buổi coaching</p>
            </el-card>
        </div>

        <div class="lg:col-span-2">
            <AIPsychologistCard 
                :content="store.aiAnalysisResult" 
                :loading="store.aiLoading"
                :cooldown="cooldown"
                @refresh="handleRefreshAI"
            />
        </div>
    </div>

    <StudentProfileDrawer 
        v-model="showProfileDrawer"
        :student-id="currentStudentId"
        :profile="store.selectedStudentProfile"
        :loading="store.profileLoading"
        :submitting="store.noteSubmitting"
        @save="handleSaveNote"
    />

  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, onUnmounted } from 'vue';
import { useRoute } from 'vue-router';
import { useClassPrepStore } from '../stores/class_preparation.store';
import { EditPen, Cpu } from '@element-plus/icons-vue';

// Components
import CoachingHealthCheck from './components/CoachingHealthCheck.vue';
import AIPsychologistCard from './components/AIPsychologistCard.vue';
import StudentProfileDrawer from './components/StudentProfileDrawer.vue';


const route = useRoute();
const store = useClassPrepStore();
const sessionId = Number(route.params.id);

// State cho Drawer & Cooldown
const showProfileDrawer = ref(false);
const currentStudentId = ref<number | null>(null);
const COOLDOWN_SECONDS = 30;
const cooldown = ref(0);
let intervalId: any = null;

const loadData = async (forceRefresh = false) => {
  if (!sessionId) return;
  
  store.fetchInsights(sessionId, 'COACHING');
  
  // [FIX] Thêm tham số 'COACHING' vào đây
  console.log('Calling fetchParticipants for Coaching:', sessionId);
  await store.fetchParticipants(sessionId, 'COACHING');

  // 3. Load LocalStorage
  store.loadFromStorage(sessionId);

  // 4. Auto Generate AI
  if (!store.aiAnalysisResult || forceRefresh) {
      await store.generateAnalysis(sessionId, 'COACHING');
  }
};

const handleRefreshAI = () => {
    if (cooldown.value > 0) return;
    store.generateAnalysis(sessionId, 'COACHING', true);
    cooldown.value = COOLDOWN_SECONDS;
    intervalId = setInterval(() => {
        cooldown.value--;
        if (cooldown.value <= 0) clearInterval(intervalId);
    }, 1000);
};

// [FIX LỖI TypeScript]
const openStudentProfile = () => {
    // Lấy học viên đầu tiên (vì là coaching 1-1)
    const student = store.participants[0]; 
    
    // Kiểm tra 'student' tồn tại trước khi truy cập thuộc tính
    if (student) {
        currentStudentId.value = student.student_id;
        store.fetchStudentProfile(sessionId, student.student_id, 'COACHING');
        showProfileDrawer.value = true;
    } else {
        console.warn('Chưa tìm thấy thông tin học viên trong danh sách');
        // Nếu danh sách rỗng, thử load lại
        store.fetchParticipants(sessionId, 'COACHING');
    }
};

const handleSaveNote = async (noteData: any) => {
    if (currentStudentId.value) {
        await store.submitNote(sessionId, currentStudentId.value, noteData, 'COACHING');    
    }
};

onMounted(() => {
  loadData();
});

onUnmounted(() => {
    if (intervalId) clearInterval(intervalId);
});
</script>