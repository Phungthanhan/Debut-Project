<!-- frontend/src/modules/class_preparation/pages/TeachingSchedulePage.vue -->
<template>
  <div class="p-6 bg-gray-50 min-h-screen font-sans">
    <div class="mb-8">
      <div
        class="flex flex-col md:flex-row justify-between items-start md:items-end gap-6 mb-6"
      >
        <div>
          <h1 class="text-3xl font-extrabold text-gray-800 tracking-tight">
            Lịch trình giảng dạy
          </h1>
          <p class="text-gray-500 mt-1">
            Quản lý các lớp học và phiên coaching của bạn.
          </p>
        </div>

        <div
          class="flex flex-col items-end gap-3 bg-white p-2 rounded-lg shadow-sm border border-gray-100"
        >
          <div class="flex items-center gap-2">
            <el-radio-group
              v-model="viewMode"
              size="default"
              @change="handleViewModeChange"
            >
              <el-radio-button value="day">Theo Ngày</el-radio-button>
              <el-radio-button value="range">Theo Kỳ</el-radio-button>
            </el-radio-group>

            <div class="w-px h-6 bg-gray-200 mx-1"></div>

            <template v-if="viewMode === 'day'">
              <el-button-group>
                <el-button :icon="ArrowLeft" @click="changeDate(-1)" />
                <el-button @click="selectDate(new Date())" class="font-medium"
                  >Hôm nay</el-button
                >
                <el-button :icon="ArrowRight" @click="changeDate(1)" />
              </el-button-group>
              <el-date-picker
                v-model="selectedDate"
                type="date"
                :clearable="false"
                format="DD/MM/YYYY"
                @change="fetchSchedule"
                style="width: 140px"
              />
            </template>

            <template v-else>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                unlink-panels
                range-separator="-"
                start-placeholder="Bắt đầu"
                end-placeholder="Kết thúc"
                :shortcuts="rangeShortcuts"
                format="DD/MM/YYYY"
                @change="fetchSchedule"
                style="width: 260px"
              />
            </template>

            <el-button
              :loading="loading"
              @click="fetchSchedule"
              circle
              type="primary"
              plain
            >
              <el-icon><Refresh /></el-icon>
            </el-button>
          </div>
        </div>
      </div>

      <div class="grid grid-cols-2 lg:grid-cols-5 gap-4 mb-2">
        <div class="col-span-2 lg:col-span-1 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl p-4 text-white shadow-lg shadow-indigo-200">
          <div class="text-indigo-100 text-sm font-medium mb-1">
            Tổng slot dạy
          </div>
          <div class="text-3xl font-bold">{{ stats.total }}</div>
        </div>
        
        <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">
              Lớp / Workshop
            </div>
            <div class="text-2xl font-bold text-gray-800">
              {{ stats.classCount }}
            </div>
          </div>
          <div class="w-10 h-10 rounded-full bg-blue-50 text-blue-600 flex items-center justify-center">
            <el-icon size="20"><Reading /></el-icon>
          </div>
        </div>

        <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <div class="text-gray-500 text-[10px] font-bold uppercase tracking-wider mb-1">
              Coaching Group
            </div>
            <div class="text-2xl font-bold text-gray-800">
              {{ stats.groupCoachingCount }}
            </div>
          </div>
          <div class="w-10 h-10 rounded-full bg-teal-50 text-teal-600 flex items-center justify-center">
            <el-icon size="20"><Connection /></el-icon>
          </div>
        </div>

        <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">
              Coaching 1-1
            </div>
            <div class="text-2xl font-bold text-gray-800">
              {{ stats.coachingCount }}
            </div>
          </div>
          <div class="w-10 h-10 rounded-full bg-orange-50 text-orange-600 flex items-center justify-center">
            <el-icon size="20"><ChatDotRound /></el-icon>
          </div>
        </div>
        
        <div class="bg-white rounded-xl p-4 border border-gray-100 shadow-sm flex items-center justify-between">
          <div>
            <div class="text-gray-500 text-xs font-bold uppercase tracking-wider mb-1">
              Giờ giảng dạy
            </div>
            <div class="text-2xl font-bold text-gray-800">
              ~{{ stats.hours }}h
            </div>
          </div>
          <div class="w-10 h-10 rounded-full bg-green-50 text-green-600 flex items-center justify-center">
            <el-icon size="20"><Timer /></el-icon>
          </div>
        </div>
      </div>

      <div
        v-if="pendingInvitations.length > 0"
        class="mt-4 bg-yellow-50 border-l-4 border-yellow-400 p-4 rounded-lg shadow-sm flex items-center justify-between animate-fade-in"
      >
        <div class="flex items-center gap-3">
          <div
            class="w-10 h-10 bg-yellow-100 text-yellow-600 rounded-full flex items-center justify-center"
          >
            <el-icon size="22"><BellFilled /></el-icon>
          </div>
          <div>
            <h3 class="font-bold text-yellow-800 text-lg">
              Bạn có {{ pendingInvitations.length }} lời mời dạy thay đang chờ!
            </h3>
            <p class="text-yellow-700 text-sm">
              Hãy kiểm tra và hỗ trợ đồng nghiệp nếu bạn có thể sắp xếp được
              thời gian nhé.
            </p>
          </div>
        </div>
        <el-button
          type="warning"
          @click="showSubstituteDialog = true"
          class="font-bold shadow-md"
        >
          Xem chi tiết
        </el-button>
      </div>
    </div>

    <el-dialog
      v-model="showSubstituteDialog"
      title="🆘 Lời Mời Dạy Thay (SOS)"
      width="600px"
      destroy-on-close
    >
      <div
        v-if="pendingInvitations.length === 0"
        class="text-center py-8 text-gray-500"
      >
        Bạn đã xử lý hết các lời mời. Cảm ơn bạn!
      </div>

      <div
        v-else
        class="space-y-4 max-h-[60vh] overflow-y-auto pr-2 custom-scrollbar"
      >
        <div
          v-for="inv in pendingInvitations"
          :key="inv.requestId"
          class="bg-white border border-gray-200 p-4 rounded-xl shadow-sm hover:shadow-md transition-shadow relative overflow-hidden"
        >
          <div class="absolute top-0 left-0 w-1.5 h-full bg-yellow-400"></div>
          <div class="pl-3">
            <h4 class="font-bold text-lg text-gray-800 mb-1">
              {{ inv.classTitle }}
            </h4>
            <div class="flex flex-col gap-1 text-sm text-gray-600 mb-4">
              <div class="flex items-center gap-2">
                <el-icon><Calendar /></el-icon>
                <span>Ngày gửi yêu cầu: {{ formatDateTime(inv.sentAt) }}</span>
              </div>
              <div class="flex items-center gap-2 font-medium text-green-600">
                <el-icon><Trophy /></el-icon>
                <span>Phần thưởng: +10 Điểm Uy Tín</span>
              </div>
            </div>

            <div class="flex gap-2 justify-end mt-2">
              <el-button
                @click="acceptSubstitute(inv.requestId)"
                type="success"
                :loading="isAccepting === inv.requestId"
                class="font-bold w-full md:w-auto"
              >
                ✅ Nhận Lớp Này
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <div v-loading="loading" class="max-w-5xl mx-auto min-h-[400px]">
      <div
        v-if="!loading && schedule.length === 0"
        class="flex flex-col items-center justify-center py-20 bg-white rounded-2xl border border-dashed border-gray-300"
      >
        <div
          class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mb-4"
        >
          <el-icon class="text-4xl text-gray-300"><Calendar /></el-icon>
        </div>
        <h3 class="text-lg font-bold text-gray-700">Lịch trình trống</h3>
        <p class="text-gray-500 mb-6">
          Bạn không có lịch giảng dạy nào trong khoảng thời gian này.
        </p>
        <el-button type="primary" @click="switchToWeekView">
          Xem tuần này
        </el-button>
      </div>

      <div v-else class="space-y-8">
        <div
          v-for="(slots, dateKey) in groupedSchedule"
          :key="dateKey"
          class="relative"
        >
          <div
            class="sticky top-0 z-10 bg-gray-50/95 backdrop-blur py-3 flex items-center gap-4 border-b border-gray-200/50 mb-4"
          >
            <div class="text-2xl font-bold text-gray-800">
              {{ getDayName(slots[0]!.start_time) }}
            </div>
            <div
              class="text-sm font-medium text-gray-500 bg-white px-3 py-1 rounded-full shadow-sm border border-gray-200"
            >
              {{ formatDateFull(slots[0]!.start_time) }}
            </div>
            <div class="h-px flex-1 bg-gray-200"></div>
          </div>

          <div class="grid gap-4 pl-4 md:pl-0">
            <div
              v-for="slot in slots"
              :key="slot.id + '-' + slot.subId"
              class="group relative bg-white rounded-xl border border-gray-200 shadow-sm hover:shadow-lg hover:border-indigo-300 transition-all duration-300 cursor-pointer overflow-hidden"
              @click="goToDashboard(slot.dashboard_url, slot.id)"
            >
              <div
                class="absolute left-0 top-0 bottom-0 w-1.5"
                :class="getTypeColor(slot.type)"
              ></div>

              <div
                class="flex flex-col md:flex-row md:items-center p-5 pl-7 gap-5"
              >
                <div
                  class="flex flex-row md:flex-col items-center md:items-start gap-2 md:gap-0 min-w-[80px]"
                >
                  <span class="text-xl font-bold text-gray-800">{{
                    formatTime(slot.start_time)
                  }}</span>
                  <span
                    class="text-xs text-gray-400 font-medium bg-gray-50 px-1.5 py-0.5 rounded"
                    >{{ formatTime(slot.end_time) }}</span
                  >
                </div>

                <div class="flex-1">
                  <div class="flex items-center gap-2 mb-2">
                    <el-tag
                      :type="getTypeTag(slot.type)"
                      effect="dark"
                      size="small"
                      class="font-bold border-none uppercase tracking-wider text-[10px]"
                    >
                      {{ getTypeName(slot.type) }}
                    </el-tag>

                    <span
                      v-if="slot.status === 'COMPLETED'"
                      class="flex items-center text-xs font-bold text-green-600 bg-green-50 px-2 py-0.5 rounded-full"
                    >
                      <el-icon class="mr-1"><CircleCheckFilled /></el-icon> Hoàn
                      thành
                    </span>
                  </div>

                  <h3
                    class="text-lg font-bold text-gray-800 group-hover:text-indigo-600 transition-colors line-clamp-1"
                  >
                    {{ slot.title }}
                  </h3>

                  <div
                    class="flex flex-wrap items-center gap-x-6 gap-y-2 mt-2 text-sm text-gray-500"
                  >
                    <div class="flex items-center gap-1.5">
                        <el-icon class="text-gray-400"><Location /></el-icon>
                        
                        <a v-if="slot.location && slot.location.includes('http')" 
                          :href="slot.location" 
                          target="_blank" 
                          @click.stop 
                          class="text-blue-600 hover:text-blue-800 hover:underline truncate max-w-[180px] sm:max-w-[250px] md:max-w-[350px]"
                          title="Nhấn để mở phòng học">
                          {{ slot.location }}
                        </a>
                        
                        <span v-else class="truncate max-w-[180px] sm:max-w-[250px] md:max-w-[350px]">
                          {{ slot.location || "Online Meeting" }}
                        </span>
                      </div>
                    <div class="flex items-center gap-1.5">
                      <el-icon class="text-gray-400"><UserFilled /></el-icon>
                      <span class="font-medium text-gray-700">{{
                        slot.subtitle
                      }}</span>
                    </div>
                  </div>
                </div>

                <div class="hidden md:flex items-center">
                  <div
                    class="w-10 h-10 rounded-full bg-gray-50 text-gray-400 group-hover:bg-indigo-600 group-hover:text-white flex items-center justify-center transition-all duration-300 transform group-hover:scale-110"
                  >
                    <el-icon size="18"><Right /></el-icon>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import {
  Calendar,
  Location,
  UserFilled,
  Right,
  CircleCheckFilled,
  Refresh,
  ArrowLeft,
  ArrowRight,
  Reading,
  ChatDotRound,
  Timer,
  BellFilled,
  Trophy,
  Connection,
} from "@element-plus/icons-vue";
import ClassPrepService, {
  type TeachingSlot,
} from "../services/class_preparation.service";
import request from "@/shared/services/request"; // Đảm bảo import axios instance
import { ElMessage, ElMessageBox } from "element-plus";
import { useAuthStore } from "@/modules/auth/stores/auth.store"; // Import để lấy ID Giảng viên
import dayjs from "dayjs";
import "dayjs/locale/vi";

