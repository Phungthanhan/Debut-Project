<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from "vue";
import { ElDialog, ElMessage, ElSelect, ElOption } from "element-plus";
import WorkshopService from '@/modules/workshop_management/services/workshop.service';
import {
  Edit,
  Plus,
  User,
  GraduationCap,
  FileText,
  AlignLeft,
  Headset,
  ClipboardList,
} from "lucide-vue-next";

import {
  UserService,
  type UserShortInfo,
} from "@/modules/profiles_roles/services/user.service";
import {
  useCoachingStore,
  type CoachingSession,
  CoachingStatus,
} from "@/modules/class_service_management/stores/coaching.store";
import axios from "axios";

const store = useCoachingStore();
const props = defineProps<{
  modelValue: boolean;
  sessionData?: CoachingSession;
}>();
const emit = defineEmits<{
  (e: "update:modelValue", val: boolean): void;
  (e: "success"): void;
}>();

const students = ref<UserShortInfo[]>([]);
const instructors = ref<UserShortInfo[]>([]);
const operators = ref<UserShortInfo[]>([]);
const feedbackForms = ref<any[]>([]);
const isEdit = ref(false);
const loading = ref(false);
const loadingStudents = ref(false);
const form = reactive<
  CoachingSession & { operatorId?: number; feedbackFormId?: number | null }
>({
  id: undefined,
  title: "",
  description: "",
  studentId: undefined as any,
  instructorId: undefined as any,
  operatorId: undefined,
  feedbackFormId: null,
  status: CoachingStatus.DRAFT,
});

const formRef = ref();

const rules = reactive({
  title: [
    {
      required: true,
      message: "Vui lòng nhập tiêu đề coaching!",
      trigger: "blur",
    },
    { min: 3, message: "Tiêu đề phải có ít nhất 3 ký tự!", trigger: "blur" },
    {
      max: 150,
      message: "Tiêu đề không được vượt quá 150 ký tự!",
      trigger: "blur",
    },
    {
      pattern: /^[\p{L}0-9\s]+$/u,
      message: "Tiêu đề không được chứa ký tự đặc biệt!",
      trigger: "blur",
    },
  ],
  description: [
    {
      max: 1000,
      message: "Mô tả không được vượt quá 1000 ký tự!",
      trigger: "blur",
    },
    {
      pattern: /^[^<>]*$/,
      message: "Mô tả không được chứa ký tự < hoặc >",
      trigger: "blur",
    },
  ],
  studentId: [
    { required: true, message: "Vui lòng chọn Học viên", trigger: "change" },
  ],
  instructorId: [
    { required: true, message: "Vui lòng chọn Giảng viên", trigger: "change" },
  ],
  operatorId: [
    { required: true, message: "Vui lòng chọn trợ giảng hỗ trợ", trigger: "change" },
  ],
  feedbackFormId: [
    { required: true, message: "Vui lòng chọn form đánh giá", trigger: "change" },
  ],
});

const loadingInstructors = ref(false);
const loadingOperators = ref(false);

// Hàm format nhãn hiển thị thông minh
const formatUserLabel = (user: any) => {
  if (!user) return '';
  if (!user.fullName || user.fullName === user.email || user.fullName === 'Chưa có tên') {
    return user.email;
  }
  return `${user.fullName} (${user.email})`;
};

// Hàm tìm Giảng viên từ xa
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

// Hàm tìm Trợ giảng từ xa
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

const remoteSearchStudents = async (query: string) => {
  if (query && query.trim().length >= 2) {
    loadingStudents.value = true;
    try {
      const res: any = await UserService.searchStudents(query.trim());
      students.value = res?.data?.result || res?.result || [];
    } catch (e) {
      console.error("Lỗi tìm học viên:", e);
    } finally {
      loadingStudents.value = false;
    }
  } else {
    students.value = [];
  }
};

onMounted(async () => {
  try {
    try {
      const token =
        localStorage.getItem("accessToken") || localStorage.getItem("token");
      const resF = await axios.get(
        "http://localhost:8080/api/v1/admin/feedback-forms",
        {
          headers: { Authorization: `Bearer ${token}` },
          params: { size: 100, appliesTo: "COACHING_1_1" },
        },
      );
      if (resF.data && resF.data.result && resF.data.result.content) {
        feedbackForms.value = resF.data.result.content;
      }
    } catch (e) {}
  } catch (error) {}
});

