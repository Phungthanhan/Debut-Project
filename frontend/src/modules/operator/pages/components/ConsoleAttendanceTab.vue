<template>
  <div class="h-full flex flex-col">
    <div class="mb-6 p-4 bg-blue-50 rounded-lg border border-blue-100">
      <div class="flex flex-col md:flex-row justify-between items-center gap-4">
        
        <div class="flex-1">
          <p class="text-sm text-gray-500 font-bold uppercase mb-1">
            <el-icon class="mr-1"><VideoCamera /></el-icon> Link phòng học hiện tại
          </p>
          <div class="flex items-center gap-2">
            <a 
              :href="meetingLink" 
              target="_blank" 
              class="text-blue-600 font-medium text-lg hover:underline truncate max-w-xl"
            >
              {{ meetingLink || 'Chưa cập nhật link' }}
            </a>
            <el-button v-if="meetingLink" type="primary" link icon="CopyDocument" @click="copyLink">
              Copy
            </el-button>
          </div>
          <p class="text-xs text-gray-400 mt-1 italic">
            * Link này được dùng để Bot tham gia ghi hình tự động.
          </p>
        </div>

        <div class="hidden md:block">
           <el-tag v-if="scheduleStatus === 'LIVE'" type="success" effect="dark" size="large">ĐANG DIỄN RA</el-tag>
           <el-tag v-else-if="scheduleStatus === 'COMPLETED'" type="info" effect="dark" size="large">ĐÃ KẾT THÚC</el-tag>
           <el-tag v-else type="warning" effect="dark" size="large">SẮP DIỄN RA</el-tag>
        </div>

      </div>
    </div>

    <div class="flex justify-between items-end mb-2">
      <h3 class="font-bold text-gray-700 flex items-center gap-2">
        <el-icon><User /></el-icon> Danh sách học viên ({{ store.participants.length }})
      </h3>
      
      <div class="flex flex-col items-end">
        <el-button 
          v-permission="'OPERATING_ACTION_EXECUTE'"
          type="primary" 
          size="large" 
          :loading="store.processing" 
          :disabled="!canEditAttendance"
          @click="saveAttendance"
        >
          <el-icon class="mr-1"><Check /></el-icon> Lưu điểm danh
        </el-button>
        
        <p v-if="!canEditAttendance" class="text-red-500 text-xs mt-1 font-medium">
          * Chỉ được điểm danh trước 30p và trong vòng 24h sau khi kết thúc.
        </p>
      </div>
    </div>

    <el-table :data="store.participants" border stripe style="width: 100%" height="100%">
      <el-table-column label="Học viên" width="300">
        <template #default="scope">
          <div class="flex items-center gap-3">
            <el-avatar :size="36" :src="scope.row.avatar" class="bg-blue-200 text-blue-800 font-bold">
              {{ scope.row.student_name.charAt(0).toUpperCase() }}
            </el-avatar>
            <div>
              <div class="font-medium text-gray-800">{{ scope.row.student_name }}</div>
              <div class="text-xs text-gray-500">ID: {{ scope.row.student_id }}</div>
            </div>
          </div>
        </template>
      </el-table-column>

      <el-table-column label="Liên hệ" width="160">
        <template #default="{ row }">
          <div v-if="row.phone" class="flex items-center gap-2">
            <span class="font-mono text-gray-700">{{ row.phone }}</span>
            
            <el-tooltip content="Sao chép SĐT" placement="top">
              <el-button 
                link 
                type="primary" 
                size="small" 
                @click="copyToClipboard(row.phone)"
              >
                <el-icon><CopyDocument /></el-icon>
              </el-button>
            </el-tooltip>

            <el-tooltip content="Gọi ngay" placement="top">
              <a :href="`tel:${row.phone}`" class="text-green-600 hover:text-green-800">
                 <el-icon><Phone /></el-icon>
              </a>
            </el-tooltip>
          </div>
          <span v-else class="text-gray-300 italic text-xs">Chưa cập nhật</span>
        </template>
      </el-table-column>

      <el-table-column label="Trạng thái" width="150" align="center">
        <template #default="scope">
          <el-checkbox 
            v-model="scope.row.is_checked_in" 
            label="Có mặt" 
            size="large" 
            border 
            :disabled="!isInputEnabled || isLockedOut(scope.row)" 
          />
        </template>
      </el-table-column>

      <el-table-column label="Ghi chú vận hành">
        <template #default="scope">
          <el-input 
            v-model="scope.row.note" 
            placeholder="Vd: Vào muộn 15p, Mạng lag..." 
            size="default" 
            clearable
            :disabled="!isInputEnabled"
          />
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useOperatingStore } from '../../stores/operating.store';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // 🛠️ Import AuthStore
import { ElMessage } from 'element-plus';
import type { ScheduleType } from '../../services/operating.service';
import { CopyDocument, Check, VideoCamera, User, Phone } from '@element-plus/icons-vue'; // 🛠️ Bổ sung Phone icon
import dayjs from 'dayjs';

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();
const authStore = useAuthStore(); // 🛠️ Khởi tạo AuthStore

// --- COMPUTED ---
const meetingLink = computed(() => store.currentSchedule?.meeting_link || '');

// Tính toán trạng thái để hiện Badge
const scheduleStatus = computed(() => {
  if (!store.currentSchedule) return 'UPCOMING';
  const now = dayjs();
  const start = dayjs(store.currentSchedule.start_time); 
  const end = dayjs(store.currentSchedule.end_time);     
  
  if (now.isBefore(start)) return 'UPCOMING';
  if (now.isAfter(end)) return 'COMPLETED';
  return 'LIVE';
});

const canEditAttendance = computed(() => {
  if (!store.currentSchedule) return false;
  
  const startTimeStr = (store.currentSchedule as any).start_time; 
  const endTimeStr = (store.currentSchedule as any).end_time;
  
  if (!startTimeStr || !endTimeStr) return true; 

  const now = dayjs();
  const start = dayjs(startTimeStr);
  const end = dayjs(endTimeStr);

  if (now.isBefore(start.subtract(30, 'minute'))) return false;
  if (now.isAfter(end.add(24, 'hour'))) return false;

  return true;
});

// 🛠️ BỔ SUNG: Computed kết hợp quyền + thời gian để mở khóa Input
const isInputEnabled = computed(() => {
  return authStore.hasPermission('OPERATING_ACTION_EXECUTE') && canEditAttendance.value;
});

// 🔥 BỔ SUNG: Hàm kiểm tra xem có khóa checkbox do quá 15 phút hay không
const isLockedOut = (row: any) => {
  if (!store.currentSchedule) return false;
  
  const startStr = (store.currentSchedule as any).start_time;
  if (!startStr) return false;

  const start = dayjs(startStr);
  const isPast15Mins = dayjs().isAfter(start.add(15, 'minute'));
  
  return isPast15Mins && !row.has_check_in_history;
};

// --- ACTIONS ---
const copyLink = () => {
  if (meetingLink.value) {
    navigator.clipboard.writeText(meetingLink.value);
    ElMessage.success('Đã copy link!');
  }
};

const saveAttendance = async () => {
  await store.saveAttendance(props.scheduleId, props.type);
  await store.fetchParticipants(props.scheduleId, props.type);
};

const copyToClipboard = (text: string) => {
  if (!text) return;
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('Đã sao chép số điện thoại: ' + text);
  }).catch(() => {
    ElMessage.error('Không thể sao chép');
  });
};

onMounted(() => {
  store.fetchParticipants(props.scheduleId, props.type);
});
</script>