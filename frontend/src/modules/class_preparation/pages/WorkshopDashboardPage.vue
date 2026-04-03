<template>
  <div class="p-6 bg-gray-50 min-h-screen relative">
    
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          {{ store.insights?.class_info?.name || 'Đang tải...' }}
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Chủ đề: {{ store.insights?.class_info?.session_topic }}
        </p>
      </div>
      
      <div class="flex gap-2">
        <el-button @click="loadData">Làm mới</el-button>
        
        <el-button 
            v-permission="'CLASS_PREP_ACTION'" 
            type="primary" 
            plain 
            @click="showAIDrawer = true"
        >
           <el-icon class="mr-2"><Cpu /></el-icon> AI Cố vấn
        </el-button>

        <el-button 
           v-permission="'CLASS_PREP_ACTION'"
           type="danger" 
           @click="handleCompleteClass" 
           :loading="store.completingSchedule"
           class="font-bold shadow-lg shadow-red-200"
        >
           <el-icon class="mr-2"><CircleCheckFilled /></el-icon> Kết thúc buổi học
        </el-button>
      </div>
    </div>

    <div class="space-y-6">
        <InsightStats :stats="store.insights" v-loading="store.loading" />
        
        <SmartRoster 
          :students="store.participants" 
          v-loading="store.loading"
          @select="handleSelectStudent" 
        />

        <StudentProfileDrawer 
          v-model="showProfileDrawer"
          :student-id="currentStudentId"
          :profile="store.selectedStudentProfile"
          :loading="store.profileLoading"
          :submitting="store.noteSubmitting"
          :can-edit="canAction"
          @save="handleSaveNote"
        />
    </div>

    <el-drawer
      v-model="showAIDrawer"
      title="Cố vấn chiến thuật"
      direction="rtl"
      size="450px" 
      :with-header="false" 
      class="ai-drawer-custom"
    >
      <AIMentorSidebar 
         :content="store.aiAnalysisResult" 
         :loading="store.aiLoading"
         @refresh="handleRefreshAI"
         @close="showAIDrawer = false"
       />
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
// 🛠️ THÊM IMPORT computed
import { onMounted, ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useClassPrepStore } from '../stores/class_preparation.store';
import { Cpu, CircleCheckFilled } from '@element-plus/icons-vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; 

// Components
import InsightStats from './components/InsightStats.vue';
import AIMentorSidebar from './components/AIMentorSidebar.vue';
import SmartRoster from './components/SmartRoster.vue';
import StudentProfileDrawer from './components/StudentProfileDrawer.vue';

const route = useRoute();
const router = useRouter();
const store = useClassPrepStore();
const authStore = useAuthStore(); // 🛠️ KHỞI TẠO AUTH STORE

const classId = Number(route.params.id);
const scheduleId = Number(route.query.scheduleId); // Lấy scheduleId từ query param
const showProfileDrawer = ref(false);
const currentStudentId = ref<number | null>(null);

// State điều khiển Drawer
const showAIDrawer = ref(false); 

// 🛠️ TẠO BIẾN KIỂM TRA QUYỀN ACTION
const canAction = computed(() => authStore.hasPermission('CLASS_PREP_ACTION'));

const loadData = async () => {
  if (!classId) return;
  
  // 1. Load dữ liệu thống kê & danh sách học viên
  store.fetchInsights(classId, 'CLASS'); 
  store.fetchParticipants(classId);
  
  // 2. Load kết quả phân tích cũ từ LocalStorage lên
  store.loadFromStorage(classId);

  // 3. 🛠️ LOGIC TỰ ĐỘNG (AUTO TRIGGER) ĐÃ ĐƯỢC CHẶN BỞI QUYỀN
  // Chỉ tự động gọi AI khi chưa có kết quả VÀ người dùng có quyền Dùng AI
  if (!store.aiAnalysisResult && canAction.value) {
      showAIDrawer.value = true;
      await store.generateAnalysis(classId, 'CLASS'); 
  }
};

const handleRefreshAI = () => {
  store.generateAnalysis(classId, 'CLASS', true);
};

const handleSelectStudent = (studentId: number) => {
  currentStudentId.value = studentId;
  store.fetchStudentProfile(classId, studentId);
  showProfileDrawer.value = true;
};

const handleSaveNote = async (noteData: any) => {
    if (currentStudentId.value) {
        await store.submitNote(classId, currentStudentId.value, noteData, 'CLASS');
    }
};

const handleCompleteClass = async () => {
  if (!scheduleId) {
    ElMessage.error("Không tìm thấy thông tin lịch học hợp lệ.");
    return;
  }

  await ElMessageBox.confirm(
    'Bạn có chắc chắn muốn kết thúc buổi học này? Thao tác này sẽ ghi nhận hoàn thành và tính công giảng dạy cho bạn.',
    'Xác nhận kết thúc',
    { confirmButtonText: 'Kết thúc ngay', cancelButtonText: 'Hủy', type: 'warning' }
  );

  const success = await store.completeClassSchedule(scheduleId);
  if (success) {
    // Văng về màn hình lịch dạy sau khi chốt xong
    router.push('/class-preparation/schedule');
  }
};

onMounted(() => {
  loadData();
});
</script>

<style>
.ai-drawer-custom .el-drawer__body {
  padding: 0; 
}
</style>