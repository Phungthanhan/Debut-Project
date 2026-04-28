<template>
  <div class="h-full flex flex-col custom-inherit-font">
    <div class="flex flex-wrap justify-between items-center mb-4 px-2 gap-4">
      <div
        class="text-sm font-extrabold text-slate-700 bg-slate-100 px-3 py-1.5 rounded-lg border border-slate-200"
      >
        📅 Lịch học:
        <span class="text-indigo-600">{{ localSchedules.length }}</span> buổi
      </div>

      <div class="flex flex-wrap gap-2 items-center">
        <el-button
          v-if="instructorId"
          type="danger"
          size="small"
          plain
          icon="Lock"
          class="!rounded-lg !font-bold hover:!bg-rose-50 border-rose-200 text-rose-600 mr-2"
          @click="showLockDialog = true"
        >
          Báo bận
        </el-button>

        <div class="flex flex-wrap gap-2">
          <div
            class="flex items-center text-xs font-semibold px-2.5 py-1 rounded-md bg-emerald-50 border border-emerald-200 text-emerald-700"
            v-if="!instructorId"
          >
            <span
              class="w-2.5 h-2.5 rounded-full bg-emerald-400 mr-2 shadow-sm"
            ></span
            >Gợi ý (Rảnh)
          </div>
          <div
            class="flex items-center text-xs font-medium px-2.5 py-1 rounded-md bg-slate-100 border border-slate-200 text-slate-600"
          >
            <span class="w-2.5 h-2.5 rounded-full bg-slate-400 mr-2"></span>Lớp
            khác (Bận)
          </div>
          <div
            class="flex items-center text-xs font-medium px-2.5 py-1 rounded-md bg-rose-50 border border-rose-200 text-rose-600"
          >
            <span class="w-2.5 h-2.5 rounded-full bg-rose-400 mr-2"></span>Khóa
          </div>
          <div
            class="flex items-center text-xs font-bold px-2.5 py-1 rounded-md bg-indigo-50 border border-indigo-200 text-indigo-700"
          >
            <span
              class="w-2.5 h-2.5 rounded-full bg-blue-500 mr-2 shadow-sm"
            ></span
            >Đang xếp
          </div>
        </div>
      </div>
    </div>

    <div
      class="flex-1 bg-white p-3 rounded-2xl shadow-sm border border-slate-200 relative min-h-[600px] overflow-hidden"
    >
      <div
        v-if="isLoading"
        class="absolute inset-0 z-50 bg-white/80 backdrop-blur-sm flex items-center justify-center flex-col rounded-2xl"
      >
        <el-icon class="is-loading text-4xl text-indigo-500 mb-4"
          ><Loading
        /></el-icon>
        <span class="text-slate-600 font-semibold tracking-wide"
          >Đang tải lịch...</span
        >
      </div>
      <FullCalendar
        ref="fullCalendarRef"
        :options="calendarOptions"
        class="h-full custom-calendar premium-calendar"
      />
    </div>

    <el-dialog
      v-model="showDialog"
      title="🗓 Chi tiết buổi học"
      width="480px"
      append-to-body
      destroy-on-close
      class="premium-dialog custom-inherit-font"
    >
     <el-form ref="scheduleFormRef" :rules="scheduleRules" label-position="top" :model="tempSchedule" class="px-2">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Bắt đầu" class="font-bold text-slate-700">
              <el-time-picker
                v-model="tempSchedule.startTime"
                format="HH:mm"
                class="w-full premium-input"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Kết thúc" class="font-bold text-slate-700">
              <el-time-picker
                v-model="tempSchedule.endTime"
                format="HH:mm"
                class="w-full premium-input"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Link Online (Zoom/Meet/Tự động)" prop="meetingUrl" class="font-bold text-slate-700 mb-1">
          <div class="flex flex-col gap-2 w-full">
            <div class="flex gap-2 w-full">
              <el-input 
                v-model="tempSchedule.meetingUrl" 
                class="premium-input flex-1" 
                size="large" 
                placeholder="Nhập link hoặc bấm tạo tự động..."
                :disabled="!canGenerateMeetLink"
              >
                <template #prefix><el-icon class="text-indigo-400"><Link /></el-icon></template>
              </el-input>
              
              <el-tooltip
                :content="meetLinkTooltipText"
                placement="top"
                :disabled="canGenerateMeetLink"
              >
                <span> <el-button 
                    type="success" 
                    size="large" 
                    class="!rounded-xl !font-bold" 
                    :loading="isGeneratingMeet" 
                    @click="handleGenerateMeet"
                    :disabled="!canGenerateMeetLink"
                  >
                    Tạo Link Meet
                  </el-button>
                </span>
              </el-tooltip>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-between w-full items-center custom-inherit-font border-t border-slate-100 pt-4 mt-2">
          
          <div class="flex items-center gap-2">
            <el-button
              v-if="isEditing"
              type="danger"
              text
              @click="handleDelete"
              class="!font-bold hover:bg-rose-50 !rounded-xl !m-0"
            >
              Xóa lịch này
            </el-button>
            
            <el-button
              v-if="isEditing"
              type="danger"
              plain
              class="!rounded-xl !font-bold shadow-sm !m-0 bg-rose-50 hover:bg-rose-100 border-rose-200"
              @click="handleOpenSOS"
            >
              <el-icon class="mr-1.5"><Bell /></el-icon> Tìm GV dạy thay
            </el-button>
          </div>

          <div class="flex items-center gap-3">
            <el-button
              size="large"
              class="!rounded-xl hover:bg-slate-50 !m-0"
              @click="showDialog = false"
            >
              Hủy
            </el-button>
            <el-button
              type="primary"
              size="large"
              class="!rounded-xl !px-6 !font-bold shadow-indigo-glow border-none !m-0"
              style="background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);"
              @click="handleSave"
            >
              Lưu
            </el-button>
          </div>

        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showLockDialog"
      title="🔒 Khóa lịch giảng viên"
      width="450px"
      append-to-body
      class="premium-dialog custom-inherit-font"
    >
      <el-form label-position="top" :model="lockForm" class="px-2">
        <el-form-item label="Ngày khóa" class="font-bold text-slate-700">
          <el-date-picker
            v-model="lockForm.date"
            type="date"
            placeholder="Chọn ngày"
            class="w-full premium-input"
            size="large"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledPastDates" 
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Từ giờ" class="font-bold text-slate-700">
              <el-time-picker
                v-model="lockForm.startTime"
                format="HH:mm"
                class="w-full premium-input"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Đến giờ" class="font-bold text-slate-700">
              <el-time-picker
                v-model="lockForm.endTime"
                format="HH:mm"
                class="w-full premium-input"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Lý do báo bận" class="font-bold text-slate-700" required>
          <el-input 
            v-model="lockForm.reason" 
            maxlength="500" 
            show-word-limit 
            placeholder="VD: Việc gia đình (Bắt buộc nhập)..." 
            class="premium-input" 
            size="large" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div
          class="flex justify-end gap-3 pt-4 border-t border-slate-100 mt-2 custom-inherit-font"
        >
          <el-button
            size="large"
            class="!rounded-xl hover:bg-slate-50"
            @click="showLockDialog = false"
            >Hủy</el-button
          >
          <el-button
            type="danger"
            size="large"
            @click="handleLockSchedule"
            :loading="isLocking"
            class="!rounded-xl !px-6 !font-bold shadow-rose-glow border-none"
          >
            Xác nhận Khóa
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showAutoAssign"
      title="✨ Gợi ý Giảng viên"
      width="500px"
      center
      append-to-body
      destroy-on-close
      class="premium-dialog custom-inherit-font"
    >
      <div v-if="isSearching" class="py-12 text-center">
        <div class="flex justify-center mb-5">
          <div
            class="animate-spin rounded-full h-14 w-14 border-b-4 border-indigo-600"
          ></div>
        </div>
        <p class="text-slate-800 font-extrabold text-xl mb-2">
          Đang tìm giảng viên phù hợp...
        </p>
        <p
          class="text-slate-500 font-medium bg-slate-100 inline-block px-3 py-1 rounded-lg"
        >
          Khung giờ: {{ searchDebugTime }}
        </p>
      </div>

      <div v-else-if="bestCandidate" class="text-center px-2">
        <div
          class="bg-white p-6 rounded-3xl border border-slate-100 shadow-xl mb-6 relative overflow-hidden group"
        >
          <div
            class="absolute top-0 left-0 w-full h-24 bg-gradient-to-r from-indigo-500 to-purple-500 opacity-90"
          ></div>
          <div class="relative inline-block mb-3 mt-8">
            <el-avatar
              :src="bestCandidate.avatar"
              :size="90"
              icon="UserFilled"
              class="border-4 border-white shadow-lg bg-white text-indigo-500"
            />
            <div
              class="absolute bottom-1 right-1 bg-emerald-500 w-5 h-5 rounded-full border-2 border-white shadow-sm"
              title="Đang rảnh"
            ></div>
          </div>
          <h3
            class="text-2xl font-extrabold text-slate-800 mb-1 tracking-tight"
          >
            {{ bestCandidate.fullName }}
          </h3>
          <p class="text-sm text-slate-500 mb-4 font-medium">
            {{ bestCandidate.email }}
          </p>
          <div class="flex justify-center gap-3">
            <el-tag
              type="warning"
              effect="dark"
              round
              class="!px-4 !font-bold shadow-sm"
            >
              <el-icon class="mr-1.5"><Trophy /></el-icon> Score:
              {{ bestCandidate.rankingScore }}
            </el-tag>
            <el-tag
              type="success"
              effect="plain"
              round
              class="!px-4 !font-bold bg-emerald-50 border-emerald-200"
            >
              <el-icon class="mr-1.5"><Check /></el-icon> Hoàn toàn rảnh
            </el-tag>
          </div>
        </div>
        <p class="text-sm text-slate-600 mb-2 leading-relaxed">
          Hệ thống tìm thấy <b>Giảng viên có điểm đánh giá cao nhất</b> và trống
          lịch vào khung giờ bạn yêu cầu.
        </p>
      </div>

      <div v-else class="text-center py-10 px-4">
        <div
          class="w-20 h-20 bg-rose-50 rounded-full flex items-center justify-center mx-auto mb-4 border-4 border-rose-100"
        >
          <span class="text-4xl">😔</span>
        </div>
        <h3 class="text-2xl font-extrabold text-slate-800 mb-2">Rất tiếc!</h3>
        <p class="text-slate-600 mb-5 leading-relaxed">
          Không có giảng viên nào trống lịch vào khung giờ này. Vui lòng thử một
          khung giờ khác.
        </p>
        <div
          class="bg-slate-100 p-3 rounded-xl text-sm font-bold text-slate-500 inline-block border border-slate-200"
        >
          {{ searchDebugTime }}
        </div>
      </div>

      <template #footer>
        <div class="flex justify-center gap-3 pb-3 pt-2" v-if="!isSearching">
          <el-button
            size="large"
            class="!rounded-xl !font-semibold hover:bg-slate-50"
            @click="showAutoAssign = false"
            >Đóng</el-button
          >
          <el-button
            v-if="bestCandidate"
            type="primary"
            size="large"
            class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none"
            style="
              background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
            "
            @click="confirmAutoAssign"
          >
            Chọn Giảng viên này
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showDetailDialog"
      title="📌 Chi tiết lịch bận"
      width="450px"
      append-to-body
      class="premium-dialog custom-inherit-font"
    >
      <div class="px-2" v-if="detailEvent">
        <div class="bg-slate-50 p-4 rounded-xl border border-slate-200 mb-2">
          
          <div class="flex items-center gap-2 mb-4 text-indigo-600 font-extrabold text-base border-b border-slate-200 pb-3">
            <el-icon class="text-lg"><Clock /></el-icon>
            <span>{{ formatDateTime(detailEvent.start) }} - {{ formatTime(detailEvent.end) }}</span>
          </div>

          <div v-if="detailEvent.type === 'LOCKED'">
            <div class="text-xs text-slate-500 mb-1 uppercase font-bold tracking-wide">Lý do báo bận:</div>
            <div class="font-bold text-rose-600 text-lg">{{ detailEvent.reason }}</div>
          </div>

          <div v-else-if="detailEvent.type === 'BUSY'">
            <div class="text-xs text-slate-500 mb-1 uppercase font-bold tracking-wide">Đang dạy lớp:</div>
            <div class="font-bold text-slate-800 text-base mb-3">{{ detailEvent.classTitle }}</div>
            
            <div class="text-xs text-slate-500 mb-1 uppercase font-bold tracking-wide">Nội dung buổi học:</div>
            <div class="font-bold text-slate-800">{{ detailEvent.title }}</div>
          </div>
          
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-2">
          <el-button class="!rounded-xl" @click="showDetailDialog = false">Đóng</el-button>
          
          <el-button
            v-if="detailEvent?.type === 'LOCKED'"
            type="danger"
            class="!rounded-xl !font-bold shadow-rose-glow border-none"
            @click="handleUnlock"
          >
            Mở khóa lịch này
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
  v-model="showInstructorDialog"
  title="👨‍🏫 Chọn Giảng Viên"
  width="500px"
  append-to-body
  class="premium-dialog custom-inherit-font"
