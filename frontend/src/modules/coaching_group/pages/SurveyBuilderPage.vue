<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="max-w-5xl mx-auto pb-24">
      <div class="mb-6 flex justify-between items-end">
        <div>
          <h1 class="text-2xl font-bold text-gray-800">Soạn Bài Khảo Sát (Survey Builder) 📝</h1>
          <p class="text-gray-500 text-sm mt-1">Thiết kế câu hỏi, đáp án và cấu hình luôn luật rẽ nhánh (Tag) trong 1 màn hình.</p>
        </div>
      </div>

      <el-form label-position="top">
        <el-card shadow="never" class="rounded-xl border-gray-200 mb-6">
          <h3 class="font-bold text-gray-800 mb-4 border-b pb-2">Thông tin bài Khảo sát</h3>
          <el-form-item label="Tiêu đề khảo sát" required>
            <el-input v-model="survey.title" placeholder="VD: Bài test phân loại tính cách DISC..." size="large" />
          </el-form-item>
          <el-form-item label="Mô tả / Hướng dẫn">
            <el-input v-model="survey.description" type="textarea" :rows="2" placeholder="Nhập hướng dẫn cho học sinh làm bài..." />
          </el-form-item>
        </el-card>

        <div v-for="(question, qIndex) in survey.questions" :key="qIndex" class="mb-6 relative">
          <el-card shadow="hover" class="rounded-xl border-indigo-100 overflow-visible relative">
            
            <el-button type="danger" circle class="absolute -top-3 -right-3 z-10 shadow-md" @click="removeQuestion(qIndex)">
              <el-icon><Delete /></el-icon>
            </el-button>

            <div class="flex gap-4 mb-4">
              <div class="bg-indigo-600 text-white w-8 h-8 rounded-full flex items-center justify-center font-bold flex-shrink-0">
                {{ qIndex + 1 }}
              </div>
              <div class="flex-1">
                <el-input v-model="question.questionText" placeholder="Nhập nội dung câu hỏi..." size="large" />
              </div>
            </div>

            <div class="pl-12 space-y-3">
              <div class="text-xs font-bold text-gray-500 mb-2 uppercase tracking-wider">Các đáp án lựa chọn:</div>
              
              <div v-for="(option, oIndex) in question.options" :key="oIndex" class="flex items-center gap-3 bg-gray-50 p-2 rounded-lg border border-gray-200">
                
                <el-icon class="text-gray-400 cursor-move"><Grid /></el-icon>
                
                <el-input v-model="option.id" placeholder="Mã (VD: A, B..)" class="w-32 font-bold" />
                
                <el-input v-model="option.content" placeholder="Nội dung đáp án..." class="flex-1" />
                
                <div class="text-gray-400 hidden md:block"><el-icon><ArrowRightBold /></el-icon></div>

                <el-select v-model="option.assignTagId" filterable clearable placeholder="Gán Thẻ (Nếu có)" class="w-48" :loading="loadingTags">
                  <el-option 
                    v-for="tag in availableTags" 
                    :key="tag.id" 
                    :label="tag.tagName" 
                    :value="tag.id" 
                  >
                    <span style="float: left">{{ tag.tagName }}</span>
                    <span style="float: right; color: #8492a6; font-size: 13px">{{ tag.tagKey }}</span>
                  </el-option>
                </el-select>

                <el-button type="danger" link @click="removeOption(qIndex, oIndex)"><el-icon><Close /></el-icon></el-button>
              </div>

              <el-button type="primary" plain size="small" class="mt-3" @click="addOption(qIndex)">
                <el-icon class="mr-1"><Plus /></el-icon> Thêm đáp án
              </el-button>
            </div>

          </el-card>
        </div>

        <div class="text-center py-6 border-2 border-dashed border-gray-300 rounded-xl mb-8 hover:bg-gray-50 hover:border-indigo-400 cursor-pointer transition-all" @click="addQuestion">
          <el-icon class="text-3xl text-gray-400 mb-2"><CirclePlusFilled /></el-icon>
          <div class="font-bold text-gray-500">Thêm câu hỏi mới</div>
        </div>

        <div class="fixed bottom-0 left-0 right-0 bg-white border-t border-gray-200 p-4 shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.05)] z-50 flex justify-end gap-4 pr-10">
  <el-button size="large" @click="$router.back()">Hủy bỏ</el-button>
  
  <el-button v-permission="'COACHING_SURVEY_MANAGE'" type="primary" size="large" class="w-48 font-bold" :loading="isSubmitting" @click="saveSurvey">
    <el-icon class="mr-2"><DocumentChecked /></el-icon> Xuất bản Khảo sát
  </el-button>
