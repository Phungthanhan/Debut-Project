<template>
  <div class="operating-dashboard p-4 md:p-8 bg-slate-50 min-h-screen">
    <div
      class="mb-8 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 pop-in"
    >
      <div>
        <h1
          class="text-3xl font-extrabold text-slate-800 tracking-tight flex items-center gap-3"
        >
          Lịch trực vận hành
          <el-tag type="primary" effect="light" class="!rounded-full font-bold"
            >Operator</el-tag
          >
        </h1>
        <p class="text-slate-500 mt-2 text-base">
          Quản lý và điều phối các ca trực lớp học, coaching 1:1
        </p>
      </div>
    </div>

    <div
      class="bg-white p-5 rounded-2xl shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] border border-slate-100 mb-8 relative overflow-hidden transition-smooth pop-in"
      style="animation-delay: 0.1s"
    >
      <div
        class="absolute right-0 top-0 w-64 h-full bg-gradient-to-l from-blue-50 to-transparent pointer-events-none"
      ></div>

      <div class="flex flex-wrap items-center gap-4 w-full relative z-10">
        <div class="flex-1 min-w-[250px]">
          <el-input
            v-model="store.filters.keyword"
            placeholder="Tìm tên lớp, giảng viên..."
            clearable
            size="large"
            class="w-full !rounded-xl custom-input"
            @input="handleSearchInput"
            @clear="store.fetchSchedules"
          >
            <template #prefix>
              <el-icon class="text-blue-500 text-lg"><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="đến"
          start-placeholder="Từ ngày"
          end-placeholder="Đến ngày"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          size="large"
          class="!w-[280px]"
          clearable
          @change="handleDateRangeChange"
        />

        <el-select
          v-model="store.filters.status"
          placeholder="Trạng thái lớp"
          size="large"
          class="!w-[160px]"
          @change="store.fetchSchedules"
        >
          <el-option label="Tất cả" value="ALL" />
          <el-option label="Sắp diễn ra" value="UPCOMING" />
          <el-option label="Đang diễn ra" value="LIVE" />
          <el-option label="Đã kết thúc" value="COMPLETED" />
        </el-select>
      </div>
    </div>

    <div class="pop-in" style="animation-delay: 0.2s">
      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane name="accepted">
          <template #label>
            <span class="text-base font-semibold flex items-center gap-2 px-2">
              <el-icon><Calendar /></el-icon> Lịch của tôi
            </span>
          </template>

          <div v-loading="store.loading" class="pt-4">
            <div
              v-if="store.acceptedSchedules.length === 0"
              class="flex flex-col items-center justify-center py-20 text-slate-400"
            >
              <el-empty
                description="Không có lịch trực nào trong khoảng thời gian này"
                :image-size="120"
              />
            </div>

            <div
              class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6"
            >
              <div
                v-for="item in store.acceptedSchedules"
                :key="item.id + item.type"
                class="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm hover:shadow-[0_12px_30px_-4px_rgba(10,110,209,0.12)] hover:-translate-y-1 transition-all duration-300 relative group flex flex-col h-full"
              >
                <div
                  class="absolute top-0 left-0 w-full h-1.5 rounded-t-2xl"
                  :class="item.type === 'CLASS' ? 'bg-blue-500' : (item.type === 'GROUP_COACHING' ? 'bg-emerald-500' : 'bg-orange-400')"
                ></div>

                <div class="flex justify-between items-start mb-3 mt-1">
                  <el-tag
                    :type="getScheduleTypeColor(item.type)"
                    effect="light"
                    class="!border-none !rounded-lg font-bold tracking-wide"
                  >
                    {{ getScheduleTypeName(item.type) }}
                  </el-tag>

                  <el-tag
                    :type="getStatusType(item.schedule_status)"
                    effect="dark"
                    class="!border-none !rounded-lg shadow-sm font-bold"
                    size="small"
                  >
                    {{ item.schedule_status }}
                  </el-tag>
                </div>

                <h3
                  class="font-extrabold text-lg text-slate-800 mb-4 leading-snug line-clamp-2 group-hover:text-blue-600 transition-colors"
                  :title="item.class_name"
                >
                  {{ item.class_name }}
                </h3>

                <div
                  class="bg-slate-50/80 rounded-xl p-3 mb-5 space-y-3 flex-1 border border-slate-100/50"
                >
                  <div class="flex items-center text-slate-600">
                    <div
                      class="w-8 h-8 rounded-lg bg-blue-100 flex items-center justify-center mr-3 text-blue-600"
                    >
                      <el-icon class="text-lg"><Clock /></el-icon>
                    </div>
                    <div>
                      <div class="font-bold text-slate-700">
                        {{ formatTime(item.start_time) }} -
                        {{ formatTime(item.end_time) }}
                      </div>
                      <div class="text-xs text-slate-500">
                        {{ formatDate(item.start_time) }}
                      </div>
                    </div>
                  </div>

                  <div class="flex items-center text-slate-600">
                    <div
                      class="w-8 h-8 rounded-lg bg-indigo-100 flex items-center justify-center mr-3 text-indigo-600"
                    >
                      <el-icon class="text-lg"><User /></el-icon>
                    </div>
                    <span class="font-medium text-sm truncate">{{
                      item.teacher_name
                    }}</span>
                  </div>
                </div>

                <div class="flex gap-3 mt-auto pt-4 border-t border-slate-100">
                  <el-button
                    v-permission="'OPERATING_ACTION_EXECUTE'"
                    type="primary"
                    class="flex-1 !rounded-xl !h-11 font-bold tracking-wide shadow-sm hover:shadow-md transition-shadow"
                    @click="goToDetail(item)"
                  >
                    Vào ca trực <el-icon class="ml-2"><Right /></el-icon>
                  </el-button>

                  <div
                    class="flex gap-1.5 shrink-0 bg-slate-50 p-1 rounded-xl border border-slate-200 shadow-inner"
                  >
                    <el-tooltip
                      :content="
                        item.meeting_link
                          ? 'Copy Link Phòng Học'
                          : 'Chưa có Link Meet'
                      "
                      placement="top"
                    >
                      <el-button
                        :type="item.meeting_link ? 'primary' : 'info'"
                        :plain="!item.meeting_link"
                        class="!rounded-lg !h-9 !w-9 !p-0 !border-none hover:!bg-blue-100"
                        :disabled="!item.meeting_link"
                        @click="
                          copyToClipboard(item.meeting_link, 'Link Phòng Học')
                        "
                      >
                        <el-icon class="text-lg"><Link /></el-icon>
                      </el-button>
                    </el-tooltip>

                    <el-tooltip
                      :content="
                        item.recording_url
                          ? 'Copy Link Video Record'
                          : 'Đang chờ quét Video...'
                      "
                      placement="top"
                    >
                      <el-button
                        :type="item.recording_url ? 'success' : 'info'"
                        :plain="!item.recording_url"
                        class="!rounded-lg !h-9 !w-9 !p-0 !border-none hover:!bg-green-100"
                        :disabled="!item.recording_url"
                        @click="
                          copyToClipboard(
                            item.recording_url,
                            'Link Video Record',
                          )
                        "
                      >
                        <el-icon class="text-lg"><VideoCamera /></el-icon>
                      </el-button>
                    </el-tooltip>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane name="pending">
          <template #label>
            <span class="text-base font-semibold flex items-center gap-2 px-2">
              <el-icon><Bell /></el-icon> Yêu cầu mới
              <el-badge
                v-if="store.pendingSchedules.length > 0"
                :value="store.pendingSchedules.length"
                type="danger"
                class="ml-1 -mt-1"
              />
            </span>
          </template>

          <div v-loading="store.loading" class="pt-4">
            <div
              v-if="store.pendingSchedules.length === 0"
              class="flex flex-col items-center justify-center py-20 text-slate-400"
            >
              <el-empty
                description="Không có yêu cầu gán lớp mới nào"
                :image-size="120"
              />
            </div>

            <div class="space-y-4 max-w-5xl">
              <div
                v-for="item in store.pendingSchedules"
                :key="item.id + item.type"
                class="bg-white rounded-2xl p-4 md:p-5 border border-orange-100 shadow-sm hover:shadow-md transition-shadow relative overflow-hidden group"
              >
                <div
                  class="absolute left-0 top-0 bottom-0 w-1.5 bg-gradient-to-b from-orange-400 to-red-400"
                ></div>

                <div
                  class="flex flex-col md:flex-row justify-between items-center gap-6 pl-3"
                >
                  <div class="flex-1 w-full">
                    <div class="flex items-center gap-2 mb-3">
                      <el-tag
                        v-if="item.type === 'COACHING_SESSION'"
                        type="danger"
                        effect="light"
                        class="!border-none font-bold !rounded-lg"
                        >SESSION</el-tag
                      >
                      <el-tag
                        v-else-if="item.type === 'COACHING'"
                        type="warning"
                        effect="light"
                        class="!border-none font-bold !rounded-lg"
                        >SLOT</el-tag
                      >
                      <el-tag
                        v-else
                        type="primary"
                        effect="light"
                        class="!border-none font-bold !rounded-lg"
                        >CLASS</el-tag
                      >
                      <el-tag
                        :type="getScheduleTypeColor(item.type)"
                        effect="light"
                        class="!border-none font-bold !rounded-lg"
                      >
                        {{ getScheduleTypeName(item.type) }}
                      </el-tag>
                      <span
                        class="font-extrabold text-lg text-slate-800 line-clamp-1"
                        >{{ item.class_name }}</span
                      >
                    </div>

                    <div class="flex flex-wrap gap-4 items-center">
                      <div
                        class="flex items-center bg-orange-50/80 px-3 py-1.5 rounded-lg border border-orange-100/50"
                      >
                        <el-icon class="mr-2 text-orange-500 text-base"
                          ><Clock
                        /></el-icon>
                        <span class="text-sm font-medium text-orange-800">
                          {{ formatTime(item.start_time) }} -
                          {{ formatTime(item.end_time) }}
                        </span>
                        <span
                          class="ml-2 text-xs text-orange-600 bg-orange-100 px-1.5 py-0.5 rounded font-bold"
                        >
                          {{ formatDate(item.start_time) }}
                        </span>
                      </div>

                      <div
                        class="flex items-center bg-slate-50 px-3 py-1.5 rounded-lg border border-slate-100"
                      >
                        <el-icon class="mr-2 text-slate-400 text-base"
                          ><User
                        /></el-icon>
                        <span class="text-sm font-medium text-slate-700">{{
                          item.teacher_name
                        }}</span>
                      </div>
                    </div>
                  </div>

                  <div class="flex gap-3 w-full md:w-auto">
                    <el-button
                      v-permission="'OPERATING_ACTION_EXECUTE'"
                      type="danger"
                      plain
                      class="flex-1 md:flex-none !rounded-xl !h-11 font-bold"
                      @click="handleReject(item)"
                    >
                      <el-icon class="mr-1"><Close /></el-icon> Từ chối
                    </el-button>

                    <el-button
                      v-permission="'OPERATING_ACTION_EXECUTE'"
                      type="success"
                      class="flex-1 md:flex-none !rounded-xl !h-11 font-bold shadow-md hover:shadow-lg transition-all"
                      @click="handleAccept(item)"
                    >
                      <el-icon class="mr-1"><Check /></el-icon> Nhận lớp ngay
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { useOperatingStore } from "../stores/operating.store";
import { ElMessageBox, ElMessage } from "element-plus";
import {
  Search,
  Clock,
  User,
  Calendar,
  Bell,
  Right,
  Check,
  Close,
  Link,
  VideoCamera,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

const copyToClipboard = (url?: string, typeName: string = "Link") => {
  if (!url) return;
  navigator.clipboard
    .writeText(url)
    .then(() => {
      ElMessage.success(`Đã copy ${typeName} thành công!`);
    })
    .catch(() => {
      ElMessage.error(`Lỗi khi copy ${typeName}!`);
    });
};

const router = useRouter();
const store = useOperatingStore();
const activeTab = ref("accepted");

const copyRecordLink = (url?: string) => {
  if (!url) return;
  navigator.clipboard
    .writeText(url)
    .then(() => {
      ElMessage.success("Đã copy Link Record!");
    })
    .catch(() => {
      ElMessage.error("Lỗi khi copy link!");
    });
};

const disabledPastDates = (time: Date) => {
  return dayjs(time).isBefore(dayjs(), "day");
};

// --- STATE ---
const keyword = ref("");
const dateRange = ref<[string, string]>([
  dayjs().format("YYYY-MM-DD"),
  dayjs().add(30, "day").format("YYYY-MM-DD"),
]);


// --- XỬ LÝ KHI CHỌN KHOẢNG THỜI GIAN ---
const handleDateRangeChange = (val: [string, string] | null) => {  
  if (val && val.length === 2) {
    // Dùng setFilters (giống code gốc của bạn) cho an toàn state Pinia
    store.setFilters({
      ...store.filters,
      fromDate: val[0],
      toDate: val[1],
    });
  } else {
    store.setFilters({
      ...store.filters,
      fromDate: "",
      toDate: "",
    });
  }
  
  store.fetchSchedules();
};

// --- FILTER LOGIC ---
const applyFilters = () => {

  if (dateRange.value) {
    store.setFilters({
      ...store.filters,
      fromDate: dateRange.value[0],
      toDate: dateRange.value[1],
      keyword: keyword.value,
    });
    
    store.fetchSchedules(); 
  }
};

let searchTimeout: ReturnType<typeof setTimeout> | null = null;

const handleSearchInput = () => {
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    store.fetchSchedules();
  }, 300);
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