dayjs.locale("vi");

const router = useRouter();
const authStore = useAuthStore();
const loading = ref(false);
const schedule = ref<TeachingSlot[]>([]);

// State cho Lời mời Dạy thay
const pendingInvitations = ref<any[]>([]);
const showSubstituteDialog = ref(false);
const isAccepting = ref<number | null>(null);

// State Lịch
const viewMode = ref<"day" | "range">("day");
const selectedDate = ref(new Date());
const dateRange = ref<[Date, Date]>([new Date(), new Date()]);

// --- STATS COMPUTED ---
// --- STATS COMPUTED ---
const stats = computed(() => {
  const list = schedule.value;
  
  const classCount = list.filter((s) => s.type === "CLASS" || s.type === "WORKSHOP").length;
  
  // 🔥 TÁCH RIÊNG 1-1 VÀ GROUP RA
  const coachingCount = list.filter((s) => s.type === "COACHING").length;
  const groupCoachingCount = list.filter((s) => s.type === "GROUP_COACHING").length;

  const totalMinutes = list.reduce((acc, curr) => {
    const start = new Date(curr.start_time).getTime();
    const end = new Date(curr.end_time).getTime();
    return acc + (end - start);
  }, 0);

  return {
    total: list.length,
    classCount,
    coachingCount,
    groupCoachingCount, // 🔥 Trả về thêm biến này
    hours: (totalMinutes / (1000 * 60 * 60)).toFixed(1),
  };
});

