<script setup lang="ts">
import { ref } from "vue";
import { ElMessage } from 'element-plus';
import { Plus, Calendar, Clock, Right, CloseBold, Timer } from '@element-plus/icons-vue';

// 👇 IMPORT STORE
import { useInstructorStore } from "@/modules/teaching_management/stores/instructor.store";

const store = useInstructorStore();
const loading = ref(false); // Local loading state để control nút bấm

interface TimeSlot {
  id: number;
  date: string;
  startTime: string;
  endTime: string;
}

const slots = ref<TimeSlot[]>([
  { id: Date.now(), date: "", startTime: "08:00", endTime: "17:00" }
]);

// 1. Hàm kiểm tra ngày quá khứ
const shouldDisableDate = (time: Date) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return time.getTime() < today.getTime();
};

const addSlot = () => {
  slots.value.push({
    id: Date.now(),
    date: "",
    startTime: "08:00",
    endTime: "17:00"
  });
};

const removeSlot = (idToRemove: number) => {
  slots.value = slots.value.filter(slot => slot.id !== idToRemove);
};

// --- HÀM KIỂM TRA TRÙNG LẶP (ĐÃ TỐI ƯU) ---
const checkOverlaps = (slotList: TimeSlot[]) => {
  const slotsByDate: Record<string, TimeSlot[]> = {};
  
  for (const s of slotList) {
    if (!s.date) continue;
    if (!slotsByDate[s.date]) slotsByDate[s.date] = [];
    slotsByDate[s.date]!.push(s);
  }

  for (const date in slotsByDate) {
    // Sắp xếp các slot trong ngày theo giờ bắt đầu
    const dailySlots = (slotsByDate[date] || []).sort((a, b) => a.startTime.localeCompare(b.startTime));

    for (let i = 0; i < dailySlots.length - 1; i++) {
      const current = dailySlots[i];
      const next = dailySlots[i + 1];

      // Logic check trùng: Nếu giờ Bắt đầu của cái sau < giờ Kết thúc của cái trước
      if (next && current && next.startTime < current.endTime) {
         ElMessage.error(`Lỗi trùng lịch ngày ${date}: Khung ${current.startTime}-${current.endTime} bị trùng với ${next.startTime}-${next.endTime}`);
         return false;
      }
    }
  }
  return true;
};

const submitAvailability = async () => {
  if (slots.value.length === 0) {
    ElMessage.warning("Vui lòng thêm ít nhất một khung giờ.");
    return;
  }

   const today = new Date();
  const todayStr = today.toISOString().split('T')[0] ?? "";

  // 1. Validate Chi tiết từng Slot
  for (const s of slots.value) {
    if (!s.date || !s.startTime || !s.endTime) {
      ElMessage.error("Vui lòng điền đầy đủ thông tin (Ngày, Giờ bắt đầu, Giờ kết thúc).");
      return;
    }
    if (s.date < todayStr) {
      ElMessage.error(`Ngày ${s.date} không hợp lệ (Không được chọn quá khứ).`);
      return;
    }
    if (s.startTime >= s.endTime) {
      ElMessage.error(`Lỗi ngày ${s.date}: Giờ kết thúc phải sau giờ bắt đầu.`);
      return;
    }
    
    // [ADD] Validate thời lượng tối thiểu (VD: 30 phút)
    // Lý do: Tránh giảng viên đăng ký lịch ảo 1-5 phút
    const start = new Date(`2000-01-01T${s.startTime}`);
    const end = new Date(`2000-01-01T${s.endTime}`);
    const diffMinutes = (end.getTime() - start.getTime()) / 60000;
    if (diffMinutes < 30) {
        ElMessage.error(`Lỗi ngày ${s.date}: Khung giờ phải dài ít nhất 30 phút.`);
        return;
    }
  }

  // 2. Check trùng lặp
  if (!checkOverlaps(slots.value)) return;

  // 3. Gọi Store Action
  loading.value = true;
  
  // Sắp xếp lại payload cho đẹp trước khi gửi
  const sortedSlots = [...slots.value].sort((a, b) => {
      if (a.date !== b.date) return a.date.localeCompare(b.date);
      return a.startTime.localeCompare(b.startTime);
  });

  const payload = sortedSlots.map(s => ({
      startTime: `${s.date}T${s.startTime}:00`,
      endTime: `${s.date}T${s.endTime}:00`
  }));

  const success = await store.registerAvailability(payload);
  
  if (success) {
      // Reset form về mặc định
      slots.value = [{ id: Date.now(), date: "", startTime: "08:00", endTime: "17:00" }];
  }
  loading.value = false;
};
</script>

