<template>
  <div class="page create-class-page">
    <div class="container mx-auto p-4">
      <div class="flex justify-between items-center mb-6">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">
            {{ isEditMode ? "Cập Nhật Lớp" : "Tạo Lớp Mới" }}
          </h1>
          <div class="flex items-center gap-2 mt-1">
            <el-tag :type="statusColor">{{ form.status || "DRAFT" }}</el-tag>
            <el-tag type="success" effect="dark" v-if="!form.instructorId"
              >SMART BOOKING</el-tag
            >
          </div>
        </div>
        <div class="flex gap-3">
          <el-button @click="$router.back()">Thoát</el-button>

          <el-button v-if="isEditMode" icon="Clock" @click="openHistoryDrawer">
            Lịch sử
          </el-button>

          <el-button
            v-if="!isReadOnly"
            type="primary"
            :loading="isSubmitting"
            @click="handleSaveAll"
          >
            <el-icon class="mr-2"><Check /></el-icon> Lưu Tất Cả
          </el-button>
        </div>
      </div>

      <el-row :gutter="24">
        <el-col :span="7">
          <div
            class="bg-white p-5 rounded shadow border border-gray-200 h-full overflow-y-auto"
            style="max-height: 1050px"
          >
            <h3 class="font-bold text-lg mb-4 text-blue-700">
              1. Thiết lập lớp học
            </h3>
            <el-form
              :model="form"
              label-position="top"
              :rules="rules"
              ref="formRef"
            >
              <div
                class="p-3 rounded border mb-4 transition-colors duration-300"
                :class="
                  form.instructorId
                    ? 'bg-blue-50 border-blue-200'
                    : 'bg-green-50 border-green-200'
                "
              >
                <el-form-item
                  label="Giảng viên phụ trách"
                  prop="instructorId"
                  class="mb-0"
                >
                  <div class="flex justify-between items-center mb-2">
                    <span class="text-xs text-gray-500">{{
                      form.instructorId
                        ? "Đã chọn GV cụ thể"
                        : "Chế độ gợi ý tự động"
                    }}</span>
                    <el-button
                      v-if="form.instructorId"
                      type="danger"
                      link
                      size="small"
                      @click="handleResetInstructor"
                    >
                      <el-icon class="mr-1"><RefreshLeft /></el-icon> Chọn lại
                      (Smart Booking)
                    </el-button>
                  </div>
                  <el-select
                    v-model="form.instructorId"
                    placeholder="-- Chọn GV --"
                    class="w-full"
                    filterable
                    clearable
                    :disabled="isReadOnly"
                    @change="handleManualSelectInstructor"
                  >
                    <el-option
                      v-for="gv in instructorOptions"
                      :key="gv.id"
                      :label="gv.fullName || gv.email"
                      :value="gv.id"
                    >
                      <div class="flex justify-between w-full">
                        <span>{{ gv.fullName || gv.email }}</span>
                        <el-tag size="small" v-if="gv.rankingScore"
                          >⭐ {{ gv.rankingScore }}</el-tag
                        >
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>
              </div>

              <ClassOperatorSection
                v-model:operatorId="form.operatorId"
                :operator-status="form.operatorStatus"
                :class-id="classId"
                :is-read-only="isReadOnly"
                @refresh="initData"
              />

              <el-form-item label="Tên lớp học" prop="title">
                <el-input
                  v-model="form.title"
                  placeholder=""
                  :disabled="isReadOnly"
                />
              </el-form-item>

              <el-form-item label="Gói dịch vụ" prop="serviceId">
                <el-select
                  v-model="form.serviceId"
                  placeholder="Chọn dịch vụ"
                  class="w-full"
                  @change="onServiceChange"
                  :disabled="isReadOnly"
                >
                  <el-option
                    v-for="s in serviceOptions"
                    :key="s.id"
                    :label="s.name"
                    :value="s.id"
                  />
                </el-select>
              </el-form-item>

              <el-row :gutter="10">
                <el-col :span="12"
                  ><el-form-item label="Học phí"
                    ><el-input-number
                      v-model="form.price"
                      disabled
                      class="w-full"
                      :controls="false" /></el-form-item
                ></el-col>
                <el-col :span="12"
                  ><el-form-item label="Sĩ số"
                    ><el-input-number
                      v-model="form.targetStudentCount"
                      class="w-full"
                      :disabled="isReadOnly" /></el-form-item
                ></el-col>
              </el-row>
              <el-form-item label="Hạn đăng ký" prop="registrationDeadline">
                <div class="flex gap-2 w-full">
                  <el-date-picker
                    v-model="form.registrationDeadline"
                    type="datetime"
                    class="flex-1"
                    format="DD/MM/YYYY HH:mm"
                    :disabled="isReadOnly || isClassOpen"
                  />
                  <el-button
                    v-if="['OPEN', 'CONFIRMED'].includes(form.status)"
                    type="warning"
                    icon="Timer"
                    plain
                    @click="openExtensionDialog"
                    >Gia hạn</el-button
                  >
                </div>
              </el-form-item>
              <el-form-item>
                <div class="flex items-end gap-2 w-full">
                  <FeedbackFormSelect 
                    v-model="form.feedbackFormId" 
                    :disabled="isReadOnly && !isEditingFeedback" 
                    class="flex-1"
                  />
                  
                  <el-button
                    v-if="isReadOnly && !isEditingFeedback"
                    type="primary"
                    link
                    icon="Edit"
                    @click="isEditingFeedback = true"
                    class="mb-1"
                  >
                    Đổi Form
                  </el-button>

                  <template v-if="isEditingFeedback">
                    <el-button
                      type="success"
                      icon="Check"
                      size="small"
                      :loading="isSavingFeedback"
                      @click="submitUpdateFeedback"
                      class="mb-1"
                    >
                      Lưu
                    </el-button>
                    <el-button
                      type="info"
                      plain
                      size="small"
                      @click="cancelEditFeedback"
                      class="mb-1"
                    >
                      Hủy
                    </el-button>
                  </template>
                </div>
              </el-form-item>

              <div class="bg-gray-50 p-3 rounded border border-gray-200 mb-4">
                <el-form-item class="mb-0">
                  <div class="flex justify-between w-full items-center">
                    <span class="text-sm font-medium"
                      >Bắt buộc thanh toán ngay?</span
                    >
                    <el-switch
                      v-model="form.requiresPaymentBeforeConfirm"
                      :disabled="isReadOnly"
                    />
                  </div>
                </el-form-item>
              </div>

              <div v-if="finalSchedules.length > 0" class="mt-4 pt-4 border-t">
                <div class="flex justify-between items-center mb-2">
                  <span class="font-bold text-gray-700 text-sm"
                    >Danh sách buổi học ({{ finalSchedules.length }})</span
                  >
                </div>
                <div class="max-h-60 overflow-y-auto pr-1 custom-scrollbar">
                  <div
                    v-for="(sch, idx) in finalSchedules"
                    :key="sch.id || idx"
                    class="bg-blue-50 p-2 rounded mb-2 border border-blue-100 flex justify-between items-start text-sm hover:shadow-sm transition-all"
                  >
                    <div>
                      <div class="font-bold text-blue-800">{{ sch.title }}</div>
                      <div class="text-xs text-gray-600 flex items-center mt-1">
                        <el-icon class="mr-1"><Clock /></el-icon>
                        {{ formatDateTime(sch.start || sch.startTime) }} -
                        {{ formatTime(sch.end || sch.endTime) }}
                      </div>
                    </div>
                    <el-button
                      type="danger"
                      icon="Delete"
                      circle
                      size="small"
                      text
                      @click="handleRemoveSingleSchedule(sch.id)"
                    />
                  </div>
                </div>
              </div>
            </el-form>
          </div>
        </el-col>

        <el-col :span="17">
          <ClassScheduleTab
            ref="scheduleTabRef"
            :instructor-id="form.instructorId"
            :initial-schedules="initialSchedules"
            :current-class-id="isEditMode ? Number(classId) : null"
            :class-data="form"
            @update:schedules="handleUpdateSchedules"
            @select-instructor="handleAutoSelectInstructor"
          />
        </el-col>
      </el-row>

      <div v-if="isEditMode" class="mt-8">
        <el-tabs type="border-card" class="class-bottom-tabs">
          <el-tab-pane label="🎓 Học viên chính thức">
            <ClassStudentList :class-id="classId" />
          </el-tab-pane>
          <el-tab-pane label="⏳ Danh sách chờ (Waitlist)">
            <ClassWaitlistTab :class-id="classId" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-dialog
      v-model="extensionDialog.visible"
      title="Gia hạn thời gian đăng ký"
      width="400px"
      append-to-body
      destroy-on-close
    >
      <div class="mb-3">
        <p class="mb-2 text-gray-600">
          Lớp học: <b>{{ form.title }}</b>
        </p>
        <p class="text-sm text-gray-500 mb-4">
          Vui lòng chọn hạn đăng ký mới (Phải lớn hơn thời điểm hiện tại).
        </p>

        <el-date-picker
          v-model="extensionDialog.newDate"
          type="datetime"
          placeholder="Chọn hạn mới"
          format="DD/MM/YYYY HH:mm"
          class="w-full"
          :disabled-date="(time) => time.getTime() < Date.now()"
        />
      </div>
      <template #footer>
        <el-button @click="extensionDialog.visible = false">Hủy</el-button>
        <el-button
          type="primary"
          :loading="extensionDialog.loading"
          @click="submitExtension"
        >
          Xác nhận gia hạn
        </el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showHistory"
      title="Lịch sử thay đổi"
      direction="rtl"
      size="450px"
    >
      <div
        v-if="loadingHistory"
        class="py-10 text-center"
        v-loading="true"
      ></div>

      <div
        v-else-if="historyLogs.length === 0"
        class="text-center text-gray-400 mt-10"
      >
        <el-icon class="text-4xl mb-2"><InfoFilled /></el-icon>
        <p>Chưa có lịch sử thay đổi nào.</p>
      </div>

      <el-timeline v-else class="mt-4 px-2">
        <el-timeline-item
          v-for="(log, idx) in historyLogs"
          :key="log.id"
          :timestamp="formatLogTime(log.timestamp)"
          placement="top"
          :type="idx === 0 ? 'primary' : ''"
          :hollow="idx === 0"
        >
          <el-card shadow="hover" class="border-l-4 border-l-blue-400">
            <div class="flex justify-between items-start mb-2">
              <span class="font-bold text-gray-800">{{ log.editorName }}</span>
              <el-tag size="small" effect="plain">{{ log.actionType }}</el-tag>
            </div>

            <div class="text-sm text-gray-600 mb-1">
              <span v-if="log.actionType === 'SCHEDULE'">
                <el-tag type="warning" size="small" effect="dark" class="mr-1"
                  >LỊCH HỌC</el-tag
                >
                {{ log.newValue }}
              </span>
              <span v-else>
                Đã sửa trường:
                <b class="text-blue-600">{{ log.fieldChanged }}</b>
              </span>
            </div>

            <div
              v-if="log.actionType !== 'SCHEDULE'"
              class="bg-gray-50 p-2 rounded text-xs border border-gray-100"
            >
              <div class="text-red-400 line-through mb-1">
                Cũ: {{ log.oldValue || "(Trống)" }}
              </div>
              <div class="text-green-600 font-bold">
                Mới: {{ log.newValue || "(Trống)" }}
              </div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Check,
  Delete,
  RefreshLeft,
  Clock,
  Timer,
  InfoFilled,
} from "@element-plus/icons-vue";
import request from "@/shared/services/request";
import { ClassService } from "../services/class.service";
import { ElMessage, ElMessageBox } from "element-plus";
import moment from "moment";
import ClassScheduleTab from "@/modules/class_service_management/pages/ClassScheduleTab.vue";
import ClassStudentList from "@/modules/class_service_management/pages/ClassStudentList.vue";
import ClassOperatorSection from "@/modules/class_service_management/pages/ClassOperatorSection.vue";
import FeedbackFormSelect from "@/modules/class_service_management/pages/FeedbackFormSelect.vue";