// --- GROUPING LOGIC ---
const groupedSchedule = computed(() => {
  if (!schedule.value.length) return {};
  const groups: Record<string, TeachingSlot[]> = {};
  schedule.value.forEach((slot) => {
    const dateKey = dayjs(slot.start_time).format("YYYY-MM-DD");
    if (!groups[dateKey]) {
      groups[dateKey] = [];
    }
    groups[dateKey].push(slot);
  });
  return groups;
});

type RangeShortcutItem = {
  text: string;
  value: () => [Date, Date];
};

const rangeShortcuts: RangeShortcutItem[] = [
  {
    text: "Tuần này",
    value: (): [Date, Date] => {
      const start = dayjs().startOf("week").add(1, "day").toDate();
      const end = dayjs().endOf("week").add(1, "day").toDate();
      return [start, end];
    },
  },
  {
    text: "Tháng này",
    value: (): [Date, Date] => {
      const start = dayjs().startOf("month").toDate();
      const end = dayjs().endOf("month").toDate();
      return [start, end];
    },
  },
  {
    text: "7 ngày tới",
    value: (): [Date, Date] => {
      const start = new Date();
      const end = dayjs().add(7, "day").toDate();
      return [start, end];
    },
  },
];

const switchToWeekView = () => {
  viewMode.value = "range";
  const weekRange = rangeShortcuts[0]!.value();
  dateRange.value = weekRange;
  fetchSchedule();
};

