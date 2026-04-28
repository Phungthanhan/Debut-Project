<template>
  <div
    class="page create-class-page min-h-screen bg-slate-50 pb-12 custom-inherit-font"
  >
    <div
      class="sticky z-[100] bg-white shadow-sm border-b border-slate-200 flex flex-col md:flex-row justify-between items-start md:items-center gap-4 px-6 md:px-8 py-4 mb-8"
      style="top: -24px; margin-top: -24px; margin-left: -24px; margin-right: -24px;"
    >
      <div class="flex items-center gap-4">
        <div
          class="w-12 h-12 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center border border-indigo-100 shadow-inner"
        >
          <el-icon :size="24"
            ><Platform v-if="!isEditMode" /><Edit v-else
          /></el-icon>
        </div>
        <div>
          <h1 class="text-2xl font-extrabold text-slate-800 tracking-tight">
            {{ isEditMode ? "Cập Nhật Lớp Học" : "Tạo Lớp Học Mới" }}
          </h1>
          <div class="flex items-center gap-2 mt-1.5">
            <el-tag
              :type="statusColor"
              effect="dark"
              class="!rounded-md !px-3 font-semibold shadow-sm border-none"
              >{{ form.status || "DRAFT" }}</el-tag
            >
            <el-tag
              type="success"
              effect="plain"
              class="!rounded-md !px-3 font-bold border-emerald-200 text-emerald-600 bg-emerald-50"
              v-if="!form.instructorId"
            >
              ✨ SMART BOOKING
            </el-tag>
          </div>
        </div>
      </div>
      <div class="flex gap-3">
        <el-button
          size="large"
          class="!rounded-xl !font-semibold hover:bg-slate-100"
          @click="$router.back()"
          >Thoát</el-button
        >
        <el-button
          v-if="isEditMode"
          size="large"
          icon="Clock"
          plain
          type="info"
          class="!rounded-xl !font-semibold"
          @click="openHistoryDrawer"
          >Lịch sử</el-button
        >
        <el-button
          v-if="!isReadOnly"
          type="primary"
          size="large"
          class="!rounded-xl !px-8 !font-bold shadow-indigo-glow border-none transition-transform hover:-translate-y-0.5"
          style="background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)"
          :loading="isSubmitting"
          @click="handleSaveAll"
        >
          <el-icon class="mr-2"><Check /></el-icon> Lưu Tất Cả
        </el-button>
      </div>
    </div>

    <div class="max-w-[1600px] mx-auto px-4 md:px-8">
      <el-row :gutter="32">
        <el-col :span="24" :lg="10" class="mb-8 lg:mb-0">
          <div
            class="bg-white p-6 rounded-3xl shadow-lg border border-slate-200 h-full overflow-y-auto custom-scrollbar relative"
            style="max-height: 1050px"
          >
            <div
              class="flex items-center gap-3 mb-6 pb-4 border-b border-slate-100"
            >
              <div
                class="w-8 h-8 rounded-full bg-indigo-100 text-indigo-600 flex items-center justify-center font-extrabold text-sm"
              >
                1
              </div>
              <h3 class="font-extrabold text-xl text-slate-800">
                Thiết lập thông tin
              </h3>
            </div>

            <el-form
              :model="form"
              label-position="top"
              :rules="rules"
              ref="formRef"
              class="premium-form"
            >
              <div
                class="p-4 rounded-2xl border-2 mb-6 transition-colors duration-300"
                :class="
                  form.instructorId
                    ? 'bg-indigo-50 border-indigo-100'
                    : 'bg-emerald-50 border-emerald-100'
                "
              >
                <el-form-item
                  label="Giảng viên phụ trách"
                  prop="instructorId"
                  class="mb-0 font-bold text-slate-700"
                >
                  <div class="flex justify-between items-center mb-2.5 w-full">
                    <span
                      class="text-xs font-semibold px-2 py-1 rounded-md"
                      :class="
                        form.instructorId
                          ? 'bg-indigo-100 text-indigo-700'
                          : 'bg-emerald-100 text-emerald-700'
                      "
                    >
                      {{
                        form.instructorId
                          ? "Đã chọn GV cụ thể"
                          : "Đang dùng Gợi ý Tự động"
                      }}
                    </span>
                    <el-button
                      v-if="form.instructorId"
                      type="danger"
                      link
                      size="small"
                      class="!font-bold hover:text-rose-500"
                      @click="handleResetInstructor"
                    >
                      <el-icon class="mr-1"><RefreshLeft /></el-icon> Chọn lại
                    </el-button>
                  </div>
                  <el-select
                    v-model="form.instructorId"
                    placeholder="-- Chọn Giảng Viên --"
                    class="w-full premium-input"
                    size="large"
                    filterable
                    clearable
                    :disabled="isReadOnly"
                    @change="handleManualSelectInstructor"
                  >
                    <el-option
                      v-for="gv in instructorOptions"
                      :key="gv.id"
                      :label="gv.fullName ? `${gv.fullName} (${gv.email})` : gv.email"
                      :value="gv.id"
                    >
                      <div class="flex justify-between items-center w-full py-1">
                        <div class="flex flex-col leading-tight">
                          <span class="font-bold text-slate-800">{{ gv.fullName || "Chưa cập nhật tên" }}</span>
                          <span class="text-xs text-slate-500 mt-0.5">{{ gv.email }}</span>
                        </div>
                        
                        <el-tag
                          size="small"
                          type="warning"
                          effect="dark"
                          round
                          v-if="gv.rankingScore"
                          class="shadow-sm"
                        >⭐ {{ gv.rankingScore }}</el-tag>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>
              </div>

              <ClassOperatorSection
                v-model:operatorId="form.operatorId"
                v-model:operatorStatus="form.operatorStatus"
                :class-id="Number(classId)"
                :is-read-only="isReadOnly"
                @refresh="initData"
              />

              <el-form-item
                label="Tên lớp học (*)"
                prop="title"
                class="font-bold text-slate-700 mt-2"
              >
                <el-input v-model="form.title" 
                  maxlength="150" 
                  show-word-limit placeholder="Nhập tên lớp học" 
                  :disabled="isReadOnly"
                  class="premium-input"
                  size="large"
                />
              </el-form-item>

              <el-form-item
                label="Gói dịch vụ (*)"
                prop="serviceId"
                class="font-bold text-slate-700"
              >
                <el-select
                  v-model="form.serviceId"
                  placeholder="Chọn dịch vụ"
                  class="w-full premium-input"
                  size="large"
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
              <el-form-item
                label="Form Feedback (Mẫu đánh giá)"
                class="font-bold text-slate-700 mt-2"
              >
                <div class="w-full bg-slate-50 border border-slate-200 rounded-xl p-3 flex items-center gap-3">
                  <div class="w-10 h-10 rounded-full bg-blue-100 text-blue-600 flex items-center justify-center shrink-0 shadow-inner">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="flex flex-col">
                    <span class="text-sm font-extrabold text-slate-800" :class="{'text-slate-400': !form.serviceId}">
                      {{ selectedServiceFeedbackName }}
                    </span>
                  </div>
                </div>
              </el-form-item>

              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item
                    label="Học phí (VND)"
                    class="font-bold text-slate-700"
                  >
                    <el-input-number
                      v-model="form.price"
                      disabled
                      class="w-full premium-input-number"
                      size="large"
                      :controls="false"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item
                    label="Sĩ số tối đa"
                    class="font-bold text-slate-700"
                  >
                    <el-input-number
                      v-model="form.targetStudentCount"
                      class="w-full premium-input-number-large"
                      size="large"
                      :disabled="isReadOnly"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item 
                label="Hạn đăng ký (*)"
                prop="registrationDeadline"
                class="font-bold text-slate-700 mb-6"
              >
                <div class="flex gap-2 w-full">
                  <el-tooltip :disabled="finalSchedules.length > 0" content="Vui lòng xếp lịch (tạo buổi học) trước khi chọn hạn đăng ký" placement="top">
                    <div class="flex-1 w-full">
                      <el-date-picker
                        v-model="form.registrationDeadline"
                        type="datetime"
                        class="premium-input"
                        style="width: 100% !important;" 
                        size="large"
                        format="DD/MM/YYYY HH:mm"
                        :placeholder="finalSchedules.length === 0 ? 'Tạo buổi học trước...' : 'Chọn hạn đăng ký...'"
                        :disabled-date="(time: Date) => {
                           if (finalSchedules.length === 0) return true;
                           
                           const schedStart = new Date(finalSchedules[0].start || finalSchedules[0].startTime).getTime();
                           return time.getTime() < Date.now() - 86400000 || time.getTime() >= schedStart;
                        }"
                        :disabled="isReadOnly || isClassOpen || finalSchedules.length === 0"
                      />
                    </div>
                  </el-tooltip>
                  <el-button
                    v-if="['OPEN', 'CONFIRMED'].includes(form.status)"
                    type="warning"
                    icon="Timer"
                    plain
                    size="large"
                    class="!rounded-xl !font-bold hover:shadow-md transition-shadow"
                    @click="openExtensionDialog"
                    >Gia hạn</el-button
                  >
                </div>
              </el-form-item>

              <el-form-item label="Link Google Meet (Phòng học trực tuyến)" prop="meetLink" class="font-bold text-slate-700 mb-6">
                <el-input 
                  v-model="form.meetLink" 
                  placeholder="Hệ thống sẽ tự động tạo khi Chốt lớp, hoặc bạn có thể nhập thủ công..."
                  :disabled="!['CONFIRMED', 'IN_PROGRESS'].includes(form.status)"
                  class="premium-input"
                  size="large"
                >
                  <template #append v-if="!['CONFIRMED', 'IN_PROGRESS'].includes(form.status)">
                    <el-tooltip content="Chỉ được phép chỉnh sửa link khi lớp đã được Chốt (Confirmed)">
                      <el-icon><Lock /></el-icon>
                    </el-tooltip>
                  </template>
                </el-input>
              </el-form-item>
              <div
                v-if="finalSchedules.length > 0"
                class="mt-6 pt-6 border-t border-slate-100"
              >
                <div class="flex justify-between items-center mb-3">
                  <span class="font-extrabold text-slate-800 text-base"
                    >Buổi học ({{ finalSchedules.length }})</span
                  >
                </div>
                <div
                  class="max-h-64 overflow-y-auto pr-2 custom-scrollbar space-y-2.5"
                >
                  <div
                    v-for="(sch, idx) in finalSchedules"
                    :key="sch.id || idx"
                    class="bg-white p-3 rounded-xl border border-slate-200 shadow-sm flex justify-between items-center hover:shadow-md transition-shadow group"
                  >
                    <div>
                      <div
                        class="font-extrabold text-indigo-700 text-sm group-hover:text-indigo-600 transition-colors"
                      >
                        {{ sch.title }}
                      </div>
                      <div
                        class="text-xs text-slate-500 flex items-center mt-1 font-medium"
                      >
                        <el-icon class="mr-1.5 text-indigo-400"
                          ><Clock
                        /></el-icon>
                        {{ formatDateTime(sch.start || sch.startTime) }} -
                        {{ formatTime(sch.end || sch.endTime) }}
                      </div>
                    </div>
                    <el-button
                      type="danger"
                      icon="Delete"
                      circle
                      size="small"
                      plain
                      class="opacity-70 hover:opacity-100 hover:!bg-rose-50"
                      @click="handleRemoveSingleSchedule(sch.id)"
                    />
                  </div>
                </div>
              </div>
            </el-form>
          </div>
        </el-col>

        <el-col :span="24" :lg="14">
          <div
            class="bg-white p-2 rounded-3xl shadow-lg border border-slate-200 h-full flex flex-col premium-tabs-wrapper"
          >
            <el-tabs
              type="border-card"
              class="premium-tabs flex-1 border-none shadow-none h-full flex flex-col"
              :class="{ 'hide-tab-headers': !isEditMode }"
            >
              <el-tab-pane label="📅 Xếp Lịch Học" class="h-full flex-1 p-2">
                <ClassScheduleTab
                  ref="scheduleTabRef"
                  :instructor-id="form.instructorId"
                  :initial-schedules="initialSchedules"
                  :current-class-id="isEditMode ? Number(classId) : null"
                  :class-data="form"
                  @update:schedules="handleUpdateSchedules"
                  @select-instructor="handleAutoSelectInstructor"
                />
              </el-tab-pane>

              <el-tab-pane label="🎓 Học viên chính thức" v-if="isEditMode" class="p-2">
                <ClassStudentList :class-id="Number(classId)" :class-status="form.status" />
              </el-tab-pane>

              <el-tab-pane
                label="⏳ Danh sách chờ (Waitlist)"
                v-if="isEditMode"
                class="p-2"
              >
                <ClassWaitlistTab :class-id="Number(classId)" />
              </el-tab-pane>
            </el-tabs>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog
      v-model="extensionDialog.visible"
      title="⏱ Gia hạn đăng ký"
      width="450px"
      append-to-body
      destroy-on-close
      class="premium-dialog custom-inherit-font"
    >
      <div class="px-2 mb-2 custom-inherit-font">
        <div class="bg-amber-50 p-4 rounded-xl border border-amber-100 mb-5">
          <p class="mb-1 text-slate-600 text-sm">
            Lớp học: <b class="text-slate-800">{{ form.title }}</b>
          </p>
          <p class="text-xs text-amber-700 font-medium">
            Chọn ngày giờ hết hạn mới. Yêu cầu phải lớn hơn thời điểm hiện tại.
          </p>
        </div>
        <label class="font-bold text-slate-700 text-sm block mb-2"
          >Hạn đăng ký mới</label
        >
        <el-date-picker
          v-model="extensionDialog.newDate"
          type="datetime"
          placeholder="Chọn ngày giờ..."
          format="DD/MM/YYYY HH:mm"
          class="w-full premium-input"
          size="large"
          :disabled-date="(time: Date) => time.getTime() < Date.now() - 86400000 || time.getTime() > maxDateLimit.getTime()"
         />
      </div>
      <template #footer>
        <div
          class="flex justify-end gap-3 pt-4 border-t border-slate-100 custom-inherit-font"
        >
          <el-button
            size="large"
            class="!rounded-xl hover:bg-slate-50"
            @click="extensionDialog.visible = false"
            >Hủy</el-button
          >
          <el-button
            type="warning"
            size="large"
            :loading="extensionDialog.loading"
            @click="submitExtension"
            class="!rounded-xl !px-6 !font-bold border-none shadow-md"
            style="
              background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
              color: white;
            "
            >Xác nhận gia hạn</el-button
          >
        </div>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showHistory"
      title="Lịch sử thay đổi"
      direction="rtl"
      size="480px"
      class="premium-drawer custom-inherit-font"
    >
      <div v-if="loadingHistory" class="py-20 flex justify-center items-center">
        <el-icon class="is-loading text-4xl text-indigo-500"
          ><Loading
        /></el-icon>
      </div>
      <div
        v-else-if="historyLogs.length === 0"
        class="flex flex-col items-center justify-center h-full text-slate-400 opacity-60"
      >
        <el-icon class="text-6xl mb-4"><InfoFilled /></el-icon>
        <p class="text-lg font-medium">Chưa có lịch sử thay đổi nào.</p>
      </div>
      <el-timeline v-else class="mt-4 px-4 premium-timeline">
        <el-timeline-item
          v-for="(log, idx) in historyLogs"
          :key="log.id"
          :timestamp="formatLogTime(log.timestamp)"
          placement="top"
          :color="idx === 0 ? '#4f46e5' : '#cbd5e1'"
          :size="idx === 0 ? 'large' : 'normal'"
        >
          <el-card
            shadow="hover"
            class="premium-timeline-card border-none bg-slate-50 transition-shadow duration-300 rounded-2xl"
            :class="{ 'ring-1 ring-indigo-200 bg-white shadow-md': idx === 0 }"
          >
            <div class="flex justify-between items-start mb-3">
              <span
                class="font-extrabold text-slate-800 flex items-center gap-2"
              >
                <el-avatar
                  :size="24"
                  icon="UserFilled"
                  class="bg-indigo-100 text-indigo-600"
                />
                {{ log.editorName }}
              </span>
              <el-tag
                size="small"
                :type="log.actionType === 'SCHEDULE' ? 'warning' : 'primary'"
                effect="light"
                class="!rounded-md font-bold border-none shadow-sm"
                >{{ log.actionType }}</el-tag
              >
            </div>
            <div class="text-sm text-slate-600 mb-2 leading-relaxed">
              <span v-if="log.actionType === 'SCHEDULE'">
                <b class="text-slate-800">{{ log.newValue }}</b>
              </span>
              <span v-else>
                Đã sửa mục:
                <b class="text-indigo-600 bg-indigo-50 px-1.5 py-0.5 rounded">{{
                  log.fieldChanged
                }}</b>
              </span>
            </div>
            <div
              v-if="log.actionType !== 'SCHEDULE'"
              class="bg-white p-3 rounded-xl text-xs border border-slate-100 shadow-sm mt-2 flex flex-col gap-1.5"
            >
              <div class="flex items-start gap-2 text-rose-500">
                <el-icon class="mt-0.5"><Close /></el-icon>
                <span class="line-through opacity-80">{{
                  log.oldValue || "(Trống)"
                }}</span>
              </div>
              <div class="flex items-start gap-2 text-emerald-600 font-bold">
                <el-icon class="mt-0.5"><Check /></el-icon>
                <span>{{ log.newValue || "(Trống)" }}</span>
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
  Lock,
  RefreshLeft,
  Clock,
  Document,
  InfoFilled,
  Platform,
  Edit,
  Close,
  Loading,
} from "@element-plus/icons-vue";
import request from "@/shared/services/request";
import { ClassService } from "../services/class.service";
import { ElMessage, ElMessageBox } from "element-plus";
import moment from "moment";

