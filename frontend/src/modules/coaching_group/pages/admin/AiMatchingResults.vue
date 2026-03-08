<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useAdminCoachingStore } from '../../stores/admin-coaching.store';
import AdminCoachingService, { type InstructorDTO } from '../../services/admin-coaching.service';
import { 
  Check, Close, UserFilled, Calendar, PriceTag, Search, VideoPlay, Refresh 
} from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';

const store = useAdminCoachingStore();

// --- STATE QUẢN LÝ DIALOG DUYỆT ---
const approveDialogVisible = ref(false);
const selectedGroup = ref<any>(null);

// 1. State Tìm kiếm Mentor (Remote Search)
const mentorLoading = ref(false);
const mentorOptions = ref<InstructorDTO[]>([]);
const selectedMentorId = ref<number | null>(null);

// 2. State Cấu hình Lịch học
const className = ref('');
const startDate = ref(''); // Ngày khai giảng
const startTime = ref('19:30'); // Giờ bắt đầu
const endTime = ref('21:30');   // Giờ kết thúc
const selectedMembers = ref<number[]>([]);
const totalSessions = ref(8); // Mặc định 8, sẽ được update từ API


// Mapping Slot Code sang Tiếng Việt
const slotMap: Record<string, string> = {
  'MON_EVENING': 'Tối Thứ 2',
  'TUE_EVENING': 'Tối Thứ 3',
  'WED_EVENING': 'Tối Thứ 4',
  'THU_EVENING': 'Tối Thứ 5',
  'FRI_EVENING': 'Tối Thứ 6',
  'SAT_MORNING': 'Sáng Thứ 7',
  'SUN_MORNING': 'Sáng Chủ Nhật'
};

interface SessionRow {
  sessionNumber: number;
  date: string;       // YYYY-MM-DD
  startTime: string;  // HH:mm
  endTime: string;    // HH:mm
}
const sessionList = ref<SessionRow[]>([]);

// --- HÀM TÌM KIẾM MENTOR ---
const remoteMethod = async (query: string) => {
  if (query) {
    mentorLoading.value = true;
    try {
      const res = await AdminCoachingService.searchInstructors(query);
      mentorOptions.value = res || [];
    } catch (e) {
      console.error(e);
    } finally {
      mentorLoading.value = false;
    }
  } else {
    mentorOptions.value = [];
  }
};

// --- MỞ DIALOG ---
const openApproveDialog = (group: any) => {
  selectedGroup.value = group;
  className.value = group.groupName;
  selectedMembers.value = group.members.map((m: any) => m.userId);

  totalSessions.value = group.defaultSessions || 8;
  
  // Reset form mentor
  mentorOptions.value = [];
  selectedMentorId.value = null;
  
  // Fix lỗi undefined split
  startDate.value = new Date().toISOString().split('T')[0] || ''; 
  sessionList.value = [];

  approveDialogVisible.value = true;
};

// --- XỬ LÝ DUYỆT LỚP ---
const handleConfirmApprove = async () => {
  if (!selectedMentorId.value) {
    ElMessage.warning('Vui lòng tìm và chọn Giảng viên!');
    return;
  }
  if (!startDate.value) {
    ElMessage.warning('Vui lòng chọn ngày khai giảng!');
    return;
  }

  // Tạo lịch học tự động 8 buổi
  const scheduleDetails = [];
  let currentStart = new Date(`${startDate.value}T${startTime.value}:00`);
  let currentEnd = new Date(`${startDate.value}T${endTime.value}:00`);

  for (let i = 0; i < 8; i++) {
    scheduleDetails.push({
      sessionNumber: i + 1,
      startTime: currentStart.toISOString(),
      endTime: currentEnd.toISOString()
    });
    currentStart.setDate(currentStart.getDate() + 7);
    currentEnd.setDate(currentEnd.getDate() + 7);
  }

  const payload = {
    aiMatchingGroupId: selectedGroup.value.classId,
    className: className.value,
    coachId: selectedMentorId.value,
    memberIds: selectedMembers.value,
    scheduleDetails: scheduleDetails
  };

  const success = await store.approveSuggestion(payload);
  if (success) {
    ElMessage.success('Đã duyệt lớp thành công! Lịch học đã được tạo.');
    approveDialogVisible.value = false;
  } else {
    ElMessage.error('Có lỗi xảy ra khi duyệt lớp.');
  }
};