>
  <div class="px-2">
    <p class="text-sm text-slate-500 mb-4 font-medium">Chọn một giảng viên từ danh sách để bắt đầu xếp lịch.</p>
    <el-select
      v-model="tempInstructorId"
      placeholder="-- Chọn Giảng Viên --"
      class="w-full premium-input"
      size="large"
      filterable
      @change="handleInstructorChange"
    >
      <el-option
        v-for="gv in instructorOptions"
        :key="gv.id"
        :label="gv.fullName || gv.email"
        :value="gv.id"
      />
    </el-select>
  </div>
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
import { ref, reactive, watch, computed } from "vue";
import FullCalendar from "@fullcalendar/vue3";
import dayGridPlugin from "@fullcalendar/daygrid";
import { useClassStore } from "@/modules/class_service_management/stores/class.store";
import timeGridPlugin from "@fullcalendar/timegrid";
import interactionPlugin from "@fullcalendar/interaction";
import moment from "moment";
import request from "@/shared/services/request";
import {
  Loading,
  Link,
  Check,
  Trophy,
  Bell,
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import SubstituteRequestModal from "@/modules/class_service_management/pages/SubstituteRequestModal.vue";
import { ClassService } from "@/modules/class_service_management/services/class.service"; // Hoặc đường dẫn tương ứng trong project của sếp

const props = defineProps<{
  instructorId: number | null;
  initialSchedules?: any[];
  currentClassId?: number | null;
  classData?: any;
}>();
const emit = defineEmits(["update:schedules", "select-instructor"]);

const classStore = useClassStore();
const tempInstructorId = ref<number | null>(null);
const instructorOptions = computed(() => classStore.instructors);
const showInstructorDialog = ref(false);
const isLoading = ref(false);
const calendarEvents = ref<any[]>([]);
const localSchedules = ref<any[]>([]);
const serverBusyEvents = ref<any[]>([]);
const formatDateTime = (d: any) => d ? moment(d).format("HH:mm - DD/MM/YYYY") : "";
const formatTime = (d: any) => d ? moment(d).format("HH:mm") : "";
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

const scheduleFormRef = ref();
const showAutoAssign = ref(false);
const isSearching = ref(false);
const bestCandidate = ref<any>(null);
const searchDebugTime = ref("");

const showLockDialog = ref(false);
const isLocking = ref(false);
const lockForm = reactive({
  date: "",
  startTime: new Date(),
  endTime: new Date(),
  reason: "",
});

const substituteModal = reactive({ visible: false, scheduleData: undefined as any });
const realInstructorName = ref("");

const scheduleRules = reactive({
 meetingUrl: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value || String(value).trim() === "") {
            return callback();
        }
        
        const strVal = String(value).trim();
        if (strVal.length < 3) return callback(new Error("Link phải >= 3 ký tự!"));
        if (strVal.length > 255) return callback(new Error("Link không được vượt quá 255 ký tự!"));
        if (!strVal.includes("meet.google.com/")) return callback(new Error("Phải chứa 'meet.google.com/'!"));
        if (/[<>]/.test(strVal)) return callback(new Error("Chứa ký tự độc hại!"));
        
        callback(); 
      },
      trigger: "blur"
    }
  ]
});

