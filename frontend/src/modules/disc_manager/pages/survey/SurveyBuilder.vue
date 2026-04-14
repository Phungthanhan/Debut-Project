<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Back, Plus, Delete, Setting, EditPen } from '@element-plus/icons-vue';
import DiscService from '../../services/disc.service';

const route = useRoute();
const router = useRouter();
const surveyId = Number(route.params.id);

const loading = ref(false);
const saving = ref(false);
const questions = ref<any[]>([]);

// ==========================================
// 1. VALIDATION SETUP (LỚP BẢO VỆ 1)
// ==========================================
const newFormRef = ref<FormInstance>();
const editFormRef = ref<FormInstance>();

const validateNotBlank = (rule: any, value: string, callback: any) => {
  if (!value || value.trim().length === 0) {
    callback(new Error('Vui lòng không để trống!'));
  } else {
    callback();
  }
};

const formRules = reactive<FormRules>({
  questionText: [{ validator: validateNotBlank, trigger: ['blur', 'change'] }]
});
const optionRules = reactive<FormRules>({
  // Rule áp dụng cho từng phần tử trong mảng chuỗi
  type: 'string', required: true, validator: validateNotBlank, trigger: ['blur', 'change']
});

const sanitizeInput = (val: string) => {
  if (!val) return '';
  return val.replace(/<[^>]*>?/gm, ''); // Chặn HTML
};

const handleNewQuestionInput = (val: string) => {
  newQuestion.questionText = sanitizeInput(val.replace(/^\s+/, ''));
};
const handleNewOptionInput = (val: string, idx: number) => {
  newQuestion.optionsJson[idx] = sanitizeInput(val.replace(/^\s+/, ''));
};
const handleEditQuestionInput = (val: string) => {
  editingQuestion.questionText = sanitizeInput(val.replace(/^\s+/, ''));
};
const handleEditOptionInput = (val: string, idx: number) => {
  editingQuestion.optionsJson[idx] = sanitizeInput(val.replace(/^\s+/, ''));
};

// ==========================================
// LOGIC THÊM MỚI (GIỮ NGUYÊN)
// ==========================================

const newQuestion = reactive({
  questionText: '',
  questionType: 'TEXT', 
  optionsJson: [''] 
});

const hasOptions = computed(() => {
  return newQuestion.questionType === 'SINGLE_CHOICE' || newQuestion.questionType === 'MULTIPLE_CHOICE';
});

const fetchQuestions = async () => {
  loading.value = true;
  try {
    const res = await DiscService.getSurveyQuestions(surveyId);
    if (res.code === 1000) {
      questions.value = res.result;
    }
  } catch (e) {
    ElMessage.error('Không tải được cấu trúc Form');
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  if (surveyId) fetchQuestions();
});

const addOptionInput = () => newQuestion.optionsJson.push('');
const removeOptionInput = (idx: number) => newQuestion.optionsJson.splice(idx, 1);

const handleAddQuestion = async () => {
  if (!newFormRef.value) return;

  // LỚP BẢO VỆ 2: Quét Form báo lỗi đỏ
  await newFormRef.value.validate(async (valid) => {
    if (valid) {
      let finalOptions: string[] = []; 
      if (hasOptions.value) {
        finalOptions = newQuestion.optionsJson.filter(opt => opt.trim() !== '');
        if (finalOptions.length < 2) {
          ElMessage.warning('Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án');
          return;
        }
      }

      try {
        await ElMessageBox.confirm('Bạn có chắc chắn muốn thêm câu hỏi này vào form?', 'Xác nhận thêm', {
          confirmButtonText: 'Thêm mới', cancelButtonText: 'Hủy', type: 'info'
        });
      } catch (cancel) { return; }

      saving.value = true;
      try {
        const payload = {
          questionText: newQuestion.questionText.trim(),
          questionType: newQuestion.questionType,
          orderIndex: questions.value.length + 1,
          optionsJson: hasOptions.value ? finalOptions : null
        };

        const res = await DiscService.addQuestionToSurvey(surveyId, payload);
        if (res.code === 1000) {
          ElMessage.success('Đã thêm câu hỏi');
          newQuestion.questionText = '';
          newQuestion.optionsJson = [''];
          // Xóa đỏ form sau khi thêm thành công
          newFormRef.value?.resetFields();
          fetchQuestions(); 
        }
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || 'Có lỗi xảy ra');
      } finally {
        saving.value = false;
      }
    } else {
      ElMessage.warning('Vui lòng điền đầy đủ nội dung câu hỏi!');
    }
  });
};

