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
        <el-button @click="loadData">Làm mới dữ liệu</el-button>
        
        <el-button v-permission="'CLASS_PREP_ACTION'" type="primary" color="#4f46e5" @click="showAIDrawer = true">
           <el-icon class="mr-2"><Cpu /></el-icon> Cố vấn AI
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
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { useClassPrepStore } from '../stores/class_preparation.store';
import { Cpu } from '@element-plus/icons-vue';

// Components
import InsightStats from './components/InsightStats.vue';
import AIMentorSidebar from './components/AIMentorSidebar.vue';
import SmartRoster from './components/SmartRoster.vue';
import StudentProfileDrawer from './components/StudentProfileDrawer.vue';

const route = useRoute();
const store = useClassPrepStore();
const classId = Number(route.params.id);
const showProfileDrawer = ref(false);
const currentStudentId = ref<number | null>(null);



// State điều khiển Drawer
const showAIDrawer = ref(false); 

const loadData = async () => {
  if (!classId) return;
  
  // 1. Load dữ liệu thống kê & danh sách học viên
  // [FIX] Thêm tham số 'CLASS' vào hàm fetchInsights
  store.fetchInsights(classId, 'CLASS'); 
  store.fetchParticipants(classId);
  
  // 2. Load kết quả phân tích cũ từ LocalStorage lên
  store.loadFromStorage(classId);

  // 3. LOGIC TỰ ĐỘNG (AUTO TRIGGER):
  if (!store.aiAnalysisResult) {
      showAIDrawer.value = true;
      // [FIX] Thêm tham số 'CLASS' vào hàm generateAnalysis
      await store.generateAnalysis(classId, 'CLASS'); 
  }
};

// Hàm xử lý khi người dùng bấm nút "Refresh" bên trong Sidebar
const handleRefreshAI = () => {
  // [FIX] Thêm tham số 'CLASS' và forceUpdate=true
  store.generateAnalysis(classId, 'CLASS', true);
};

const handleSelectStudent = (studentId: number) => {
  currentStudentId.value = studentId;
  
  
  // [FIX] Truyền thêm classId vào hàm fetch
  // Hàm fetchStudentProfile(contextId, studentId) -> contextId là classId
  store.fetchStudentProfile(classId, studentId);
  
  showProfileDrawer.value = true;
};

const handleSaveNote = async (noteData: any) => {
    if (currentStudentId.value) {
        await store.submitNote(classId, currentStudentId.value, noteData, 'CLASS');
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