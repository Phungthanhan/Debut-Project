// frontend/src/modules/coaching_group/components/pool/PoolActionModals.vue
<template>
  <div>
    <el-drawer 
      v-model="showCellDetails" 
      :title="isScheduleMode ? `Kickoff Pool: ${formatDay(selectedCell?.day)} - Ca ${formatShift(selectedCell?.shift)}` : `Deep-dive Pool: Nhóm ${selectedCell?.tag_key}`" 
      size="85%" 
      destroy-on-close
      class="kanban-drawer"
    >
      <div class="h-full flex gap-6 bg-gray-50 p-2 overflow-hidden">
        
        <div class="w-1/3 flex flex-col bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden">
          <div class="bg-indigo-50 p-4 border-b border-indigo-100 flex justify-between items-center shrink-0">
            <div>
              <span class="text-sm font-bold text-indigo-900 block">Bể chờ hiện tại:</span>
              <span class="text-2xl font-black text-indigo-700">{{ store.poolStudents.length }} học viên</span>
            </div>
          </div>

          <div v-loading="store.loadingPoolStudents" class="flex-1 overflow-y-auto p-4 space-y-3 custom-scrollbar">
            <div v-if="store.poolStudents.length === 0" class="text-center text-gray-400 py-10 italic border-2 border-dashed border-gray-200 rounded-xl">
              Không còn học viên nào trong nhóm này.
            </div>

            <div 
              v-for="stu in store.poolStudents" 
              :key="stu.studentId" 
              :draggable="stu.bookingStatus !== 'PENDING_SURVEY'"
              @dragstart="onDragStart($event, stu)"
              class="flex flex-col p-4 border-2 rounded-xl shadow-sm transition-all relative bg-white" 
              :class="[
                isOverdue(stu.createdAt) ? 'border-red-300 bg-red-50/30' : 'border-gray-100',
                stu.bookingStatus === 'PENDING_SURVEY' 
                  ? 'opacity-60 cursor-not-allowed bg-gray-50 grayscale-[30%]' 
                  : 'cursor-grab active:cursor-grabbing hover:-translate-y-1 hover:shadow-md'
              ]"
            >
              <div v-if="isOverdue(stu.createdAt)" class="absolute -top-2 -right-2">
                <span class="flex h-5 w-5 relative">
                  <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-red-400 opacity-75"></span>
                  <span class="relative inline-flex rounded-full h-5 w-5 bg-red-500 text-white items-center justify-center font-bold text-xs">!</span>
                </span>
              </div>

              <div class="flex items-center gap-3 mb-3">
                <BaseAvatar :name="stu.studentName" size="md" :class="isOverdue(stu.createdAt) ? 'ring-2 ring-red-400 ring-offset-1' : ''" />
                <div class="flex-1 min-w-0">
                  <div class="font-bold truncate text-base text-gray-900">{{ stu.studentName }}</div>
                  <div class="text-xs flex items-center gap-1 mt-0.5" :class="isOverdue(stu.createdAt) ? 'text-red-600 font-bold' : 'text-gray-500'">
                    <el-icon><Timer /></el-icon> Đã chờ: {{ calculateWaitDays(stu.createdAt) }}
                  </div>
                </div>
              </div>

              <div class="flex flex-wrap gap-2">
                <BaseBadge v-if="stu.bookingStatus === 'PROPOSED_MATCH'" variant="warning" size="sm">🔒 Kẹt Lớp Nháp</BaseBadge>
                
                <BaseBadge v-if="stu.bookingStatus === 'PENDING_SURVEY'" variant="destructive" size="sm">⏳ Nợ Khảo Sát</BaseBadge>
                
                <BaseBadge v-if="stu.discType && stu.discType !== 'N/A' && stu.bookingStatus !== 'PENDING_SURVEY'" variant="destructive" size="sm">DISC_{{ stu.discType }}</BaseBadge>
                <BaseBadge v-if="stu.targetType && stu.targetType !== 'N/A'" variant="primary" size="sm">{{ stu.targetType }}</BaseBadge>
              </div>
            </div>
          </div>
        </div>

        <div class="w-2/3 flex flex-col overflow-hidden">
          <div class="flex justify-between items-center mb-4 shrink-0">
            <h3 class="font-bold text-xl text-gray-800">Lớp Đề Xuất (Kéo học viên thả vào đây)</h3>
            <BaseButton variant="outline" size="sm" @click="createNewEmptyDraft">
              <el-icon class="mr-1"><Plus /></el-icon> Tạo Khung Lớp Trống
            </BaseButton>
          </div>

          <div class="flex-1 overflow-y-auto grid grid-cols-1 lg:grid-cols-2 gap-4 pb-10 custom-scrollbar pr-2">
            <div 
              v-for="draft in store.draftClasses" 
              :key="draft.id"
              @dragover.prevent
              @dragenter.prevent
              @drop="onDrop($event, draft.id)"
              class="bg-white rounded-2xl border-2 border-dashed transition-all p-5 flex flex-col relative"
              :class="draggedStudent ? 'border-emerald-400 bg-emerald-50/20 shadow-lg shadow-emerald-100' : 'border-gray-200'"
            >
              <div class="flex justify-between items-start border-b border-gray-100 pb-3 mb-3">
                <div class="pr-2">
                  <h4 class="font-bold text-emerald-900 text-lg leading-tight">{{ draft.title }}</h4>
                  <div class="text-xs text-gray-500 font-medium mt-1">
                    <el-icon><Calendar /></el-icon> Lịch: {{ draft.schedulePattern || 'Linh hoạt' }}
                  </div>
                </div>
                <div class="text-center bg-emerald-50 px-3 py-1 rounded-lg border border-emerald-100 shrink-0">
                  <div class="text-[10px] uppercase font-bold text-emerald-600">Sĩ số</div>
                  <div class="font-black text-xl text-emerald-700">
                    {{ draft.enrolledCount || draft.currentCount || 0 }}<span class="text-sm text-emerald-400">/{{ draft.capacity || draft.targetCount || 10 }}</span>
                  </div>
                </div>
              </div>

              <div class="flex-1 min-h-[120px] bg-gray-50/50 rounded-xl p-3 border border-gray-100">
                <div v-if="getStudentsInClass(draft.id).length === 0" class="h-full flex flex-col items-center justify-center text-gray-400">
                  <el-icon class="text-3xl mb-2"><Bottom /></el-icon>
                  <span class="text-sm font-medium">Kéo thả học viên vào đây</span>
                </div>
                
                <div v-else class="space-y-2">
                  <div 
                    v-for="hs in getStudentsInClass(draft.id)" 
                    :key="hs.studentId"
                    class="flex justify-between items-center text-sm p-2 bg-white rounded border border-gray-200 shadow-sm"
                  >
                    <span class="font-medium text-gray-800">{{ hs.studentName }}</span>
                    <button class="text-rose-400 hover:text-white hover:bg-rose-500 w-6 h-6 rounded flex items-center justify-center transition-colors" title="Đẩy lại bể chờ" @click="removeStudentFromDraft(hs.studentId, draft.id)">
                      <el-icon><Close /></el-icon>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </el-drawer>

    <el-dialog v-model="showEmptyDraftDialog" :title="isApproving ? 'Duyệt Lớp Nháp' : 'Tạo Khung Lớp Trống'" width="550px" destroy-on-close class="custom-dialog">
      <el-form :model="emptyDraftForm" label-position="top">
        <el-form-item label="Chọn Blueprint (Giáo trình)" required>
          <el-select v-model="emptyDraftForm.blueprintId" placeholder="Chọn giáo trình..." class="w-full" :disabled="isApproving">
            <el-option v-for="bp in store.blueprints" :key="bp.id" :label="bp.name" :value="bp.id" />
          </el-select>
        </el-form-item>

        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Sĩ số tối đa" required>
            <el-input-number v-model="emptyDraftForm.capacity" :min="1" :max="50" class="w-full" :disabled="isApproving" />
          </el-form-item>

          <el-form-item label="Lịch dự kiến (Text)">
            <el-input v-model="emptyDraftForm.timeSlot" placeholder="VD: Tối Thứ 3" />
          </el-form-item>
        </div>

        <el-form-item label="Ngày giờ khai giảng (Bắt buộc để tìm GV)" required>
          <el-date-picker 
            v-model="emptyDraftForm.startTime" 
            type="datetime" 
            placeholder="Chọn ngày giờ khai giảng" 
            class="w-full" 
            format="DD/MM/YYYY HH:mm" 
            value-format="YYYY-MM-DDTHH:mm:ss" 
          />
        </el-form-item>

        <el-form-item label="Phân công Giảng viên">
          <div class="flex w-full gap-2">
            <el-select v-model="emptyDraftForm.coachId" placeholder="Chọn giảng viên..." clearable class="flex-1">
              <el-option v-for="coach in store.availableCoaches" :key="coach.id" :label="coach.fullName" :value="coach.id" />
            </el-select>
            <el-tooltip content="AI tìm Giảng viên rảnh & rating cao nhất" placement="top">
              <BaseButton variant="outline" class="shrink-0 !px-3" @click="handleSmartBooking" :loading="isBookingCoach">
                <el-icon class="text-orange-500"><MagicStick /></el-icon>
              </BaseButton>
            </el-tooltip>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <BaseButton variant="secondary" @click="showEmptyDraftDialog = false" class="mr-3">Hủy</BaseButton>
        <BaseButton variant="primary" @click="submitDraftAction" :loading="isSubmittingEmptyDraft">
          {{ isApproving ? 'Xác nhận Duyệt Lớp' : 'Khởi tạo Khung' }}
        </BaseButton>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import AdminService from '@/modules/coaching_group/services/admin.service';