// 🔥 ĐÃ SỬA: Import Component Tab Waitlist mới tạo
import ClassWaitlistTab from "@/modules/class_service_management/pages/ClassWaitlistTab.vue";

// 🔥 IMPORT STORE
import { useClassStore } from "@/modules/class_service_management/stores/class.store";

// --- LOGIC ĐỔI FORM FEEDBACK TRỰC TIẾP ---
const isEditingFeedback = ref(false);
const isSavingFeedback = ref(false);
const originalFeedbackId = ref(null); // Biến lưu tạm để lỡ user bấm "Hủy" thì quay về data cũ

const cancelEditFeedback = () => {
  form.feedbackFormId = originalFeedbackId.value; // Khôi phục ID cũ
  isEditingFeedback.value = false; // Khóa lại ô select
};

const submitUpdateFeedback = async () => {
  if (!form.feedbackFormId) {
    return ElMessage.warning("Vui lòng chọn 1 Form Feedback!");
  }
  
  isSavingFeedback.value = true;
  try {
    // Gọi API PATCH mà anh em mình viết bên Backend
    await request.patch(`/admin/classes/${classId.value}/feedback-form`, {
      feedbackFormId: form.feedbackFormId
    });
    
    ElMessage.success("Đã đổi Form Feedback thành công!");
    originalFeedbackId.value = form.feedbackFormId; // Cập nhật lại ID gốc
    isEditingFeedback.value = false; // Khóa ô select lại
    
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi đổi form feedback");
  } finally {
    isSavingFeedback.value = false;
  }
};