import ClassScheduleTab from "@/modules/class_service_management/pages/ClassScheduleTab.vue";
import ClassStudentList from "@/modules/class_service_management/pages/ClassStudentList.vue";
import ClassOperatorSection from "@/modules/class_service_management/pages/ClassOperatorSection.vue";
import ClassWaitlistTab from "@/modules/class_service_management/pages/ClassWaitlistTab.vue";

import { useClassStore } from "@/modules/class_service_management/stores/class.store";

// --- Setup ---
const route = useRoute();
const router = useRouter();
const classStore = useClassStore();
const formRef = ref();
const scheduleTabRef = ref();

const isEditMode = computed(() => !!route.params.id);
const classId = computed(() => route.params.id);
const isSubmitting = ref(false);

const maxDateLimit = new Date();
maxDateLimit.setMonth(maxDateLimit.getMonth() + 3);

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
  meetLink: "",
});

const rules = reactive({
  title: [
    { required: true, message: "Vui lòng nhập tên lớp học!" },
    { min: 3, message: "Tên lớp phải có ít nhất 3 ký tự!" },
    { max: 150, message: "Tên lớp không được vượt quá 150 ký tự!" },
    { pattern: /^[\p{L}0-9\s]+$/u, message: "Tên lớp không được chứa ký tự đặc biệt!" }
  ],
  serviceId: [{ required: true, message: "Vui lòng chọn dịch vụ!" }],
  registrationDeadline: [
    { required: true, message: "Vui lòng chọn hạn đăng ký!" },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value) return callback(new Error("Vui lòng chọn hạn đăng ký!"));
        
        if (finalSchedules.value.length === 0) {
          return callback(new Error("Vui lòng tạo Buổi học trước để có thể đối chiếu Hạn đăng ký!"));
        }

        const selectedTime = new Date(value).getTime();
        const now = Date.now();
        const scheduleStartTime = new Date(finalSchedules.value[0].start || finalSchedules.value[0].startTime).getTime();

        // 🌟 ĐÃ SỬA: Chặn cả quá khứ VÀ chặn cả sau giờ khai giảng
        if (selectedTime <= now) {
          callback(new Error("Hạn đăng ký phải sau thời điểm hiện tại!"));
        } else if (selectedTime >= scheduleStartTime) {
          callback(new Error("Hạn đăng ký phải TRƯỚC thời gian diễn ra buổi học!"));
        } else if (selectedTime > maxDateLimit.getTime()) {
          callback(new Error("Không được xếp lịch quá 3 tháng (Tối đa 90 ngày)!"));
        } else {
          callback();
        }
      }
    }
  ],
  meetLink: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (value && value.trim() !== "") {
          if (value.length < 3) return callback(new Error("Link phải có ít nhất 3 ký tự!"));
          if (value.length > 255) return callback(new Error("Link không được vượt quá 255 ký tự!"));
          if (!value.includes("meet.google.com/")) return callback(new Error("Link Google Meet không hợp lệ!"));
          if (/[<>]/.test(value)) return callback(new Error("Link không được chứa ký tự độc hại (<, >)!"));
        }
        callback();
      }
    }
  ]
});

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

