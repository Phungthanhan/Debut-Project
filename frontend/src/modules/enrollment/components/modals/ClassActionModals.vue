<script setup lang="ts">
import { ref } from 'vue';
import { EnrollmentAPI } from '../../services/api';
import { ElMessage } from 'element-plus';
import { 
  Loader2, AlertCircle, CalendarDays, Clock, User, 
  CheckCircle2, AlertTriangle, RefreshCcw, DollarSign, Sparkles 
} from 'lucide-vue-next';

// Sự kiện để báo cho Component cha (Tab) biết cần tải lại danh sách lớp sau khi xử lý xong
const emit = defineEmits(['refresh']);

const formatDateTime = (isoStr: string) => {
  if (!isoStr) return "Đang cập nhật";
  const d = new Date(isoStr);
  return `${d.getHours()}:${d.getMinutes().toString().padStart(2, "0")} - ${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
};

// ==========================================
// 1. STATE & LOGIC: ĐỔI LỊCH HỌC (RESCHEDULE)
// ==========================================
const showRescheduleModal = ref(false);
const currentParticipationForReschedule = ref<any>(null);
const availableClasses = ref<any[]>([]);
const isLoadingAvailableClasses = ref(false);
const selectedNewClassId = ref<number | null>(null);
const isSubmittingReschedule = ref(false);

const openRescheduleModal = async (classItem: any) => {
  currentParticipationForReschedule.value = classItem;
  showRescheduleModal.value = true;
  selectedNewClassId.value = null;
  isLoadingAvailableClasses.value = true;

  try {
    const res: any = await EnrollmentAPI.getAvailableClassesForReschedule(classItem.participationId);
    const data = res.data?.result || res.result;
    
    if (data) {
      availableClasses.value = data.filter((cls: any) => {
        const isFuture = cls.startDate && new Date(cls.startDate).getTime() > Date.now();
        const isOpen = cls.status === 'OPEN';
        return isFuture && isOpen;
      });
    } else {
      availableClasses.value = [];
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Không thể tải danh sách lớp khả dụng.");
    availableClasses.value = [];
  } finally {
    isLoadingAvailableClasses.value = false;
  }
};

const submitReschedule = async () => {
  if (!selectedNewClassId.value) return;
  const TWO_HOURS_IN_MS = 2 * 60 * 60 * 1000;
  const timeUntilClass = currentParticipationForReschedule.value.startTime 
    ? new Date(currentParticipationForReschedule.value.startTime).getTime() - Date.now() 
    : 0;
  
  if (timeUntilClass > 0 && timeUntilClass < TWO_HOURS_IN_MS) {
    ElMessage.warning("Bạn chỉ có thể đổi lịch ít nhất 2 tiếng trước khi lớp hiện tại bắt đầu!");
    return;
  }

  isSubmittingReschedule.value = true;
  try {
    await EnrollmentAPI.rescheduleClass(
        currentParticipationForReschedule.value.participationId, 
        selectedNewClassId.value
    );
    ElMessage.success("Đổi lịch học thành công!");
    showRescheduleModal.value = false;
    emit('refresh');
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Đổi lịch thất bại. Vui lòng thử lại!");
  } finally {
    isSubmittingReschedule.value = false;
  }
};

// ==========================================
// 2. STATE & LOGIC: XỬ LÝ LỚP HỦY (RESOLUTION)
// ==========================================
const showResolutionDialog = ref(false);
const selectedPendingClass = ref<any>(null);
const isResolving = ref(false);

const openResolutionDialog = (cls: any) => {
  selectedPendingClass.value = cls;
  showResolutionDialog.value = true;
};

const handleRefund = async () => {
  try {
    isResolving.value = true;
    const targetId = selectedPendingClass.value.participationId || selectedPendingClass.value.id;

    if (!targetId) {
      return ElMessage.error("Không tìm thấy ID đăng ký của lớp học này!");
    }

    await EnrollmentAPI.resolveRefund(targetId);
    ElMessage.success("Đã hoàn tiền vào ví thành công!");
    showResolutionDialog.value = false;
    emit('refresh');
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Lỗi hoàn tiền");
  } finally {
    isResolving.value = false;
  }
};

// ==========================================
// 3. STATE & LOGIC: CHUYỂN LỚP (TRANSFER)
// ==========================================
const showTransferModal = ref(false);
const transferClasses = ref<any[]>([]);
const isLoadingTransferClasses = ref(false);
const selectedTransferClassId = ref<number | null>(null);
const isSubmittingTransfer = ref(false);

const handleTransfer = async () => {
  const targetId = selectedPendingClass.value.participationId || selectedPendingClass.value.id;
  if (!targetId) {
    return ElMessage.error("Không tìm thấy ID đăng ký của lớp học này!");
  }

  showResolutionDialog.value = false;
  showTransferModal.value = true;
  selectedTransferClassId.value = null;
  isLoadingTransferClasses.value = true;

  try {
    const res: any = await EnrollmentAPI.getAvailableClassesForReschedule(targetId);
    const data = res.data?.result || res.result;
    
    if (data) {
      transferClasses.value = data.filter((cls: any) => {
        const isFuture = cls.startDate && new Date(cls.startDate).getTime() > Date.now();
        const isOpen = cls.status === 'OPEN';
        return isFuture && isOpen;
      });
    }
  } catch (error: any) {
    ElMessage.error("Không thể tải danh sách lớp học mới.");
  } finally {
    isLoadingTransferClasses.value = false;
  }
};

const submitTransfer = async () => {
  if (!selectedTransferClassId.value) return;

  const targetId = selectedPendingClass.value.participationId || selectedPendingClass.value.id;
  isSubmittingTransfer.value = true;
  try {
    await EnrollmentAPI.resolveTransfer(targetId, selectedTransferClassId.value);
    ElMessage.success("Đã chuyển bạn sang lớp học mới thành công!");
    showTransferModal.value = false;
    emit('refresh');
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Lỗi khi chuyển lớp.");
  } finally {
    isSubmittingTransfer.value = false;
  }
};

// Expose các hàm để Component Cha (Tab) có thể gọi
defineExpose({
  openRescheduleModal,
  openResolutionDialog
});
</script>

<template>
  <div>
    <!-- 1. DIALOG QUYẾT ĐỊNH XỬ LÝ LỚP HỦY -->
    <el-dialog v-model="showResolutionDialog" title="Cập nhật quan trọng về lớp học" width="600px" class="premium-dialog" destroy-on-close>
      <div class="px-2 pb-4">
        <div class="bg-red-50 p-4 rounded-xl border border-red-100 flex items-start gap-4 mb-6">
          <div class="w-10 h-10 rounded-full bg-red-100 text-red-600 flex items-center justify-center shrink-0">
            <AlertTriangle class="w-5 h-5" />
          </div>
          <div>
            <h4 class="font-bold text-red-900 text-base mb-1">
              Lớp học này đã bị hủy/thay đổi!
            </h4>
            <p class="text-sm text-red-700 leading-relaxed">
              Chúng tôi rất tiếc vì sự bất tiện này. Lớp học
              <b>{{ selectedPendingClass?.title }}</b> đã bị điều chỉnh kế hoạch. Để đảm bảo quyền lợi, vui lòng chọn một trong hai phương án dưới đây.
            </p>
          </div>
        </div>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="border-2 border-blue-100 hover:border-blue-500 bg-white rounded-2xl p-5 cursor-pointer transition-all group hover:shadow-lg hover:-translate-y-1" @click="handleTransfer">
            <div class="w-12 h-12 bg-blue-50 text-blue-600 rounded-xl flex items-center justify-center mb-4 group-hover:bg-blue-600 group-hover:text-white transition-colors">
              <RefreshCcw class="w-6 h-6" />
            </div>
            <h5 class="font-bold text-slate-800 text-lg mb-2">Đổi sang lớp khác</h5>
            <p class="text-sm text-slate-500">Xem danh sách các lớp học cùng chủ đề nhưng khác thời gian/giảng viên và chuyển ngay.</p>
          </div>

          <div class="border-2 border-emerald-100 hover:border-emerald-500 bg-white rounded-2xl p-5 cursor-pointer transition-all group hover:shadow-lg hover:-translate-y-1 relative" @click="handleRefund">
            <div v-if="isResolving" class="absolute inset-0 bg-white/80 rounded-2xl flex items-center justify-center z-10">
              <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-emerald-600"></div>
            </div>
            <div class="w-12 h-12 bg-emerald-50 text-emerald-600 rounded-xl flex items-center justify-center mb-4 group-hover:bg-emerald-600 group-hover:text-white transition-colors">
              <DollarSign class="w-6 h-6" />
            </div>
            <h5 class="font-bold text-slate-800 text-lg mb-2">Hoàn tiền vào ví</h5>
            <p class="text-sm text-slate-500">Toàn bộ học phí sẽ được hoàn trả ngay lập tức vào Ví GoalIn để bạn có thể sử dụng sau.</p>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 2. MODAL CHUYỂN LỚP (TRANSFER) -->
    <el-dialog v-model="showTransferModal" title="Chọn lớp học thay thế" width="650px" class="premium-dialog" destroy-on-close>
      <div class="bg-blue-50 text-blue-700 p-3 rounded-xl text-sm mb-4 flex gap-2 border border-blue-200">
         <Sparkles class="w-5 h-5 shrink-0" />
         <p>Chọn một lớp học khác cùng chương trình để tiếp tục lộ trình học tập của bạn (Miễn phí).</p>
      </div>

      <div v-if="isLoadingTransferClasses" class="flex flex-col items-center justify-center p-8">
         <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
         <p class="text-gray-500">Đang tìm các lớp học phù hợp...</p>
      </div>
      
      <div v-else-if="transferClasses.length === 0" class="text-center p-10 bg-gray-50 rounded-2xl border border-dashed border-gray-300">
         <CalendarDays class="w-12 h-12 text-gray-300 mx-auto mb-3" />
         <h4 class="font-bold text-gray-700">Chưa có lớp học thay thế</h4>
         <p class="text-sm text-gray-500 mt-1">Hiện không có lớp nào đang mở cho chương trình này. Vui lòng chọn "Hoàn tiền".</p>
      </div>
      
      <div v-else class="space-y-4 max-h-[50vh] overflow-y-auto custom-scrollbar pr-2 pt-2">
         <div v-for="cls in transferClasses" :key="cls.id" 
              class="border-2 rounded-xl p-4 flex justify-between items-center cursor-pointer transition-all hover:shadow-md"
              :class="selectedTransferClassId === cls.id ? 'border-indigo-500 bg-indigo-50/50' : 'border-gray-200 bg-white hover:border-indigo-300'"
              @click="selectedTransferClassId = cls.id">
            <div class="flex-1">
               <h4 class="font-bold text-gray-900 mb-2">{{ cls.title }}</h4>
               <div class="space-y-1.5">
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <CalendarDays class="w-4 h-4 text-gray-400"/> 
                       Khai giảng: <strong class="text-gray-800">{{ formatDateTime(cls.startDate) }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <Clock class="w-4 h-4 text-gray-400"/> 
                       Lịch học: <strong>{{ cls.scheduleTime || 'Đang cập nhật' }}</strong>
                   </p>
               </div>
            </div>
            <div class="shrink-0">
               <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors"
                    :class="selectedTransferClassId === cls.id ? 'border-indigo-500 bg-indigo-500' : 'border-gray-300'">
                  <CheckCircle2 v-if="selectedTransferClassId === cls.id" class="w-4 h-4 text-white" />
               </div>
            </div>
         </div>
      </div>
      
      <template #footer>
         <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
             <el-button @click="showTransferModal = false" class="!rounded-xl">Quay lại</el-button>
             <el-button type="primary" 
                        class="!rounded-xl !px-6 font-bold bg-indigo-600 border-none" 
                        :disabled="!selectedTransferClassId" 
                        :loading="isSubmittingTransfer" 
                        @click="submitTransfer">
                Xác nhận chuyển lớp
             </el-button>
         </div>
      </template>
    </el-dialog>

    <!-- 3. MODAL ĐỔI LỊCH HỌC (RESCHEDULE) -->
    <el-dialog v-model="showRescheduleModal" title="Đổi lịch học" width="650px" class="premium-dialog" destroy-on-close>
      <div class="bg-orange-50 text-orange-700 p-3 rounded-xl text-sm mb-4 flex gap-2 border border-orange-200">
         <AlertCircle class="w-5 h-5 shrink-0" />
         <p><strong>Lưu ý:</strong> Bạn chỉ có thể thực hiện đổi lịch ít nhất <strong>2 tiếng</strong> trước khi lớp học hiện tại diễn ra.</p>
      </div>
      
      <div v-if="isLoadingAvailableClasses" class="flex flex-col items-center justify-center p-8">
         <Loader2 class="w-10 h-10 animate-spin text-blue-500 mb-3" />
         <p class="text-gray-500">Đang tìm các lớp học phù hợp...</p>
      </div>
      
      <div v-else-if="availableClasses.length === 0" class="text-center p-10 bg-gray-50 rounded-2xl border border-dashed border-gray-300">
         <CalendarDays class="w-12 h-12 text-gray-300 mx-auto mb-3" />
         <h4 class="font-bold text-gray-700">Chưa có lớp học nào khả dụng</h4>
         <p class="text-sm text-gray-500 mt-1">Hiện tại chưa có lớp học nào khác cùng chương trình. Vui lòng quay lại sau!</p>
      </div>
      
      <div v-else class="space-y-4 max-h-[50vh] overflow-y-auto custom-scrollbar pr-2 pt-2">
         <div class="bg-blue-50 text-blue-700 p-3 rounded-xl text-sm mb-4 flex gap-2">
             <AlertCircle class="w-5 h-5 shrink-0" />
             <p>Bạn đang đổi lịch cho: <strong>{{ currentParticipationForReschedule?.title }}</strong></p>
         </div>

         <div v-for="cls in availableClasses" :key="cls.id" 
              class="border-2 rounded-xl p-4 flex justify-between items-center cursor-pointer transition-all hover:shadow-md"
              :class="selectedNewClassId === cls.id ? 'border-blue-500 bg-blue-50/50' : 'border-gray-200 bg-white hover:border-blue-300'"
              @click="selectedNewClassId = cls.id">
            <div class="flex-1">
               <h4 class="font-bold text-gray-900 mb-2">{{ cls.title }}</h4>
               <div class="space-y-1.5">
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <CalendarDays class="w-4 h-4 text-gray-400"/> 
                       Khai giảng: <strong class="text-gray-800">{{ formatDateTime(cls.startDate) }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <Clock class="w-4 h-4 text-gray-400"/> 
                       Lịch học: <strong>{{ cls.scheduleTime || 'Đang cập nhật' }}</strong>
                   </p>
                   <p class="text-sm text-gray-600 flex items-center gap-2">
                       <User class="w-4 h-4 text-gray-400"/> 
                       Giảng viên: <strong>{{ cls.instructorName }}</strong>
                   </p>
               </div>
            </div>
            <div class="shrink-0 flex flex-col items-end gap-3 pl-4 border-l border-gray-100">
               <div class="w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors"
                    :class="selectedNewClassId === cls.id ? 'border-blue-500 bg-blue-500' : 'border-gray-300'">
                  <CheckCircle2 v-if="selectedNewClassId === cls.id" class="w-4 h-4 text-white" />
               </div>
               <span class="text-xs font-medium px-2 py-1 rounded-md" 
                     :class="cls.remainingSlots > 5 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'">
                   Còn {{ cls.remainingSlots }} chỗ
               </span>
            </div>
         </div>
      </div>
      
      <template #footer>
         <div class="flex justify-end gap-3 pt-4 border-t border-gray-100">
             <el-button @click="showRescheduleModal = false" class="!rounded-xl">Hủy bỏ</el-button>
             <el-button type="primary" 
                        class="!rounded-xl !px-6 font-bold" 
                        :disabled="!selectedNewClassId" 
                        :loading="isSubmittingReschedule" 
                        @click="submitReschedule">
                Xác nhận đổi lịch
             </el-button>
         </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>