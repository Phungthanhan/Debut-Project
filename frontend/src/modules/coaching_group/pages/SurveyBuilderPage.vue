// frontend/src/modules/coaching_group/pages/SurveyBuilderPage.vue
<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="max-w-5xl mx-auto pb-24">
      <div class="mb-6 flex justify-between items-end">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Soạn Bài Khảo Sát (Survey Builder)</h1>
          <p class="text-gray-500 text-sm mt-1">Thiết kế câu hỏi, đáp án và cấu hình luật rẽ nhánh (Tag) trong 1 màn hình.</p>
        </div>
      </div>

      <el-form ref="formRef" :model="survey" :rules="rules" label-position="top" @submit.prevent>
        <el-card shadow="never" class="rounded-xl border-gray-200 mb-6">
          <h3 class="font-bold text-gray-800 mb-4 border-b pb-2">Thông tin bài Khảo sát</h3>
          
          <el-form-item label="Tiêu đề khảo sát" prop="title" class="mb-0">
            <el-input v-model="survey.title" placeholder="VD: Bài test phân loại tính cách DISC..." size="large" clearable />
          </el-form-item>
        </el-card>

        <div v-for="(question, qIndex) in survey.questions" :key="qIndex" class="mb-6 relative">
          <el-card shadow="hover" class="rounded-xl border-indigo-100 overflow-visible relative">
            
            <BaseButton variant="destructive" size="icon" class="absolute -top-3 -right-3 z-10 shadow-md rounded-full w-8 h-8" @click.prevent="removeQuestion(qIndex)">
              <el-icon><Delete /></el-icon>
            </BaseButton>

            <div class="flex gap-4 mb-4">
              <div class="bg-indigo-600 text-white w-8 h-8 rounded-full flex items-center justify-center font-bold flex-shrink-0">
                {{ qIndex + 1 }}
              </div>
              <div class="flex-1">
                <el-form-item :prop="`questions.${qIndex}.questionText`" :rules="questionRules" class="">
                  <el-input v-model="question.questionText" placeholder="Nhập nội dung câu hỏi..." size="large" clearable />
                </el-form-item>
              </div>
            </div>

            <div class="pl-12 space-y-3">
              <div class="text-xs font-bold text-gray-500 mb-2 uppercase tracking-wider">Các đáp án lựa chọn:</div>
              
              <div v-for="(option, oIndex) in question.options" :key="oIndex" class="flex items-start gap-3 bg-gray-50 p-2 rounded-lg border border-gray-200">
                <el-icon class="text-gray-400 cursor-move mt-3"><Grid /></el-icon>
                
                <el-form-item :prop="`questions.${qIndex}.options.${oIndex}.id`" :rules="optionIdRules" class="w-24">
                  <el-input v-model="option.id" placeholder="Mã (A,B)" class="font-bold text-center" />
                </el-form-item>
                
                <el-form-item :prop="`questions.${qIndex}.options.${oIndex}.content`" :rules="optionContentRules" class="flex-1">
                  <el-input v-model="option.content" placeholder="Nội dung đáp án..." clearable />
                </el-form-item>
                
                <div class="text-gray-400 hidden md:block mt-2"><el-icon><ArrowRightBold /></el-icon></div>

                <el-select v-model="option.assignTagId" filterable clearable placeholder="Gán Thẻ (Nếu có)" class="w-48 mt-1" :loading="loadingTags">
                  <el-option v-for="tag in availableTags" :key="tag.id" :label="tag.tagName" :value="tag.id">
                    <span style="float: left">{{ tag.tagName }}</span>
                    <span style="float: right; color: #8492a6; font-size: 13px">{{ tag.tagKey }}</span>
                  </el-option>
                </el-select>

                <BaseButton variant="ghost" class="text-rose-500 hover:text-rose-700 hover:bg-rose-50 mt-1" size="icon" @click.prevent="removeOption(qIndex, oIndex)">
                  <el-icon><Close /></el-icon>
                </BaseButton>
              </div>

              <BaseButton variant="secondary" size="sm" class="mt-3" @click.prevent="addOption(qIndex)">
                <el-icon class="mr-1"><Plus /></el-icon> Thêm đáp án
              </BaseButton>
            </div>

          </el-card>
        </div>

        <div class="text-center py-6 border-2 border-dashed border-gray-300 rounded-xl mb-8 hover:bg-gray-50 hover:border-indigo-400 cursor-pointer transition-all" @click="addQuestion">
          <el-icon class="text-3xl text-gray-400 mb-2"><CirclePlusFilled /></el-icon>
          <div class="font-bold text-gray-500">Thêm câu hỏi mới</div>
        </div>

        <div class="fixed bottom-0 left-0 right-0 bg-white border-t border-gray-200 p-4 shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.05)] z-50 flex justify-end gap-4 pr-10">
          <BaseButton variant="secondary" size="lg" @click.prevent="$router.back()">Hủy bỏ</BaseButton>
          <BaseButton v-permission="'COACHING_SURVEY_MANAGE'" variant="primary" size="lg" class="w-48 font-bold" :loading="isSubmitting" @click.prevent="saveSurvey">
            <el-icon class="mr-2"><DocumentChecked /></el-icon> Xuất bản Khảo sát
          </BaseButton>
        </div>

      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { Plus, Delete, Close, Grid, ArrowRightBold, CirclePlusFilled, DocumentChecked } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import AdminService, { type TagResponse } from '../services/admin.service';