const initData = async () => {
  try {
    await classStore.initData();
    if (isEditMode.value) {
      const resDetail: any = await ClassService.getClassDetail(
        Number(classId.value),
      );
      if (resDetail.result) {
        const data = resDetail.result;
        Object.assign(form, data);
        if (data.instructor) {
          form.instructorId = data.instructor.id;
          form.instructor = data.instructor;
        }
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
        if (loadedSchedules.length > 0 && loadedSchedules[0].meetingUrl) {
            form.meetLink = loadedSchedules[0].meetingUrl;
        }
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

// --- Handlers ---
const onServiceChange = (val: any) => {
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
  if (selected) form.instructor = selected;
};
const handleAutoSelectInstructor = (candidate: any) => {
  const exists = instructorOptions.value.find((i) => i.id === candidate.id);
  if (!exists) classStore.instructors.push(candidate);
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
      await ElMessageBox.confirm("Xóa buổi học này?", "Xác nhận xóa", {
        type: "warning",
        confirmButtonText: "Xóa",
      });
      await request.delete(`/admin/classes/schedules/${id}`);
      if (scheduleTabRef.value) scheduleTabRef.value.removeSchedule(id);
      finalSchedules.value = finalSchedules.value.filter((s) => s.id !== id);
      ElMessage.success("Đã xóa buổi học");
    } catch (e) {
      if (e !== "cancel") ElMessage.error("Lỗi xóa lịch: " + e);
    }
  }
};

const openExtensionDialog = () => {
  extensionDialog.newDate = form.registrationDeadline || new Date();
  extensionDialog.visible = true;
};
const submitExtension = async () => {
  if (!extensionDialog.newDate) return ElMessage.warning("Chọn ngày giờ!");
  if (new Date(extensionDialog.newDate).getTime() <= Date.now())
    return ElMessage.warning("Phải ở tương lai!");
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
      ElMessage.success(`Đã gia hạn!`);
      form.registrationDeadline = extensionDialog.newDate;
      extensionDialog.visible = false;
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi gia hạn");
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
    ElMessage.error("Lỗi tải lịch sử");
  } finally {
    loadingHistory.value = false;
  }
};
const formatLogTime = (time: string) =>
  moment(time).format("HH:mm - DD/MM/YYYY");

const handleSaveAll = async () => {
  if (!formRef.value) return;
  const titleTrimmed = form.title.trim().toLowerCase();
  const classList = (classStore as any).classes || (classStore as any).classList || []; 
  const isDuplicateClass = classList.some((c: any) => 
      c.title.trim().toLowerCase() === titleTrimmed && 
      c.id !== Number(classId.value)
  );
  if (isDuplicateClass) {
      ElMessage.warning("Tên lớp học này đã tồn tại trong hệ thống!");
      return;
  }
  if (finalSchedules.value.length === 0) {
        return ElMessage.warning("Vui lòng tạo 1 buổi học cho lớp này!");
      }
      if (finalSchedules.value.length > 1) {
        return ElMessage.warning("Lớp học Public chỉ được phép tạo ĐÚNG 1 BUỔI HỌC DUY NHẤT!");
      }

  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      // 1. Chặn Giảng viên (Giữ nguyên)
      if (!form.instructorId)
        return ElMessage.warning("Vui lòng chọn Giảng viên!");
      
      if (scheduleTabRef.value && !scheduleTabRef.value.validateOverlap())
        return ElMessage.error("Trùng lịch GV!");

      if (finalSchedules.value.length !== 1) {
        return ElMessage.warning("Lớp học Public chỉ được phép tạo ĐÚNG 1 BUỔI HỌC DUY NHẤT!");
      }
      const xssRegex = /[<>]/;
      
      if (xssRegex.test(form.title)) {
        return ElMessage.warning("Tên lớp học không được chứa ký tự < hoặc > (Chống mã độc)!");
      }

      if (form.meetLink && form.meetLink.trim() !== "") {
        if (!form.meetLink.includes("meet.google.com/")) {
            return ElMessage.warning("Link Google Meet không hợp lệ (Phải chứa 'meet.google.com/')!");
        }
        if (xssRegex.test(form.meetLink)) {
            return ElMessage.warning("Link Google Meet không được chứa ký tự độc hại (<, >)!");
        }
      }
      isSubmitting.value = true;
      try {
        let targetId = isEditMode.value ? Number(classId.value) : null;
        const payload = { ...form };
        if (payload.registrationDeadline)
          payload.registrationDeadline = moment(
            payload.registrationDeadline,
          ).format("YYYY-MM-DD HH:mm:ss");

        if (!isEditMode.value) {
          const res: any = await ClassService.createClass(payload);
          targetId = res.result.id;
        } else {
          await ClassService.updateClass(Number(classId.value), payload);
        }

        await Promise.all(
          finalSchedules.value.map((s) => {
            
            // 🌟 4. VALIDATE CHỐNG MÃ ĐỘC CHO TÊN BUỔI HỌC TRƯỚC KHI GỬI
            if (xssRegex.test(s.title)) {
                throw new Error("Tên buổi học không được chứa ký tự < hoặc > !");
            }

            const schedulePayload = {
              title: s.title,
              startTime: moment(s.start || s.startTime).format("YYYY-MM-DDTHH:mm:ss"),  
              endTime: moment(s.end || s.endTime).format("YYYY-MM-DDTHH:mm:ss"),
              meetingUrl: form.meetLink ? form.meetLink : (s.meetingUrl || ""),
            };
            
            if (String(s.id).includes("draft_"))
              return request.post(`/admin/classes/${targetId}/schedules`, schedulePayload);
            else
              return request.put(`/admin/classes/schedules/${s.id}`, schedulePayload);
          }),
        );

        ElMessage.success("Lưu thành công!");
        router.push("/admin/classes");
      } catch (e: any) {
        ElMessage.error("Lỗi lưu: " + (e.response?.data?.message || e.message || "Lỗi"));
      } finally {
        isSubmitting.value = false;
      }
    }else {
      ElMessage.error("Vui lòng điền đầy đủ và chính xác các thông tin bắt buộc!");
    }
  });
};

