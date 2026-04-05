<script setup lang="ts">
import { ref, onMounted, h } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessageBox, ElTag, ElTooltip, ElButton, ElEmpty, ElMessage } from "element-plus";
import { ArrowLeft, Plus, Trash2, Edit } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue";
import FeedbackInfoCard from "./components/FeedbackInfoCard.vue";
import FeedbackQuestionModal from "./components/FeedbackQuestionModal.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import { useFeedbackFormStore } from "@/modules/class_service_management/stores/feedbackForm.store";
import { storeToRefs } from "pinia";
import type { FeedbackQuestion, FeedbackForm } from "../../services/feedback.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const formId = Number(route.params.id);
const store = useFeedbackFormStore();
const { currentForm: formDetail, instructorQuestion, customQuestions, loading } = storeToRefs(store);
const showQModal = ref(false);
const editingQuestion = ref<FeedbackQuestion | null>(null);

const checkFormUsageWarning = async (actionName: string) => {
  try {
    await ElMessageBox.confirm(
      `CẢNH BÁO: Nếu Form này đã được gán cho lớp học và có học viên đánh giá, việc ${actionName} sẽ làm SAI LỆCH lịch sử dữ liệu của học viên cũ.<br><br>
      Khuyến nghị: Thay vì sửa, hãy <b>Tạo bản sao (Clone)</b> Form này thành một Version mới. Bạn vẫn muốn tiếp tục ghi đè?`, 
      "Nguy cơ sai lệch dữ liệu", 
      { 
        type: 'error', 
        dangerouslyUseHTMLString: true,
        confirmButtonText: 'Vẫn ghi đè', 
        cancelButtonText: 'Hủy thao tác' 
      }
    );
    return true; // Admin chấp nhận rủi ro
  } catch {
    return false; // Admin bấm Hủy
  }
};

// --- LOAD DATA ---
onMounted(() => {
  store.fetchFormFullDetail(formId);
});

// --- ACTIONS (Gọi qua Store) ---
const handleToggleInstructor = (turnOn: boolean) => {
  store.toggleInstructorQuestion(formId, turnOn);
};

const handleSaveInfo = async (newInfo: FeedbackForm) => {
  const success = await store.updateFormInfo(formId, newInfo);
  if (success) {
    router.push('/admin/feedback-forms');
  }
};

const handleDeleteQuestion = async (id: number) => {
  const isConfirmed = await checkFormUsageWarning('XÓA câu hỏi');
  if (!isConfirmed) return;
  
  await store.deleteQuestion(formId, id);
};

const handleSaveQuestion = async (q: FeedbackQuestion) => {
  const success = await store.saveQuestion(formId, q);
  if (success) showQModal.value = false;
};

const openAdd = () => { editingQuestion.value = null; showQModal.value = true; };
const openEdit = async (q: FeedbackQuestion) => {
  const isConfirmed = await checkFormUsageWarning('SỬA câu hỏi');
  if (!isConfirmed) return;

  editingQuestion.value = q; 
  showQModal.value = true; 
};

// Thêm hàm Nhân bản (Clone)
const handleCloneForm = async () => {
  try {
    await ElMessageBox.confirm(
      "Tạo một bản sao mới của Form này (Bao gồm toàn bộ câu hỏi)?", 
      "Nhân bản Form", 
      { type: 'info', confirmButtonText: 'Tạo bản sao', cancelButtonText: 'Hủy' }
    );
    
    // Gọi API BE (Bạn nhớ thêm hàm cloneForm vào file feedback.service.ts nhé)
    const res = await store.cloneForm(formId); 
    
    if (res) {
       ElMessage.success("Đã tạo bản sao! Đang chuyển hướng sang Form mới...");
       // Chuyển hướng Admin sang trang chỉnh sửa của Form mới vừa tạo
       router.push(`/admin/feedback-forms/${res.id}`);
    }
  } catch { 
    // Admin bấm hủy, không làm gì cả
  }
};

