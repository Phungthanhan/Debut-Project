<script setup lang="ts">
import { ref, reactive, watch, onMounted, computed } from 'vue';
import { ElDialog, ElMessage, ElSelect, ElOption } from 'element-plus';
import { Edit, Plus, User, GraduationCap, FileText, AlignLeft, Headset, ClipboardList } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseTextarea from "@/shared/components/base/BaseTextarea.vue";
import { UserService, type UserShortInfo } from "@/modules/user/services/user.service";
import { useCoachingStore, type CoachingSession, CoachingStatus } from "@/modules/class_service_management/stores/coaching.store";
import axios from 'axios';

const store = useCoachingStore();
const props = defineProps<{ modelValue: boolean; sessionData?: CoachingSession; }>();
const emit = defineEmits<{ (e: 'update:modelValue', val: boolean): void; (e: 'success'): void; }>();

const students = ref<UserShortInfo[]>([]);
const instructors = ref<UserShortInfo[]>([]);
const operators = ref<UserShortInfo[]>([]);
const feedbackForms = ref<any[]>([]); 
const isEdit = ref(false);
const loading = ref(false);

const form = reactive<CoachingSession & { operatorId?: number, feedbackFormId?: number | null }>({
  id: undefined, 
  title: "", 
  description: "", 
  studentId: undefined as any, 
  instructorId: undefined as any, 
  operatorId: undefined, 
  feedbackFormId: null, 
  status: CoachingStatus.DRAFT
});

onMounted(async () => {
  try {
    try {
      const resS: any = await UserService.getByRole('STUDENT');
      students.value = (resS.data && resS.data.result && resS.data.result.content) 
                       ? resS.data.result.content 
                       : (resS.result && resS.result.content ? resS.result.content : (resS.result || []));
    } catch (e) { console.error("Lỗi lấy Student:", e); }

    try {
      const resI: any = await UserService.getByRole('INSTRUCTOR');
      instructors.value = (resI.data && resI.data.result && resI.data.result.content) 
                          ? resI.data.result.content 
                          : (resI.result && resI.result.content ? resI.result.content : (resI.result || []));
    } catch (e) { console.error("Lỗi lấy Instructor:", e); }

    try {
      const resO: any = await UserService.getAvailableOperators();
      operators.value = (resO.data && resO.data.result) ? resO.data.result : (resO.result || []);
      
      console.log("Danh sách Trợ giảng ở List:", operators.value); // Để kiểm tra Console
    } catch (e) { console.error("Lỗi lấy Operators:", e); }

    // 🔥 THÊM: Gọi API lấy danh sách Feedback Forms (Đã lọc cho Coaching)
    try {
      const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
      
      const resF = await axios.get('http://localhost:8080/api/v1/admin/feedback-forms', {
        headers: { Authorization: `Bearer ${token}` },
        params: { 
            size: 100,
            appliesTo: 'COACHING_1_1' // 🔥 THÊM DÒNG NÀY ĐỂ LỌC RIÊNG FORM COACHING
        } 
      });
      
      if (resF.data && resF.data.result && resF.data.result.content) {
          feedbackForms.value = resF.data.result.content;
      } else {
          feedbackForms.value = [];
      }
      
    } catch (e) {
      console.error("Lỗi lấy danh sách Form đánh giá:", e);
    }

  } catch (error) {
    console.error("Lỗi chung khi load users:", error);
  }
});

watch(() => props.modelValue, (val) => {
  if (val) {
    if (props.sessionData) { isEdit.value = true; Object.assign(form, props.sessionData); }
    else { isEdit.value = false; Object.assign(form, { id: undefined, title: "", description: "", studentId: undefined, instructorId: undefined, operatorId: undefined, status: CoachingStatus.DRAFT }); }
  }
});

const handleClose = () => { if (!loading.value) emit('update:modelValue', false); };

const handleSubmit = async () => {
  if (!form.title || form.title.trim() === "") {
    return ElMessage.warning("Vui lòng nhập tiêu đề coaching");
  }

  if (!form.studentId || !form.instructorId) {
    return ElMessage.warning("Vui lòng chọn Học viên và Giảng viên");
  }

  loading.value = true;
  let success = false;

  try {
    if (isEdit.value && form.id) {
      success = await store.updateSession(form.id, form);
    } else {
      success = await store.createSession(form);
    }

    if (success) {
      emit('success');
      emit('update:modelValue', false);
    }
  } finally {
    loading.value = false;
  }
};

