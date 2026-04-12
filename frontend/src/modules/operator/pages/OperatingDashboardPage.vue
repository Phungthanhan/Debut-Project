<template>
  <div class="operating-dashboard p-6">
    <div class="mb-4">
      <h1 class="text-2xl font-bold text-gray-800">Lịch trực vận hành</h1>
      <p class="text-gray-500 text-sm">
        Quản lý các ca trực lớp học và coaching
      </p>
    </div>

    <div
      class="bg-white p-4 rounded-lg shadow-sm border border-gray-100 mb-6 flex flex-col md:flex-row gap-4 justify-between items-center"
    >
      <div class="flex flex-wrap items-center gap-3 w-full">
        <el-date-picker
          v-model="store.filters.fromDate"
          type="date"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          placeholder="Từ ngày"
          :disabled-date="disabledPastDates"
          @change="store.fetchSchedules"
        />

        <el-select
          v-model="store.filters.status"
          placeholder="Trạng thái lớp"
          style="width: 160px"
          @change="store.fetchSchedules"
        >
          <el-option label="Tất cả" value="ALL" />
          <el-option label="Sắp diễn ra" value="UPCOMING" />
          <el-option label="Đang diễn ra" value="LIVE" />
          <el-option label="Đã kết thúc" value="COMPLETED" />
        </el-select>

        <el-input
          v-model="store.filters.keyword"
          placeholder="Tìm tên lớp, giảng viên..."
          clearable
          class="flex-1 min-w-[250px]"
          @input="handleSearchInput" @clear="store.fetchSchedules"
        >
          <template #append>
            <el-button icon="Search" @click="store.fetchSchedules" />
          </template>
        </el-input>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="demo-tabs">
      <el-tab-pane label="Lịch của tôi (Đã nhận)" name="accepted">
        <div v-loading="store.loading">
          <div
            v-if="store.acceptedSchedules.length === 0"
            class="text-center py-10 text-gray-400"
          >
            <el-empty
              description="Không có lịch trực nào trong khoảng thời gian này"
            />
          </div>

          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            <el-card
              v-for="item in store.acceptedSchedules"
              :key="item.id + item.type"
              shadow="hover"
              class="border-l-4 border-l-blue-500 transition hover:shadow-md"
            >
              <div class="flex justify-between items-start mb-3">
                <div class="flex gap-2">
                  <el-tag
                    :type="item.type === 'CLASS' ? 'primary' : 'warning'"
                    effect="dark"
                    size="small"
                  >
                    {{ item.type }}
                  </el-tag>
                </div>

                <el-tag
                  :type="getStatusType(item.schedule_status)"
                  effect="plain"
                  size="small"
                >
                  {{ item.schedule_status }}
                </el-tag>
              </div>

              <h3
                class="font-bold text-lg mb-2 truncate"
                :title="item.class_name"
              >
                {{ item.class_name }}
              </h3>

              <div class="text-sm text-gray-600 space-y-2 mb-4">
                <div class="flex items-center text-gray-700">
                  <el-icon class="mr-2 text-blue-500"><Clock /></el-icon>
                  <span class="font-medium">
                    {{ formatTime(item.start_time) }} -
                    {{ formatTime(item.end_time) }}
                  </span>
                  <span
                    class="ml-2 text-xs text-gray-500 bg-gray-100 px-1 rounded"
                  >
                    {{ formatDate(item.start_time) }}
                  </span>
                </div>
                <div class="flex items-center">
                  <el-icon class="mr-2 text-gray-400"><User /></el-icon>
                  <span class="truncate">GV: {{ item.teacher_name }}</span>
                </div>
              </div>

              <el-button
                v-permission="'OPERATING_ACTION_EXECUTE'"
                type="primary"
                class="w-full"
                @click="goToDetail(item)"
              >
                Vào ca trực <el-icon class="el-icon-right ml-1"></el-icon>
              </el-button>
            </el-card>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Yêu cầu mới (Pending)" name="pending">
        <template #label>
          Yêu cầu mới
          <el-badge
            :value="store.pendingSchedules.length"
            class="ml-1"
            type="danger"
            v-if="store.pendingSchedules.length > 0"
          />
        </template>

        <div v-loading="store.loading">
          <div
            v-if="store.pendingSchedules.length === 0"
            class="text-center py-10 text-gray-400"
          >
            <el-empty description="Không có yêu cầu gán lớp mới" />
          </div>

          <div class="space-y-4">
            <el-card
              v-for="item in store.pendingSchedules"
              :key="item.id + item.type"
              shadow="never"
              class="border-l-4 border-l-orange-400"
            >
              <div
                class="flex flex-col md:flex-row justify-between items-center gap-4"
              >
                <div class="flex-1">
                  <div class="flex items-center gap-2 mb-2">
                    <el-tag
                      v-if="item.type === 'COACHING_SESSION'"
                      type="danger"
                      effect="dark"
                      >SESSION</el-tag
                    >
                    <el-tag v-else-if="item.type === 'COACHING'" type="warning"
                      >SLOT</el-tag
                    >
                    <el-tag v-else>CLASS</el-tag>

                    <span class="font-bold text-lg text-gray-800">{{
                      item.class_name
                    }}</span>
                  </div>

                  <div
                    class="text-gray-500 text-sm flex flex-wrap gap-4 items-center"
                  >
                    <span
                      class="flex items-center bg-gray-50 px-2 py-1 rounded border border-gray-100"
                    >
                      <el-icon class="mr-1 text-orange-500"><Clock /></el-icon>
                      {{ formatTime(item.start_time) }} -
                      {{ formatTime(item.end_time) }}
                      <strong class="ml-1 text-gray-700"
                        >({{ formatDate(item.start_time) }})</strong
                      >
                    </span>
                    <span class="flex items-center">
                      <el-icon class="mr-1"><User /></el-icon>
                      GV: {{ item.teacher_name }}
                    </span>
                  </div>
                </div>

                <div class="flex gap-2 min-w-[200px] justify-end">
                  <el-button
                    v-permission="'OPERATING_ACTION_EXECUTE'"
                    type="danger"
                    plain
                    @click="handleReject(item)"
                    >Từ chối</el-button
                  >
                  <el-button
                    v-permission="'OPERATING_ACTION_EXECUTE'"
                    type="success"
                    @click="handleAccept(item)"
                    >Nhận lớp</el-button
                  >
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useOperatingStore } from "../stores/operating.store";
import { ElMessageBox } from "element-plus";
import { Search, Clock, User } from "@element-plus/icons-vue";
import dayjs from "dayjs";