// --- CONFIG BẢNG CÂU HỎI ---
const questionColumns = [
  {
    key: 'content',
    label: 'Nội dung câu hỏi',
    minWidth: '300px',
    render: (val: string) => h('div', { class: 'font-bold text-gray-800' }, val)
  },
  {
    key: 'questionType',
    label: 'Loại',
    width: '50px',
    align: 'center',
    render: (val: string) => {
      const map: any = { 'rating': 'Đánh giá', 'text': 'Văn bản', 'multiple_choice': 'Trắc nghiệm', 'checkbox': 'Hộp kiểm' };
      return h(ElTag, { type: 'info', effect: 'plain' }, () => map[val] || val);
    }
  },
  { key: 'orderIndex', label: 'Thứ\u00A0tự', width: '100px', align: 'center' },
  {
    key: 'isRequired',
    label: 'Bắt buộc',
    width: '100px',
    align: 'center',
    render: (_: any, row: any) => {
      const val = row.obligatory ?? row.isRequired ?? row.is_required;
      const isReq = (val === true || val === 'true' || val === 1 || val === '1');

      return h('div', {}, [
        isReq
          ? h(ElTag, { type: 'danger', size: 'small', effect: 'light' }, () => 'Bắt buộc')
          : h(ElTag, { type: 'info', size: 'small', effect: 'plain' }, () => 'Tùy chọn')
      ]);
    }
  },
  {
    key: 'actions', label: '', width: '100px', align: 'center', fixed: 'right',
    render: (_: any, row: any) => {
      const btns = [];
      
      // 🛠️ CHECK QUYỀN UPDATE ĐỂ HIỆN NÚT SỬA
      if (authStore.hasPermission('FEEDBACK_FORM_UPDATE')) {
        btns.push(
          h(ElTooltip, { content: 'Sửa', placement: 'top', effect: 'dark' }, {
            default: () => h(ElButton, { size: 'small', circle: true, plain: true, type: 'primary', onClick: () => openEdit(row) }, { default: () => h(Edit, { size: 14 }) })
          })
        );
      }
      
      // 🛠️ CHECK QUYỀN DELETE ĐỂ HIỆN NÚT XÓA
      if (authStore.hasPermission('FEEDBACK_FORM_DELETE')) {
        btns.push(
          h(ElTooltip, { content: 'Xóa', placement: 'top', effect: 'dark' }, {
            default: () => h(ElButton, { size: 'small', circle: true, plain: true, type: 'danger', onClick: () => handleDeleteQuestion(row.id!) }, { default: () => h(Trash2, { size: 14 }) })
          })
        );
      }

      return h('div', { class: 'flex justify-center gap-2' }, btns);
    }
  }
];
</script>
<template>
  <div class="page bg-gray-50 min-h-screen pb-10">
    <div class="container mx-auto py-6 px-4">
      <div class="flex items-center gap-4 mb-6">
        <button @click="router.push('/admin/feedback-forms')"
          class="w-10 h-10 rounded-full bg-white border border-gray-200 flex items-center justify-center text-gray-500 hover:text-blue-600 hover:border-blue-300 transition-all shadow-sm">
          <ArrowLeft class="w-5 h-5" />
        </button>
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Chi tiết Mẫu Đánh Giá</h1>
          <p class="text-sm text-gray-500">Cấu hình câu hỏi và thông tin chung</p>
        </div>
      </div>

      <div v-loading="loading">
        <div v-if="formDetail" class="grid grid-cols-1 lg:grid-cols-12 gap-6">

          <div class="lg:col-span-4 space-y-6">

            <FeedbackInfoCard v-model="formDetail" @save="() => handleSaveInfo(formDetail!)" />

            <div class="bg-white p-5 rounded-xl shadow-sm border border-gray-200 space-y-4">
              <h3 class="font-bold text-gray-800 text-sm uppercase tracking-wider border-b pb-2 mb-2">
                Cấu hình hệ thống
              </h3>

              <div class="p-3 bg-gray-50 rounded-lg border border-gray-200 flex justify-between items-center opacity-75">
                <span class="text-sm font-medium text-gray-700">1. Đánh giá chung lớp học</span>
                <ElTag type="info" size="small">Mặc định</ElTag>
              </div>

              <div class="p-3 rounded-lg border flex justify-between items-center transition-colors"
                :class="instructorQuestion ? 'bg-indigo-50 border-indigo-200' : 'bg-white border-gray-200'">
                
                <div class="flex flex-col">
                  <span class="text-sm font-medium" :class="instructorQuestion ? 'text-indigo-900' : 'text-gray-500'">
                    {{ formDetail.appliesTo === 'GROUP_COACHING' ? '2. Đánh giá động các Mentor trong Lộ trình' : '2. Đánh giá giảng viên' }}
                  </span>
                  <span v-if="formDetail.appliesTo === 'GROUP_COACHING'" 
                        class="text-[10px] mt-0.5" 
                        :class="instructorQuestion ? 'text-indigo-600/70' : 'text-gray-400'">
                    Hệ thống sẽ tự động tìm các Mentor đã dạy học viên này để hỏi.
                  </span>
                </div>

                <div class="flex items-center gap-2">
                  <span class="text-xs font-bold" :class="instructorQuestion ? 'text-indigo-600' : 'text-gray-400'">
                    {{ instructorQuestion ? 'Đang bật' : 'Đang tắt' }}
                  </span>
                  <div v-permission="'FEEDBACK_FORM_UPDATE'">
                    <BaseSwitch :model-value="!!instructorQuestion" @update:model-value="handleToggleInstructor" size="sm" />
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="lg:col-span-8 space-y-4">
            
            <div class="flex justify-between items-center bg-white p-4 rounded-xl border border-gray-200 shadow-sm">
              <h2 class="text-lg font-bold text-gray-800 flex items-center gap-2">
                Danh sách câu hỏi
                <span class="bg-blue-100 text-blue-700 text-xs px-2 py-0.5 rounded-full">{{ customQuestions.length }}</span>
              </h2>
              <div class="flex gap-2">
                <BaseButton 
                  v-permission="'FEEDBACK_FORM_CREATE'"
                  variant="outline" @click="handleCloneForm" class="!rounded-full !px-5">
                  Tạo bản sao (Version mới)
                </BaseButton>

                <BaseButton 
                  v-permission="'FEEDBACK_FORM_UPDATE'"
                  variant="primary" @click="openAdd" class="!rounded-full !px-5 shadow-lg shadow-blue-500/20">
                  <Plus class="w-4 h-4 mr-1" /> Thêm câu hỏi
                </BaseButton>
              </div>
            </div>

            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
              <DataTable v-if="customQuestions.length > 0" :data="customQuestions" :columns="questionColumns" />
              <ElEmpty v-else description="Chưa có câu hỏi tùy chỉnh nào" />
            </div>

          </div>
          </div>

        <ElEmpty v-if="!loading && !formDetail" description="Không tìm thấy thông tin Form" />
      </div>
    </div>

    <FeedbackQuestionModal v-model="showQModal" :edit-data="editingQuestion"
      :next-order-index="customQuestions.length + 1" @submit="handleSaveQuestion" />
  </div>
</template>