const formatDateTime = (d: any) => moment(d).format("DD/MM/YYYY HH:mm");
const formatTime = (d: any) => moment(d).format("HH:mm");
const isClassOpen = computed(() => form.status === "OPEN");
const isReadOnly = computed(() =>
  ["CLOSED", "CANCELLED"].includes(form.status)
);
const statusColor = computed(() =>
  form.status === "OPEN" ? "success" : "info",
);

const selectedServiceFeedbackName = computed(() => {
  if (!form.serviceId) return "Chưa chọn Gói dịch vụ";
  
  const s = serviceOptions.value.find((i) => i.id === form.serviceId);
  if (!s) return "Không tìm thấy thông tin";

  // Nếu BE có trả về tên (Trường hợp 1 hoặc BE đã viết DTO)
  if (s.feedbackFormName) return s.feedbackFormName;
  if (s.feedbackForm && s.feedbackForm.name) return s.feedbackForm.name;

  // Nếu BE chỉ trả về ID (Trường hợp 2)
  if (s.feedbackFormId) return `Feedback (Mã ID: ${s.feedbackFormId})`;
  if (s.feedbackFormName) return s.feedbackFormName;
  return "Form Đánh giá Mặc định của Gói";
});
</script>

<style scoped>
.custom-inherit-font {
  font-family: inherit !important;
}
.shadow-indigo-glow {
  box-shadow: 0 4px 14px rgba(99, 102, 241, 0.4);
}
.shadow-emerald-glow {
  box-shadow: 0 4px 14px rgba(16, 185, 129, 0.4);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background-color: transparent;
}