watch(() => props.modelValue,
  (val) => {
    if (val) {
      if (props.sessionData) {
        isEdit.value = true;
        Object.assign(form, props.sessionData);
        if (form.instructorId) {
          instructors.value = [{
            id: form.instructorId,
            fullName: (props.sessionData as any).instructorName || 'Giảng viên đã chọn',
            email: (props.sessionData as any).instructorEmail || ''
          }];
        }
        if (form.operatorId) {
          operators.value = [{
            id: form.operatorId,
            fullName: (props.sessionData as any).operatorName || 'Trợ giảng đã chọn',
            email: (props.sessionData as any).operatorEmail || ''
          }];
        }
        if (form.studentId) {
          students.value = [{
            id: form.studentId,
            fullName: (props.sessionData as any).studentName || 'Học viên đã chọn',
            email: (props.sessionData as any).studentEmail || ''
          }];
        }
      }else {
        isEdit.value = false;
        Object.assign(form, {
          id: undefined,
          title: "",
          description: "",
          studentId: undefined,
          instructorId: undefined,
          operatorId: undefined,
          feedbackFormId: null,
          status: CoachingStatus.DRAFT,
        });
        instructors.value = [];
        operators.value = [];
        students.value = [];
      }
      if (formRef.value) formRef.value.clearValidate();
    }
  },
);

const handleClose = () => {
  if (!loading.value) emit("update:modelValue", false);
};

const handleSubmit = async () => {
  if (!formRef.value) return;
  const isDuplicate = store.sessions?.some((s: any) => 
      s.title.trim().toLowerCase() === form.title.trim().toLowerCase() && 
      s.id !== form.id
  );
  if (isDuplicate) {
      return ElMessage.warning("Tiêu đề Coaching này đã tồn tại!");
  }
  if (form.studentId === form.instructorId)
    return ElMessage.warning(
      "Học viên và Giảng viên không được là cùng một người!",
    );
  if (
    form.operatorId &&
    (form.operatorId === form.studentId ||
      form.operatorId === form.instructorId)
  )
    return ElMessage.warning(
      "Trợ giảng không được trùng với Học viên hoặc Giảng viên!",
    );

  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true;
      let success = false;
      try {
        if (isEdit.value && form.id) {
          success = await store.updateSession(form.id, form);
        } else {
          success = await store.createSession(form);
        }
        if (success) {
          emit("success");
          emit("update:modelValue", false);
        }
      } finally {
        loading.value = false;
      }
    }
  });
};

const dialogTitle = computed(() =>
  isEdit.value ? "Cập nhật thông tin" : "Tạo phiên Coaching mới",
);

const isFullyLocked = computed(() => {
  if (!isEdit.value || !props.sessionData) return false;
    const hasSchedule = !!props.sessionData.startTime || props.sessionData.status !== CoachingStatus.DRAFT;
  const isPaid = props.sessionData.isPaid === true;
  
  return hasSchedule && isPaid;
});

// Sửa lại biến này để chỉ khóa khi trạng thái không còn là DRAFT (Nháp)
const isOperatorLocked = computed(() => {
  if (!isEdit.value || !props.sessionData) return false;
  // Khóa nếu trạng thái là Đã chốt, Đang mở, Đang học, hoặc Đã hoàn thành
  return ['CONFIRMED', 'IN_PROGRESS', 'COMPLETED'].includes(props.sessionData.status as string);
});
</script>