const dialogTitle = computed(() => isEdit.value ? 'Cập nhật thông tin' : 'Tạo phiên Coaching mới');
</script>

<template>
  <ElDialog :model-value="modelValue" @update:model-value="handleClose" width="650px" append-to-body
    :close-on-click-modal="false" class="coaching-form-modal">
    <template #header>
      <div class="flex items-center gap-2.5 text-lg font-bold text-gray-800">
        <div class="p-2 rounded-lg" :class="isEdit ? 'bg-blue-100 text-blue-600' : 'bg-emerald-100 text-emerald-600'">
          <Edit v-if="isEdit" class="w-5 h-5" />
          <Plus v-else class="w-5 h-5" />
        </div>
        <span>{{ dialogTitle }}</span>
      </div>
    </template>

    <div class="py-2 space-y-6" v-loading="loading">

      <div class="space-y-1.5">
        <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5">
          <FileText class="w-4 h-4 text-gray-400" /> Tiêu đề coaching <span class="text-red-500">*</span>
        </label>
        <BaseInput v-model="form.title" placeholder="VD: Coaching Java Spring Boot - Buổi 1" class="!h-11" />
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-3 gap-4 p-4 bg-gray-50 rounded-xl border border-gray-100">
        <div class="flex flex-col gap-2">
          <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5">
            <User class="w-4 h-4 text-blue-500" /> Học viên <span class="text-red-500">*</span>
          </label>
          <ElSelect v-model="form.studentId" placeholder="Chọn HV..." filterable clearable class="w-full" size="large">
            <ElOption v-for="item in students" :key="item.id" :label="`${item.fullName || item.email}`"
              :value="item.id" />
          </ElSelect>
        </div>

        <div class="flex flex-col gap-2">
          <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5">
            <GraduationCap class="w-4 h-4 text-indigo-500" /> Giảng viên <span class="text-red-500">*</span>
          </label>
          <ElSelect v-model="form.instructorId" placeholder="Chọn GV..." filterable clearable class="w-full"
            size="large">
            <ElOption v-for="item in instructors" :key="item.id" :label="`${item.fullName || item.email}`"
              :value="item.id" />
          </ElSelect>
        </div>

        <div class="flex flex-col gap-2">
          <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5" title="Nhân viên hỗ trợ record">
            <Headset class="w-4 h-4 text-orange-500" /> Trợ giảng (Hỗ trợ)
          </label>
          <ElSelect v-model="form.operatorId" placeholder="Chọn người hỗ trợ..." filterable clearable class="w-full"
            size="large">
            <ElOption v-for="item in operators" :key="item.id" :label="`${item.fullName || item.email}`"
              :value="item.id" />
          </ElSelect>
        </div>
      </div>
      </div>

      <div class="p-4 bg-teal-50/50 rounded-xl border border-teal-100">
        <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5 mb-2">
          <ClipboardList class="w-4 h-4 text-teal-600" /> Form đánh giá (Feedback)
        </label>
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
        <p class="text-xs text-gray-500 mt-1.5">Học viên sẽ làm form này sau khi phiên Coaching chuyển sang trạng thái Hoàn thành.</p>
      </div>

      <div class="space-y-1.5">

      <div class="space-y-1.5">
        <label class="text-sm font-semibold text-gray-700 flex items-center gap-1.5">
          <AlignLeft class="w-4 h-4 text-gray-400" /> Ghi chú / Mô tả
        </label>
        <BaseTextarea v-model="form.description" :rows="4"
          placeholder="Nhập nội dung chi tiết hoặc yêu cầu đặc biệt..." />
      </div>

    </div>

    <template #footer>
      <div class="flex justify-end gap-3 pt-2">
        <BaseButton variant="outline" @click="handleClose" :disabled="loading" class="!px-6">Hủy bỏ</BaseButton>
        
        <BaseButton 
          v-if="!isEdit"
          v-permission="'COACHING_CREATE'"
          variant="default" @click="handleSubmit" :loading="loading"
          class="!px-6 !bg-blue-600 hover:!bg-blue-700 !text-white shadow-md shadow-blue-200">
          Tạo mới
        </BaseButton>

        <BaseButton 
          v-if="isEdit"
          v-permission="'COACHING_UPDATE'"
          variant="default" @click="handleSubmit" :loading="loading"
          class="!px-6 !bg-blue-600 hover:!bg-blue-700 !text-white shadow-md shadow-blue-200">
          Lưu thay đổi
        </BaseButton>
      </div>
    </template>
  </ElDialog>
</template>

<style scoped>
:deep(.coaching-form-modal) {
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
</style>