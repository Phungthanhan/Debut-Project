<template>
  <div class="h-full flex flex-col">
    <div class="flex justify-between items-center mb-2 px-2">
      <div class="text-sm font-bold text-gray-600">
        📅 Lịch học: {{ localSchedules.length }} buổi
      </div>
      <div class="flex gap-2 items-center">
        <el-button
          v-if="instructorId"
          type="danger"
          size="small"
          plain
          icon="Lock"
          @click="showLockDialog = true"
        >
          Báo bận
        </el-button>

        <div class="flex gap-3 ml-2">
          <div class="flex items-center text-xs" v-if="!instructorId">
            <span
              class="w-4 h-4 rounded mr-1"
              style="background-color: #ecfdf5; border: 1px dashed #34d399"
            ></span>
            <span class="text-green-700 font-medium">Gợi ý (Rảnh)</span>
          </div>

          <div class="flex items-center text-xs">
            <span class="w-3 h-3 bg-gray-400 rounded mr-1"></span>Lớp khác (Bận)
          </div>

          <div class="flex items-center text-xs">
            <span
              class="w-3 h-3 bg-red-100 rounded mr-1 border border-red-200"
            ></span
            >Khóa
          </div>
          <div class="flex items-center text-xs font-bold">
            <span class="w-3 h-3 bg-blue-500 rounded mr-1"></span>Đang sửa
          </div>
        </div>
      </div>
    </div>

    <div
      class="flex-1 bg-white p-2 rounded shadow border border-gray-200 relative min-h-[600px]"
    >
      <div
        v-if="isLoading"
        class="absolute inset-0 z-50 bg-white/90 flex items-center justify-center flex-col"
      >
        <el-icon class="is-loading text-4xl text-blue-600 mb-3"
          ><Loading
        /></el-icon>
        <span class="text-gray-500 text-sm">Đang tải lịch...</span>
      </div>
      <FullCalendar
        ref="fullCalendarRef"
        :options="calendarOptions"
        class="h-full custom-calendar"
      />
    </div>

    <el-dialog
      v-model="showDialog"
      title="Chi tiết buổi học"
      width="450px"
      append-to-body
      destroy-on-close
    >
      <el-form label-position="top" :model="tempSchedule">
        <el-form-item label="Tiêu đề" required>
          <el-input v-model="tempSchedule.title" />
        </el-form-item>
        <el-row :gutter="15">
          <el-col :span="12"
            ><el-form-item label="Bắt đầu"
              ><el-time-picker
                v-model="tempSchedule.startTime"
                format="HH:mm"
                class="w-full" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="Kết thúc"
              ><el-time-picker
                v-model="tempSchedule.endTime"
                format="HH:mm"
                class="w-full" /></el-form-item
          ></el-col>
        </el-row>
        <el-form-item label="Link Online"
          ><el-input v-model="tempSchedule.meetingUrl"
            ><template #prefix
              ><el-icon><Link /></el-icon></template></el-input
        ></el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-between w-full">
          <el-button v-if="isEditing" type="danger" link @click="handleDelete"
            >Xóa</el-button
          >
          <div class="ml-auto flex gap-2">
            <el-button
              v-if="isEditing"
              type="danger"
              plain
              icon="Bell"
              @click="handleOpenSOS"
            >
              Tìm người dạy thay
            </el-button>

            <el-button @click="showDialog = false">Hủy</el-button>
            <el-button type="primary" @click="handleSave">Lưu</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showLockDialog"
      title="Khóa lịch giảng viên"
      width="400px"
      append-to-body
    >
      <el-form label-position="top">
        <el-form-item label="Ngày khóa">
          <el-date-picker
            v-model="lockForm.date"
            type="date"
            placeholder="Chọn ngày"
            class="w-full"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-row :gutter="10">
          <el-col :span="12"
            ><el-form-item label="Từ giờ"
              ><el-time-picker
                v-model="lockForm.startTime"
                format="HH:mm"
                class="w-full" /></el-form-item
          ></el-col>
          <el-col :span="12"
            ><el-form-item label="Đến giờ"
              ><el-time-picker
                v-model="lockForm.endTime"
                format="HH:mm"
                class="w-full" /></el-form-item
          ></el-col>
        </el-row>
        <el-form-item label="Lý do"
          ><el-input v-model="lockForm.reason" placeholder="VD: Bận việc riêng"
        /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLockDialog = false">Hủy</el-button>
        <el-button
          type="danger"
          @click="handleLockSchedule"
          :loading="isLocking"
          >Xác nhận Khóa</el-button
        >
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAutoAssign"
      title="Gợi ý Giảng viên"
      width="480px"
      center
      append-to-body
      destroy-on-close
      class="smart-booking-modal"
    >
      <div v-if="isSearching" class="py-10 text-center">
        <div class="flex justify-center mb-4">
          <div
            class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"
          ></div>
        </div>
        <p class="text-gray-600 font-medium text-lg">
          Đang tìm giảng viên phù hợp...
        </p>
        <p class="text-gray-400 text-sm mt-1">
          Khung giờ: {{ searchDebugTime }}
        </p>
      </div>
      <div v-else-if="bestCandidate" class="text-center">
        <div
          class="bg-gradient-to-br from-blue-50 to-white p-6 rounded-xl border border-blue-100 shadow-sm mb-5"
        >
          <div class="relative inline-block mb-3">
            <el-avatar
              :src="bestCandidate.avatar"
              :size="80"
              icon="UserFilled"
              class="border-4 border-white shadow-md bg-white text-blue-500"
            />
            <div
              class="absolute bottom-0 right-0 bg-green-500 w-5 h-5 rounded-full border-2 border-white"
              title="Đang rảnh"
            ></div>
          </div>
          <h3 class="text-2xl font-bold text-gray-800 mb-1">
            {{ bestCandidate.fullName }}
          </h3>
          <p class="text-sm text-gray-500 mb-3">{{ bestCandidate.email }}</p>
          <div class="flex justify-center gap-2">
            <el-tag type="warning" effect="dark" round
              ><el-icon class="mr-1"><Trophy /></el-icon> Score:
              {{ bestCandidate.rankingScore }}</el-tag
            >
            <el-tag type="success" effect="plain" round
              ><el-icon class="mr-1"><Check /></el-icon> Hoàn toàn rảnh</el-tag
            >
          </div>
        </div>
        <p class="text-sm text-gray-600 mb-6">
          Giảng viên này có điểm đánh giá cao nhất và trống lịch vào khung giờ
          bạn chọn.
        </p>
      </div>
      <div v-else class="text-center py-8">
        <div class="text-6xl mb-4">😔</div>
        <h3 class="text-xl font-bold text-gray-700 mb-2">Rất tiếc!</h3>
        <p class="text-red-500 mb-4">
          Không có giảng viên nào rảnh vào khung giờ này.
        </p>
        <div class="bg-gray-100 p-3 rounded text-sm text-gray-500 inline-block">
          {{ searchDebugTime }}
        </div>
      </div>
      <template #footer>
        <div class="flex justify-center gap-3 pb-2" v-if="!isSearching">
          <el-button @click="showAutoAssign = false" size="default"
            >Đóng</el-button
          >
          <el-button
            v-if="bestCandidate"
            type="primary"
            size="large"
            class="!px-8 !font-bold"
            @click="confirmAutoAssign"
            >Chọn Giảng viên này</el-button
          >
        </div>
      </template>
    </el-dialog>

    <SubstituteRequestModal
      v-model:visible="substituteModal.visible"
      :class-data="
        props.classData || { id: props.currentClassId, title: 'Lớp hiện tại' }
      "
      :schedule-data="substituteModal.scheduleData"
      @success="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from "vue";