<template>
  <div class="w-full h-full bg-gray-50 p-6 lg:p-8">
    <div class="max-w-7xl mx-auto mb-8 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div>
        <h1 class="text-2xl md:text-3xl font-bold text-gray-800 flex items-center gap-3">
          <el-icon class="text-blue-600"><Timer /></el-icon>
          Đăng Ký Lịch Rảnh Linh Hoạt
        </h1>
        <p class="text-gray-500 mt-2 text-base">
          Chọn ngày và nhập chính xác khoảng thời gian bạn có thể dạy.
        </p>
      </div>

      <div class="flex gap-3 w-full md:w-auto">
        <el-button v-if="slots.length > 0" size="large" type="success"
          class="!px-8 !font-bold !h-12 !text-base flex-1 md:flex-none" :loading="loading" @click="submitAvailability">
          Lưu {{ slots.length }} Khung Giờ
        </el-button>
        <el-button type="primary" size="large"
          class="!px-6 !font-bold !h-12 !text-base !bg-blue-600 flex-1 md:flex-none" @click="addSlot">
          <el-icon class="mr-2"><Plus /></el-icon> Thêm Mới
        </el-button>
      </div>
    </div>

    <div class="max-w-7xl mx-auto grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
      <transition-group name="list">
        <div v-for="(slot, index) in slots" :key="slot.id"
          class="bg-white rounded-xl shadow-sm border border-gray-200 p-5 relative group hover:shadow-md transition-all duration-300">
          <button
            class="absolute top-3 right-3 text-gray-300 hover:text-red-500 transition-colors p-1 rounded-full hover:bg-red-50 z-10"
            @click="removeSlot(slot.id)" title="Xóa thẻ này">
            <el-icon size="20"><CloseBold /></el-icon>
          </button>

          <div class="text-xs font-bold text-gray-400 mb-4 uppercase tracking-wider">
            Khung giờ #{{ slots.length - index }}
          </div>

          <div class="mb-5">
            <label class="flex items-center gap-2 text-sm font-bold text-gray-700 mb-2">
              <el-icon class="text-blue-500"><Calendar /></el-icon> Ngày rảnh
            </label>
            <el-date-picker v-model="slot.date" type="date" placeholder="Chọn ngày tương lai" value-format="YYYY-MM-DD"
              format="DD/MM/YYYY" class="!w-full custom-datepicker" :clearable="false"
              :disabled-date="shouldDisableDate" />
          </div>

          <div>
            <label class="flex items-center gap-2 text-sm font-bold text-gray-700 mb-2">
              <el-icon class="text-green-500"><Clock /></el-icon> Khoảng thời gian
            </label>
            <div class="flex items-center gap-3 bg-blue-50 p-3 rounded-lg border border-blue-100">
              <div class="flex-1">
                <span class="block text-xs text-gray-500 mb-1 ml-1">Bắt đầu</span>
                <el-time-picker v-model="slot.startTime" format="HH:mm" value-format="HH:mm" placeholder="08:00"
                  class="!w-full" :clearable="false" />
              </div>
              <el-icon class="text-blue-400 mt-4 shrink-0" size="18"><Right /></el-icon>
              <div class="flex-1">
                <span class="block text-xs text-gray-500 mb-1 ml-1">Kết thúc</span>
                <el-time-picker v-model="slot.endTime" format="HH:mm" value-format="HH:mm" placeholder="17:00"
                  class="!w-full" :clearable="false" />
              </div>
            </div>
          </div>
        </div>
      </transition-group>
    </div>

    <div v-if="slots.length === 0"
      class="text-center py-20 text-gray-400 bg-white rounded-xl border-2 border-dashed border-gray-200 max-w-7xl mx-auto">
      <el-icon size="60" class="mb-4 text-gray-300"><Timer /></el-icon>
      <p class="text-lg">Bạn chưa thêm khung giờ nào.</p>
      <el-button type="primary" class="mt-4" @click="addSlot">Thêm ngay</el-button>
    </div>
  </div>
</template>

<style scoped>
.list-enter-active, .list-leave-active { transition: all 0.3s ease; }
.list-enter-from, .list-leave-to { opacity: 0; transform: translateY(20px); }
:deep(.custom-datepicker .el-input__wrapper), :deep(.el-time-picker .el-input__wrapper) {
  box-shadow: none !important; border: 1px solid #dcdfe6; background-color: #f9fafb; transition: all 0.2s;
}
:deep(.custom-datepicker .el-input__wrapper:hover), :deep(.custom-datepicker.is-focus .el-input__wrapper),
:deep(.el-time-picker .el-input__wrapper:hover), :deep(.el-time-picker.is-focus .el-input__wrapper) {
  border-color: #3b82f6; background-color: #fff;
}
</style>