const route = useRoute();
const router = useRouter();
const classStore = useClassStore(); // 🔥 Khởi tạo Store

const formRef = ref();
const scheduleTabRef = ref();

const isEditMode = computed(() => !!route.params.id);
const classId = computed(() => route.params.id);
const isSubmitting = ref(false);

const form = reactive<any>({
  title: "",
  serviceId: null,
  price: 0,
  targetStudentCount: 0,
  instructorId: null,
  operatorId: null,
  operatorStatus: null,
  registrationDeadline: "",
  requiresPaymentBeforeConfirm: true,
  status: "DRAFT",
  feedbackFormId: null,
});

const rules = reactive({
  title: [{ required: true, message: "Nhập tên lớp", trigger: "blur" }],
  serviceId: [{ required: true, message: "Chọn dịch vụ", trigger: "change" }],
  registrationDeadline: [
    { required: true, message: "Vui lòng chọn hạn đăng ký", trigger: "change" },
  ],
});

// 🔥 DÙNG COMPUTED LẤY DATA TỪ STORE
const instructorOptions = computed(() => classStore.instructors);
const serviceOptions = computed(() => classStore.services);

const initialSchedules = ref<any[]>([]);
const finalSchedules = ref<any[]>([]);

const extensionDialog = reactive({
  visible: false,
  loading: false,
  newDate: "",
});

