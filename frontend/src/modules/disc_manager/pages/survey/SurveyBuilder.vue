<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage,ElMessageBox } from 'element-plus';
import { Back, Plus, Delete, Setting, EditPen } from '@element-plus/icons-vue';
import DiscService from '../../services/disc.service';

const route = useRoute();
const router = useRouter();
const surveyId = Number(route.params.id);

const loading = ref(false);
const saving = ref(false);
const questions = ref<any[]>([]);

// State cho câu hỏi đang tạo
const newQuestion = reactive({
  questionText: '',
  questionType: 'TEXT', // TEXT, SINGLE_CHOICE, MULTIPLE_CHOICE
  optionsJson: [''] // Mảng tạm để hứng input đáp án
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

// Thêm/Xóa Input Option
const addOptionInput = () => {
  newQuestion.optionsJson.push('');
};
const removeOptionInput = (idx: number) => {
  newQuestion.optionsJson.splice(idx, 1);
};

// Gọi API Lưu câu hỏi
const handleAddQuestion = async () => {
  if (!newQuestion.questionText.trim()) {
    ElMessage.warning('Chưa nhập nội dung câu hỏi');
    return;
  }

  // Lọc bỏ các option rỗng nếu là câu hỏi trắc nghiệm
  let finalOptions: string[] = []; 
  if (hasOptions.value) {
    finalOptions = newQuestion.optionsJson.filter(opt => opt.trim() !== '');
    if (finalOptions.length < 2) {
      ElMessage.warning('Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án');
      return;
    }
  }

  // --- THÊM CONFIRM Ở ĐÂY ---
  try {
    await ElMessageBox.confirm('Bạn có chắc chắn muốn thêm câu hỏi này vào form?', 'Xác nhận thêm', {
      confirmButtonText: 'Thêm mới', cancelButtonText: 'Hủy', type: 'info'
    });
  } catch (cancel) {
    return; // User bấm hủy thì thoát
  }

  saving.value = true;
  try {
    const payload = {
      questionText: newQuestion.questionText,
      questionType: newQuestion.questionType,
      orderIndex: questions.value.length + 1,
      optionsJson: hasOptions.value ? finalOptions : null
    };

    const res = await DiscService.addQuestionToSurvey(surveyId, payload);
    if (res.code === 1000) {
      ElMessage.success('Đã thêm câu hỏi');
      // Reset form
      newQuestion.questionText = '';
      newQuestion.optionsJson = [''];
      fetchQuestions(); // Reload
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Có lỗi xảy ra');
  } finally {
    saving.value = false;
  }
};

const handleDeleteExistingQuestion = (questionId: number) => {
  ElMessageBox.confirm(
    'Bạn có chắc chắn muốn xóa câu hỏi này không?',
    'Cảnh báo',
    {
      confirmButtonText: 'Đồng ý xóa',
      cancelButtonText: 'Hủy',
      type: 'warning',
    }
  ).then(async () => {
    loading.value = true;
    try {
      const res = await DiscService.deleteSurveyQuestion(surveyId, questionId);
      if (res.code === 1000) {
        ElMessage.success('Đã xóa câu hỏi thành công');
        fetchQuestions(); // Tải lại danh sách
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Không thể xóa câu hỏi');
    } finally {
      loading.value = false;
    }
  }).catch(() => {
    // User canceled
  });
};

// ==========================================
// STATE & LOGIC CHO CHỨC NĂNG SỬA CÂU HỎI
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

// Thêm/Xóa Option trong form Sửa
const addEditOptionInput = () => editingQuestion.optionsJson.push('');
const removeEditOptionInput = (idx: number) => editingQuestion.optionsJson.splice(idx, 1);

// Hàm mở Popup và đổ dữ liệu cũ vào
const openEditDialog = (q: any) => {
  editingQuestion.id = q.id;
  editingQuestion.questionText = q.questionText || q.text; 
  editingQuestion.questionType = q.questionType || q.type;
  
  // Clone mảng đáp án để nếu bấm Hủy thì không bị lưu đè ra ngoài preview
  if (q.optionsJson && Array.isArray(q.optionsJson)) {
    editingQuestion.optionsJson = [...q.optionsJson];
  } else if (q.options && Array.isArray(q.options)) {
    editingQuestion.optionsJson = [...q.options];
  } else {
    editingQuestion.optionsJson = [''];
  }
  
  editDialogVisible.value = true;
};

// Hàm gọi API Cập nhật
const handleUpdateQuestion = async () => {
  if (!editingQuestion.questionText.trim()) {
    ElMessage.warning('Chưa nhập nội dung câu hỏi');
    return;
  }

  let finalOptions: string[] = [];
  if (editHasOptions.value) {
    finalOptions = editingQuestion.optionsJson.filter(opt => opt.trim() !== '');
    if (finalOptions.length < 2) {
      ElMessage.warning('Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án');
      return;
    }
  }

  // --- THÊM CONFIRM Ở ĐÂY ---
  try {
    await ElMessageBox.confirm('Bạn có chắc chắn muốn lưu lại các thay đổi của câu hỏi này?', 'Xác nhận cập nhật', {
      confirmButtonText: 'Lưu thay đổi', cancelButtonText: 'Hủy', type: 'info'
    });
  } catch (cancel) {
    return; // User bấm hủy thì thoát
  }
  // -------------------------

  updating.value = true;
  try {
    const payload = {
      questionText: editingQuestion.questionText,
      questionType: editingQuestion.questionType,
      optionsJson: editHasOptions.value ? finalOptions : null
    };

    const res = await DiscService.updateSurveyQuestion(surveyId, editingQuestion.id, payload);
    if (res.code === 1000) {
      ElMessage.success('Cập nhật câu hỏi thành công!');
      editDialogVisible.value = false;
      fetchQuestions(); // Tải lại danh sách
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Không thể cập nhật câu hỏi');
  } finally {
    updating.value = false;
  }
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
          
          <div class="space-y-4">
            <div>
              <label class="text-xs font-bold text-slate-500 uppercase mb-1 block">Loại câu hỏi</label>
              <el-select v-model="newQuestion.questionType" class="w-full">
                <el-option label="Văn bản tự do (Text)" value="TEXT" />
                <el-option label="Trắc nghiệm 1 đáp án (Radio)" value="SINGLE_CHOICE" />
                <el-option label="Trắc nghiệm nhiều đáp án (Checkbox)" value="MULTIPLE_CHOICE" />
              </el-select>
            </div>

            <div>
              <label class="text-xs font-bold text-slate-500 uppercase mb-1 block">Câu hỏi</label>
              <el-input 
                v-model="newQuestion.questionText" 
                type="textarea" 
                :rows="3" 
                placeholder="Nhập nội dung câu hỏi..." 
              />
            </div>

            <div v-if="hasOptions" class="bg-blue-50/50 p-3 rounded border border-blue-100">
              <label class="text-xs font-bold text-blue-700 uppercase mb-2 block">Các phương án lựa chọn</label>
              
              <div v-for="(opt, idx) in newQuestion.optionsJson" :key="idx" class="flex gap-2 mb-2">
                <el-input v-model="newQuestion.optionsJson[idx]" placeholder="Nhập đáp án..." size="small" />
                <el-button type="danger" link :icon="Delete" @click="removeOptionInput(idx)" />
              </div>
              
              <el-button type="primary" link size="small" :icon="Plus" @click="addOptionInput">
                Thêm phương án
              </el-button>
            </div>

            <el-button v-permission="'SURVEY_MANAGE'" type="primary" class="w-full" :loading="saving" @click="handleAddQuestion">
              Lưu câu hỏi
            </el-button>
          </div>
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
      <div class="space-y-4">
        <div>
          <label class="text-xs font-bold text-slate-500 uppercase mb-1 block">Loại câu hỏi</label>
          <el-select v-model="editingQuestion.questionType" class="w-full" size="large">
            <el-option label="Văn bản tự do (Text)" value="TEXT" />
            <el-option label="Trắc nghiệm 1 đáp án (Radio)" value="SINGLE_CHOICE" />
            <el-option label="Trắc nghiệm nhiều đáp án (Checkbox)" value="MULTIPLE_CHOICE" />
          </el-select>
        </div>

        <div>
          <label class="text-xs font-bold text-slate-500 uppercase mb-1 block">Câu hỏi</label>
          <el-input 
            v-model="editingQuestion.questionText" 
            type="textarea" 
            :rows="3" 
            placeholder="Nhập nội dung câu hỏi..." 
          />
        </div>

        <div v-if="editHasOptions" class="bg-blue-50/50 p-4 rounded-lg border border-blue-100">
          <label class="text-xs font-bold text-blue-700 uppercase mb-2 block">Các phương án lựa chọn</label>
          
          <div v-for="(opt, idx) in editingQuestion.optionsJson" :key="idx" class="flex gap-2 mb-2">
            <el-input v-model="editingQuestion.optionsJson[idx]" placeholder="Nhập đáp án..." />
            <el-button type="danger" plain :icon="Delete" @click="removeEditOptionInput(idx)" />
          </div>
          
          <el-button type="primary" link :icon="Plus" class="mt-2 font-bold" @click="addEditOptionInput">
            Thêm phương án
          </el-button>
        </div>
      </div>
      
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