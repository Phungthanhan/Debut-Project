<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import WorkshopService from '@/modules/workshop_management/services/workshop.service';
import {
  Save,
  UploadCloud,
  Users,
  Calendar,
  Link as IconLink,
  Download,
  ArrowLeft,
  Ban,
  Lock,
  Clock,
  Video,
  Wand2,
  Headset,
} from "lucide-vue-next";
import axios from "axios";
import {
  useWorkshopStore,
  type WorkshopRules,
} from "@/modules/workshop_management/stores/workshop.store";
import { storeToRefs } from "pinia";
import {
  UserService,
  type UserShortInfo,
} from "@/modules/profiles_roles/services/user.service";

const route = useRoute();
const router = useRouter();
const workshopId = Number(route.params.id);
const instructors = ref<any[]>([]); 
const operators = ref<any[]>([]);
const store = useWorkshopStore();
const loadingInstructors = ref(false);
const loadingOperators = ref(false);
const {
  currentWorkshop: workshop,
  loading,
  feedbackForms,
} = storeToRefs(store);

const remoteSearchInstructors = async (query: string) => {
  if (query && query.trim().length >= 2) {
    loadingInstructors.value = true;
    try {
      const res = await WorkshopService.searchInstructors(query.trim());
      instructors.value = res.result || [];
    } catch (e) {
      console.error("Lỗi tìm giảng viên:", e);
    } finally {
      loadingInstructors.value = false;
    }
  } else {
    instructors.value = [];
  }
};

const remoteSearchOperators = async (query: string) => {
  if (query && query.trim().length >= 2) {
    loadingOperators.value = true;
    try {
      const res = await WorkshopService.searchOperators(query.trim());
      operators.value = res.result || [];
    } catch (e) {
      console.error("Lỗi tìm trợ giảng:", e);
    } finally {
      loadingOperators.value = false;
    }
  } else {
    operators.value = [];
  }
};

const statusDisplay = computed(() => {
  if (!workshop.value?.status) return { type: "info", label: "UNKNOWN" };
  const status = workshop.value.status.toLowerCase();
  const map: Record<string, { type: string; label: string }> = {
    draft: { type: "info", label: "Bản nháp" },
    open: { type: "success", label: "Đang mở đăng ký" },
    in_progress: { type: "warning", label: "Đang diễn ra" },
    completed: { type: "primary", label: "Đã hoàn thành" },
    rated: { type: "success", label: "Đã đánh giá" },
    cancelled: { type: "danger", label: "Đã hủy" },
  };
  return map[status] || { type: "info", label: status.toUpperCase() };
});