const showHistory = ref(false);
const loadingHistory = ref(false);
const historyLogs = ref<any[]>([]);

// --- 1. KHỞI TẠO DỮ LIỆU ---
const initData = async () => {
  try {
    // 🔥 GỌI STORE ĐỂ TẢI DỮ LIỆU CHUNG (Instructors, Services, CurrentUser)
    await classStore.initData();

    if (isEditMode.value) {
      const resDetail: any = await ClassService.getClassDetail(
        Number(classId.value),
      );
      if (resDetail.result) {
        const data = resDetail.result;
        Object.assign(form, data);
        originalFeedbackId.value = data.feedbackFormId;

        // Map Giảng viên
        if (data.instructor) {
          form.instructorId = data.instructor.id;
          form.instructor = data.instructor;
        }

        // Map Operator
        if (data.operator) {
          form.operatorId = data.operator.id;
          form.operatorStatus = data.operatorStatus;
        }

        const resSched: any = await request.get(
          `/admin/classes/${classId.value}/schedules`,
        );
        const loadedSchedules = (resSched.result || []).map((s: any) => ({
          id: s.id,
          title: s.title,
          start: s.startTime,
          end: s.endTime,
          meetingUrl: s.meetingUrl,
        }));

        initialSchedules.value = loadedSchedules;
        finalSchedules.value = [...loadedSchedules];
      }
    }
  } catch (e) {
    console.error(e);
  }
};

watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      Object.assign(form, {
        title: "",
        serviceId: null,
        price: 0,
        instructorId: null,
        operatorId: null,
        operatorStatus: null,
      });
      initialSchedules.value = [];
      finalSchedules.value = [];
      initData();
    }
  },
);

onMounted(() => initData());

// --- 2. HANDLERS ---

const onServiceChange = (val: any) => {
  // Tìm trong store (serviceOptions là computed)
  const s = serviceOptions.value.find((i) => i.id === val);
  if (s) {
    form.price = s.defaultPrice;
    form.targetStudentCount = s.targetStudentCount;
  }
};

const handleResetInstructor = () => {
  form.instructorId = null;
  finalSchedules.value = [];
};

const handleManualSelectInstructor = (val: any) => {
  const selected = instructorOptions.value.find((i) => i.id === val);
  if (selected) {
    form.instructor = selected;
  }
};

// 🔥 XỬ LÝ KHI SMART BOOKING CHỌN GV
const handleAutoSelectInstructor = (candidate: any) => {
  console.log("🔥 [Parent] Selected Instructor:", candidate);
  const exists = instructorOptions.value.find((i) => i.id === candidate.id);

  if (!exists) {
    // Nếu GV này mới chưa có trong list Store, ta thêm tạm vào Store
    // (Pinia cho phép mutate state trực tiếp)
    classStore.instructors.push(candidate);
  }

  form.instructorId = candidate.id;
  form.instructor = candidate;
  ElMessage.success(`Đã chọn: ${candidate.fullName}`);
};

const handleUpdateSchedules = (schedules: any[]) => {
  finalSchedules.value = schedules;
};

const handleRemoveSingleSchedule = async (id: any) => {
  const isDraft = String(id).includes("draft_");

  if (isDraft) {
    if (scheduleTabRef.value) scheduleTabRef.value.removeSchedule(id);
    finalSchedules.value = finalSchedules.value.filter((s) => s.id !== id);
    ElMessage.success("Đã xóa lịch nháp");
  } else {
    try {
      await ElMessageBox.confirm(
        "Bạn có chắc muốn xóa buổi học này không?",
        "Xác nhận xóa",
        { type: "warning", confirmButtonText: "Xóa ngay" },
      );
      await request.delete(`/admin/classes/schedules/${id}`);
      if (scheduleTabRef.value) scheduleTabRef.value.removeSchedule(id);
      finalSchedules.value = finalSchedules.value.filter((s) => s.id !== id);
      ElMessage.success("Đã xóa buổi học thành công");
    } catch (e) {
      if (e !== "cancel") {
        ElMessage.error("Lỗi khi xóa lịch: " + e);
      }
    }
  }
};

const openExtensionDialog = () => {
  extensionDialog.newDate = form.registrationDeadline || new Date();
  extensionDialog.visible = true;
};