const handleDeleteExistingQuestion = (questionId: number) => {
  ElMessageBox.confirm('Bạn có chắc chắn muốn xóa câu hỏi này không?', 'Cảnh báo', {
      confirmButtonText: 'Đồng ý xóa', cancelButtonText: 'Hủy', type: 'warning',
  }).then(async () => {
    loading.value = true;
    try {
      const res = await DiscService.deleteSurveyQuestion(surveyId, questionId);
      if (res.code === 1000) {
        ElMessage.success('Đã xóa câu hỏi thành công');
        fetchQuestions(); 
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Không thể xóa câu hỏi');
    } finally { loading.value = false; }
  }).catch(() => {});
};

// ==========================================
// STATE & LOGIC SỬA CÂU HỎI (GIỮ NGUYÊN)
// ==========================================
const editDialogVisible = ref(false);
const updating = ref(false);
const editingQuestion = reactive({
  id: 0,
  questionText: '',
  questionType: 'TEXT',
  optionsJson: [''] as string[]
});

const editHasOptions = computed(() => {
  return editingQuestion.questionType === 'SINGLE_CHOICE' || editingQuestion.questionType === 'MULTIPLE_CHOICE';
});

const addEditOptionInput = () => editingQuestion.optionsJson.push('');
const removeEditOptionInput = (idx: number) => editingQuestion.optionsJson.splice(idx, 1);

const openEditDialog = (q: any) => {
  editingQuestion.id = q.id;
  editingQuestion.questionText = q.questionText || q.text; 
  editingQuestion.questionType = q.questionType || q.type;
  
  if (q.optionsJson && Array.isArray(q.optionsJson)) {
    editingQuestion.optionsJson = [...q.optionsJson];
  } else if (q.options && Array.isArray(q.options)) {
    editingQuestion.optionsJson = [...q.options];
  } else {
    editingQuestion.optionsJson = [''];
  }
  
  editDialogVisible.value = true;
  // Xóa đỏ form cũ nếu có
  setTimeout(() => editFormRef.value?.clearValidate(), 50);
};

const handleUpdateQuestion = async () => {
  if (!editFormRef.value) return;

  await editFormRef.value.validate(async (valid) => {
    if (valid) {
      let finalOptions: string[] = [];
      if (editHasOptions.value) {
        finalOptions = editingQuestion.optionsJson.filter(opt => opt.trim() !== '');
        if (finalOptions.length < 2) {
          ElMessage.warning('Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án');
          return;
        }
      }

      try {
        await ElMessageBox.confirm('Bạn có chắc chắn muốn lưu lại các thay đổi của câu hỏi này?', 'Xác nhận cập nhật', {
          confirmButtonText: 'Lưu thay đổi', cancelButtonText: 'Hủy', type: 'info'
        });
      } catch (cancel) { return; }

      updating.value = true;
      try {
        const payload = {
          questionText: editingQuestion.questionText.trim(),
          questionType: editingQuestion.questionType,
          optionsJson: editHasOptions.value ? finalOptions : null
        };

        const res = await DiscService.updateSurveyQuestion(surveyId, editingQuestion.id, payload);
        if (res.code === 1000) {
          ElMessage.success('Cập nhật câu hỏi thành công!');
          editDialogVisible.value = false;
          fetchQuestions(); 
        }
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || 'Không thể cập nhật câu hỏi');
      } finally {
        updating.value = false;
      }
    } else {
      ElMessage.warning('Vui lòng kiểm tra lại các trường bị lỗi!');
    }
  });
};
</script>