</div>

      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Plus, Delete, Close, Grid, ArrowRightBold, CirclePlusFilled, DocumentChecked } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import AdminService, { type TagResponse } from '../services/admin.service';
import { useAdminStore } from '../stores/admin.store';

const route = useRoute();
const router = useRouter();
const adminStore = useAdminStore();

// Lấy ID từ URL nếu đang ở chế độ Edit (Sửa)
const surveyId = Number(route.params.id) || null;

const isSubmitting = ref(false);
const loadingTags = ref(false);
const availableTags = ref<TagResponse[]>([]);

// Khởi tạo Data Model gốc
const survey = ref({
  title: '',
  description: '',
  questions: [
    {
      questionText: '',
      questionType: 'SINGLE_CHOICE', // Tạm mặc định là trắc nghiệm 1 đáp án
      orderIndex: 1,
      options: [
        { id: 'A', content: '', assignTagId: undefined }
      ]
    }
  ]
});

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
  if (!surveyId) return; // Nếu không có ID thì đang ở chế độ Tạo Mới
  
  try {
    const res = await AdminService.getSurveyDetail(surveyId);
    if (res.code === 1000 && res.result) {
      survey.value.title = res.result.title;
      survey.value.description = res.result.description || '';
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
    questionText: '',
    questionType: 'SINGLE_CHOICE',
    orderIndex: survey.value.questions.length + 1,
    options: [{ id: 'A', content: '', assignTagId: undefined }]
  });
};

const removeQuestion = (qIndex: number) => {
  survey.value.questions.splice(qIndex, 1);
};

const addOption = (qIndex: number) => {
  // Tự động sinh mã B, C, D... dựa trên độ dài mảng
  const nextChar = String.fromCharCode(65 + survey.value.questions[qIndex]!.options.length);
  survey.value.questions[qIndex]!.options.push({ 
    id: nextChar, 
    content: '', 
    assignTagId: undefined 
  });
};

const removeOption = (qIndex: number, oIndex: number) => {
  survey.value.questions[qIndex]!.options.splice(oIndex, 1);
};

// --- SUBMIT DỮ LIỆU ---
// --- SUBMIT DỮ LIỆU ---
const saveSurvey = async () => {
  if (!survey.value.title) return ElMessage.warning('Vui lòng nhập Tiêu đề khảo sát');
  if (survey.value.questions.length === 0) return ElMessage.warning('Phải có ít nhất 1 câu hỏi');

  isSubmitting.value = true;
  try {
    let success = false;
    
    // KIỂM TRA ĐIỀU KIỆN RẼ NHÁNH: Tạo mới hay Sửa?
    if (surveyId) {
      // Đã có ID trên URL -> Gọi API Sửa (Update)
      success = await adminStore.updateSurvey(surveyId, survey.value);
    } else {
      // Chưa có ID -> Gọi API Tạo mới (Create)
      success = await adminStore.createSurvey(survey.value);
    }
    
    if (success) {
      router.push('/admin/coaching-group/surveys'); // Đá về trang danh sách
    }
  } catch (e: any) {
    // Store đã handle error message
  } finally {
    isSubmitting.value = false;
  }
};

onMounted(() => {
  loadTags();
  loadSurveyDetail(); // Gọi API lấy chi tiết nếu đang chế độ Sửa
});
</script>