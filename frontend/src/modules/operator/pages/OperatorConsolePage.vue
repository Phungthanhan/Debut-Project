<template>
  <div class="operator-console h-screen flex flex-col bg-slate-50">
    <header
      class="bg-white border-b border-slate-200 px-4 md:px-8 py-4 shadow-[0_2px_15px_-3px_rgba(0,0,0,0.05)] flex flex-col md:flex-row justify-between items-start md:items-center gap-4 z-20"
    >
      <div v-if="store.currentSchedule" class="flex items-center gap-4">
        <el-button
          circle
          size="large"
          class="!shadow-sm hover:!shadow-md hover:-translate-x-0.5 transition-all"
          @click="goBack"
        >
          <el-icon class="text-slate-600 text-lg"><ArrowLeft /></el-icon>
        </el-button>

        <div>
          <div class="flex items-center gap-3 mb-1">
            <el-tag
              :type="scheduleType === 'CLASS' ? 'primary' : (scheduleType === 'GROUP_COACHING' ? 'success' : 'warning')"
              effect="light"
              class="!border-none !rounded-md font-bold tracking-wide"
            >
              {{ scheduleType === "CLASS" ? "LỚP HỌC" : (scheduleType === 'GROUP_COACHING' ? "GROUP COACHING" : "COACHING") }}
            </el-tag>
            <h1
              class="text-2xl font-extrabold text-slate-800 tracking-tight line-clamp-1"
            >
              {{ store.currentSchedule.class_name }}
            </h1>
          </div>

          <div
            class="text-sm text-slate-500 mt-2 flex flex-wrap items-center gap-x-6 gap-y-2"
          >
            <el-popover
              placement="bottom-start"
              :width="320"
              trigger="hover"
              :show-arrow="false"
              popper-class="!rounded-xl !p-0 overflow-hidden shadow-xl border-slate-100"
            >
              <template #reference>
                <span
                  class="cursor-pointer hover:text-blue-600 flex items-center gap-1.5 transition-colors bg-slate-100/70 px-2 py-1 rounded-md"
                >
                  <el-icon class="text-indigo-500"><User /></el-icon>
                  <span class="font-medium text-slate-700">{{
                    store.currentSchedule.teacher.name
                  }}</span>
                </span>
              </template>
              <div class="p-5 bg-gradient-to-br from-indigo-50 to-white">
                <div class="flex items-center gap-4 mb-4">
                  <div
                    class="w-12 h-12 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 text-xl font-bold border-2 border-white shadow-sm"
                  >
                    {{
                      store.currentSchedule.teacher.name.charAt(0).toUpperCase()
                    }}
                  </div>
                  <div>
                    <div class="font-extrabold text-lg text-slate-800">
                      {{ store.currentSchedule.teacher.name }}
                    </div>
                    <el-tag
                      size="small"
                      type="info"
                      effect="plain"
                      class="!rounded-md mt-1"
                      >Giảng viên</el-tag
                    >
                  </div>
                </div>
                <div
                  class="space-y-2 text-sm text-slate-600 mb-4 bg-white p-3 rounded-lg border border-slate-100 shadow-sm"
                >
                  <p class="flex items-center gap-2">
                    <span class="text-lg">📞</span>
                    <span class="font-medium">{{
                      store.currentSchedule.teacher.phone || "Chưa cập nhật"
                    }}</span>
                  </p>
                  <p class="flex items-center gap-2">
                    <span class="text-lg">📧</span>
                    <span>Liên hệ qua hệ thống</span>
                  </p>
                </div>
                <el-button
                  type="primary"
                  class="w-full !rounded-xl font-bold shadow-sm hover:shadow-md"
                  >Nhắn tin Zalo ngay</el-button
                >
              </div>
            </el-popover>

            <span
              class="flex items-center gap-1.5 bg-slate-100/70 px-2 py-1 rounded-md"
            >
              <el-icon class="text-emerald-500"><UserFilled /></el-icon>
              <span class="text-slate-600"
                >Sĩ số:
                <strong class="text-slate-800">{{
                  store.currentSchedule.total_students
                }}</strong></span
              >
            </span>

            <span
              class="flex items-center gap-1.5 bg-blue-50/80 px-2 py-1 rounded-md border border-blue-100/50"
              v-if="
                store.currentSchedule.start_time &&
                store.currentSchedule.end_time
              "
            >
              <el-icon class="text-blue-600"><Clock /></el-icon>
              <strong class="text-blue-800">
                {{ formatTime(store.currentSchedule.start_time) }} -
                {{ formatTime(store.currentSchedule.end_time) }}
              </strong>
              <span class="text-blue-600/70 text-xs ml-1 font-medium"
                >({{ formatDate(store.currentSchedule.start_time) }})</span
              >
            </span>
          </div>
        </div>
      </div>

      <div v-else class="flex items-center gap-4 w-full md:w-1/2">
        <el-skeleton-item variant="circle" style="width: 40px; height: 40px" />
        <div class="space-y-2 flex-1">
          <el-skeleton-item variant="h1" style="width: 60%" />
          <el-skeleton-item variant="text" style="width: 40%" />
        </div>
      </div>

      <div class="w-full md:w-auto mt-2 md:mt-0">
        <el-button
          v-permission="'OPERATING_ACTION_EXECUTE'"
          type="primary"
          plain
          class="w-full md:w-auto !rounded-xl !h-11 font-bold shadow-sm hover:shadow-md transition-all border-blue-200"
          @click="openLinkModal"
        >
          <el-icon class="mr-2 text-lg"><Link /></el-icon> Cập nhật Link Meet
        </el-button>
      </div>
    </header>

    <div class="flex-1 overflow-hidden p-4 md:p-6 lg:p-8">
      <div
        class="bg-white rounded-2xl shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] border border-slate-100 h-full flex flex-col overflow-hidden"
      >
        <el-tabs
          v-model="activeTab"
          class="custom-detail-tabs h-full flex flex-col"
        >
          <el-tab-pane name="attendance" class="h-full">
            <template #label>
              <span
                class="text-base font-semibold flex items-center gap-2 px-4"
              >
                <el-icon class="text-lg"><UserFilled /></el-icon> Tổng quan &
                Điểm danh
              </span>
            </template>
            <div class="h-full overflow-auto p-4 md:p-6 bg-slate-50/30">
              <ConsoleAttendanceTab
                :schedule-id="scheduleId"
                :type="scheduleType"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane name="incidents">
            <template #label>
              <span
                class="text-base font-semibold flex items-center gap-2 px-4"
              >
                <el-icon class="text-lg text-orange-500"><Warning /></el-icon>
                Báo cáo sự cố
              </span>
            </template>
            <div class="h-full overflow-auto bg-slate-50/30">
              <ConsoleIncidentTab
                :schedule-id="scheduleId"
                :type="scheduleType"
              />
            </div>
          </el-tab-pane>

          <el-tab-pane name="recap" class="h-full">
            <template #label>
              <span class="text-base font-semibold flex items-center gap-2 px-4">
                <el-icon class="text-lg text-emerald-500"><Message /></el-icon>
                Tổng kết & Gửi Email
              </span>
            </template>
            <div class="h-full overflow-hidden bg-slate-50/30 p-0">
              <ConsoleRecapTab :schedule-id="scheduleId" :type="scheduleType" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-dialog
      v-model="showLinkModal"
      title="Cấu hình Phòng học Google Meet"
      width="500px"
      class="!rounded-2xl custom-dialog"
      destroy-on-close
    >
      <div class="space-y-6 pt-2">
        <div
          class="bg-gradient-to-br from-emerald-50 to-emerald-100/50 p-5 rounded-xl border border-emerald-200 shadow-sm relative overflow-hidden group"
        >
          <div
            class="absolute -right-4 -top-4 text-emerald-500/10 group-hover:scale-110 transition-transform"
          >
            <el-icon :size="100"><VideoCamera /></el-icon>
          </div>

          <h4
            class="font-bold text-emerald-800 text-lg mb-2 flex items-center gap-2 relative z-10"
          >
            <el-icon><MagicStick /></el-icon> Tạo phòng tự động
          </h4>
          <p
            class="text-sm text-emerald-600 mb-4 relative z-10 leading-relaxed"
          >
            Hệ thống sẽ tự động tạo link Meet.
            <strong class="font-bold">Bot ghi hình</strong> sẽ tự động vào phòng
            lưu lại bài giảng. Khuyên dùng!
          </p>
          <el-button
            type="success"
            class="w-full !rounded-xl h-12 font-bold text-base shadow-sm hover:shadow-md transition-all relative z-10"
            :loading="store.processing"
            @click="handleAutoGenerate"
          >
            <el-icon class="mr-2 text-xl"><VideoCamera /></el-icon> KHỞI TẠO
            PHÒNG NGAY
          </el-button>
        </div>

        <div class="flex items-center gap-3">
          <div class="flex-1 border-t border-slate-200"></div>
          <span
            class="text-xs text-slate-400 font-bold uppercase tracking-wider"
            >Hoặc sử dụng link riêng</span
          >
          <div class="flex-1 border-t border-slate-200"></div>
        </div>

        <div>
          <label class="block text-sm font-bold text-slate-700 mb-2"
            >Dán Link Google Meet thủ công</label
          >
          <el-input
            v-model="newMeetingLink"
            placeholder="https://meet.google.com/xyz-abcd-efg"
            clearable
            size="large"
            class="custom-input !rounded-xl"
          >
            <template #prefix
              ><el-icon class="text-slate-400"><Link /></el-icon
            ></template>
          </el-input>
          <p class="text-xs text-orange-500 mt-2 flex items-start gap-1">
            <el-icon class="mt-0.5"><WarningFilled /></el-icon>
            <span
              >Nếu dùng link ngoài, bạn phải tự tải video record lên hệ thống
              sau khi học xong.</span
            >
          </p>
        </div>
      </div>

      <template #footer>
        <div class="flex gap-3 justify-end mt-2">
          <el-button
            plain
            class="!rounded-xl font-bold h-10 px-6"
            @click="showLinkModal = false"
            >Hủy bỏ</el-button
          >
          <el-button
            type="primary"
            class="!rounded-xl font-bold h-10 px-6 shadow-sm hover:shadow-md"
            :loading="store.processing"
            :disabled="!newMeetingLink"
            @click="handleUpdateLink"
          >
            Lưu thay đổi
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useOperatingStore } from "../stores/operating.store";
import type { ScheduleType } from "../services/operating.service";
import {
  ArrowLeft,
  User,
  UserFilled,
  Link,
  VideoCamera,
  Clock,
  Warning,
  Message,
  MagicStick,
  WarningFilled,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

// Import các Tab con
import ConsoleAttendanceTab from "./components/ConsoleAttendanceTab.vue";
import ConsoleIncidentTab from "./components/ConsoleIncidentTab.vue";
import ConsoleRecapTab from "./components/ConsoleRecapTab.vue";

// --- FORMATTERS ---
const formatTime = (isoString?: string) => {
  if (!isoString) return "--:--";
  return dayjs(isoString).format("HH:mm");
};

const formatDate = (isoString?: string) => {
  if (!isoString) return "";
  return dayjs(isoString).format("DD/MM/YYYY");
};

const route = useRoute();
const router = useRouter();
const store = useOperatingStore();

// Lấy Params từ URL
const scheduleId = Number(route.params.id);
const scheduleType = (route.query.type as ScheduleType) || "CLASS";

const activeTab = ref("attendance");
const showLinkModal = ref(false);
const newMeetingLink = ref("");

// --- ACTIONS ---
const goBack = () => {
  router.push({ name: "OperatorDashboard" });
};

const openLinkModal = () => {
  if (store.currentSchedule) {
    newMeetingLink.value = store.currentSchedule.meeting_link || "";
  }
  showLinkModal.value = true;
};

const handleAutoGenerate = async () => {
  // 1. Gọi store tạo link
  const newLink = await store.generateMeetingLink(scheduleId, scheduleType);

  if (newLink) {
    // 2. Gán vào biến local để ô input trong modal hiện link mới
    newMeetingLink.value = newLink;
  }
};

const handleUpdateLink = async () => {
  await store.updateMeetingLink(scheduleId, scheduleType, newMeetingLink.value);
  showLinkModal.value = false;
};

// --- LIFECYCLE ---
onMounted(() => {
  store.fetchScheduleDetail(scheduleId, scheduleType);
});

onUnmounted(() => {
  store.resetConsoleState();
});
</script>

<style scoped>
/* Custom style để tab chiếm full chiều cao và scroll nội dung bên trong */
:deep(.custom-detail-tabs .el-tabs__content) {
  flex: 1;
  overflow: hidden; /* Ẩn scroll ở cấp cha để scroll ở trong Tab Pane */
  padding: 0;
}
:deep(.custom-detail-tabs .el-tabs__header) {
  margin: 0;
  padding: 12px 16px 0;
  background-color: #ffffff;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-detail-tabs .el-tabs__nav-wrap::after) {
  display: none; /* Ẩn line xám mặc định của Element Plus */
}
:deep(.custom-detail-tabs .el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px 3px 0 0;
}
:deep(.custom-detail-tabs .el-tabs__item) {
  color: #64748b;
  transition: all 0.3s ease;
}
:deep(.custom-detail-tabs .el-tabs__item.is-active) {
  color: #0f172a;
}

/* Custom Input Field */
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

/* Custom Dialog bo góc tròn trịa */
:deep(.custom-dialog) {
  border-radius: 16px !important;
  overflow: hidden;
}
:deep(.custom-dialog .el-dialog__header) {
  padding: 20px 24px 16px;
  margin-right: 0;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-dialog .el-dialog__title) {
  font-weight: 800;
  color: #0f172a;
}
</style>