<template>
  <div class="page p-6 bg-slate-50 min-h-screen font-sans">
    
    <div class="flex items-center gap-4 mb-6">
      <el-button circle :icon="Back" @click="router.back()" />
      <div>
        <h1 class="text-xl font-bold text-slate-800">Biên tập nội dung Form #{{ surveyId }}</h1>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <div class="lg:col-span-1">
        <div class="bg-white p-5 rounded-xl shadow-sm border border-slate-200 sticky top-6">
          <h3 class="font-bold text-slate-700 mb-4 flex items-center gap-2 border-b pb-2">
            <el-icon class="text-blue-500"><Setting /></el-icon> Thêm câu hỏi mới
          </h3>
          
          <el-form ref="newFormRef" :model="newQuestion" :rules="formRules" label-position="top" class="space-y-1">
            
            <el-form-item label="Loại câu hỏi" prop="questionType" class="!mb-2">
              <template #label><span class="text-xs font-bold text-slate-500 uppercase">Loại câu hỏi</span></template>
              <el-select v-model="newQuestion.questionType" class="w-full">
                <el-option label="Văn bản tự do (Text)" value="TEXT" />
                <el-option label="Trắc nghiệm 1 đáp án (Radio)" value="SINGLE_CHOICE" />
                <el-option label="Trắc nghiệm nhiều đáp án (Checkbox)" value="MULTIPLE_CHOICE" />
              </el-select>
            </el-form-item>

            <el-form-item label="Câu hỏi" prop="questionText" class="!mb-4">
              <template #label><span class="text-xs font-bold text-slate-500 uppercase">Câu hỏi</span></template>
              <el-input 
                v-model="newQuestion.questionText" 
                type="textarea" 
                :rows="3" 
                maxlength="500"
                show-word-limit
                placeholder="Nhập nội dung câu hỏi..." 
                @input="handleNewQuestionInput"
              />
            </el-form-item>

            <div v-if="hasOptions" class="bg-blue-50/50 p-3 rounded border border-blue-100 mb-4">
              <label class="text-xs font-bold text-blue-700 uppercase mb-3 block">Các phương án lựa chọn</label>
              
              <div v-for="(opt, idx) in newQuestion.optionsJson" :key="idx" class="flex items-start gap-2 mb-1">
                <el-form-item :prop="`optionsJson.${idx}`" :rules="optionRules" class="flex-1 !mb-2">
                   <el-input 
                      v-model="newQuestion.optionsJson[idx]" 
                      placeholder="Nhập đáp án..." 
                      maxlength="200"
                      @input="(val) => handleNewOptionInput(val, idx)" 
                   />
                </el-form-item>
                <el-button type="danger" link :icon="Delete" class="mt-1" @click="removeOptionInput(idx)" />
              </div>
              
              <el-button type="primary" link size="small" :icon="Plus" @click="addOptionInput">
                Thêm phương án
              </el-button>
            </div>

            <el-button v-permission="'SURVEY_MANAGE'" type="primary" class="w-full mt-2" :loading="saving" @click="handleAddQuestion">
              Lưu câu hỏi
            </el-button>

          </el-form>
        </div>
      </div>

      <div class="lg:col-span-2">
        <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-200 min-h-[500px]" v-loading="loading">
          <h3 class="font-bold text-slate-700 mb-6 flex items-center gap-2">
            Bản xem trước (Preview)
            <el-tag effect="dark" round size="small">{{ questions.length }} câu</el-tag>
          </h3>

          <el-empty v-if="questions.length === 0" description="Form đang trống. Hãy thêm câu hỏi ở bên trái." />

          <div v-else class="space-y-6">
            <div 
              v-for="(q, idx) in questions" 
              :key="q.id" 
              class="border border-slate-100 p-4 rounded-lg hover:shadow-md transition-shadow relative group"
            >
              <div class="flex gap-3 mb-3">
                <span class="w-6 h-6 rounded bg-slate-200 flex items-center justify-center text-xs font-bold shrink-0">
                  {{ idx + 1 }}
                </span>
                <div class="font-medium text-slate-800">
                  {{ q.questionText }}
                  <span class="text-[10px] text-orange-500 uppercase font-bold ml-2 border border-orange-200 px-1 rounded">
                    {{ q.questionType }}
                  </span>
                </div>
              </div>

              <div v-if="q.questionType === 'TEXT'" class="pl-9">
                <el-input disabled placeholder="Người dùng sẽ nhập văn bản vào đây..." type="textarea" :rows="2" />
              </div>

              <div v-else-if="q.questionType === 'SINGLE_CHOICE'" class="pl-9 space-y-2">
                <el-radio-group disabled class="flex flex-col items-start gap-2">
                  <el-radio v-for="(opt, optIdx) in q.optionsJson" :key="optIdx" :value="opt">{{ opt }}</el-radio>
                </el-radio-group>
              </div>

              <div v-else-if="q.questionType === 'MULTIPLE_CHOICE'" class="pl-9 space-y-2">
                <el-checkbox-group disabled class="flex flex-col items-start gap-2">
                  <el-checkbox v-for="(opt, optIdx) in q.optionsJson" :key="optIdx" :value="opt">{{ opt }}</el-checkbox>
                </el-checkbox-group>
              </div>

              <div class="absolute top-2 right-2 flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                <el-button v-permission="'SURVEY_MANAGE'" type="primary" circle :icon="EditPen" size="small" @click="openEditDialog(q)" />
                <el-button v-permission="'SURVEY_MANAGE'" type="danger" circle :icon="Delete" size="small" @click="handleDeleteExistingQuestion(q.id)" />
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>

  <el-dialog v-model="editDialogVisible" title="Sửa nội dung câu hỏi" width="550px" destroy-on-close>
      <el-form ref="editFormRef" :model="editingQuestion" :rules="formRules" label-position="top" class="space-y-1">
        
        <el-form-item label="Loại câu hỏi" prop="questionType" class="!mb-2">
          <template #label><span class="text-xs font-bold text-slate-500 uppercase">Loại câu hỏi</span></template>
          <el-select v-model="editingQuestion.questionType" class="w-full" size="large">
            <el-option label="Văn bản tự do (Text)" value="TEXT" />
            <el-option label="Trắc nghiệm 1 đáp án (Radio)" value="SINGLE_CHOICE" />
            <el-option label="Trắc nghiệm nhiều đáp án (Checkbox)" value="MULTIPLE_CHOICE" />
          </el-select>
        </el-form-item>

        <el-form-item label="Câu hỏi" prop="questionText" class="!mb-4">
          <template #label><span class="text-xs font-bold text-slate-500 uppercase">Câu hỏi</span></template>
          <el-input 
            v-model="editingQuestion.questionText" 
            type="textarea" 
            :rows="3" 
            maxlength="500"
            show-word-limit
            placeholder="Nhập nội dung câu hỏi..." 
            @input="handleEditQuestionInput"
          />
        </el-form-item>

        <div v-if="editHasOptions" class="bg-blue-50/50 p-4 rounded-lg border border-blue-100">
          <label class="text-xs font-bold text-blue-700 uppercase mb-3 block">Các phương án lựa chọn</label>
          
          <div v-for="(opt, idx) in editingQuestion.optionsJson" :key="idx" class="flex items-start gap-2 mb-1">
            <el-form-item :prop="`optionsJson.${idx}`" :rules="optionRules" class="flex-1 !mb-4">
              <el-input 
                 v-model="editingQuestion.optionsJson[idx]" 
                 placeholder="Nhập đáp án..." 
                 maxlength="200"
                 @input="(val) => handleEditOptionInput(val, idx)"
              />
            </el-form-item>
            <el-button type="danger" plain :icon="Delete" class="mt-1" @click="removeEditOptionInput(idx)" />
          </div>
          
          <el-button type="primary" link :icon="Plus" class="mt-2 font-bold" @click="addEditOptionInput">
            Thêm phương án
          </el-button>
        </div>
        
      </el-form>
      
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="editDialogVisible = false">Hủy bỏ</el-button>
          <el-button v-permission="'SURVEY_MANAGE'" type="primary" :loading="updating" @click="handleUpdateQuestion">
            Lưu thay đổi
          </el-button>
        </div>
      </template>
  </el-dialog>
</template>

<style scoped>
/* Chống dẹt input khi hiện chữ đỏ báo lỗi */
:deep(.el-form-item__error) {
  font-size: 12px;
  font-weight: 500;
  padding-top: 2px;
}
</style>