import { useAdminStore } from '@/modules/coaching_group/stores/admin.store';
import { Calendar, Plus, Timer, Bottom, Close } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';

import BaseBadge from '@/shared/components/base/BaseBadge.vue';
import BaseAvatar from '@/shared/components/base/BaseAvatar.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const emit = defineEmits(['refresh-heatmap']);
const store = useAdminStore();

// States
const showCellDetails = ref(false);
const selectedCell = ref<any>(null);
const loadingCellStudents = ref(false);
const cellStudents = ref<any[]>([]);
const isScheduleMode = ref(false);
const draggedStudent = ref<any | null>(null);
const isBookingCoach = ref(false);
const isApproving = ref(false); // Cờ đánh dấu đang Duyệt hay Tạo mới
const currentApprovingDraftId = ref<number | null>(null);

// Form Tạo khung trống
const showEmptyDraftDialog = ref(false);
const isSubmittingEmptyDraft = ref(false);
const emptyDraftForm = reactive({
  blueprintId: null,
  capacity: 10,
  timeSlot: '',
  startTime: null as string | null,
  coachId: null
});
const router = useRouter();

// ==========================================
// MỞ TỪ CHẾ ĐỘ TAGS (DEEP-DIVE)
// ==========================================
const openDrawer = async (cell: any, targetTab: string, pathwayName: string) => {
  isScheduleMode.value = false;
  selectedCell.value = cell; 
  showCellDetails.value = true; 
  
  const pName = cell.pathway_name || cell.pathwayName || 'Lộ trình Coaching';
  const sIndex = cell.session_index || cell.sessionIndex || 1;

  // 🔥 ĐỔI THÀNH GỌI HÀM CỦA STORE
  await store.fetchStudentsByCell(cell.tag_key || cell.tagKey, pName, sIndex);
  
  if (store.draftClasses.length === 0) await store.fetchDraftClasses();
};

