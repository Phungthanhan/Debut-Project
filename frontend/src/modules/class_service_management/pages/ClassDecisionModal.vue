<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="emit('update:visible', $event)"
    title="⚠️ Xử lý Lớp Chờ Duyệt (Pending Decision)"
    width="650px"
    destroy-on-close
    center
    class="premium-dialog custom-inherit-font"
  >
    <div v-if="classData" class="px-2 custom-inherit-font">
      <div
        class="bg-gradient-to-r from-amber-50 to-orange-50 border border-orange-200 rounded-2xl p-4 mb-6 flex items-start gap-4 shadow-sm"
      >
        <div
          class="bg-orange-100 p-2 rounded-xl text-orange-500 mt-0.5 shadow-inner"
        >
          <el-icon class="text-2xl"><WarningFilled /></el-icon>
        </div>
        <div>
          <p class="font-extrabold text-slate-800 text-lg tracking-tight">
            {{ classData.title }}
          </p>
          <p class="text-sm text-slate-600 mt-1.5 leading-relaxed">
            Lớp đã quá hạn đăng ký nhưng sĩ số hiện tại (<span
              class="font-bold text-rose-500 bg-rose-50 px-1.5 py-0.5 rounded-md"
              >{{ classData.currentStudents || 0 }}/{{
                classData.targetStudentCount
              }}</span
            >) chưa đạt yêu cầu.
          </p>
        </div>
      </div>

      <p class="text-sm font-bold text-slate-700 mb-4 tracking-wide uppercase">
        Chọn phương án xử lý:
      </p>

      <div class="grid grid-cols-1 gap-4">
        <div
          class="option-card rounded-2xl p-4 cursor-pointer transition-all duration-300 flex items-center gap-4 border-2"
          :class="
            form.action === 'FORCE_OPEN'
              ? 'border-emerald-500 bg-emerald-50 shadow-md ring-2 ring-emerald-100'
              : 'border-slate-100 bg-white hover:border-emerald-200 hover:bg-slate-50'
          "
          @click="form.action = 'FORCE_OPEN'"
        >
          <div
            class="p-2.5 rounded-xl transition-colors"
            :class="
              form.action === 'FORCE_OPEN'
                ? 'bg-emerald-500 text-white shadow-emerald-glow'
                : 'bg-emerald-100 text-emerald-600'
            "
          >
            <el-icon size="22"><CircleCheckFilled /></el-icon>
          </div>
          <div class="flex-1">
            <div class="font-bold text-slate-800 text-base">
              Mở Ép (Force Open)
            </div>
            <div class="text-xs text-slate-500 mt-0.5">
              Chấp nhận thiếu người, cho lớp chạy bình thường.
            </div>
          </div>
          <div v-if="form.action === 'FORCE_OPEN'" class="text-emerald-500">
            <el-icon size="24"><Select /></el-icon>
          </div>
        </div>

        <div
          class="option-card rounded-2xl p-4 cursor-pointer transition-all duration-300 flex items-center gap-4 border-2"
          :class="
            form.action === 'EXTEND'
              ? 'border-indigo-500 bg-indigo-50 shadow-md ring-2 ring-indigo-100'
              : 'border-slate-100 bg-white hover:border-indigo-200 hover:bg-slate-50'
          "
          @click="form.action = 'EXTEND'"
        >
          <div
            class="p-2.5 rounded-xl transition-colors"
            :class="
              form.action === 'EXTEND'
                ? 'bg-indigo-500 text-white shadow-indigo-glow'
                : 'bg-indigo-100 text-indigo-600'
            "
          >
            <el-icon size="22"><Calendar /></el-icon>
          </div>
          <div class="flex-1">
            <div class="font-bold text-slate-800 text-base">
              Gia Hạn (Extend)
            </div>
            <div class="text-xs text-slate-500 mt-0.5">
              Dời ngày Deadline để tuyển thêm học viên.
            </div>
          </div>
          <div v-if="form.action === 'EXTEND'" class="text-indigo-500">
            <el-icon size="24"><Select /></el-icon>
          </div>
        </div>

        <div
          v-if="form.action === 'EXTEND'"
          class="ml-16 p-4 bg-white border border-indigo-100 rounded-xl shadow-sm animate-fade-in relative -mt-2"
        >
          <div
            class="absolute -top-2 left-6 w-4 h-4 bg-white border-t border-l border-indigo-100 transform rotate-45"
          ></div>
          <label
            class="block text-xs font-bold text-slate-700 mb-2 uppercase tracking-wide"
            >Chọn hạn đăng ký mới (*)</label
          >
          <el-date-picker
            v-model="form.newDeadline"
            type="datetime"
            placeholder="Chọn ngày giờ kết thúc tuyển sinh..."
            class="w-full premium-input"
            format="DD/MM/YYYY HH:mm"
            size="large"
            :disabled-date="disabledDate"
            :default-time="new Date(2000, 1, 1, 6, 0, 0)"
          />
        </div>

        <div
          class="option-card rounded-2xl p-4 cursor-pointer transition-all duration-300 flex items-center gap-4 border-2"
          :class="
            form.action === 'CANCEL'
              ? 'border-rose-500 bg-rose-50 shadow-md ring-2 ring-rose-100'
              : 'border-slate-100 bg-white hover:border-rose-200 hover:bg-slate-50'
          "
          @click="form.action = 'CANCEL'"
        >
          <div
            class="p-2.5 rounded-xl transition-colors"
            :class="
              form.action === 'CANCEL'
                ? 'bg-rose-500 text-white shadow-rose-glow'
                : 'bg-rose-100 text-rose-600'
            "
          >
            <el-icon size="22"><CircleCloseFilled /></el-icon>
          </div>
          <div class="flex-1">
            <div class="font-bold text-slate-800 text-base">
              Hủy Lớp (Cancel)
            </div>
            <div class="text-xs text-slate-500 mt-0.5">
              Giải tán lớp, hoàn tiền cho học viên đã đóng.
            </div>
          </div>
          <div v-if="form.action === 'CANCEL'" class="text-rose-500">
            <el-icon size="24"><Select /></el-icon>
          </div>
        </div>

        <div
          v-if="form.action === 'CANCEL'"
          class="ml-16 p-4 bg-white border border-rose-100 rounded-xl shadow-sm animate-fade-in relative -mt-2"
        >
          <div
            class="absolute -top-2 left-6 w-4 h-4 bg-white border-t border-l border-rose-100 transform rotate-45"
          ></div>
          <label
            class="block text-xs font-bold text-slate-700 mb-2 uppercase tracking-wide"
            >Lý do hủy lớp (*)</label
          >
          <el-input
            v-model="form.cancelReason"
            type="textarea"
            :rows="3"
            placeholder="VD: Không đủ sĩ số tối thiểu..."
            class="premium-input"
          />
        </div>
      </div>
    </div>

    <template #footer>
      <div
        class="flex justify-end gap-3 pt-5 border-t border-slate-100 mt-2 custom-inherit-font"
      >
        <el-button
          size="large"
          class="!rounded-xl !font-semibold hover:bg-slate-50"
          @click="emit('update:visible', false)"
          >Đóng</el-button
        >
        <el-button
          type="primary"
          size="large"
          @click="handleSubmit"
          :loading="loading"
          class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none"
          style="background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)"
        >
          Xác nhận xử lý
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus"; // [cite: 26]
import dayjs from "dayjs";
import {
  WarningFilled,
  CircleCheckFilled,
  Calendar,
  CircleCloseFilled,
  Select,
} from "@element-plus/icons-vue"; // [cite: 27]
import { ClassService } from "../services/class.service";