// --- FORMATTERS --- (Thêm vào phần này)
const getScheduleTypeColor = (type: string) => {
  if (type === 'CLASS') return 'primary';
  if (type === 'GROUP_COACHING') return 'success'; // Màu xanh lá cho Group Coaching
  return 'warning'; // Dành cho COACHING
};

const getScheduleTypeName = (type: string) => {
  if (type === 'CLASS') return 'LỚP HỌC';
  if (type === 'GROUP_COACHING') return 'GROUP COACHING';
  return 'COACHING';
};

onMounted(() => {
  applyFilters();
});
</script>

<style scoped>
/* Animation Fade In mượt mà */
@keyframes popIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.pop-in {
  animation: popIn 0.4s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}

/* Custom Tabs để trông gọn gàng, xịn xò hơn */
:deep(.custom-tabs .el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e2e8f0;
}
:deep(.custom-tabs .el-tabs__item) {
  font-size: 16px;
  color: #64748b;
  padding: 0 24px;
  height: 48px;
  line-height: 48px;
  transition: all 0.3s ease;
}
:deep(.custom-tabs .el-tabs__item.is-active) {
  color: #0a6ed1; /* Màu Primary */
  font-weight: 700;
}
:deep(.custom-tabs .el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px 3px 0 0;
  background-color: #0a6ed1;
}

/* Custom Input Field trong suốt hơn */
:deep(.custom-input .el-input__wrapper) {
  box-shadow: none !important;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.2s;
}
:deep(.custom-input .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  border-color: #0a6ed1;
  box-shadow: 0 0 0 3px rgba(10, 110, 209, 0.1) !important;
}
</style>