const handleOpenSOS = () => {
  if (String(tempSchedule.id).includes("draft_"))
    return ElMessage.warning(
      "Vui lòng Lưu Lịch học trước khi tìm người dạy thay!",
    );
  substituteModal.scheduleData = {
    id: tempSchedule.id,
    startTime: tempSchedule.startTime,
    endTime: tempSchedule.endTime,
    title: tempSchedule.title,
    originalInstructorId: props.instructorId,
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
      color: "#4f46e5",
      editable: true,
      extendedProps: { type: "DRAFT", meetingUrl: s.meetingUrl },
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
          color: "#94a3b8",
          editable: false,
          extendedProps: {
            type: "BUSY",
            classTitle: s.classTitle,
            classStatus: s.classStatus,
            realTitle: s.title,
          },
        }));

      // 🔥 XÓA CÁI ĐIỀU KIỆN (l.reason) đi để nó không nhận nhầm Lịch Rảnh thành Báo Bận nữa
      const locked = (resA as any).result
        .filter((l: any) => l.isLocked === true || l.locked === true || l.status === 'LOCKED')
        .map((l: any) => {
          const d = l.startDate || l.date || ""; 
          
          let startStr = l.startTime;
          let endStr = l.endTime;
          if (d && l.startTime && !l.startTime.includes('T')) startStr = `${d}T${l.startTime}`;
          if (d && l.endTime && !l.endTime.includes('T')) endStr = `${d}T${l.endTime}`;

          return {
            id: `locked_${l.id}`,
            title: `⛔ ${l.reason || "Bận"}`,
            start: startStr,
            end: endStr,
            color: "#fef2f2",
            textColor: "#e11d48",
            editable: false,
            classNames: ["locked-slot-border"],
            extendedProps: { type: "LOCKED", dbId: l.id, reason: l.reason },
          };
        });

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