import FullCalendar from "@fullcalendar/vue3";
import dayGridPlugin from "@fullcalendar/daygrid";
import timeGridPlugin from "@fullcalendar/timegrid";
import interactionPlugin from "@fullcalendar/interaction";
import moment from "moment";
import request from "@/shared/services/request";
import {
  Loading,
  Link,
  UserFilled,
  Lock,
  Check,
  Trophy,
  Bell, // 🔥 Import Icon Bell
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
// 🔥 Import Modal SOS
import SubstituteRequestModal from "@/modules/class_service_management/pages/SubstituteRequestModal.vue";

// 🔥 FIX: Nhận thêm prop currentClassId và classData
const props = defineProps<{
  instructorId: number | null;
  initialSchedules?: any[];
  currentClassId?: number | null;
  classData?: any; // <--- THÊM DÒNG NÀY
}>();

const emit = defineEmits(["update:schedules", "select-instructor"]);

const isLoading = ref(false);
const calendarEvents = ref<any[]>([]);
const localSchedules = ref<any[]>([]);
const serverBusyEvents = ref<any[]>([]);

// Dialogs
const showDialog = ref(false);
const showDetailDialog = ref(false);
const detailEvent = ref<any>({});
const isEditing = ref(false);
const tempSchedule = reactive({
  id: "",
  title: "",
  startTime: new Date(),
  endTime: new Date(),
  meetingUrl: "",
});

// Smart Booking
const showAutoAssign = ref(false);
const isSearching = ref(false);
const bestCandidate = ref<any>(null);
const searchDebugTime = ref("");

// Lock Dialog
const showLockDialog = ref(false);
const isLocking = ref(false);
const lockForm = reactive({
  date: "",
  startTime: new Date(),
  endTime: new Date(),
  reason: "",
});

// 🔥 State cho Modal SOS
const substituteModal = reactive({
  visible: false,
  scheduleData: null,
});

const realInstructorName = ref(""); // Biến lưu tên thật của giảng viên

const handleOpenSOS = () => {
  if (String(tempSchedule.id).includes("draft_")) {
    return ElMessage.warning("Vui lòng Lưu Lịch học trước khi tìm người dạy thay!");
  }

  substituteModal.scheduleData = {
    id: tempSchedule.id,
    startTime: tempSchedule.startTime,
    endTime: tempSchedule.endTime,
    title: tempSchedule.title,
    originalInstructorId: props.instructorId, 
    // 🔥 Ép nó dùng cái tên thật vừa tìm được ở Bước 2
    originalInstructorName: realInstructorName.value || "Không xác định", 
  };
  substituteModal.visible = true;
};

const loadData = async () => {
  isLoading.value = true;
  calendarEvents.value = [];

  try {
    const draftEvents = localSchedules.value.map((s) => ({
      id: s.id,
      title: s.title,
      start: s.start,
      end: s.end,
      color: "#3b82f6",
      editable: true,
      extendedProps: {
        type: "DRAFT",
        meetingUrl: s.meetingUrl,
      },
    }));

    const start = moment().startOf("month").toISOString();
    const end = moment().add(2, "month").endOf("month").toISOString();
    let svEvents = [];

    if (!props.instructorId) {
      const res: any = await request.get(
        "/admin/classes/aggregated-free-slots",
        { params: { from: start, to: end } },
      );
      svEvents = (res.result || []).map((slot: any) => ({
        start: slot.startTime,
        end: slot.endTime,
        display: "background",
        classNames: ["free-slot-bg"],
      }));
    } else {
      const [resS, resA] = await Promise.all([
        request.get(
          `/admin/classes/instructors/${props.instructorId}/schedules`,
        ),
        request.get(
          `/admin/classes/instructors/${props.instructorId}/availability`,
        ),
      ]);

      const currentDraftIds = localSchedules.value.map((s) => String(s.id));

      const busy = (resS as any).result
        .filter((s: any) => {
          if (currentDraftIds.includes(String(s.id))) return false;
          if (
            props.currentClassId &&
            s.classId &&
            String(s.classId) === String(props.currentClassId)
          )
            return false;
          return true;
        })
        .map((s: any) => ({
          title: s.classTitle
            ? `${s.classTitle}\n(${s.title})`
            : `Lớp khác: ${s.title}`,
          start: s.startTime,
          end: s.endTime,
          color: "#9ca3af",
          editable: false,
          extendedProps: {
            type: "BUSY",
            classTitle: s.classTitle,
            classStatus: s.classStatus,
            realTitle: s.title,
          },
        }));

      const locked = (resA as any).result
        .filter((l: any) => l.isLocked)
        .map((l: any) => ({
          id: `locked_${l.id}`,
          title: `⛔ ${l.reason || "Bận"}`,
          start: l.startTime,
          end: l.endTime,
          color: "#fee2e2",
          textColor: "#ef4444",
          editable: false,
          extendedProps: { type: "LOCKED", dbId: l.id },
        }));
      svEvents = [...busy, ...locked];
    }
    serverBusyEvents.value = svEvents;
    calendarEvents.value = [...svEvents, ...draftEvents];
  } catch (e) {
    console.error(e);
  } finally {
    isLoading.value = false;
  }
};

watch(
  () => props.instructorId,
  async (newVal) => {
    loadData(); // Code cũ
    
    // 🔥 CODE THÊM: Tự đi tìm tên thật của Giảng viên khi có ID
    if (newVal) {
      try {
        const res: any = await request.get("/admin/classes/instructors-list");
        const gv = (res.result || []).find((i: any) => i.id === newVal);
        if (gv) realInstructorName.value = gv.fullName;
      } catch(e) {
        console.error("Lỗi tìm tên GV", e);
      }
    } else {
      realInstructorName.value = "";
    }
  },
  { immediate: true },
);

watch(
  () => props.initialSchedules,
  (newVal) => {
    if (newVal && newVal.length > 0) {
      localSchedules.value = newVal.map((s) => ({
        id: s.id || "draft_" + Math.random(),
        title: s.title,
        start: s.start || s.startTime,
        end: s.end || s.endTime,
        meetingUrl: s.meetingUrl,
      }));
      loadData();
    }
  },
  { deep: true, immediate: true },
);

// Tìm đến hàm handleSelect và thay bằng đoạn này:
const handleSelect = (info: any) => {
  if (!props.instructorId) {
    // ... (Phần Smart Booking giữ nguyên)
    searchDebugTime.value = `${moment(info.start).format("HH:mm")} - ${moment(info.end).format("HH:mm")}`;

    // 🔥 FIX: Chỉ chặn nếu ngày chọn là NGÀY HÔM QUA trở về trước
    if (moment(info.start).isBefore(moment(), "day")) {
      info.view.calendar.unselect();
      return ElMessage.warning("Không thể tìm giảng viên cho quá khứ!");
    }

    // 🔥 DÒNG CẦN SỬA: Bỏ .utc() đi
    let s = moment(info.start).format("YYYY-MM-DDTHH:mm:ss");
    let e = moment(info.end).format("YYYY-MM-DDTHH:mm:ss");
    
    showAutoAssign.value = true;
    isSearching.value = true;
    bestCandidate.value = null;
    request
      .post("/admin/classes/suggest-instructor", { startTime: s, endTime: e })
      .then((res: any) => {
        if (res.result) bestCandidate.value = res.result;
      })
      .catch((err) => {
        ElMessage.error("Lỗi khi tìm giảng viên");
      })
      .finally(() => (isSearching.value = false));
  } else {
    // Logic Tạo lịch thủ công
    if (moment(info.start).isBefore(moment(), "day")) {
      info.view.calendar.unselect();
      return ElMessage.warning(
        "Không thể tạo lịch học cho ngày trong quá khứ!",
      );
    }

    tempSchedule.id = "draft_" + Date.now();
    tempSchedule.startTime = info.start;
    tempSchedule.endTime = info.end;
    tempSchedule.title = "Buổi học";
    tempSchedule.meetingUrl = "";
    isEditing.value = false;
    showDialog.value = true;
  }
};  

const handleEventClick = (info: any) => {
  const p = info.event.extendedProps;

  // 1. Xử lý Lịch Khóa (Màu đỏ)
  if (p.type === "LOCKED") {
    ElMessageBox.confirm("Mở khóa lịch này?", "Xác nhận", {
      type: "warning",
      confirmButtonText: "Mở khóa",
    }).then(async () => {
      await request.delete(`/admin/classes/instructors/availability/${p.dbId}`);
      loadData();
    });
    return;
  }

  // 2. Xử lý Lịch Server/Lớp khác (Màu xám)
  if (p.type === "BUSY") {
    detailEvent.value = {
      title: p.realTitle || info.event.title,
      classTitle: p.classTitle || "Lớp khác",
      classStatus: p.classStatus,
      start: info.event.start,
      end: info.event.end,
    };
    showDetailDialog.value = true;
    return;
  }

  // 3. Xử lý Lịch Draft/Local (Màu xanh) - Cho phép sửa
  const eventId = String(info.event.id);
  const draft = localSchedules.value.find((x) => String(x.id) === eventId);

  if (draft) {
    tempSchedule.id = draft.id;
    tempSchedule.startTime = moment(draft.start).toDate();
    tempSchedule.endTime = moment(draft.end).toDate();
    tempSchedule.title = draft.title;
    tempSchedule.meetingUrl = draft.meetingUrl || "";
    isEditing.value = true;
    showDialog.value = true;
  } else {
    console.warn("Không tìm thấy draft schedule với ID:", eventId);
  }
};

const handleSave = () => {
  if (!tempSchedule.title) return ElMessage.warning("Nhập tiêu đề!");
  const newItem = {
    id: tempSchedule.id,
    title: tempSchedule.title,
    start: moment(tempSchedule.startTime).format("YYYY-MM-DDTHH:mm:ss"),
    end: moment(tempSchedule.endTime).format("YYYY-MM-DDTHH:mm:ss"),
    meetingUrl: tempSchedule.meetingUrl,
  };
  const idx = localSchedules.value.findIndex((d) => d.id === newItem.id);
  if (idx !== -1) localSchedules.value[idx] = newItem;
  else localSchedules.value.push(newItem);
  emit("update:schedules", localSchedules.value);
  loadData();
  showDialog.value = false;
};

const handleDelete = async () => {
  const isDraft = String(tempSchedule.id).includes("draft_");

  try {
    if (!isDraft) {
      await ElMessageBox.confirm(
        "Bạn có chắc muốn xóa buổi học này không?",
        "Cảnh báo xóa",
        {
          confirmButtonText: "Xóa ngay",
          cancelButtonText: "Hủy",
          type: "warning",
        },
      );
      await request.delete(`/admin/classes/schedules/${tempSchedule.id}`);
      ElMessage.success("Đã xóa buổi học thành công!");
    } else {
      ElMessage.success("Đã xóa lịch nháp!");
    }

    localSchedules.value = localSchedules.value.filter(
      (d) => String(d.id) !== String(tempSchedule.id),
    );

    emit("update:schedules", localSchedules.value);
    loadData();
    showDialog.value = false;
  } catch (e) {
    if (e !== "cancel") {
      ElMessage.error("Lỗi khi xóa: " + (e.message || e));
    }
  }
};
const handleLockSchedule = async () => {
  if (!lockForm.date || !lockForm.startTime || !lockForm.endTime)
    return ElMessage.warning("Nhập đủ thời gian");
  isLocking.value = true;
  try {
    const sTime = moment(lockForm.startTime).format("HH:mm:ss");
    const eTime = moment(lockForm.endTime).format("HH:mm:ss");
    await request.post(
      `/admin/classes/instructors/${props.instructorId}/availability/lock`,
      {
        startDate: lockForm.date,
        startTime: sTime,
        endTime: eTime,
        reason: lockForm.reason,
      },
    );
    ElMessage.success("Đã khóa lịch!");
    showLockDialog.value = false;
    loadData();
  } catch (e) {
    ElMessage.error("Lỗi khóa lịch");
  } finally {
    isLocking.value = false;
  }
};

const validateScheduleOverlap = () => {
  for (const draft of localSchedules.value) {
    const dStart = moment(draft.start);
    const dEnd = moment(draft.end);
    for (const busy of serverBusyEvents.value) {
      const bStart = moment(busy.start);
      const bEnd = moment(busy.end);
      if (dStart.isBefore(bEnd) && dEnd.isAfter(bStart)) return false;
    }
  }
  return true;
};

const removeScheduleExternal = (id: string) => {
  localSchedules.value = localSchedules.value.filter((s) => s.id !== id);
  emit("update:schedules", localSchedules.value);
  loadData();
};

const confirmAutoAssign = () => {
  if (bestCandidate.value) {
    emit("select-instructor", bestCandidate.value);
    showAutoAssign.value = false;
  }
};

defineExpose({
  validateOverlap: validateScheduleOverlap,
  removeSchedule: removeScheduleExternal,
});

const calendarOptions = reactive({
  plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
  initialView: "timeGridWeek",
  slotMinTime: "00:00:00",
  slotMaxTime: "24:00:00",
  selectable: true,
  selectMirror: true,
  locale: "vi",
  allDayText: "Cả ngày",
  buttonText: {
    today: "Hôm nay"
  },
  height: "auto",
  events: calendarEvents,
  select: handleSelect,
  eventClick: handleEventClick,
});
</script>

<style>
.free-slot-bg {
  background-color: #ecfdf5 !important;
  border: 1px dashed #34d399 !important;
  opacity: 0.8;
  pointer-events: none;
}
.fc-event {
  cursor: pointer;
}
</style>