<template>
  <ElDialog
    :model-value="modelValue"
    @update:model-value="handleClose"
    width="650px"
    append-to-body
    :close-on-click-modal="false"
    class="coaching-form-modal"
  >
    <template #header>
      <div class="flex items-center gap-2.5 text-lg font-bold text-gray-800">
        <div
          class="p-2 rounded-lg"
          :class="
            isEdit
              ? 'bg-blue-100 text-blue-600'
              : 'bg-emerald-100 text-emerald-600'
          "
        >
          <Edit v-if="isEdit" class="w-5 h-5" />
          <Plus v-else class="w-5 h-5" />
        </div>
        <span>{{ dialogTitle }}</span>
      </div>
    </template>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      class="py-1 space-y-5"
      v-loading="loading"
    >
      <!-- Tiêu đề -->
      <el-form-item prop="title" class="!mb-0">
        <template #label>
          <div class="flex items-center gap-1.5 mb-0.5">
            <FileText class="w-4 h-4 text-gray-400 shrink-0" />
            <span class="text-sm font-semibold text-gray-700"
              >Tiêu đề coaching</span
            >
            <span class="text-red-500 font-bold text-sm leading-none">*</span>
          </div>
        </template>
        <el-input
          v-model="form.title"
          placeholder="VD: Coaching Java Spring Boot - Buổi 1"
          size="large"
          maxlength="150"
          show-word-limit
        />
      </el-form-item>

      <!-- Nhóm: Học viên / Giảng viên / Trợ giảng -->
      <div class="p-4 bg-gray-50 rounded-xl border border-gray-100 space-y-4">
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <!-- Học viên (bắt buộc) -->
          <el-form-item prop="studentId" class="!mb-0">
            <template #label>
              <div class="flex items-center gap-1.5 mb-0.5">
                <User class="w-4 h-4 text-blue-500 shrink-0" />
                <span class="text-sm font-semibold text-gray-700">Học viên</span>
                <span class="text-red-500 font-bold text-sm leading-none">*</span>
              </div>
            </template>
            <ElSelect
              v-model="form.studentId"
              placeholder="Gõ email hoặc tên để tìm..."
              filterable
              remote
              :remote-method="remoteSearchStudents"
              :loading="loadingStudents"
              clearable
              class="w-full"
              size="large"
              :disabled="isEdit" 
            >
              <ElOption
                v-for="item in students"
                :key="item.id"
                :label="formatUserLabel(item)"
                :value="item.id"
              />
            </ElSelect>
            <p v-if="isEdit" class="text-[11px] text-gray-400 mt-1 italic leading-tight">
              Không thể thay đổi Học viên sau khi tạo.
            </p>
          </el-form-item>

          <!-- Giảng viên (bắt buộc) -->
          <el-form-item prop="instructorId" class="!mb-0">
            <template #label>
              <div class="flex items-center gap-1.5 mb-0.5">
                <GraduationCap class="w-4 h-4 text-indigo-500 shrink-0" />
                <span class="text-sm font-semibold text-gray-700">Giảng viên</span>
                <span class="text-red-500 font-bold text-sm leading-none">*</span>
              </div>
            </template>
            <ElSelect
              v-model="form.instructorId"
              placeholder="Gõ email hoặc tên để tìm..."
              filterable
              remote
              :remote-method="remoteSearchInstructors"
              :loading="loadingInstructors"
              clearable
              class="w-full"
              size="large"
              :disabled="isFullyLocked"
            >
              <ElOption
                v-for="item in instructors"
                :key="item.id"
                :label="formatUserLabel(item)"
                :value="item.id"
              />
            </ElSelect>
            <p v-if="isFullyLocked" class="text-[11px] text-red-500 mt-1 italic leading-tight">
              Đã xếp lịch & thanh toán, không thể thay đổi GV.
            </p>
          </el-form-item>

          <!-- Trợ giảng (tuỳ chọn) -->
          <el-form-item prop="operatorId" class="!mb-0">
            <template #label>
              <div class="flex items-center gap-1.5 mb-0.5">
                <Headset class="w-4 h-4 text-orange-500 shrink-0" />
                <span class="text-sm font-semibold text-gray-700">Trợ giảng</span>
                <span class="text-red-500 font-bold text-sm leading-none">*</span>
              </div>
            </template>
            <ElSelect
              v-model="form.operatorId"
              placeholder="Gõ email hoặc tên để tìm..."
              filterable
              remote
              :remote-method="remoteSearchOperators"
              :loading="loadingOperators"
              clearable
              class="w-full"
              size="large"
              :disabled="isOperatorLocked"
            >
              <ElOption
                v-for="item in operators"
                :key="item.id"
                :label="formatUserLabel(item)"
                :value="item.id"
              />
            </ElSelect>
            <p v-if="isOperatorLocked" class="text-[11px] text-red-500 mt-1 italic leading-tight">
              Lớp đã duyệt/đang học, không thể đổi TG.
            </p>
            <p v-else-if="isFullyLocked" class="text-[11px] text-red-500 mt-1 italic leading-tight">
              Lớp đã khóa, không thể đổi TG.
            </p>
          </el-form-item>
        </div>

        <p class="text-xs text-gray-400 flex items-center gap-1.5">
          <svg
            class="w-3.5 h-3.5 text-gray-300 shrink-0"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
            />
          </svg>
          Học viên và Giảng viên không được là cùng một người
        </p>
      </div>

      <!-- Form đánh giá -->
      <div class="p-4 bg-teal-50/50 rounded-xl border border-teal-100">
        <el-form-item prop="feedbackFormId" class="!mb-0">
        <div class="flex items-center gap-1.5 mb-2">
          <ClipboardList class="w-4 h-4 text-teal-600 shrink-0" />
          <span class="text-sm font-semibold text-gray-700"
            >Form đánh giá (Feedback)</span
          >
          <span class="text-red-500 font-bold text-sm leading-none">*</span>
        </div>
        <ElSelect
          v-model="form.feedbackFormId"
          placeholder="Chọn form đánh giá cho phiên Coaching này..."
          filterable
          clearable
          class="w-full"
          size="large"
        >
          <ElOption
            v-for="item in feedbackForms"
            :key="item.id"
            :label="item.name || item.title"
            :value="item.id"
          />
        </ElSelect>
        </el-form-item>
        <p class="text-xs text-gray-400 mt-1.5">
          Học viên sẽ làm form này sau khi phiên Coaching chuyển sang trạng thái Hoàn thành.
        </p>
      </div>

      <!-- Ghi chú / Mô tả -->
      <el-form-item prop="description" class="!mb-0">
        <template #label>
          <div class="flex items-center gap-1.5 mb-0.5">
            <AlignLeft class="w-4 h-4 text-gray-400 shrink-0" />
            <span class="text-sm font-semibold text-gray-700"
              >Ghi chú / Mô tả</span
            >
            <span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
          </div>
        </template>
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="Nhập nội dung chi tiết hoặc yêu cầu đặc biệt..."
          maxlength="1000"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="flex justify-end gap-2.5 pt-2">
        <button
          @click="handleClose"
          :disabled="loading"
          class="px-5 py-2 rounded-lg text-sm font-semibold text-gray-600 bg-white border border-gray-200 hover:bg-gray-50 transition disabled:opacity-50"
        >
          Hủy bỏ
        </button>
        <button
          v-if="!isEdit"
          v-permission="'COACHING_CREATE'"
          @click="handleSubmit"
          :disabled="loading"
          class="px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 shadow-md shadow-blue-100 transition disabled:opacity-50 flex items-center gap-2"
        >
          <Plus class="w-4 h-4 shrink-0" />
          Tạo mới
        </button>
        <button
          v-if="isEdit"
          v-permission="'COACHING_UPDATE'"
          @click="handleSubmit"
          :disabled="loading"
          class="px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 shadow-md shadow-blue-100 transition disabled:opacity-50 flex items-center gap-2"
        >
          <Edit class="w-4 h-4 shrink-0" />
          Lưu thay đổi
        </button>
      </div>
    </template>
  </ElDialog>
</template>

<style scoped>
:deep(.coaching-form-modal .el-dialog) {
  @apply rounded-2xl overflow-hidden;
}
:deep(.el-dialog__header) {
  @apply py-5 px-6 border-b border-gray-100 bg-white;
  margin-right: 0 !important;
}
:deep(.el-dialog__body) {
  @apply p-6 bg-white;
}
:deep(.el-dialog__footer) {
  @apply py-4 px-6 border-t border-gray-100 bg-gray-50/50;
}

/* Label element-plus không có required asterisk mặc định — tắt đi để dùng asterisk tự làm */
:deep(.el-form-item__label::after) {
  display: none !important;
}
:deep(.el-form-item__label::before) {
  display: none !important;
}
</style>