const props = defineProps({ visible: Boolean, classData: Object }); // [cite: 28]
const emit = defineEmits(["update:visible", "success"]);

const loading = ref(false);
const defaultTime = new Date(2000, 1, 1, 23, 59, 59); // [cite: 29]
const form = reactive({ action: "EXTEND", newDeadline: "", cancelReason: "" }); // [cite: 30]

watch(
  () => props.visible,
  (val) => {
    if (val) {
      form.action = "EXTEND";
      form.newDeadline = "";
      form.cancelReason = "";
    }
  },
); // [cite: 31]

// Logic lấy thời gian bắt đầu học từ classData
const getClassStartTime = () => {
  if (!props.classData) return null;
  if (props.classData.schedules && props.classData.schedules.length > 0) {
    const s = props.classData.schedules[0];
    return dayjs(s.startTime || s.start);
  } else if (props.classData.startTime) {
    return dayjs(props.classData.startTime);
  }
  return null;
};

// Vô hiệu hóa các ngày trong quá khứ và các ngày sau khi lớp đã bắt đầu
const disabledDate = (time: Date) => {
  // Chặn ngày trong quá khứ
  if (time.getTime() < Date.now()) {
    return true;
  }
  
  const classStartTime = getClassStartTime();
  if (classStartTime) {
    // Chặn các ngày sau ngày bắt đầu học
    return dayjs(time).isAfter(classStartTime, 'day');
  }
  
  return false;
};

const handleSubmit = async () => {
  if (!props.classData) return; // 

  // Xử lý riêng cho trường hợp EXTEND
  if (form.action === "EXTEND") {
    if (!form.newDeadline) {
      return ElMessage.warning("Vui lòng chọn hạn đăng ký mới!"); // [cite: 33]
    }

    const classStartTime = getClassStartTime();
    const selectedDeadline = dayjs(form.newDeadline);

    // Kiểm tra chính xác đến từng giờ/phút
    if (classStartTime && selectedDeadline.isAfter(classStartTime)) {
      return ElMessage.warning(
        `Hạn đăng ký không được vượt quá thời gian bắt đầu học (${classStartTime.format('DD/MM/YYYY HH:mm')})!`
      );
    }
  }

  if (form.action === "CANCEL" && !form.cancelReason)
    return ElMessage.warning("Vui lòng nhập lý do hủy lớp!"); // [cite: 34]

  loading.value = true;
  try { // [cite: 35]
    const formattedDeadline = form.newDeadline
      ? dayjs(form.newDeadline).format("YYYY-MM-DD HH:mm:ss") // [cite: 36]
      : null;
    const payload = {
      action: form.action,
      newDeadline: formattedDeadline,
      cancelReason: form.cancelReason,
    };
    console.log("🚀 Payload gửi lên Backend:", payload); // 
    await ClassService.handlePendingDecision(props.classData.id, payload);
    ElMessage.success("Xử lý thành công!");
    emit("update:visible", false);
    emit("success");
  } catch (error: any) { // [cite: 38]
    console.error("Lỗi khi xử lý lớp:", error);
    ElMessage.error(
      error.response?.data?.message || "Có lỗi xảy ra khi gửi yêu cầu", // [cite: 39]
    );
  } finally { // [cite: 40]
    loading.value = false;
  }
};
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.animate-fade-in {
  animation: fadeIn 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.shadow-emerald-glow {
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}
.shadow-indigo-glow {
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}
.shadow-rose-glow {
  box-shadow: 0 4px 12px rgba(244, 63, 94, 0.3);
}

:deep(.premium-input .el-input__wrapper),
:deep(.premium-input .el-textarea__inner) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus),
:deep(.premium-input .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #6366f1 inset;
  background-color: #fff;
}
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
  margin-right: 0;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  font-family: inherit !important;
}
</style>
