<template>
  <div class="operator-console h-screen flex flex-col bg-gray-50">
    
    <header class="bg-white border-b px-6 py-4 shadow-sm flex justify-between items-center z-10">
      
      <div v-if="store.currentSchedule" class="flex items-center gap-4">
        <el-button circle @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        
        <div>
          <div class="flex items-center gap-2">
            <el-tag :type="scheduleType === 'CLASS' ? '' : 'warning'" size="small">{{ scheduleType }}</el-tag>
            <h1 class="text-xl font-bold text-gray-800">{{ store.currentSchedule.class_name }}</h1>
          </div>
          
          <div class="text-sm text-gray-500 mt-1 flex items-center gap-4">
            <el-popover placement="bottom" :width="300" trigger="hover">
              <template #reference>
                <span class="cursor-pointer hover:text-blue-600 flex items-center">
                  <el-icon class="mr-1"><User /></el-icon> 
                  GV: {{ store.currentSchedule.teacher.name }}
                </span>
              </template>
              <div class="p-2">
                <div class="font-bold text-lg mb-2">{{ store.currentSchedule.teacher.name }}</div>
                <p class="mb-1">📞 {{ store.currentSchedule.teacher.phone || 'Chưa cập nhật' }}</p>
                <p>📧 Email: Liên hệ qua hệ thống</p>
                <el-button type="primary" size="small" class="w-full mt-2">Nhắn tin Zalo</el-button>
              </div>
            </el-popover>

            <span class="flex items-center">
              <el-icon class="mr-1"><UserFilled /></el-icon> 
              Sĩ số: {{ store.currentSchedule.total_students }}
            </span>

            <span class="flex items-center border-l pl-4 border-gray-300" v-if="store.currentSchedule.start_time && store.currentSchedule.end_time">
              <el-icon class="mr-1 text-blue-500"><Clock /></el-icon> 
              <strong class="text-gray-700 mr-1">
                {{ formatTime(store.currentSchedule.start_time) }} - {{ formatTime(store.currentSchedule.end_time) }}
              </strong>
              <span>({{ formatDate(store.currentSchedule.start_time) }})</span>
            </span>
          </div>
        </div>
      </div>

      <el-skeleton v-else animated :rows="1" class="w-64" />

      <div>
        <el-button v-permission="'OPERATING_ACTION_EXECUTE'" type="danger" plain @click="openLinkModal">
          <el-icon class="mr-1"><Link /></el-icon> Cập nhật Link Meet
        </el-button>
      </div>
    </header>

    <div class="flex-1 overflow-hidden p-6">
      <div class="bg-white rounded-lg shadow h-full flex flex-col">
        <el-tabs v-model="activeTab" class="h-full flex flex-col px-4 pt-2">
          
          <el-tab-pane label="Tổng quan & Điểm danh" name="attendance" class="h-full overflow-auto">
            <ConsoleAttendanceTab :schedule-id="scheduleId" :type="scheduleType" />
          </el-tab-pane>

          <el-tab-pane label="Báo cáo sự cố" name="incidents">
            <ConsoleIncidentTab :schedule-id="scheduleId" :type="scheduleType" />
          </el-tab-pane>

          <el-tab-pane label="Tổng kết & Gửi Email" name="recap">
            <ConsoleRecapTab :schedule-id="scheduleId" :type="scheduleType" />
          </el-tab-pane>

        </el-tabs>
      </div>
    </div>

    <el-dialog v-model="showLinkModal" title="Quản lý Link Meet" width="450px">
  <p class="text-sm text-gray-500 mb-4">Bạn có thể tạo link tự động có Bot hỗ trợ Record, hoặc dán link thủ công.</p>
  
  <div class="mb-4">
    <el-button 
      type="success" 
      plain 
      class="w-full font-bold h-12" 
      :loading="store.processing" 
      @click="handleAutoGenerate"
    >
      <el-icon class="mr-2 text-lg"><VideoCamera /></el-icon> TẠO LINK MEET TỰ ĐỘNG
    </el-button>
    <p class="text-xs text-center text-green-600 mt-2">* Khuyên dùng: Hệ thống tự động ghi hình & gửi Recap.</p>
  </div>

  <div class="flex items-center my-5">
    <div class="flex-1 border-t border-gray-200"></div>
    <span class="px-3 text-xs text-gray-400 font-medium uppercase">Hoặc dán link thủ công</span>
    <div class="flex-1 border-t border-gray-200"></div>
  </div>

  <el-input v-model="newMeetingLink" placeholder="https://meet.google.com/..." clearable />
  
  <template #footer>
    <span class="dialog-footer">
      <el-button @click="showLinkModal = false">Đóng</el-button>
      <el-button 
        type="primary" 
        :loading="store.processing" 
        :disabled="!newMeetingLink" 
        @click="handleUpdateLink"
      >
        Lưu link thủ công
      </el-button>
    </span>
  </template>
</el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useOperatingStore } from '../stores/operating.store';
import type { ScheduleType } from '../services/operating.service';
import { ArrowLeft, User, UserFilled, Link, VideoCamera, Clock } from '@element-plus/icons-vue'; // Bổ sung Clock
import dayjs from 'dayjs'; // Bổ sung dayjs

// Import các Tab con
import ConsoleAttendanceTab from './components/ConsoleAttendanceTab.vue';
import ConsoleIncidentTab from './components/ConsoleIncidentTab.vue';
import ConsoleRecapTab from './components/ConsoleRecapTab.vue';

// --- FORMATTERS ---
const formatTime = (isoString?: string) => {
  if (!isoString) return '--:--';
  return dayjs(isoString).format('HH:mm');
};

const formatDate = (isoString?: string) => {
  if (!isoString) return '';
  return dayjs(isoString).format('DD/MM/YYYY');
};

const route = useRoute();
const router = useRouter();
const store = useOperatingStore();

// Lấy Params từ URL
const scheduleId = Number(route.params.id);
const scheduleType = (route.query.type as ScheduleType) || 'CLASS';

const activeTab = ref('attendance');
const showLinkModal = ref(false);
const newMeetingLink = ref('');

// --- ACTIONS ---
const goBack = () => {
  router.push({ name: 'OperatorDashboard' });
};

const openLinkModal = () => {
  if (store.currentSchedule) {
    newMeetingLink.value = store.currentSchedule.meeting_link || '';
  }
  showLinkModal.value = true;
};


const handleAutoGenerate = async () => {
  // 1. Gọi store tạo link
  const newLink = await store.generateMeetingLink(scheduleId, scheduleType);
  
  if (newLink) {
    // 2. Gán vào biến local để ô input trong modal hiện link mới
    newMeetingLink.value = newLink;
  }
};

const handleUpdateLink = async () => {
  await store.updateMeetingLink(scheduleId, scheduleType, newMeetingLink.value);
  showLinkModal.value = false;
};

// --- LIFECYCLE ---
onMounted(() => {
  // Load thông tin chi tiết lớp học
  store.fetchScheduleDetail(scheduleId, scheduleType);
});

onUnmounted(() => {
  // Clear state khi thoát để tránh hiển thị nhầm data cho lớp sau
  store.resetConsoleState();
});
</script>

<style scoped>
/* Custom style để tab chiếm full chiều cao */
:deep(.el-tabs__content) {
  flex: 1;
  overflow: auto;
  padding-bottom: 20px;
}
</style>