const calculateEndString = (startStr: string, durationHours: number) => {
  if (!startStr) return null;
  const date = new Date(startStr.replace("T", " "));
  if (isNaN(date.getTime())) return null;
  const endDate = new Date(date.getTime() + durationHours * 60 * 60 * 1000);
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${endDate.getFullYear()}-${pad(endDate.getMonth() + 1)}-${pad(endDate.getDate())}T${pad(endDate.getHours())}:${pad(endDate.getMinutes())}:${pad(endDate.getSeconds())}`;
};

const infoForm = reactive({
  startDate: "",
  duration: 2,
  price: 0,
  meetingUrl: "",
  googleEventId: "",
  operatorId: null as number | null,
  instructorId: null as number | null,
  feedbackFormId: null as number | null,
});

const workshopFeedbackForms = computed(() => {
  return (feedbackForms.value || []).filter(
    (f: any) => f.appliesTo === "WORKSHOP" && f.isActive,
  );
});

const rulesForm = reactive<WorkshopRules>({
  zaloGroupLink: "",
  maxParticipants: 50,
  targetStudentGrades: [] as number[],
  conversionCtaLink: "",
});

const gradeOptions = [10, 11, 12];

const isConnecting = ref(false);
const isGeneratingMeet = ref(false);

const isEditable = computed(
  () => workshop.value?.status?.toUpperCase() === "DRAFT",
);

const isInstructorConfirmed = computed(() => {
  if (!workshop.value) return false;
  return (
    !!workshop.value.confirmedBy ||
    !!workshop.value.workshopProposal?.confirmedBy
  );
});

const canPublish = computed(() => {
  const hasStartTime = !!infoForm.startDate && infoForm.duration > 0;
  const hasPrice = infoForm.price !== null;
  const instructorReady = isInstructorConfirmed.value;
  const operatorReady =
    !!infoForm.operatorId && workshop.value?.operatorStatus === "ACCEPTED";
  return hasStartTime && hasPrice && instructorReady && operatorReady;
});

const canGenerateMeet = computed(() => {
  return (
    isInstructorConfirmed.value && workshop.value?.operatorStatus === "ACCEPTED"
  );
});

const handleDateChange = (val: any) => {
  infoForm.startDate = val || "";
};

const calculatedEndTimeDisplay = computed(() => {
  const endStr = calculateEndString(infoForm.startDate, infoForm.duration);
  if (!endStr) return "...";
  return new Date(endStr.replace("T", " ")).toLocaleString("vi-VN");
});

const maxDateLimit = new Date();
maxDateLimit.setMonth(maxDateLimit.getMonth() + 3);

const disabledPastDates = (time: Date) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return (
    time.getTime() < today.getTime() || time.getTime() > maxDateLimit.getTime()
  );
};

const infoFormRef = ref();

const urlValidator = (rule: any, value: any, callback: any) => {
  if (value && value.trim() !== "") {
    const strVal = value.trim();
    if (strVal.length < 3)
      return callback(new Error("Link phải có ít nhất 3 ký tự!"));
    if (strVal.length > 255)
      return callback(new Error("Link không được vượt quá 255 ký tự!"));
    if (/[<>]/.test(strVal))
      return callback(new Error("Không được chứa ký tự đặc biệt (<, >)!"));
    const urlPattern =
      /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/;
    if (!urlPattern.test(strVal))
      return callback(new Error("Không đúng định dạng URL (VD: https://...)!"));
  }
  callback();
};

const infoRules = reactive({
  startDate: [
    {
      required: true,
      message: "Vui lòng chọn ngày bắt đầu",
      trigger: "change",
    },
  ],
  duration: [
    { required: true, message: "Vui lòng nhập thời lượng", trigger: "blur" },
    {
      type: "number",
      max: 12,
      message: "Thời lượng không được vượt quá 12 tiếng",
      trigger: "blur",
    },
  ],
  price: [
    { required: true, message: "Vui lòng nhập giá vé", trigger: "blur" },
    {
      type: "number",
      max: 100000000,
      message: "Giá vé không được vượt quá 100 triệu",
      trigger: "blur",
    },
  ],
  operatorId: [
    { required: true, message: "Vui lòng chọn trợ giảng", trigger: "change" },
  ],
  meetingUrl: [{ validator: urlValidator, trigger: "blur" }],
  instructorId: [ { required: true, message: "Vui lòng chọn giảng viên", trigger: "change" } ],
});

const rulesRules = reactive({
  maxParticipants: [
    { required: true, message: "Vui lòng nhập sĩ số", trigger: "blur" },
    {
      type: "number",
      min: 1,
      max: 500,
      message: "Sĩ số phải từ 1 đến 500",
      trigger: "blur",
    },
  ],
  zaloGroupLink: [
    { 
      pattern: /^(https?:\/\/)?([\w\-]+(\.[\w\-]+)+)([\/\w\-\.\?\,\=\&]*)*\/?$/, 
      message: 'Đường dẫn Zalo không hợp lệ', 
      trigger: 'blur'
    }
  ],
  conversionCtaLink: [{ validator: urlValidator, trigger: "blur" }],
});

const disabledPastTime = (selectedDate: Date) => {
  const now = new Date();
  if (
    selectedDate.getDate() !== now.getDate() ||
    selectedDate.getMonth() !== now.getMonth()
  ) {
    return {
      disabledHours: () => [],
      disabledMinutes: () => [],
      disabledSeconds: () => [],
    };
  }
  const currentHour = now.getHours();
  const currentMinute = now.getMinutes();
  return {
    disabledHours: () => Array.from({ length: currentHour }, (_, i) => i),
    disabledMinutes: (hour: number) =>
      hour === currentHour
        ? Array.from({ length: currentMinute }, (_, i) => i)
        : [],
    disabledSeconds: () => [],
  };
};

const loadOperators = async () => {
  try {
    const res = (await UserService.getByRole("OFFICE_STAFF")) as any;
    operators.value =
      res.result && Array.isArray(res.result.content)
        ? res.result.content
        : res.result || [];
  } catch (e) {
    console.error("Không tải được danh sách Trợ giảng");
  }
};

const generateRealMeetLink = async () => {
  if (!canGenerateMeet.value) {
    return ElMessage.warning(
      "Cần có xác nhận từ Giảng viên và Trợ giảng (Đã nhận) mới có thể tạo link tự động!",
    );
  }
  isGeneratingMeet.value = true;
  try {
    const token =
      localStorage.getItem("accessToken") || localStorage.getItem("token");
    const BACKEND_URL = "http://localhost:8080/api/v1";
    const payload = { title: workshop.value?.title || "Workshop Goalin" };
    const res = await axios.post(
      `${BACKEND_URL}/integrations/generate-meet`,
      payload,
      {
        headers: { Authorization: `Bearer ${token}` },
      },
    );
    if (res.data.code === 1000 && res.data.result) {
      infoForm.meetingUrl = res.data.result.link;
      infoForm.googleEventId = res.data.result.googleEventId;
      ElMessage.success("Đã tạo phòng Google Meet thành công!");
    } else {
      ElMessage.error(res.data?.message || "Không lấy được link.");
    }
  } catch (e: any) {
    const msg = e.response?.data?.message || e.message || "";
    if (msg.includes("chưa kết nối") || msg.includes("Token")) {
      ElMessage.warning(
        "Tài khoản của bạn chưa kết nối Google Calendar. Vui lòng bấm 'Kết nối Google' trước!",
      );
    } else {
      ElMessage.error("Lỗi tạo Meet: " + msg);
    }
  } finally {
    isGeneratingMeet.value = false;
  }
};

const fetchDetail = async () => {
  if (!workshopId || isNaN(workshopId))
    return ElMessage.error("Đường dẫn không hợp lệ");
  await store.fetchWorkshopDetail(workshopId);

  if (workshop.value) {
    infoForm.startDate =
      (workshop.value.startDate && workshop.value.startDate.split(".")[0]) ||
      "";
    infoForm.price = workshop.value.price || 0;
    infoForm.meetingUrl = workshop.value.meetingUrl || "";
    infoForm.operatorId = workshop.value.operatorId || null;
    infoForm.googleEventId = workshop.value.googleEventId || "";
    infoForm.feedbackFormId = workshop.value.feedbackFormId || null;
    infoForm.instructorId = workshop.value.instructorId || null;

    if (workshop.value.startDate && workshop.value.endDate) {
      const s = new Date(workshop.value.startDate.replace("T", " ")).getTime();
      const e = new Date(workshop.value.endDate.replace("T", " ")).getTime();
      if (!isNaN(s) && !isNaN(e)) {
        const diffHours = (e - s) / 3600000;
        infoForm.duration = Math.round(diffHours * 10) / 10;
      }
    }

    if (workshop.value.workshopRules) {
      rulesForm.zaloGroupLink =
        workshop.value.workshopRules.zaloGroupLink || "";
      rulesForm.maxParticipants =
        workshop.value.workshopRules.maxParticipants || 50;
      rulesForm.targetStudentGrades =
        workshop.value.workshopRules.targetStudentGrades || [];
      rulesForm.conversionCtaLink =
        workshop.value.workshopRules.conversionCtaLink || "";
    }
    if (workshop.value.instructorId) {
        instructors.value = [{
            id: workshop.value.instructorId,
            fullName: workshop.value.instructorName || workshop.value.instructorEmail || 'Giảng viên đã chọn',
            email: workshop.value.instructorEmail || ''
        }];
    }

    if (workshop.value.operatorId) {
        operators.value = [{
            id: workshop.value.operatorId,
            fullName: workshop.value.operatorName || workshop.value.operatorEmail || 'Trợ giảng đã chọn',
            email: workshop.value.operatorEmail || '' 
        }];
    }
  }
};

const handleBack = () => router.back();

const getInstructorName = (id: number | null) => {
  if (!id) return 'Chưa cập nhật';
  const inst = instructors.value.find(i => i.id === id);
  return inst ? (inst.fullName || inst.email) : 'Đang tải...';
};

const formatUserLabel = (user: any) => {
  if (!user) return '';
  
  if (!user.fullName || user.fullName === user.email || user.fullName === 'Chưa có tên') {
    return user.email; 
  }
  
  return `${user.fullName} (${user.email})`;
};

const saveInfo = async () => {
  if (!infoFormRef.value) return;
  await infoFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      const endStr = calculateEndString(infoForm.startDate, infoForm.duration);
      const success = await store.updateWorkshopInfo(workshopId, {
        startDate: infoForm.startDate,
        endDate: endStr,
        price: infoForm.price,
        meetingUrl: infoForm.meetingUrl,
        operatorId: infoForm.operatorId,
        googleEventId: infoForm.googleEventId,
        feedbackFormId: infoForm.feedbackFormId,
        instructorId: infoForm.instructorId,
      });
      if (success) {
        ElMessage.success("Lưu cấu hình thành công!");
        fetchDetail();
      }
    }
  });
};

const saveRules = async () => {
  try {
    await WorkshopService.updateRules(workshopId, rulesForm);
    ElMessage.success("Cập nhật quy tắc thành công!");
    await store.fetchWorkshopDetail(workshopId); 
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Lỗi khi lưu quy tắc");
  }
};
const handlePublish = async () => {
  const startDate = new Date(infoForm.startDate);
  const now = new Date();
  const diffInHours = (startDate.getTime() - now.getTime()) / (1000 * 60 * 60);
  
  if (diffInHours < 24)
    return ElMessage.warning(
      "Vui lòng dời ngày bắt đầu Workshop! Cần ít nhất 24h để mở đăng ký.",
    );
  if (!isInstructorConfirmed.value)
    return ElMessage.warning(
      "Giảng viên chưa xác nhận lịch dạy, không thể mở đăng ký!",
    );
  if (!infoForm.operatorId)
    return ElMessage.warning("Bạn chưa gán Trợ giảng cho Workshop này!");
  if (!canPublish.value)
    return ElMessage.warning(
      "Vui lòng đảm bảo thông tin Lớp học đầy đủ trước khi Mở đăng ký!",
    );

  try {
    await ElMessageBox.confirm(
      "Sau khi mở đăng ký, bạn sẽ KHÔNG THỂ CHỈNH SỬA thông tin Workshop nữa. Bạn có chắc chắn?",
      "Xác nhận Mở Đăng Ký",
      {
        confirmButtonText: "Mở ngay (Khóa chỉnh sửa)",
        cancelButtonText: "Hủy",
        type: "warning",
      },
    );

    if (!infoForm.meetingUrl && canGenerateMeet.value) {
      ElMessage.info("Đang tự động tạo Link Google Meet...");
      
      await generateRealMeetLink(); 
      
      if (infoForm.meetingUrl) {
          const endStr = calculateEndString(infoForm.startDate, infoForm.duration);
          await store.updateWorkshopInfo(workshopId, {
            instructorId: infoForm.instructorId,
            startDate: infoForm.startDate,
            endDate: endStr,
            price: infoForm.price,
            meetingUrl: infoForm.meetingUrl,
            operatorId: infoForm.operatorId,
            googleEventId: infoForm.googleEventId,
            feedbackFormId: infoForm.feedbackFormId,
          });
      }
    }

    await store.publishWorkshop(workshopId);
    ElMessage.success("Đã mở đăng ký Workshop thành công!");
    fetchDetail();
    
  } catch (e: any) {
      if (e !== 'cancel') ElMessage.error("Đã hủy thao tác mở đăng ký.");
  }
};

const handleCancel = async () => {
  try {
    const { value } = await ElMessageBox.prompt(
      "Vui lòng nhập lý do hủy Workshop này",
      "Xác nhận Hủy",
      {
        confirmButtonText: "Xác nhận Hủy",
        cancelButtonText: "Quay lại",
        inputType: "textarea",
        inputPlaceholder: "Nhập lý do chi tiết...",
        inputValidator: (val) => {
          if (!val || val.trim() === "") return "Lý do không được để trống!";
          if (val.length < 5) return "Lý do phải có ít nhất 5 ký tự!";
          if (val.length > 255) return "Lý do không được vượt quá 255 ký tự!";
          if (/[<>]/.test(val))
            return "Lý do không được chứa ký tự đặc biệt (<, >)!";
          return true;
        },
      },
    );
    const success = await store.cancelWorkshop(workshopId, value);
    if (success) router.push({ name: "admin-workshop-proposals" });
  } catch (e) {}
};

const handleExport = () => {
  const studentCount = (workshop.value as any)?.currentStudents || 0;
  
  if (studentCount === 0) {
    return ElMessage.warning("Workshop này hiện chưa có ai đăng ký!");
  }
  store.exportRegistrations(workshopId);
};

onMounted(() => {
  fetchDetail();
  store.fetchActiveFeedbackForms();
});

watch(() => workshop.value, (newVal) => {
  if (newVal) {
    // Lấy trực tiếp từ newVal, KHÔNG qua .workshopRules nữa
    rulesForm.maxParticipants = newVal.maxParticipants || 0;
    rulesForm.zaloGroupLink = newVal.zaloGroupLink || "";
    rulesForm.conversionCtaLink = newVal.conversionCtaLink || "";
    rulesForm.targetStudentGrades = newVal.targetStudentGrades || []; 
  }
}, { immediate: true, deep: true });
</script>

<template>
  <div class="p-6 bg-gray-50 min-h-screen" v-loading="loading">
    <!-- Header -->
    <div class="flex justify-between items-center mb-6" v-if="workshop">
      <div class="flex items-center gap-3">
        <button
          @click="handleBack"
          class="p-2 rounded-full hover:bg-white hover:shadow transition text-gray-500"
        >
          <ArrowLeft class="w-5 h-5" />
        </button>
        <div>
          <div class="flex items-center gap-2">
            <el-tag
              :type="statusDisplay.type"
              effect="dark"
              class="font-bold uppercase tracking-wide text-xs"
            >
              {{ statusDisplay.label }}
            </el-tag>
            <span class="text-gray-400 text-sm">ID giảng viên: {{ workshop.instructorName }}</span>
          </div>
          <div class="space-y-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center gap-2">
                <div class="w-8 h-8 rounded-lg bg-emerald-50 flex items-center justify-center">
                  <Users class="w-4 h-4 text-emerald-600" />
                </div>
                <span class="font-bold text-gray-900">Giảng viên phụ trách</span>
              </div>
              
              <span
                    class="text-sm font-semibold"
                    :class="{
                      'text-emerald-600': workshop.confirmedBy,
                      'text-red-500': workshop.rejectionReason && workshop.rejectionReason?.includes('Từ chối lịch'),
                      'text-orange-500': !workshop.confirmedBy && workshop.startDate && (!workshop.rejectionReason || !workshop.rejectionReason.includes('Từ chối lịch')),
                      'text-slate-500': !workshop.confirmedBy && !workshop.startDate && (!workshop.rejectionReason || !workshop.rejectionReason.includes('Từ chối lịch'))
                    }"
                  >
                    {{
                      workshop.confirmedBy
                        ? "Đã xác nhận"
                        : (workshop.rejectionReason && workshop.rejectionReason.includes('Từ chối lịch')
                            ? "Đã từ chối"
                            : (workshop.startDate ? "Chờ xác nhận" : "Đang chờ"))
                    }}
                  </span>
            </div>
          </div>
        </div>
      </div>

      <div class="flex items-center gap-2">
        <!-- Thông báo khóa chỉnh sửa -->
        <div
          v-if="!isEditable"
          class="px-4 py-2 rounded-lg flex items-center gap-2 border text-sm font-medium"
          :class="
            workshop.status?.toLowerCase() === 'cancelled'
              ? 'bg-red-50 border-red-100 text-red-700'
              : 'bg-blue-50 border-blue-100 text-blue-700'
          "
        >
          <Lock class="w-4 h-4" />
          <span
            >Trạng thái <b>{{ statusDisplay.label }}</b> — đã khóa chỉnh sửa</span
          >
        </div>

        <button
          v-permission="'WORKSHOP_VIEW'"
          @click="handleExport"
          class="flex items-center gap-2 px-3 py-2 bg-white border border-gray-200 rounded-lg text-sm text-gray-600 hover:bg-gray-50 transition shadow-sm"
        >
          <Download class="w-4 h-4" /> Xuất DS
        </button>

        <button
          v-permission="'WORKSHOP_MANAGE'"
          v-if="['draft', 'open'].includes(workshop.status?.toLowerCase())"
          @click="handleCancel"
          class="flex items-center gap-2 px-3 py-2 bg-red-50 border border-red-100 rounded-lg text-sm text-red-600 hover:bg-red-100 transition font-medium shadow-sm"
        >
          <Ban class="w-4 h-4" /> Hủy Workshop
        </button>

        <button
          v-permission="'WORKSHOP_MANAGE'"
          v-if="isEditable"
          @click="handlePublish"
          :disabled="!canPublish"
          :class="[
            'flex items-center gap-2 px-5 py-2 rounded-lg text-white text-sm font-bold shadow transition',
            canPublish
              ? 'bg-green-600 hover:bg-green-700 shadow-green-200 cursor-pointer'
              : 'bg-gray-300 cursor-not-allowed shadow-none opacity-70',
          ]"
          :title="
            !isInstructorConfirmed
              ? 'Giảng viên chưa xác nhận lịch'
              : !infoForm.operatorId
                ? 'Vui lòng gán trợ giảng trước'
                : ''
          "
        >
          <UploadCloud class="w-4 h-4" /> MỞ ĐĂNG KÝ
        </button>
      </div>
    </div>

    <!-- Main Grid -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6" v-if="workshop">
      <!-- Card 1: Thông tin lịch học -->
      <div
        class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden"
      >
        <div
          class="px-6 py-4 border-b border-gray-50 bg-gradient-to-r from-blue-50 to-white"
        >
          <h3 class="font-bold text-base flex items-center gap-2 text-blue-700">
            <Calendar class="w-5 h-5 text-blue-500" />
            Thông Tin Lịch Học & Trợ Giảng
          </h3>
        </div>

        <div class="p-6">
          <el-form
            ref="infoFormRef"
            :model="infoForm"
            :rules="infoRules"
            label-position="top"
            class="space-y-4"
          >
            <!-- Ngày + Thời lượng -->
            <div class="grid grid-cols-2 gap-4">
              <el-form-item prop="startDate">
                <template #label>
                  <span class="text-sm font-semibold text-gray-700">
                    Ngày giờ bắt đầu
                  </span>
                </template>
                <el-date-picker
                  v-model="infoForm.startDate"
                  @change="handleDateChange"
                  type="datetime"
                  class="!w-full"
                  size="large"
                  format="DD/MM/YYYY HH:mm"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  :disabled="!isEditable"
                  :disabled-date="disabledPastDates"
                  :disabled-time="disabledPastTime"
                  :editable="false"
                  placeholder="VD: 20/02/2026 15:00"
                />
              </el-form-item>

              <el-form-item prop="duration">
                <template #label>
                  <span class="text-sm font-semibold text-gray-700">
                    Thời lượng (Tiếng)
                  </span>
                </template>
                <el-input-number
                  v-model="infoForm.duration"
                  :min="0.5"
                  :step="0.5"
                  class="!w-full"
                  size="large"
                  :disabled="!isEditable"
                  controls-position="right"
                />
              </el-form-item>
            </div>

            <el-form-item prop="instructorId" class="!mb-4" v-if="workshop.isAdminCreated">
              <template #label>
                <div class="flex items-center justify-between px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl flex-wrap gap-2">
                  <div class="flex items-center gap-2">
                    <User class="w-4 h-4 text-slate-400" />
                    <span class="text-sm font-semibold text-slate-800">{{
                      workshop.instructorName || "Chưa phân công"
                    }}</span>
                  </div>

                  <span
                    class="text-sm font-semibold"
                    :class="{
                      'text-emerald-600': workshop.confirmedBy,
                      'text-red-500': workshop.rejectionReason && workshop.rejectionReason?.includes('Từ chối lịch'),
                      'text-orange-500': !workshop.confirmedBy && workshop.startDate && (!workshop.rejectionReason || !workshop.rejectionReason.includes('Từ chối lịch')),
                      'text-slate-500': !workshop.confirmedBy && !workshop.startDate && (!workshop.rejectionReason || !workshop.rejectionReason.includes('Từ chối lịch'))
                    }"
                  >
                    {{
                      workshop.confirmedBy
                        ? "Đã xác nhận"
                        : (workshop.rejectionReason && workshop.rejectionReason.includes('Từ chối lịch')
                            ? "Đã từ chối"
                            : (workshop.startDate ? "Chờ xác nhận" : "Đang chờ"))
                    }}
                  </span>
                </div>
              </template>
              <el-select 
                v-model="infoForm.instructorId" 
                placeholder="Gõ email hoặc tên để tìm giảng viên..." 
                class="!w-full" 
                size="large" 
                clearable 
                filterable
                remote
                :remote-method="remoteSearchInstructors"
                :loading="loadingInstructors"
                :disabled="!isEditable"
              >
                <template #prefix><Users class="w-4 h-4 text-gray-400" /></template>
               <el-option 
                v-for="inst in instructors" 
                :key="inst.id" 
                :label="formatUserLabel(inst)" 
                :value="inst.id"
              />
              </el-select>
            </el-form-item>

            <div v-else class="mb-5">
              <div class="flex items-center justify-between w-full mb-2">
                <span class="text-sm font-semibold text-gray-700">Giảng viên đề xuất</span>
                <el-tag v-if="isInstructorConfirmed" type="success" size="small" effect="light" class="!ml-2">Đã xác nhận</el-tag>
                <el-tag v-else type="warning" size="small" effect="light" class="!ml-2">Chờ xác nhận</el-tag>
              </div>
              <div class="flex items-center gap-2 px-3 py-2.5 bg-blue-50/50 border border-blue-100 rounded-lg text-sm text-blue-800 font-semibold shadow-sm">
                <Users class="w-4 h-4 text-blue-500" />
                {{ getInstructorName(infoForm.instructorId) }}
              </div>
            </div>

            <!-- Trợ giảng: label + badge cùng hàng -->
            <el-form-item prop="operatorId" class="!mb-0">
              <template #label>
                <div class="flex items-center justify-between w-full">
                  <span class="text-sm font-semibold text-gray-700">
                    Trợ giảng (Quản lý Kỹ thuật)
                  </span>
                  <el-tag
                    v-if="workshop.operatorStatus === 'ACCEPTED'"
                    type="success"
                    size="small"
                    effect="light"
                    class="!ml-2"
                    >Đã nhận</el-tag
                  >
                  <el-tag
                    v-else-if="
                      workshop.operatorStatus === 'REJECTED' ||
                      workshop.operatorStatus === 'DECLINED'
                    "
                    type="danger"
                    size="small"
                    effect="light"
                    class="!ml-2"
                    >Từ chối</el-tag
                  >
                  <el-tag
                    v-else-if="workshop.operatorStatus === 'PENDING'"
                    type="warning"
                    size="small"
                    effect="light"
                    class="!ml-2"
                    >Đang chờ</el-tag
                  >
                </div>
              </template>
              <el-select
                v-model="infoForm.operatorId"
                placeholder="Gõ email hoặc tên để tìm trợ giảng..."
                class="!w-full"
                size="large"
                clearable
                filterable
                remote
                :remote-method="remoteSearchOperators"
                :loading="loadingOperators"
                :disabled="!isEditable"
              >
                <template #prefix><Headset class="w-4 h-4 text-gray-400" /></template>
                <el-option
                v-for="op in operators"
                :key="op.id"
                :label="formatUserLabel(op)"
                :value="op.id"
              />
              </el-select>
              <div
                v-if="
                  workshop.operatorStatus === 'REJECTED' ||
                  workshop.operatorStatus === 'DECLINED'
                "
                class="text-xs text-red-500 mt-1 font-medium animate-pulse"
              >
                ⚠️ Trợ giảng cũ đã từ chối. Vui lòng chọn người mới và lưu lại!
              </div>
            </el-form-item>

            <!-- Link Meet: label + nút tạo tự động cùng hàng -->
            <el-form-item prop="meetingUrl" class="!mb-0">
              <template #label>
                <div class="flex items-center justify-between w-full">
                  <span class="text-sm font-semibold text-gray-700"
                    >Link Google Meet / Zoom</span
                  >
                  <el-tooltip
                    v-if="isEditable"
                    :content="
                      !canGenerateMeet
                        ? 'Chờ Giảng viên và Trợ giảng xác nhận để tạo link'
                        : 'Tạo link Google Meet tự động'
                    "
                    placement="top"
                  >
                    <button
                      @click.prevent="generateRealMeetLink"
                      :disabled="isGeneratingMeet || !canGenerateMeet"
                      class="inline-flex items-center gap-1.5 text-xs font-semibold transition disabled:opacity-50"
                      :class="
                        canGenerateMeet
                          ? 'text-emerald-600 hover:text-emerald-800'
                          : 'text-gray-400 cursor-not-allowed'
                      "
                    >
                      <Wand2 class="w-3.5 h-3.5" />
                      {{ isGeneratingMeet ? "Đang tạo..." : "Tạo tự động" }}
                    </button>
                  </el-tooltip>
                </div>
              </template>
              <el-input
                v-model="infoForm.meetingUrl"
                size="large"
                :disabled="!isEditable"
                placeholder="Nhập thủ công hoặc tạo tự động..."
                maxlength="255"
                clearable
              >
                <template #prefix
                  ><Video class="w-4 h-4 text-gray-400"
                /></template>
              </el-input>
            </el-form-item>

            <!-- Giá vé -->
            <el-form-item prop="price">
              <template #label>
                <span class="text-sm font-semibold text-gray-700"
                  >Giá vé tham dự (VNĐ)</span
                >
              </template>
              <el-input-number
                v-model="infoForm.price"
                :min="0"
                :step="50000"
                class="!w-full"
                size="large"
                :disabled="!isEditable"
              />
            </el-form-item>

            <!-- Form đánh giá -->
            <div
              class="p-4 bg-indigo-50/60 rounded-xl border border-indigo-100"
            >
              <el-form-item prop="feedbackFormId" class="!mb-0">
                <template #label>
                  <span class="text-sm font-semibold text-indigo-700"
                    >Form Đánh Giá Workshop</span
                  >
                </template>
                <el-select
                  v-model="infoForm.feedbackFormId"
                  placeholder="Chọn form đánh giá"
                  class="!w-full"
                  size="large"
                  clearable
                  :disabled="!isEditable"
                >
                  <el-option
                    v-for="f in workshopFeedbackForms"
                    :key="f.id"
                    :label="f.name"
                    :value="f.id"
                  />
                </el-select>
              </el-form-item>
            </div>

            <!-- Giờ kết thúc dự kiến -->
            <div
              class="flex items-center gap-2 text-xs text-gray-500 bg-gray-50 rounded-lg px-3 py-2 border border-gray-100"
            >
              <Clock class="w-4 h-4 text-gray-400" />
              Kết thúc dự kiến:
              <span class="font-semibold text-gray-700">{{
                calculatedEndTimeDisplay
              }}</span>
            </div>

            <!-- Nút lưu -->
            <button
              v-permission="'WORKSHOP_MANAGE'"
              v-if="isEditable"
              @click.prevent="saveInfo"
              class="w-full py-3 bg-blue-600 text-white text-sm font-bold rounded-xl hover:bg-blue-700 shadow-md shadow-blue-100 transition flex justify-center items-center gap-2"
            >
              <Save class="w-4 h-4" /> LƯU THÔNG TIN & MỜI TRỢ GIẢNG
            </button>
          </el-form>
        </div>
      </div>

      <!-- Card 2: Cấu hình Rules -->
      <div
        class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden relative"
      >
        <div
          v-if="!isEditable"
          class="absolute inset-0 bg-gray-50/40 z-10 pointer-events-none rounded-2xl"
        ></div>

        <div
          class="px-6 py-4 border-b border-gray-50 bg-gradient-to-r from-purple-50 to-white"
        >
          <h3
            class="font-bold text-base flex items-center gap-2 text-purple-700"
          >
            <Users class="w-5 h-5 text-purple-500" />
            Cấu Hình Phễu (Rules)
          </h3>
        </div>

        <div class="p-6">
          <el-form
            ref="rulesFormRef"
            :model="rulesForm"
            :rules="rulesRules"
            label-position="top"
            class="space-y-4"
          >
            <el-form-item prop="zaloGroupLink">
              <template #label>
                <span class="text-sm font-semibold text-gray-700"
                  >Link nhóm Zalo (Giữ chân)</span
                >
              </template>
              <el-input
                v-model="rulesForm.zaloGroupLink"
                placeholder="https://zalo.me/g/..."
                size="large"
                :disabled="!isEditable"
                maxlength="255"
                clearable
              >
                <template #prefix
                  ><IconLink class="w-4 h-4 text-gray-400"
                /></template>
              </el-input>
            </el-form-item>

            <div class="grid grid-cols-2 gap-4">
              <el-form-item prop="maxParticipants">
                <template #label>
                  <span class="text-sm font-semibold text-gray-700"
                    >Max Participants</span
                  >
                </template>
                <el-input-number
                  v-model="rulesForm.maxParticipants"
                  :min="1"
                  class="!w-full"
                  size="large"
                  :disabled="!isEditable"
                />
              </el-form-item>

              <el-form-item prop="targetStudentGrades">
                <template #label>
                  <span class="text-sm font-semibold text-gray-700"
                    >Khối lớp mục tiêu</span
                  >
                </template>
                <el-select
                  v-model="rulesForm.targetStudentGrades"
                  multiple
                  placeholder="Chọn khối"
                  size="large"
                  class="!w-full"
                  :disabled="!isEditable"
                >
                  <el-option
                    v-for="g in gradeOptions"
                    :key="g"
                    :label="'Lớp ' + g"
                    :value="g"
                  />
                </el-select>
              </el-form-item>
            </div>

            <el-form-item prop="conversionCtaLink">
              <template #label>
                <span class="text-sm font-semibold text-gray-700"
                  >Link chuyển đổi (CTA)</span
                >
              </template>
              <el-input
                v-model="rulesForm.conversionCtaLink"
                placeholder="Link bán hàng cuối phễu..."
                size="large"
                :disabled="!isEditable"
                maxlength="255"
                clearable
              />
            </el-form-item>

            <button
              v-permission="'WORKSHOP_MANAGE'"
              v-if="isEditable"
              @click.prevent="saveRules"
              class="w-full py-2.5 bg-purple-50 text-purple-700 text-sm font-bold rounded-xl hover:bg-purple-100 border border-purple-100 transition flex justify-center items-center gap-2"
            >
              <Save class="w-4 h-4" /> Lưu Quy Tắc
            </button>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
:deep(.el-form-item__label) {
  width: 100%;
  display: flex;
  align-items: center;
}
</style>