// --- API ---
const fetchSchedule = async () => {
  loading.value = true;
  try {
    let params = { from: "", to: "" };
    if (viewMode.value === "day") {
      const str = dayjs(selectedDate.value).format("YYYY-MM-DD");
      params = { from: str, to: str };
    } else {
      if (!dateRange.value) return;
      params = {
        from: dayjs(dateRange.value[0]).format("YYYY-MM-DD"),
        to: dayjs(dateRange.value[1]).format("YYYY-MM-DD"),
      };
    }

    const res = await ClassPrepService.getInstructorSchedule(params);
    if (res.code === 1000) {
      schedule.value = res.result || [];
    }
  } catch (e) {
    console.error(e);
    ElMessage.error("Không thể tải lịch.");
  } finally {
    loading.value = false;
  }
};

// 2️⃣ HÀM LẤY DANH SÁCH: Gửi userId xuống Backend
const fetchInvitations = async () => {
  try {
    const userId = authStore.user?.id;
    if (!userId) return;

    // Đã đổi từ instructorId sang userId
    const res: any = await request.get(`/substitute/my-invitations?userId=${userId}`);

    if (res.code === 1000 && res.result) {
      pendingInvitations.value = res.result.filter(
        (inv: any) => inv.status === "WAITING"
      );

      if (pendingInvitations.value.length === 0 && showSubstituteDialog.value) {
        showSubstituteDialog.value = false;
      }
    }
  } catch (error) {
    console.error("❌ Lỗi tải lời mời dạy thay:", error);
  }
};