// ==========================================
// MỞ TỪ CHẾ ĐỘ LỊCH RẢNH (KICKOFF)
// ==========================================
const openScheduleDrawer = async (cellData: any) => {
  isScheduleMode.value = true;
  selectedCell.value = cellData; 
  showCellDetails.value = true; 
  
  // 🔥 ĐỔI THÀNH GỌI HÀM CỦA STORE
  await store.fetchStudentsBySchedule(cellData.day, cellData.shift);
  if (store.draftClasses.length === 0) await store.fetchDraftClasses();
};

// =======================
// TẠO KHUNG TRỐNG LOGIC
// =======================
const createNewEmptyDraft = async () => {
  if (store.blueprints.length === 0) {
    await store.fetchBlueprints();
  }
  
  // Tự động điền TimeSlot gợi ý dựa theo Cell đang chọn
  emptyDraftForm.blueprintId = null;
  emptyDraftForm.startTime = null;
  emptyDraftForm.coachId = null;
  emptyDraftForm.capacity = 10;

  if (isScheduleMode.value && selectedCell.value) {
    emptyDraftForm.timeSlot = `${selectedCell.value.dayOfWeek || selectedCell.value.day}_${selectedCell.value.timeSlot || selectedCell.value.shift}`;
  } else if (selectedCell.value) {
    emptyDraftForm.timeSlot = selectedCell.value.time_slot || 'FLEXIBLE';
  }
  
  showEmptyDraftDialog.value = true;
};