const handleReject = (classId: number) => {
  ElMessageBox.prompt('Nhập lý do từ chối:', 'Xác nhận giải tán nhóm', {
    confirmButtonText: 'Giải tán',
    cancelButtonText: 'Hủy',
  }).then(async ({ value }) => {
    await store.rejectSuggestion(classId, value);
    ElMessage.success('Đã giải tán nhóm.');
  });
};

onMounted(() => {
  store.fetchSuggestions();
});
</script>

<template>
  <div class="p-6 bg-slate-50 min-h-screen">
    
    <div class="flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Kết quả Gợi ý từ AI 🤖</h1>
        <p class="text-slate-500 text-sm">Xem lại các nhóm AI vừa tạo trước khi chính thức mở lớp.</p>
      </div>
      <el-button @click="store.fetchSuggestions" :loading="store.loading" circle :icon="Refresh" />
    </div>

    <div v-if="store.loading" class="grid grid-cols-1 md:grid-cols-2 gap-6">
       <el-skeleton :rows="5" animated class="bg-white p-6 rounded-xl" />
       <el-skeleton :rows="5" animated class="bg-white p-6 rounded-xl" />
    </div>

    <div v-else-if="!store.suggestions || store.suggestions.length === 0" class="text-center py-20">
      <el-empty description="Chưa có gợi ý nào. Hãy quay lại Dashboard để chạy AI Matching." />
    </div>

    <div v-else class="grid grid-cols-1 xl:grid-cols-2 gap-6">
      
      <div v-for="group in store.suggestions" :key="group.classId" class="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden hover:shadow-md transition-shadow">
        
        <div class="bg-indigo-50 p-4 border-b border-indigo-100 flex justify-between items-start">
          <div>
            <div class="flex items-center gap-2 mb-1">
              <el-tag effect="dark" type="success">AI Suggestion</el-tag>
              <h3 class="font-bold text-lg text-indigo-900">{{ group.groupName }}</h3>
            </div>
            <p class="text-sm text-indigo-700 flex items-center gap-2">
              <el-icon><PriceTag /></el-icon> {{ group.topic }}
              <span class="mx-1">•</span>
              <el-icon><Calendar /></el-icon> {{ slotMap[group.commonSchedule] || group.commonSchedule }}
            </p>
          </div>
          <div class="text-right">
             <span class="text-2xl font-bold text-indigo-600">{{ group.studentCount }}</span>
             <span class="text-xs text-indigo-400 block uppercase font-bold">Học viên</span>
          </div>
        </div>

        <div class="p-4">
          <p class="text-xs font-bold text-slate-400 uppercase mb-3">Danh sách thành viên dự kiến</p>
          <div class="space-y-3">
            <div v-for="member in group.members" :key="member.userId" class="flex items-start gap-3 p-2 rounded-lg hover:bg-slate-50">
               <div class="bg-slate-200 p-2 rounded-full text-slate-500"><el-icon><UserFilled /></el-icon></div>
               <div>
                 <p class="font-bold text-slate-800 text-sm">{{ member.name }}</p>
                 <p class="text-xs text-slate-500 italic">"{{ member.painPoint }}"</p>
               </div>
            </div>
          </div>
        </div>

        <div class="p-4 bg-slate-50 border-t border-slate-100 flex justify-end gap-3">
          <el-button type="danger" plain :icon="Close" @click="handleReject(group.classId)">Từ chối</el-button>
          <el-button type="success" :icon="Check" @click="openApproveDialog(group)">Duyệt & Tạo lớp</el-button>
        </div>

      </div>

    </div>

    <el-dialog v-model="approveDialogVisible" title="Duyệt & Thiết lập Lớp học" width="700px" top="5vh">
      <div v-if="selectedGroup" class="space-y-5">
        
        <div class="bg-slate-50 p-4 rounded-lg border border-slate-200">
          <h4 class="font-bold text-slate-700 mb-3 flex items-center gap-2">
            <el-icon><PriceTag /></el-icon> Thông tin cơ bản
          </h4>
          <div class="grid grid-cols-1 gap-4">
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1">Tên lớp học</label>
              <el-input v-model="className" placeholder="Nhập tên lớp..." />
            </div>
            
            <div>
               <label class="block text-xs font-bold text-slate-500 mb-1">Giảng viên (Mentor)</label>
               <el-select
                  v-model="selectedMentorId"
                  filterable
                  remote
                  reserve-keyword
                  placeholder="Gõ tên hoặc email mentor để tìm..."
                  :remote-method="remoteMethod"
                  :loading="mentorLoading"
                  class="w-full"
                  size="large"
               >
                  <el-option
                    v-for="item in mentorOptions"
                    :key="item.userId"
                    :label="item.fullName + ' (' + item.email + ')'"
                    :value="item.userId"
                  >
                    <div class="flex items-center justify-between">
                      <span class="font-bold">{{ item.fullName }}</span>
                      <span class="text-slate-400 text-xs">{{ item.email }}</span>
                    </div>
                  </el-option>
               </el-select>
            </div>
          </div>
        </div>

        <div class="bg-blue-50 p-4 rounded-lg border border-blue-100">
          <h4 class="font-bold text-blue-800 mb-2 flex items-center gap-2">
            <el-icon><Calendar /></el-icon> Thiết lập Lịch học
          </h4>
          <p class="text-xs text-blue-600 mb-3">
            Gợi ý từ khảo sát: Học viên rảnh nhất vào 
            <b class="text-red-600 uppercase">{{ slotMap[selectedGroup.commonSchedule] || selectedGroup.commonSchedule }}</b>.
            <br>Hãy chọn ngày khai giảng phù hợp với gợi ý này.
          </p>

          <div class="grid grid-cols-3 gap-3">
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1">Ngày khai giảng</label>
              <el-date-picker 
                v-model="startDate" 
                type="date" 
                placeholder="Chọn ngày" 
                style="width: 100%" 
                value-format="YYYY-MM-DD" 
                :default-value="new Date()"
              />
            </div>
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1">Giờ bắt đầu</label>
              <el-time-select v-model="startTime" start="08:00" step="00:30" end="22:00" placeholder="Start" style="width: 100%" />
            </div>
            <div>
              <label class="block text-xs font-bold text-slate-500 mb-1">Giờ kết thúc</label>
              <el-time-select v-model="endTime" :min-time="startTime" start="08:00" step="00:30" end="23:00" placeholder="End" style="width: 100%" />
            </div>
          </div>
          <p class="text-xs text-slate-400 mt-2 italic">*Hệ thống sẽ tự động tạo 8 buổi học liên tiếp (hàng tuần) dựa trên ngày này.</p>
        </div>

        <div>
          <label class="block text-sm font-bold mb-2">Xác nhận danh sách học viên</label>
          <div class="max-h-40 overflow-y-auto border rounded-lg p-2 bg-white">
            <el-checkbox-group v-model="selectedMembers">
              <div v-for="member in selectedGroup.members" :key="member.userId" class="flex items-center justify-between p-2 border-b border-slate-100 last:border-none hover:bg-slate-50">
                 <el-checkbox :label="member.userId">{{ member.name }}</el-checkbox>
                 <el-tag size="small" type="info" effect="plain">{{ member.painPoint }}</el-tag>
              </div>
            </el-checkbox-group>
          </div>
        </div>

      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="approveDialogVisible = false">Hủy</el-button>
          <el-button type="primary" @click="handleConfirmApprove">Xác nhận & Tạo Lớp</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>