const submitExtension = async () => {
  if (!extensionDialog.newDate)
    return ElMessage.warning("Vui lòng chọn ngày giờ!");
  if (new Date(extensionDialog.newDate).getTime() <= Date.now()) {
    return ElMessage.warning("Hạn đăng ký mới phải ở tương lai!");
  }
  extensionDialog.loading = true;
  try {
    const formattedDate = moment(extensionDialog.newDate).format(
      "YYYY-MM-DDTHH:mm:ss",
    );
    const res: any = await ClassService.updateDeadline(
      Number(classId.value),
      formattedDate,
    );
    if (res.code === 1000 || res.code === 200) {
      ElMessage.success(`Đã gia hạn thành công!`);
      form.registrationDeadline = extensionDialog.newDate;
      extensionDialog.visible = false;
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi gia hạn");
  } finally {
    extensionDialog.loading = false;
  }
};

const openHistoryDrawer = async () => {
  showHistory.value = true;
  loadingHistory.value = true;
  try {
    const res: any = await request.get(`/admin/classes/${classId.value}/logs`);
    historyLogs.value = res.result || [];
  } catch (e) {
    console.error(e);
    ElMessage.error("Không tải được lịch sử thay đổi");
  } finally {
    loadingHistory.value = false;
  }
};

const formatLogTime = (time: string) => {
  return moment(time).format("HH:mm - DD/MM/YYYY");
};

// --- 3. SAVE ALL ---
const handleSaveAll = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      if (!form.instructorId)
        return ElMessage.warning("Vui lòng chọn Giảng viên!");

      if (scheduleTabRef.value && !scheduleTabRef.value.validateOverlap()) {
        return ElMessage.error(
          "Lịch học đang bị trùng với lịch bận của GV này!",
        );
      }

      if (finalSchedules.value.length === 0)
        return ElMessage.warning("Cần tạo ít nhất 1 buổi học!");

      isSubmitting.value = true;
      try {
        let targetId = isEditMode.value ? Number(classId.value) : null;

        const payload = { ...form };

        if (payload.registrationDeadline) {
          payload.registrationDeadline = moment(
            payload.registrationDeadline,
          ).format("YYYY-MM-DD HH:mm:ss");
        }

        if (!isEditMode.value) {
          const res: any = await ClassService.createClass(payload);
          targetId = res.result.id;
        } else {
          await ClassService.updateClass(Number(classId.value), payload);
        }

        await Promise.all(
          finalSchedules.value.map((s) => {
            const payload = {
              title: s.title,
              // 🔥 Đã ép kiểu chuỗi giờ Local
              startTime: moment(s.start || s.startTime).format(
                "YYYY-MM-DDTHH:mm:ss",
              ),
              endTime: moment(s.end || s.endTime).format("YYYY-MM-DDTHH:mm:ss"),
              meetingUrl: s.meetingUrl || "",
            };

            // 🔴 THÊM DÒNG DEBUG NÀY VÀO ĐÂY ĐỂ BẮT QUẢ TANG:
            console.log("🚀 BẮT QUẢ TANG PAYLOAD GỬI ĐI: ", payload);

            if (String(s.id).includes("draft_")) {
              return request.post(
                `/admin/classes/${targetId}/schedules`,
                payload,
              );
            } else {
              return request.put(`/admin/classes/schedules/${s.id}`, payload);
            }
          }),
        );

        ElMessage.success("Lưu thành công!");
        router.push("/admin/classes");
      } catch (e: any) {
        const msg = e.response?.data?.message || "Lỗi không xác định";
        ElMessage.error("Lỗi lưu: " + msg);
      } finally {
        isSubmitting.value = false;
      }
    }
  });
};

const formatDateTime = (d: any) => moment(d).format("DD/MM/YYYY HH:mm");
const formatTime = (d: any) => moment(d).format("HH:mm");
const isClassOpen = computed(() => form.status === "OPEN");

const isReadOnly = computed(
  () =>
    form.status === "OPEN" ||
    form.status === "CLOSED" ||
    form.status === "CONFIRMED" ||
    form.status === "CANCELLED",
);
const statusColor = computed(() =>
  form.status === "OPEN" ? "success" : "info",
);
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 4px;
}
/* Style thêm cho phần Tabs đẹp hơn */
.class-bottom-tabs {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}
</style>
