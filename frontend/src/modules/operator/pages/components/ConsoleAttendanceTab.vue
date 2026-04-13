<template>
  <div class="h-full flex flex-col gap-5">
    <div
      class="p-5 bg-gradient-to-r from-blue-50 to-indigo-50/50 rounded-2xl border border-blue-100 shadow-sm relative overflow-hidden"
    >
      <div class="absolute -right-4 -top-4 text-blue-500/10">
        <el-icon :size="120"><VideoCamera /></el-icon>
      </div>

      <div
        class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 relative z-10"
      >
        <div class="flex-1">
          <p
            class="text-xs text-blue-600 font-extrabold uppercase tracking-wider mb-2 flex items-center"
          >
            <el-icon class="mr-1.5 text-base"><VideoCamera /></el-icon> Link
            phòng học hiện tại
          </p>
          <div
            class="flex items-center gap-3 bg-white/60 p-2.5 rounded-xl border border-blue-200/50 w-fit backdrop-blur-sm shadow-sm"
          >
            <a
              :href="meetingLink"
              target="_blank"
              class="text-blue-700 font-bold text-base hover:text-blue-500 transition-colors truncate max-w-md lg:max-w-xl"
            >
              {{ meetingLink || "Chưa cập nhật link" }}
            </a>
            <el-button
              v-if="meetingLink"
              type="primary"
              plain
              size="small"
              class="!rounded-lg font-bold"
              icon="CopyDocument"
              @click="copyLink"
            >
              Copy
            </el-button>
          </div>
          <p
            class="text-xs text-slate-500 mt-2 font-medium flex items-center gap-1"
          >
            <el-icon><InfoFilled /></el-icon> Link này được dùng để Bot tham gia
            ghi hình tự động.
          </p>
        </div>

        <div class="hidden md:block">
          <el-tag
            v-if="scheduleStatus === 'LIVE'"
            type="success"
            effect="dark"
            class="!rounded-xl !border-none font-bold px-4 py-2 h-auto text-sm shadow-md"
            >ĐANG DIỄN RA</el-tag
          >
          <el-tag
            v-else-if="scheduleStatus === 'COMPLETED'"
            type="info"
            effect="dark"
            class="!rounded-xl !border-none font-bold px-4 py-2 h-auto text-sm shadow-md"
            >ĐÃ KẾT THÚC</el-tag
          >
          <el-tag
            v-else
            type="warning"
            effect="dark"
            class="!rounded-xl !border-none font-bold px-4 py-2 h-auto text-sm shadow-md"
            >SẮP DIỄN RA</el-tag
          >
        </div>
      </div>
    </div>

    <div class="flex justify-between items-end px-1">
      <h3 class="text-lg font-extrabold text-slate-800 flex items-center gap-2">
        <div
          class="w-8 h-8 rounded-lg bg-emerald-100 text-emerald-600 flex items-center justify-center"
        >
          <el-icon><User /></el-icon>
        </div>
        Danh sách học viên ({{ store.participants.length }})
      </h3>

      <div class="flex flex-col items-end">
        <el-button
          v-permission="'OPERATING_ACTION_EXECUTE'"
          type="primary"
          class="!rounded-xl !h-11 font-bold shadow-md hover:shadow-lg transition-all border-blue-500"
          :loading="store.processing"
          :disabled="!canEditAttendance"
          @click="saveAttendance"
        >
          <el-icon class="mr-2 text-lg"><Check /></el-icon> LƯU ĐIỂM DANH
        </el-button>

        <p
          v-if="!canEditAttendance"
          class="text-red-500 text-xs mt-2 font-medium bg-red-50 px-2 py-1 rounded-md border border-red-100"
        >
          * Chỉ được điểm danh trước 30p và trong vòng 24h sau khi kết thúc.
        </p>
      </div>
    </div>

    <div
      class="flex-1 rounded-2xl overflow-hidden border border-slate-200 shadow-sm bg-white"
    >
      <el-table
        :data="store.participants"
        stripe
        style="width: 100%"
        height="100%"
        :header-cell-style="{
          background: '#f8fafc',
          color: '#475569',
          fontWeight: 'bold',
        }"
      >
        <el-table-column label="Học viên" width="300">
          <template #default="scope">
            <div class="flex items-center gap-3">
              <el-avatar
                :size="40"
                :src="scope.row.avatar"
                class="bg-gradient-to-br from-blue-100 to-indigo-100 text-blue-700 font-bold border border-blue-200"
              >
                {{ scope.row.student_name.charAt(0).toUpperCase() }}
              </el-avatar>
              <div>
                <div class="font-bold text-slate-800 text-sm">
                  {{ scope.row.student_name }}
                </div>
                <div class="text-xs text-slate-500 font-medium mt-0.5">
                  ID: {{ scope.row.student_id }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Liên hệ" width="160">
          <template #default="{ row }">
            <div
              v-if="row.phone"
              class="flex items-center gap-1.5 bg-slate-50 p-1.5 rounded-lg border border-slate-100 w-fit"
            >
              <span class="font-mono text-slate-700 text-sm font-medium">{{
                row.phone
              }}</span>
              <el-tooltip content="Sao chép SĐT" placement="top">
                <el-button
                  link
                  type="primary"
                  class="!p-1 hover:bg-blue-100 !rounded-md"
                  @click="copyToClipboard(row.phone)"
                >
                  <el-icon><CopyDocument /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="Gọi ngay" placement="top">
                <a
                  :href="`tel:${row.phone}`"
                  class="text-emerald-600 hover:text-emerald-700 hover:bg-emerald-100 p-1 rounded-md transition-colors"
                >
                  <el-icon><Phone /></el-icon>
                </a>
              </el-tooltip>
            </div>
            <span
              v-else
              class="text-slate-400 italic text-xs bg-slate-50 px-2 py-1 rounded-md"
              >Chưa cập nhật</span
            >
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="150" align="center">
          <template #default="scope">
            <el-checkbox
              v-model="scope.row.is_checked_in"
              label="Có mặt"
              size="large"
              border
              class="!rounded-xl !mr-0 custom-checkbox"
              :disabled="!isInputEnabled || isLockedOut(scope.row)"
            />
          </template>
        </el-table-column>

        <el-table-column label="Ghi chú vận hành">
          <template #default="scope">
            <el-input
              v-model="scope.row.note"
              placeholder="Vd: Vào muộn 15p, Mạng lag..."
              size="large"
              clearable
              class="!rounded-xl custom-input"
              :disabled="!isInputEnabled"
            />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from "vue";
import { useOperatingStore } from "../../stores/operating.store";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
import { ElMessage } from "element-plus";
import type { ScheduleType } from "../../services/operating.service";
import {
  CopyDocument,
  Check,
  VideoCamera,
  User,
  Phone,
  InfoFilled,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();
const authStore = useAuthStore();

// --- COMPUTED ---
const meetingLink = computed(() => store.currentSchedule?.meeting_link || "");

const scheduleStatus = computed(() => {
  if (!store.currentSchedule) return "UPCOMING";
  const now = dayjs();
  const start = dayjs(store.currentSchedule.start_time);
  const end = dayjs(store.currentSchedule.end_time);

  if (now.isBefore(start)) return "UPCOMING";
  if (now.isAfter(end)) return "COMPLETED";
  return "LIVE";
});

const canEditAttendance = computed(() => {
  if (!store.currentSchedule) return false;

  const startTimeStr = (store.currentSchedule as any).start_time;
  const endTimeStr = (store.currentSchedule as any).end_time;

  if (!startTimeStr || !endTimeStr) return true;

  const now = dayjs();
  const start = dayjs(startTimeStr);
  const end = dayjs(endTimeStr);

  if (now.isBefore(start.subtract(30, "minute"))) return false;
  if (now.isAfter(end.add(24, "hour"))) return false;

  return true;
});

const isInputEnabled = computed(() => {
  return (
    authStore.hasPermission("OPERATING_ACTION_EXECUTE") &&
    canEditAttendance.value
  );
});

const isLockedOut = (row: any) => {
  if (!store.currentSchedule) return false;

  const startStr = (store.currentSchedule as any).start_time;
  if (!startStr) return false;

  const start = dayjs(startStr);
  const isPast15Mins = dayjs().isAfter(start.add(15, "minute"));

  return isPast15Mins && !row.has_check_in_history;
};

// --- ACTIONS ---
const copyLink = () => {
  if (meetingLink.value) {
    navigator.clipboard.writeText(meetingLink.value);
    ElMessage.success("Đã copy link!");
  }
};

const saveAttendance = async () => {
  await store.saveAttendance(props.scheduleId, props.type);
  await store.fetchParticipants(props.scheduleId, props.type);
};

const copyToClipboard = (text: string) => {
  if (!text) return;
  navigator.clipboard
    .writeText(text)
    .then(() => {
      ElMessage.success("Đã sao chép số điện thoại: " + text);
    })
    .catch(() => {
      ElMessage.error("Không thể sao chép");
    });
};

onMounted(() => {
  store.fetchParticipants(props.scheduleId, props.type);
});
</script>

<style scoped>
:deep(.custom-input .el-input__wrapper) {
  background-color: #f8fafc;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.2s;
}
:deep(.custom-input .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  box-shadow: 0 0 0 2px rgba(10, 110, 209, 0.2) inset !important;
}
:deep(.custom-checkbox) {
  border-radius: 12px;
  background-color: #f8fafc;
}
:deep(.custom-checkbox.is-checked) {
  background-color: #eff6ff;
  border-color: #3b82f6;
}
</style>