const submitCreateEmptyDraft = async () => {
  if (!emptyDraftForm.blueprintId) return ElMessage.warning('Vui lòng chọn Blueprint!');

  isSubmittingEmptyDraft.value = true;
  
  let title = "Khung Trống: ";
  if (isScheduleMode.value) title += `Lịch ${emptyDraftForm.timeSlot}`;
  else title += `Nhóm ${selectedCell.value?.tag_key || 'Chung'}`;

  const payload = { ...emptyDraftForm, title: title };

  const success = await store.createEmptyDraft(payload);
  if (success) {
    showEmptyDraftDialog.value = false;
  }
  isSubmittingEmptyDraft.value = false;
};


// ==========================================
// DRAG & DROP LOGIC (KANBAN)
// ==========================================
const onDragStart = (event: DragEvent, student: any) => {
  // 🔥 CHẶN ĐỨNG HÀNH VI KÉO NẾU ĐANG NỢ SURVEY
  if (student.bookingStatus === 'PENDING_SURVEY') {
    event.preventDefault();
    ElMessage.warning('Học viên này đang nợ khảo sát, hệ thống đã khóa không cho xếp lớp!');
    return;
  }

  draggedStudent.value = student;
  
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'move';
    event.dataTransfer.setData('text/plain', 'dragging'); 
  }
};

const onDrop = async (event: DragEvent, draftClassId: number) => {
  const student = draggedStudent.value;
  
  if (!student || !draftClassId) {
    ElMessage.error("Thiếu dữ liệu kéo thả!");
    return;
  }

  // Lấy đúng ID từ API
  const stuId = student.studentId;
  const poolId = student.bookingId || student.id;

  const targetClass = store.draftClasses.find(c => c.id === draftClassId);
  const capacity = targetClass?.capacity || targetClass?.targetCount || 10;
  const enrolled = targetClass?.enrolledCount || targetClass?.currentCount || 0;

  if (targetClass && enrolled >= capacity) {
    ElMessage.warning('Lớp nháp này đã đạt sĩ số tối đa!');
    draggedStudent.value = null;
    return;
  }

  // 🔥 FIX TẠI ĐÂY: Gửi song song cả 2 chuẩn tên biến để Java chắc chắn map được dữ liệu
  const payload = {
    userId: Number(stuId),
    user_id: Number(stuId),             // Chuẩn Snake Case cho Jackson
    
    fromPoolId: Number(poolId), 
    from_pool_id: Number(poolId),       // Chuẩn Snake Case cho Jackson
    
    toClassId: Number(draftClassId),
    to_class_id: Number(draftClassId),  // Chuẩn Snake Case cho Jackson
    
    note: 'Admin kéo thả thủ công Kanban'
  };

  // Gọi API Kéo Thả Backend
  try {
    const success = await store.moveStudentToClass(payload);

    if (success) {
      store.poolStudents = store.poolStudents.filter((s: any) => s.studentId !== stuId);
      
      if (targetClass) {
        if (targetClass.enrolledCount !== undefined) targetClass.enrolledCount++;
        else if (targetClass.currentCount !== undefined) targetClass.currentCount++;
      }
      ElMessage.success('Đã ghép lớp thành công!');
      
      emit('refresh-heatmap');
      store.fetchDraftClasses(); 
    }
  } catch (error: any) {
    // Lấy thông báo lỗi do Spring Boot Exception Handler trả về
    const errorMessage = error.response?.data?.message || error.message || 'Ghép lớp thất bại.';
    
    // Hiển thị Popup báo lỗi màu đỏ
    ElMessage.error({
      message: errorMessage,
      duration: 5000, // Hiển thị 5 giây cho Admin kịp đọc
      showClose: true
    });
  } finally {
    // Dù thành công hay thất bại thì cũng phải reset lại trạng thái kéo thả
    draggedStudent.value = null;
  }
};