const router = useRouter();
const store = useOperatingStore();
const activeTab = ref("accepted");

// --- LOGIC CHẶN CHỌN NGÀY TRONG QUÁ KHỨ ---
const disabledPastDates = (time: Date) => {
  // Chặn tất cả các ngày trước ngày hôm nay
  return dayjs(time).isBefore(dayjs(), "day");
};

// --- STATE ---
const keyword = ref("");
// Mặc định chọn TỪ HÔM NAY đến 30 ngày sau
const dateRange = ref<[string, string]>([
  dayjs().format("YYYY-MM-DD"),
  dayjs().add(30, "day").format("YYYY-MM-DD"),
]);

// --- FILTER LOGIC ---
const applyFilters = () => {
  if (dateRange.value) {
    store.setFilters({
      fromDate: dateRange.value[0],
      toDate: dateRange.value[1],
      keyword: keyword.value,
      status: store.filters.status, // Giữ nguyên trạng thái
    });
  }
};

// --- LOGIC TÌM KIẾM TỰ ĐỘNG (DEBOUNCE) ---
let searchTimeout: ReturnType<typeof setTimeout> | null = null;

const handleSearchInput = () => {
  // Nếu người dùng đang gõ liên tục -> Xóa bộ đếm giờ cũ đi
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }
  
  // Bắt đầu đếm giờ mới: Chờ đúng 500 mili-giây (0.5s) sau khi ngừng gõ mới gọi API
  searchTimeout = setTimeout(() => {
    store.fetchSchedules();
  }, 300); // Bạn có thể tăng giảm số 500 này (ví dụ 300 là 0.3s) tùy ý thích độ nhạy
};

// --- FORMATTERS ---
const formatTime = (isoString: string) => {
  if (!isoString) return "--:--";
  return dayjs(isoString).format("HH:mm");
};

const formatDate = (isoString: string) => {
  if (!isoString) return "";
  const date = dayjs(isoString);
  if (date.year() === dayjs().year()) {
    return date.format("DD/MM");
  }
  return date.format("DD/MM/YYYY");
};

const getStatusType = (status: string) => {
  switch (status) {
    case "LIVE":
      return "success";
    case "UPCOMING":
      return "primary";
    case "COMPLETED":
      return "info";
    default:
      return "info";
  }
};

// --- ACTIONS ---
const goToDetail = (item: any) => {
  router.push({
    name: "OperatorConsole",
    params: { id: item.id },
    query: { type: item.type },
  });
};

const handleAccept = async (item: any) => {
  await store.confirmSchedule(item, "ACCEPTED");
};

const handleReject = (item: any) => {
  ElMessageBox.prompt(
    "Vui lòng nhập lý do từ chối (bắt buộc):",
    "Từ chối nhận lớp",
    {
      confirmButtonText: "Xác nhận",
      cancelButtonText: "Hủy",
      inputPattern: /\S+/,
      inputErrorMessage: "Lý do không được để trống",
    },
  )
    .then(async ({ value }) => {
      await store.confirmSchedule(item, "REJECTED", value);
    })
    .catch(() => {});
};

// Init Data
onMounted(() => {
  applyFilters();
});
</script>

<style scoped>
.el-card {
  border-radius: 8px;
}
/* Hiệu ứng hover nhẹ */
.el-card:hover {
  transform: translateY(-2px);
  transition: all 0.2s ease-in-out;
}
</style>