const handleInstructorChange = (id: number) => {
  const gv = instructorOptions.value.find((i: any) => i.id === id);
  if (gv) {
    emit('select-instructor', gv);
    showInstructorDialog.value = false;
    tempInstructorId.value = null; 
  }
};

watch(
  () => props.instructorId,
  async (newVal) => {
    loadData();
    if (newVal) {
      try {
        const res: any = await request.get("/admin/classes/instructors-list");
        const gv = (res.result || []).find((i: any) => i.id === newVal);
        if (gv) realInstructorName.value = gv.fullName;
      } catch (e) {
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

const handleSelect = (info: any) => {
  if (!props.instructorId) {
    const calendarApi = info.view.calendar;
    calendarApi.unselect();

    if (moment(info.start).isBefore(moment(), "day")) {
      return ElMessage.warning("Không thể tìm giảng viên cho quá khứ!");
    }

    // Tích hợp logic Confirm theo snippet của bạn
    ElMessageBox.confirm(
      "Vui lòng chọn giảng viên trước khi sắp xếp lịch học. Bạn có muốn chọn giảng viên ngay không?",
      "Chưa chọn giảng viên",
      {
        confirmButtonText: "Chọn giảng viên",
        cancelButtonText: "Hủy (Dùng Smart Booking)",
        type: "warning",
      }
    ).then(() => {
      // HÀNH ĐỘNG: Mở dialog để chọn giảng viên thủ công [cite: 653]
      showInstructorDialog.value = true;
    }).catch((action) => {
      // TÍCH HỢP: Nếu bấm Hủy, hệ thống vẫn chạy logic Smart Booking cũ 
      if (action === 'cancel') {
        searchDebugTime.value = `${moment(info.start).format("HH:mm")} - ${moment(info.end).format("HH:mm")}`;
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
          .catch(() => {
            ElMessage.error("Lỗi khi tìm giảng viên");
          })
          .finally(() => (isSearching.value = false));
      }
    });

  } else {
    // 2. TRƯỜNG HỢP: ĐÃ CÓ GIẢNG VIÊN (Giữ nguyên các bước validate 1-7 của bạn) [cite: 903-917]
    if (moment(info.start).isBefore(moment(), "day")) {
      info.view.calendar.unselect();
      return ElMessage.warning("Không thể tạo lịch học cho ngày trong quá khứ!");
    }

    const selectStart = moment(info.start);
    const selectEnd = moment(info.end);

    if (!selectEnd.isAfter(selectStart)) {
      info.view.calendar.unselect();
      return ElMessage.warning("Giờ kết thúc phải sau giờ bắt đầu!");
    }

    const durationMinutes = selectEnd.diff(selectStart, 'minutes');
    if (durationMinutes < 30) {
      info.view.calendar.unselect();
      return ElMessage.warning("Thời gian buổi học phải kéo dài ít nhất 30 phút!");
    }
    
    // Kiểm tra trùng lịch Server & Local [cite: 909-913]
    const isOverlapping = serverBusyEvents.value.some((event: any) => {
      if (event.extendedProps?.type !== "LOCKED" && event.extendedProps?.type !== "SCHEDULED") return false;
      return selectStart.isBefore(moment(event.end)) && selectEnd.isAfter(moment(event.start));
    });

    if (isOverlapping) {
      info.view.calendar.unselect();
      return ElMessage.warning("Khoảng thời gian này đã có lịch, vui lòng chọn giờ khác!");
    }

    if (localSchedules.value.length >= 1) {
      info.view.calendar.unselect();
      return ElMessage.warning("Lớp học này chỉ được phép tạo tối đa 1 buổi học!");
    }

    // Mở popup nhập thông tin buổi học [cite: 916-917]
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

  // 1. Nếu click vào Lịch Báo Bận (LOCKED)
  if (p.type === "LOCKED") {
    detailEvent.value = {
      type: "LOCKED",
      id: p.dbId,
      reason: p.reason || info.event.title.replace('⛔ ', ''),
      start: info.event.start,
      end: info.event.end,
    };
    showDetailDialog.value = true;
    return;
  }

  if (p.type === "BUSY") {
    detailEvent.value = {
      type: "BUSY",
      title: p.realTitle || info.event.title,
      classTitle: p.classTitle || "Lớp khác",
      classStatus: p.classStatus,
      start: info.event.start,
      end: info.event.end,
    };
    showDetailDialog.value = true;
    return;
  }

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
  }
};

const handleUnlock = async () => {
  try {
    await ElMessageBox.confirm("Bạn có chắc chắn muốn mở khóa lịch bận này không?", "Xác nhận mở khóa", {
      type: "warning",
      confirmButtonText: "Mở khóa",
      cancelButtonText: "Hủy"
    });
    await request.delete(`/admin/classes/instructors/availability/${detailEvent.value.id}`);
    ElMessage.success("Đã mở khóa lịch thành công!");
    showDetailDialog.value = false;
    loadData();
  } catch (e: any) {
    if (e !== "cancel") ElMessage.error("Lỗi khi mở khóa lịch!");
  }
};

const handleSave = async () => {
  if (!scheduleFormRef.value) return;

  const scheduleStart = moment(tempSchedule.startTime);
  const scheduleEnd = moment(tempSchedule.endTime);

  // 1. Thời gian bắt đầu phải ở TƯƠNG LAI
  if (scheduleStart.isSameOrBefore(moment())) {
    return ElMessage.warning("Thời gian bắt đầu buổi học phải ở TƯƠNG LAI (Sau thời điểm hiện tại)!");
  }

  // 2. Giờ kết thúc phải SAU giờ bắt đầu
  if (scheduleEnd.isSameOrBefore(scheduleStart)) {
    return ElMessage.warning("Giờ kết thúc phải sau giờ bắt đầu!");
  }

  // 3. Thời lượng tối thiểu 30 PHÚT
  const durationMinutes = scheduleEnd.diff(scheduleStart, 'minutes');
  if (durationMinutes < 30) {
    return ElMessage.warning("Thời gian buổi học phải kéo dài ít nhất 30 phút!");
  }

  // 4. CHỐNG TRÙNG LỊCH (Overlap) với lịch Server (Trừ chính nó nếu đang edit)
  const isOverlappingServer = serverBusyEvents.value.some((event: any) => {
    if (event.extendedProps?.type !== "LOCKED" && event.extendedProps?.type !== "SCHEDULED") return false;
    if (String(event.id) === String(tempSchedule.id)) return false; // Bỏ qua chính nó

    const eventStart = moment(event.start);
    const eventEnd = moment(event.end);
    return scheduleStart.isBefore(eventEnd) && scheduleEnd.isAfter(eventStart);
  });

  if (isOverlappingServer) {
    return ElMessage.warning("Khung giờ này trùng với lịch bận hoặc lịch dạy khác của Giảng viên!");
  }

  // 5. CHỐNG TRÙNG LỊCH với các buổi Nháp khác (Local Drafts)
  const isOverlappingLocal = localSchedules.value.some((draft: any) => {
    if (String(draft.id) === String(tempSchedule.id)) return false; // Bỏ qua chính nó
    
    const draftStart = moment(draft.start || draft.startTime);
    const draftEnd = moment(draft.end || draft.endTime);
    return scheduleStart.isBefore(draftEnd) && scheduleEnd.isAfter(draftStart);
  });

  if (isOverlappingLocal) {
    return ElMessage.warning("Khung giờ này bị trùng với một buổi học nháp khác bạn vừa tạo!");
  }

  // Vượt qua hết vòng gửi xe thì mới cho Validate Form và Lưu
  await scheduleFormRef.value.validate((valid: boolean, fields: any) => {
    if (valid) {
      const newItem = {
        id: tempSchedule.id,
        title: tempSchedule.title,
        start: scheduleStart.format("YYYY-MM-DDTHH:mm:ss"),
        end: scheduleEnd.format("YYYY-MM-DDTHH:mm:ss"),
        meetingUrl: tempSchedule.meetingUrl,
      };
      
      const idx = localSchedules.value.findIndex((d) => d.id === newItem.id);
      if (idx !== -1) localSchedules.value[idx] = newItem;
      else localSchedules.value.push(newItem);
      
      emit("update:schedules", localSchedules.value);
      loadData();
      showDialog.value = false;
    } else {
      ElMessage.warning("Vui lòng kiểm tra lại các trường bị báo đỏ!");
      console.log("Lỗi validate:", fields);
    }
  });
};

const disabledPastDates = (time: Date) => {
  return time.getTime() < new Date().setHours(0, 0, 0, 0);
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
  } catch (e: any) {
    if (e !== "cancel") ElMessage.error("Lỗi khi xóa: " + (e.message || e));
  }
};

const handleLockSchedule = async () => {
  if (!lockForm.date || !lockForm.startTime || !lockForm.endTime)
    return ElMessage.warning("Vui lòng nhập đủ thời gian!");

  if (!lockForm.reason || !lockForm.reason.trim()) {
    return ElMessage.warning("Vui lòng nhập lý do báo bận!");
  }

  const start = moment(lockForm.startTime, "HH:mm:ss");
  const end = moment(lockForm.endTime, "HH:mm:ss");

  if (end.isSameOrBefore(start)) {
    return ElMessage.warning("Giờ kết thúc báo bận phải sau giờ bắt đầu!");
  }

  isLocking.value = true;
  try {
    const sTime = start.format("HH:mm:ss");
    const eTime = end.format("HH:mm:ss");
    
    await request.post(
      `/admin/classes/instructors/${props.instructorId}/availability/lock`,
      {
        startDate: lockForm.date,
        startTime: sTime,
        endTime: eTime,
        reason: lockForm.reason.trim(),
      },
    );
    
    ElMessage.success("Đã khóa lịch thành công!");
    showLockDialog.value = false;
    lockForm.date = "";
    lockForm.reason = "";
    loadData();
  } catch (e) {
    ElMessage.error("Lỗi khóa lịch");
  } finally {
    isLocking.value = false;
  }
};

// 🔥 KIỂM TRA QUYỀN TẠO LINK MEET
const canGenerateMeetLink = computed(() => {
  // 1. Đang tạo mới lớp (chưa có ID) -> KHÓA
  if (!props.classData || !props.classData.id) return false; 
  
  const status = props.classData.status;
  // 2. Lớp đã chốt (CONFIRMED) hoặc Đang diễn ra -> MỞ CỬA
  if (['CONFIRMED', 'IN_PROGRESS'].includes(status)) return true;

  // 3. Lớp đang OPEN nhưng: Đủ học viên + Operator đã Accept -> MỞ CỬA
  const operatorStatus = props.classData.operatorStatus;
  const currentStudents = props.classData.currentStudents || 0;
  const targetStudents = props.classData.targetStudentCount || 0;

  if (status === 'OPEN' && operatorStatus === 'ACCEPTED' && currentStudents >= targetStudents && targetStudents > 0) {
    return true;
  }

  // Còn lại -> KHÓA
  return false;
});

// 🔥 TEXT HIỂN THỊ KHI TRỎ CHUỘT VÀO NÚT BỊ KHÓA
const meetLinkTooltipText = computed(() => {
  if (!props.classData || !props.classData.id) return "Vui lòng lưu lớp học lần đầu trước khi tạo Link Meet riêng.";
  return "Chỉ được phép tạo link khi lớp đã Chốt, hoặc khi Operator đã xác nhận và đủ sĩ số.";
});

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

const handleEventDropOrResize = (info: any) => {
  const newStart = moment(info.event.start);
  const newEnd = info.event.end ? moment(info.event.end) : moment(info.event.start).add(30, 'minutes');

  // 1. Chặn kéo về quá khứ
  if (newStart.isSameOrBefore(moment())) {
    ElMessage.warning("Không thể kéo lịch về quá khứ!");
    info.revert(); // Trả lại vị trí cũ
    return;
  }

  // 2. Chặn đè lên lịch Bận hoặc lịch Khóa
  const isOverlappingServer = serverBusyEvents.value.some((event: any) => {
    if (event.extendedProps?.type !== "LOCKED" && event.extendedProps?.type !== "BUSY") return false;
    if (String(event.id) === String(info.event.id)) return false;
    
    const eventStart = moment(event.start);
    const eventEnd = moment(event.end);
    return newStart.isBefore(eventEnd) && newEnd.isAfter(eventStart);
  });

  if (isOverlappingServer) {
    ElMessage.warning("Khung giờ này trùng với lịch bận hoặc lịch dạy khác của Giảng viên!");
    info.revert();
    return;
  }

  // 3. Chặn đè lên một lịch nháp khác
  const isOverlappingLocal = localSchedules.value.some((draft: any) => {
    if (String(draft.id) === String(info.event.id)) return false;
    const draftStart = moment(draft.start || draft.startTime);
    const draftEnd = moment(draft.end || draft.endTime);
    return newStart.isBefore(draftEnd) && newEnd.isAfter(draftStart);
  });

  if (isOverlappingLocal) {
    ElMessage.warning("Khung giờ này bị trùng với một buổi học nháp khác!");
    info.revert();
    return;
  }

  // 4. Cập nhật lại mảng dữ liệu localSchedules nếu qua hết các cửa kiểm duyệt
  const draftId = String(info.event.id);
  const targetIdx = localSchedules.value.findIndex((d) => String(d.id) === draftId);
  
  if (targetIdx !== -1) {
    localSchedules.value[targetIdx].start = newStart.format("YYYY-MM-DDTHH:mm:ss");
    localSchedules.value[targetIdx].end = newEnd.format("YYYY-MM-DDTHH:mm:ss");
    
    // Đẩy dữ liệu ra ngoài cho thẻ cha (ClassList.vue) lưu lại
    emit("update:schedules", localSchedules.value);
    loadData(); // Re-render giao diện
    ElMessage.success("Cập nhật thời gian thành công!");
  }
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
  slotMinTime: "06:00:00",
  slotMaxTime: "23:00:00",
  selectable: true,
  selectMirror: true,
  locale: "vi",
  allDayText: "Cả ngày",
  buttonText: { today: "Hôm nay" },
  height: "100%",
  events: calendarEvents,
  select: handleSelect,
  eventClick: handleEventClick,
  eventDrop: handleEventDropOrResize,
  eventResize: handleEventDropOrResize,
  headerToolbar: {
    left: "prev,next today",
    center: "title",
    right: "timeGridWeek,timeGridDay",
  },
  slotDuration: "00:30:00",
  slotLabelFormat: {
    hour: "numeric",
    minute: "2-digit",
    omitZeroMinute: false,
    meridiem: "short",
  } as any,
});


// Biến loading cho nút tạo Meet
const isGeneratingMeet = ref(false);


// 🔥 TẠO LINK GOOGLE MEET
const handleGenerateMeet = async () => {
  isGeneratingMeet.value = true;
  try {
    const payload = {
      title: tempSchedule.title,
      startTime: moment(tempSchedule.startTime).format("YYYY-MM-DDTHH:mm:ss"),
      endTime: moment(tempSchedule.endTime).format("YYYY-MM-DDTHH:mm:ss")
    };
    const res: any = await ClassService.generateMeetLink(payload);
    if (res.code === 1000) {
      tempSchedule.meetingUrl = res.result; 
      ElMessage.success("Đã tạo link Google Meet thành công!");
    }
  } catch (e: any) {
    // 👇 Đã đổi câu thông báo lỗi
    ElMessage.error(e.response?.data?.message || "Lỗi tạo link Meet. Vui lòng thử lại sau!"); 
  } finally {
    isGeneratingMeet.value = false;
  }
};

// 🔥 KẾT NỐI GOOGLE CALENDAR
const handleConnectGoogle = async () => {
  try {
    const res: any = await request.get('/google/connect');
    if (res.result) {
      const width = 500;
      const height = 600;
      const left = (window.screen.width / 2) - (width / 2);
      const top = (window.screen.height / 2) - (height / 2);
      
      window.open(res.result, 'GoogleAuth', `width=${width},height=${height},top=${top},left=${left}`);

      const messageListener = (event: MessageEvent) => {
        if (event.data === 'GOOGLE_CONNECT_SUCCESS') {
          ElMessage.success("🎉 Kết nối Google Calendar thành công! Giờ sếp có thể tạo Link Meet thoải mái.");
          window.removeEventListener('message', messageListener);
        }
      };
      window.addEventListener('message', messageListener);
    }
  } catch (error) {
    ElMessage.error("Lỗi khi mở liên kết Google. Vui lòng thử lại!");
  }
};
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}

/* Custom Inputs Premium */
:deep(.premium-input .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  transition: all 0.3s;
}
:deep(.premium-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset;
  background-color: #fff;
}

/* Custom Dialog Premium */
:deep(.premium-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}
:deep(.premium-dialog .el-dialog__header) {
  padding: 24px 24px 10px;
  font-weight: 800;
  font-family: inherit !important;
}
:deep(.premium-dialog .el-dialog__title) {
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  font-family: inherit !important;
}

.shadow-indigo-glow {
  box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
}
.shadow-rose-glow {
  box-shadow: 0 4px 14px rgba(244, 63, 94, 0.4);
}

/* LÀM MỀM CSS FULLCALENDAR */
:deep(.premium-calendar) {
  --fc-border-color: #f1f5f9;
  --fc-today-bg-color: #f8fafc;
  --fc-event-border-color: transparent;
  font-family: inherit;
}
:deep(.premium-calendar .fc-toolbar-title) {
  font-size: 1.25rem;
  font-weight: 800;
  color: #1e293b;
  text-transform: capitalize;
}
:deep(.premium-calendar .fc-button-primary) {
  background-color: #fff;
  color: #4f46e5;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-weight: 600;
  text-transform: capitalize;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  transition: all 0.2s;
}
:deep(.premium-calendar .fc-button-primary:hover) {
  background-color: #f8fafc;
  border-color: #cbd5e1;
}
:deep(.premium-calendar .fc-button-active) {
  background-color: #4f46e5 !important;
  color: #fff !important;
  border-color: #4f46e5 !important;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1) !important;
}
:deep(.premium-calendar .fc-col-header-cell-cushion) {
  padding: 8px 4px;
  font-weight: 700;
  color: #64748b;
}
:deep(.premium-calendar .fc-timegrid-slot-label-cushion) {
  font-size: 0.75rem;
  color: #94a3b8;
  font-weight: 500;
}
:deep(.premium-calendar .fc-event) {
  border-radius: 6px;
  padding: 2px 4px;
  font-size: 0.75rem;
  font-weight: 600;
  cursor: pointer;
  border: none;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: transform 0.1s;
}
:deep(.premium-calendar .fc-event:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  filter: brightness(0.95);
}

/* Các lớp đặc biệt cho Event */
:deep(.free-slot-bg) {
  background-color: #ecfdf5 !important;
  border: 1px dashed #34d399 !important;
  opacity: 0.7;
  pointer-events: none;
  border-radius: 8px;
}
:deep(.locked-slot-border) {
  border: 1px solid #fda4af !important;
  background-color: #fff1f2 !important;
}
/* 🌟 ĐỒNG BỘ CHỮ "CẢ NGÀY" TRONG LỊCH */
:deep(.premium-calendar .fc-timegrid-axis-cushion),
:deep(.premium-calendar .fc-timegrid-allday-label) {
  font-family: inherit !important;
  font-size: 13px !important;
  font-weight: 800 !important;
  color: #64748b !important;
  text-transform: uppercase !important; 
  padding: 8px !important;
}
</style>