// 3️⃣ HÀM NHẬN LỚP: Gửi userId và requestId xuống Backend
const acceptSubstitute = async (requestId: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc chắn muốn nhận lớp này không? Lịch dạy sẽ được tự động thêm vào thời khóa biểu của bạn.",
      "Xác nhận nhận lớp",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" }
    );

    isAccepting.value = requestId;
    
    const userId = authStore.user?.id;

    // Đã đổi từ instructorId sang userId
    const res: any = await request.post(
      `/substitute/accept?requestId=${requestId}&userId=${userId}`
    );

    if (res.code === 1000 || res.code === 200) {
      ElMessage.success("🎉 Đã nhận lớp thành công! Cảm ơn bạn đã hỗ trợ.");
      fetchInvitations();
      fetchSchedule();
    }
  } catch (error: any) {
    if (error !== "cancel") {
      ElMessage.error(
        error.response?.data?.message || "Có lỗi xảy ra hoặc lớp đã được người khác nhận."
      );
      fetchInvitations();
    }
  } finally {
    isAccepting.value = null;
  }
};

// --- EVENTS ---
const handleViewModeChange = () => {
  if (viewMode.value === "range") {
    const start = dayjs().startOf("week").add(1, "day").toDate();
    const end = dayjs().endOf("week").add(1, "day").toDate();
    dateRange.value = [start, end];
  }
  fetchSchedule();
};

const changeDate = (diff: number) => {
  selectedDate.value = dayjs(selectedDate.value).add(diff, "day").toDate();
  fetchSchedule();
};

const selectDate = (date: Date) => {
  selectedDate.value = date;
  fetchSchedule();
};

const goToDashboard = (url: string, scheduleId: number) => {
  // Nếu url đã có sẵn dấu ? thì dùng &, chưa có thì dùng ?
  const separator = url.includes('?') ? '&' : '?';
  router.push(`${url}${separator}scheduleId=${scheduleId}`);
};

// --- FORMATTERS ---
const getDayName = (isoStr: string) => {
  const d = dayjs(isoStr);
  if (d.isSame(dayjs(), "day")) return "Hôm nay";
  const dayIndex = d.day();
  const days = [
    "Chủ Nhật",
    "Thứ Hai",
    "Thứ Ba",
    "Thứ Tư",
    "Thứ Năm",
    "Thứ Sáu",
    "Thứ Bảy",
  ];
  return days[dayIndex];
};

const formatDateFull = (isoStr: string) => dayjs(isoStr).format("DD/MM/YYYY");
const formatDateTime = (isoStr: string) =>
  dayjs(isoStr).format("HH:mm DD/MM/YYYY");
const formatTime = (isoStr: string) => dayjs(isoStr).format("HH:mm");

// 3. Cập nhật các hàm Format UI
const getTypeColor = (type: string) => {
  if (type === "COACHING") return "bg-orange-500";
  if (type === "GROUP_COACHING") return "bg-teal-500"; // Màu xanh ngọc cho Group
  if (type === "WORKSHOP") return "bg-purple-500";
  return "bg-blue-600";
};

const getTypeName = (type: string) => {
  if (type === "COACHING") return "Coaching 1-1";
  if (type === "GROUP_COACHING") return "Coaching group"; // Tên hiển thị
  if (type === "WORKSHOP") return "Workshop";
  return "Class";
};

const getTypeTag = (type: string) => {
  if (type === "COACHING") return "warning";
  if (type === "GROUP_COACHING") return "success"; // Tag màu xanh
  if (type === "WORKSHOP") return "danger";
  return "primary"; 
};

watch(
  () => authStore.user?.id,
  (userId: any) => {
    if (userId) {
      fetchInvitations();
    }
  },
  { immediate: true }
);

onMounted(() => {
  fetchSchedule();
});
</script>

<style scoped>
::-webkit-scrollbar {
  width: 6px;
}
::-webkit-scrollbar-thumb {
  background: #e5e7eb;
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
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
.animate-fade-in {
  animation: fadeIn 0.4s ease-out forwards;
}
</style>