/* 🌟 FIX SĨ SỐ TỐI ĐA TRONG SCOPED (CHUẨN 100%) */
:deep(.premium-input-number-large.el-input-number) {
  width: 100% !important;
}
:deep(.premium-input-number-large .el-input-number__increase),
:deep(.premium-input-number-large .el-input-number__decrease) {
  width: 45px !important;
  background: #f8fafc !important;
  border: none !important;
}
/* Tắt padding của wrapper, đẩy padding thẳng vào lõi input */
:deep(.premium-input-number-large .el-input__wrapper) {
  padding: 0 !important; 
}
:deep(.premium-input-number-large .el-input__inner) {
  padding-left: 55px !important; 
  padding-right: 55px !important;
  font-size: 16px !important;
  font-weight: 900 !important;
  color: #1e293b !important;
}

/* Custom Tabs Premium */
.premium-tabs-wrapper {
  overflow: hidden;
}
:deep(.premium-tabs.el-tabs--border-card) {
  border: none !important;
  background: transparent;
}
:deep(.premium-tabs .el-tabs__header) {
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  border-radius: 20px 20px 0 0;
}
:deep(.premium-tabs .el-tabs__item) {
  border: none !important;
  color: #64748b;
  font-weight: 700;
  font-family: inherit !important;
  height: 50px;
  line-height: 50px;
  padding: 0 24px !important;
  transition: all 0.3s;
  margin-top: 4px;
  border-radius: 12px 12px 0 0;
}
:deep(.premium-tabs .el-tabs__item.is-active) {
  color: #4f46e5;
  background-color: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.02);
}
:deep(.premium-tabs .el-tabs__content) {
  padding: 0;
  display: flex;
  flex-direction: column;
  flex: 1;
  height: 100%;
}
.hide-tab-headers :deep(.el-tabs__header) {
  display: none;
}

/* Premium Drawer & Timeline */
:deep(.premium-drawer .el-drawer__header) {
  padding: 24px;
  margin-bottom: 0;
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  border-bottom: 1px solid #f1f5f9;
  font-family: inherit !important;
}
:deep(.premium-timeline .el-timeline-item__timestamp) {
  font-weight: 700;
  color: #64748b;
  font-size: 0.8rem;
}
:deep(.premium-dialog .el-dialog__header) {
  font-family: inherit !important;
  font-weight: 800;
  font-size: 1.2rem;
}
</style>

<style>
.el-select-dropdown__item {
  height: auto !important;
  line-height: 1.6 !important;
  padding-top: 10px !important;
  padding-bottom: 10px !important;
  white-space: normal !important; 
}
</style>