import { useAdminStore } from '../stores/admin.store';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const route = useRoute();
const router = useRouter();
const adminStore = useAdminStore();

const surveyId = Number(route.params.id) || null;
const isSubmitting = ref(false);
const loadingTags = ref(false);
const availableTags = ref<TagResponse[]>([]);
const formRef = ref<FormInstance>();

// Đã xóa trường description
const survey = ref({
  title: '',
  questions: [
    {
      questionText: '',
      questionType: 'SINGLE_CHOICE', 
      orderIndex: 1,
      options: [ { id: 'A', content: '', assignTagId: undefined } ]
    }
  ]
});

// --- LUẬT VALIDATION CHỐNG XSS CHO FORM TỔNG ---
// Đã xóa check validate của description
const rules = reactive<FormRules>({
  title: [
    { required: true, message: 'Bắt buộc nhập tiêu đề', trigger: 'blur' },
    { min: 5, max: 200, message: 'Tiêu đề từ 5 - 200 ký tự', trigger: 'blur' },
    { pattern: /^[^<>]*$/, message: 'Không được chứa ký tự < hoặc >', trigger: 'blur' }
  ]
});

// --- LUẬT VALIDATION ĐỘNG CHO CÂU HỎI & ĐÁP ÁN ---
const questionRules = [
  { required: true, message: 'Không được để trống câu hỏi', trigger: 'blur' },
  { pattern: /^[^<>]*$/, message: 'Không chứa ký tự < >', trigger: 'blur' }
];

const optionIdRules = [
  { required: true, message: 'Bắt buộc', trigger: 'blur' },
  { pattern: /^[A-Za-z0-9]+$/, message: 'Chỉ nhập Chữ/Số', trigger: 'blur' }
];

const optionContentRules = [
  { required: true, message: 'Không được để trống', trigger: 'blur' },
  { pattern: /^[^<>]*$/, message: 'Không chứa < >', trigger: 'blur' }
];

// --- LOAD DATA TỪ API ---
const loadTags = async () => {
  loadingTags.value = true;
  try {
    const res = await AdminService.getAllTags();
    if (res.code === 1000) availableTags.value = res.result || [];
  } catch (e) {
    ElMessage.error('Lỗi tải danh sách Thẻ');
  } finally {
    loadingTags.value = false;
  }
};

const loadSurveyDetail = async () => {
  if (!surveyId) return; 
  try {
    const res = await AdminService.getSurveyDetail(surveyId);
    if (res.code === 1000 && res.result) {
      survey.value.title = res.result.title;
      // Không gán trường description nữa
      if (res.result.questions && res.result.questions.length > 0) {
        survey.value.questions = res.result.questions;
      }
    }
  } catch (e) {
    ElMessage.error('Không thể tải chi tiết khảo sát');
  }
};

// --- LOGIC THÊM/XÓA CÂU HỎI VÀ ĐÁP ÁN ---
const addQuestion = () => {
  survey.value.questions.push({
    questionText: '', questionType: 'SINGLE_CHOICE', orderIndex: survey.value.questions.length + 1,
    options: [{ id: 'A', content: '', assignTagId: undefined }]
  });
};

const removeQuestion = (qIndex: number) => { survey.value.questions.splice(qIndex, 1); };

const addOption = (qIndex: number) => {
  const options = survey.value.questions[qIndex]!.options;
  let nextChar = 'A';
  
  if (options.length > 0) {
    const lastOptionId = (options[options.length - 1]?.id ?? '').toUpperCase();
    if (lastOptionId.length === 1) {
      const charCode = lastOptionId.charCodeAt(0);
      if (charCode >= 65 && charCode < 90) { // Từ A đến Y
        nextChar = String.fromCharCode(charCode + 1);
      } else {
        nextChar = String.fromCharCode(65 + options.length);
      }
    } else {
      nextChar = String.fromCharCode(65 + options.length);
    }
  }
  options.push({ id: nextChar, content: '', assignTagId: undefined });
};

const removeOption = (qIndex: number, oIndex: number) => { survey.value.questions[qIndex]!.options.splice(oIndex, 1); };

// --- SUBMIT DỮ LIỆU CÓ VALIDATE ---
const saveSurvey = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('Vui lòng kiểm tra lại các trường bị lỗi màu đỏ!');
      return;
    }
    
    if (survey.value.questions.length === 0) {
      ElMessage.warning('Phải có ít nhất 1 câu hỏi');
      return;
    }

    isSubmitting.value = true;
    try {
      let success = false;
      if (surveyId) {
        success = await adminStore.updateSurvey(surveyId, survey.value);
      } else {
        success = await adminStore.createSurvey(survey.value);
      }
      
      if (success) {
        router.push('/admin/coaching-group/surveys'); 
      }
    } catch (e: any) {
      // Store đã handle error message
    } finally {
      isSubmitting.value = false;
    }
  });
};

onMounted(() => {
  loadTags();
  loadSurveyDetail(); 
});
</script>