// Xóa học viên khỏi lớp nháp
const removeStudentFromDraft = async (studentId: number, classId: number) => {
  const success = await store.removeStudentFromDraftPool(studentId, classId);
  
  if (success) {
    const targetClass = store.draftClasses.find(c => c.id === classId);
    if (targetClass) {
      if (targetClass.enrolledCount !== undefined) targetClass.enrolledCount = Math.max(0, targetClass.enrolledCount - 1);
      else if (targetClass.currentCount !== undefined) targetClass.currentCount = Math.max(0, targetClass.currentCount - 1);
    }
    
    ElMessage.success('Đã đẩy học viên trở lại Bể chờ!');
    emit('refresh-heatmap');
    
    if (isScheduleMode.value && selectedCell.value) {
      // 🔥 ĐỔI THÀNH GỌI STORE
      await store.fetchStudentsBySchedule(
        selectedCell.value.day || selectedCell.value.dayOfWeek, 
        selectedCell.value.shift || selectedCell.value.timeSlot
      );
    } else if (selectedCell.value) {
      // 🔥 ĐỔI THÀNH GỌI STORE
      await store.fetchStudentsByCell(
        selectedCell.value.tag_key, 
        selectedCell.value.pathway_name || selectedCell.value.pathwayName || 'Lộ trình Coaching', 
        selectedCell.value.session_index || selectedCell.value.sessionIndex || 1
      );
    }
    store.fetchDraftClasses();
  }
};

// ==========================================
// HELPER FUNCTIONS
// ==========================================
const getStudentsInClass = (classId: number) => {
  return store.draftStudents.filter(s => s.classId === classId);
};

const formatDay = (day: string) => {
  const map: Record<string, string> = { MON: 'Thứ 2', TUE: 'Thứ 3', WED: 'Thứ 4', THU: 'Thứ 5', FRI: 'Thứ 6', SAT: 'Thứ 7', SUN: 'Chủ Nhật' };
  return map[day] || day;
};
const formatShift = (shift: string) => shift === 'MORNING' ? 'Sáng' : shift === 'AFTERNOON' ? 'Chiều' : 'Tối';

const calculateWaitDays = (createdAt: string) => {
  if (!createdAt) return '0 giờ';
  const diff = Math.abs(new Date().getTime() - new Date(createdAt).getTime());
  const hours = Math.floor(diff / (1000 * 60 * 60));
  if (hours < 24) return `${hours} giờ`;
  return `${Math.floor(hours / 24)} ngày ${hours % 24} giờ`;
};
const isOverdue = (createdAt: string) => calculateWaitDays(createdAt).includes("ngày") && parseInt(calculateWaitDays(createdAt)) >= 2;

