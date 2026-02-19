<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="emit('update:visible', $event)"
    title="⚠️ Xử lý Lớp Chờ Duyệt (Pending Decision)"
    width="600px"
    destroy-on-close
    center
    class="decision-modal"
  >
    <div v-if="classData" class="px-2">
      <div
        class="bg-orange-50 border border-orange-200 rounded-lg p-3 mb-5 flex items-start gap-3"
      >
        <el-icon class="text-orange-500 text-xl mt-1"
          ><WarningFilled
        /></el-icon>
        <div>
          <p class="font-bold text-gray-800 text-base">{{ classData.title }}</p>
          <p class="text-sm text-gray-600 mt-1">
            Lớp đã quá hạn đăng ký nhưng sĩ số hiện tại (<span
              class="font-bold text-red-600"
              >{{ classData.currentStudents || 0 }}/{{
                classData.targetStudentCount
              }}</span
            >) chưa đạt yêu cầu.
          </p>
        </div>
      </div>

      <p class="text-sm font-medium text-gray-700 mb-3">
        Chọn phương án xử lý:
      </p>

      <div class="grid grid-cols-1 gap-3">
        <div
          class="option-card border-2 rounded-lg p-4 cursor-pointer transition-all hover:shadow-md flex items-center gap-4"
          :class="
            form.action === 'FORCE_OPEN'
              ? 'border-green-500 bg-green-50'
              : 'border-gray-200 bg-white'
          "
          @click="form.action = 'FORCE_OPEN'"
        >
          <div class="p-2 rounded-full bg-green-100 text-green-600">
            <el-icon size="20"><CircleCheckFilled /></el-icon>
          </div>
          <div>
            <div class="font-bold text-gray-800">Mở Ép (Force Open)</div>
            <div class="text-xs text-gray-500">
              Chấp nhận thiếu người, cho lớp chạy bình thường.
            </div>
          </div>
          <div
            v-if="form.action === 'FORCE_OPEN'"
            class="ml-auto text-green-600"
          >
            <el-icon><Select /></el-icon>
          </div>
        </div>

        <div
          class="option-card border-2 rounded-lg p-4 cursor-pointer transition-all hover:shadow-md flex items-center gap-4"
          :class="
            form.action === 'EXTEND'
              ? 'border-blue-500 bg-blue-50'
              : 'border-gray-200 bg-white'
          "
          @click="form.action = 'EXTEND'"
        >
          <div class="p-2 rounded-full bg-blue-100 text-blue-600">
            <el-icon size="20"><Calendar /></el-icon>
          </div>
          <div>
            <div class="font-bold text-gray-800">Gia Hạn (Extend)</div>
            <div class="text-xs text-gray-500">
              Dời ngày Deadline để tuyển thêm học viên.
            </div>
          </div>
          <div v-if="form.action === 'EXTEND'" class="ml-auto text-blue-600">
            <el-icon><Select /></el-icon>
          </div>
        </div>

        <div
          v-if="form.action === 'EXTEND'"
          class="ml-14 p-3 bg-white border border-blue-200 rounded-md shadow-sm animate-fade-in"
        >
          <label class="block text-xs font-bold text-gray-700 mb-1"
            >Chọn hạn đăng ký mới (*)</label
          >
          <el-date-picker
            v-model="form.newDeadline"
            type="datetime"
            placeholder="Chọn ngày giờ kết thúc tuyển sinh"
            class="w-full"
            format="DD/MM/YYYY HH:mm"
            :default-time="defaultTime"
          />
        </div>

        <div
          class="option-card border-2 rounded-lg p-4 cursor-pointer transition-all hover:shadow-md flex items-center gap-4"
          :class="
            form.action === 'CANCEL'
              ? 'border-red-500 bg-red-50'
              : 'border-gray-200 bg-white'
          "
          @click="form.action = 'CANCEL'"
        >
          <div class="p-2 rounded-full bg-red-100 text-red-600">
            <el-icon size="20"><CircleCloseFilled /></el-icon>
          </div>
          <div>
            <div class="font-bold text-gray-800">Hủy Lớp (Cancel)</div>
            <div class="text-xs text-gray-500">
              Giải tán lớp, hoàn tiền cho học viên đã đóng.
            </div>
          </div>
          <div v-if="form.action === 'CANCEL'" class="ml-auto text-red-600">
            <el-icon><Select /></el-icon>
          </div>
        </div>

        <div
          v-if="form.action === 'CANCEL'"
          class="ml-14 p-3 bg-white border border-red-200 rounded-md shadow-sm animate-fade-in"
        >
          <label class="block text-xs font-bold text-gray-700 mb-1"
            >Lý do hủy lớp (*)</label
          >
          <el-input
            v-model="form.cancelReason"
            type="textarea"
            rows="2"
            placeholder="VD: Không đủ sĩ số tối thiểu..."
          />
        </div>
      </div>
    </div>

    <template #footer>
      <span class="dialog-footer flex justify-end gap-3 pt-4 border-t mt-4">
        <el-button @click="emit('update:visible', false)">Đóng</el-button>
        <el-button
          type="primary"
          @click="handleSubmit"
          :loading="loading"
          class="px-6"
        >
          Xác nhận xử lý
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import dayjs from "dayjs";
import {
  WarningFilled,
  CircleCheckFilled,
  Calendar,
  CircleCloseFilled,
  Select,
} from "@element-plus/icons-vue";
import { ClassService } from "../services/class.service"; // Đảm bảo đường dẫn đúng