const handleSmartBooking = async () => {
  if (!emptyDraftForm.startTime) {
    ElMessage.warning("Vui lòng chọn Ngày giờ khai giảng trước khi tìm Giảng viên!");
    return;
  }
  
  if (!emptyDraftForm.blueprintId) {
    ElMessage.warning("Chưa có thông tin Giáo trình để tính thời lượng học!");
    return;
  }

  isBookingCoach.value = true;
  // Tìm Blueprint để lấy durationMinutes (mặc định 120p nếu ko có)
  const bp = store.blueprints.find(b => b.id === emptyDraftForm.blueprintId);
  const duration = bp?.durationMinutes || 120;

  // Gọi Action từ Store
  const bestCoachId = await store.suggestCoach(emptyDraftForm.startTime, duration);
  
  if (bestCoachId) {
    emptyDraftForm.coachId = bestCoachId; // Tự động fill ID giảng viên
    ElMessage.success("Đã tìm thấy Giảng viên phù hợp!");
  } else {
    // 🔥 NẾU TÌM THẤT BẠI: HỎI VÀ ĐIỀU HƯỚNG SANG CLASS MANAGER
    try {
      await ElMessageBox.confirm(
        'Không có giảng viên nào phù hợp (hoặc đang rảnh) trong khung giờ này. Bạn có muốn duyệt lớp trước rồi sang trang Quản Lý Lớp để tự sắp xếp Giảng viên không?',
        'Smart Booking Thất Bại',
        { confirmButtonText: 'Đồng ý duyệt & Chuyển trang', cancelButtonText: 'Hủy thao tác', type: 'warning' }
      );
      
      // Nếu nhân viên bấm "Đồng ý" -> Duyệt lớp với coachId = 0
      isBookingCoach.value = false; 
      
      const payload = {
        coachId: 0,
        timeSlot: emptyDraftForm.startTime || emptyDraftForm.timeSlot
      };
      
      if (currentApprovingDraftId.value) {
        const success = await store.approveDraftClass(currentApprovingDraftId.value, payload);
        if (success) {
          showEmptyDraftDialog.value = false;
          // Điều hướng qua Class Manager
          router.push('/admin/coaching-group/class-manager');
        }
      }
      return; // Dừng hàm lại
    } catch (e) {
      // User bấm Hủy -> Không làm gì cả
    }
  }
  
  isBookingCoach.value = false;
};

// Hàm Duyệt Lớp (Mở Modal lên thay vì gọi API chốt luôn)
const openApproveModal = (draft: any) => {
  isApproving.value = true;
  currentApprovingDraftId.value = draft.id;
  
  emptyDraftForm.blueprintId = draft.blueprintId;
  emptyDraftForm.capacity = draft.capacity || draft.targetCount || 10;
  emptyDraftForm.timeSlot = draft.schedulePattern || '';
  
  // Nạp sẵn ngày khai giảng nếu đã được AI sinh ra
  emptyDraftForm.startTime = draft.startDate || null; 
  emptyDraftForm.coachId = draft.instructorId || null;
  
  showEmptyDraftDialog.value = true;
};

// Gộp chung hàm Submit
const submitDraftAction = async () => {
  if (!emptyDraftForm.blueprintId) return ElMessage.warning('Vui lòng chọn Blueprint!');
  
  isSubmittingEmptyDraft.value = true;

  if (isApproving.value && currentApprovingDraftId.value) {
    // LOGIC DUYỆT LỚP
    const payload = {
      coachId: emptyDraftForm.coachId || 0, // 0 nếu chưa có GV
      timeSlot: emptyDraftForm.startTime || emptyDraftForm.timeSlot // Truyền ngày khai giảng chuẩn xuống
    };
    const success = await store.approveDraftClass(currentApprovingDraftId.value, payload);
    if (success) showEmptyDraftDialog.value = false;
  } else {
    // LOGIC TẠO LỚP TRỐNG (Cũ)
    let title = "Khung Trống: ";
    if (isScheduleMode.value) title += `Lịch ${emptyDraftForm.timeSlot}`;
    else title += `Nhóm ${selectedCell.value?.tag_key || 'Chung'}`;

    const payload = { ...emptyDraftForm, title: title };
    const success = await store.createEmptyDraft(payload);
    if (success) showEmptyDraftDialog.value = false;
  }
  
  isSubmittingEmptyDraft.value = false;
};

defineExpose({ openDrawer, openScheduleDrawer, openApproveModal });
</script>

<style scoped>
.kanban-drawer :deep(.el-drawer__body) { padding: 0; background-color: #f9fafb; }
.custom-dialog :deep(.el-dialog__header) { border-bottom: 1px solid #f1f5f9; padding: 20px 24px; margin-bottom: 0; }
.custom-dialog :deep(.el-dialog__body) { padding: 24px; }
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #cbd5e1; }
</style>