// Props & Emits
const props = defineProps({
  visible: Boolean,
  classData: Object, // Dữ liệu lớp học được truyền vào
});

const emit = defineEmits(["update:visible", "success"]);

// State
const loading = ref(false);
const defaultTime = new Date(2000, 1, 1, 23, 59, 59); // Mặc định chọn giờ là cuối ngày
const form = reactive({
  action: "EXTEND", // Mặc định
  newDeadline: "",
  cancelReason: "",
});

// Reset form khi mở modal
watch(
  () => props.visible,
  (val) => {
    if (val) {
      form.action = "EXTEND";
      form.newDeadline = "";
      form.cancelReason = "";
    }
  },
);

// Submit Logic
// Submit Logic
const handleSubmit = async () => {
  if (!props.classData) return;

  // 1. Validate dữ liệu đầu vào
  if (form.action === "EXTEND" && !form.newDeadline) {
    return ElMessage.warning("Vui lòng chọn hạn đăng ký mới!");
  }
  if (form.action === "CANCEL" && !form.cancelReason) {
    return ElMessage.warning("Vui lòng nhập lý do hủy lớp!");
  }

  loading.value = true;
  try {
    // 2. Format ngày tháng về chuỗi "YYYY-MM-DD HH:mm:ss" 
    // Việc này giúp tránh bị Axios tự động chuyển về giờ UTC (lệch 7 tiếng)
    const formattedDeadline = form.newDeadline 
      ? dayjs(form.newDeadline).format("YYYY-MM-DD HH:mm:ss") 
      : null;

    // 3. Chuẩn bị Payload
    const payload = {
      action: form.action,
      newDeadline: formattedDeadline, // Gửi chuỗi "2026-02-28 23:59:59"
      cancelReason: form.cancelReason,
    };

    // Debug để kiểm tra giá trị thực tế gửi đi trong Console
    console.log("🚀 Payload gửi lên Backend:", payload);

    // 4. Gọi API xử lý
    await ClassService.handlePendingDecision(props.classData.id, payload);

    // 5. Xử lý sau khi thành công
    ElMessage.success("Xử lý thành công!");
    emit("update:visible", false); // Đóng modal
    emit("success");               // Báo cho component cha reload lại danh sách
  } catch (error: any) {
    console.error("Lỗi khi xử lý lớp:", error);
    ElMessage.error(error.response?.data?.message || "Có lỗi xảy ra khi gửi yêu cầu");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-in-out;
}
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
